package com.ytddr.app;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Lightweight persistent USB & Input diagnostic logger.
 * Writes both to Android logcat (tag "YTDDR_USB") and to
 * /Android/data/com.ytddr.app/files/usb_debug.log (auto-trimmed to ~128 KB)
 * so TV-dock USB sessions can be inspected cleanly after reconnecting ADB.
 */
public final class UsbDebugLog {

    private static final String TAG = "YTDDR_USB";
    private static final long MAX_BYTES = 128 * 1024L;
    private static final Object LOCK = new Object();
    private static File logFile;
    private static final SimpleDateFormat FMT = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);

    public static void init(Context ctx) {
        if (ctx == null) return;
        synchronized (LOCK) {
            File dir = ctx.getExternalFilesDir(null);
            if (dir == null) dir = ctx.getFilesDir();
            if (dir != null) {
                logFile = new File(dir, "usb_debug.log");
            }
        }
        log("=== DuckStep Duo USB Debug Session Started ===");
    }

    public static void log(String msg) {
        if (msg == null) return;
        Log.i(TAG, msg);
        synchronized (LOCK) {
            if (logFile == null) return;
            try {
                if (logFile.exists() && logFile.length() > MAX_BYTES) {
                    File old = new File(logFile.getParentFile(), "usb_debug.prev.log");
                    if (old.exists()) old.delete();
                    logFile.renameTo(old);
                }
                String line = FMT.format(new Date()) + " " + msg + "\n";
                try (FileOutputStream fos = new FileOutputStream(logFile, true)) {
                    fos.write(line.getBytes("UTF-8"));
                }
            } catch (Throwable ignored) {}
        }
    }

    public static String hex(byte[] buf, int len) {
        if (buf == null || len <= 0) return "";
        StringBuilder sb = new StringBuilder();
        int n = Math.min(len, 16);
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(' ');
            sb.append(String.format(Locale.US, "%02X", buf[i] & 0xFF));
        }
        return sb.toString();
    }
}
