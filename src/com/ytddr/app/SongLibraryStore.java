package com.ytddr.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Local Storage Manager for:
 *  1. Saved YouTube Songs & Step Charts (offline instant replay!)
 *  2. Persistent High Scores & Grades (F..A++/S) per (songId, difficulty)
 */
public final class SongLibraryStore {

    public static final class SavedSongEntry {
        public String songId;
        public String title;
        public String artist;
        public String youtubeUrl;
        public String audioPath;
        public float bpm;
        public float durationSec;
        public int savedDifficulty;
        public long savedAtMs;
        public boolean isBuiltIn;
    }

    public static final class HighScoreEntry {
        public String songId;
        public int difficulty;
        public int score;
        public String grade = "-";
        public float accuracyPct;
        public int maxCombo;
        public String winnerTag = "P1";
    }

    private static final String SCORE_PREFS = "ytddr_high_scores_v1";
    private File savedRoot;
    private File cacheRoot;
    private SharedPreferences scorePrefs;

    public void attach(Context ctx) {
        File base = ctx.getApplicationContext().getFilesDir();
        savedRoot = new File(base, "saved_songs");
        cacheRoot = new File(ctx.getApplicationContext().getCacheDir(), "audio_cache");
        if (!savedRoot.exists()) savedRoot.mkdirs();
        if (!cacheRoot.exists()) cacheRoot.mkdirs();
        scorePrefs = ctx.getApplicationContext().getSharedPreferences(SCORE_PREFS, Context.MODE_PRIVATE);
    }

    public File getCacheDir() {
        return cacheRoot;
    }

    /** Creates/returns a permanent local directory for an imported audio file so it never depends on external URI permissions. */
    public File allocateLocalSongFile(String songId, String ext) {
        if (savedRoot == null) return null;
        File dir = new File(savedRoot, sanitize(songId));
        if (!dir.exists()) dir.mkdirs();
        String cleanExt = (ext != null && ext.startsWith(".")) ? ext.toLowerCase() : ("." + (ext != null ? ext.toLowerCase() : "mp3"));
        return new File(dir, "audio" + cleanExt);
    }

    /** Save a built song + its audio file + chart JSON permanently to local storage */
    public boolean saveSongAndChart(StepChart chart) {
        if (savedRoot == null || chart == null || chart.songId == null || chart.songId.isEmpty()) return false;
        try {
            File dir = new File(savedRoot, sanitize(chart.songId));
            if (!dir.exists()) dir.mkdirs();

            // Copy audio into permanent local song directory if currently in cache
            if (chart.audioPath != null && !chart.audioPath.isEmpty()) {
                File src = new File(chart.audioPath);
                if (src.exists()) {
                    String ext = src.getName().contains(".")
                            ? src.getName().substring(src.getName().lastIndexOf('.')) : ".m4a";
                    File dst = new File(dir, "audio" + ext);
                    if (!src.getAbsolutePath().equals(dst.getAbsolutePath())) {
                        copyFile(src, dst);
                    }
                    chart.audioPath = dst.getAbsolutePath();
                }
            }

            chart.isSavedLocally = true;
            File chartFile = new File(dir, "chart_d" + chart.difficulty + ".json");
            writeUtf8(chartFile, chart.toJson().toString());

            JSONObject meta = new JSONObject();
            meta.put("songId", chart.songId);
            meta.put("title", chart.title);
            meta.put("artist", chart.artist);
            meta.put("youtubeUrl", chart.youtubeUrl);
            meta.put("audioPath", chart.audioPath);
            meta.put("bpm", chart.bpm);
            meta.put("durationSec", chart.durationSec);
            meta.put("savedDifficulty", chart.difficulty);
            meta.put("savedAtMs", System.currentTimeMillis());
            meta.put("isBuiltIn", chart.isBuiltIn);
            writeUtf8(new File(dir, "meta.json"), meta.toString());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public List<SavedSongEntry> listSavedSongs() {
        List<SavedSongEntry> out = new ArrayList<>();
        if (savedRoot == null || !savedRoot.exists()) return out;
        File[] dirs = savedRoot.listFiles();
        if (dirs == null) return out;
        for (File d : dirs) {
            if (!d.isDirectory()) continue;
            File metaFile = new File(d, "meta.json");
            if (!metaFile.exists()) continue;
            try {
                JSONObject m = new JSONObject(readUtf8(metaFile));
                SavedSongEntry e = new SavedSongEntry();
                e.songId = m.optString("songId", d.getName());
                e.title = m.optString("title", "Saved Song");
                e.artist = m.optString("artist", "YouTube");
                e.youtubeUrl = m.optString("youtubeUrl", "");
                e.audioPath = m.optString("audioPath", "");
                e.bpm = (float) m.optDouble("bpm", 128.0);
                e.durationSec = (float) m.optDouble("durationSec", 60.0);
                e.savedDifficulty = m.optInt("savedDifficulty", 4);
                e.savedAtMs = m.optLong("savedAtMs", 0L);
                e.isBuiltIn = m.optBoolean("isBuiltIn", false);
                if (e.isBuiltIn || (e.songId != null && e.songId.startsWith("builtin_"))) {
                    continue;
                }
                if (!e.audioPath.isEmpty() && new File(e.audioPath).exists()) {
                    out.add(e);
                }
            } catch (Throwable ignored) {}
        }
        Collections.sort(out, (a, b) -> Long.compare(b.savedAtMs, a.savedAtMs));
        return out;
    }

    public StepChart loadSavedChart(String songId, int difficulty) {
        if (savedRoot == null || songId == null) return null;
        try {
            File dir = new File(savedRoot, sanitize(songId));
            File f = new File(dir, "chart_d" + difficulty + ".json");
            if (!f.exists()) return null;
            StepChart c = StepChart.fromJson(new JSONObject(readUtf8(f)));
            if (c.chartVersion < StepChart.CURRENT_CHART_VERSION) return null;
            return c;
        } catch (Throwable t) {
            return null;
        }
    }

    public void deleteSavedSong(String songId) {
        if (savedRoot == null || songId == null) return;
        File dir = new File(savedRoot, sanitize(songId));
        if (dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) for (File f : files) f.delete();
            dir.delete();
        }
    }

    // ---- High Score Persistence (per songId & difficulty) ----

    public HighScoreEntry getHighScore(String songId, int difficulty) {
        if (scorePrefs == null || songId == null) return null;
        String key = "hs_" + sanitize(songId) + "_d" + difficulty;
        String raw = scorePrefs.getString(key, null);
        if (raw == null) return null;
        try {
            JSONObject o = new JSONObject(raw);
            HighScoreEntry e = new HighScoreEntry();
            e.songId = songId;
            e.difficulty = difficulty;
            e.score = o.optInt("score", 0);
            e.grade = o.optString("grade", "-");
            e.accuracyPct = (float) o.optDouble("acc", 0.0);
            e.maxCombo = o.optInt("combo", 0);
            e.winnerTag = o.optString("who", "P1");
            return e;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Records score if it beats existing best. Returns true if NEW HIGH SCORE! */
    public boolean recordScore(String songId, int difficulty, int score, String grade,
                               float accuracyPct, int maxCombo, String winnerTag) {
        if (scorePrefs == null || songId == null) return false;
        HighScoreEntry prev = getHighScore(songId, difficulty);
        if (prev != null && score <= prev.score) return false;
        try {
            JSONObject o = new JSONObject();
            o.put("score", score);
            o.put("grade", grade);
            o.put("acc", accuracyPct);
            o.put("combo", maxCombo);
            o.put("who", winnerTag);
            String key = "hs_" + sanitize(songId) + "_d" + difficulty;
            scorePrefs.edit().putString(key, o.toString()).apply();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Returns best overall grade/score across all difficulties for a song */
    public HighScoreEntry getBestAnyDifficulty(String songId) {
        HighScoreEntry best = null;
        for (int d = 1; d <= 10; d++) {
            HighScoreEntry e = getHighScore(songId, d);
            if (e != null && (best == null || e.score > best.score)) best = e;
        }
        return best;
    }

    private static String sanitize(String s) {
        return s.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private static void copyFile(File src, File dst) throws Exception {
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[16384];
            int r;
            while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
        }
    }

    private static void writeUtf8(File f, String s) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(s.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String readUtf8(File f) throws Exception {
        byte[] data = new byte[(int) f.length()];
        try (FileInputStream fis = new FileInputStream(f)) {
            int off = 0, r;
            while (off < data.length && (r = fis.read(data, off, data.length - off)) != -1) off += r;
        }
        return new String(data, StandardCharsets.UTF_8);
    }
}
