package com.ytddr.app;

import android.app.Activity;
import android.app.Presentation;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Color;
import android.hardware.display.DisplayManager;
import android.hardware.input.InputManager;
import android.hardware.usb.UsbManager;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.InputType;
import android.util.SparseArray;
import android.view.Choreographer;
import android.view.Display;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.io.File;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DuckStep Duo — 2-Player Local Dance-Pad Rhythm Game for Retroid Pocket Duo & TV Video-Out.
 *
 *  - Primary 16:9 Screen (1920x1080 / TV Out): TopStageView (3D Low-Poly Dancers, 2P Arrow Playfield,
 *    L-TEK Next Level Pad Diagram, Results Grade Showcase F..A++/S)
 *  - Secondary 4:3 Touchscreen (1280x960 via Presentation): BottomDeckView + Live Embedded YouTube
 *    WebView Browser + Direct URL Input + Multi-Touch Arcade Arrow Pad!
 *  - Simultaneous USB Dance Pads (P1 & P2, Gamepad buttons + Axes + Keyboard profiles) + Controller + Touch.
 */
public final class MainActivity extends Activity implements
        Choreographer.FrameCallback,
        TopStageView.Actions,
        BottomDeckView.Actions,
        RhythmPlayerEngine.FeedbackHook,
        UsbHidMatDriver.Listener {

    private final GameState state = new GameState();
    private final AudioPlaybackEngine audio = new AudioPlaybackEngine();
    private final AnnouncerEngine announcer = new AnnouncerEngine();
    private UsbHidMatDriver directUsbDriver;
    private final boolean[] hadRecentMiss = {false, false};
    private static final int REQ_IMPORT_LOCAL_AUDIO = 4201;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicInteger buildToken = new AtomicInteger(0);
    private final java.util.Set<String> videoUpgradeTried = java.util.Collections.synchronizedSet(new java.util.HashSet<>());

    private DisplayManager displayManager;
    private InputManager inputManager;
    private FrameLayout primaryRoot;
    private FrameLayout secondaryRoot;
    private Presentation presentation;

    private TopStageView topView;
    private BottomDeckView bottomView;

    // Single-screen phone layout containers (unused on Duo dual-screen!)
    private LinearLayout singleScreenSplit;
    private FrameLayout singleBotHost;

    // Live YouTube Browser + URL Bar overlay attached over BottomDeckView's youtubeWebSlot
    private LinearLayout youtubeOverlay;
    private EditText urlInput;
    private WebView youtubeWebView;
    private WebView extractorWebView; // Dedicated iOS-Safari non-MSE WebView so YouTube serves FULL non-SABR progressive/HLS audio!
    private String extractorVideoId = "";
    private boolean youtubeInitialized = false;

    private boolean running = false;
    private long lastFrameNs = 0L;

    // Per-device previous axis directions (-1, 0, +1) for clean USB dance pad axis edge detection
    private final SparseArray<int[]> prevAxisDirs = new SparseArray<>();
    private long lastBindMs = 0L;

    private final DisplayManager.DisplayListener displayListener = new DisplayManager.DisplayListener() {
        @Override public void onDisplayAdded(int displayId) {
            UsbDebugLog.log("Display ADDED id=" + displayId);
            handler.post(() -> {
                rebuildDisplays();
                scheduleUsbPadRescan(true);
            });
        }
        @Override public void onDisplayRemoved(int displayId) {
            UsbDebugLog.log("Display REMOVED id=" + displayId);
            handler.post(() -> {
                rebuildDisplays();
                scheduleUsbPadRescan(false);
            });
        }
        @Override public void onDisplayChanged(int displayId) {}
    };

    private boolean usbReceiverRegistered = false;
    private final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            String act = intent.getAction();
            if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(act)
                    || UsbManager.ACTION_USB_DEVICE_DETACHED.equals(act)) {
                UsbDebugLog.log("USB broadcast: " + act);
                handler.post(() -> scheduleUsbPadRescan(UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(act)));
            }
        }
    };

    private final Runnable delayedUsbScanToast = () -> runUsbPadRescanNow(true);
    private final Runnable delayedUsbScanQuiet = () -> runUsbPadRescanNow(false);

    /** Scans USB/BT dance pads immediately and again after slow USB-C HDMI hubs finish enumerating! */
    private void scheduleUsbPadRescan(boolean showToast) {
        handler.removeCallbacks(delayedUsbScanToast);
        handler.removeCallbacks(delayedUsbScanQuiet);
        runUsbPadRescanNow(showToast);
        Runnable r = showToast ? delayedUsbScanToast : delayedUsbScanQuiet;
        handler.postDelayed(r, 700L);
        handler.postDelayed(r, 2000L);
        handler.postDelayed(r, 3800L);
    }

    private void runUsbPadRescanNow(boolean showToast) {
        prevAxisDirs.clear();
        PadConfigStore.ScanResult res = state.padStore.rescanConnectedPads();
        // If user previously granted direct USB permission for their dance mats, automatically soft-wake them
        // over raw USB HID so stalled powered-dock mats wake up immediately with zero unplugging!
        if (directUsbDriver != null) {
            int directCnt = directUsbDriver.wakeKnownMats(state.padStore, false);
            if (directCnt > 0) {
                state.padStore.syncDirectUsbKeys(directUsbDriver.getActiveUsbKeys());
            }
        }
        reclaimPadFocus();
        if (showToast && res.summaryToast != null && (res.stateChanged || res.autoMappedAny)) {
            state.showToast(res.summaryToast);
        }
    }

    private int keyDebugLogCount = 0;

    @Override
    public void onDirectUsbKey(String usbKey, String deviceName, int vid, int pid, int keyCode, boolean down) {
        if (down && keyDebugLogCount < 20) {
            keyDebugLogCount++;
            UsbDebugLog.log("DIRECT_USB_KEY down usb=" + usbKey + " name='" + deviceName + "' kc=" + keyCode
                    + " (" + KeyEvent.keyCodeToString(keyCode) + ") screen=" + state.screen);
        }
        if (state.screen == GameState.SCREEN_PAD_CONFIG && state.configStep < PadConfigStore.ACTION_COUNT) {
            if (down) {
                long now = System.currentTimeMillis();
                if (now - lastBindMs >= 240L) {
                    lastBindMs = now;
                    int pIdx = state.configPlayerIdx;
                    int step = state.configStep;
                    state.padStore.bindDirectUsbAction(pIdx, step, usbKey, deviceName, vid, pid, keyCode);
                    audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.8f);
                    state.livePadPressed[pIdx][step] = true;
                    handler.postDelayed(() -> state.livePadPressed[pIdx][step] = false, 260);
                    state.configStep++;
                    if (state.configStep >= PadConfigStore.ACTION_COUNT) {
                        state.showToast("P" + (pIdx + 1) + " Direct USB Pad Saved! Step to test.");
                    }
                }
            }
            return;
        }
        int[] resolved = state.padStore.resolveDirectUsbKey(usbKey, deviceName, vid, pid, keyCode);
        if (resolved[0] >= 0 || resolved[1] >= 0) {
            dispatchPadAction(resolved, down);
        }
    }

    @Override
    public void onDirectUsbStatus(String toastMsg, int activeCount) {
        if (directUsbDriver != null) {
            state.padStore.syncDirectUsbKeys(directUsbDriver.getActiveUsbKeys());
        }
        if (toastMsg != null) state.showToast(toastMsg);
    }

    private final InputManager.InputDeviceListener inputDeviceListener = new InputManager.InputDeviceListener() {
        @Override
        public void onInputDeviceAdded(int deviceId) {
            handler.post(() -> {
                prevAxisDirs.remove(deviceId);
                InputDevice d = InputDevice.getDevice(deviceId);
                android.util.Log.i("YTDDR_PAD", "InputDevice added id=" + deviceId
                        + " name=" + (d != null ? d.getName() : "null"));
                scheduleUsbPadRescan(true);
            });
        }

        @Override
        public void onInputDeviceRemoved(int deviceId) {
            handler.post(() -> {
                prevAxisDirs.remove(deviceId);
                for (int p = 0; p < 2; p++) {
                    for (int a = 0; a < PadConfigStore.ACTION_COUNT; a++) state.livePadPressed[p][a] = false;
                }
                android.util.Log.i("YTDDR_PAD", "InputDevice removed id=" + deviceId);
                runUsbPadRescanNow(false);
            });
        }

        @Override
        public void onInputDeviceChanged(int deviceId) {
            handler.post(() -> {
                prevAxisDirs.remove(deviceId);
                scheduleUsbPadRescan(true);
            });
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        applyFrameRateLock();

        UsbDebugLog.init(this);
        state.attach(this);
        audio.init(this);
        announcer.init(this);
        audio.setMusicVolume(state.musicVolume);
        audio.setEq(state.eqBassDb, state.eqTrebleDb);
        announcer.setVolume(state.announcerVolume);
        directUsbDriver = new UsbHidMatDriver(this, this);

        primaryRoot = new FrameLayout(this);
        setContentView(primaryRoot, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        hideBars(getWindow());

        topView = new TopStageView(this, state, this);
        bottomView = new BottomDeckView(this, state, this);
        buildYoutubeOverlay();

        displayManager = (DisplayManager) getSystemService(Context.DISPLAY_SERVICE);
        if (displayManager != null) {
            displayManager.registerDisplayListener(displayListener, handler);
        }
        inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
        if (inputManager != null) {
            inputManager.registerInputDeviceListener(inputDeviceListener, handler);
        }
        try {
            IntentFilter usbFilter = new IntentFilter();
            usbFilter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
            usbFilter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(usbReceiver, usbFilter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(usbReceiver, usbFilter);
            }
            usbReceiverRegistered = true;
        } catch (Throwable ignored) {}
        rebuildDisplays();
        scheduleUsbPadRescan(true);
        applyTestIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        applyTestIntent(intent);
    }

    /** Optional ADB visual QA hook: --es scene home|padconfig|setup|difficulty|character|saved|playing|results */
    private void applyTestIntent(Intent intent) {
        if (intent == null) return;
        String ytTest = intent.getStringExtra("yt_test");
        if (ytTest != null && !ytTest.isEmpty()) {
            state.selectedVideoId = ytTest;
            state.selectedUrl = "https://www.youtube.com/watch?v=" + ytTest;
            state.selectedTitle = "YouTube Test (" + ytTest + ")";
            state.selectedArtist = "YouTube";
            state.selectedSavedSongId = "";
            onBuildAndPlay();
            return;
        }
        String importPath = intent.getStringExtra("import_file");
        if (importPath != null && !importPath.isEmpty()) {
            File f = new File(importPath);
            if (f.exists()) {
                java.util.List<Uri> list = new java.util.ArrayList<>();
                list.add(Uri.fromFile(f));
                importLocalAudioUris(list);
                return;
            }
        }
        String playSaved = intent.getStringExtra("play_saved");
        if (playSaved != null && !playSaved.isEmpty()) {
            state.refreshSavedSongs();
            String q = playSaved.toLowerCase();
            for (SongLibraryStore.SavedSongEntry e : state.savedSongsCache) {
                if ((e.title != null && e.title.toLowerCase().contains(q))
                        || (e.songId != null && e.songId.toLowerCase().contains(q))) {
                    state.selectedSavedSongId = e.songId;
                    state.selectedTitle = e.title;
                    state.selectedArtist = e.artist;
                    state.selectedUrl = e.youtubeUrl;
                    state.selectedVideoId = YouTubeAudioExtractor.extractVideoId(e.youtubeUrl);
                    onBuildAndPlay();
                    return;
                }
            }
        }
        int laneOrientExtra = intent.getIntExtra("lane", -1);
        if (laneOrientExtra >= 0 && laneOrientExtra <= 3) state.laneOrientation = laneOrientExtra;
        int zoomExtra = intent.getIntExtra("zoom", -1);
        if (zoomExtra >= 0 && zoomExtra < GameState.LANE_ZOOM_STEPS.length) state.laneZoomIdx = zoomExtra;
        int glyphExtra = intent.getIntExtra("glyph", -1);
        if (glyphExtra >= 0 && glyphExtra < GameState.ARROW_GLYPH_NAMES.length) state.arrowGlyphStyle = glyphExtra;

        int preset = intent.getIntExtra("preset", -1);
        if (preset >= 0 && preset < CharacterModel.PRESET_NAMES.length) {
            state.characters[0] = CharacterModel.createPreset(preset);
            state.charEditPlayer = 0;
        }
        int specialExtra = intent.getIntExtra("special", -1);
        int moveExtra = intent.getIntExtra("move", -1);
        if (specialExtra >= 0 && specialExtra < DanceChoreography.SPECIAL_COUNT) {
            state.engines[0].danceState.seq.setDebugMove(-1);
            state.engines[0].danceState.seq.triggerSpecialMove(specialExtra, 9.0f);
        } else if (moveExtra >= 0 && moveExtra < DanceChoreography.MOVE_COUNT) {
            state.engines[0].danceState.seq.reset(state.characters[0].base == CharacterModel.BASE_FEMALE);
            state.engines[0].danceState.seq.setDebugMove(moveExtra);
        } else if (preset >= 0) {
            state.engines[0].danceState.seq.setDebugMove(-1);
            state.engines[0].danceState.seq.reset(state.characters[0].base == CharacterModel.BASE_FEMALE);
        }
        float yawExtra = intent.getFloatExtra("yaw", Float.NaN);
        if (!Float.isNaN(yawExtra)) {
            state.charPreviewYaw = yawExtra;
        }
        String scene = intent.getStringExtra("scene");
        if (scene == null || scene.isEmpty()) return;
        audio.stopSong();
        if ("home".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_HOME;
        } else if ("sound".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_SOUND_SETTINGS;
        } else if ("padconfig".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_PAD_CONFIG;
            state.configPlayerIdx = 0;
            state.configStep = 0;
        } else if ("setup".equalsIgnoreCase(scene) || "youtube".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_SETUP_HUB;
            state.hubTab = GameState.HUB_YOUTUBE;
        } else if ("difficulty".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_SETUP_HUB;
            state.hubTab = GameState.HUB_DIFFICULTY;
        } else if ("character".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_SETUP_HUB;
            state.hubTab = GameState.HUB_CHARACTER;
        } else if ("saved".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_SETUP_HUB;
            state.hubTab = GameState.HUB_SAVED;
        } else if ("trophies".equalsIgnoreCase(scene)) {
            state.screen = GameState.SCREEN_SETUP_HUB;
            state.hubTab = GameState.HUB_TROPHIES;
        } else if ("playing".equalsIgnoreCase(scene)) {
            state.refreshSavedSongs();
            if (!state.savedSongsCache.isEmpty()) {
                onSelectSavedSong(state.savedSongsCache.get(0));
                onBuildAndPlay();
            } else {
                state.screen = GameState.SCREEN_SETUP_HUB;
                state.hubTab = GameState.HUB_YOUTUBE;
            }
        } else if ("results".equalsIgnoreCase(scene)) {
            setupDemoResults();
        }
        syncYoutubeOverlayVisibility();
        syncMenuBgm();
    }

    private void setupDemoResults() {
        StepChart demo = new StepChart();
        demo.songId = "builtin_neon_arcade";
        demo.title = "Neon Arcade";
        demo.bpm = 128f;
        demo.difficulty = 5;
        for (int i = 0; i < 60; i++) demo.notes.add(new StepChart.Note(i % 4, 2f + i * 0.45f, 0f, 4, false));
        state.activeChartP1 = demo;
        state.activeChartP2 = demo;
        state.engines[0].loadChart(demo);
        state.engines[0].countMarvelous = 44; state.engines[0].countPerfect = 14; state.engines[0].countGreat = 2;
        state.engines[0].score = 978450; state.engines[0].maxCombo = 60; state.engines[0].isNewHighScore = true;
        state.engines[0].danceState.victoryMode = true;

        state.engines[1].loadChart(demo);
        state.engines[1].countMarvelous = 31; state.engines[1].countPerfect = 20; state.engines[1].countGreat = 6; state.engines[1].countMiss = 3;
        state.engines[1].score = 892100; state.engines[1].maxCombo = 34;
        state.engines[1].danceState.victoryMode = true;
        state.screen = GameState.SCREEN_RESULTS;
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideBars(getWindow());
        if (presentation != null) {
            try {
                if (!presentation.isShowing()) presentation.show();
                hideBars(presentation.getWindow());
            } catch (Throwable ignored) {}
        }
        if (state.screen == GameState.SCREEN_PLAYING && !state.paused && songAudioStarted) {
            audio.resumeSong();
        }
        if (!running) {
            running = true;
            lastFrameNs = System.nanoTime();
            Choreographer.getInstance().postFrameCallback(this);
        }
        reclaimPadFocus();
        scheduleUsbPadRescan(true);
        syncMenuBgm();
    }

    @Override
    protected void onPause() {
        super.onPause();
        running = false;
        Choreographer.getInstance().removeFrameCallback(this);
        audio.pauseSong();
        audio.pauseMenuBgm();
        if (directUsbDriver != null) directUsbDriver.stopAll();
        state.saveSettings();
        if (presentation != null) {
            try { if (presentation.isShowing()) presentation.hide(); } catch (Throwable ignored) {}
        }
    }

    @Override
    protected void onDestroy() {
        running = false;
        Choreographer.getInstance().removeFrameCallback(this);
        handler.removeCallbacksAndMessages(null);
        buildToken.incrementAndGet();
        worker.shutdownNow();
        announcer.release();
        audio.releaseAll();
        if (directUsbDriver != null) directUsbDriver.release();
        if (youtubeWebView != null) {
            try { youtubeWebView.destroy(); } catch (Throwable ignored) {}
        }
        if (extractorWebView != null) {
            try { extractorWebView.destroy(); } catch (Throwable ignored) {}
        }
        if (displayManager != null) {
            try { displayManager.unregisterDisplayListener(displayListener); } catch (Throwable ignored) {}
        }
        if (inputManager != null) {
            try { inputManager.unregisterInputDeviceListener(inputDeviceListener); } catch (Throwable ignored) {}
        }
        if (usbReceiverRegistered) {
            try { unregisterReceiver(usbReceiver); } catch (Throwable ignored) {}
            usbReceiverRegistered = false;
        }
        if (topView != null) {
            try { topView.release(); } catch (Throwable ignored) {}
        }
        dismissPresentation();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideBars(getWindow());
            runUsbPadRescanNow(false);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        hideBars(getWindow());
        if (presentation != null) hideBars(presentation.getWindow());
        prevAxisDirs.clear();
        if (topView != null && topView.singleScreenMode) {
            updateSingleScreenLayout();
        }
        scheduleUsbPadRescan(false);
    }

    // ---- Live Embedded YouTube Browser + Direct URL Input ----

    private void buildYoutubeOverlay() {
        youtubeOverlay = new LinearLayout(this);
        youtubeOverlay.setOrientation(LinearLayout.VERTICAL);
        youtubeOverlay.setBackgroundColor(0xFF0B1020);
        youtubeOverlay.setVisibility(View.GONE);

        // Top URL & Navigation bar
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(0xFF131C35);
        bar.setPadding(8, 6, 8, 6);

        Button btnBack = makeSmallBarBtn("◀");
        btnBack.setOnClickListener(v -> {
            if (youtubeWebView != null && youtubeWebView.canGoBack()) youtubeWebView.goBack();
        });
        Button btnHome = makeSmallBarBtn("YT");
        btnHome.setTextColor(0xFFF43F5E);
        btnHome.setOnClickListener(v -> {
            if (youtubeWebView != null) youtubeWebView.loadUrl("https://m.youtube.com");
        });

        urlInput = new EditText(this);
        urlInput.setHint("Paste YouTube URL or search song...");
        urlInput.setHintTextColor(0xFF94A3B8);
        urlInput.setTextColor(Color.WHITE);
        urlInput.setBackgroundColor(0xFF0A0F20);
        urlInput.setPadding(14, 8, 14, 8);
        urlInput.setTextSize(14f);
        urlInput.setSingleLine(true);
        urlInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        urlInput.setImeOptions(EditorInfo.IME_ACTION_GO);
        urlInput.setOnEditorActionListener((v, actionId, event) -> {
            handleUrlOrSearchInput();
            return true;
        });

        Button btnGo = makeSmallBarBtn("GO");
        btnGo.setBackgroundColor(0xFF0284C7);
        btnGo.setOnClickListener(v -> handleUrlOrSearchInput());

        bar.addView(btnBack, new LinearLayout.LayoutParams(78, 62));
        bar.addView(btnHome, new LinearLayout.LayoutParams(78, 62));
        LinearLayout.LayoutParams etLp = new LinearLayout.LayoutParams(0, 62, 1f);
        etLp.setMargins(8, 0, 8, 0);
        bar.addView(urlInput, etLp);
        bar.addView(btnGo, new LinearLayout.LayoutParams(92, 62));

        youtubeOverlay.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        youtubeWebView = new WebView(this);
        WebSettings ws = youtubeWebView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setUserAgentString("Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36");

        youtubeWebView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                try {
                    String u = request.getUrl() != null ? request.getUrl().toString() : null;
                    if (u != null && u.contains("googlevideo.com/videoplayback")) {
                        String cookie = CookieManager.getInstance().getCookie(u);
                        YouTubeAudioExtractor.observeWebViewRequest(
                                state.selectedVideoId, u, request.getMethod(),
                                request.getRequestHeaders(), cookie);
                    }
                } catch (Throwable ignored) {}
                return super.shouldInterceptRequest(view, request);
            }

            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                onWebUrlChanged(url, view.getTitle());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                onWebUrlChanged(url, view.getTitle());
            }
        });
        youtubeWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onReceivedTitle(WebView view, String title) {
                super.onReceivedTitle(view, title);
                onWebUrlChanged(view.getUrl(), title);
            }
        });

        youtubeOverlay.addView(youtubeWebView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    /** Creates an invisible iOS-Safari non-MSE WebView so m.youtube.com serves FULL non-SABR progressive/HLS audio! */
    private void ensureExtractorWebView() {
        if (extractorWebView != null) return;
        extractorWebView = new WebView(this);
        extractorWebView.setVisibility(View.INVISIBLE);
        extractorWebView.setFocusable(false);
        extractorWebView.setFocusableInTouchMode(false);
        extractorWebView.setClickable(false);
        extractorWebView.setLongClickable(false);
        WebSettings ws = extractorWebView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        // iOS Safari UA forces m.youtube.com to serve progressive itag=18 or HLS .m3u8 instead of SABR POST!
        ws.setUserAgentString("Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1");
        CookieManager.getInstance().setAcceptThirdPartyCookies(extractorWebView, true);
        extractorWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                // Disable MSE (forces direct non-SABR full audio) & disable HTML5 Gamepad API so Chromium
                // never touches or polls the USB dance mat while extracting YouTube audio!
                view.evaluateJavascript(
                        "try{Object.defineProperty(window,'MediaSource',{value:undefined,configurable:true});"
                                + "Object.defineProperty(window,'ManagedMediaSource',{value:undefined,configurable:true});"
                                + "Object.defineProperty(navigator,'getGamepads',{value:function(){return [];},configurable:true});}catch(e){}",
                        null);
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                try {
                    String u = request.getUrl() != null ? request.getUrl().toString() : null;
                    if (u != null && (u.contains("googlevideo.com/videoplayback") || u.contains("manifest.googlevideo.com"))) {
                        String ck = CookieManager.getInstance().getCookie(u);
                        YouTubeAudioExtractor.observeWebViewRequest(
                                extractorVideoId, u, request.getMethod(), request.getRequestHeaders(), ck);
                    }
                } catch (Throwable ignored) {}
                return super.shouldInterceptRequest(view, request);
            }
        });
        primaryRoot.addView(extractorWebView, new FrameLayout.LayoutParams(360, 240));
    }

    /** Completely detaches & destroys the temporary extractor WebView after YouTube download so it never
     *  lingers in the view hierarchy, consumes RAM, or interferes with USB dance mat focus during gameplay! */
    private void teardownExtractorWebView() {
        if (extractorWebView == null) return;
        WebView wv = extractorWebView;
        extractorWebView = null;
        extractorVideoId = "";
        try {
            wv.stopLoading();
            wv.evaluateJavascript("var v=document.querySelector('video');if(v){v.pause();v.muted=true;}", null);
            wv.loadUrl("about:blank");
            wv.onPause();
            wv.setVisibility(View.GONE);
            detach(wv);
            wv.destroy();
        } catch (Throwable ignored) {}
        reclaimPadFocus();
    }

    private Button makeSmallBarBtn(String txt) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(0xFF1E293B);
        b.setTextSize(13f);
        b.setPadding(4, 2, 4, 2);
        return b;
    }

    private void handleUrlOrSearchInput() {
        String q = urlInput.getText().toString().trim();
        if (q.isEmpty()) return;
        hideSoftKeyboard(urlInput);

        String vid = YouTubeAudioExtractor.extractVideoId(q);
        if (vid != null) {
            state.selectedVideoId = vid;
            state.selectedUrl = "https://www.youtube.com/watch?v=" + vid;
            state.selectedTitle = "YouTube Video (" + vid + ")";
            state.selectedArtist = "YouTube";
            state.selectedSavedSongId = "";
            state.showToast("YouTube URL locked! Hit BUILD STEP CHART & PLAY");
            if (youtubeWebView != null) youtubeWebView.loadUrl("https://m.youtube.com/watch?v=" + vid);
        } else if (q.startsWith("http://") || q.startsWith("https://")) {
            if (youtubeWebView != null) youtubeWebView.loadUrl(q);
        } else {
            try {
                String enc = URLEncoder.encode(q, "UTF-8");
                if (youtubeWebView != null) youtubeWebView.loadUrl("https://m.youtube.com/results?search_query=" + enc);
            } catch (Throwable ignored) {}
        }
    }

    private void onWebUrlChanged(String url, String title) {
        if (url == null) return;
        String vid = YouTubeAudioExtractor.extractVideoId(url);
        if (vid != null) {
            boolean isNew = !vid.equals(state.selectedVideoId);
            state.selectedVideoId = vid;
            state.selectedUrl = "https://www.youtube.com/watch?v=" + vid;
            state.selectedSavedSongId = "";
            if (title != null && !title.isEmpty()) {
                String clean = title.replace(" - YouTube", "").trim();
                if (!clean.isEmpty() && !"YouTube".equalsIgnoreCase(clean)) {
                    state.selectedTitle = clean;
                }
            }
            state.selectedArtist = "YouTube";
            if (urlInput != null && !urlInput.hasFocus()) {
                urlInput.setText("https://youtu.be/" + vid);
            }
            if (isNew) {
                state.showToast("Selected: " + state.selectedTitle);
                audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.5f);
            }
        }
    }

    private void syncYoutubeOverlayVisibility() {
        boolean show = (state.screen == GameState.SCREEN_SETUP_HUB && state.hubTab == GameState.HUB_YOUTUBE);
        if (youtubeOverlay == null) return;

        if (show) {
            if (!youtubeInitialized && youtubeWebView != null) {
                youtubeInitialized = true;
                youtubeWebView.loadUrl("https://m.youtube.com");
            }
            youtubeOverlay.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
            youtubeOverlay.setVisibility(View.VISIBLE);
            positionYoutubeOverlay();
            if (youtubeWebView != null) {
                try { youtubeWebView.onResume(); } catch (Throwable ignored) {}
            }
        } else {
            // Completely hide & pause the browsing WebView whenever we leave the YouTube tab
            // (extraction uses its own short-lived extractorWebView which is destroyed right after download).
            youtubeOverlay.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            youtubeOverlay.setVisibility(View.GONE);
            if (urlInput != null) {
                urlInput.clearFocus();
                hideSoftKeyboard(urlInput);
            }
            if (youtubeWebView != null) {
                youtubeWebView.clearFocus();
                try {
                    youtubeWebView.evaluateJavascript("var v=document.querySelector('video');if(v)v.pause();", null);
                    youtubeWebView.onPause();
                } catch (Throwable ignored) {}
            }
            // Keep BOTH displays focusable & focused (NEVER add FLAG_NOT_FOCUSABLE to Presentation!)
            // so touching the bottom screen NEVER orphans USB dance mat input on Android Multi-Display!
            reclaimPadFocus();
        }
    }

    /** Keeps BOTH Primary (Top) and Secondary (Bottom Presentation) windows cleanly focused for USB dance pads. */
    private void reclaimPadFocus() {
        if (urlInput != null) {
            urlInput.clearFocus();
            hideSoftKeyboard(urlInput);
        }
        if (youtubeWebView != null) {
            youtubeWebView.clearFocus();
        }
        if (bottomView != null) {
            bottomView.setFocusable(true);
            bottomView.setFocusableInTouchMode(true);
            bottomView.requestFocus();
        } else if (secondaryRoot != null) {
            secondaryRoot.setFocusable(true);
            secondaryRoot.setFocusableInTouchMode(true);
            secondaryRoot.requestFocus();
        }
        if (primaryRoot != null) {
            primaryRoot.setFocusable(true);
            primaryRoot.setFocusableInTouchMode(true);
            primaryRoot.requestFocus();
        }
    }

    private void positionYoutubeOverlay() {
        if (youtubeOverlay == null || youtubeOverlay.getVisibility() != View.VISIBLE) return;
        if (bottomView == null || bottomView.youtubeWebSlot.width() < 40) return;

        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) youtubeOverlay.getLayoutParams();
        int l = Math.round(bottomView.youtubeWebSlot.left) + 3;
        int t = Math.round(bottomView.youtubeWebSlot.top) + 3;
        int w = Math.round(bottomView.youtubeWebSlot.width()) - 6;
        int h = Math.round(bottomView.youtubeWebSlot.height()) - 6;
        if (lp == null || lp.leftMargin != l || lp.topMargin != t || lp.width != w || lp.height != h) {
            FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(w, h);
            nlp.leftMargin = l;
            nlp.topMargin = t;
            youtubeOverlay.setLayoutParams(nlp);
        }
    }

    private void setPresentationFocusable(boolean focusable) {
        if (presentation == null || presentation.getWindow() == null) return;
        try {
            // ALWAYS keep Presentation focusable! Adding FLAG_NOT_FOCUSABLE on Android multi-display
            // causes touches on the bottom screen to leave InputDispatcher stuck on a display with
            // zero focusable windows, breaking USB dance mat input until the top screen is tapped.
            presentation.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        } catch (Throwable ignored) {}
    }

    private void hideSoftKeyboard(View v) {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && v != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        } catch (Throwable ignored) {}
    }

    /** Locks Android Choreographer / SurfaceFlinger VSync to a rock-steady 60.0 Hz (prevents VRR judder on TVs & high-Hz screens). */
    private void applyFrameRateLock() {
        try {
            Window w = getWindow();
            if (w != null) {
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.preferredRefreshRate = 60f;
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private void setSustainedGameplayMode(boolean active) {
        try {
            if (Build.VERSION.SDK_INT >= 24 && getWindow() != null) {
                getWindow().setSustainedPerformanceMode(active);
            }
        } catch (Throwable ignored) {}
    }

    // ---- 60fps Choreographer Hardware VSync Main Loop ----
    private static final float LEAD_IN_SEC = 4.4f;
    private boolean songAudioStarted = false;
    private int lastCountdownTick = 5;
    private final long[][] lastLaneDownMs = new long[2][4];
    private int fpsFrameCount = 0;
    private long fpsWindowStartNs = 0L;
    private int bottomDeckTick = 0;

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!running) return;
        long dtNs = frameTimeNanos - lastFrameNs;
        lastFrameNs = frameTimeNanos;
        if (dtNs < 0 || dtNs > 100_000_000L) dtNs = 16_666_667L;
        float dt = dtNs / 1_000_000_000f;

        // Lightweight rolling FPS meter (updated once per second, zero allocations!)
        fpsFrameCount++;
        if (fpsWindowStartNs == 0L) fpsWindowStartNs = frameTimeNanos;
        else if (frameTimeNanos - fpsWindowStartNs >= 1_000_000_000L) {
            state.currentFps = Math.round(fpsFrameCount * 1_000_000_000f / (float) (frameTimeNanos - fpsWindowStartNs));
            fpsFrameCount = 0;
            fpsWindowStartNs = frameTimeNanos;
        }

        state.globalTimeSec += dt;
        if (state.toastTimer > 0f) state.toastTimer = Math.max(0f, state.toastTimer - dt);

        if (state.screen == GameState.SCREEN_PLAYING) {
            if (!state.paused) {
                if (!songAudioStarted) {
                    // 4-second "GET ON THE PAD! 3..2..1..GO!" countdown lead-in before audio starts!
                    state.songTimeSec += dt;
                    if (state.songTimeSec >= 0f) {
                        songAudioStarted = true;
                        audio.startPreparedSong(frameTimeNanos);
                        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.72f);
                        state.songTimeSec = audio.updateAndGetSongSec(state.audioOffsetMs, frameTimeNanos);
                    } else if (state.songTimeSec >= -3.0f) {
                        int tick = (int) Math.ceil(-state.songTimeSec);
                        if (tick < lastCountdownTick && tick >= 1) {
                            lastCountdownTick = tick;
                            audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.70f);
                        }
                    }
                } else {
                    state.songTimeSec = audio.updateAndGetSongSec(state.audioOffsetMs, frameTimeNanos);
                }
                float bpm = (state.activeChartP1 != null) ? state.activeChartP1.bpm : 128f;
                state.engines[0].update(dt, state.songTimeSec, bpm, !state.partyNoFail, this);
                if (state.twoPlayerMode) {
                    state.engines[1].update(dt, state.songTimeSec, bpm, !state.partyNoFail, this);
                }
                boolean bothFailed = !state.partyNoFail && state.engines[0].failed
                        && (!state.twoPlayerMode || state.engines[1].failed);
                float chartDur = (state.activeChartP1 != null) ? state.activeChartP1.durationSec : 0f;
                float songDur = (chartDur > 8f) ? Math.min(chartDur, audio.getDurationSec()) : audio.getDurationSec();
                if (songAudioStarted && !finalStretchSpoken && !bothFailed && songDur >= 35f) {
                    float remaining = songDur - state.songTimeSec;
                    if (remaining <= 18f && remaining >= 8f) {
                        if (announcer.speak(AnnouncerEngine.CAT_FINAL_STRETCH, state.announcerEnabled,
                                state.announcerVoice, false, pickActiveCharacterPreset(-1))) {
                            finalStretchSpoken = true;
                        }
                    }
                }
                if ((songAudioStarted && audio.isFinished()) || bothFailed || (songAudioStarted && state.songTimeSec > songDur + 1.5f)) {
                    finishSongAndShowResults();
                }
            }
        } else {
            // Groove idle animation on Home / Setup / Building / Results
            state.engines[0].danceState.update(dt, 126f);
            state.engines[1].danceState.update(dt, 126f);
        }

        if (youtubeOverlay != null && youtubeOverlay.getVisibility() == View.VISIBLE) {
            positionYoutubeOverlay();
        }

        topView.invalidate();
        // During unpaused gameplay, don't force 60Hz Display-1 Presentation redraws every VSync!
        // (Avoids cross-display VSync stalls & RenderThread contention on Duo/HDMI TV while touch events still redraw instantly.)
        if (state.screen == GameState.SCREEN_PLAYING && !state.paused) {
            if ((++bottomDeckTick % 15) == 0) bottomView.invalidate();
        } else {
            bottomView.invalidate();
        }
        Choreographer.getInstance().postFrameCallback(this);
    }

    // ---- Dual-Screen DisplayManager / Presentation & TV Video-Out Setup ----

    private Display findSecondaryDisplay() {
        if (displayManager == null) return null;
        Display[] pres = displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION);
        if (pres != null && pres.length > 0) return pres[0];
        Display[] all = displayManager.getDisplays();
        if (all != null) {
            for (Display d : all) {
                if (d.getDisplayId() != Display.DEFAULT_DISPLAY) return d;
            }
        }
        return null;
    }

    private void detach(View v) {
        if (v != null && v.getParent() instanceof ViewGroup) {
            ((ViewGroup) v.getParent()).removeView(v);
        }
    }

    private void dismissPresentation() {
        if (presentation != null) {
            try { presentation.dismiss(); } catch (Throwable ignored) {}
            presentation = null;
        }
        secondaryRoot = null;
    }

    private void rebuildDisplays() {
        Display sec = findSecondaryDisplay();
        detach(topView);
        detach(bottomView);
        detach(youtubeOverlay);
        primaryRoot.removeAllViews();

        if (sec != null) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            topView.singleScreenMode = false;
            singleScreenSplit = null;
            singleBotHost = null;

            // Default Retroid Duo: TopStageView on Primary (16:9), BottomDeckView + WebView on Secondary (4:3). Untouched Duo UI!
            dismissPresentation();
            try {
                presentation = new Presentation(this, sec) {
                    @Override
                    public boolean dispatchKeyEvent(KeyEvent event) {
                        if (MainActivity.this.interceptGlobalKeyEvent(event)) {
                            return true;
                        }
                        return super.dispatchKeyEvent(event);
                    }

                    @Override
                    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
                        if (MainActivity.this.handleGlobalMotionEvent(ev)) {
                            return true;
                        }
                        return super.dispatchGenericMotionEvent(ev);
                    }

                    @Override
                    public void onWindowFocusChanged(boolean hasFocus) {
                        super.onWindowFocusChanged(hasFocus);
                        if (hasFocus) {
                            hideBars(getWindow());
                            runUsbPadRescanNow(false);
                        }
                    }
                };

                secondaryRoot = new FrameLayout(presentation.getContext());
                secondaryRoot.setFocusable(true);
                secondaryRoot.setFocusableInTouchMode(true);
                bottomView.setFocusable(true);
                bottomView.setFocusableInTouchMode(true);
                if (!state.swapDisplays) {
                    primaryRoot.addView(topView, matchParent());
                    secondaryRoot.addView(bottomView, matchParent());
                    secondaryRoot.addView(youtubeOverlay, new FrameLayout.LayoutParams(600, 400));
                } else {
                    primaryRoot.addView(bottomView, matchParent());
                    primaryRoot.addView(youtubeOverlay, new FrameLayout.LayoutParams(600, 400));
                    secondaryRoot.addView(topView, matchParent());
                }

                presentation.setContentView(secondaryRoot);
                setPresentationFocusable(true);
                presentation.show();
                hideBars(presentation.getWindow());
                reclaimPadFocus();
            } catch (Throwable t) {
                dismissPresentation();
                attachSingleScreenMode();
            }
        } else {
            dismissPresentation();
            attachSingleScreenMode();
        }
        syncYoutubeOverlayVisibility();
    }

    /** Responsive single-screen phone/tablet layout (both Portrait & Landscape, with OR without USB dance pad!). */
    private void attachSingleScreenMode() {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
        detach(topView);
        detach(bottomView);
        detach(youtubeOverlay);
        primaryRoot.removeAllViews();
        topView.singleScreenMode = true;
        state.singleScreenHideTouchPad = state.padStore.players[0].configured;

        singleScreenSplit = new LinearLayout(this);
        singleBotHost = new FrameLayout(this);
        singleBotHost.addView(bottomView, matchParent());
        singleBotHost.addView(youtubeOverlay, new FrameLayout.LayoutParams(600, 400));

        singleScreenSplit.addView(topView);
        singleScreenSplit.addView(singleBotHost);
        primaryRoot.addView(singleScreenSplit, matchParent());
        updateSingleScreenLayout();
    }

    private void updateSingleScreenLayout() {
        if (singleScreenSplit == null || singleBotHost == null || !topView.singleScreenMode) return;
        boolean playingUnpaused = (state.screen == GameState.SCREEN_PLAYING && !state.paused);
        boolean portrait = getResources().getDisplayMetrics().heightPixels >= getResources().getDisplayMetrics().widthPixels;

        if (playingUnpaused) {
            singleScreenSplit.setOrientation(LinearLayout.VERTICAL);
            if (state.singleScreenHideTouchPad) {
                topView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
                singleBotHost.setVisibility(View.GONE);
            } else {
                topView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.64f));
                singleBotHost.setVisibility(View.VISIBLE);
                singleBotHost.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.36f));
            }
        } else {
            // Menus AND Paused gameplay always reveal the full spacious Control Deck (50/50 in landscape, 38/62 in portrait)
            // even when FULL STAGE (touch buttons hidden) is active!
            singleBotHost.setVisibility(View.VISIBLE);
            if (portrait) {
                singleScreenSplit.setOrientation(LinearLayout.VERTICAL);
                topView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.38f));
                singleBotHost.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 0.62f));
            } else {
                singleScreenSplit.setOrientation(LinearLayout.HORIZONTAL);
                topView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.50f));
                singleBotHost.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.50f));
            }
        }
    }

    private static FrameLayout.LayoutParams matchParent() {
        return new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    @SuppressWarnings("deprecation")
    private void hideBars(Window w) {
        if (w == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
            WindowInsetsController ctrl = w.getInsetsController();
            if (ctrl != null) {
                ctrl.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                ctrl.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            w.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        }
    }

    // ---- USB Dance Pad (Buttons + Axes + Keyboard) & Controller Input ----
    // Intercepted at dispatchKeyEvent / dispatchGenericMotionEvent on BOTH MainActivity and
    // Presentation so dance pad input ALWAYS reaches the game regardless of which screen,
    // display, tab, WebView, or overlay is active!

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent ev) {
        if (handleGlobalMotionEvent(ev)) {
            return true;
        }
        return super.dispatchGenericMotionEvent(ev);
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if (handleGlobalMotionEvent(event)) {
            return true;
        }
        return super.onGenericMotionEvent(event);
    }

    private boolean handleGlobalMotionEvent(MotionEvent event) {
        if (event == null) return false;
        boolean isJoy = (event.getSource() & InputDevice.SOURCE_CLASS_JOYSTICK) != 0
                || (event.getSource() & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                || (event.getSource() & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD;
        if (!isJoy || event.getAction() != MotionEvent.ACTION_MOVE) return false;

        InputDevice dev = event.getDevice();
        int devId = (dev != null) ? dev.getId() : 0;
        int[] prev = prevAxisDirs.get(devId);
        if (prev == null) {
            prev = new int[PadConfigStore.TRACKED_AXES.length];
            prevAxisDirs.put(devId, prev);
        }

        boolean handled = false;
        for (int i = 0; i < PadConfigStore.TRACKED_AXES.length; i++) {
            int axis = PadConfigStore.TRACKED_AXES[i];
            float v = event.getAxisValue(axis);
            // Use crisp threshold for digital HAT switches, and high hysteresis for analog sticks
            // so thumbstick drift or noisy USB pad axes NEVER fire phantom false-positive arrows!
            boolean isHat = (axis == MotionEvent.AXIS_HAT_X || axis == MotionEvent.AXIS_HAT_Y);
            float onThresh = isHat ? 0.55f : 0.78f;
            float offThresh = isHat ? 0.35f : 0.45f;
            int oldDir = prev[i];
            int dir = oldDir;
            if (oldDir == 0) {
                if (v > onThresh) dir = 1;
                else if (v < -onThresh) dir = -1;
            } else if (oldDir > 0) {
                if (v < -onThresh) dir = -1;
                else if (v < offThresh) dir = 0;
            } else {
                if (v > onThresh) dir = 1;
                else if (v > -offThresh) dir = 0;
            }
            if (dir != oldDir) {
                prev[i] = dir;
                if (oldDir != 0) {
                    int[] up = state.padStore.resolveAxis(dev, axis, oldDir);
                    if (up[0] >= 0 || up[1] >= 0) {
                        dispatchPadAction(up, false);
                        handled = true;
                    }
                }
                if (dir != 0) {
                    if (state.screen == GameState.SCREEN_PAD_CONFIG
                            && state.configStep < PadConfigStore.ACTION_COUNT) {
                        captureBinding(dev, PadConfigStore.TYPE_AXIS, axis, dir);
                        handled = true;
                    } else {
                        int[] dn = state.padStore.resolveAxis(dev, axis, dir);
                        if (dn[0] >= 0 || dn[1] >= 0) {
                            dispatchPadAction(dn, true);
                            handled = true;
                        }
                    }
                }
            }
        }
        return handled;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (interceptGlobalKeyEvent(event)) {
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    /**
     * Global key interceptor shared by MainActivity (primary screen) AND Presentation (secondary screen).
     * Runs BEFORE any focused view (WebView, URL box, buttons) so USB/BT dance pad events are never swallowed.
     */
    private boolean interceptGlobalKeyEvent(KeyEvent event) {
        if (event == null) return false;
        int keyCode = event.getKeyCode();
        int action = event.getAction();
        if (action != KeyEvent.ACTION_DOWN && action != KeyEvent.ACTION_UP) return false;

        // Always allow Android hardware volume keys through
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
                || keyCode == KeyEvent.KEYCODE_VOLUME_MUTE) {
            return false;
        }

        // Distinguish hardware dance pads / gamepads from normal URL typing
        boolean isDedicatedPad = state.padStore.isBoundPadDevice(event.getDevice())
                || PadConfigStore.isHardwarePadOrGamepadKey(event);
        boolean typingUrl = (urlInput != null && urlInput.hasFocus()
                && state.screen == GameState.SCREEN_SETUP_HUB && state.hubTab == GameState.HUB_YOUTUBE);
        if (typingUrl && !isDedicatedPad) {
            return false;
        }

        boolean down = (action == KeyEvent.ACTION_DOWN);
        if (down && event.getRepeatCount() > 0) {
            // Swallow key repeats for pad buttons/keys so WebView doesn't scroll on held step panels!
            if (isDedicatedPad || state.screen == GameState.SCREEN_PLAYING
                    || state.screen == GameState.SCREEN_PAD_CONFIG) {
                return true;
            }
            int[] rep = state.padStore.resolveKey(event);
            return (rep[0] >= 0 || rep[1] >= 0);
        }

        // Interactive L-TEK / Gamepad Calibration capture (works even if secondary screen is active!)
        if (state.screen == GameState.SCREEN_PAD_CONFIG && state.configStep < PadConfigStore.ACTION_COUNT) {
            // Allow hardware gamepad BACK/SELECT button to actually be captured on the BACK/SELECT step!
            boolean isSystemBackOnly = (keyCode == KeyEvent.KEYCODE_BACK)
                    && !(state.configStep == PadConfigStore.ACTION_BACK
                         && (PadConfigStore.isHardwarePadOrGamepadKey(event) || (event.getDevice() != null && !event.getDevice().isVirtual())));
            if (isSystemBackOnly) {
                if (down) onPadConfigDone();
                return true;
            }
            if (down) {
                captureBinding(event.getDevice(), PadConfigStore.TYPE_KEY, keyCode, 0);
            }
            return true;
        }

        // Back button navigation (when not typing in URL bar)
        if (keyCode == KeyEvent.KEYCODE_BACK && !isDedicatedPad) {
            if (down) {
                if (state.screen == GameState.SCREEN_PLAYING) {
                    onTogglePause();
                    return true;
                } else if (state.screen != GameState.SCREEN_HOME) {
                    onGoHome();
                    return true;
                }
            }
            return state.screen != GameState.SCREEN_HOME;
        }

        int[] resolved = state.padStore.resolveKey(event);
        if (down && keyDebugLogCount < 20) {
            keyDebugLogCount++;
            InputDevice d = event.getDevice();
            UsbDebugLog.log("ANDROID_KEY down dev='" + (d != null ? d.getName() : "null")
                    + "' id=" + (d != null ? d.getId() : -1)
                    + " kc=" + keyCode + " (" + KeyEvent.keyCodeToString(keyCode) + ")"
                    + " resolved=[" + resolved[0] + "," + resolved[1] + "] screen=" + state.screen);
        }
        if (resolved[0] >= 0 || resolved[1] >= 0) {
            dispatchPadAction(resolved, down);
            return true;
        }
        return false;
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        return super.onKeyUp(keyCode, event);
    }

    private void captureBinding(InputDevice dev, int type, int code, int axisDir) {
        long now = System.currentTimeMillis();
        if (now - lastBindMs < 240L) return; // Debounce accidental bounce on step pads
        lastBindMs = now;

        int pIdx = state.configPlayerIdx;
        int step = state.configStep;
        state.padStore.bindAction(pIdx, step, dev, type, code, axisDir);
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.8f);
        state.livePadPressed[pIdx][step] = true;
        handler.postDelayed(() -> state.livePadPressed[pIdx][step] = false, 260);

        state.configStep++;
        if (state.configStep >= PadConfigStore.ACTION_COUNT) {
            state.showToast("P" + (pIdx + 1) + " L-TEK Pad Saved! Step to test panels.");
        }
    }

    private long lastPauseToggleMs = 0L;
    private long lastPauseConfirmMs = 0L;
    private final int[] startTapCount = {0, 0};
    private final long[] lastStartTapMs = {0L, 0L};

    private void dispatchPadAction(int[] actionsByPlayer, boolean down) {
        boolean handledGlobalMenuAction = false;
        for (int p = 0; p < 2; p++) {
            int act = actionsByPlayer[p];
            if (act < 0) continue;
            // In 1-Player mode, any second connected USB dance pad (e.g. plugged alongside a handheld's
            // built-in controller) also drives P1 so the pad works immediately out of the box!
            int targetP = (!state.twoPlayerMode && p == 1) ? 0 : p;
            state.livePadPressed[p][act] = down;
            if (targetP != p) state.livePadPressed[targetP][act] = down;

            if (state.screen == GameState.SCREEN_PLAYING) {
                if (state.paused) {
                    if (down && !handledGlobalMenuAction) {
                        handledGlobalMenuAction = true;
                        long nowMs = System.currentTimeMillis();
                        if (state.pauseConfirmExit) {
                            // Quit confirmation dialog is up: ONLY a deliberate 2nd SELECT/BACK after 400ms quits!
                            // START or any arrow panel safely cancels back to Pause!
                            if (act == PadConfigStore.ACTION_BACK) {
                                if (nowMs - lastPauseConfirmMs >= 400L) {
                                    performExitSong();
                                }
                            } else if (nowMs - lastPauseConfirmMs >= 200L) {
                                state.pauseConfirmExit = false;
                                audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
                                if (bottomView != null) bottomView.invalidate();
                            }
                        } else {
                            // Normal Pause menu: foot panels UP/DOWN do NOT quit or restart (prevents accidental mid-song quits!).
                            if (act == PadConfigStore.ACTION_START) {
                                if (nowMs - lastPauseToggleMs >= 300L) {
                                    lastPauseToggleMs = nowMs;
                                    onTogglePause();
                                }
                            } else if (act == PadConfigStore.ACTION_LEFT) {
                                onAdjustAudioOffset(-10);
                            } else if (act == PadConfigStore.ACTION_RIGHT) {
                                onAdjustAudioOffset(10);
                            } else if (act == PadConfigStore.ACTION_BACK) {
                                // First SELECT press asks for confirmation (400ms grace after pausing!)
                                if (nowMs - lastPauseToggleMs >= 400L) {
                                    state.pauseConfirmExit = true;
                                    lastPauseConfirmMs = nowMs;
                                    audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.65f);
                                    if (bottomView != null) bottomView.invalidate();
                                }
                            }
                        }
                    }
                } else if (act <= 3) {
                    if (down) {
                        // Any arrow press cancels any pending 3-tap START pause sequence (must be 3 START taps in a row!)
                        startTapCount[p] = 0;
                        startTapCount[targetP] = 0;
                        // 28ms per-lane contact debounce suppresses dance-mat micro-bounce / cross-talk
                        long nowMs = System.currentTimeMillis();
                        if (nowMs - lastLaneDownMs[targetP][act] >= 28L) {
                            lastLaneDownMs[targetP][act] = nowMs;
                            state.engines[targetP].onLaneDown(act, state.songTimeSec, this);
                        }
                    } else {
                        state.engines[targetP].onLaneUp(act);
                    }
                } else if (down && act == PadConfigStore.ACTION_BACK) {
                    // During active gameplay, SELECT does nothing & cancels any pending 3-tap START pause sequence!
                    startTapCount[p] = 0;
                    startTapCount[targetP] = 0;
                } else if (down && !handledGlobalMenuAction && act == PadConfigStore.ACTION_START) {
                    // On configured USB dance pads, require 3 quick consecutive taps on START (within 1.1s each,
                    // with NO other button presses in between) to open Pause!
                    handledGlobalMenuAction = true;
                    long nowMs = System.currentTimeMillis();
                    if (state.padStore.players[p].configured) {
                        if (nowMs - lastStartTapMs[p] < 80L) {
                            // Ignore rapid switch bounce on a single footstep
                        } else {
                            if (nowMs - lastStartTapMs[p] > 1100L) {
                                startTapCount[p] = 0;
                            }
                            lastStartTapMs[p] = nowMs;
                            startTapCount[p]++;
                            if (startTapCount[p] >= 3) {
                                startTapCount[p] = 0;
                                lastPauseToggleMs = nowMs;
                                onTogglePause();
                            } else {
                                int rem = 3 - startTapCount[p];
                                audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.35f);
                                state.toastMessage = "TAP START " + rem + (rem == 1 ? " MORE TIME TO PAUSE" : " MORE TIMES TO PAUSE");
                                state.toastTimer = 1.1f;
                            }
                        }
                    } else if (nowMs - lastPauseToggleMs >= 300L) {
                        lastPauseToggleMs = nowMs;
                        onTogglePause();
                    }
                }
            } else if (down && !handledGlobalMenuAction && state.screen == GameState.SCREEN_HOME) {
                handledGlobalMenuAction = true;
                boolean bothConfigured = state.padStore.players[0].configured && state.padStore.players[1].configured;
                if (bothConfigured) state.homeFocusIdx = 0;

                if (act == PadConfigStore.ACTION_START) {
                    if (!bothConfigured && state.homeFocusIdx == 1) onOpenPadConfig(0);
                    else if (!bothConfigured && state.homeFocusIdx == 2) onOpenPadConfig(1);
                    else onOpenSetupHub();
                } else if (act == PadConfigStore.ACTION_LEFT) {
                    if (!bothConfigured) {
                        state.homeFocusIdx = (state.homeFocusIdx == 1) ? 0 : 1;
                        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
                    }
                } else if (act == PadConfigStore.ACTION_RIGHT) {
                    if (!bothConfigured) {
                        state.homeFocusIdx = (state.homeFocusIdx == 2) ? 0 : 2;
                        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
                    }
                } else if (act == PadConfigStore.ACTION_UP || act == PadConfigStore.ACTION_DOWN) {
                    if (!bothConfigured && state.homeFocusIdx != 0) {
                        state.homeFocusIdx = 0;
                        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
                    } else {
                        onToggleTwoPlayer();
                    }
                }
            } else if (down && !handledGlobalMenuAction && state.screen == GameState.SCREEN_SOUND_SETTINGS) {
                handledGlobalMenuAction = true;
                if (act == PadConfigStore.ACTION_BACK || act == PadConfigStore.ACTION_START) {
                    onGoHome();
                } else if (act == PadConfigStore.ACTION_LEFT) {
                    onSetMusicVolume(Math.max(0f, state.musicVolume - 0.10f), true);
                } else if (act == PadConfigStore.ACTION_RIGHT) {
                    onSetMusicVolume(Math.min(1f, state.musicVolume + 0.10f), true);
                }
            } else if (down && !handledGlobalMenuAction && state.screen == GameState.SCREEN_SETUP_HUB) {
                handledGlobalMenuAction = true;
                if (act == PadConfigStore.ACTION_START) {
                    onBuildAndPlay();
                } else if (act == PadConfigStore.ACTION_BACK) {
                    onGoHome();
                } else if (state.hubTab == GameState.HUB_YOUTUBE) {
                    // UP/DOWN jumps straight to your locally Saved Songs list; LEFT/RIGHT adjusts difficulty 1..10!
                    if (act == PadConfigStore.ACTION_UP || act == PadConfigStore.ACTION_DOWN) {
                        onSelectHubTab(GameState.HUB_SAVED);
                    } else if (act == PadConfigStore.ACTION_LEFT) {
                        onSetDifficulty(targetP, (targetP == 0 ? state.p1Difficulty : state.p2Difficulty) - 1);
                    } else if (act == PadConfigStore.ACTION_RIGHT) {
                        onSetDifficulty(targetP, (targetP == 0 ? state.p1Difficulty : state.p2Difficulty) + 1);
                    }
                } else if (state.hubTab == GameState.HUB_CHARACTER) {
                    if (act == PadConfigStore.ACTION_UP) {
                        if (state.charEditSlot == 0) {
                            onSelectHubTab(GameState.HUB_DIFFICULTY);
                        } else {
                            state.charEditSlot--;
                            audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
                        }
                    } else if (act == PadConfigStore.ACTION_DOWN) {
                        if (state.charEditSlot >= CharacterModel.SLOT_COUNT - 1) {
                            onSelectHubTab(GameState.HUB_SAVED);
                        } else {
                            state.charEditSlot++;
                            audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
                        }
                    } else if (act == PadConfigStore.ACTION_LEFT) {
                        onCycleCharSlot(state.charEditSlot, -1);
                    } else if (act == PadConfigStore.ACTION_RIGHT) {
                        onCycleCharSlot(state.charEditSlot, 1);
                    }
                } else if (state.hubTab == GameState.HUB_DIFFICULTY) {
                    if (act == PadConfigStore.ACTION_LEFT) onSetDifficulty(targetP, (targetP == 0 ? state.p1Difficulty : state.p2Difficulty) - 1);
                    else if (act == PadConfigStore.ACTION_RIGHT) onSetDifficulty(targetP, (targetP == 0 ? state.p1Difficulty : state.p2Difficulty) + 1);
                    else if (act == PadConfigStore.ACTION_UP) onSelectHubTab(GameState.HUB_YOUTUBE);
                    else if (act == PadConfigStore.ACTION_DOWN) onSelectHubTab(GameState.HUB_CHARACTER);
                } else if (state.hubTab == GameState.HUB_SAVED) {
                    // Simple Song + Difficulty Dance Mat controls right on Saved Songs:
                    // UP/DOWN = change song (auto-scrolls list!), LEFT/RIGHT = change difficulty 1..10, START = Play!
                    int cnt = state.savedSongsCache.size();
                    if (act == PadConfigStore.ACTION_LEFT) {
                        onSetDifficulty(targetP, (targetP == 0 ? state.p1Difficulty : state.p2Difficulty) - 1);
                    } else if (act == PadConfigStore.ACTION_RIGHT) {
                        onSetDifficulty(targetP, (targetP == 0 ? state.p1Difficulty : state.p2Difficulty) + 1);
                    } else if (cnt > 0 && (act == PadConfigStore.ACTION_UP || act == PadConfigStore.ACTION_DOWN)) {
                        int cur = 0;
                        for (int i = 0; i < cnt; i++) {
                            if (state.savedSongsCache.get(i).songId.equals(state.selectedSavedSongId)) { cur = i; break; }
                        }
                        int next = (act == PadConfigStore.ACTION_UP) ? (cur + cnt - 1) % cnt : (cur + 1) % cnt;
                        onSelectSavedSong(state.savedSongsCache.get(next));
                        if (bottomView != null) bottomView.scrollSavedSongIntoView(next);
                    }
                } else if (state.hubTab == GameState.HUB_TROPHIES) {
                    if (act == PadConfigStore.ACTION_LEFT) {
                        if (state.trophyScrollPage > 0) state.trophyScrollPage--;
                        else onSelectHubTab(GameState.HUB_SAVED);
                    } else if (act == PadConfigStore.ACTION_RIGHT) {
                        state.trophyScrollPage++;
                    } else if (act == PadConfigStore.ACTION_UP) {
                        onSelectHubTab(GameState.HUB_SAVED);
                    } else if (act == PadConfigStore.ACTION_DOWN) {
                        onSelectHubTab(GameState.HUB_YOUTUBE);
                    }
                }
            } else if (down && !handledGlobalMenuAction && state.screen == GameState.SCREEN_RESULTS) {
                handledGlobalMenuAction = true;
                if (act == PadConfigStore.ACTION_START) onRestartSong();
                else if (act == PadConfigStore.ACTION_UP) onSaveCurrentChartNow();
                else if (act == PadConfigStore.ACTION_LEFT || act == PadConfigStore.ACTION_RIGHT) onAutoCalibrateSync();
                else if (act == PadConfigStore.ACTION_BACK || act == PadConfigStore.ACTION_DOWN) onOpenSetupHub();
            }
        }
    }

    // ---- Step Chart Build & Song Launch Pipeline ----

    @Override
    public void onBuildAndPlay() {
        ensureValidSongSelection();
        final String ytVideoId = state.selectedVideoId;
        final String savedId = state.selectedSavedSongId;
        if ((savedId == null || savedId.isEmpty()) && (ytVideoId == null || ytVideoId.isEmpty())) {
            audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.55f);
            state.screen = GameState.SCREEN_SETUP_HUB;
            state.hubTab = state.savedSongsCache.isEmpty() ? GameState.HUB_YOUTUBE : GameState.HUB_SAVED;
            state.showToast("Select a saved song or pick a YouTube video first!");
            syncYoutubeOverlayVisibility();
            return;
        }
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.75f);
        audio.stopSong();
        audio.pauseMenuBgm();
        state.screen = GameState.SCREEN_BUILDING;
        state.buildError = null;
        state.buildStatus = "Preparing audio pipeline...";
        state.buildProgress = 0.04f;
        syncYoutubeOverlayVisibility();

        final int token = buildToken.incrementAndGet();
        final int d1 = state.p1Difficulty;
        final int d2 = state.linkDifficulties ? d1 : state.p2Difficulty;
        final boolean twoP = state.twoPlayerMode;
        final boolean autoSave = state.autoSaveBuiltSongs;

        worker.execute(() -> {
            try {
                StepChart chartP1 = null;
                StepChart chartP2 = null;
                String effectiveSavedId = savedId;
                String effectiveYtId = ytVideoId;

                // Auto self-heal ONLY if saved audio file is missing or broken (< 20s)!
                // NEVER delete a working saved audio track!
                boolean staleShortChart = false;
                if (effectiveSavedId != null && effectiveSavedId.startsWith("yt_")) {
                    SongLibraryStore.SavedSongEntry meta = findSavedMeta(effectiveSavedId);
                    if (meta != null && meta.audioPath != null) {
                        File af = new File(meta.audioPath);
                        float realDur = YouTubeAudioExtractor.probeAudioDurationSec(af);
                        if (!af.exists() || realDur < 20f) {
                            String vid = YouTubeAudioExtractor.extractVideoId(meta.youtubeUrl);
                            if (vid == null && effectiveSavedId.length() >= 14) vid = effectiveSavedId.substring(3, 14);
                            if (vid != null) {
                                state.buildStatus = "Re-downloading YouTube audio...";
                                state.libraryStore.deleteSavedSong(effectiveSavedId);
                                effectiveSavedId = "";
                                effectiveYtId = vid;
                            }
                        } else if (Math.abs(meta.durationSec - realDur) > 8f) {
                            staleShortChart = true;
                        }
                    }
                }

                if (effectiveSavedId != null && !effectiveSavedId.isEmpty()) {
                    // 1. Saved Local Song path
                    state.buildStatus = "Loading saved local song...";
                    state.buildProgress = 0.25f;
                    if (!staleShortChart) {
                        chartP1 = state.libraryStore.loadSavedChart(effectiveSavedId, d1);
                        if (twoP) chartP2 = (d2 == d1) ? chartP1 : state.libraryStore.loadSavedChart(effectiveSavedId, d2);
                    }

                    if (chartP1 == null || (twoP && chartP2 == null)) {
                        // Re-analyze saved local audio file for newly requested difficulty!
                        SongLibraryStore.SavedSongEntry meta = findSavedMeta(effectiveSavedId);
                        if (meta == null) throw new RuntimeException("Saved audio file no longer exists.");
                        BeatAnalyzer.AnalysisResult res = BeatAnalyzer.analyzeFile(new File(meta.audioPath), (msg, p) -> {
                            state.buildStatus = msg; state.buildProgress = p;
                        });
                        if (chartP1 == null) {
                            chartP1 = StepChartGenerator.generate(res, meta.songId, meta.title, meta.artist,
                                    meta.youtubeUrl, meta.audioPath, d1, meta.isBuiltIn);
                            state.libraryStore.saveSongAndChart(chartP1);
                        }
                        if (twoP && chartP2 == null) {
                            chartP2 = StepChartGenerator.generate(res, meta.songId, meta.title, meta.artist,
                                    meta.youtubeUrl, meta.audioPath, d2, meta.isBuiltIn);
                            state.libraryStore.saveSongAndChart(chartP2);
                        }
                    }
                } else if (effectiveYtId != null && !effectiveYtId.isEmpty()) {
                    // 2. Live YouTube Audio Extraction (Dedicated iOS-Safari Non-MSE WebView Capture -> 100% FULL SONG!)
                    YouTubeAudioExtractor.WebViewBridge bridge = new YouTubeAudioExtractor.WebViewBridge() {
                        @Override
                        public void requestWebViewLoadAndPlay(String vid) {
                            handler.post(() -> {
                                try {
                                    ensureExtractorWebView();
                                    extractorVideoId = vid;
                                    extractorWebView.onResume();
                                    extractorWebView.loadUrl("https://m.youtube.com/watch?v=" + vid);
                                    Runnable nudge = () -> {
                                        if (extractorWebView != null && state.screen == GameState.SCREEN_BUILDING) {
                                            extractorWebView.evaluateJavascript(
                                                    "(function(){try{Object.defineProperty(window,'MediaSource',{value:undefined,configurable:true});"
                                                            + "Object.defineProperty(window,'ManagedMediaSource',{value:undefined,configurable:true});}catch(e){}"
                                                            + "var v=document.querySelector('video');if(v){v.muted=true;v.play().catch(function(){});"
                                                            + "var s=v.currentSrc||v.src||'';if(s&&s.indexOf('http')===0)return s;}"
                                                            + "var b=document.querySelector('.ytp-large-play-button,.player-control-play-pause-icon,button[aria-label*=Play]');if(b)b.click();return '';})();",
                                                    val -> {
                                                        if (val != null && val.length() > 12) {
                                                            String clean = val.replace("\"", "").replace("\\u0026", "&").replace("\\/", "/");
                                                            if (clean.startsWith("http")) {
                                                                String ck = CookieManager.getInstance().getCookie(clean);
                                                                YouTubeAudioExtractor.observeWebViewRequest(vid, clean, "GET", null, ck);
                                                            }
                                                        }
                                                    });
                                        }
                                    };
                                    handler.postDelayed(nudge, 1000);
                                    handler.postDelayed(nudge, 2500);
                                    handler.postDelayed(nudge, 4500);
                                    handler.postDelayed(nudge, 6800);
                                } catch (Throwable ignored) {}
                            });
                        }

                        @Override
                        public void stopWebViewPlayback() {
                            handler.post(() -> teardownExtractorWebView());
                        }
                    };

                    YouTubeAudioExtractor.ExtractedTrack track = YouTubeAudioExtractor.downloadAudio(
                            effectiveYtId, state.libraryStore.getCacheDir(), bridge, (msg, p) -> {
                                state.buildStatus = msg; state.buildProgress = p;
                            });
                    if (token != buildToken.get()) return;

                    BeatAnalyzer.AnalysisResult res = BeatAnalyzer.analyzeFile(track.audioFile, (msg, p) -> {
                        state.buildStatus = msg; state.buildProgress = p;
                    });
                    if (token != buildToken.get()) return;

                    state.buildStatus = "Generating beat-synced step charts (" + Math.round(res.bpm) + " BPM)...";
                    state.buildProgress = 0.93f;
                    String songId = "yt_" + track.videoId;
                    String title = (track.title != null && !track.title.isEmpty()) ? track.title : state.selectedTitle;
                    chartP1 = StepChartGenerator.generate(res, songId, title, track.author,
                            track.youtubeUrl, track.audioFile.getAbsolutePath(), d1, false);
                    chartP2 = twoP ? ((d2 == d1) ? chartP1 : StepChartGenerator.generate(res, songId, title, track.author,
                            track.youtubeUrl, track.audioFile.getAbsolutePath(), d2, false)) : null;

                    if (autoSave) {
                        state.libraryStore.saveSongAndChart(chartP1);
                        if (chartP2 != null && chartP2 != chartP1) state.libraryStore.saveSongAndChart(chartP2);
                    }
                } else {
                    throw new RuntimeException("No saved song or YouTube video selected.");
                }

                if (token != buildToken.get()) return;
                // Pre-prepare MediaPlayer OFF the UI thread so entering gameplay has ZERO load-in hitch!
                state.buildStatus = "Warming up audio & stage...";
                state.buildProgress = 0.98f;
                audio.stopMenuBgm();
                audio.prepareSong(chartP1.audioPath, null, chartP1.durationSec, null);
                if (token != buildToken.get()) return;

                final StepChart f1 = chartP1;
                final StepChart f2 = chartP2;
                handler.post(() -> {
                    if (token != buildToken.get()) return;
                    state.refreshSavedSongs();
                    if (f1 != null && f1.songId != null && findSavedMeta(f1.songId) != null) {
                        state.selectedSavedSongId = f1.songId;
                        state.selectedVideoId = "";
                        state.selectedTitle = f1.title;
                        state.selectedArtist = f1.artist + " • " + Math.round(f1.bpm) + " BPM";
                    }
                    startGameplayWithCharts(f1, f2, null, true);
                });
            } catch (Throwable t) {
                if (token != buildToken.get()) return;
                String msg = (t.getMessage() != null && !t.getMessage().isEmpty())
                        ? t.getMessage() : "Error analyzing audio stream.";
                handler.post(() -> {
                    teardownExtractorWebView();
                    state.buildError = msg;
                    state.buildProgress = 0f;
                });
            }
        });
    }

    private SongLibraryStore.SavedSongEntry findSavedMeta(String songId) {
        for (SongLibraryStore.SavedSongEntry e : state.savedSongsCache) {
            if (songId.equals(e.songId)) return e;
        }
        return null;
    }

    private void startGameplayWithCharts(StepChart p1, StepChart p2) {
        startGameplayWithCharts(p1, p2, null, false);
    }

    private void startGameplayWithCharts(StepChart p1, StepChart p2, String projectorVidPath, boolean audioAlreadyPrepared) {
        state.activeChartP1 = p1;
        state.activeChartP2 = state.twoPlayerMode ? (p2 != null ? p2 : p1) : null;
        state.engines[0].loadChart(state.activeChartP1);
        state.engines[1].loadChart(state.activeChartP2);
        state.cameraDirector.prepareForSong(p1);
        // Clear any stale held axes/buttons from menu navigation before gameplay begins!
        prevAxisDirs.clear();
        for (int p = 0; p < 2; p++) {
            for (int a = 0; a < PadConfigStore.ACTION_COUNT; a++) state.livePadPressed[p][a] = false;
            for (int l = 0; l < 4; l++) lastLaneDownMs[p][l] = 0L;
        }
        state.songTimeSec = -LEAD_IN_SEC;
        songAudioStarted = false;
        lastCountdownTick = 5;
        state.paused = false;
        state.pauseConfirmExit = false;
        startTapCount[0] = 0;
        startTapCount[1] = 0;

        try {
            // Stop menu BGM & remember this song as Last Played for Menu BGM override!
            audio.stopMenuBgm();
            if (p1.audioPath != null && !p1.audioPath.isEmpty()) {
                state.lastPlayedAudioPath = p1.audioPath;
                state.lastPlayedTitle = p1.title != null ? p1.title : "Last Played";
                state.saveSettings();
            }
            if (!audioAlreadyPrepared) {
                audio.prepareSong(p1.audioPath, null, p1.durationSec, null);
            }
            topView.setVideoActive(false);
            android.util.Log.e("YTDDR_PLAY", "Prepared " + p1.title + " path=" + p1.audioPath
                    + " dur=" + audio.getDurationSec() + "s");
            hadRecentMiss[0] = false;
            hadRecentMiss[1] = false;
            lastAnnouncerCombo[0] = 0;
            lastAnnouncerCombo[1] = 0;
            perfectStreak[0] = 0;
            perfectStreak[1] = 0;
            missStreak[0] = 0;
            missStreak[1] = 0;
            wasCriticalLife[0] = false;
            wasCriticalLife[1] = false;
            finalStretchSpoken = false;
            // Reset frame clock so the very first gameplay frame has a clean 16.67ms dt (zero jump!)
            lastFrameNs = System.nanoTime();
            state.screen = GameState.SCREEN_PLAYING;
            setSustainedGameplayMode(true);
            teardownExtractorWebView();
            syncYoutubeOverlayVisibility();
            updateSingleScreenLayout();
            reclaimPadFocus();
            handler.postDelayed(this::reclaimPadFocus, 350L);

            // Give Android's audio mixer & 3D stage 320ms to settle before firing the kickoff voice line
            // so the announcer NEVER gets its opening syllable clipped!
            final int launchToken = buildToken.get();
            handler.postDelayed(() -> {
                if (state.screen == GameState.SCREEN_PLAYING && !state.paused && launchToken == buildToken.get()) {
                    int charIdx = pickActiveCharacterPreset(-1);
                    announcer.speak(AnnouncerEngine.CAT_START, state.announcerEnabled, state.announcerVoice, true, charIdx);
                }
            }, 320L);
        } catch (Throwable t) {
            state.screen = GameState.SCREEN_BUILDING;
            state.buildError = "Audio playback error: " + t.getMessage();
        }
    }

    private void finishSongAndShowResults() {
        setSustainedGameplayMode(false);
        audio.stopSong();
        topView.setVideoActive(false);
        audio.playSfx(AudioPlaybackEngine.SFX_FANFARE, 0.85f);

        for (int p = 0; p < (state.twoPlayerMode ? 2 : 1); p++) {
            RhythmPlayerEngine eng = state.engines[p];
            String grade = eng.computeGrade();
            boolean good = !("F".equals(grade) || "D".equals(grade));
            eng.danceState.victoryMode = good;
            eng.danceState.defeatMode = !good;

            if (eng.chart != null) {
                boolean isNew = state.libraryStore.recordScore(
                        eng.chart.songId, eng.chart.difficulty, eng.score, grade,
                        eng.getAccuracyPct(), eng.maxCombo, "P" + (p + 1));
                eng.isNewHighScore = isNew;
            }
        }
        state.screen = GameState.SCREEN_RESULTS;
        syncYoutubeOverlayVisibility();
        updateSingleScreenLayout();

        // Evaluate & award lifetime trophies!
        java.util.List<TrophyStore.Trophy> earned = state.trophyStore.recordSongResult(state);
        if (!earned.isEmpty()) {
            String msg = earned.size() == 1
                    ? ("★ TROPHY UNLOCKED: " + earned.get(0).title + "!")
                    : ("★ " + earned.size() + " TROPHIES UNLOCKED! (" + earned.get(0).title + " + more!)");
            state.showToast(msg);
        }

        // Grade-aware enthusiastic arcade commentator + escalating crowd applause/boo reaction!
        String g0 = state.engines[0].computeGrade();
        int rank0 = RhythmPlayerEngine.gradeRank(g0);
        String bestGrade = g0;
        int bestRank = rank0;
        boolean fc = state.engines[0].isFullCombo();
        boolean newRec = state.engines[0].isNewHighScore;
        int spotlightPlayer = 0;
        if (state.twoPlayerMode) {
            String g1 = state.engines[1].computeGrade();
            int rank1 = RhythmPlayerEngine.gradeRank(g1);
            fc = fc || state.engines[1].isFullCombo();
            newRec = newRec || state.engines[1].isNewHighScore;
            // In 2P mode, use the HIGHER of the two grades (tie-break by score) for crowd & spotlight!
            if (rank1 > rank0 || (rank1 == rank0 && state.engines[1].score > state.engines[0].score)) {
                bestGrade = g1;
                bestRank = rank1;
                spotlightPlayer = 1;
            }
        }
        final int crowdRank = bestRank;
        handler.postDelayed(() -> {
            if (state.screen == GameState.SCREEN_RESULTS && running) {
                audio.playCrowdReaction(MainActivity.this, crowdRank);
            }
        }, 160L);
        final int gradeCat;
        if (fc && Math.random() < 0.78) {
            gradeCat = AnnouncerEngine.CAT_FULL_COMBO;
        } else if (newRec && !("F".equals(bestGrade) || "D".equals(bestGrade)) && Math.random() < 0.65) {
            gradeCat = AnnouncerEngine.CAT_NEW_RECORD;
        } else if (fc || "S".equals(bestGrade) || "A++".equals(bestGrade) || "A+".equals(bestGrade)) {
            gradeCat = AnnouncerEngine.CAT_GRADE_S;
        } else if ("A".equals(bestGrade) || "B+".equals(bestGrade) || "B".equals(bestGrade)) {
            gradeCat = AnnouncerEngine.CAT_GRADE_GOOD;
        } else {
            gradeCat = AnnouncerEngine.CAT_GRADE_LOW;
        }
        final int resCharIdx = pickActiveCharacterPreset(spotlightPlayer);
        handler.postDelayed(() -> {
            if (state.screen == GameState.SCREEN_RESULTS) {
                announcer.speak(gradeCat, state.announcerEnabled, state.announcerVoice, true, resCharIdx);
            }
        }, 620L);
        handler.postDelayed(() -> {
            if (state.screen == GameState.SCREEN_RESULTS && running) {
                syncMenuBgm();
            }
        }, 3400L);
    }

    /** Keeps our Space Psychedelic Club theme (or user's Last Played / Saved Song override) grooving cleanly in menus! */
    private void syncMenuBgm() {
        if (state.screen != GameState.SCREEN_RESULTS) {
            audio.stopCrowdReaction();
        }
        boolean shouldPlay = running
                && state.menuBgmMode != GameState.MENU_BGM_OFF
                && (state.screen == GameState.SCREEN_HOME
                    || state.screen == GameState.SCREEN_SOUND_SETTINGS
                    || state.screen == GameState.SCREEN_PAD_CONFIG
                    || state.screen == GameState.SCREEN_RESULTS
                    || (state.screen == GameState.SCREEN_SETUP_HUB && state.hubTab != GameState.HUB_YOUTUBE));

        if (!shouldPlay) {
            if (state.menuBgmMode == GameState.MENU_BGM_OFF || state.screen == GameState.SCREEN_PLAYING) {
                audio.stopMenuBgm();
            } else {
                audio.pauseMenuBgm();
            }
            return;
        }

        String customPath = null;
        if (state.menuBgmMode == GameState.MENU_BGM_LAST_PLAYED) {
            if (state.lastPlayedAudioPath != null && !state.lastPlayedAudioPath.isEmpty()
                    && new File(state.lastPlayedAudioPath).exists()) {
                customPath = state.lastPlayedAudioPath;
            }
        } else if (state.menuBgmMode == GameState.MENU_BGM_SAVED_SONG) {
            if (state.savedSongsCache.isEmpty()) state.refreshSavedSongs();
            for (SongLibraryStore.SavedSongEntry e : state.savedSongsCache) {
                if (e.songId.equals(state.menuBgmSavedSongId) && e.audioPath != null && new File(e.audioPath).exists()) {
                    customPath = e.audioPath;
                    break;
                }
            }
            if (customPath == null && !state.savedSongsCache.isEmpty()) {
                SongLibraryStore.SavedSongEntry first = state.savedSongsCache.get(0);
                if (first.audioPath != null && new File(first.audioPath).exists()) {
                    state.menuBgmSavedSongId = first.songId;
                    customPath = first.audioPath;
                }
            }
        }
        audio.ensureMenuBgm(this, customPath, R.raw.menu_space_club);
    }

    // ---- Rhythm Feedback Hooks ----

    private final int[] lastAnnouncerCombo = {0, 0};
    private final int[] perfectStreak = {0, 0};
    private final int[] missStreak = {0, 0};
    private final boolean[] wasCriticalLife = {false, false};
    private boolean finalStretchSpoken = false;

    private int pickActiveCharacterPreset(int playerIdx) {
        int p = playerIdx;
        if (p < 0 || p > 1) {
            p = (state.twoPlayerMode && Math.random() < 0.5) ? 1 : 0;
        }
        CharacterModel cm = state.characters[p];
        return cm != null ? cm.resolvePresetIndex() : -1;
    }

    @Override
    public void onStepHit(int playerIdx, int judge, int combo) {
        boolean isPerf = (judge == RhythmPlayerEngine.JUDGE_MARVELOUS || judge == RhythmPlayerEngine.JUDGE_PERFECT);
        if (isPerf) {
            audio.playSfx(AudioPlaybackEngine.SFX_MARVELOUS, 0.28f);
        } else {
            audio.playSfx(AudioPlaybackEngine.SFX_STEP, 0.25f);
        }
        int pStreak = 0;
        boolean clutchNow = false;
        int playerDiff = 1;
        if (playerIdx >= 0 && playerIdx < 2) {
            lastAnnouncerCombo[playerIdx] = combo;
            missStreak[playerIdx] = 0;
            perfectStreak[playerIdx] = isPerf ? (perfectStreak[playerIdx] + 1) : 0;
            pStreak = perfectStreak[playerIdx];
            RhythmPlayerEngine eng = state.engines[playerIdx];
            if (eng != null) {
                if (eng.chart != null) playerDiff = eng.chart.difficulty;
                if (!state.partyNoFail && wasCriticalLife[playerIdx] && eng.life >= 0.55f) {
                    wasCriticalLife[playerIdx] = false;
                    clutchNow = true;
                }
            }
        }
        int charIdx = pickActiveCharacterPreset(playerIdx);

        // Special-case rare callouts take priority when earned!
        if (clutchNow) {
            announcer.speak(AnnouncerEngine.CAT_CLUTCH_SAVE, state.announcerEnabled, state.announcerVoice, false, charIdx);
            state.cameraDirector.triggerComboBurst(playerIdx, state.twoPlayerMode);
        } else if (pStreak == 15 || pStreak == 30 || (pStreak >= 50 && pStreak % 25 == 0)) {
            announcer.speak(AnnouncerEngine.CAT_PERFECT_STREAK, state.announcerEnabled, state.announcerVoice, false, charIdx);
            state.cameraDirector.triggerComboBurst(playerIdx, state.twoPlayerMode);
        } else if (playerDiff >= 7 && (combo == 30 || combo == 60 || (combo >= 100 && combo % 50 == 0))) {
            announcer.speak(AnnouncerEngine.CAT_HIGH_DIFF_SLAY, state.announcerEnabled, state.announcerVoice, false, charIdx);
            state.cameraDirector.triggerComboBurst(playerIdx, state.twoPlayerMode);
        } else if (combo == 50 || combo == 100 || (combo > 100 && combo % 50 == 0)) {
            announcer.speak(AnnouncerEngine.CAT_COMBO_BIG, state.announcerEnabled, state.announcerVoice, false, charIdx);
            state.cameraDirector.triggerComboBurst(playerIdx, state.twoPlayerMode);
        } else if (combo == 20 || combo == 35 || combo == 75) {
            announcer.speak(AnnouncerEngine.CAT_COMBO_MID, state.announcerEnabled, state.announcerVoice, false, charIdx);
            state.cameraDirector.triggerComboBurst(playerIdx, state.twoPlayerMode);
        } else if (playerIdx >= 0 && playerIdx < 2 && hadRecentMiss[playerIdx] && combo == 12) {
            hadRecentMiss[playerIdx] = false;
            announcer.speak(AnnouncerEngine.CAT_RECOVERY, state.announcerEnabled, state.announcerVoice, false, charIdx);
        }
    }

    @Override
    public void onStepMiss(int playerIdx) {
        audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.30f);
        if (playerIdx >= 0 && playerIdx < 2) {
            perfectStreak[playerIdx] = 0;
            missStreak[playerIdx]++;
            RhythmPlayerEngine eng = state.engines[playerIdx];
            if (!state.partyNoFail && eng != null && eng.life <= 0.28f) {
                wasCriticalLife[playerIdx] = true;
            }
            int charIdx = pickActiveCharacterPreset(playerIdx);
            if (missStreak[playerIdx] == 5 || (missStreak[playerIdx] >= 10 && missStreak[playerIdx] % 5 == 0)) {
                announcer.speak(AnnouncerEngine.CAT_MISS_STREAK, state.announcerEnabled, state.announcerVoice, false, charIdx);
            } else if (lastAnnouncerCombo[playerIdx] >= 15) {
                announcer.speak(AnnouncerEngine.CAT_COMBO_BREAK, state.announcerEnabled, state.announcerVoice, false, charIdx);
            }
            lastAnnouncerCombo[playerIdx] = 0;
            hadRecentMiss[playerIdx] = true;
        }
    }

    // ---- UI Action Callbacks (TopStageView & BottomDeckView) ----

    @Override public void onTopPlayClicked() { onOpenSetupHub(); }
    @Override public void onTopConfigPadClicked(int playerIdx) { onOpenPadConfig(playerIdx); }
    @Override public void onSingleScreenTouchLane(int playerIdx, int lane, boolean down) { onTouchArrow(playerIdx, lane, down); }
    @Override public void onTopPauseClicked() { onTogglePause(); }
    @Override public void onToggleSingleScreenTouchPad() {
        state.singleScreenHideTouchPad = !state.singleScreenHideTouchPad;
        updateSingleScreenLayout();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    /** Ensures a locally saved song is selected whenever nothing (or a removed song) is selected. */
    private void ensureValidSongSelection() {
        state.refreshSavedSongs();
        if (state.selectedSavedSongId != null && !state.selectedSavedSongId.isEmpty()) {
            if (findSavedMeta(state.selectedSavedSongId) != null) return;
            state.selectedSavedSongId = "";
        }
        if (state.selectedVideoId != null && !state.selectedVideoId.isEmpty()) {
            return;
        }
        if (!state.savedSongsCache.isEmpty()) {
            SongLibraryStore.SavedSongEntry first = state.savedSongsCache.get(0);
            state.selectedSavedSongId = first.songId;
            state.selectedTitle = first.title;
            state.selectedArtist = first.artist + " • " + Math.round(first.bpm) + " BPM";
            state.selectedVideoId = "";
            state.selectedUrl = "";
        } else {
            state.selectedSavedSongId = "";
            state.selectedTitle = "No Song Selected";
            state.selectedArtist = "Browse YouTube or import a local song";
        }
    }

    @Override
    public void onOpenSetupHub() {
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
        ensureValidSongSelection();
        state.screen = GameState.SCREEN_SETUP_HUB;
        // Always open right onto your locally Saved Songs list (unless empty, then YouTube tab!)
        state.hubTab = state.savedSongsCache.isEmpty() ? GameState.HUB_YOUTUBE : GameState.HUB_SAVED;
        syncYoutubeOverlayVisibility();
        syncMenuBgm();
    }

    @Override
    public void onOpenPadConfig(int playerIdx) {
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.65f);
        state.configPlayerIdx = playerIdx;
        state.configStep = 0;
        state.screen = GameState.SCREEN_PAD_CONFIG;
        syncYoutubeOverlayVisibility();
        syncMenuBgm();
    }

    @Override
    public void onToggleTwoPlayer() {
        state.twoPlayerMode = !state.twoPlayerMode;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast(state.twoPlayerMode ? "2-Player Local Mode Active!" : "1-Player Solo Mode");
    }

    @Override
    public void onToggleTvMode() {
        state.tvOptimizedMode = !state.tvOptimizedMode;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast(state.tvOptimizedMode ? "TV Safe Overscan & 10-ft HUD Enabled" : "TV Overscan Inset Off");
    }

    @Override
    public void onSwapDisplays() {
        state.swapDisplays = !state.swapDisplays;
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.65f);
        rebuildDisplays();
        state.showToast("Swapped Stage & Control Deck Displays");
    }

    @Override
    public void onAdjustAudioOffset(int deltaMs) {
        state.audioOffsetMs = Math.max(-300, Math.min(300, state.audioOffsetMs + deltaMs));
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.5f);
    }

    @Override
    public void onAutoCalibrateSync() {
        RhythmPlayerEngine eng = state.engines[0];
        if (eng.timingSampleCount < 3) {
            state.showToast("Hit at least 3 arrows first, then tap AUTO-SYNC!");
            return;
        }
        int delta = -Math.round(eng.getAvgTimingMs());
        state.audioOffsetMs = Math.max(-300, Math.min(300, state.audioOffsetMs + delta));
        eng.resetTimingSamples();
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
        state.showToast("Calibrated Audio Sync to " + (state.audioOffsetMs >= 0 ? "+" : "") + state.audioOffsetMs + "ms!");
    }

    @Override
    public void onToggleAnnouncer() {
        state.announcerEnabled = !state.announcerEnabled;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        if (state.announcerEnabled) {
            announcer.speak(AnnouncerEngine.CAT_START, true, state.announcerVoice, true);
            state.showToast("MC Announcer ON (" + GameState.ANNOUNCER_VOICE_NAMES[state.announcerVoice] + ")");
        } else {
            announcer.stop();
            state.showToast("MC Announcer OFF");
        }
    }

    @Override
    public void onToggleAnnouncerGender() {
        state.announcerVoice = (state.announcerVoice + 1) % GameState.ANNOUNCER_VOICE_NAMES.length;
        state.announcerFemale = (state.announcerVoice == GameState.VOICE_FEMALE);
        state.announcerEnabled = true;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        announcer.speak(AnnouncerEngine.CAT_START, true, state.announcerVoice, true);
        state.showToast("MC Voice: " + GameState.ANNOUNCER_VOICE_NAMES[state.announcerVoice] + "!");
    }

    @Override
    public void onToggleMute() {
        boolean next = !audio.isMuted();
        audio.setMuted(next);
        announcer.setMuted(next);
        bottomView.isAudioMuted = next;
    }

    @Override
    public void onOpenSoundSettings() {
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.65f);
        state.screen = GameState.SCREEN_SOUND_SETTINGS;
        syncYoutubeOverlayVisibility();
        syncMenuBgm();
    }

    @Override
    public void onSetMusicVolume(float vol, boolean saveNow) {
        state.musicVolume = Math.max(0f, Math.min(1f, vol));
        if (state.musicVolume > 0.01f && audio.isMuted()) {
            audio.setMuted(false);
            announcer.setMuted(false);
            bottomView.isAudioMuted = false;
        }
        audio.setMusicVolume(state.musicVolume);
        if (saveNow) state.saveSettings();
    }

    @Override
    public void onSetAnnouncerVolume(float vol, boolean saveNow) {
        state.announcerVolume = Math.max(0f, Math.min(1f, vol));
        if (state.announcerVolume > 0.01f && audio.isMuted()) {
            audio.setMuted(false);
            announcer.setMuted(false);
            bottomView.isAudioMuted = false;
        }
        announcer.setVolume(state.announcerVolume);
        if (saveNow) state.saveSettings();
    }

    @Override
    public void onSetEq(int bassDb, int trebleDb, boolean saveNow) {
        state.eqBassDb = Math.max(-10, Math.min(10, bassDb));
        state.eqTrebleDb = Math.max(-10, Math.min(10, trebleDb));
        audio.setEq(state.eqBassDb, state.eqTrebleDb);
        if (saveNow) {
            state.saveSettings();
            audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.45f);
        }
    }

    @Override
    public void onTestAnnouncerVoice() {
        if (audio.isMuted()) {
            audio.setMuted(false);
            announcer.setMuted(false);
            bottomView.isAudioMuted = false;
        }
        announcer.setVolume(state.announcerVolume);
        announcer.speak(AnnouncerEngine.CAT_COMBO_BIG, true, state.announcerVoice, true, pickActiveCharacterPreset(-1));
    }

    @Override
    public void onCycleMenuBgmMode() {
        state.refreshSavedSongs();
        state.menuBgmMode = (state.menuBgmMode + 1) % 4;
        if (state.menuBgmMode == GameState.MENU_BGM_SAVED_SONG && state.savedSongsCache.isEmpty()) {
            state.showToast("No saved songs yet — using Space Club until you save/import a track!");
        } else if (state.menuBgmMode == GameState.MENU_BGM_SAVED_SONG
                && (state.menuBgmSavedSongId == null || state.menuBgmSavedSongId.isEmpty())) {
            state.menuBgmSavedSongId = state.savedSongsCache.get(0).songId;
            state.showToast("Menu BGM: " + state.getMenuBgmLabel());
        } else if (state.menuBgmMode == GameState.MENU_BGM_LAST_PLAYED
                && (state.lastPlayedAudioPath == null || state.lastPlayedAudioPath.isEmpty())) {
            state.showToast("Menu BGM: Last Played (play a song first — Space Club playing for now!)");
        } else {
            state.showToast("Menu BGM: " + state.getMenuBgmLabel());
        }
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        syncMenuBgm();
    }

    @Override
    public void onCycleMenuBgmSavedSong() {
        state.refreshSavedSongs();
        if (state.savedSongsCache.isEmpty()) {
            state.showToast("No locally saved songs yet — import or save a song first!");
            audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.5f);
            return;
        }
        int cur = -1;
        for (int i = 0; i < state.savedSongsCache.size(); i++) {
            if (state.savedSongsCache.get(i).songId.equals(state.menuBgmSavedSongId)) {
                cur = i;
                break;
            }
        }
        int next = (cur + 1) % state.savedSongsCache.size();
        SongLibraryStore.SavedSongEntry entry = state.savedSongsCache.get(next);
        state.menuBgmSavedSongId = entry.songId;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.6f);
        state.showToast("Menu BGM Song: " + entry.title);
        syncMenuBgm();
    }

    @Override
    public void onCyclePerfMode() {
        state.perfMode = (state.perfMode + 1) % GameState.PERF_MODE_SHORT.length;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast(GameState.PERF_MODE_DESC[state.perfMode]);
    }

    @Override
    public void onPadConfigStepSelect(int step) {
        state.configStep = step;
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onPadConfigSkip() {
        state.configStep = Math.min(PadConfigStore.ACTION_COUNT, state.configStep + 1);
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onPadConfigReset() {
        state.padStore.resetPlayer(state.configPlayerIdx);
        state.configStep = 0;
        audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.55f);
        state.showToast("Reset P" + (state.configPlayerIdx + 1) + " pad to Default Controller / Touch");
    }

    @Override
    public void onPadConfigDone() {
        state.padStore.save();
        state.homeFocusIdx = 0;
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
        state.screen = GameState.SCREEN_HOME;
        syncYoutubeOverlayVisibility();
    }

    @Override
    public void onRescanUsbPads() {
        prevAxisDirs.clear();
        PadConfigStore.ScanResult res = state.padStore.rescanConnectedPads();
        int directCnt = (directUsbDriver != null) ? directUsbDriver.wakeKnownMats(state.padStore, true) : 0;
        if (directCnt > 0 && directUsbDriver != null) {
            state.padStore.syncDirectUsbKeys(directUsbDriver.getActiveUsbKeys());
        }
        reclaimPadFocus();
        audio.playSfx((res.connectedCount > 0 || directCnt > 0) ? AudioPlaybackEngine.SFX_CONFIRM : AudioPlaybackEngine.SFX_TICK, 0.65f);
        if (directCnt > 0) {
            state.showToast("⚡ Direct USB Wake Active: " + directCnt + (directCnt == 1 ? " Mat Ready (1000Hz)!" : " Mats Ready (1000Hz)!"));
        } else if (res.summaryToast != null) {
            state.showToast(res.summaryToast);
        } else if (res.connectedCount == 2) {
            state.showToast("USB Scan: Both P1 & P2 Pads Connected (grant USB prompt if prompted to wake!)");
        } else if (res.connectedCount == 1) {
            state.showToast("USB Scan: " + (state.padStore.players[0].connected ? "P1" : "P2") + " Pad Connected!");
        } else {
            state.showToast("USB Scan: No USB dance mats detected yet.");
        }
    }

    @Override
    public void onCopyOtherPadLayout() {
        int pIdx = state.configPlayerIdx;
        if (state.padStore.copyLayoutFromOtherPlayer(pIdx)) {
            state.configStep = PadConfigStore.ACTION_COUNT;
            audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.75f);
            state.showToast("Copied P" + (2 - pIdx) + " layout to P" + (pIdx + 1) + "! Step to test.");
        } else {
            audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.55f);
            state.showToast("Map the other player's pad first!");
        }
    }

    @Override
    public void onSelectHubTab(int tab) {
        state.hubTab = tab;
        if (tab == GameState.HUB_SAVED) state.refreshSavedSongs();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
        syncYoutubeOverlayVisibility();
        syncMenuBgm();
    }

    @Override
    public void onSelectSavedSong(SongLibraryStore.SavedSongEntry entry) {
        state.selectedSavedSongId = entry.songId;
        state.selectedVideoId = "";
        state.selectedTitle = entry.title;
        state.selectedArtist = entry.artist + " • " + Math.round(entry.bpm) + " BPM";
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.65f);
        state.showToast("Ready offline: " + entry.title);
    }

    @Override
    public void onRefreshSavedSong(SongLibraryStore.SavedSongEntry entry) {
        if (entry == null) return;
        String vid = YouTubeAudioExtractor.extractVideoId(entry.youtubeUrl);
        if (vid == null && entry.songId != null && entry.songId.startsWith("yt_") && entry.songId.length() >= 14) {
            vid = entry.songId.substring(3, 14);
        }
        if (vid == null) {
            state.showToast("Only YouTube tracks can be re-downloaded");
            return;
        }
        // Delete old audio/chart & cache files so we guarantee a 100% fresh full-song download + new musical chart!
        state.libraryStore.deleteSavedSong(entry.songId);
        File cacheDir = state.libraryStore.getCacheDir();
        if (cacheDir != null) {
            for (String ext : new String[]{"m4a", "webm", "mp4", "ts"}) {
                File cf = new File(cacheDir, "yt_" + vid + "." + ext);
                if (cf.exists()) cf.delete();
            }
        }
        state.refreshSavedSongs();
        state.selectedSavedSongId = "";
        state.selectedVideoId = vid;
        state.selectedUrl = "https://www.youtube.com/watch?v=" + vid;
        state.selectedTitle = entry.title;
        state.selectedArtist = entry.artist;
        state.showToast("Re-downloading full track & rebuilding chart...");
        onBuildAndPlay();
    }

    @Override
    public void onDeleteSavedSong(String songId) {
        state.libraryStore.deleteSavedSong(songId);
        if (songId.equals(state.selectedSavedSongId)) {
            state.selectedSavedSongId = "";
        }
        ensureValidSongSelection();
        audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.5f);
        state.showToast("Removed saved song");
    }

    @Override
    public void onToggleSavedSort() {
        state.savedSortMode = (state.savedSortMode == GameState.SORT_RECENT)
                ? GameState.SORT_ALPHA : GameState.SORT_RECENT;
        state.saveSettings();
        state.refreshSavedSongs();
        if (bottomView != null) {
            int curIdx = 0;
            for (int i = 0; i < state.savedSongsCache.size(); i++) {
                if (state.savedSongsCache.get(i).songId.equals(state.selectedSavedSongId)) {
                    curIdx = i;
                    break;
                }
            }
            bottomView.scrollSavedSongIntoView(curIdx);
        }
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast(state.savedSortMode == GameState.SORT_ALPHA
                ? "Song List: Sorted A–Z" : "Song List: Order Added (Newest First)");
    }

    @Override
    public void onImportLocalAudioClicked() {
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("audio/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "audio/*", "audio/mpeg", "audio/wav", "audio/x-wav",
                    "audio/flac", "audio/x-flac", "audio/ogg", "application/ogg",
                    "audio/mp4", "audio/x-m4a", "audio/aac", "audio/opus",
                    "audio/webm", "video/mp4", "video/webm"
            });
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            startActivityForResult(intent, REQ_IMPORT_LOCAL_AUDIO);
        } catch (Throwable t) {
            state.showToast("Could not open file picker: " + t.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_IMPORT_LOCAL_AUDIO && resultCode == RESULT_OK && data != null) {
            java.util.List<Uri> uris = new java.util.ArrayList<>();
            ClipData clip = data.getClipData();
            if (clip != null && clip.getItemCount() > 0) {
                for (int i = 0; i < clip.getItemCount(); i++) {
                    Uri u = clip.getItemAt(i).getUri();
                    if (u != null) uris.add(u);
                }
            } else if (data.getData() != null) {
                uris.add(data.getData());
            }
            if (!uris.isEmpty()) {
                importLocalAudioUris(uris);
            }
        }
        reclaimPadFocus();
    }

    private void importLocalAudioUris(java.util.List<Uri> uris) {
        audio.stopSong();
        state.screen = GameState.SCREEN_BUILDING;
        state.buildError = null;
        state.buildStatus = "Importing " + uris.size() + (uris.size() == 1 ? " local audio file..." : " local audio files...");
        state.buildProgress = 0.08f;
        syncYoutubeOverlayVisibility();

        final int token = buildToken.incrementAndGet();
        final int diff = state.p1Difficulty;

        worker.execute(() -> {
            int imported = 0;
            String lastSongId = "";
            String lastTitle = "";
            float lastBpm = 128f;
            String lastErr = null;

            for (int i = 0; i < uris.size(); i++) {
                if (token != buildToken.get()) return;
                Uri uri = uris.get(i);
                final int idx = i;
                try {
                    String displayName = resolveUriDisplayName(uri);
                    String ext = resolveAudioExtension(uri, displayName);
                    String fallbackTitle = stripExtension(displayName);
                    if (fallbackTitle.isEmpty()) fallbackTitle = "Local Track " + (System.currentTimeMillis() % 10000);

                    String songId = "local_" + Integer.toHexString((displayName + "_" + System.currentTimeMillis()).hashCode());
                    File dst = state.libraryStore.allocateLocalSongFile(songId, ext);
                    if (dst == null) throw new RuntimeException("Storage unavailable");

                    state.buildStatus = "Copying (" + (idx + 1) + "/" + uris.size() + "): " + fallbackTitle;
                    state.buildProgress = 0.12f + 0.25f * (idx / (float) uris.size());
                    copyUriToFile(uri, dst);

                    // Extract ID3 / Vorbis / MP4 metadata tags (Title, Artist, Duration)
                    String title = fallbackTitle;
                    String artist = "Local File";
                    MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                    try {
                        mmr.setDataSource(dst.getAbsolutePath());
                        String t = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE);
                        String a = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST);
                        if (t != null && !t.trim().isEmpty()) title = t.trim();
                        if (a != null && !a.trim().isEmpty()) artist = a.trim();
                    } catch (Throwable ignored) {
                    } finally {
                        try { mmr.release(); } catch (Throwable ignored) {}
                    }

                    final String fTitle = title;
                    BeatAnalyzer.AnalysisResult res = BeatAnalyzer.analyzeFile(dst, (msg, p) -> {
                        state.buildStatus = "(" + (idx + 1) + "/" + uris.size() + ") " + fTitle + ": " + msg;
                        state.buildProgress = Math.min(0.95f, (idx + p) / uris.size());
                    });
                    if (token != buildToken.get()) return;

                    StepChart chart = StepChartGenerator.generate(res, songId, title, artist,
                            "", dst.getAbsolutePath(), diff, false);
                    state.libraryStore.saveSongAndChart(chart);
                    imported++;
                    lastSongId = songId;
                    lastTitle = title;
                    lastBpm = res.bpm;
                } catch (Throwable t) {
                    lastErr = t.getMessage();
                    android.util.Log.e("YTDDR_IMPORT", "Failed to import " + uri + ": " + lastErr, t);
                }
            }

            if (token != buildToken.get()) return;
            final int fImported = imported;
            final String fSongId = lastSongId;
            final String fTitle = lastTitle;
            final float fBpm = lastBpm;
            final String fErr = lastErr;
            handler.post(() -> {
                if (token != buildToken.get()) return;
                state.refreshSavedSongs();
                state.screen = GameState.SCREEN_SETUP_HUB;
                state.hubTab = GameState.HUB_SAVED;
                syncYoutubeOverlayVisibility();
                if (fImported > 0) {
                    SongLibraryStore.SavedSongEntry sel = findSavedMeta(fSongId);
                    if (sel != null) onSelectSavedSong(sel);
                    audio.playSfx(AudioPlaybackEngine.SFX_FANFARE, 0.7f);
                    state.showToast(fImported == 1
                            ? ("Imported \"" + fTitle + "\" (" + Math.round(fBpm) + " BPM) to Library!")
                            : ("Imported " + fImported + " local songs into Library!"));
                } else {
                    audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.6f);
                    state.showToast("Import failed: " + (fErr != null ? fErr : "Unsupported audio format"));
                }
            });
        });
    }

    private String resolveUriDisplayName(Uri uri) {
        if ("file".equalsIgnoreCase(uri.getScheme()) && uri.getPath() != null) {
            return new File(uri.getPath()).getName();
        }
        try (Cursor c = getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String n = c.getString(idx);
                    if (n != null && !n.trim().isEmpty()) return n.trim();
                }
            }
        } catch (Throwable ignored) {}
        String lp = uri.getLastPathSegment();
        if (lp != null && !lp.isEmpty()) {
            int slash = lp.lastIndexOf('/');
            return (slash >= 0) ? lp.substring(slash + 1) : lp;
        }
        return "local_audio.mp3";
    }

    private String resolveAudioExtension(Uri uri, String displayName) {
        if (displayName != null) {
            int dot = displayName.lastIndexOf('.');
            if (dot > 0 && dot < displayName.length() - 1) {
                String e = displayName.substring(dot).toLowerCase();
                if (e.matches("\\.[a-z0-9]{2,5}")) return e;
            }
        }
        String mime = null;
        try { mime = getContentResolver().getType(uri); } catch (Throwable ignored) {}
        if (mime != null) {
            String m = mime.toLowerCase();
            if (m.contains("wav")) return ".wav";
            if (m.contains("flac")) return ".flac";
            if (m.contains("ogg")) return ".ogg";
            if (m.contains("opus")) return ".opus";
            if (m.contains("mp4") || m.contains("m4a")) return ".m4a";
            if (m.contains("aac")) return ".aac";
            if (m.contains("webm")) return ".webm";
        }
        return ".mp3";
    }

    private static String stripExtension(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf('.');
        String s = (dot > 0) ? name.substring(0, dot) : name;
        return s.replace('_', ' ').trim();
    }

    private void copyUriToFile(Uri uri, File dst) throws Exception {
        java.io.InputStream in = "file".equalsIgnoreCase(uri.getScheme())
                ? new java.io.FileInputStream(new File(uri.getPath()))
                : getContentResolver().openInputStream(uri);
        if (in == null) throw new RuntimeException("Could not open audio file stream");
        try (java.io.InputStream src = in;
             java.io.FileOutputStream out = new java.io.FileOutputStream(dst)) {
            byte[] buf = new byte[32768];
            int r;
            long total = 0;
            while ((r = src.read(buf)) != -1) {
                out.write(buf, 0, r);
                total += r;
            }
            if (total < 1024) throw new RuntimeException("Selected file is empty or unreadable");
        }
    }

    @Override
    public void onSetDifficulty(int playerIdx, int diff) {
        state.setDifficulty(playerIdx, diff);
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onToggleLinkDifficulty() {
        state.linkDifficulties = !state.linkDifficulties;
        if (state.linkDifficulties) state.p2Difficulty = state.p1Difficulty;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onToggleNoFail() {
        state.partyNoFail = !state.partyNoFail;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onToggleAutoSave() {
        state.autoSaveBuiltSongs = !state.autoSaveBuiltSongs;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onSetLaneOrientation(int orient) {
        state.laneOrientation = Math.max(0, Math.min(3, orient));
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast("Arrow Lane: " + GameState.LANE_ORIENT_NAMES[state.laneOrientation]);
    }

    @Override
    public void onAdjustLaneZoom(int delta) {
        int next = Math.max(0, Math.min(GameState.LANE_ZOOM_STEPS.length - 1, state.laneZoomIdx + delta));
        state.laneZoomIdx = next;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast("Lane Zoom: " + state.getLaneZoomLabel());
    }

    @Override
    public void onCycleArrowGlyph(int delta) {
        int n = GameState.ARROW_GLYPH_NAMES.length;
        state.arrowGlyphStyle = ((state.arrowGlyphStyle + delta) % n + n) % n;
        state.saveSettings();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        state.showToast("Arrow Glyph: " + GameState.ARROW_GLYPH_NAMES[state.arrowGlyphStyle]);
    }

    @Override
    public void onSelectCharPlayer(int pIdx) {
        state.charEditPlayer = pIdx;
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onSelectCharSlot(int slot) {
        state.charEditSlot = slot;
    }

    @Override
    public void onCycleCharSlot(int slot, int delta) {
        int p = state.charEditPlayer;
        state.characters[p].cycleSlot(slot, delta);
        int val = state.characters[p].getSlotValue(slot);
        int req = state.trophyStore.getRequiredTrophies(slot, val);
        if (req > state.trophyStore.getUnlockedCount()) {
            state.showToast("Previewing " + state.characters[p].getSlotValueName(slot) + " — Unlock at " + req + " ★ Trophies!");
        } else {
            CharacterModel.save(this, p, state.characters[p]);
            java.util.List<TrophyStore.Trophy> earned = state.trophyStore.recordStudioAction(state.characters[p].base, true, false);
            if (!earned.isEmpty()) state.showToast("★ TROPHY UNLOCKED: " + earned.get(0).title + "!");
        }
        // Live Top-Screen Preview when cycling Solo Special or Crowd Special in the Locker!
        if (slot == CharacterModel.SLOT_SOLO_SPECIAL) {
            int spId = state.characters[p].getChosenSoloSpecialId();
            if (spId >= 0) {
                state.engines[p].danceState.seq.triggerSpecialMove(spId, 4.5f);
            }
        } else if (slot == CharacterModel.SLOT_CROWD_SPECIAL) {
            int spId = state.characters[p].getChosenCrowdSpecialId();
            if (spId >= 0) {
                state.engines[p].danceState.seq.triggerSpecialMove(spId, 5.8f);
            }
        }
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.55f);
    }

    @Override
    public void onApplyCharPreset(int presetIdx) {
        int p = state.charEditPlayer;
        state.characters[p] = CharacterModel.createPreset(presetIdx);
        CharacterModel.save(this, p, state.characters[p]);
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.65f);
        java.util.List<TrophyStore.Trophy> earned = state.trophyStore.recordStudioAction(state.characters[p].base, false, false);
        state.showToast(!earned.isEmpty() ? ("★ TROPHY: " + earned.get(0).title + "!")
                : ("P" + (p + 1) + " equipped " + state.characters[p].name + "!"));
    }

    @Override
    public void onLoadCustomCharSlot(int slotIdx) {
        if (slotIdx < 0 || slotIdx >= state.customCharSlots.length) return;
        CharacterModel saved = state.customCharSlots[slotIdx];
        if (saved == null) {
            onSaveCustomCharSlot(slotIdx);
            return;
        }
        int p = state.charEditPlayer;
        state.characters[p] = saved.copy();
        CharacterModel.save(this, p, state.characters[p]);
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
        state.showToast("Loaded Slot " + (slotIdx + 1) + ": " + saved.name);
    }

    @Override
    public void onSaveCustomCharSlot(int slotIdx) {
        if (slotIdx < 0 || slotIdx >= state.customCharSlots.length) return;
        showCustomCharNameDialog(slotIdx, true);
    }

    @Override
    public void onRenameCustomCharSlot(int slotIdx) {
        if (slotIdx < 0 || slotIdx >= state.customCharSlots.length) return;
        if (state.customCharSlots[slotIdx] == null) {
            showCustomCharNameDialog(slotIdx, true);
            return;
        }
        showCustomCharNameDialog(slotIdx, false);
    }

    private void showCustomCharNameDialog(final int slotIdx, final boolean saveCurrent) {
        final int p = state.charEditPlayer;
        final CharacterModel existing = state.customCharSlots[slotIdx];
        final String initialName = saveCurrent
                ? ((existing != null && existing.name != null && !existing.name.isEmpty())
                        ? existing.name : state.characters[p].name)
                : (existing != null ? existing.name : ("Custom " + (slotIdx + 1)));

        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setMaxLines(1);
        input.setFilters(new android.text.InputFilter[]{ new android.text.InputFilter.LengthFilter(20) });
        input.setText(initialName);
        input.setSelection(input.getText().length());
        input.setHint("Enter character name...");
        int pad = Math.round(18 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);

        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this)
                .setTitle((saveCurrent ? "Save P" + (p + 1) + " to Slot " : "Rename Slot ") + (slotIdx + 1))
                .setView(input)
                .setPositiveButton(saveCurrent ? "Save" : "Rename", (d, which) -> {
                    String raw = input.getText().toString().trim();
                    String finalName = raw.isEmpty() ? ("Dancer " + (slotIdx + 1)) : raw;
                    if (saveCurrent) {
                        CharacterModel copy = state.characters[p].copy();
                        copy.name = finalName;
                        state.customCharSlots[slotIdx] = copy;
                        state.characters[p].name = finalName;
                        CharacterModel.saveCustomSlot(this, slotIdx, copy);
                        CharacterModel.save(this, p, state.characters[p]);
                        state.showToast("Saved Slot " + (slotIdx + 1) + ": " + finalName);
                    } else if (state.customCharSlots[slotIdx] != null) {
                        state.customCharSlots[slotIdx].name = finalName;
                        CharacterModel.saveCustomSlot(this, slotIdx, state.customCharSlots[slotIdx]);
                        state.showToast("Renamed Slot " + (slotIdx + 1) + ": " + finalName);
                    }
                    audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
                    hideBars(getWindow());
                })
                .setNegativeButton("Cancel", (d, which) -> hideBars(getWindow()));

        if (existing != null) {
            b.setNeutralButton("Clear Slot", (d, which) -> {
                state.customCharSlots[slotIdx] = null;
                CharacterModel.clearCustomSlot(this, slotIdx);
                audio.playSfx(AudioPlaybackEngine.SFX_MISS, 0.55f);
                state.showToast("Cleared Slot " + (slotIdx + 1));
                hideBars(getWindow());
            });
        }
        android.app.AlertDialog dlg = b.create();
        dlg.setOnKeyListener((di, kc, ev) -> {
            if (ev != null && (state.padStore.isBoundPadDevice(ev.getDevice()) || PadConfigStore.isHardwarePadOrGamepadKey(ev))) {
                return interceptGlobalKeyEvent(ev);
            }
            return false;
        });
        dlg.setOnDismissListener(d -> { hideBars(getWindow()); reclaimPadFocus(); });
        dlg.show();
    }

    @Override
    public void onRandomizeChar() {
        int p = state.charEditPlayer;
        state.characters[p].randomize();
        CharacterModel.save(this, p, state.characters[p]);
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.65f);
        java.util.List<TrophyStore.Trophy> earned = state.trophyStore.recordStudioAction(state.characters[p].base, false, true);
        if (!earned.isEmpty()) state.showToast("★ TROPHY UNLOCKED: " + earned.get(0).title + "!");
    }

    @Override
    public void onSpinChar(float deltaRad) {
        state.charPreviewYaw += deltaRad;
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.4f);
    }

    @Override
    public void onCancelBuild() {
        buildToken.incrementAndGet();
        teardownExtractorWebView();
        state.buildError = null;
        ensureValidSongSelection();
        state.screen = GameState.SCREEN_SETUP_HUB;
        state.hubTab = state.savedSongsCache.isEmpty() ? GameState.HUB_YOUTUBE : GameState.HUB_SAVED;
        syncYoutubeOverlayVisibility();
        updateSingleScreenLayout();
        syncMenuBgm();
    }

    @Override
    public void onGoHome() {
        audio.stopSong();
        topView.setVideoActive(false);
        buildToken.incrementAndGet();
        teardownExtractorWebView();
        state.homeFocusIdx = 0;
        state.screen = GameState.SCREEN_HOME;
        syncYoutubeOverlayVisibility();
        updateSingleScreenLayout();
        syncMenuBgm();
    }

    @Override
    public void onTouchArrow(int playerIdx, int lane, boolean down) {
        if (state.screen != GameState.SCREEN_PLAYING) return;
        if (playerIdx < 0 || playerIdx > 1) return;
        if (down) {
            if (!state.paused) state.engines[playerIdx].onLaneDown(lane, state.songTimeSec, this);
        } else {
            state.engines[playerIdx].onLaneUp(lane);
        }
    }

    @Override
    public void onTogglePause() {
        if (state.screen != GameState.SCREEN_PLAYING) return;
        if (state.paused && state.pauseConfirmExit) {
            // Tapping Resume/Cancel while Quit Confirm is open just cancels the quit dialog safely!
            state.pauseConfirmExit = false;
            audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
            if (bottomView != null) bottomView.invalidate();
            return;
        }
        state.paused = !state.paused;
        state.pauseConfirmExit = false;
        startTapCount[0] = 0;
        startTapCount[1] = 0;
        lastPauseToggleMs = System.currentTimeMillis();
        if (state.paused) audio.pauseSong();
        else if (songAudioStarted) audio.resumeSong();
        audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.6f);
        updateSingleScreenLayout();
        if (bottomView != null) bottomView.invalidate();
    }

    @Override
    public void onRestartSong() {
        if (state.activeChartP1 != null) {
            state.pauseConfirmExit = false;
            audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.7f);
            startGameplayWithCharts(state.activeChartP1, state.activeChartP2);
        }
    }

    @Override
    public void onExitSong() {
        if (state.screen == GameState.SCREEN_PLAYING && !state.pauseConfirmExit) {
            // Require explicit confirmation before quitting an active song!
            if (!state.paused) {
                state.paused = true;
                audio.pauseSong();
                updateSingleScreenLayout();
            }
            state.pauseConfirmExit = true;
            lastPauseConfirmMs = System.currentTimeMillis();
            audio.playSfx(AudioPlaybackEngine.SFX_TICK, 0.65f);
            if (bottomView != null) bottomView.invalidate();
            return;
        }
        performExitSong();
    }

    private void performExitSong() {
        setSustainedGameplayMode(false);
        audio.stopSong();
        topView.setVideoActive(false);
        announcer.stop();
        state.paused = false;
        state.pauseConfirmExit = false;
        startTapCount[0] = 0;
        startTapCount[1] = 0;
        ensureValidSongSelection();
        state.screen = GameState.SCREEN_SETUP_HUB;
        state.hubTab = state.savedSongsCache.isEmpty() ? GameState.HUB_YOUTUBE : GameState.HUB_SAVED;
        syncYoutubeOverlayVisibility();
        updateSingleScreenLayout();
        syncMenuBgm();
    }

    @Override
    public void onSaveCurrentChartNow() {
        if (state.activeChartP1 == null) return;
        boolean ok = state.libraryStore.saveSongAndChart(state.activeChartP1);
        if (state.activeChartP2 != null && state.activeChartP2 != state.activeChartP1) {
            state.libraryStore.saveSongAndChart(state.activeChartP2);
        }
        state.refreshSavedSongs();
        audio.playSfx(AudioPlaybackEngine.SFX_CONFIRM, 0.75f);
        state.showToast(ok ? "Saved Song & Step Chart to Local Storage!" : "Could not save locally");
    }
}
