package com.ytddr.app;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Direct Android USB Host HID Wake & 1000Hz Low-Latency Reader for USB Dance Mats (e.g. L-TEK).
 *
 * Solves the classic powered USB-C HDMI dock stall where an already-powered mat's microcontroller
 * stops responding to Android's kernel usbhid driver after the handheld re-docks:
 *  - Opens the mat via UsbManager, clears halted interrupt endpoints (CLEAR_FEATURE ENDPOINT_HALT),
 *    wakes HID reporting (SET_IDLE 0), and reads raw HID Keyboard / Gamepad interrupt-IN reports
 *    directly at up to 1000Hz with zero Android InputDispatcher / multi-display focus issues!
 */
public final class UsbHidMatDriver {

    private static final String TAG = "YTDDR_USB";
    private static final String ACTION_USB_PERM = "com.ytddr.app.USB_MAT_PERMISSION";

    public interface Listener {
        void onDirectUsbKey(String usbKey, String deviceName, int vid, int pid, int keyCode, boolean down);
        void onDirectUsbStatus(String toastMsg, int activeCount);
    }

    private static final class ActiveMat {
        final String usbKey;
        final String name;
        final int vid, pid;
        final UsbDevice device;
        final UsbDeviceConnection conn;
        final UsbInterface intf;
        final UsbEndpoint epIn;
        final boolean isKeyboard;
        volatile boolean running = true;
        Thread thread;

        ActiveMat(String usbKey, String name, int vid, int pid, UsbDevice device,
                  UsbDeviceConnection conn, UsbInterface intf, UsbEndpoint epIn, boolean isKeyboard) {
            this.usbKey = usbKey;
            this.name = name;
            this.vid = vid;
            this.pid = pid;
            this.device = device;
            this.conn = conn;
            this.intf = intf;
            this.epIn = epIn;
            this.isKeyboard = isKeyboard;
        }
    }

    private final Context appCtx;
    private final UsbManager usbManager;
    private final Listener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, ActiveMat> activeMats = new HashMap<>();
    private final Set<String> pendingPermKeys = new HashSet<>();
    private PadConfigStore lastStore;
    private boolean permReceiverRegistered = false;

    private final BroadcastReceiver permReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null || !ACTION_USB_PERM.equals(intent.getAction())) return;
            UsbDevice dev = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            boolean granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false);
            if (dev != null) {
                String k = usbKeyOf(dev);
                synchronized (UsbHidMatDriver.this) {
                    pendingPermKeys.remove(k);
                }
                if (granted) {
                    UsbDebugLog.log("USB_PERM GRANTED dev=" + k + " name=" + safeDevName(dev)
                            + " vid=0x" + Integer.toHexString(dev.getVendorId())
                            + " pid=0x" + Integer.toHexString(dev.getProductId()));
                    boolean ok = tryOpenAndWake(dev, lastStore);
                    int cnt = getActiveCount();
                    if (ok && listener != null) {
                        String nm = safeDevName(dev);
                        mainHandler.post(() -> listener.onDirectUsbStatus(
                                "⚡ Direct USB Mat Active (" + cnt + "): " + nm, cnt));
                    }
                    // Continue requesting permission for any 2nd mat if present!
                    requestNextPendingPermission();
                } else {
                    UsbDebugLog.log("USB_PERM DENIED dev=" + k + " name=" + safeDevName(dev));
                }
            }
        }
    };

    private List<UsbDevice> queuedPermDevices = new ArrayList<>();

    public UsbHidMatDriver(Context ctx, Listener listener) {
        this.appCtx = ctx.getApplicationContext();
        this.usbManager = (UsbManager) appCtx.getSystemService(Context.USB_SERVICE);
        this.listener = listener;
        try {
            IntentFilter f = new IntentFilter(ACTION_USB_PERM);
            if (Build.VERSION.SDK_INT >= 33) {
                appCtx.registerReceiver(permReceiver, f, Context.RECEIVER_NOT_EXPORTED);
            } else {
                appCtx.registerReceiver(permReceiver, f);
            }
            permReceiverRegistered = true;
        } catch (Throwable ignored) {}
    }

    public synchronized int getActiveCount() {
        return activeMats.size();
    }

    public synchronized List<String> getActiveUsbKeys() {
        List<String> keys = new ArrayList<>(activeMats.keySet());
        Collections.sort(keys);
        return keys;
    }

    /**
     * Automatically wakes any connected USB dance mat for which Android USB permission was ALREADY granted
     * (never pops up unsolicited system permission dialogs unless requestPermissionIfNeeded == true!).
     */
    public synchronized int wakeKnownMats(PadConfigStore store, boolean requestPermissionIfNeeded) {
        this.lastStore = store;
        if (usbManager == null) return 0;
        Map<String, UsbDevice> devMap;
        try {
            devMap = usbManager.getDeviceList();
        } catch (Throwable t) {
            return 0;
        }
        if (devMap == null || devMap.isEmpty()) {
            UsbDebugLog.log("wakeKnownMats(reqPerm=" + requestPermissionIfNeeded + "): usbManager.getDeviceList() EMPTY");
            stopAll();
            return 0;
        }

        UsbDebugLog.log("wakeKnownMats(reqPerm=" + requestPermissionIfNeeded + "): totalUsbDevs=" + devMap.size());
        for (UsbDevice d : devMap.values()) {
            StringBuilder sb = new StringBuilder();
            sb.append("  USB dev=").append(usbKeyOf(d))
              .append(" name='").append(safeDevName(d)).append("'")
              .append(" vid=0x").append(Integer.toHexString(d.getVendorId()))
              .append(" pid=0x").append(Integer.toHexString(d.getProductId()))
              .append(" perm=").append(usbManager.hasPermission(d))
              .append(" ifaces=[");
            for (int i = 0; i < d.getInterfaceCount(); i++) {
                UsbInterface in = d.getInterface(i);
                if (i > 0) sb.append(", ");
                sb.append(in.getId()).append(":cls=").append(in.getInterfaceClass())
                  .append("/sub=").append(in.getInterfaceSubclass())
                  .append("/proto=").append(in.getInterfaceProtocol())
                  .append("/eps=").append(in.getEndpointCount());
            }
            sb.append("]");
            UsbDebugLog.log(sb.toString());
        }

        // Remove mats that were physically unplugged
        Set<String> presentKeys = new HashSet<>();
        for (UsbDevice d : devMap.values()) presentKeys.add(usbKeyOf(d));
        List<String> gone = new ArrayList<>();
        for (String k : activeMats.keySet()) {
            if (!presentKeys.contains(k)) gone.add(k);
        }
        for (String k : gone) stopMatLocked(k);

        List<UsbDevice> candidates = new ArrayList<>();
        for (UsbDevice d : devMap.values()) {
            if (isCandidateDanceMat(d, store, requestPermissionIfNeeded)) {
                candidates.add(d);
            }
        }
        Collections.sort(candidates, Comparator.comparing(UsbHidMatDriver::usbKeyOf));

        queuedPermDevices.clear();
        int newlyOpened = 0;
        for (UsbDevice d : candidates) {
            String k = usbKeyOf(d);
            if (activeMats.containsKey(k)) continue;
            if (usbManager.hasPermission(d)) {
                if (tryOpenAndWake(d, store)) newlyOpened++;
            } else if (requestPermissionIfNeeded && !pendingPermKeys.contains(k)) {
                queuedPermDevices.add(d);
            }
        }

        if (requestPermissionIfNeeded && !queuedPermDevices.isEmpty()) {
            requestNextPendingPermission();
        } else if (newlyOpened > 0 && listener != null) {
            int cnt = activeMats.size();
            mainHandler.post(() -> listener.onDirectUsbStatus(
                    "⚡ Direct USB Wake Active: " + cnt + (cnt == 1 ? " Mat Ready!" : " Mats Ready!"), cnt));
        }
        return activeMats.size();
    }

    private synchronized void requestNextPendingPermission() {
        if (usbManager == null) return;
        while (!queuedPermDevices.isEmpty()) {
            UsbDevice d = queuedPermDevices.remove(0);
            String k = usbKeyOf(d);
            if (activeMats.containsKey(k)) continue;
            if (usbManager.hasPermission(d)) {
                tryOpenAndWake(d, lastStore);
                continue;
            }
            pendingPermKeys.add(k);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) flags |= PendingIntent.FLAG_MUTABLE;
            Intent intent = new Intent(ACTION_USB_PERM).setPackage(appCtx.getPackageName());
            PendingIntent pi = PendingIntent.getBroadcast(appCtx, d.getDeviceId() & 0xFFFF, intent, flags);
            usbManager.requestPermission(d, pi);
            return;
        }
    }

    private static boolean isCandidateDanceMat(UsbDevice d, PadConfigStore store, boolean broadMatch) {
        if (d == null) return false;
        // Must expose at least one HID interface with an Interrupt-IN endpoint
        if (findBestHidInterface(d, store) == null) return false;

        int vid = d.getVendorId();
        int pid = d.getProductId();
        String nm = safeDevName(d).toLowerCase();

        // Always match any configured P1/P2 pad VID:PID or name
        if (store != null) {
            for (int p = 0; p < 2; p++) {
                PadConfigStore.PlayerPadConfig cfg = store.players[p];
                if (!cfg.configured) continue;
                if (cfg.vendorId != 0 && cfg.vendorId == vid && cfg.productId == pid) return true;
                if (cfg.deviceName != null && !cfg.deviceName.isEmpty()
                        && nm.contains(cfg.deviceName.toLowerCase().substring(0, Math.min(8, cfg.deviceName.length())))) {
                    return true;
                }
            }
        }
        // Known dance pad identifiers (L-TEK / iAmats / generic dance pads)
        if (nm.contains("l-tek") || nm.contains("iamats") || nm.contains("dance") || nm.contains("step")) {
            return true;
        }
        // When user explicitly taps "WAKE USB MATS", allow any external USB HID keyboard/gamepad (skipping hubs/mice)
        return broadMatch;
    }

    private static final class HidTarget {
        final UsbInterface intf;
        final UsbEndpoint epIn;
        final boolean isKeyboard;
        HidTarget(UsbInterface intf, UsbEndpoint epIn, boolean isKeyboard) {
            this.intf = intf; this.epIn = epIn; this.isKeyboard = isKeyboard;
        }
    }

    private static HidTarget findBestHidInterface(UsbDevice dev, PadConfigStore store) {
        boolean preferKbd = true;
        if (store != null && store.players[0].configured) {
            // Check whether P1's bound arrows are keyboard keys (e.g. A/S/W/D/E) or gamepad buttons/axes
            PadConfigStore.Binding b = store.players[0].bindings[PadConfigStore.ACTION_LEFT];
            if (b.type == PadConfigStore.TYPE_AXIS || KeyEvent.isGamepadButton(b.code)) {
                preferKbd = false;
            }
        }
        HidTarget kbdTarget = null;
        HidTarget padTarget = null;
        for (int i = 0; i < dev.getInterfaceCount(); i++) {
            UsbInterface intf = dev.getInterface(i);
            if (intf.getInterfaceClass() != UsbConstants.USB_CLASS_HID) continue;
            // Skip pure USB mice (protocol == 2)
            if (intf.getInterfaceProtocol() == 2) continue;
            UsbEndpoint epIn = null;
            for (int e = 0; e < intf.getEndpointCount(); e++) {
                UsbEndpoint ep = intf.getEndpoint(e);
                if (ep.getDirection() == UsbConstants.USB_DIR_IN
                        && (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_INT
                            || ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK)) {
                    epIn = ep;
                    break;
                }
            }
            if (epIn == null) continue;
            if (intf.getInterfaceProtocol() == 1) {
                if (kbdTarget == null) kbdTarget = new HidTarget(intf, epIn, true);
            } else {
                if (padTarget == null) padTarget = new HidTarget(intf, epIn, false);
            }
        }
        if (preferKbd) return (kbdTarget != null) ? kbdTarget : padTarget;
        return (padTarget != null) ? padTarget : kbdTarget;
    }

    private synchronized boolean tryOpenAndWake(UsbDevice dev, PadConfigStore store) {
        String key = usbKeyOf(dev);
        if (activeMats.containsKey(key)) return true;
        HidTarget target = findBestHidInterface(dev, store);
        if (target == null) return false;

        UsbDeviceConnection conn = null;
        try {
            conn = usbManager.openDevice(dev);
            if (conn == null) {
                UsbDebugLog.log("tryOpenAndWake FAILED: openDevice returned null for " + key);
                return false;
            }
            boolean claimed = conn.claimInterface(target.intf, true);
            if (!claimed) {
                UsbDebugLog.log("tryOpenAndWake FAILED: claimInterface(true) returned false for " + key + " iface=" + target.intf.getId());
                conn.close();
                return false;
            }

            // Standard USB HID Soft-Wake Sequence (un-stalls powered-dock microcontrollers without replugging!):
            // 1. CLEAR_FEATURE(ENDPOINT_HALT) on the Interrupt-IN endpoint (resets DATA0/DATA1 toggle!)
            int rClear = conn.controlTransfer(0x02, 0x01, 0x0000, target.epIn.getAddress(), null, 0, 150);
            // 2. HID SET_IDLE(0) — wake continuous interrupt reporting
            int rIdle = conn.controlTransfer(0x21, 0x0A, 0x0000, target.intf.getId(), null, 0, 150);
            // 3. For HID Boot Keyboards, ensure Boot Protocol (standard 8-byte report format)
            int rProto = -999;
            if (target.isKeyboard && target.intf.getInterfaceSubclass() == 1) {
                rProto = conn.controlTransfer(0x21, 0x0B, 0x0000, target.intf.getId(), null, 0, 150);
            }

            String nm = safeDevName(dev);
            ActiveMat mat = new ActiveMat(key, nm, dev.getVendorId(), dev.getProductId(),
                    dev, conn, target.intf, target.epIn, target.isKeyboard);
            activeMats.put(key, mat);
            startReaderThread(mat);
            UsbDebugLog.log("OPENED direct USB HID mat: '" + nm + "' key=" + key
                    + " iface=" + target.intf.getId() + " kbd=" + target.isKeyboard
                    + " ep=0x" + Integer.toHexString(target.epIn.getAddress())
                    + " maxPkt=" + target.epIn.getMaxPacketSize()
                    + " rClear=" + rClear + " rIdle=" + rIdle + " rProto=" + rProto);
            return true;
        } catch (Throwable t) {
            UsbDebugLog.log("tryOpenAndWake EXCEPTION " + key + ": " + t.getMessage());
            if (conn != null) {
                try { conn.releaseInterface(target.intf); } catch (Throwable ignored) {}
                try { conn.close(); } catch (Throwable ignored) {}
            }
            return false;
        }
    }

    private void startReaderThread(final ActiveMat mat) {
        Thread th = new Thread(() -> {
            int maxPkt = Math.max(8, Math.min(64, mat.epIn.getMaxPacketSize()));
            byte[] buf = new byte[maxPkt];
            Set<Integer> prevKeys = new HashSet<>();
            int prevBtnMask = 0;
            boolean firstGamepadReport = true;
            int loggedPackets = 0;
            long startMs = System.currentTimeMillis();
            boolean loggedSilence = false;

            while (mat.running) {
                int len = mat.conn.bulkTransfer(mat.epIn, buf, buf.length, 40);
                if (len < 0) {
                    if (!loggedSilence && loggedPackets == 0 && (System.currentTimeMillis() - startMs) > 5000L) {
                        loggedSilence = true;
                        UsbDebugLog.log("READER " + mat.usbKey + ": 0 HID packets after 5s (endpoint quiet/idle)");
                    }
                    continue;
                }
                if (len == 0) continue;
                if (loggedPackets < 8) {
                    loggedPackets++;
                    UsbDebugLog.log("HID_PKT #" + loggedPackets + " " + mat.usbKey + " len=" + len + " hex=[" + UsbDebugLog.hex(buf, len) + "]");
                }

                if (mat.isKeyboard && len >= 3) {
                    // Standard 8-byte USB HID Boot Keyboard report: [mod, 0, k0, k1, k2, k3, k4, k5]
                    // (Also handles 9-byte reports with leading Report ID by checking offset)
                    int start = (len >= 9 && buf[0] != 0 && buf[2] == 0) ? 3 : 2;
                    Set<Integer> curKeys = new HashSet<>();
                    for (int i = start; i < Math.min(len, start + 6); i++) {
                        int usage = buf[i] & 0xFF;
                        if (usage <= 3) continue;
                        int kc = hidUsageToAndroidKeyCode(usage);
                        if (kc != 0) curKeys.add(kc);
                    }
                    // Release keys that were lifted
                    for (int oldKc : prevKeys) {
                        if (!curKeys.contains(oldKc)) {
                            emitKey(mat, oldKc, false);
                        }
                    }
                    // Press newly stepped keys
                    for (int newKc : curKeys) {
                        if (!prevKeys.contains(newKc)) {
                            emitKey(mat, newKc, true);
                        }
                    }
                    prevKeys = curKeys;
                } else if (!mat.isKeyboard && len >= 2) {
                    // Raw USB HID Gamepad button bitmask (up to 16 buttons -> KEYCODE_BUTTON_1..16)
                    int mask = (buf[0] & 0xFF) | ((buf[1] & 0xFF) << 8);
                    if (firstGamepadReport) {
                        prevBtnMask = mask;
                        firstGamepadReport = false;
                        continue;
                    }
                    int diff = mask ^ prevBtnMask;
                    if (diff != 0) {
                        for (int bit = 0; bit < 16; bit++) {
                            if ((diff & (1 << bit)) != 0) {
                                boolean down = (mask & (1 << bit)) != 0;
                                emitKey(mat, KeyEvent.KEYCODE_BUTTON_1 + bit, down);
                            }
                        }
                        prevBtnMask = mask;
                    }
                }
            }
        }, "UsbHidMat-" + mat.device.getDeviceId());
        th.setPriority(Thread.MAX_PRIORITY);
        mat.thread = th;
        th.start();
    }

    private void emitKey(ActiveMat mat, int keyCode, boolean down) {
        if (listener == null) return;
        mainHandler.post(() -> listener.onDirectUsbKey(mat.usbKey, mat.name, mat.vid, mat.pid, keyCode, down));
    }

    private void stopMatLocked(String key) {
        ActiveMat m = activeMats.remove(key);
        if (m == null) return;
        m.running = false;
        try { m.conn.releaseInterface(m.intf); } catch (Throwable ignored) {}
        try { m.conn.close(); } catch (Throwable ignored) {}
    }

    public synchronized void stopAll() {
        List<String> keys = new ArrayList<>(activeMats.keySet());
        for (String k : keys) stopMatLocked(k);
    }

    public void release() {
        stopAll();
        if (permReceiverRegistered) {
            try { appCtx.unregisterReceiver(permReceiver); } catch (Throwable ignored) {}
            permReceiverRegistered = false;
        }
    }

    public static String usbKeyOf(UsbDevice d) {
        return "usb:" + (d.getDeviceName() != null ? d.getDeviceName() : String.valueOf(d.getDeviceId()));
    }

    private static String safeDevName(UsbDevice d) {
        String p = null;
        try { p = d.getProductName(); } catch (Throwable ignored) {}
        if (p != null && !p.trim().isEmpty()) return p.trim();
        String m = null;
        try { m = d.getManufacturerName(); } catch (Throwable ignored) {}
        if (m != null && !m.trim().isEmpty()) return m.trim();
        return "USB Dance Pad";
    }

    /** Maps standard USB HID Keyboard Usage Page 0x07 codes to Android KeyEvent.KEYCODE_*. */
    public static int hidUsageToAndroidKeyCode(int usage) {
        if (usage >= 0x04 && usage <= 0x1D) return KeyEvent.KEYCODE_A + (usage - 0x04);
        if (usage >= 0x1E && usage <= 0x26) return KeyEvent.KEYCODE_1 + (usage - 0x1E);
        switch (usage) {
            case 0x27: return KeyEvent.KEYCODE_0;
            case 0x28: return KeyEvent.KEYCODE_ENTER;
            case 0x29: return KeyEvent.KEYCODE_ESCAPE;
            case 0x2A: return KeyEvent.KEYCODE_DEL;
            case 0x2B: return KeyEvent.KEYCODE_TAB;
            case 0x2C: return KeyEvent.KEYCODE_SPACE;
            case 0x2D: return KeyEvent.KEYCODE_MINUS;
            case 0x2E: return KeyEvent.KEYCODE_EQUALS;
            case 0x2F: return KeyEvent.KEYCODE_LEFT_BRACKET;
            case 0x30: return KeyEvent.KEYCODE_RIGHT_BRACKET;
            case 0x33: return KeyEvent.KEYCODE_SEMICOLON;
            case 0x34: return KeyEvent.KEYCODE_APOSTROPHE;
            case 0x36: return KeyEvent.KEYCODE_COMMA;
            case 0x37: return KeyEvent.KEYCODE_PERIOD;
            case 0x38: return KeyEvent.KEYCODE_SLASH;
            case 0x4F: return KeyEvent.KEYCODE_DPAD_RIGHT;
            case 0x50: return KeyEvent.KEYCODE_DPAD_LEFT;
            case 0x51: return KeyEvent.KEYCODE_DPAD_DOWN;
            case 0x52: return KeyEvent.KEYCODE_DPAD_UP;
            case 0x59: return KeyEvent.KEYCODE_NUMPAD_1;
            case 0x5A: return KeyEvent.KEYCODE_NUMPAD_2;
            case 0x5B: return KeyEvent.KEYCODE_NUMPAD_3;
            case 0x5C: return KeyEvent.KEYCODE_NUMPAD_4;
            case 0x5D: return KeyEvent.KEYCODE_NUMPAD_5;
            case 0x5E: return KeyEvent.KEYCODE_NUMPAD_6;
            case 0x5F: return KeyEvent.KEYCODE_NUMPAD_7;
            case 0x60: return KeyEvent.KEYCODE_NUMPAD_8;
            case 0x61: return KeyEvent.KEYCODE_NUMPAD_9;
            case 0x62: return KeyEvent.KEYCODE_NUMPAD_0;
            default: return 0;
        }
    }
}
