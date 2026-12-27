package com.ytddr.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Persistent P1 & P2 USB Dance Pad + Controller configuration store with:
 *  - Composite-USB-aware auto-scanning & port re-association (e.g., L-TEK mats behind USB-C HDMI docks)
 *  - Learned device-model profiles (map one L-TEK mat once -> auto-maps a 2nd identical mat automatically!)
 *  - Self-healing first-step attach so pads "just work" without unplugging & replugging!
 */
public final class PadConfigStore {

    public static final int ACTION_LEFT   = 0;
    public static final int ACTION_DOWN   = 1;
    public static final int ACTION_UP     = 2;
    public static final int ACTION_RIGHT  = 3;
    public static final int ACTION_START  = 4;
    public static final int ACTION_BACK   = 5;
    public static final int ACTION_COUNT  = 6;

    public static final String[] ACTION_NAMES = {
            "LEFT", "DOWN", "UP", "RIGHT", "START / CONFIRM", "BACK / SELECT"
    };

    public static final int TYPE_NONE = 0;
    public static final int TYPE_KEY  = 1;
    public static final int TYPE_AXIS = 2;

    public static final class Binding {
        public int type = TYPE_NONE;
        public int code = 0;       // KeyEvent.KEYCODE_* or MotionEvent.AXIS_*
        public int axisDir = 0;    // -1 or +1 for TYPE_AXIS
        public String label = "UNBOUND";

        public Binding() {}

        public Binding(int type, int code, int axisDir, String label) {
            this.type = type;
            this.code = code;
            this.axisDir = axisDir;
            this.label = label;
        }

        public Binding copy() {
            return new Binding(type, code, axisDir, label);
        }

        public boolean isBound() {
            return type != TYPE_NONE;
        }

        public String serialize() {
            return type + "|" + code + "|" + axisDir + "|" + (label == null ? "" : label.replace("|", "/"));
        }

        public static Binding deserialize(String s) {
            Binding b = new Binding();
            if (s == null || s.isEmpty()) return b;
            String[] p = s.split("\\|", 4);
            if (p.length >= 3) {
                try {
                    b.type = Integer.parseInt(p[0]);
                    b.code = Integer.parseInt(p[1]);
                    b.axisDir = Integer.parseInt(p[2]);
                    b.label = (p.length >= 4 && !p[3].isEmpty()) ? p[3] : formatBinding(b.type, b.code, b.axisDir);
                } catch (NumberFormatException ignored) {}
            }
            return b;
        }
    }

    public static final class PlayerPadConfig {
        public final int playerIndex; // 0 = P1, 1 = P2
        public boolean configured = false;
        public String deviceDescriptor = "";
        public String liveDescriptor = "";   // Currently attached runtime USB descriptor
        public boolean connected = false;    // True when actively detected on USB/BT right now
        public String deviceName = "Default Controller / Touch";
        public int vendorId = 0;
        public int productId = 0;
        public final Binding[] bindings = new Binding[ACTION_COUNT];

        public PlayerPadConfig(int playerIndex) {
            this.playerIndex = playerIndex;
            for (int i = 0; i < ACTION_COUNT; i++) {
                bindings[i] = new Binding();
            }
        }

        public boolean hasAllArrowsBound() {
            return bindings[ACTION_LEFT].isBound()
                    && bindings[ACTION_DOWN].isBound()
                    && bindings[ACTION_UP].isBound()
                    && bindings[ACTION_RIGHT].isBound();
        }
    }

    public static final class ScanResult {
        public boolean stateChanged = false;
        public boolean autoMappedAny = false;
        public int connectedCount = 0;
        public String summaryToast = null;
    }

    private static final String PREFS = "ytddr_pad_configs_v1";
    private SharedPreferences prefs;

    public final PlayerPadConfig[] players = {
            new PlayerPadConfig(0),
            new PlayerPadConfig(1)
    };

    // Track axis previous active states per deviceId so axis edges fire cleanly as press/release
    public static final int[] TRACKED_AXES = {
            MotionEvent.AXIS_X,
            MotionEvent.AXIS_Y,
            MotionEvent.AXIS_HAT_X,
            MotionEvent.AXIS_HAT_Y,
            MotionEvent.AXIS_Z,
            MotionEvent.AXIS_RZ
    };

    public void attach(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        load();
        rescanConnectedPads();
    }

    public void load() {
        if (prefs == null) return;
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            String prefix = "p" + p + "_";
            cfg.configured = prefs.getBoolean(prefix + "configured", false);
            cfg.deviceDescriptor = prefs.getString(prefix + "desc", "");
            cfg.liveDescriptor = cfg.deviceDescriptor;
            cfg.deviceName = prefs.getString(prefix + "name",
                    p == 0 ? "Default Controller / Touch" : "2nd Pad / Controller / Touch");
            cfg.vendorId = prefs.getInt(prefix + "vid", 0);
            cfg.productId = prefs.getInt(prefix + "pid", 0);
            for (int a = 0; a < ACTION_COUNT; a++) {
                cfg.bindings[a] = Binding.deserialize(prefs.getString(prefix + "b" + a, ""));
            }
            // Backfill learned model profile from any already-configured pad so 2nd identical mats auto-map!
            if (cfg.configured && cfg.hasAllArrowsBound()) {
                saveModelProfile(cfg);
            }
        }
    }

    public void save() {
        if (prefs == null) return;
        SharedPreferences.Editor ed = prefs.edit();
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            String prefix = "p" + p + "_";
            ed.putBoolean(prefix + "configured", cfg.configured);
            ed.putString(prefix + "desc", cfg.deviceDescriptor != null ? cfg.deviceDescriptor : "");
            ed.putString(prefix + "name", cfg.deviceName != null ? cfg.deviceName : "");
            ed.putInt(prefix + "vid", cfg.vendorId);
            ed.putInt(prefix + "pid", cfg.productId);
            for (int a = 0; a < ACTION_COUNT; a++) {
                ed.putString(prefix + "b" + a, cfg.bindings[a].serialize());
            }
        }
        ed.apply();
        for (int p = 0; p < 2; p++) {
            if (players[p].configured && players[p].hasAllArrowsBound()) {
                saveModelProfile(players[p]);
            }
        }
    }

    public void resetPlayer(int playerIdx) {
        PlayerPadConfig cfg = players[playerIdx];
        cfg.configured = false;
        cfg.connected = false;
        cfg.deviceDescriptor = "";
        cfg.liveDescriptor = "";
        cfg.deviceName = (playerIdx == 0) ? "Default Controller / Touch" : "2nd Pad / Controller / Touch";
        cfg.vendorId = 0;
        cfg.productId = 0;
        for (int i = 0; i < ACTION_COUNT; i++) {
            cfg.bindings[i] = new Binding();
        }
        save();
    }

    public void bindDirectUsbAction(int playerIdx, int action, String usbKey, String devName,
                                    int vid, int pid, int keyCode) {
        PlayerPadConfig cfg = players[playerIdx];
        if (usbKey != null && !usbKey.isEmpty()) {
            if (cfg.deviceDescriptor == null || cfg.deviceDescriptor.isEmpty() || action == ACTION_LEFT) {
                cfg.deviceDescriptor = usbKey;
                cfg.liveDescriptor = usbKey;
                cfg.connected = true;
                cfg.deviceName = (devName != null && !devName.isEmpty()) ? devName : "USB Dance Pad";
                cfg.vendorId = vid;
                cfg.productId = pid;
            }
        }
        cfg.bindings[action] = new Binding(TYPE_KEY, keyCode, 0, formatBinding(TYPE_KEY, keyCode, 0));
        if (cfg.hasAllArrowsBound()) {
            cfg.configured = true;
        }
        save();
    }

    /**
     * Resolves a key press arriving directly from UsbHidMatDriver (raw 1000Hz USB Host HID reader).
     * Isolates P1 and P2 strictly by their physical USB bus path ("usb:/dev/bus/usb/..."),
     * auto-attaches on first step, and auto-maps a 2nd identical mat from learned model profiles!
     */
    public synchronized int[] resolveDirectUsbKey(String usbKey, String devName, int vid, int pid, int keyCode) {
        int[] out = {-1, -1};
        if (usbKey == null || usbKey.isEmpty()) return out;

        // 1. Exact usbKey match
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (usbKey.equals(cfg.liveDescriptor) || usbKey.equals(cfg.deviceDescriptor)) {
                cfg.liveDescriptor = usbKey;
                cfg.connected = true;
                for (int a = 0; a < ACTION_COUNT; a++) {
                    Binding b = cfg.bindings[a];
                    if (b.type == TYPE_KEY && b.code == keyCode) {
                        out[p] = a;
                        break;
                    }
                }
                return out;
            }
        }

        // 2. Claim first configured player whose live descriptor isn't already another active direct USB mat
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (cfg.liveDescriptor != null && cfg.liveDescriptor.startsWith("usb:")
                    && !cfg.liveDescriptor.equals(usbKey)) {
                continue;
            }
            boolean modelOk = (vid != 0 && cfg.vendorId == vid && cfg.productId == pid)
                    || namesMatch(devName, cfg.deviceName)
                    || (cfg.vendorId == 0);
            if (!modelOk) continue;
            for (int a = 0; a < ACTION_COUNT; a++) {
                Binding b = cfg.bindings[a];
                if (b.type == TYPE_KEY && b.code == keyCode) {
                    cfg.liveDescriptor = usbKey;
                    cfg.deviceDescriptor = usbKey;
                    cfg.connected = true;
                    save();
                    out[p] = a;
                    return out;
                }
            }
        }

        // 3. Auto-map an unconfigured slot from learned model profile!
        Binding[] learned = loadModelProfileBindingsByMeta(vid, pid, devName);
        if (learned != null) {
            for (int p = 0; p < 2; p++) {
                if (players[p].configured) continue;
                for (int a = 0; a < ACTION_COUNT; a++) {
                    if (learned[a].type == TYPE_KEY && learned[a].code == keyCode) {
                        PlayerPadConfig cfg = players[p];
                        cfg.configured = true;
                        cfg.connected = true;
                        cfg.deviceDescriptor = usbKey;
                        cfg.liveDescriptor = usbKey;
                        cfg.deviceName = (devName != null && !devName.isEmpty()) ? devName : "USB Dance Pad";
                        cfg.vendorId = vid;
                        cfg.productId = pid;
                        for (int k = 0; k < ACTION_COUNT; k++) cfg.bindings[k] = learned[k].copy();
                        save();
                        out[p] = a;
                        return out;
                    }
                }
            }
        }

        // 4. Fallback default controller key mapping
        int defAct = mapDefaultControllerKey(keyCode);
        if (defAct >= 0) {
            int target = (players[0].configured && players[0].liveDescriptor != null
                    && !players[0].liveDescriptor.equals(usbKey)) ? 1 : 0;
            out[target] = defAct;
        }
        return out;
    }

    private Binding[] loadModelProfileBindingsByMeta(int vid, int pid, String name) {
        if (prefs == null) return null;
        String[] keys = {modelKey(vid, pid, name), modelKey(0, 0, name)};
        for (String k : keys) {
            if (k.isEmpty()) continue;
            String pfx = "model_" + k + "_";
            if (!prefs.getBoolean(pfx + "saved", false)) continue;
            Binding[] bs = new Binding[ACTION_COUNT];
            for (int a = 0; a < ACTION_COUNT; a++) {
                bs[a] = Binding.deserialize(prefs.getString(pfx + "b" + a, ""));
            }
            if (bs[ACTION_LEFT].isBound() && bs[ACTION_DOWN].isBound()
                    && bs[ACTION_UP].isBound() && bs[ACTION_RIGHT].isBound()) {
                return bs;
            }
        }
        return null;
    }

    /** Marks any direct-USB-bound players as connected when UsbHidMatDriver has active handles open. */
    public synchronized void syncDirectUsbKeys(List<String> activeUsbKeys) {
        if (activeUsbKeys == null || activeUsbKeys.isEmpty()) return;
        Set<String> claimed = new HashSet<>();
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (activeUsbKeys.contains(cfg.liveDescriptor) && !claimed.contains(cfg.liveDescriptor)) {
                cfg.connected = true;
                claimed.add(cfg.liveDescriptor);
            }
        }
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (cfg.liveDescriptor != null && claimed.contains(cfg.liveDescriptor)) continue;
            for (String uk : activeUsbKeys) {
                if (!claimed.contains(uk)) {
                    cfg.liveDescriptor = uk;
                    cfg.connected = true;
                    claimed.add(uk);
                    break;
                }
            }
        }
    }

    public void bindAction(int playerIdx, int action, InputDevice dev, int type, int code, int axisDir) {
        PlayerPadConfig cfg = players[playerIdx];
        if (dev != null) {
            if (cfg.deviceDescriptor == null || cfg.deviceDescriptor.isEmpty() || action == ACTION_LEFT) {
                String desc = safeDescriptor(dev);
                cfg.deviceDescriptor = desc;
                cfg.liveDescriptor = desc;
                cfg.connected = true;
                cfg.deviceName = dev.getName() != null ? dev.getName() : "USB Dance Pad";
                cfg.vendorId = dev.getVendorId();
                cfg.productId = dev.getProductId();
            }
        }
        cfg.bindings[action] = new Binding(type, code, axisDir, formatBinding(type, code, axisDir));
        if (cfg.hasAllArrowsBound()) {
            cfg.configured = true;
        }
        save();
    }

    // ---- Learned Device-Model Profiles (map ONE L-TEK mat -> auto-maps any 2nd identical mat!) ----

    private static String modelKey(int vid, int pid, String name) {
        if (vid != 0 && pid != 0) {
            return "vp_" + vid + "_" + pid;
        }
        if (name != null && !name.trim().isEmpty()) {
            return "nm_" + name.trim().toLowerCase().replaceAll("[^a-z0-9]+", "_");
        }
        return "";
    }

    private void saveModelProfile(PlayerPadConfig cfg) {
        if (prefs == null || cfg == null || !cfg.hasAllArrowsBound()) return;
        String key = modelKey(cfg.vendorId, cfg.productId, cfg.deviceName);
        if (key.isEmpty()) return;
        SharedPreferences.Editor ed = prefs.edit();
        String pfx = "model_" + key + "_";
        ed.putBoolean(pfx + "saved", true);
        ed.putString(pfx + "name", cfg.deviceName != null ? cfg.deviceName : "USB Dance Pad");
        ed.putInt(pfx + "vid", cfg.vendorId);
        ed.putInt(pfx + "pid", cfg.productId);
        for (int a = 0; a < ACTION_COUNT; a++) {
            ed.putString(pfx + "b" + a, cfg.bindings[a].serialize());
        }
        // Also save by normalized device name as a secondary lookup if VID/PID was present
        if (cfg.deviceName != null && !cfg.deviceName.trim().isEmpty()) {
            String nKey = modelKey(0, 0, cfg.deviceName);
            if (!nKey.isEmpty() && !nKey.equals(key)) {
                String npfx = "model_" + nKey + "_";
                ed.putBoolean(npfx + "saved", true);
                ed.putString(npfx + "name", cfg.deviceName);
                ed.putInt(npfx + "vid", cfg.vendorId);
                ed.putInt(npfx + "pid", cfg.productId);
                for (int a = 0; a < ACTION_COUNT; a++) {
                    ed.putString(npfx + "b" + a, cfg.bindings[a].serialize());
                }
            }
        }
        ed.apply();
    }

    private Binding[] loadModelProfileBindings(InputDevice dev) {
        if (prefs == null || dev == null || dev.isVirtual()) return null;
        String[] keys = {
                modelKey(dev.getVendorId(), dev.getProductId(), dev.getName()),
                modelKey(0, 0, dev.getName())
        };
        for (String k : keys) {
            if (k.isEmpty()) continue;
            String pfx = "model_" + k + "_";
            if (!prefs.getBoolean(pfx + "saved", false)) continue;
            Binding[] bs = new Binding[ACTION_COUNT];
            for (int a = 0; a < ACTION_COUNT; a++) {
                bs[a] = Binding.deserialize(prefs.getString(pfx + "b" + a, ""));
            }
            if (bs[ACTION_LEFT].isBound() && bs[ACTION_DOWN].isBound()
                    && bs[ACTION_UP].isBound() && bs[ACTION_RIGHT].isBound()) {
                return bs;
            }
        }
        return null;
    }

    /** Copies the learned layout for a connected device into playerIdx (returns true on success). */
    public boolean applyLearnedProfileToPlayer(int playerIdx, InputDevice dev, Binding[] learned) {
        if (playerIdx < 0 || playerIdx > 1 || dev == null || learned == null) return false;
        PlayerPadConfig cfg = players[playerIdx];
        String desc = safeDescriptor(dev);
        cfg.configured = true;
        cfg.connected = true;
        cfg.deviceDescriptor = desc;
        cfg.liveDescriptor = desc;
        cfg.deviceName = dev.getName() != null ? dev.getName() : "USB Dance Pad";
        cfg.vendorId = dev.getVendorId();
        cfg.productId = dev.getProductId();
        for (int a = 0; a < ACTION_COUNT; a++) {
            cfg.bindings[a] = learned[a].copy();
        }
        save();
        return true;
    }

    /** Copies the OTHER player's configured layout onto playerIdx (1-tap helper for 2 identical L-TEK mats!). */
    public boolean copyLayoutFromOtherPlayer(int targetPlayerIdx) {
        int srcIdx = 1 - targetPlayerIdx;
        PlayerPadConfig src = players[srcIdx];
        if (!src.configured || !src.hasAllArrowsBound()) return false;
        PlayerPadConfig dst = players[targetPlayerIdx];

        // Try to grab an unclaimed connected device matching src's model first
        InputDevice matchedDev = null;
        List<InputDevice> all = listRealInputDevicesSorted();
        String srcDesc = !src.liveDescriptor.isEmpty() ? src.liveDescriptor : src.deviceDescriptor;
        for (InputDevice d : all) {
            String desc = safeDescriptor(d);
            if (desc.equals(srcDesc)) continue;
            if (matchesModel(d, src.vendorId, src.productId, src.deviceName)
                    && deviceSupportsBindings(d, src.bindings)) {
                matchedDev = d;
                break;
            }
        }
        for (int a = 0; a < ACTION_COUNT; a++) {
            dst.bindings[a] = src.bindings[a].copy();
        }
        dst.configured = true;
        if (matchedDev != null) {
            String desc = safeDescriptor(matchedDev);
            dst.deviceDescriptor = desc;
            dst.liveDescriptor = desc;
            dst.deviceName = matchedDev.getName() != null ? matchedDev.getName() : src.deviceName;
            dst.vendorId = matchedDev.getVendorId();
            dst.productId = matchedDev.getProductId();
            dst.connected = true;
        } else {
            dst.deviceDescriptor = "";
            dst.liveDescriptor = "";
            dst.deviceName = src.deviceName;
            dst.vendorId = src.vendorId;
            dst.productId = src.productId;
            dst.connected = false;
        }
        save();
        return true;
    }

    // ---- Smart Composite-USB Auto-Scanner & Dock Re-Association ----

    /**
     * Scans all connected USB/Bluetooth InputDevices, re-associates saved P1/P2 pads whose USB hub
     * descriptors changed after dock/HDMI reconnect, filters out dummy composite sub-interfaces using
     * InputDevice.hasKeys()/getMotionRange(), and auto-maps an unconfigured 2nd pad if it matches a
     * previously learned device model (like a 2nd L-TEK mat)!
     */
    public synchronized ScanResult rescanConnectedPads() {
        ScanResult res = new ScanResult();
        boolean prevConn0 = players[0].connected;
        boolean prevConn1 = players[1].connected;
        String prevLive0 = players[0].liveDescriptor;
        String prevLive1 = players[1].liveDescriptor;

        List<InputDevice> realDevs = listRealInputDevicesSorted();
        UsbDebugLog.log("rescanConnectedPads(): realInputDevs=" + realDevs.size()
                + " P1(cfg=" + players[0].configured + ",vid=0x" + Integer.toHexString(players[0].vendorId)
                + ",pid=0x" + Integer.toHexString(players[0].productId) + ",desc=" + players[0].deviceDescriptor + ")"
                + " P2(cfg=" + players[1].configured + ",vid=0x" + Integer.toHexString(players[1].vendorId)
                + ",pid=0x" + Integer.toHexString(players[1].productId) + ",desc=" + players[1].deviceDescriptor + ")");
        for (InputDevice d : realDevs) {
            UsbDebugLog.log("  INPUT id=" + d.getId() + " name='" + d.getName() + "'"
                    + " vid=0x" + Integer.toHexString(d.getVendorId())
                    + " pid=0x" + Integer.toHexString(d.getProductId())
                    + " src=0x" + Integer.toHexString(d.getSources())
                    + " desc=" + safeDescriptor(d));
        }
        Set<String> claimed = new HashSet<>();
        players[0].connected = false;
        players[1].connected = false;
        boolean needSave = false;

        // Pass 1: Keep exact saved descriptors that are already online right now
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            String want = !cfg.deviceDescriptor.isEmpty() ? cfg.deviceDescriptor : cfg.liveDescriptor;
            if (want == null || want.isEmpty()) continue;
            for (InputDevice d : realDevs) {
                String desc = safeDescriptor(d);
                if (desc.equals(want) && !claimed.contains(desc)) {
                    cfg.liveDescriptor = desc;
                    cfg.connected = true;
                    claimed.add(desc);
                    break;
                }
            }
        }

        // Pass 2: Re-associate configured pads whose USB descriptor changed (e.g., plugged back into TV HDMI dock!)
        // Priority 2a: Exact VID/PID + interface actually supports bound keys/axes (filters composite L-TEK sub-interfaces!)
        // Priority 2b: Matching device name + interface supports bound keys/axes
        // Priority 2c: Exact VID/PID + general keyboard/gamepad capability
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured || cfg.connected) continue;

            InputDevice pick = findBestUnclaimedMatch(realDevs, claimed, cfg.vendorId, cfg.productId, cfg.deviceName, cfg.bindings);
            if (pick != null) {
                String desc = safeDescriptor(pick);
                cfg.liveDescriptor = desc;
                cfg.deviceDescriptor = desc; // Remember the dock's new port descriptor!
                cfg.connected = true;
                claimed.add(desc);
                needSave = true;
                android.util.Log.i("YTDDR_PAD", "Auto-rebound P" + (p + 1) + " (" + cfg.deviceName
                        + ") to live USB descriptor=" + desc);
            }
        }

        // Pass 3: If a player slot is unconfigured AND an unclaimed connected pad matches a LEARNED model profile
        // (e.g., plugging in a 2nd L-TEK mat after mapping P1 once!), auto-map it seamlessly!
        String autoMapMsg = null;
        for (int p = 0; p < 2; p++) {
            if (players[p].configured) continue;
            for (InputDevice d : realDevs) {
                String desc = safeDescriptor(d);
                if (claimed.contains(desc)) continue;
                Binding[] learned = loadModelProfileBindings(d);
                if (learned != null && deviceSupportsBindings(d, learned)) {
                    applyLearnedProfileToPlayer(p, d, learned);
                    claimed.add(desc);
                    res.autoMappedAny = true;
                    needSave = true;
                    String nm = d.getName() != null ? d.getName() : "USB Pad";
                    autoMapMsg = "Auto-mapped P" + (p + 1) + " from learned " + nm + " profile!";
                    android.util.Log.i("YTDDR_PAD", autoMapMsg + " desc=" + desc);
                    break;
                }
            }
        }

        if (needSave) {
            save();
        }

        res.connectedCount = (players[0].connected ? 1 : 0) + (players[1].connected ? 1 : 0);
        UsbDebugLog.log("rescanConnectedPads() RESULT: P1(conn=" + players[0].connected + ",live=" + players[0].liveDescriptor
                + ") P2(conn=" + players[1].connected + ",live=" + players[1].liveDescriptor + ")");
        res.stateChanged = (players[0].connected != prevConn0) || (players[1].connected != prevConn1)
                || !safeStr(players[0].liveDescriptor).equals(safeStr(prevLive0))
                || !safeStr(players[1].liveDescriptor).equals(safeStr(prevLive1))
                || res.autoMappedAny;

        if (autoMapMsg != null) {
            res.summaryToast = autoMapMsg;
        } else if (res.stateChanged && res.connectedCount > 0) {
            if (players[0].connected && players[1].connected) {
                res.summaryToast = "USB Pads Ready: P1 + P2 (" + shortName(players[0].deviceName) + ")";
            } else if (players[0].connected) {
                res.summaryToast = "P1 Pad Connected: " + shortName(players[0].deviceName);
            } else {
                res.summaryToast = "P2 Pad Connected: " + shortName(players[1].deviceName);
            }
        }
        return res;
    }

    private static InputDevice findBestUnclaimedMatch(List<InputDevice> realDevs, Set<String> claimed,
                                                      int vid, int pid, String name, Binding[] bindings) {
        // Tier 1: Same VID/PID + interface literally supports these exact bound keys/axes
        if (vid != 0 && pid != 0) {
            for (InputDevice d : realDevs) {
                if (claimed.contains(safeDescriptor(d))) continue;
                if (d.getVendorId() == vid && d.getProductId() == pid && deviceSupportsBindings(d, bindings)) {
                    return d;
                }
            }
        }
        // Tier 2: Same device name + interface literally supports these exact bound keys/axes
        if (name != null && !name.trim().isEmpty()) {
            for (InputDevice d : realDevs) {
                if (claimed.contains(safeDescriptor(d))) continue;
                if (namesMatch(d.getName(), name) && deviceSupportsBindings(d, bindings)) {
                    return d;
                }
            }
        }
        // Tier 3: Same VID/PID + matching input class (keyboard vs gamepad)
        if (vid != 0 && pid != 0) {
            boolean wantAxis = hasAnyBindingType(bindings, TYPE_AXIS);
            boolean wantKey = hasAnyBindingType(bindings, TYPE_KEY);
            for (InputDevice d : realDevs) {
                if (claimed.contains(safeDescriptor(d))) continue;
                if (d.getVendorId() == vid && d.getProductId() == pid) {
                    int src = d.getSources();
                    boolean isJoy = (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                            || (src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD;
                    boolean isKbd = (src & InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD;
                    if ((wantAxis && isJoy) || (wantKey && (isKbd || isJoy))) {
                        return d;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Accurately identifies WHICH interface of a composite USB device (like an L-TEK mat that exposes
     * Keyboard + Joystick + ConsumerControl under the same VID:PID) actually generates the bound inputs!
     */
    private static boolean deviceSupportsBindings(InputDevice dev, Binding[] bindings) {
        if (dev == null || dev.isVirtual() || bindings == null) return false;
        List<Integer> keys = new ArrayList<>();
        List<Integer> axes = new ArrayList<>();
        for (int a = 0; a < ACTION_COUNT; a++) {
            Binding b = bindings[a];
            if (b == null || !b.isBound()) continue;
            if (b.type == TYPE_KEY) keys.add(b.code);
            else if (b.type == TYPE_AXIS) axes.add(b.code);
        }
        boolean keyOk = keys.isEmpty();
        if (!keys.isEmpty()) {
            try {
                int[] arr = new int[keys.size()];
                for (int i = 0; i < keys.size(); i++) arr[i] = keys.get(i);
                boolean[] has = dev.hasKeys(arr);
                int hits = 0;
                for (boolean h : has) if (h) hits++;
                keyOk = (hits >= Math.min(2, arr.length));
            } catch (Throwable ignored) {
                int src = dev.getSources();
                keyOk = ((src & InputDevice.SOURCE_KEYBOARD) != 0 || (src & InputDevice.SOURCE_GAMEPAD) != 0);
            }
        }
        boolean axisOk = axes.isEmpty();
        if (!axes.isEmpty()) {
            int hits = 0;
            for (int ax : axes) {
                if (dev.getMotionRange(ax) != null) hits++;
            }
            axisOk = (hits >= 1);
        }
        return keyOk && axisOk;
    }

    private static boolean hasAnyBindingType(Binding[] bindings, int type) {
        if (bindings == null) return false;
        for (Binding b : bindings) if (b != null && b.type == type) return true;
        return false;
    }

    private static boolean matchesModel(InputDevice dev, int vid, int pid, String name) {
        if (dev == null || dev.isVirtual()) return false;
        if (vid != 0 && pid != 0 && dev.getVendorId() == vid && dev.getProductId() == pid) return true;
        return namesMatch(dev.getName(), name);
    }

    private static boolean namesMatch(String a, String b) {
        if (a == null || b == null) return false;
        String na = a.trim().toLowerCase();
        String nb = b.trim().toLowerCase();
        return !na.isEmpty() && na.equals(nb);
    }

    private static boolean isDescriptorOnline(String desc) {
        if (desc == null || desc.isEmpty()) return false;
        int[] ids = InputDevice.getDeviceIds();
        if (ids == null) return false;
        for (int id : ids) {
            InputDevice d = InputDevice.getDevice(id);
            if (d != null && !d.isVirtual() && desc.equals(safeDescriptor(d))) return true;
        }
        return false;
    }

    private static List<InputDevice> listRealInputDevicesSorted() {
        List<InputDevice> out = new ArrayList<>();
        int[] ids = InputDevice.getDeviceIds();
        if (ids == null) return out;
        for (int id : ids) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null || d.isVirtual()) continue;
            int src = d.getSources();
            boolean usable = (src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                    || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                    || (src & InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD
                    || (src & InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD;
            if (usable) out.add(d);
        }
        // Deterministic ordering by USB descriptor then ID so P1/P2 port order stays rock-solid across reconnects
        Collections.sort(out, new Comparator<InputDevice>() {
            @Override
            public int compare(InputDevice a, InputDevice b) {
                int c = safeDescriptor(a).compareTo(safeDescriptor(b));
                return (c != 0) ? c : Integer.compare(a.getId(), b.getId());
            }
        });
        return out;
    }

    private static String safeDescriptor(InputDevice dev) {
        if (dev == null) return "";
        String d = dev.getDescriptor();
        return (d != null && !d.isEmpty()) ? d : ("id:" + dev.getId());
    }

    private static String safeStr(String s) {
        return s != null ? s : "";
    }

    private static String shortName(String name) {
        if (name == null || name.isEmpty()) return "USB Pad";
        return name.length() > 20 ? name.substring(0, 18) + ".." : name;
    }

    /** Returns true if dev explicitly matches player p's live-bound descriptor. */
    public boolean isExactBoundDevice(InputDevice dev, int p) {
        if (dev == null || dev.isVirtual() || p < 0 || p > 1) return false;
        PlayerPadConfig cfg = players[p];
        if (!cfg.configured) return false;
        String desc = safeDescriptor(dev);
        if (desc.isEmpty()) return false;
        if (!cfg.liveDescriptor.isEmpty() && cfg.liveDescriptor.equals(desc)) return true;
        if (!cfg.deviceDescriptor.isEmpty() && cfg.deviceDescriptor.equals(desc)) return true;
        return false;
    }

    /**
     * Resolve which player(s) and action match an incoming KeyEvent.
     * Self-healing: if a known USB pad was just docked and fires before a scheduled rescan completes,
     * this immediately claims its new descriptor for the matching disconnected player on the VERY FIRST PRESS!
     */
    public synchronized int[] resolveKey(KeyEvent ev) {
        int[] out = {-1, -1};
        if (ev == null) return out;
        int code = ev.getKeyCode();
        InputDevice dev = ev.getDevice();
        String desc = safeDescriptor(dev);

        // 1. Exact live/saved descriptor match (one physical device belongs to AT MOST ONE player!)
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (isExactBoundDevice(dev, p)) {
                cfg.liveDescriptor = desc;
                cfg.connected = true;
                for (int a = 0; a < ACTION_COUNT; a++) {
                    Binding b = cfg.bindings[a];
                    if (b.type == TYPE_KEY && b.code == code) {
                        out[p] = a;
                        break;
                    }
                }
                // Never fall through to the other player or default controller bindings!
                return out;
            }
        }

        // 2. Self-healing first-step attach: dev isn't claimed by either player yet — if it matches a
        // configured player's model (VID:PID or Name) whose previous descriptor is offline AND emits
        // one of that player's bound keys, instantly lock dev to that player right now!
        if (dev != null && !dev.isVirtual() && !desc.isEmpty()) {
            for (int p = 0; p < 2; p++) {
                PlayerPadConfig cfg = players[p];
                if (!cfg.configured) continue;
                boolean alreadyOnlineElsewhere = cfg.connected && isDescriptorOnline(cfg.liveDescriptor)
                        && !cfg.liveDescriptor.equals(desc);
                if (alreadyOnlineElsewhere) continue;
                if (!matchesModel(dev, cfg.vendorId, cfg.productId, cfg.deviceName)) continue;
                for (int a = 0; a < ACTION_COUNT; a++) {
                    Binding b = cfg.bindings[a];
                    if (b.type == TYPE_KEY && b.code == code) {
                        cfg.liveDescriptor = desc;
                        cfg.deviceDescriptor = desc;
                        cfg.connected = true;
                        save();
                        android.util.Log.i("YTDDR_PAD", "Self-healed P" + (p + 1) + " on first keypress -> " + desc);
                        out[p] = a;
                        return out;
                    }
                }
            }

            // 3. Auto-map an unconfigured player slot on first press from a learned model profile!
            Binding[] learned = loadModelProfileBindings(dev);
            if (learned != null) {
                for (int p = 0; p < 2; p++) {
                    if (players[p].configured) continue;
                    for (int a = 0; a < ACTION_COUNT; a++) {
                        if (learned[a].type == TYPE_KEY && learned[a].code == code) {
                            applyLearnedProfileToPlayer(p, dev, learned);
                            out[p] = a;
                            return out;
                        }
                    }
                }
            }
        }

        // 4. Fallback for keyboard-mode mats with distinct bound keys (e.g. P1=QWE/ASD, P2=UIO/JKL)
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            for (int a = 0; a < ACTION_COUNT; a++) {
                Binding b = cfg.bindings[a];
                if (b.type == TYPE_KEY && b.code == code) {
                    if (!cfg.connected && dev != null && !dev.isVirtual() && !desc.isEmpty()) {
                        cfg.liveDescriptor = desc;
                        cfg.deviceDescriptor = desc;
                        cfg.connected = true;
                        save();
                    }
                    out[p] = a;
                    return out;
                }
            }
        }

        // 5. Default controller / keyboard support (only for genuinely unconfigured devices!)
        int defaultAction = mapDefaultControllerKey(code);
        if (defaultAction >= 0) {
            int target = pickDefaultPlayerForDevice(dev, desc, code);
            out[target] = defaultAction;
        }
        return out;
    }

    /**
     * Resolve which player(s) and action match an axis deflection (for USB pads reporting HAT/XY axes).
     * Includes the exact same composite-safe descriptor isolation + self-healing first-step attach!
     */
    public synchronized int[] resolveAxis(InputDevice dev, int axis, int dir) {
        int[] out = {-1, -1};
        if (dir == 0) return out;
        String desc = safeDescriptor(dev);

        // 1. Exact live/saved descriptor match
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (isExactBoundDevice(dev, p)) {
                cfg.liveDescriptor = desc;
                cfg.connected = true;
                for (int a = 0; a < ACTION_COUNT; a++) {
                    Binding b = cfg.bindings[a];
                    if (b.type == TYPE_AXIS && b.code == axis && b.axisDir == dir) {
                        out[p] = a;
                        break;
                    }
                }
                return out;
            }
        }

        // 2. Self-healing first-step attach on axis input
        if (dev != null && !dev.isVirtual() && !desc.isEmpty()) {
            for (int p = 0; p < 2; p++) {
                PlayerPadConfig cfg = players[p];
                if (!cfg.configured) continue;
                boolean alreadyOnlineElsewhere = cfg.connected && isDescriptorOnline(cfg.liveDescriptor)
                        && !cfg.liveDescriptor.equals(desc);
                if (alreadyOnlineElsewhere) continue;
                if (!matchesModel(dev, cfg.vendorId, cfg.productId, cfg.deviceName)) continue;
                for (int a = 0; a < ACTION_COUNT; a++) {
                    Binding b = cfg.bindings[a];
                    if (b.type == TYPE_AXIS && b.code == axis && b.axisDir == dir) {
                        cfg.liveDescriptor = desc;
                        cfg.deviceDescriptor = desc;
                        cfg.connected = true;
                        save();
                        out[p] = a;
                        return out;
                    }
                }
            }

            // 3. Auto-map an unconfigured player slot on first axis press from a learned model profile!
            Binding[] learned = loadModelProfileBindings(dev);
            if (learned != null) {
                for (int p = 0; p < 2; p++) {
                    if (players[p].configured) continue;
                    for (int a = 0; a < ACTION_COUNT; a++) {
                        if (learned[a].type == TYPE_AXIS && learned[a].code == axis && learned[a].axisDir == dir) {
                            applyLearnedProfileToPlayer(p, dev, learned);
                            out[p] = a;
                            return out;
                        }
                    }
                }
            }
        }

        // Default controller HAT / primary stick support ONLY for unconfigured devices
        boolean isHat = (axis == MotionEvent.AXIS_HAT_X || axis == MotionEvent.AXIS_HAT_Y);
        if (!isHat && players[0].configured) {
            return out;
        }
        int defAct = -1;
        if (axis == MotionEvent.AXIS_HAT_X || axis == MotionEvent.AXIS_X) {
            defAct = (dir < 0) ? ACTION_LEFT : ACTION_RIGHT;
        } else if (axis == MotionEvent.AXIS_HAT_Y || axis == MotionEvent.AXIS_Y) {
            defAct = (dir < 0) ? ACTION_UP : ACTION_DOWN;
        }
        if (defAct >= 0) {
            int target = pickDefaultPlayerForDevice(dev, desc, 0);
            out[target] = defAct;
        }
        return out;
    }

    private int pickDefaultPlayerForDevice(InputDevice dev, String desc, int keyCode) {
        if (keyCode == KeyEvent.KEYCODE_J || keyCode == KeyEvent.KEYCODE_K
                || keyCode == KeyEvent.KEYCODE_I || keyCode == KeyEvent.KEYCODE_L) {
            return 1;
        }
        if (players[0].configured && !players[0].liveDescriptor.isEmpty()
                && !desc.isEmpty() && !players[0].liveDescriptor.equals(desc)) {
            return 1;
        }
        if (dev != null && !desc.isEmpty()) {
            List<String> gamepads = listConnectedPadDescriptors();
            if (gamepads.size() >= 2 && desc.equals(gamepads.get(1)) && !players[1].configured) {
                return 1;
            }
        }
        return 0;
    }

    public boolean isBoundPadDevice(InputDevice dev) {
        if (dev == null || dev.isVirtual()) return false;
        String desc = safeDescriptor(dev);
        for (int p = 0; p < 2; p++) {
            PlayerPadConfig cfg = players[p];
            if (!cfg.configured) continue;
            if (!cfg.liveDescriptor.isEmpty() && cfg.liveDescriptor.equals(desc)) return true;
            if (!cfg.deviceDescriptor.isEmpty() && cfg.deviceDescriptor.equals(desc)) return true;
            if (matchesModel(dev, cfg.vendorId, cfg.productId, cfg.deviceName)) return true;
        }
        return loadModelProfileBindings(dev) != null;
    }

    public static boolean isHardwarePadOrGamepadKey(KeyEvent ev) {
        if (ev == null) return false;
        int code = ev.getKeyCode();
        if (KeyEvent.isGamepadButton(code)) return true;
        int src = ev.getSource();
        if ((src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD) return true;
        if ((src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) return true;
        InputDevice dev = ev.getDevice();
        if (dev != null && !dev.isVirtual()) {
            int ds = dev.getSources();
            if ((ds & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                    || (ds & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) {
                return true;
            }
        }
        return false;
    }

    public static int mapDefaultControllerKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_BUTTON_Y:
            case KeyEvent.KEYCODE_BUTTON_1:
            case KeyEvent.KEYCODE_A:
            case KeyEvent.KEYCODE_J:
                return ACTION_LEFT;

            case KeyEvent.KEYCODE_DPAD_DOWN:
            case KeyEvent.KEYCODE_BUTTON_B:
            case KeyEvent.KEYCODE_BUTTON_2:
            case KeyEvent.KEYCODE_S:
            case KeyEvent.KEYCODE_K:
                return ACTION_DOWN;

            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_BUTTON_X:
            case KeyEvent.KEYCODE_BUTTON_3:
            case KeyEvent.KEYCODE_W:
            case KeyEvent.KEYCODE_I:
                return ACTION_UP;

            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_BUTTON_4:
            case KeyEvent.KEYCODE_D:
            case KeyEvent.KEYCODE_L:
                return ACTION_RIGHT;

            case KeyEvent.KEYCODE_BUTTON_START:
            case KeyEvent.KEYCODE_BUTTON_10:
            case KeyEvent.KEYCODE_ENTER:
                return ACTION_START;

            case KeyEvent.KEYCODE_BUTTON_SELECT:
            case KeyEvent.KEYCODE_BUTTON_9:
            case KeyEvent.KEYCODE_ESCAPE:
                return ACTION_BACK;

            default:
                return -1;
        }
    }

    public static List<String> listConnectedPadDescriptors() {
        List<String> out = new ArrayList<>();
        int[] ids = InputDevice.getDeviceIds();
        if (ids == null) return out;
        for (int id : ids) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null || d.isVirtual()) continue;
            int src = d.getSources();
            boolean isPad = (src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                    || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK;
            if (isPad) {
                String desc = safeDescriptor(d);
                if (!out.contains(desc)) out.add(desc);
            }
        }
        return out;
    }

    public static List<String> listConnectedPadNames() {
        List<String> out = new ArrayList<>();
        int[] ids = InputDevice.getDeviceIds();
        if (ids == null) return out;
        for (int id : ids) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null || d.isVirtual()) continue;
            int src = d.getSources();
            boolean isPad = (src & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                    || (src & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK;
            if (isPad && d.getName() != null) {
                out.add(d.getName());
            }
        }
        return out;
    }

    public static String formatBinding(int type, int code, int axisDir) {
        if (type == TYPE_KEY) {
            String raw = KeyEvent.keyCodeToString(code);
            if (raw.startsWith("KEYCODE_")) raw = raw.substring(8);
            return raw.replace('_', ' ');
        } else if (type == TYPE_AXIS) {
            String ax = MotionEvent.axisToString(code);
            if (ax.startsWith("AXIS_")) ax = ax.substring(5);
            return ax + (axisDir < 0 ? " (-)" : " (+)");
        }
        return "UNBOUND";
    }

    public String getStartButtonLabel(int playerIdx) {
        if (playerIdx >= 0 && playerIdx < 2) {
            PlayerPadConfig cfg = players[playerIdx];
            if (cfg.configured && cfg.bindings[ACTION_START].isBound()) {
                return cfg.bindings[ACTION_START].label;
            }
        }
        return "START / ENTER";
    }

    public String getStatusSummary(int playerIdx) {
        PlayerPadConfig cfg = players[playerIdx];
        if (cfg.configured) {
            String name = cfg.deviceName;
            if (name.length() > 20) name = name.substring(0, 18) + "..";
            return (cfg.connected ? "● " : "○ ") + name;
        }
        return (playerIdx == 0) ? "Controller / Touch (Default)" : "2nd Controller / Touch";
    }

    public String getConnectionSubLabel(int playerIdx) {
        PlayerPadConfig cfg = players[playerIdx];
        if (cfg.configured) {
            return cfg.connected ? "● CONNECTED & READY" : "○ SAVED • WAITING FOR USB";
        }
        int other = 1 - playerIdx;
        if (players[other].configured) {
            return "TAP TO MAP (OR AUTO-COPY P" + (other + 1) + ")";
        }
        return "TAP TO MAP DANCE PAD";
    }
}
