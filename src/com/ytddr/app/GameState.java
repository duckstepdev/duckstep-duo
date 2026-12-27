package com.ytddr.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Centralized shared game state observed by TopStageView, BottomDeckView, and MainActivity.
 */
public final class GameState {

    public static final int SCREEN_HOME       = 0;
    public static final int SCREEN_PAD_CONFIG = 1;
    public static final int SCREEN_SETUP_HUB  = 2;
    public static final int SCREEN_BUILDING       = 3;
    public static final int SCREEN_PLAYING        = 4;
    public static final int SCREEN_RESULTS        = 5;
    public static final int SCREEN_SOUND_SETTINGS = 6;

    // Tabs inside SETUP_HUB
    public static final int HUB_YOUTUBE    = 0;
    public static final int HUB_DIFFICULTY = 1;
    public static final int HUB_CHARACTER  = 2;
    public static final int HUB_SAVED      = 3;
    public static final int HUB_TROPHIES   = 4;

    public int trophyScrollPage = 0;
    public int trophyFilterMode = 0; // 0 = All, 1 = Unlocked, 2 = Locked

    public int screen = SCREEN_HOME;
    public int hubTab = HUB_SAVED;
    public int homeFocusIdx = 0;               // 0 = PLAY, 1 = P1 PAD CONFIG, 2 = P2 PAD CONFIG

    // Arrow Lane Orientation (0=UP Classic, 1=DOWN Reverse, 2=LEFT Horizontal, 3=RIGHT Horizontal)
    public static final int LANE_UP    = 0;
    public static final int LANE_DOWN  = 1;
    public static final int LANE_LEFT  = 2;
    public static final int LANE_RIGHT = 3;
    public static final String[] LANE_ORIENT_SHORT = {"▲ UP", "▼ DOWN", "◀ LEFT", "▶ RIGHT"};
    public static final String[] LANE_ORIENT_NAMES = {"▲ UP (CLASSIC)", "▼ DOWN (REV)", "◀ LEFT (WIDE)", "▶ RIGHT (WIDE)"};

    // Lane Zoom / Sightline Look-Ahead Scale (smaller = zoomed out = MUCH longer visible lane ahead!)
    public static final float[] LANE_ZOOM_STEPS = {0.50f, 0.65f, 0.80f, 1.00f, 1.20f};
    public static final String[] LANE_ZOOM_LABELS = {"0.50x FAR", "0.65x WIDE", "0.80x LONG", "1.00x STD", "1.20x BIG"};

    // Configurable Arrow Glyph / Note Skins
    public static final String[] ARROW_GLYPH_NAMES = {
            "Classic Arcade", "Cyber Chevron", "Starlight Gem", "Neon Orb", "Retro Bar", "Cosmic Heart"
    };

    public int laneOrientation = LANE_UP;
    public int laneZoomIdx = 3;                // Default 1.00x STD (0=0.50x FAR .. 4=1.20x BIG)
    public int arrowGlyphStyle = 0;            // 0..5

    public float getLaneZoom() {
        int idx = Math.max(0, Math.min(LANE_ZOOM_STEPS.length - 1, laneZoomIdx));
        return LANE_ZOOM_STEPS[idx];
    }

    public String getLaneZoomLabel() {
        int idx = Math.max(0, Math.min(LANE_ZOOM_LABELS.length - 1, laneZoomIdx));
        return LANE_ZOOM_LABELS[idx];
    }

    // Menu Background Music Settings (Default Space Psychedelic Club Theme / Last Played / Saved Song / Off!)
    public static final int MENU_BGM_SPACE_CLUB  = 0;
    public static final int MENU_BGM_LAST_PLAYED = 1;
    public static final int MENU_BGM_SAVED_SONG  = 2;
    public static final int MENU_BGM_OFF         = 3;

    public int menuBgmMode = MENU_BGM_SPACE_CLUB;
    public String menuBgmSavedSongId = "";
    public String lastPlayedAudioPath = "";
    public String lastPlayedTitle = "";

    public String getMenuBgmLabel() {
        switch (menuBgmMode) {
            case MENU_BGM_LAST_PLAYED:
                return lastPlayedTitle != null && !lastPlayedTitle.isEmpty()
                        ? ("LAST: " + lastPlayedTitle) : "LAST PLAYED";
            case MENU_BGM_SAVED_SONG:
                for (SongLibraryStore.SavedSongEntry e : savedSongsCache) {
                    if (e.songId.equals(menuBgmSavedSongId)) return "SAVED: " + e.title;
                }
                return "SAVED SONG";
            case MENU_BGM_OFF:
                return "OFF";
            default:
                return "SPACE CLUB";
        }
    }

    // Gameplay Frame-Rate & VSync Smoothness Mode (Arrows ALWAYS locked 60fps VSync!)
    public static final int PERF_LOCKED_60 = 0; // Arrows 60fps VSync + 3D Stage 30fps Cel-Comic cadence (smoothest!)
    public static final int PERF_ULTRA_60  = 1; // Both Arrows & 3D Stage 60fps VSync
    public static final int PERF_LITE_60   = 2; // Arrows 60fps VSync + 3D Stage 30fps Lite (no bg crowd)
    public static final String[] PERF_MODE_SHORT = {"60 SMOOTH", "60 FULL 3D", "60 LITE"};
    public static final String[] PERF_MODE_DESC = {
            "LOCKED 60 FPS (Smooth 30fps 3D Stage + 60fps Arrows)",
            "FULL 60 FPS (60fps 3D Stage + 60fps Arrows)",
            "LITE 60 FPS (Minimal 3D Crowd + Max Smooth Arrows)"
    };
    public int perfMode = PERF_LOCKED_60;
    public int currentFps = 60;

    // Display & Mode settings
    public boolean twoPlayerMode = true;       // 2-Player Local mode by default!
    public boolean tvOptimizedMode = false;    // Extra bold TV overscan & 10-ft HUD scaling
    public boolean swapDisplays = false;       // Swap primary/presentation for external HDMI TVs
    public boolean partyNoFail = true;         // Couch-friendly no-fail mode (toggleable to Arcade Fail)
    public boolean autoSaveBuiltSongs = true;  // Offer to save built YouTube songs & charts locally
    public int audioOffsetMs = 0;              // -300..+300ms TV sync calibration
    public static final int VOICE_FEMALE = 0;
    public static final int VOICE_MALE   = 1;
    public static final String[] ANNOUNCER_VOICE_NAMES = {"FEMALE", "MALE"};

    public boolean announcerEnabled = true;    // Enthusiastic arcade rhythm commentator
    public int announcerVoice = VOICE_FEMALE;  // 0 = Female, 1 = Male
    public boolean announcerFemale = true;     // Legacy mirror kept in sync for compatibility
    public float musicVolume = 1.0f;           // 0.0f..1.0f (scales song & menu music)
    public float announcerVolume = 0.95f;      // 0.0f..1.0f (scales MC announcer lines)
    public int eqBassDb = 0;                   // -10..+10 dB music Bass EQ
    public int eqTrebleDb = 0;                 // -10..+10 dB music Treble EQ
    public boolean singleScreenHideTouchPad = false; // Single-screen phones: hide touch deck when using USB dance pad!
    public boolean hasActiveProjectorVideo = false;  // True when muted YouTube video is playing on club projector behind dancers!

    // Pad Config Wizard state
    public int configPlayerIdx = 0;            // 0 = P1, 1 = P2
    public int configStep = 0;                 // 0..5 = mapping Left/Down/Up/Right/Start/Back, 6 = Test Mode!
    public final boolean[][] livePadPressed = new boolean[2][PadConfigStore.ACTION_COUNT];

    // Selected Song / YouTube Browser state
    public String selectedUrl = "";
    public String selectedVideoId = "";
    public String selectedTitle = "No Song Selected";
    public String selectedArtist = "Pick a Saved Song or browse YouTube";
    public String selectedSavedSongId = "";    // non-empty if loaded from Saved Songs library

    // Difficulty 1..10 (can be shared or per-player!)
    public int p1Difficulty = 4;
    public int p2Difficulty = 4;
    public boolean linkDifficulties = true;

    // Character Designer state
    public int charEditPlayer = 0;             // 0 = editing P1, 1 = editing P2
    public int charEditSlot = 0;               // 0..10
    public float charPreviewYaw = 0f;
    public final CharacterModel[] characters = {
            CharacterModel.createPreset(0),
            CharacterModel.createPreset(CharacterModel.PRESET_FOX)
    };

    // Building Step Chart progress state
    public volatile String buildStatus = "Preparing...";
    public volatile float buildProgress = 0f;
    public volatile String buildError = null;

    // Active Gameplay state
    public StepChart activeChartP1;
    public StepChart activeChartP2;
    public float songTimeSec = 0f;
    public boolean paused = false;
    public boolean pauseConfirmExit = false;
    public float globalTimeSec = 0f;

    public final RhythmPlayerEngine[] engines = {
            new RhythmPlayerEngine(0),
            new RhythmPlayerEngine(1)
    };

    public final PadConfigStore padStore = new PadConfigStore();
    public final SongLibraryStore libraryStore = new SongLibraryStore();
    public final TrophyStore trophyStore = new TrophyStore();
    public final StageCameraDirector cameraDirector = new StageCameraDirector();
    public List<SongLibraryStore.SavedSongEntry> savedSongsCache = new ArrayList<>();

    public static final int SORT_RECENT = 0;
    public static final int SORT_ALPHA  = 1;
    public int savedSortMode = SORT_RECENT;

    // Visual status toast
    public String toastMessage = "";
    public float toastTimer = 0f;

    public final CharacterModel[] customCharSlots = new CharacterModel[CharacterModel.CUSTOM_SLOT_COUNT];

    private static final String PREFS = "ytddr_settings_v1";
    private SharedPreferences prefs;

    public void attach(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        padStore.attach(ctx);
        libraryStore.attach(ctx);
        trophyStore.attach(ctx);
        characters[0] = CharacterModel.load(ctx, 0);
        characters[1] = CharacterModel.load(ctx, 1);
        for (int i = 0; i < customCharSlots.length; i++) {
            customCharSlots[i] = CharacterModel.loadCustomSlot(ctx, i);
        }

        twoPlayerMode = prefs.getBoolean("twoPlayer", true);
        tvOptimizedMode = prefs.getBoolean("tvMode", false);
        partyNoFail = prefs.getBoolean("noFail", true);
        autoSaveBuiltSongs = prefs.getBoolean("autoSave", true);
        audioOffsetMs = prefs.getInt("audioOffsetMs", 0);
        announcerEnabled = prefs.getBoolean("announcerEnabled", true);
        announcerFemale = prefs.getBoolean("announcerFemale", true);
        announcerVoice = prefs.getInt("announcerVoice", announcerFemale ? VOICE_FEMALE : VOICE_MALE);
        if (announcerVoice < 0 || announcerVoice >= ANNOUNCER_VOICE_NAMES.length) announcerVoice = VOICE_FEMALE;
        announcerFemale = (announcerVoice == VOICE_FEMALE);
        musicVolume = Math.max(0f, Math.min(1f, prefs.getFloat("musicVol", 1.0f)));
        announcerVolume = Math.max(0f, Math.min(1f, prefs.getFloat("announcerVol", 0.95f)));
        eqBassDb = Math.max(-10, Math.min(10, prefs.getInt("eqBassDb", 0)));
        eqTrebleDb = Math.max(-10, Math.min(10, prefs.getInt("eqTrebleDb", 0)));
        p1Difficulty = prefs.getInt("p1Diff", 4);
        p2Difficulty = prefs.getInt("p2Diff", 4);
        linkDifficulties = prefs.getBoolean("linkDiff", true);
        laneOrientation = Math.max(0, Math.min(3, prefs.getInt("laneOrient", LANE_UP)));
        laneZoomIdx = Math.max(0, Math.min(LANE_ZOOM_STEPS.length - 1, prefs.getInt("laneZoomIdx", 3)));
        arrowGlyphStyle = Math.max(0, Math.min(ARROW_GLYPH_NAMES.length - 1, prefs.getInt("arrowGlyph", 0)));
        menuBgmMode = Math.max(0, Math.min(3, prefs.getInt("menuBgmMode", MENU_BGM_SPACE_CLUB)));
        perfMode = Math.max(0, Math.min(2, prefs.getInt("perfMode", PERF_LOCKED_60)));
        savedSortMode = Math.max(0, Math.min(1, prefs.getInt("savedSortMode", SORT_RECENT)));
        menuBgmSavedSongId = prefs.getString("menuBgmSavedId", "");
        lastPlayedAudioPath = prefs.getString("lastPlayedPath", "");
        lastPlayedTitle = prefs.getString("lastPlayedTitle", "");
        refreshSavedSongs();
        if (!savedSongsCache.isEmpty()) {
            SongLibraryStore.SavedSongEntry first = savedSongsCache.get(0);
            selectedSavedSongId = first.songId;
            selectedTitle = first.title;
            selectedArtist = first.artist + " • " + Math.round(first.bpm) + " BPM";
            hubTab = HUB_SAVED;
        } else {
            hubTab = HUB_YOUTUBE;
        }
    }

    public void saveSettings() {
        if (prefs == null) return;
        prefs.edit()
                .putBoolean("twoPlayer", twoPlayerMode)
                .putBoolean("tvMode", tvOptimizedMode)
                .putBoolean("noFail", partyNoFail)
                .putBoolean("autoSave", autoSaveBuiltSongs)
                .putInt("audioOffsetMs", audioOffsetMs)
                .putBoolean("announcerEnabled", announcerEnabled)
                .putBoolean("announcerFemale", announcerVoice == VOICE_FEMALE)
                .putInt("announcerVoice", announcerVoice)
                .putFloat("musicVol", musicVolume)
                .putFloat("announcerVol", announcerVolume)
                .putInt("eqBassDb", eqBassDb)
                .putInt("eqTrebleDb", eqTrebleDb)
                .putInt("p1Diff", p1Difficulty)
                .putInt("p2Diff", p2Difficulty)
                .putBoolean("linkDiff", linkDifficulties)
                .putInt("laneOrient", laneOrientation)
                .putInt("laneZoomIdx", laneZoomIdx)
                .putInt("arrowGlyph", arrowGlyphStyle)
                .putInt("menuBgmMode", menuBgmMode)
                .putInt("perfMode", perfMode)
                .putInt("savedSortMode", savedSortMode)
                .putString("menuBgmSavedId", menuBgmSavedSongId)
                .putString("lastPlayedPath", lastPlayedAudioPath)
                .putString("lastPlayedTitle", lastPlayedTitle)
                .apply();
    }

    public void refreshSavedSongs() {
        savedSongsCache = libraryStore.listSavedSongs();
        if (savedSortMode == SORT_ALPHA && savedSongsCache != null && savedSongsCache.size() > 1) {
            java.util.Collections.sort(savedSongsCache, (a, b) -> {
                String ta = a.title != null ? a.title.trim() : "";
                String tb = b.title != null ? b.title.trim() : "";
                int cmp = ta.compareToIgnoreCase(tb);
                return (cmp != 0) ? cmp : Long.compare(b.savedAtMs, a.savedAtMs);
            });
        }
    }

    public void showToast(String msg) {
        this.toastMessage = msg;
        this.toastTimer = 2.6f;
    }

    public void setDifficulty(int playerIdx, int diff) {
        int d = Math.max(1, Math.min(10, diff));
        if (linkDifficulties) {
            p1Difficulty = d;
            p2Difficulty = d;
        } else if (playerIdx == 0) {
            p1Difficulty = d;
        } else {
            p2Difficulty = d;
        }
        saveSettings();
    }

    public String getCurrentSongDisplayName() {
        if (selectedTitle != null && !selectedTitle.isEmpty()) return selectedTitle;
        if (selectedVideoId != null && !selectedVideoId.isEmpty()) return "YouTube: " + selectedVideoId;
        return "Select a Song";
    }
}
