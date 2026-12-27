package com.ytddr.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * Secondary 4:3 Touch Control Deck View (Retroid Pocket Duo Bottom 1280x960 Touchscreen).
 *
 * Dynamically adapts to every screen:
 *  - HOME: Big PLAY button at top + Configure P1 & P2 USB Dance Pad buttons + TV/2P/Sync toggles
 *  - PAD_CONFIG: Interactive binding list, Skip Optional, Switch P1/P2, Reset, Save & Done
 *  - SETUP_HUB: 4 tabs (YOUTUBE browser header/quick tracks, DIFFICULTY 1-10, 3D DANCERS customizer,
 *               SAVED SONGS library) + persistent BUILD STEP CHART & PLAY dock!
 *  - BUILDING: Cancel / Retry / Quick-Play Built-in controls
 *  - PLAYING: Giant ZERO-LATENCY Multi-Touch Arcade Arrow Pad (1P full pad or 2P split touch pads!)
 *  - RESULTS: Save Song Locally, Play Again, Setup Hub, Home
 */
public final class BottomDeckView extends View {

    public interface Actions {
        void onOpenSetupHub();
        void onOpenPadConfig(int playerIdx);
        void onToggleTwoPlayer();
        void onToggleTvMode();
        void onSwapDisplays();
        void onAdjustAudioOffset(int deltaMs);
        void onAutoCalibrateSync();
        void onToggleAnnouncer();
        void onToggleAnnouncerGender();
        void onToggleMute();
        void onOpenSoundSettings();
        void onSetMusicVolume(float vol, boolean saveNow);
        void onSetAnnouncerVolume(float vol, boolean saveNow);
        void onSetEq(int bassDb, int trebleDb, boolean saveNow);
        void onTestAnnouncerVoice();
        void onCycleMenuBgmMode();
        void onCycleMenuBgmSavedSong();
        void onCyclePerfMode();
        void onPadConfigStepSelect(int step);
        void onPadConfigSkip();
        void onPadConfigReset();
        void onPadConfigDone();
        void onRescanUsbPads();
        void onCopyOtherPadLayout();
        void onSelectHubTab(int tab);
        void onSelectSavedSong(SongLibraryStore.SavedSongEntry entry);
        void onRefreshSavedSong(SongLibraryStore.SavedSongEntry entry);
        void onDeleteSavedSong(String songId);
        void onImportLocalAudioClicked();
        void onToggleSavedSort();
        void onSetDifficulty(int playerIdx, int diff);
        void onToggleLinkDifficulty();
        void onToggleNoFail();
        void onToggleAutoSave();
        void onSetLaneOrientation(int orient);
        void onAdjustLaneZoom(int delta);
        void onCycleArrowGlyph(int delta);
        void onSelectCharPlayer(int pIdx);
        void onSelectCharSlot(int slot);
        void onCycleCharSlot(int slot, int delta);
        void onApplyCharPreset(int presetIdx);
        void onLoadCustomCharSlot(int slotIdx);
        void onSaveCustomCharSlot(int slotIdx);
        void onRenameCustomCharSlot(int slotIdx);
        void onRandomizeChar();
        void onSpinChar(float deltaRad);
        void onBuildAndPlay();
        void onCancelBuild();
        void onGoHome();
        void onTouchArrow(int playerIdx, int lane, boolean down);
        void onTogglePause();
        void onRestartSong();
        void onExitSong();
        void onSaveCurrentChartNow();
    }

    private static final class ButtonZone {
        final RectF rect = new RectF();
        final Runnable onClick;
        ButtonZone(float l, float t, float r, float b, Runnable fn) {
            rect.set(l, t, r, b);
            this.onClick = fn;
        }
    }

    private final GameState state;
    private final Actions actions;
    private final List<ButtonZone> zones = new ArrayList<>();

    private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSub = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrowPath = new Path();
    private final RectF tmp = new RectF();

    // Multi-touch gameplay arrow zones (up to 8 pads: P1 L/D/U/R + P2 L/D/U/R)
    private final RectF[] touchArrowRects = new RectF[8];
    private final int[] touchArrowPlayer = {0, 0, 0, 0, 1, 1, 1, 1};
    private final int[] touchArrowLane   = {0, 1, 2, 3, 0, 1, 2, 3};
    private int activeTouchArrowCount = 0;
    private final int[] pointerToArrowIdx = new int[12];

    // Exposed safe area where MainActivity places the live Android WebView + URL bar when on HUB_YOUTUBE!
    public final RectF youtubeWebSlot = new RectF();
    public boolean isAudioMuted = false;
    private int savedScrollPage = 0;
    private int charPresetPage = 0;
    private int charSubTab = 0; // 0 = PRESETS (spacious 5x3 grid), 1 = CUSTOMIZE (spacious 11-slot builder), 2 = MY SLOTS (all 8 named slots!)

    // Interactive Sound & EQ Mixer sliders (0=Music Vol, 1=Announcer Vol, 2=Bass EQ, 3=Treble EQ)
    private final RectF[] soundSliderTracks = { new RectF(), new RectF(), new RectF(), new RectF() };
    private int activeSoundSlider = -1;

    public BottomDeckView(Context ctx, GameState state, Actions actions) {
        super(ctx);
        this.state = state;
        this.actions = actions;
        pStroke.setStyle(Paint.Style.STROKE);
        ClubUiStyle.styleDisplayText(pText);
        ClubUiStyle.styleBodyText(pSub);
        for (int i = 0; i < touchArrowRects.length; i++) touchArrowRects[i] = new RectF();
        for (int i = 0; i < pointerToArrowIdx.length; i++) pointerToArrowIdx[i] = -1;
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        zones.clear();
        activeTouchArrowCount = 0;

        // Sleek underground club DJ deck backdrop (always reset alpha=255 before shaders!)
        pFill.setColor(0xFFFFFFFF);
        pFill.setShader(new LinearGradient(0, 0, 0, h, 0xFF0A0817, 0xFF04030A, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, pFill);
        // Subtle neon accent rail along top of control deck
        pFill.setShader(new LinearGradient(0, 0, w, 0, 0xFF00F0FF, 0xFFFF2A85, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, 3.5f, pFill);
        pFill.setShader(null);

        switch (state.screen) {
            case GameState.SCREEN_HOME:
                drawHomeDeck(c, w, h);
                break;
            case GameState.SCREEN_PAD_CONFIG:
                drawPadConfigDeck(c, w, h);
                break;
            case GameState.SCREEN_SETUP_HUB:
                drawSetupHubDeck(c, w, h);
                break;
            case GameState.SCREEN_BUILDING:
                drawBuildingDeck(c, w, h);
                break;
            case GameState.SCREEN_PLAYING:
                drawPlayingTouchPadDeck(c, w, h);
                break;
            case GameState.SCREEN_RESULTS:
                drawResultsDeck(c, w, h);
                break;
            case GameState.SCREEN_SOUND_SETTINGS:
                drawSoundSettingsDeck(c, w, h);
                break;
        }
    }

    // ---- 1. HOME DECK (DuckStep Duo Touch PLAY Button + Club Pad Config & Deck Controls) ----

    private void drawHomeDeck(Canvas c, int w, int h) {
        float m = w * 0.04f;

        // Compact club deck header bar
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.026f);
        pText.setColor(0xFF00F0FF);
        c.drawText("DUCKSTEP DUO", m, h * 0.042f, pText);
        pSub.setTextAlign(Paint.Align.RIGHT);
        pSub.setTextSize(h * 0.022f);
        pSub.setColor(0xFF94A3B8);
        c.drawText("TOUCH DECK  •  OR STEP ON DANCE PAD", w - m, h * 0.042f, pSub);

        // Giant Club PLAY / START Touch Button right at the top of the bottom screen!
        RectF playR = new RectF(m, h * 0.056f, w - m, h * 0.228f);
        drawBtn(c, playR, "▶   PLAY  /  START   •   SONG SELECT & DANCERS", 0xFFEC4899, 0xFF6D28D9, 0xFF00F0FF, h * 0.042f,
                () -> actions.onOpenSetupHub());

        // 2 Big Side-by-Side Club Cards to configure USB Dance Pads for P1 and P2!
        float gap = w * 0.026f;
        float halfW = (w - m * 2 - gap) * 0.5f;
        float padTop = h * 0.248f, padBot = h * 0.495f;

        RectF p1R = new RectF(m, padTop, m + halfW, padBot);
        drawPadConfigCardBtn(c, p1R, "CONFIGURE P1 DANCE PAD",
                state.padStore.getStatusSummary(0),
                state.padStore.getConnectionSubLabel(0),
                0xFF00F0FF, () -> actions.onOpenPadConfig(0));

        RectF p2R = new RectF(m + halfW + gap, padTop, w - m, padBot);
        drawPadConfigCardBtn(c, p2R, "CONFIGURE P2 DANCE PAD",
                state.padStore.getStatusSummary(1),
                state.padStore.getConnectionSubLabel(1),
                0xFFFF2A85, () -> actions.onOpenPadConfig(1));

        // Settings Row 1: 2P/1P, TV Mode, Swap Displays
        float row1Top = h * 0.518f, row1Bot = h * 0.614f;
        float w3 = (w - m * 2 - gap * 2) / 3f;

        drawToggleBtn(c, new RectF(m, row1Top, m + w3, row1Bot),
                state.twoPlayerMode ? "MODE: 2P LOCAL" : "MODE: 1P SOLO",
                state.twoPlayerMode, 0xFF34D399, () -> actions.onToggleTwoPlayer());

        drawToggleBtn(c, new RectF(m + w3 + gap, row1Top, m + w3 * 2 + gap, row1Bot),
                state.tvOptimizedMode ? "TV OUT MODE: ON" : "TV OUT MODE: OFF",
                state.tvOptimizedMode, 0xFFFACC15, () -> actions.onToggleTvMode());

        drawToggleBtn(c, new RectF(m + (w3 + gap) * 2, row1Top, w - m, row1Bot),
                "SWAP SCREENS", state.swapDisplays, 0xFFA855F7, () -> actions.onSwapDisplays());

        // Settings Row 2: Announcer ON/OFF, Announcer Gender (Female/Male), Sound ON/Muted
        float row2Top = h * 0.634f, row2Bot = h * 0.730f;
        drawToggleBtn(c, new RectF(m, row2Top, m + w3, row2Bot),
                state.announcerEnabled ? "MC ANNOUNCER: ON" : "MC ANNOUNCER: OFF",
                state.announcerEnabled, 0xFFFF2A85, () -> actions.onToggleAnnouncer());

        int vMode = state.announcerVoice % GameState.ANNOUNCER_VOICE_NAMES.length;
        int vCol = (vMode == GameState.VOICE_MALE) ? 0xFF00F0FF : 0xFFF472B6;
        drawToggleBtn(c, new RectF(m + w3 + gap, row2Top, m + w3 * 2 + gap, row2Bot),
                "MC: " + GameState.ANNOUNCER_VOICE_NAMES[vMode],
                state.announcerEnabled, vCol,
                () -> actions.onToggleAnnouncerGender());

        drawToggleBtn(c, new RectF(m + (w3 + gap) * 2, row2Top, w - m, row2Bot),
                isAudioMuted ? "🔇 SOUND & EQ (MUTE)" : "🔊 SOUND & EQ",
                !isAudioMuted, isAudioMuted ? 0xFFFB7185 : 0xFF00F0FF, () -> actions.onOpenSoundSettings());

        // Settings Row 3: Menu BGM Override (Left 64%) + Hardware VSync / Frame-Rate Lock Mode (Right 36%)!
        float rowBgmTop = h * 0.750f, rowBgmBot = h * 0.846f;
        boolean bgmOn = (state.menuBgmMode != GameState.MENU_BGM_OFF);
        float fpsW = w * 0.33f;
        float bgmRight = w - m - fpsW - gap * 0.8f;
        if (state.menuBgmMode == GameState.MENU_BGM_SAVED_SONG) {
            float pickW = w * 0.16f;
            drawToggleBtn(c, new RectF(m, rowBgmTop, bgmRight - pickW - gap * 0.5f, rowBgmBot),
                    "♫ BGM: " + ellipsize(state.getMenuBgmLabel(), 18),
                    true, 0xFFD946EF, () -> actions.onCycleMenuBgmMode());
            drawBtn(c, new RectF(bgmRight - pickW, rowBgmTop, bgmRight, rowBgmBot),
                    "NEXT ▶", 0xFF3B1A6E, 0xFF1E1042, 0xFF00F0FF, h * 0.023f,
                    () -> actions.onCycleMenuBgmSavedSong());
        } else {
            drawToggleBtn(c, new RectF(m, rowBgmTop, bgmRight, rowBgmBot),
                    "♫ MENU BGM: " + ellipsize(state.getMenuBgmLabel(), 24),
                    bgmOn, state.menuBgmMode == GameState.MENU_BGM_SPACE_CLUB ? 0xFFA855F7 : 0xFF00F0FF,
                    () -> actions.onCycleMenuBgmMode());
        }
        int pCol = (state.perfMode == GameState.PERF_LOCKED_60) ? 0xFF4ADE80
                : (state.perfMode == GameState.PERF_LITE_60 ? 0xFF38BDF8 : 0xFFFACC15);
        drawToggleBtn(c, new RectF(w - m - fpsW, rowBgmTop, w - m, rowBgmBot),
                "VSYNC: " + GameState.PERF_MODE_SHORT[state.perfMode],
                true, pCol, () -> actions.onCyclePerfMode());

        // Settings Row 4: Audio Sync Latency Bar (-10ms / readout / +10ms)
        float row3Top = h * 0.866f, row3Bot = h * 0.962f;
        drawBtn(c, new RectF(m, row3Top, m + w * 0.18f, row3Bot), "SYNC -10ms", 0xFF1E293B, 0xFF0F172A, 0xFF475569, h * 0.026f,
                () -> actions.onAdjustAudioOffset(-10));
        RectF syncMid = new RectF(m + w * 0.195f, row3Top, w - m - w * 0.195f, row3Bot);
        ClubUiStyle.drawClubPanel(c, syncMid, 12f, 0xFF140F2B, 0xFF0A0817, 0xFF38BDF8, 1.8f, pFill, pStroke);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.028f);
        pText.setColor(0xFFBAE6FD);
        c.drawText("AUDIO LATENCY SYNC:  " + (state.audioOffsetMs >= 0 ? "+" : "") + state.audioOffsetMs + "ms",
                syncMid.centerX(), syncMid.centerY() + h * 0.010f, pText);
        drawBtn(c, new RectF(w - m - w * 0.18f, row3Top, w - m, row3Bot), "SYNC +10ms", 0xFF1E293B, 0xFF0F172A, 0xFF475569, h * 0.026f,
                () -> actions.onAdjustAudioOffset(10));
    }

    private void drawPadConfigCardBtn(Canvas c, RectF r, String title, String sub1, String sub2, int accent, Runnable fn) {
        ClubUiStyle.drawClubPanel(c, r, 18f, 0xFF1B1336, 0xFF0A0816, accent, 2.6f, pFill, pStroke);
        // Subtle top neon trim bar
        pFill.setColor(accent);
        c.drawRect(r.left + 20, r.top, r.right - 16, r.top + 4f, pFill);

        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(r.height() * 0.118f);
        pText.setColor(accent);
        c.drawText(title, r.centerX(), r.top + r.height() * 0.30f, pText);

        pText.setTextSize(r.height() * 0.115f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(ellipsize(sub1, 28), r.centerX(), r.top + r.height() * 0.55f, pText);

        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(r.height() * 0.105f);
        pSub.setColor(sub2.startsWith("●") ? 0xFF4ADE80 : (sub2.startsWith("○") ? 0xFFFACC15 : 0xFF94A3B8));
        c.drawText(sub2, r.centerX(), r.top + r.height() * 0.78f, pSub);

        zones.add(new ButtonZone(r.left, r.top, r.right, r.bottom, fn));
    }

    // ---- 2. PAD CONFIG WIZARD DECK ----

    private void drawPadConfigDeck(Canvas c, int w, int h) {
        float m = w * 0.04f;
        int pIdx = state.configPlayerIdx;
        int accent = (pIdx == 0) ? 0xFF22D3EE : 0xFFF43F5E;
        PadConfigStore.PlayerPadConfig cfg = state.padStore.players[pIdx];

        // Header: [PLAYER 1 PAD] [PLAYER 2 PAD] [↻ RESCAN USB]
        float hGap = 10f;
        float rescanW = w * 0.24f;
        float pTabW = (w - m * 2 - rescanW - hGap * 2) * 0.5f;
        drawToggleBtn(c, new RectF(m, h * 0.04f, m + pTabW, h * 0.15f), "PLAYER 1 PAD",
                pIdx == 0, 0xFF22D3EE, () -> actions.onOpenPadConfig(0));
        drawToggleBtn(c, new RectF(m + pTabW + hGap, h * 0.04f, m + pTabW * 2 + hGap, h * 0.15f), "PLAYER 2 PAD",
                pIdx == 1, 0xFFF43F5E, () -> actions.onOpenPadConfig(1));
        drawBtn(c, new RectF(w - m - rescanW, h * 0.04f, w - m, h * 0.15f), "⚡ WAKE USB",
                0xFF0E7490, 0xFF155E75, 0xFF38BDF8, h * 0.026f, () -> actions.onRescanUsbPads());

        // Prompt banner
        RectF promptBox = new RectF(m, h * 0.18f, w - m, h * 0.30f);
        pFill.setColor(0xFF151E3A);
        c.drawRoundRect(promptBox, 14, 14, pFill);
        pStroke.setColor(0xFFFDE047);
        pStroke.setStrokeWidth(2.5f);
        c.drawRoundRect(promptBox, 14, 14, pStroke);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.038f);
        pText.setColor(0xFFFDE047);
        String msg = state.configStep < PadConfigStore.ACTION_COUNT
                ? ("Press " + PadConfigStore.ACTION_NAMES[state.configStep] + " on P" + (pIdx + 1) + " Pad now...")
                : "Ready! Step on your pad to verify lights on top screen.";
        c.drawText(msg, promptBox.centerX(), promptBox.centerY() + h * 0.014f, pText);

        // 2x3 interactive panel chips (tap any panel to remap just that one!)
        float gridTop = h * 0.34f, gridBot = h * 0.74f;
        float cols = 3, rows = 2;
        float gap = 14f;
        float cw = (w - m * 2 - gap * 2) / cols;
        float ch = (gridBot - gridTop - gap) / rows;
        for (int a = 0; a < PadConfigStore.ACTION_COUNT; a++) {
            int col = a % 3, row = a / 3;
            RectF cr = new RectF(m + col * (cw + gap), gridTop + row * (ch + gap),
                    m + col * (cw + gap) + cw, gridTop + row * (ch + gap) + ch);
            boolean active = (a == state.configStep);
            boolean bound = cfg.bindings[a].isBound();
            pFill.setColor(active ? 0xFF28355E : 0xFF121A32);
            c.drawRoundRect(cr, 14, 14, pFill);
            pStroke.setColor(active ? 0xFFFDE047 : (bound ? accent : 0xFF334155));
            pStroke.setStrokeWidth(active ? 3.5f : 2f);
            c.drawRoundRect(cr, 14, 14, pStroke);

            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(ch * 0.25f);
            pText.setColor(active ? 0xFFFDE047 : 0xFFFFFFFF);
            c.drawText(a < 4 ? PadConfigStore.ACTION_NAMES[a] : (a == 4 ? "START" : "BACK"),
                    cr.centerX(), cr.top + ch * 0.42f, pText);

            pSub.setTextAlign(Paint.Align.CENTER);
            pSub.setTextSize(ch * 0.19f);
            pSub.setColor(bound ? 0xFF4ADE80 : 0xFF64748B);
            c.drawText(ellipsize(cfg.bindings[a].label, 16), cr.centerX(), cr.top + ch * 0.74f, pSub);

            final int stepIdx = a;
            zones.add(new ButtonZone(cr.left, cr.top, cr.right, cr.bottom, () -> actions.onPadConfigStepSelect(stepIdx)));
        }

        // Bottom wizard action buttons (includes 1-tap Copy Layout when other player has a saved mat!)
        float bTop = h * 0.79f, bBot = h * 0.94f;
        boolean canCopyOther = state.padStore.players[1 - pIdx].configured;
        if (canCopyOther) {
            float bw4 = (w - m * 2 - gap * 3) / 4f;
            drawBtn(c, new RectF(m, bTop, m + bw4, bBot), "RESET", 0xFF7F1D1D, 0xFF450A0A, 0xFFFB7185, h * 0.028f,
                    () -> actions.onPadConfigReset());
            drawBtn(c, new RectF(m + bw4 + gap, bTop, m + bw4 * 2 + gap, bBot),
                    "⚡ COPY P" + (2 - pIdx), 0xFF5B21B6, 0xFF3B0764, 0xFFC084FC, h * 0.028f,
                    () -> actions.onCopyOtherPadLayout());
            drawBtn(c, new RectF(m + (bw4 + gap) * 2, bTop, m + bw4 * 3 + gap * 2, bBot),
                    state.configStep < PadConfigStore.ACTION_COUNT ? "SKIP STEP" : "RE-RUN ALL",
                    0xFF334155, 0xFF1E293B, 0xFF94A3B8, h * 0.027f,
                    () -> {
                        if (state.configStep < PadConfigStore.ACTION_COUNT) actions.onPadConfigSkip();
                        else actions.onPadConfigStepSelect(0);
                    });
            drawBtn(c, new RectF(m + (bw4 + gap) * 3, bTop, w - m, bBot), "SAVE & DONE", 0xFF059669, 0xFF047857, 0xFF4ADE80, h * 0.030f,
                    () -> actions.onPadConfigDone());
        } else {
            float bw = (w - m * 2 - gap * 2) / 3f;
            drawBtn(c, new RectF(m, bTop, m + bw, bBot), "RESET DEFAULTS", 0xFF7F1D1D, 0xFF450A0A, 0xFFFB7185, h * 0.032f,
                    () -> actions.onPadConfigReset());
            drawBtn(c, new RectF(m + bw + gap, bTop, m + bw * 2 + gap, bBot),
                    state.configStep < PadConfigStore.ACTION_COUNT ? "SKIP STEP" : "RE-RUN ALL",
                    0xFF334155, 0xFF1E293B, 0xFF94A3B8, h * 0.032f,
                    () -> {
                        if (state.configStep < PadConfigStore.ACTION_COUNT) actions.onPadConfigSkip();
                        else actions.onPadConfigStepSelect(0);
                    });
            drawBtn(c, new RectF(m + (bw + gap) * 2, bTop, w - m, bBot), "SAVE & DONE", 0xFF059669, 0xFF047857, 0xFF4ADE80, h * 0.036f,
                    () -> actions.onPadConfigDone());
        }
    }

    // ---- 3. SETUP HUB DECK (YouTube Browser / Difficulty 1-10 / 3D Dancers / Saved Library) ----

    private void drawSetupHubDeck(Canvas c, int w, int h) {
        float m = w * 0.022f;
        float tabTop = h * 0.022f, tabBot = h * 0.125f;
        float gap = 8f;
        float tw = (w - m * 2 - gap * 4) / 5f;
        String[] tabNames = {"YOUTUBE", "DIFFICULTY", "DANCERS", "SAVED", "★ TROPHIES"};
        int[] tabCols = {0xFFF43F5E, 0xFFFACC15, 0xFF22D3EE, 0xFF34D399, 0xFFA855F7};
        for (int t = 0; t < 5; t++) {
            final int ti = t;
            drawToggleBtn(c, new RectF(m + t * (tw + gap), tabTop, m + t * (tw + gap) + tw, tabBot),
                    tabNames[t], state.hubTab == t, tabCols[t], () -> actions.onSelectHubTab(ti));
        }

        // Content area between tabs and bottom dock
        float contentTop = tabBot + h * 0.02f;
        float dockTop = h * 0.84f;
        float contentBot = dockTop - h * 0.018f;

        if (state.hubTab == GameState.HUB_YOUTUBE) {
            // Reserve full content area for native Android WebView + URL bar overlaid by MainActivity!
            youtubeWebSlot.set(m, contentTop, w - m, contentBot);
            pFill.setColor(0xFF0B1020);
            c.drawRoundRect(youtubeWebSlot, 12, 12, pFill);
            pStroke.setColor(0x5538BDF8);
            pStroke.setStrokeWidth(2f);
            c.drawRoundRect(youtubeWebSlot, 12, 12, pStroke);
        } else if (state.hubTab == GameState.HUB_DIFFICULTY) {
            drawDifficultyTab(c, w, h, m, contentTop, contentBot);
        } else if (state.hubTab == GameState.HUB_CHARACTER) {
            drawCharacterTab(c, w, h, m, contentTop, contentBot);
        } else if (state.hubTab == GameState.HUB_TROPHIES) {
            drawTrophiesTab(c, w, h, m, contentTop, contentBot);
        } else {
            drawSavedSongsTab(c, w, h, m, contentTop, contentBot);
        }

        // Persistent Bottom Action Dock: [< HOME] [SAVE LOCALLY] [⚡ BUILD STEP CHART & PLAY]
        float dockBot = h * 0.975f;
        drawBtn(c, new RectF(m, dockTop, m + w * 0.17f, dockBot), "◀ HOME", 0xFF1E293B, 0xFF0F172A, 0xFF64748B, h * 0.032f,
                () -> actions.onGoHome());

        drawToggleBtn(c, new RectF(m + w * 0.185f, dockTop, m + w * 0.44f, dockBot),
                state.autoSaveBuiltSongs ? "✓ SAVE LOCALLY" : "SAVE LOCALLY: OFF",
                state.autoSaveBuiltSongs, 0xFF34D399, () -> actions.onToggleAutoSave());

        drawBtn(c, new RectF(m + w * 0.455f, dockTop, w - m, dockBot),
                "⚡ BUILD STEP CHART & PLAY", 0xFFE11D48, 0xFFF59E0B, 0xFFFDE047, h * 0.038f,
                () -> actions.onBuildAndPlay());
    }

    private void drawDifficultyTab(Canvas c, int w, int h, float m, float top, float bot) {
        float availH = bot - top;
        float gap = 10f;
        boolean split2p = (state.twoPlayerMode && !state.linkDifficulties);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.029f);
        pText.setColor(0xFF22D3EE);
        c.drawText("P1 DIFFICULTY: LV." + state.p1Difficulty + " (" + StepChart.difficultyLabel(state.p1Difficulty) + ")",
                m + 6, top + availH * 0.055f, pText);

        // Row 1: 1..10 Big Tactile Difficulty Buttons for P1 (or shared)
        float d1Bot = top + availH * (split2p ? 0.22f : 0.26f);
        drawDiffRow1To10(c, m, top + availH * 0.075f, w - m, d1Bot, state.p1Difficulty, 0);

        float nextTop = d1Bot + 8f;
        if (split2p) {
            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(h * 0.028f);
            pText.setColor(0xFFF43F5E);
            c.drawText("P2 DIFFICULTY: LV." + state.p2Difficulty + " (" + StepChart.difficultyLabel(state.p2Difficulty) + ")",
                    m + 6, nextTop + availH * 0.045f, pText);
            float d2Bot = nextTop + availH * 0.20f;
            drawDiffRow1To10(c, m, nextTop + availH * 0.065f, w - m, d2Bot, state.p2Difficulty, 1);
            nextTop = d2Bot + 8f;
        }

        // Row 2: LANE ORIENTATION (All 4 Directions: UP / DOWN / LEFT / RIGHT!)
        pSub.setTextAlign(Paint.Align.LEFT);
        pSub.setTextSize(h * 0.022f);
        pSub.setColor(0xFF94A3B8);
        c.drawText("ARROW LANE ORIENTATION  (LEFT / RIGHT = EXTRA-LONG WIDESCREEN LANE!)", m + 6, nextTop + 18f, pSub);
        float oTop = nextTop + 26f;
        float oBot = oTop + availH * (split2p ? 0.13f : 0.155f);
        float ow = (w - m * 2 - gap * 3) / 4f;
        for (int i = 0; i < 4; i++) {
            final int dir = i;
            drawToggleBtn(c, new RectF(m + i * (ow + gap), oTop, m + i * (ow + gap) + ow, oBot),
                    GameState.LANE_ORIENT_SHORT[i], state.laneOrientation == i, 0xFF00F0FF,
                    () -> actions.onSetLaneOrientation(dir));
        }

        // Row 3: LANE ZOOM (Sightline Look-Ahead) + ARROW GLYPH STYLE!
        float zTop = oBot + 10f;
        float zBot = zTop + availH * (split2p ? 0.15f : 0.185f);
        float halfW = (w - m * 2 - gap) * 0.5f;

        // Left half: [ － ] ZOOM 1.00x STD [ ＋ ]
        RectF zoomBox = new RectF(m, zTop, m + halfW, zBot);
        pFill.setColor(0xFF10172D);
        c.drawRoundRect(zoomBox, 12, 12, pFill);
        pStroke.setColor(0xFF38BDF8);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(zoomBox, 12, 12, pStroke);
        float zBtnW = zoomBox.width() * 0.22f;
        drawBtn(c, new RectF(zoomBox.left + 4, zoomBox.top + 4, zoomBox.left + 4 + zBtnW, zoomBox.bottom - 4),
                "－", 0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, zoomBox.height() * 0.44f, () -> actions.onAdjustLaneZoom(-1));
        drawBtn(c, new RectF(zoomBox.right - 4 - zBtnW, zoomBox.top + 4, zoomBox.right - 4, zoomBox.bottom - 4),
                "＋", 0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, zoomBox.height() * 0.44f, () -> actions.onAdjustLaneZoom(1));
        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(zoomBox.height() * 0.24f);
        pSub.setColor(0xFF94A3B8);
        c.drawText("LANE ZOOM (LONGER ◀)", zoomBox.centerX(), zoomBox.top + zoomBox.height() * 0.36f, pSub);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(zoomBox.height() * 0.33f);
        pText.setColor(0xFF00F0FF);
        c.drawText(state.getLaneZoomLabel(), zoomBox.centerX(), zoomBox.top + zoomBox.height() * 0.78f, pText);

        // Right half: [ ◀ ] GLYPH: Classic Arcade [ ▶ ]
        RectF glyphBox = new RectF(m + halfW + gap, zTop, w - m, zBot);
        pFill.setColor(0xFF10172D);
        c.drawRoundRect(glyphBox, 12, 12, pFill);
        pStroke.setColor(0xFFF472B6);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(glyphBox, 12, 12, pStroke);
        float gBtnW = glyphBox.width() * 0.20f;
        drawBtn(c, new RectF(glyphBox.left + 4, glyphBox.top + 4, glyphBox.left + 4 + gBtnW, glyphBox.bottom - 4),
                "◀", 0xFF1E293B, 0xFF0F172A, 0xFFF472B6, glyphBox.height() * 0.40f, () -> actions.onCycleArrowGlyph(-1));
        drawBtn(c, new RectF(glyphBox.right - 4 - gBtnW, glyphBox.top + 4, glyphBox.right - 4, glyphBox.bottom - 4),
                "▶", 0xFF1E293B, 0xFF0F172A, 0xFFF472B6, glyphBox.height() * 0.40f, () -> actions.onCycleArrowGlyph(1));
        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(glyphBox.height() * 0.24f);
        pSub.setColor(0xFF94A3B8);
        c.drawText("ARROW GLYPH SKIN", glyphBox.centerX(), glyphBox.top + glyphBox.height() * 0.36f, pSub);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(glyphBox.height() * 0.31f);
        pText.setColor(0xFFFDE047);
        c.drawText(GameState.ARROW_GLYPH_NAMES[state.arrowGlyphStyle], glyphBox.centerX(), glyphBox.top + glyphBox.height() * 0.78f, pText);

        // Row 4: Gameplay toggles row (Link P1/P2 Diff, Party No-Fail, 1P/2P)
        float tTop = Math.max(zBot + 10f, bot - availH * 0.175f), tBot = bot - 4;
        float w3 = (w - m * 2 - gap * 2) / 3f;
        drawToggleBtn(c, new RectF(m, tTop, m + w3, tBot),
                state.linkDifficulties ? "P1 & P2 LINKED" : "INDEPENDENT P1/P2",
                state.linkDifficulties, 0xFF38BDF8, () -> actions.onToggleLinkDifficulty());
        drawToggleBtn(c, new RectF(m + w3 + gap, tTop, m + w3 * 2 + gap, tBot),
                state.partyNoFail ? "PARTY NO-FAIL: ON" : "ARCADE FAIL: ON",
                state.partyNoFail, 0xFF4ADE80, () -> actions.onToggleNoFail());
        drawToggleBtn(c, new RectF(m + (w3 + gap) * 2, tTop, w - m, tBot),
                state.twoPlayerMode ? "2-PLAYER LOCAL" : "1-PLAYER SOLO",
                state.twoPlayerMode, 0xFFF43F5E, () -> actions.onToggleTwoPlayer());
    }

    private void drawDiffRow1To10(Canvas c, float left, float top, float right, float bot, int selected, int playerIdx) {
        float gap = 8f;
        float bw = (right - left - gap * 9f) / 10f;
        for (int d = 1; d <= 10; d++) {
            RectF r = new RectF(left + (d - 1) * (bw + gap), top, left + (d - 1) * (bw + gap) + bw, bot);
            boolean sel = (d == selected);
            int col = StepChart.difficultyColor(d);
            pFill.setColor(sel ? col : (d < selected ? 0xFF1E2B4D : 0xFF10162A));
            c.drawRoundRect(r, 12, 12, pFill);
            pStroke.setColor(sel ? 0xFFFFFFFF : col);
            pStroke.setStrokeWidth(sel ? 3.5f : 1.8f);
            c.drawRoundRect(r, 12, 12, pStroke);

            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(r.height() * 0.42f);
            pText.setColor(sel ? 0xFF0A0F1F : 0xFFFFFFFF);
            c.drawText(String.valueOf(d), r.centerX(), r.centerY() + r.height() * 0.15f, pText);

            final int diff = d;
            zones.add(new ButtonZone(r.left, r.top, r.right, r.bottom, () -> actions.onSetDifficulty(playerIdx, diff)));
        }
    }

    private void drawCharacterTab(Canvas c, int w, int h, float m, float top, float bot) {
        float availH = bot - top;
        int editP = state.charEditPlayer;
        CharacterModel cm = state.characters[editP];
        float gap = 10f;

        // Clean Row 1: [P1] [P2] | [PRESETS] [CUSTOMIZE] [★ MY SLOTS] | [◀][▶]
        float r1Bot = top + availH * 0.135f;
        float rowW = w - m * 2;
        float rGap = 7f;
        float x1 = m;
        float wP = rowW * 0.112f;
        float wSub = rowW * 0.192f;
        float wTurn = rowW * 0.082f;

        drawToggleBtn(c, new RectF(x1, top, x1 + wP, r1Bot), "P1", editP == 0, 0xFF22D3EE,
                () -> actions.onSelectCharPlayer(0));
        x1 += wP + rGap;
        drawToggleBtn(c, new RectF(x1, top, x1 + wP, r1Bot), "P2", editP == 1, 0xFFF43F5E,
                () -> actions.onSelectCharPlayer(1));
        x1 += wP + rGap * 1.5f;

        drawToggleBtn(c, new RectF(x1, top, x1 + wSub, r1Bot), "PRESETS", charSubTab == 0, 0xFF38BDF8,
                () -> { charSubTab = 0; invalidate(); });
        x1 += wSub + rGap;
        drawToggleBtn(c, new RectF(x1, top, x1 + wSub, r1Bot), "CUSTOMIZE", charSubTab == 1, 0xFFA855F7,
                () -> { charSubTab = 1; invalidate(); });
        x1 += wSub + rGap;
        drawToggleBtn(c, new RectF(x1, top, x1 + wSub, r1Bot), "★ MY SLOTS", charSubTab == 2, 0xFFFACC15,
                () -> { charSubTab = 2; invalidate(); });
        x1 += wSub + rGap * 1.5f;

        drawBtn(c, new RectF(x1, top, x1 + wTurn, r1Bot), "◀", 0xFF1E293B, 0xFF0F172A, 0xFF64748B, h * 0.030f,
                () -> actions.onSpinChar(-0.65f));
        x1 += wTurn + rGap;
        drawBtn(c, new RectF(x1, top, w - m, r1Bot), "▶", 0xFF1E293B, 0xFF0F172A, 0xFF64748B, h * 0.030f,
                () -> actions.onSpinChar(0.65f));

        float bodyTop = r1Bot + 12f;
        float bodyH = bot - bodyTop;

        if (charSubTab == 0) {
            // SUB-TAB 0: SPACIOUS 5x3 PRESET PICKER (15 big comfy buttons per page, uniform sleek cyan frames + bright gold active highlight!)
            int presetCount = CharacterModel.PRESET_NAMES.length;
            int perPage = 15;
            int totalPages = Math.max(1, (presetCount + perPage - 1) / perPage);
            if (charPresetPage >= totalPages) charPresetPage = 0;
            String[] chipLabels = {
                    "Paris Pop", "Navy Sailor", "Midnight Diva", "Golden Idol", "DJ Fox",
                    "Pop Bunny", "Disco Duck", "Cyber Bot", "Street Pro", "Bubs",
                    "Santa", "Karate Guy", "Knight", "SciFi Girl", "Sheet Ghost",
                    "Mummy", "Werewolf", "Swole Guy", "Duder", "Dan",
                    "Wizard", "Sasquatch", "Ninja", "Alien", "Football",
                    "Skater", "Hotdog Man", "Snowman", "Corgi", "Gingy", "Timothy", "Farmer", "Astronaut"
            };

            float footH = bodyH * 0.165f;
            float gridBot = bot - footH - 10f;
            float pGap = 10f;
            float pw = (w - m * 2 - pGap * 4f) / 5f;
            float ph = (gridBot - bodyTop - pGap * 2f) / 3f;
            int startIdx = charPresetPage * perPage;

            for (int k = 0; k < perPage; k++) {
                int pi = startIdx + k;
                if (pi >= presetCount) break;
                int rIdx = k / 5;
                int cIdx = k % 5;
                float cx0 = m + cIdx * (pw + pGap);
                float cy0 = bodyTop + rIdx * (ph + pGap);
                final int presetIdx = pi;
                boolean isActive = CharacterModel.PRESET_NAMES[pi].equals(cm.name);
                drawBtn(c, new RectF(cx0, cy0, cx0 + pw, cy0 + ph),
                        pi < chipLabels.length ? chipLabels[pi] : CharacterModel.PRESET_NAMES[pi],
                        isActive ? 0xFF1E3A68 : 0xFF141E36,
                        0xFF0B1120,
                        isActive ? 0xFFFDE047 : 0xFF38BDF8, h * 0.026f,
                        () -> actions.onApplyCharPreset(presetIdx));
            }

            // Clean Spacious Footer Bar: [◀ PREV]   PAGE 1/2 • 26 DANCERS   [RANDOM]   [NEXT ▶]
            float fTop = gridBot + 10f;
            float bSide = rowW * 0.24f;
            float bRand = rowW * 0.20f;
            drawBtn(c, new RectF(m, fTop, m + bSide, bot), "◀  PREV",
                    0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, h * 0.028f,
                    () -> { charPresetPage = (charPresetPage + totalPages - 1) % totalPages; invalidate(); });
            drawBtn(c, new RectF(w - m - bSide, fTop, w - m, bot), "NEXT  ▶",
                    0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, h * 0.028f,
                    () -> { charPresetPage = (charPresetPage + 1) % totalPages; invalidate(); });

            float midLeft = m + bSide + 12f;
            float midRight = w - m - bSide - 12f;
            drawBtn(c, new RectF(midRight - bRand, fTop, midRight, bot), "RANDOM",
                    0xFF7C3AED, 0xFF5B21B6, 0xFFC084FC, h * 0.026f,
                    () -> actions.onRandomizeChar());

            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(h * 0.028f);
            pText.setColor(0xFF94A3B8);
            c.drawText("PAGE " + (charPresetPage + 1) + " / " + totalPages + "  •  " + presetCount + " DANCERS",
                    (midLeft + midRight - bRand) * 0.5f, (fTop + bot) * 0.5f + h * 0.010f, pText);
        } else if (charSubTab == 1) {
            // SUB-TAB 1: 14-SLOT CHARACTER BUILDER (11 visual parts + Solo Special + Crowd Special + Breakdance Checkbox + bottom Randomize/Save bar!)
            float footerH = Math.max(42f, bodyH * 0.125f);
            float gridH = bodyH - footerH - 8f;
            int rows = 7;
            float rowGap = 6f;
            float rowH = (gridH - rowGap * (rows - 1)) / rows;
            float colW = (w - m * 2 - gap) * 0.5f;

            for (int s = 0; s < CharacterModel.SLOT_COUNT; s++) {
                int col = s / 7;
                int row = s % 7;
                float x0 = m + col * (colW + gap);
                float y0 = bodyTop + row * (rowH + rowGap);
                RectF cell = new RectF(x0, y0, x0 + colW, y0 + rowH);
                boolean sel = (s == state.charEditSlot);

                if (s == CharacterModel.SLOT_BREAKDANCE) {
                    // Dedicated interactive CHECKBOX cell for enabling/disabling Breakdancing!
                    boolean enabled = cm.allowBreakdance;
                    pFill.setColor(enabled ? 0xFF0E2A24 : 0xFF28121E);
                    c.drawRoundRect(cell, 12, 12, pFill);
                    pStroke.setColor(sel ? 0xFFFDE047 : (enabled ? 0xFF4ADE80 : 0xFFFB7185));
                    pStroke.setStrokeWidth(sel ? 2.6f : 1.8f);
                    c.drawRoundRect(cell, 12, 12, pStroke);

                    // Crisp visual checkbox square on the left side of the cell
                    float boxSz = rowH * 0.54f;
                    float bx0 = cell.left + 14f;
                    float by0 = cell.centerY() - boxSz * 0.5f;
                    RectF boxR = new RectF(bx0, by0, bx0 + boxSz, by0 + boxSz);
                    pFill.setColor(enabled ? 0xFF22C55E : 0xFF1E293B);
                    c.drawRoundRect(boxR, 6, 6, pFill);
                    pStroke.setColor(enabled ? 0xFFBBF7D0 : 0xFF64748B);
                    pStroke.setStrokeWidth(2.2f);
                    c.drawRoundRect(boxR, 6, 6, pStroke);
                    if (enabled) {
                        pText.setTextAlign(Paint.Align.CENTER);
                        pText.setTextSize(boxSz * 0.84f);
                        pText.setColor(0xFF052E16);
                        c.drawText("✓", boxR.centerX(), boxR.centerY() + boxSz * 0.30f, pText);
                    }

                    pText.setTextAlign(Paint.Align.LEFT);
                    pText.setTextSize(rowH * 0.36f);
                    pText.setColor(enabled ? 0xFFDCFCE7 : 0xFFFECDD3);
                    c.drawText("BREAKDANCING: " + (enabled ? "ON" : "OFF"),
                            boxR.right + 12f, cell.centerY() + rowH * 0.13f, pText);

                    final int slot = s;
                    zones.add(new ButtonZone(cell.left, cell.top, cell.right, cell.bottom, () -> {
                        actions.onSelectCharSlot(slot);
                        actions.onCycleCharSlot(slot, 1);
                    }));
                    continue;
                }

                boolean isSpecialSlot = (s == CharacterModel.SLOT_SOLO_SPECIAL || s == CharacterModel.SLOT_CROWD_SPECIAL);
                pFill.setColor(sel ? 0xFF1E2D52 : (isSpecialSlot ? 0xFF181436 : 0xFF10172D));
                c.drawRoundRect(cell, 12, 12, pFill);
                pStroke.setColor(sel ? 0xFFFDE047 : (isSpecialSlot ? 0xFFA855F7 : 0xFF334155));
                pStroke.setStrokeWidth(sel ? 2.6f : 1.6f);
                c.drawRoundRect(cell, 12, 12, pStroke);

                float arrowW = cell.width() * 0.14f;
                RectF prevR = new RectF(cell.left + 4, cell.top + 4, cell.left + 4 + arrowW, cell.bottom - 4);
                RectF nextR = new RectF(cell.right - 4 - arrowW, cell.top + 4, cell.right - 4, cell.bottom - 4);

                pFill.setColor(0xFF1E293B);
                c.drawRoundRect(prevR, 8, 8, pFill);
                c.drawRoundRect(nextR, 8, 8, pFill);

                pText.setTextAlign(Paint.Align.CENTER);
                pText.setTextSize(rowH * 0.44f);
                pText.setColor(isSpecialSlot ? 0xFFC084FC : 0xFF38BDF8);
                c.drawText("◀", prevR.centerX(), prevR.centerY() + rowH * 0.15f, pText);
                c.drawText("▶", nextR.centerX(), nextR.centerY() + rowH * 0.15f, pText);

                int reqT = state.trophyStore.getRequiredTrophies(s, cm.getSlotValue(s));
                boolean isLocked = reqT > state.trophyStore.getUnlockedCount();
                pSub.setTextAlign(Paint.Align.CENTER);
                pSub.setTextSize(rowH * 0.27f);
                pSub.setColor(isLocked ? 0xFFFB7185 : (isSpecialSlot ? 0xFFD8B4FE : 0xFF94A3B8));
                c.drawText(isLocked ? (CharacterModel.SLOT_LABELS[s] + " (" + reqT + "★)") : CharacterModel.SLOT_LABELS[s],
                        cell.centerX(), cell.top + rowH * 0.36f, pSub);

                pText.setTextSize(rowH * 0.34f);
                pText.setColor(isLocked ? 0xFFFDE047 : 0xFFFFFFFF);
                c.drawText(ellipsize((isLocked ? "🔒 " : "") + cm.getSlotValueName(s), 20), cell.centerX(), cell.top + rowH * 0.80f, pText);

                final int slot = s;
                zones.add(new ButtonZone(prevR.left, prevR.top, prevR.right, prevR.bottom, () -> {
                    actions.onSelectCharSlot(slot);
                    actions.onCycleCharSlot(slot, -1);
                }));
                zones.add(new ButtonZone(nextR.left, nextR.top, nextR.right, nextR.bottom, () -> {
                    actions.onSelectCharSlot(slot);
                    actions.onCycleCharSlot(slot, 1);
                }));
                zones.add(new ButtonZone(prevR.right, cell.top, nextR.left, cell.bottom, () -> {
                    actions.onSelectCharSlot(slot);
                    actions.onCycleCharSlot(slot, 1);
                }));
            }

            // Sleek Bottom Action Bar: [RANDOMIZE] + [★ SAVE TO MY SLOTS]
            float fTop = bodyTop + gridH + 8f;
            float hw = (w - m * 2f - gap) * 0.5f;
            drawBtn(c, new RectF(m, fTop, m + hw, bot), "RANDOMIZE LOOK",
                    0xFF7C3AED, 0xFF5B21B6, 0xFFC084FC, h * 0.026f, () -> actions.onRandomizeChar());
            drawBtn(c, new RectF(m + hw + gap, fTop, w - m, bot), "★ SAVE TO MY SLOTS",
                    0xFF065F46, 0xFF064E3B, 0xFF4ADE80, h * 0.026f, () -> { charSubTab = 2; invalidate(); });
        } else {
            // SUB-TAB 2: ALL 8 PERSISTENT NAMED CUSTOM CHARACTER SLOTS (Spacious 2x4 grid — NO paging needed!)
            float sGap = 12f;
            int sRows = 4;
            float sColW = (w - m * 2 - sGap) * 0.5f;
            float sRowH = (bodyH - sGap * (sRows - 1)) / sRows;

            for (int slotIdx = 0; slotIdx < CharacterModel.CUSTOM_SLOT_COUNT; slotIdx++) {
                final int idx = slotIdx;
                int col = slotIdx / 4;
                int row = slotIdx % 4;
                float sx0 = m + col * (sColW + sGap);
                float sy0 = bodyTop + row * (sRowH + sGap);

                CharacterModel saved = state.customCharSlots[slotIdx];
                boolean hasSaved = (saved != null);
                boolean isActive = hasSaved && saved.name != null && saved.name.equals(cm.name);

                float loadW = sColW * 0.62f;
                float saveW = sColW * 0.22f;
                float btnGap = 6f;

                String label = hasSaved
                        ? ((slotIdx + 1) + ".  " + ellipsize(saved.name, 16))
                        : ("SLOT " + (slotIdx + 1) + "  •  EMPTY");
                drawBtn(c, new RectF(sx0, sy0, sx0 + loadW, sy0 + sRowH), label,
                        isActive ? 0xFF1E3A68 : (hasSaved ? 0xFF141E36 : 0xFF0D1424),
                        0xFF0A0F1D,
                        isActive ? 0xFFFDE047 : (hasSaved ? 0xFF38BDF8 : 0xFF475569), h * 0.026f,
                        () -> {
                            if (state.customCharSlots[idx] != null) actions.onLoadCustomCharSlot(idx);
                            else actions.onSaveCustomCharSlot(idx);
                        });
                drawBtn(c, new RectF(sx0 + loadW + btnGap, sy0, sx0 + loadW + btnGap + saveW, sy0 + sRowH),
                        "SAVE", 0xFF065F46, 0xFF064E3B, 0xFF4ADE80, h * 0.024f,
                        () -> actions.onSaveCustomCharSlot(idx));
                drawBtn(c, new RectF(sx0 + loadW + saveW + btnGap * 2f, sy0, sx0 + sColW, sy0 + sRowH),
                        "✎", hasSaved ? 0xFF312E81 : 0xFF1E293B, 0xFF0F172A,
                        hasSaved ? 0xFFA5B4FC : 0xFF475569, h * 0.028f,
                        () -> actions.onRenameCustomCharSlot(idx));
            }
        }
    }

    private void drawTrophiesTab(Canvas c, int w, int h, float m, float top, float bot) {
        TrophyStore ts = state.trophyStore;
        int unlocked = ts.getUnlockedCount();
        int total = ts.getTotalCount();
        float gap = 10f;

        // Filter row: [ALL (245)] [UNLOCKED] [LOCKED]
        float fBot = top + (bot - top) * 0.145f;
        float fw = (w - m * 2 - gap * 2) / 3f;
        drawToggleBtn(c, new RectF(m, top, m + fw, fBot), "ALL (" + total + ")", state.trophyFilterMode == 0, 0xFF00F0FF, () -> {
            state.trophyFilterMode = 0; state.trophyScrollPage = 0;
        });
        drawToggleBtn(c, new RectF(m + fw + gap, top, m + fw * 2 + gap, fBot), "UNLOCKED (" + unlocked + ")", state.trophyFilterMode == 1, 0xFF4ADE80, () -> {
            state.trophyFilterMode = 1; state.trophyScrollPage = 0;
        });
        drawToggleBtn(c, new RectF(m + (fw + gap) * 2, top, w - m, fBot), "LOCKED (" + (total - unlocked) + ")", state.trophyFilterMode == 2, 0xFFFF2A85, () -> {
            state.trophyFilterMode = 2; state.trophyScrollPage = 0;
        });

        // Summary + Unlockable Wardrobe Roadmap Card
        float cardTop = fBot + 12f, cardBot = bot - (bot - top) * 0.18f;
        RectF card = new RectF(m, cardTop, w - m, cardBot);
        pFill.setColor(0xFF10172E);
        c.drawRoundRect(card, 14, 14, pFill);
        pStroke.setColor(0x66A855F7);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(card, 14, 14, pStroke);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.030f);
        pText.setColor(0xFFFACC15);
        c.drawText("WARDROBE UNLOCK MILESTONES (45+ NEW COSMIC PIECES!)", card.left + 18, card.top + 38, pText);

        // Show next 6 upcoming unlockable pieces clearly!
        float ry = card.top + 76;
        float rStep = (card.height() - 92) / 6f;
        int shown = 0;
        for (int i = 0; i < ts.unlockRules.size() && shown < 6; i++) {
            TrophyStore.UnlockRule r = ts.unlockRules.get(i);
            if (r.requiredTrophies <= unlocked && ts.unlockRules.size() - i > 6) continue;
            boolean ok = unlocked >= r.requiredTrophies;
            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(rStep * 0.50f);
            pText.setColor(ok ? 0xFF4ADE80 : 0xFFE2E8F0);
            c.drawText((ok ? "✓ " : "🔒 ") + r.label + "  [" + CharacterModel.SLOT_LABELS[r.slot] + "]", card.left + 20, ry, pText);

            pSub.setTextAlign(Paint.Align.RIGHT);
            pSub.setTextSize(rStep * 0.46f);
            pSub.setColor(ok ? 0xFF4ADE80 : 0xFFFDE047);
            c.drawText(ok ? "UNLOCKED!" : (r.requiredTrophies + " ★ TROPHIES"), card.right - 20, ry, pSub);
            ry += rStep;
            shown++;
        }

        // Page navigation controls synced with TopStageView Trophy Hall!
        int filteredCount = 0;
        for (int i = 0; i < ts.catalog.size(); i++) {
            boolean u = ts.isUnlocked(ts.catalog.get(i).id);
            if (state.trophyFilterMode == 1 && !u) continue;
            if (state.trophyFilterMode == 2 && u) continue;
            filteredCount++;
        }
        int totalPages = Math.max(1, (filteredCount + 11) / 12);
        if (state.trophyScrollPage >= totalPages) state.trophyScrollPage = totalPages - 1;

        float pTop = cardBot + 10f;
        drawBtn(c, new RectF(m, pTop, m + w * 0.28f, bot), "◀ PREV PAGE", 0xFF1E293B, 0xFF0F172A, 0xFF64748B, h * 0.028f,
                () -> state.trophyScrollPage = Math.max(0, state.trophyScrollPage - 1));
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.030f);
        pText.setColor(0xFF00F0FF);
        c.drawText("PAGE " + (state.trophyScrollPage + 1) + " / " + totalPages, w * 0.5f, (pTop + bot) * 0.5f + h * 0.011f, pText);
        drawBtn(c, new RectF(w - m - w * 0.28f, pTop, w - m, bot), "NEXT PAGE ▶", 0xFF1E293B, 0xFF0F172A, 0xFF64748B, h * 0.028f,
                () -> state.trophyScrollPage = Math.min(totalPages - 1, state.trophyScrollPage + 1));
    }

    public void scrollSavedSongIntoView(int songIdx) {
        if (songIdx < 0) return;
        savedScrollPage = songIdx / 4;
        invalidate();
    }

    private void drawSavedSongsTab(Canvas c, int w, int h, float m, float top, float bot) {
        List<SongLibraryStore.SavedSongEntry> saved = state.savedSongsCache;

        // Top Row: [＋ IMPORT AUDIO] + [⇅ SORT: RECENT / A-Z] + Instant Difficulty Pill [◀ LV.X ▶] right on Song Select!
        float importBarH = h * 0.084f;
        float diffBoxW = w * 0.33f;
        float sortBoxW = w * 0.23f;
        float barGap = 8f;
        float importRight = w - m - diffBoxW - sortBoxW - barGap * 2f;
        RectF importR = new RectF(m, top, importRight, top + importBarH);
        drawBtn(c, importR, "＋ IMPORT LOCAL AUDIO",
                0xFF0E7490, 0xFF155E75, 0xFF22D3EE, h * 0.023f, () -> actions.onImportLocalAudioClicked());

        boolean isAlpha = (state.savedSortMode == GameState.SORT_ALPHA);
        RectF sortR = new RectF(importR.right + barGap, top, importR.right + barGap + sortBoxW, top + importBarH);
        drawToggleBtn(c, sortR, isAlpha ? "⇅ SORT: A–Z" : "⇅ SORT: ADDED",
                isAlpha, isAlpha ? 0xFFFACC15 : 0xFF38BDF8, () -> actions.onToggleSavedSort());

        float dLeft = sortR.right + barGap;
        float dArrowW = diffBoxW * 0.24f;
        int d1 = state.p1Difficulty;
        drawBtn(c, new RectF(dLeft, top, dLeft + dArrowW, top + importBarH), "◀",
                0xFF1E293B, 0xFF0F172A, StepChart.difficultyColor(d1), h * 0.028f,
                () -> actions.onSetDifficulty(0, d1 - 1));
        RectF dMid = new RectF(dLeft + dArrowW + 4, top, w - m - dArrowW - 4, top + importBarH);
        pFill.setColor(0xFF111932);
        c.drawRoundRect(dMid, 10, 10, pFill);
        pStroke.setColor(StepChart.difficultyColor(d1));
        pStroke.setStrokeWidth(2.2f);
        c.drawRoundRect(dMid, 10, 10, pStroke);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.024f);
        pText.setColor(StepChart.difficultyColor(d1));
        c.drawText("LV." + d1 + " " + StepChart.difficultyLabel(d1), dMid.centerX(), dMid.centerY() + h * 0.009f, pText);
        drawBtn(c, new RectF(w - m - dArrowW, top, w - m, top + importBarH), "▶",
                0xFF1E293B, 0xFF0F172A, StepChart.difficultyColor(d1), h * 0.028f,
                () -> actions.onSetDifficulty(0, d1 + 1));

        float listTop = importR.bottom + 10f;
        int perPage = 4;
        int totalPages = Math.max(1, (saved.size() + perPage - 1) / perPage);
        if (savedScrollPage >= totalPages) savedScrollPage = totalPages - 1;

        if (saved.isEmpty()) {
            RectF box = new RectF(m, listTop + 12, w - m, bot - 12);
            pFill.setColor(0xFF10172C);
            c.drawRoundRect(box, 16, 16, pFill);
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(h * 0.040f);
            pText.setColor(0xFF94A3B8);
            c.drawText("No Saved Songs Yet!", box.centerX(), box.centerY() - 22, pText);
            pSub.setTextAlign(Paint.Align.CENTER);
            pSub.setTextSize(h * 0.028f);
            pSub.setColor(0xFF64748B);
            c.drawText("Tap IMPORT LOCAL AUDIO above, or build any YouTube track!", box.centerX(), box.centerY() + 24, pSub);
            return;
        }

        float listBot = (totalPages > 1) ? (bot - h * 0.088f) : bot;
        float rowGap = 8f;
        float rowH = (listBot - listTop - rowGap * (perPage - 1)) / perPage;

        int start = savedScrollPage * perPage;
        for (int i = 0; i < perPage && (start + i) < saved.size(); i++) {
            final SongLibraryStore.SavedSongEntry e = saved.get(start + i);
            boolean canRefresh = (e.youtubeUrl != null && !e.youtubeUrl.isEmpty());
            boolean isLocal = (e.songId != null && e.songId.startsWith("local_"));
            float rightBtnsW = canRefresh ? 184f : 96f;
            RectF row = new RectF(m, listTop + i * (rowH + rowGap), w - m - rightBtnsW, listTop + i * (rowH + rowGap) + rowH);
            boolean sel = e.songId.equals(state.selectedSavedSongId);
            pFill.setColor(sel ? 0xFF1D3557 : 0xFF111932);
            c.drawRoundRect(row, 14, 14, pFill);
            pStroke.setColor(sel ? 0xFF34D399 : 0xFF334155);
            pStroke.setStrokeWidth(sel ? 3f : 1.8f);
            c.drawRoundRect(row, 14, 14, pStroke);

            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(rowH * 0.30f);
            pText.setColor(0xFFFFFFFF);
            String badge = isLocal ? "[LOCAL] " : (canRefresh ? "[YT] " : "");
            c.drawText(ellipsize(badge + e.title, 32), row.left + 18, row.top + rowH * 0.42f, pText);

            int secs = Math.max(0, Math.round(e.durationSec));
            String durTxt = String.format("%d:%02d", secs / 60, secs % 60);
            pSub.setTextAlign(Paint.Align.LEFT);
            pSub.setTextSize(rowH * 0.23f);
            pSub.setColor(isLocal ? 0xFF38BDF8 : 0xFF94A3B8);
            c.drawText(Math.round(e.bpm) + " BPM  •  " + durTxt + "  •  " + ellipsize(e.artist, 18), row.left + 18, row.top + rowH * 0.78f, pSub);

            SongLibraryStore.HighScoreEntry best = state.libraryStore.getBestAnyDifficulty(e.songId);
            if (best != null) {
                pText.setTextAlign(Paint.Align.RIGHT);
                pText.setTextSize(rowH * 0.42f);
                pText.setColor(RhythmPlayerEngine.gradeColor(best.grade));
                c.drawText(best.grade, row.right - 18, row.top + rowH * 0.56f, pText);
                pSub.setTextAlign(Paint.Align.RIGHT);
                pSub.setTextSize(rowH * 0.20f);
                pSub.setColor(0xFFFACC15);
                c.drawText(String.format("%,d", best.score), row.right - 18, row.top + rowH * 0.84f, pSub);
            }

            zones.add(new ButtonZone(row.left, row.top, row.right, row.bottom, () -> actions.onSelectSavedSong(e)));

            // 1-Tap Re-Download & Re-Chart button for YouTube saved tracks (fixes any older truncated download!)
            if (canRefresh) {
                RectF refR = new RectF(row.right + 8, row.top, row.right + 88, row.bottom);
                drawBtn(c, refR, "↻", 0xFF0369A1, 0xFF0C4A6E, 0xFF38BDF8, rowH * 0.40f,
                        () -> actions.onRefreshSavedSong(e));
            }
            // Delete button
            RectF delR = new RectF(w - m - 86, row.top, w - m, row.bottom);
            drawBtn(c, delR, "✕", 0xFF7F1D1D, 0xFF450A0A, 0xFFFB7185, rowH * 0.35f,
                    () -> actions.onDeleteSavedSong(e.songId));
        }

        // Pagination row
        if (totalPages > 1) {
            drawBtn(c, new RectF(m, listBot + 8, m + 160, bot), "◀ PREV", 0xFF1E293B, 0xFF0F172A, 0xFF475569, h * 0.028f,
                    () -> { savedScrollPage = Math.max(0, savedScrollPage - 1); invalidate(); });
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(h * 0.03f);
            pText.setColor(0xFF94A3B8);
            c.drawText("Page " + (savedScrollPage + 1) + " / " + totalPages, w * 0.5f, bot - 16, pText);
            drawBtn(c, new RectF(w - m - 160, listBot + 8, w - m, bot), "NEXT ▶", 0xFF1E293B, 0xFF0F172A, 0xFF475569, h * 0.028f,
                    () -> { savedScrollPage = Math.min(totalPages - 1, savedScrollPage + 1); invalidate(); });
        }
    }

    // ---- 4. BUILDING DECK ----

    private void drawBuildingDeck(Canvas c, int w, int h) {
        float m = w * 0.08f;
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.048f);
        pText.setColor(state.buildError != null ? 0xFFFB7185 : 0xFF38BDF8);
        c.drawText(state.buildError != null ? "COULD NOT EXTRACT TRACK" : "ANALYZING AUDIO & BEATS...",
                w * 0.5f, h * 0.28f, pText);

        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(h * 0.032f);
        pSub.setColor(0xFFE2E8F0);
        c.drawText(ellipsize(state.buildError != null ? state.buildError : state.buildStatus, 58),
                w * 0.5f, h * 0.40f, pSub);

        if (state.buildError != null) {
            drawBtn(c, new RectF(m, h * 0.56f, w * 0.48f, h * 0.76f), "RETRY YOUTUBE", 0xFF06B6D4, 0xFF2563EB, 0xFFBAE6FD, h * 0.036f,
                    () -> actions.onBuildAndPlay());
            drawBtn(c, new RectF(w * 0.52f, h * 0.56f, w - m, h * 0.76f), "SAVED SONGS", 0xFF059669, 0xFF047857, 0xFF4ADE80, h * 0.036f,
                    () -> {
                        actions.onCancelBuild();
                        actions.onSelectHubTab(GameState.HUB_SAVED);
                    });
        }
        drawBtn(c, new RectF(w * 0.30f, h * 0.80f, w * 0.70f, h * 0.93f), "CANCEL / BACK", 0xFF334155, 0xFF1E293B, 0xFF94A3B8, h * 0.034f,
                () -> actions.onCancelBuild());
    }

    // ---- 5. LIVE GAMEPLAY MULTI-TOUCH ARCADE ARROW PAD DECK ----

    private boolean touchArrowsLocked = false;

    private void drawPlayingTouchPadDeck(Canvas c, int w, int h) {
        // Row 1: Gameplay utility bar (Pause, Restart, Touch Pad Lock, Exit)
        float barH = Math.max(48f, Math.min(96f, h * 0.105f));
        float m = 12f;
        float gapTop = 8f;
        float bw = (w - m * 2 - gapTop * 3) / 4f;
        float r1Txt = Math.min(barH * 0.34f, bw * 0.135f);
        drawBtn(c, new RectF(m, 6, m + bw, barH),
                state.pauseConfirmExit ? "◀ CANCEL" : (state.paused ? "▶ RESUME" : "❚❚ PAUSE"),
                state.pauseConfirmExit ? 0xFF059669 : 0xFF1E293B,
                state.pauseConfirmExit ? 0xFF047857 : 0xFF0F172A,
                state.pauseConfirmExit ? 0xFF4ADE80 : 0xFF38BDF8, r1Txt, () -> actions.onTogglePause());
        drawBtn(c, new RectF(m + (bw + gapTop), 6, m + bw * 2 + gapTop, barH), "↻ RESTART",
                0xFF1E293B, 0xFF0F172A, 0xFFFACC15, r1Txt, () -> actions.onRestartSong());
        drawBtn(c, new RectF(m + (bw + gapTop) * 2, 6, m + bw * 3 + gapTop * 2, barH),
                touchArrowsLocked ? "PAD: LOCKED" : "TOUCH: ON",
                touchArrowsLocked ? 0xFF3B1F3A : 0xFF1E293B, 0xFF0F172A,
                touchArrowsLocked ? 0xFFF472B6 : 0xFF4ADE80, r1Txt * 0.94f, () -> touchArrowsLocked = !touchArrowsLocked);
        drawBtn(c, new RectF(m + (bw + gapTop) * 3, 6, w - m, barH),
                state.pauseConfirmExit ? "✓ CONFIRM QUIT" : "✕ EXIT",
                state.pauseConfirmExit ? 0xFFDC2626 : 0xFF7F1D1D,
                state.pauseConfirmExit ? 0xFF991B1B : 0xFF450A0A,
                state.pauseConfirmExit ? 0xFFFDE047 : 0xFFFB7185,
                state.pauseConfirmExit ? r1Txt * 0.88f : r1Txt, () -> actions.onExitSong());

        // Row 2: Live Latency / Audio Sync Calibrator Bar (-10ms, Current + Avg Timing, +10ms, Auto-Sync!)
        float syncTop = barH + 6f;
        float syncH = Math.max(44f, Math.min(84f, h * 0.095f));
        float syncBot = syncTop + syncH;
        float syncTxt = Math.min(syncH * 0.33f, w * 0.024f);
        drawBtn(c, new RectF(m, syncTop, m + w * 0.16f, syncBot), "SYNC -10",
                0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, syncTxt, () -> actions.onAdjustAudioOffset(-10));
        drawBtn(c, new RectF(m + w * 0.17f, syncTop, m + w * 0.33f, syncBot), "SYNC +10",
                0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, syncTxt, () -> actions.onAdjustAudioOffset(10));

        RectF syncInfo = new RectF(m + w * 0.34f, syncTop, w - m - w * 0.25f, syncBot);
        pFill.setColor(0xFF0E162B);
        c.drawRoundRect(syncInfo, 12, 12, pFill);
        pStroke.setColor(0xFF334155);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(syncInfo, 12, 12, pStroke);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(syncTxt);
        pText.setColor(0xFFE2E8F0);
        String syncStatus = "SYNC " + (state.audioOffsetMs >= 0 ? "+" : "") + state.audioOffsetMs + "ms";
        if (state.engines[0].timingSampleCount >= 3) {
            float avg = state.engines[0].getAvgTimingMs();
            syncStatus += String.format(" | AVG %+dms", Math.round(avg));
        }
        c.drawText(syncStatus, syncInfo.centerX(), syncInfo.centerY() + syncTxt * 0.34f, pText);

        boolean canAuto = state.engines[0].timingSampleCount >= 3;
        drawBtn(c, new RectF(w - m - w * 0.24f, syncTop, w - m, syncBot),
                canAuto ? "⚡ AUTO-SYNC" : "AUTO-SYNC",
                canAuto ? 0xFF065F46 : 0xFF1E293B, 0xFF0F172A,
                canAuto ? 0xFF4ADE80 : 0xFF475569, syncTxt, () -> actions.onAutoCalibrateSync());

        float padTop = syncBot + 10f;
        float padBot = h - 12f;

        // While PAUSED, show instant Mid-Song Lane Orientation, Zoom & Arrow Glyph Quick Controls!
        if (state.paused) {
            activeTouchArrowCount = 0;
            RectF pBox = new RectF(m, padTop, w - m, padBot);
            pFill.setColor(0xFF0C1226);
            c.drawRoundRect(pBox, 18, 18, pFill);
            pStroke.setColor(0xFF38BDF8);
            pStroke.setStrokeWidth(2.4f);
            c.drawRoundRect(pBox, 18, 18, pStroke);

            float pm = m + 14f, pGap = 8f;
            float innerH = padBot - padTop;
            float sRef = Math.min(w, h);
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(Math.min(h * 0.030f, sRef * 0.034f));
            pText.setColor(0xFFFDE047);
            c.drawText("MID-SONG LANE & GLYPH SETTINGS", pBox.centerX(), padTop + innerH * 0.11f, pText);

            // 4 Orientation Buttons
            float r1T = padTop + innerH * 0.17f, r1B = padTop + innerH * 0.39f;
            float ow = (w - pm * 2 - pGap * 3) / 4f;
            for (int i = 0; i < 4; i++) {
                final int dir = i;
                drawToggleBtn(c, new RectF(pm + i * (ow + pGap), r1T, pm + i * (ow + pGap) + ow, r1B),
                        GameState.LANE_ORIENT_SHORT[i], state.laneOrientation == i, 0xFF00F0FF,
                        () -> actions.onSetLaneOrientation(dir));
            }

            // Zoom Out / Label / Zoom In
            float r2T = r1B + 12f, r2B = padTop + innerH * 0.65f;
            float zSideW = Math.min(w * 0.28f, (w - pm * 2) * 0.30f);
            drawBtn(c, new RectF(pm, r2T, pm + zSideW, r2B), "－ ZOOM OUT",
                    0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, Math.min(h * 0.023f, sRef * 0.025f), () -> actions.onAdjustLaneZoom(-1));
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(Math.min(h * 0.030f, sRef * 0.030f));
            pText.setColor(0xFF00F0FF);
            c.drawText("ZOOM: " + state.getLaneZoomLabel(), pBox.centerX(), (r2T + r2B) * 0.5f + h * 0.010f, pText);
            drawBtn(c, new RectF(w - pm - zSideW, r2T, w - pm, r2B), "＋ ZOOM IN",
                    0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, Math.min(h * 0.023f, sRef * 0.025f), () -> actions.onAdjustLaneZoom(1));

            // Glyph Switcher
            float r3T = r2B + 12f, r3B = padBot - 14f;
            float gSideW = Math.min(w * 0.24f, (w - pm * 2) * 0.26f);
            drawBtn(c, new RectF(pm, r3T, pm + gSideW, r3B), "◀ GLYPH",
                    0xFF1E293B, 0xFF0F172A, 0xFFF472B6, Math.min(h * 0.024f, sRef * 0.025f), () -> actions.onCycleArrowGlyph(-1));
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(Math.min(h * 0.030f, sRef * 0.030f));
            pText.setColor(0xFFFDE047);
            c.drawText(GameState.ARROW_GLYPH_NAMES[state.arrowGlyphStyle], pBox.centerX(), (r3T + r3B) * 0.5f + h * 0.010f, pText);
            drawBtn(c, new RectF(w - pm - gSideW, r3T, w - pm, r3B), "GLYPH ▶",
                    0xFF1E293B, 0xFF0F172A, 0xFFF472B6, Math.min(h * 0.024f, sRef * 0.025f), () -> actions.onCycleArrowGlyph(1));
            return;
        }

        if (touchArrowsLocked) {
            activeTouchArrowCount = 0;
            RectF lockedBox = new RectF(m, padTop, w - m, padBot);
            pFill.setColor(0xFF0B1122);
            c.drawRoundRect(lockedBox, 20, 20, pFill);
            pStroke.setColor(0xFF334155);
            pStroke.setStrokeWidth(2.5f);
            c.drawRoundRect(lockedBox, 20, 20, pStroke);
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(h * 0.038f);
            pText.setColor(0xFF94A3B8);
            c.drawText("TOUCH ARROWS LOCKED (USB DANCE PAD MODE)", lockedBox.centerX(), lockedBox.centerY() - 10, pText);
            pSub.setTextAlign(Paint.Align.CENTER);
            pSub.setTextSize(h * 0.024f);
            pSub.setColor(0xFF64748B);
            c.drawText("Tap TOUCH: LOCKED above to re-enable screen arrows", lockedBox.centerX(), lockedBox.centerY() + 26, pSub);
            return;
        }

        if (!state.twoPlayerMode) {
            // Giant 1-Player 4-column Arcade Touch Pad!
            activeTouchArrowCount = 4;
            float gap = 14f;
            float lw = (w - m * 2 - gap * 3) / 4f;
            for (int l = 0; l < 4; l++) {
                touchArrowRects[l].set(m + l * (lw + gap), padTop, m + l * (lw + gap) + lw, padBot);
                touchArrowPlayer[l] = 0;
                touchArrowLane[l] = l;
                drawTouchArrowPanel(c, touchArrowRects[l], 0, l, state.engines[0].laneHeld[l], 0xFF22D3EE);
            }
        } else {
            // 2-Player Side-by-Side Arcade Touch Pads (P1 Left half, P2 Right half - classic diamond layout!)
            activeTouchArrowCount = 8;
            float halfW = (w - m * 3) * 0.5f;
            RectF p1Area = new RectF(m, padTop, m + halfW, padBot);
            RectF p2Area = new RectF(m * 2 + halfW, padTop, w - m, padBot);
            layoutDiamondTouchPad(0, p1Area, 0);
            layoutDiamondTouchPad(4, p2Area, 1);

            drawDiamondCenterHub(c, p1Area, "P1", "TOUCH", 0xFF22D3EE);
            drawDiamondCenterHub(c, p2Area, "P2", "TOUCH", 0xFFF43F5E);

            for (int i = 0; i < 8; i++) {
                int p = touchArrowPlayer[i];
                int l = touchArrowLane[i];
                drawTouchArrowPanel(c, touchArrowRects[i], p, l, state.engines[p].laneHeld[l],
                        p == 0 ? 0xFF22D3EE : 0xFFF43F5E);
            }
        }
    }

    private void layoutDiamondTouchPad(int baseIdx, RectF area, int playerIdx) {
        float gap = 10f;
        float cw = (area.width() - gap * 2) / 3f;
        float ch = (area.height() - gap * 2) / 3f;
        // Classic 4-panel diamond: Left (1,0), Down (2,1), Up (0,1), Right (1,2) - expanded slightly for comfy thumbs!
        int[][] rc = {{1, 0}, {2, 1}, {0, 1}, {1, 2}};
        for (int l = 0; l < 4; l++) {
            float x = area.left + rc[l][1] * (cw + gap);
            float y = area.top + rc[l][0] * (ch + gap);
            touchArrowRects[baseIdx + l].set(x, y, x + cw, y + ch);
            touchArrowPlayer[baseIdx + l] = playerIdx;
            touchArrowLane[baseIdx + l] = l;
        }
    }

    private void drawDiamondCenterHub(Canvas c, RectF area, String pTag, String sub, int accent) {
        float gap = 10f;
        float cw = (area.width() - gap * 2) / 3f;
        float ch = (area.height() - gap * 2) / 3f;
        tmp.set(area.left + cw + gap, area.top + ch + gap, area.left + cw * 2 + gap, area.top + ch * 2 + gap);
        pFill.setColor(0xFF0E1528);
        c.drawRoundRect(tmp, 18, 18, pFill);
        pStroke.setColor(0x44475569);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(tmp, 18, 18, pStroke);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(ch * 0.24f);
        pText.setColor(accent);
        c.drawText(pTag, tmp.centerX(), tmp.centerY() - ch * 0.02f, pText);
        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(ch * 0.13f);
        pSub.setColor(0xFF64748B);
        c.drawText(sub, tmp.centerX(), tmp.centerY() + ch * 0.20f, pSub);
    }

    private void drawTouchArrowPanel(Canvas c, RectF r, int playerIdx, int lane, boolean held, int playerAccent) {
        int laneCol = LTekPadRenderer.laneColor(lane);
        pFill.setColor(held ? laneCol : 0xFF151E38);
        c.drawRoundRect(r, 20, 20, pFill);
        pStroke.setColor(held ? 0xFFFFFFFF : laneCol);
        pStroke.setStrokeWidth(held ? 5f : 3f);
        c.drawRoundRect(r, 20, 20, pStroke);

        // Bold arrow icon
        float sz = Math.min(r.width(), r.height()) * 0.56f;
        float rad = sz * 0.5f;
        arrowPath.reset();
        arrowPath.moveTo(0, -rad);
        arrowPath.lineTo(rad * 0.92f, -rad * 0.02f);
        arrowPath.lineTo(rad * 0.44f, -rad * 0.02f);
        arrowPath.lineTo(rad * 0.44f, rad * 0.92f);
        arrowPath.lineTo(-rad * 0.44f, rad * 0.92f);
        arrowPath.lineTo(-rad * 0.44f, -rad * 0.02f);
        arrowPath.lineTo(-rad * 0.92f, -rad * 0.02f);
        arrowPath.close();

        float deg = (lane == 0) ? -90f : (lane == 1 ? 180f : (lane == 3 ? 90f : 0f));
        c.save();
        c.translate(r.centerX(), r.centerY());
        c.rotate(deg);
        pFill.setColor(held ? 0xFFFFFFFF : laneCol);
        c.drawPath(arrowPath, pFill);
        c.restore();

        // Corner player badge
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(Math.max(18f, r.height() * 0.11f));
        pText.setColor(held ? 0xFF0A0F1F : playerAccent);
        c.drawText("P" + (playerIdx + 1), r.left + 12, r.top + 28, pText);
    }

    // ---- 6. RESULTS DECK ----

    private void drawResultsDeck(Canvas c, int w, int h) {
        float m = w * 0.05f;
        boolean saved = state.activeChartP1 != null && state.activeChartP1.isSavedLocally;

        drawBtn(c, new RectF(m, h * 0.08f, w - m, h * 0.29f),
                "↻   PLAY THIS SONG AGAIN", 0xFF06B6D4, 0xFF2563EB, 0xFFFDE047, h * 0.048f,
                () -> actions.onRestartSong());

        drawBtn(c, new RectF(m, h * 0.34f, w - m, h * 0.54f),
                saved ? "✓  SAVED IN LOCAL SONG LIBRARY" : "💾  SAVE SONG & STEP CHART TO LOCAL STORAGE",
                saved ? 0xFF065F46 : 0xFF7C3AED, saved ? 0xFF064E3B : 0xFF5B21B6,
                saved ? 0xFF4ADE80 : 0xFFC084FC, h * 0.036f,
                () -> actions.onSaveCurrentChartNow());

        float gap = w * 0.03f;
        float hw = (w - m * 2 - gap) * 0.5f;
        drawBtn(c, new RectF(m, h * 0.60f, m + hw, h * 0.86f),
                "SONG / DANCER HUB", 0xFF1E293B, 0xFF0F172A, 0xFF38BDF8, h * 0.038f,
                () -> actions.onOpenSetupHub());
        drawBtn(c, new RectF(m + hw + gap, h * 0.60f, w - m, h * 0.86f),
                "HOME / PAD CONFIG", 0xFF1E293B, 0xFF0F172A, 0xFFF43F5E, h * 0.038f,
                () -> actions.onGoHome());
    }

    // ---- 7. SOUND & EQ MIXER DECK (Volume Sliders + Live Hardware Bass & Treble EQ!) ----

    private void drawSoundSettingsDeck(Canvas c, int w, int h) {
        float m = w * 0.04f;
        float gap = 12f;

        // Top Header Bar: Title + [MUTE ALL] + [RESET EQ] + [◀ BACK]
        float hdrTop = h * 0.032f, hdrBot = h * 0.132f;
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.042f);
        pText.setColor(0xFF00F0FF);
        c.drawText("🔊 SOUND & EQ MIXER", m, hdrTop + (hdrBot - hdrTop) * 0.68f, pText);

        float btnBackW = w * 0.17f;
        float btnResetW = w * 0.17f;
        float btnMuteW = w * 0.18f;
        float xBack = w - m - btnBackW;
        float xReset = xBack - gap - btnResetW;
        float xMute = xReset - gap - btnMuteW;

        drawToggleBtn(c, new RectF(xMute, hdrTop, xMute + btnMuteW, hdrBot),
                isAudioMuted ? "🔇 MUTED" : "🔊 UNMUTED", !isAudioMuted,
                isAudioMuted ? 0xFFFB7185 : 0xFF34D399, () -> actions.onToggleMute());
        drawBtn(c, new RectF(xReset, hdrTop, xReset + btnResetW, hdrBot),
                "RESET EQ", 0xFF334155, 0xFF1E293B, 0xFF94A3B8, h * 0.025f, () -> {
                    actions.onSetMusicVolume(1.0f, true);
                    actions.onSetAnnouncerVolume(0.95f, true);
                    actions.onSetEq(0, 0, true);
                });
        drawBtn(c, new RectF(xBack, hdrTop, w - m, hdrBot),
                "◀ BACK", 0xFF7C3AED, 0xFF4C1D95, 0xFFE9D5FF, h * 0.028f, () -> actions.onGoHome());

        // 4 Spacious Live-Draggable Sliders (Music Vol, Announcer Vol, Bass EQ, Treble EQ)
        float slAreaTop = h * 0.156f;
        float slAreaBot = h * 0.728f;
        float slGap = h * 0.018f;
        float slH = (slAreaBot - slAreaTop - slGap * 3f) / 4f;

        String musicTxt = Math.round(state.musicVolume * 100f) + "%";
        drawSoundSliderRow(c, 0, m, slAreaTop, w - m * 2f, slH,
                "♫  MUSIC VOLUME", musicTxt, state.musicVolume, false, 0xFF00F0FF,
                () -> actions.onSetMusicVolume(Math.max(0f, state.musicVolume - 0.10f), true),
                () -> actions.onSetMusicVolume(Math.min(1f, state.musicVolume + 0.10f), true));

        String annTxt = Math.round(state.announcerVolume * 100f) + "%";
        drawSoundSliderRow(c, 1, m, slAreaTop + (slH + slGap), w - m * 2f, slH,
                "🎤  ANNOUNCER VOLUME", annTxt, state.announcerVolume, false, 0xFFFF2A85,
                () -> actions.onSetAnnouncerVolume(Math.max(0f, state.announcerVolume - 0.10f), true),
                () -> actions.onSetAnnouncerVolume(Math.min(1f, state.announcerVolume + 0.10f), true));

        String bassTxt = (state.eqBassDb > 0 ? "+" : "") + state.eqBassDb + " dB";
        drawSoundSliderRow(c, 2, m, slAreaTop + (slH + slGap) * 2f, w - m * 2f, slH,
                "🔊  MUSIC BASS EQ  (60–250 Hz)", bassTxt, (state.eqBassDb + 10f) / 20f, true, 0xFFA855F7,
                () -> actions.onSetEq(Math.max(-10, state.eqBassDb - 1), state.eqTrebleDb, true),
                () -> actions.onSetEq(Math.min(10, state.eqBassDb + 1), state.eqTrebleDb, true));

        String trebTxt = (state.eqTrebleDb > 0 ? "+" : "") + state.eqTrebleDb + " dB";
        drawSoundSliderRow(c, 3, m, slAreaTop + (slH + slGap) * 3f, w - m * 2f, slH,
                "✨  MUSIC TREBLE EQ  (3.5–14 kHz)", trebTxt, (state.eqTrebleDb + 10f) / 20f, true, 0xFFFACC15,
                () -> actions.onSetEq(state.eqBassDb, Math.max(-10, state.eqTrebleDb - 1), true),
                () -> actions.onSetEq(state.eqBassDb, Math.min(10, state.eqTrebleDb + 1), true));

        // Quick EQ Presets + Test Announcer Voice Row
        float preTop = h * 0.748f, preBot = h * 0.844f;
        float pw = (w - m * 2f - gap * 4f) / 5f;
        drawToggleBtn(c, new RectF(m, preTop, m + pw, preBot),
                "FLAT (0/0)", state.eqBassDb == 0 && state.eqTrebleDb == 0, 0xFF94A3B8,
                () -> actions.onSetEq(0, 0, true));
        drawToggleBtn(c, new RectF(m + (pw + gap), preTop, m + pw * 2f + gap, preBot),
                "CLUB BASS", state.eqBassDb == 6 && state.eqTrebleDb == 2, 0xFFA855F7,
                () -> actions.onSetEq(6, 2, true));
        drawToggleBtn(c, new RectF(m + (pw + gap) * 2f, preTop, m + pw * 3f + gap * 2f, preBot),
                "CRISP HI", state.eqBassDb == -1 && state.eqTrebleDb == 5, 0xFFFACC15,
                () -> actions.onSetEq(-1, 5, true));
        drawToggleBtn(c, new RectF(m + (pw + gap) * 3f, preTop, m + pw * 4f + gap * 3f, preBot),
                "PARTY V-EQ", state.eqBassDb == 5 && state.eqTrebleDb == 5, 0xFF00F0FF,
                () -> actions.onSetEq(5, 5, true));
        drawBtn(c, new RectF(m + (pw + gap) * 4f, preTop, w - m, preBot),
                "🎤 TEST MC", 0xFFEC4899, 0xFF9D174D, 0xFFFBCFE8, h * 0.026f,
                () -> actions.onTestAnnouncerVoice());

        // Bottom Row: Quick Announcer ON/OFF, Announcer Voice (Female/Male), Menu BGM Mode
        float botTop = h * 0.864f, botBot = h * 0.962f;
        float w3 = (w - m * 2f - gap * 2f) / 3f;
        drawToggleBtn(c, new RectF(m, botTop, m + w3, botBot),
                state.announcerEnabled ? "MC ANNOUNCER: ON" : "MC ANNOUNCER: OFF",
                state.announcerEnabled, 0xFFFF2A85, () -> actions.onToggleAnnouncer());
        int vMode = state.announcerVoice % GameState.ANNOUNCER_VOICE_NAMES.length;
        drawToggleBtn(c, new RectF(m + w3 + gap, botTop, m + w3 * 2f + gap, botBot),
                "VOICE: " + GameState.ANNOUNCER_VOICE_NAMES[vMode],
                state.announcerEnabled, (vMode == GameState.VOICE_MALE) ? 0xFF00F0FF : 0xFFF472B6,
                () -> actions.onToggleAnnouncerGender());
        drawToggleBtn(c, new RectF(m + (w3 + gap) * 2f, botTop, w - m, botBot),
                "♫ BGM: " + ellipsize(state.getMenuBgmLabel(), 16),
                state.menuBgmMode != GameState.MENU_BGM_OFF, 0xFFA855F7,
                () -> actions.onCycleMenuBgmMode());
    }

    private void drawSoundSliderRow(Canvas c, int sliderIdx, float x, float y, float w, float h,
                                    String label, String valText, float norm01, boolean bipolar, int accent,
                                    Runnable onDec, Runnable onInc) {
        norm01 = Math.max(0f, Math.min(1f, norm01));
        RectF card = new RectF(x, y, x + w, y + h);
        ClubUiStyle.drawClubPanel(c, card, 14f, 0xFF161130, 0xFF0A0817,
                activeSoundSlider == sliderIdx ? 0xFFFFFFFF : accent,
                activeSoundSlider == sliderIdx ? 2.6f : 1.7f, pFill, pStroke);

        // Label (left) & live bold value readout (right) on upper strip of card
        float labelY = y + h * 0.32f;
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.25f);
        pText.setColor(0xFFE2E8F0);
        c.drawText(label, x + 20f, labelY, pText);

        pText.setTextAlign(Paint.Align.RIGHT);
        pText.setTextSize(h * 0.28f);
        pText.setColor(accent);
        c.drawText(valText, x + w - 20f, labelY, pText);

        // Lower strip: [-] button, draggable neon slider track, [+] button
        float ctrlTop = y + h * 0.44f;
        float ctrlBot = y + h * 0.88f;
        float btnW = Math.min(76f, w * 0.085f);
        drawBtn(c, new RectF(x + 16f, ctrlTop, x + 16f + btnW, ctrlBot), "−",
                0xFF1E293B, 0xFF0F172A, accent, h * 0.30f, onDec);
        drawBtn(c, new RectF(x + w - 16f - btnW, ctrlTop, x + w - 16f, ctrlBot), "+",
                0xFF1E293B, 0xFF0F172A, accent, h * 0.30f, onInc);

        float trLeft = x + 28f + btnW;
        float trRight = x + w - 28f - btnW;
        float trCy = (ctrlTop + ctrlBot) * 0.5f;
        float trHalfH = Math.max(8f, (ctrlBot - ctrlTop) * 0.22f);
        soundSliderTracks[sliderIdx].set(trLeft - 12f, ctrlTop - 6f, trRight + 12f, ctrlBot + 6f);

        // Dark track rail
        tmp.set(trLeft, trCy - trHalfH, trRight, trCy + trHalfH);
        pFill.setColor(0xFF0B1024);
        c.drawRoundRect(tmp, trHalfH, trHalfH, pFill);
        pStroke.setColor(0x44FFFFFF);
        pStroke.setStrokeWidth(1.5f);
        c.drawRoundRect(tmp, trHalfH, trHalfH, pStroke);

        // Glowing fill bar (bipolar grows from center 0dB for Bass/Treble; unipolar grows from left for Volume!)
        float knobX = trLeft + (trRight - trLeft) * norm01;
        float fillL = bipolar ? Math.min((trLeft + trRight) * 0.5f, knobX) : trLeft;
        float fillR = bipolar ? Math.max((trLeft + trRight) * 0.5f, knobX) : knobX;
        if (fillR - fillL > 2f) {
            tmp.set(fillL, trCy - trHalfH, fillR, trCy + trHalfH);
            pFill.setColor(accent);
            c.drawRoundRect(tmp, trHalfH, trHalfH, pFill);
        }

        // Center 0dB reference tick for EQ sliders
        if (bipolar) {
            float midX = (trLeft + trRight) * 0.5f;
            pStroke.setColor(0xAAFFFFFF);
            pStroke.setStrokeWidth(2.4f);
            c.drawLine(midX, trCy - trHalfH - 6f, midX, trCy + trHalfH + 6f, pStroke);
        }

        // Tactile glowing thumb knob
        float knobR = Math.max(15f, (ctrlBot - ctrlTop) * 0.38f);
        pFill.setColor(0xFFFFFFFF);
        c.drawCircle(knobX, trCy, knobR, pFill);
        pStroke.setColor(accent);
        pStroke.setStrokeWidth(4.0f);
        c.drawCircle(knobX, trCy, knobR, pStroke);
        pFill.setColor(accent);
        c.drawCircle(knobX, trCy, knobR * 0.36f, pFill);
    }

    private void applySoundSliderTouch(int sliderIdx, float touchX, boolean saveNow) {
        if (sliderIdx < 0 || sliderIdx >= soundSliderTracks.length) return;
        RectF tr = soundSliderTracks[sliderIdx];
        float innerL = tr.left + 12f;
        float innerR = tr.right - 12f;
        if (innerR <= innerL) return;
        float frac = Math.max(0f, Math.min(1f, (touchX - innerL) / (innerR - innerL)));
        if (sliderIdx == 0) {
            actions.onSetMusicVolume(Math.round(frac * 20f) / 20f, saveNow);
        } else if (sliderIdx == 1) {
            actions.onSetAnnouncerVolume(Math.round(frac * 20f) / 20f, saveNow);
        } else if (sliderIdx == 2) {
            int bassDb = Math.round(frac * 20f) - 10;
            actions.onSetEq(bassDb, state.eqTrebleDb, saveNow);
        } else if (sliderIdx == 3) {
            int trebDb = Math.round(frac * 20f) - 10;
            actions.onSetEq(state.eqBassDb, trebDb, saveNow);
        }
        invalidate();
    }

    // ---- Helper Button Drawers (Signature Chamfered Dance Dance Duo Style!) ----

    private void drawBtn(Canvas c, RectF r, String label, int c1, int c2, int border, float textSz, Runnable fn) {
        ClubUiStyle.drawClubButton(c, r, label, c1, c2, border, textSz, pFill, pStroke, pText);
        zones.add(new ButtonZone(r.left, r.top, r.right, r.bottom, fn));
    }

    private void drawToggleBtn(Canvas c, RectF r, String label, boolean on, int accent, Runnable fn) {
        ClubUiStyle.drawClubToggle(c, r, label, on, accent, pFill, pStroke, pText);
        zones.add(new ButtonZone(r.left, r.top, r.right, r.bottom, fn));
    }

    private static String ellipsize(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 2) + "..";
    }

    // ---- Multi-Touch Event Dispatch (Supports Simultaneous 2-Arrow Jumps & 2-Player Touch!) ----

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            // Re-focus BottomDeckView on any touch outside URL bar so EditText/WebView never traps USB pad keys!
            if (!isFocusableInTouchMode()) setFocusableInTouchMode(true);
            requestFocus();
        }
        int idx = ev.getActionIndex();
        int pid = ev.getPointerId(idx);
        float x = ev.getX(idx), y = ev.getY(idx);

        if (state.screen == GameState.SCREEN_PLAYING) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                for (int i = 0; i < activeTouchArrowCount; i++) {
                    if (touchArrowRects[i].contains(x, y)) {
                        if (pid >= 0 && pid < pointerToArrowIdx.length) pointerToArrowIdx[pid] = i;
                        actions.onTouchArrow(touchArrowPlayer[i], touchArrowLane[i], true);
                        return true;
                    }
                }
                if (action == MotionEvent.ACTION_DOWN) {
                    for (int i = zones.size() - 1; i >= 0; i--) {
                        if (zones.get(i).rect.contains(x, y)) {
                            zones.get(i).onClick.run();
                            return true;
                        }
                    }
                }
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
                if (action == MotionEvent.ACTION_CANCEL) {
                    // Release ALL held touch pointers on cancel so no touch lane ever sticks lit!
                    for (int k = 0; k < pointerToArrowIdx.length; k++) {
                        if (pointerToArrowIdx[k] >= 0) {
                            int ai = pointerToArrowIdx[k];
                            pointerToArrowIdx[k] = -1;
                            actions.onTouchArrow(touchArrowPlayer[ai], touchArrowLane[ai], false);
                        }
                    }
                    return true;
                }
                if (pid >= 0 && pid < pointerToArrowIdx.length && pointerToArrowIdx[pid] >= 0) {
                    int ai = pointerToArrowIdx[pid];
                    pointerToArrowIdx[pid] = -1;
                    actions.onTouchArrow(touchArrowPlayer[ai], touchArrowLane[ai], false);
                    return true;
                }
            }
            return true;
        }

        if (state.screen == GameState.SCREEN_SOUND_SETTINGS) {
            if (action == MotionEvent.ACTION_DOWN) {
                activeSoundSlider = -1;
                for (int s = 0; s < soundSliderTracks.length; s++) {
                    if (soundSliderTracks[s].contains(x, y)) {
                        activeSoundSlider = s;
                        applySoundSliderTouch(s, x, false);
                        return true;
                    }
                }
                for (int i = zones.size() - 1; i >= 0; i--) {
                    if (zones.get(i).rect.contains(x, y)) {
                        zones.get(i).onClick.run();
                        return true;
                    }
                }
                return true;
            } else if (action == MotionEvent.ACTION_MOVE && activeSoundSlider >= 0) {
                applySoundSliderTouch(activeSoundSlider, x, false);
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (activeSoundSlider >= 0) {
                    applySoundSliderTouch(activeSoundSlider, x, true);
                    activeSoundSlider = -1;
                }
                return true;
            }
            return true;
        }

        if (action == MotionEvent.ACTION_DOWN) {
            for (int i = zones.size() - 1; i >= 0; i--) {
                if (zones.get(i).rect.contains(x, y)) {
                    zones.get(i).onClick.run();
                    return true;
                }
            }
        }
        return true;
    }
}
