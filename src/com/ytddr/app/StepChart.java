package com.ytddr.app;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Beat-synchronized 4-Panel Step Chart data model with JSON serialization for local storage.
 */
public final class StepChart {

    public static final int LANE_LEFT  = 0;
    public static final int LANE_DOWN  = 1;
    public static final int LANE_UP    = 2;
    public static final int LANE_RIGHT = 3;

    public static final class Note {
        public final int lane;           // 0=Left, 1=Down, 2=Up, 3=Right
        public final float timeSec;      // Exact target hit timestamp in seconds
        public final float holdSec;      // 0 for tap note, >0 for freeze/hold note
        public final int subdivision;    // 4=quarter, 8=eighth, 16=sixteenth (for classic rhythm arrow color!)
        public final boolean isJump;     // Part of a simultaneous 2-arrow jump

        public Note(int lane, float timeSec, float holdSec, int subdivision, boolean isJump) {
            this.lane = lane;
            this.timeSec = timeSec;
            this.holdSec = holdSec;
            this.subdivision = subdivision;
            this.isJump = isJump;
        }
    }

    public static final int CURRENT_CHART_VERSION = 2;

    public String songId = "";
    public String title = "Untitled Track";
    public String artist = "YouTube";
    public String youtubeUrl = "";
    public String audioPath = "";       // Local cached audio path (.m4a/.wav/.mp3)
    public boolean isBuiltIn = false;
    public boolean isSavedLocally = false;
    public int chartVersion = CURRENT_CHART_VERSION;

    public int difficulty = 4;          // 1..10
    public float bpm = 128f;
    public float beatOffsetSec = 0f;
    public float durationSec = 90f;
    public float scrollSpeedPxPerSec = 420f;

    public final List<Note> notes = new ArrayList<>();
    public float[] beatTimes = new float[0];
    public float[] beatEnergy = new float[0];

    public static String difficultyLabel(int diff) {
        if (diff <= 2) return "BEGINNER";
        if (diff <= 4) return "LIGHT";
        if (diff <= 6) return "STANDARD";
        if (diff <= 8) return "HEAVY";
        return "CHALLENGE";
    }

    public static int difficultyColor(int diff) {
        if (diff <= 2) return 0xFF38BDF8;
        if (diff <= 4) return 0xFF34D399;
        if (diff <= 6) return 0xFFFACC15;
        if (diff <= 8) return 0xFFFB7185;
        return 0xFFC084FC;
    }

    public JSONObject toJson() throws Exception {
        JSONObject o = new JSONObject();
        o.put("songId", songId);
        o.put("title", title);
        o.put("artist", artist);
        o.put("youtubeUrl", youtubeUrl);
        o.put("audioPath", audioPath);
        o.put("isBuiltIn", isBuiltIn);
        o.put("chartVersion", chartVersion);
        o.put("difficulty", difficulty);
        o.put("bpm", bpm);
        o.put("beatOffsetSec", beatOffsetSec);
        o.put("durationSec", durationSec);
        o.put("scrollSpeed", scrollSpeedPxPerSec);

        JSONArray arr = new JSONArray();
        for (Note n : notes) {
            JSONArray na = new JSONArray();
            na.put(n.lane);
            na.put(Math.round(n.timeSec * 1000f));
            na.put(Math.round(n.holdSec * 1000f));
            na.put(n.subdivision);
            na.put(n.isJump ? 1 : 0);
            arr.put(na);
        }
        o.put("notes", arr);

        JSONArray bt = new JSONArray();
        for (float v : beatTimes) bt.put(Math.round(v * 1000f));
        o.put("beatsMs", bt);

        JSONArray be = new JSONArray();
        for (float v : beatEnergy) be.put(Math.round(v * 1000f));
        o.put("energyM", be);
        return o;
    }

    public static StepChart fromJson(JSONObject o) throws Exception {
        StepChart c = new StepChart();
        c.songId = o.optString("songId", "");
        c.title = o.optString("title", "Saved Song");
        c.artist = o.optString("artist", "YouTube");
        c.youtubeUrl = o.optString("youtubeUrl", "");
        c.audioPath = o.optString("audioPath", "");
        c.isBuiltIn = o.optBoolean("isBuiltIn", false);
        c.isSavedLocally = true;
        c.chartVersion = o.optInt("chartVersion", 1);
        c.difficulty = o.optInt("difficulty", 4);
        c.bpm = (float) o.optDouble("bpm", 128.0);
        c.beatOffsetSec = (float) o.optDouble("beatOffsetSec", 0.0);
        c.durationSec = (float) o.optDouble("durationSec", 90.0);
        c.scrollSpeedPxPerSec = (float) o.optDouble("scrollSpeed", 420.0);

        JSONArray arr = o.optJSONArray("notes");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONArray na = arr.getJSONArray(i);
                int lane = na.getInt(0);
                float tSec = na.getInt(1) / 1000f;
                float hSec = na.getInt(2) / 1000f;
                int sub = na.length() > 3 ? na.getInt(3) : 4;
                boolean jump = na.length() > 4 && na.getInt(4) == 1;
                c.notes.add(new Note(lane, tSec, hSec, sub, jump));
            }
        }
        JSONArray bt = o.optJSONArray("beatsMs");
        if (bt != null) {
            c.beatTimes = new float[bt.length()];
            for (int i = 0; i < bt.length(); i++) c.beatTimes[i] = bt.getInt(i) / 1000f;
        }
        JSONArray be = o.optJSONArray("energyM");
        if (be != null) {
            c.beatEnergy = new float[be.length()];
            for (int i = 0; i < be.length(); i++) c.beatEnergy[i] = be.getInt(i) / 1000f;
        }
        return c;
    }
}
