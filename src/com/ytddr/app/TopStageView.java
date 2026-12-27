package com.ytddr.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;

import java.util.List;

/**
 * Primary 16:9 Stage View (Retroid Pocket Duo Top 1920x1080 Screen AND HDMI TV Video-Out).
 *
 * Renders:
 *  - HOME: Electric Y2K rhythm stage with both 3D dancers, big marquee, pad status pills
 *  - PAD_CONFIG: Full-scale interactive L-TEK Next Level Gaming Mat diagram with calibration prompts
 *  - SETUP_HUB: Live 3D Dancer Showcase (close-up turntable on Character tab) + Song/Difficulty preview
 *  - BUILDING: Animated 3D warm-up dancers + DSP beat analysis progress visualizer
 *  - PLAYING: Full 16:9 TV-optimized 2-Player rhythm playfield (P1 lanes + Center 3D Dancing Stage + P2 lanes)
 *  - RESULTS: Giant Grade (F..A++/S) celebration, 3D victory dancers, High Score badges & breakdown
 */
public final class TopStageView extends View {

    public interface Actions {
        void onTopPlayClicked();
        void onTopConfigPadClicked(int playerIdx);
        void onSingleScreenTouchLane(int playerIdx, int lane, boolean down);
        void onTopPauseClicked();
        void onToggleSingleScreenTouchPad();
    }

    private final GameState state;
    private final Actions actions;
    private final ToonEngine3D toon3d = new ToonEngine3D();
    private final StylizedFaceAtlas[] stylizedAtlas = {new StylizedFaceAtlas(), new StylizedFaceAtlas()};
    private final LTekPadRenderer ltekRenderer = new LTekPadRenderer();

    public void release() {
        toon3d.release();
    }

    public Surface getVideoSurface() {
        return toon3d.getVideoSurface();
    }

    public void setVideoActive(boolean active) {
        toon3d.setVideoActive(active);
    }

    public boolean singleScreenMode = false;

    // Exposed safe screen rect where MainActivity mounts the muted YouTube Club Projector WebView behind TopStageView!
    public final RectF projectorSlot = new RectF();

    private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pSub = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGrain = new Paint();
    private final Paint pGlow = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final BitmapShader grainShader;
    private final Matrix grainMatrix = new Matrix();
    private final Bitmap glowCyanBmp;
    private final Bitmap glowPinkBmp;
    private LinearGradient cachedBackdropGrad;
    private LinearGradient cachedProgressGrad;
    private int cachedGradW = -1, cachedGradH = -1;
    private final Path arrowPath = new Path();
    private final Path beamPath = new Path();
    private final RectF tmp = new RectF();
    private final RectF stageVpRect = new RectF();
    private final RectF p1HighwayRect = new RectF();
    private final RectF p2HighwayRect = new RectF();
    private final RectF gaugeBgRect = new RectF();
    private final RectF bannerRect = new RectF();
    private int gameplayFrameCounter = 0;

    // Tappable rects on Top screen (useful for single-screen mode and direct top taps)
    private final RectF btnPlayTop = new RectF();
    private final RectF btnPad1Top = new RectF();
    private final RectF btnPad2Top = new RectF();
    private final RectF btnPauseTop = new RectF();
    private final RectF btnToggleTouchTop = new RectF();
    private final RectF[] singleTouchLanes = {new RectF(), new RectF(), new RectF(), new RectF()};
    private final int[] pointerLaneMap = new int[10];

    public TopStageView(Context ctx, GameState state, Actions actions) {
        super(ctx);
        this.state = state;
        this.actions = actions;
        pStroke.setStyle(Paint.Style.STROKE);
        ClubUiStyle.styleDisplayText(pText);
        ClubUiStyle.styleBodyText(pSub);
        for (int i = 0; i < pointerLaneMap.length; i++) pointerLaneMap[i] = -1;

        // Pre-bake lightweight 128x128 tileable 35mm cinema / TV film grain texture (zero per-frame GC!)
        Bitmap gb = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        int[] px = new int[128 * 128];
        int seed = 0x1337C0DE;
        for (int i = 0; i < px.length; i++) {
            seed = seed * 1664525 + 1013904223;
            int g = (seed >>> 24) & 0xFF;
            // Subtle crisp cinema luminance noise (tasteful 35mm grain without muddying characters!)
            int a = (g > 190 || g < 60) ? 16 : 6;
            px[i] = Color.argb(a, g, g, Math.min(255, g + 14));
        }
        gb.setPixels(px, 0, 128, 0, 0, 128, 128);
        grainShader = new BitmapShader(gb, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        pGrain.setShader(grainShader);

        // Pre-bake reusable radial club glow sprites (eliminates 6 native Skia RadialGradient allocations EVERY frame!)
        glowCyanBmp = makeRadialGlowBitmap(0xFF00F0FF);
        glowPinkBmp = makeRadialGlowBitmap(0xFFFF2A85);
    }

    private static Bitmap makeRadialGlowBitmap(int rgbColor) {
        Bitmap b = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(64f, 64f, 64f,
                (rgbColor & 0x00FFFFFF) | 0xFF000000,
                (rgbColor & 0x00FFFFFF), Shader.TileMode.CLAMP));
        cv.drawCircle(64f, 64f, 64f, p);
        return b;
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        // TV safe overscan inset if TV Optimized Mode is enabled
        float padX = state.tvOptimizedMode ? w * 0.028f : 0f;
        float padY = state.tvOptimizedMode ? h * 0.025f : 0f;

        drawArcadeBackdrop(c, w, h);

        c.save();
        if (padX > 0 || padY > 0) {
            c.translate(padX, padY);
            float sx = (w - padX * 2f) / w;
            float sy = (h - padY * 2f) / h;
            c.scale(sx, sy);
        }

        switch (state.screen) {
            case GameState.SCREEN_HOME:
            case GameState.SCREEN_SOUND_SETTINGS:
                drawHomeStage(c, w, h);
                break;
            case GameState.SCREEN_PAD_CONFIG:
                drawPadConfigStage(c, w, h);
                break;
            case GameState.SCREEN_SETUP_HUB:
                drawSetupPreviewStage(c, w, h);
                break;
            case GameState.SCREEN_BUILDING:
                drawBuildingStage(c, w, h);
                break;
            case GameState.SCREEN_PLAYING:
                drawGameplayStage(c, w, h);
                break;
            case GameState.SCREEN_RESULTS:
                drawResultsStage(c, w, h);
                break;
        }

        // Subtle 35mm cinema / TV film grain + scanline club camera post-filter!
        drawFilmGrainAndScanlines(c, w, h);

        // Floating toast notification banner
        if (state.toastTimer > 0f && state.toastMessage != null && !state.toastMessage.isEmpty()) {
            drawToast(c, w, h, state.toastMessage, Math.min(1f, state.toastTimer));
        }

        c.restore();
    }

    private void drawArcadeBackdrop(Canvas c, int w, int h) {
        float beat = state.engines[0].danceState.beatPhase;
        float pulse = (float) Math.pow(1.0 - (beat - Math.floor(beat)), 2.5);
        float tSec = state.globalTimeSec;

        if (w != cachedGradW || h != cachedGradH || cachedBackdropGrad == null) {
            cachedGradW = w;
            cachedGradH = h;
            cachedBackdropGrad = new LinearGradient(0, 0, 0, h,
                    0xFF06040D, 0xFF150726, Shader.TileMode.CLAMP);
            cachedProgressGrad = new LinearGradient(0, 0, w, 0,
                    0xFF22D3EE, 0xFFF43F5E, Shader.TileMode.CLAMP);
        }

        // Deep underground nightclub velvet obsidian -> ultraviolet midnight gradient (zero per-frame alloc!)
        pFill.setColor(0xFFFFFFFF);
        pFill.setShader(cachedBackdropGrad);
        c.drawRect(0, 0, w, h, pFill);
        pFill.setShader(null);

        // Dual beat-reactive club ambient haze using pre-baked radial sprites (zero Skia shader allocs!)
        int a1 = (int) ((0.12f + 0.14f * pulse) * 255);
        pGlow.setAlpha(a1);
        float rad = w * 0.48f;
        tmp.set(w * 0.18f - rad, h * 0.10f - rad, w * 0.18f + rad, h * 0.10f + rad);
        c.drawBitmap(glowCyanBmp, null, tmp, pGlow);
        tmp.set(w * 0.82f - rad, h * 0.10f - rad, w * 0.82f + rad, h * 0.10f + rad);
        c.drawBitmap(glowPinkBmp, null, tmp, pGlow);

        // Sweeping club laser beams radiating from ceiling trusses (reusing single Path!)
        int laserA = (int) ((0.06f + 0.06f * pulse) * 255);
        for (int i = 0; i < 3; i++) {
            float sweep = (float) Math.sin(tSec * (0.45f + i * 0.18f) + i * 1.9f);
            beamPath.rewind();
            beamPath.moveTo(w * 0.12f, 0f);
            float bx = w * (0.28f + i * 0.18f + sweep * 0.12f);
            beamPath.lineTo(bx - w * 0.045f, h * 0.72f);
            beamPath.lineTo(bx + w * 0.045f, h * 0.72f);
            beamPath.close();
            pFill.setColor((laserA << 24) | 0x0000F0FF);
            c.drawPath(beamPath, pFill);

            beamPath.rewind();
            beamPath.moveTo(w * 0.88f, 0f);
            float rx = w * (0.72f - i * 0.18f - sweep * 0.12f);
            beamPath.lineTo(rx - w * 0.045f, h * 0.72f);
            beamPath.lineTo(rx + w * 0.045f, h * 0.72f);
            beamPath.close();
            pFill.setColor((laserA << 24) | 0x00FF2A85);
            c.drawPath(beamPath, pFill);
        }

        // Sleek club horizon glow line + dark reflective dance-floor perspective grid
        float horizonY = h * 0.68f;
        pStroke.setColor(0x36FF2A85);
        pStroke.setStrokeWidth(2.0f);
        c.drawLine(0, horizonY, w, horizonY, pStroke);

        pStroke.setColor(0x2000F0FF);
        pStroke.setStrokeWidth(1.3f);
        float scroll = (tSec * 0.65f) % 1f;
        for (int i = 0; i < 8; i++) {
            float t = (i + scroll) / 8f;
            float y = horizonY + t * t * (h - horizonY);
            c.drawLine(0, y, w, y, pStroke);
        }
        for (int i = -6; i <= 6; i++) {
            float bx = w * 0.5f + i * w * 0.14f;
            c.drawLine(w * 0.5f + i * w * 0.03f, horizonY, bx, h, pStroke);
        }

        // Drifting volumetric nightclub floor fog catching cyan & magenta lights!
        drawClubFog(c, w, h, tSec, pulse);
    }

    /** Softly drifting volumetric nightclub stage fog wisps illuminated by beat lasers (zero allocs)! */
    private void drawClubFog(Canvas c, int w, int h, float tSec, float pulse) {
        int baseA = (int) ((0.08f + 0.06f * pulse) * 255);
        pGlow.setAlpha(baseA);
        for (int i = 0; i < 4; i++) {
            float drift = (float) Math.sin(tSec * (0.22f + i * 0.07f) + i * 1.8f);
            float fx = w * (0.20f + i * 0.20f + drift * 0.10f);
            float fy = h * (0.78f + (i % 2) * 0.08f);
            float rad = w * (0.24f + (i % 2) * 0.06f);
            tmp.set(fx - rad, fy - rad, fx + rad, fy + rad);
            c.drawBitmap((i % 2 == 0) ? glowCyanBmp : glowPinkBmp, null, tmp, pGlow);
        }
    }

    /** Tactile 35mm cinema / retro TV grain + ultra-subtle scanlines & club vignette post-filter! */
    private void drawFilmGrainAndScanlines(Canvas c, int w, int h) {
        // Jitter tile offset each frame for authentic living film grain!
        int frame = (int) (state.globalTimeSec * 30f);
        grainMatrix.setTranslate((frame * 47) % 128, (frame * 83) % 128);
        grainShader.setLocalMatrix(grainMatrix);
        c.drawRect(0, 0, w, h, pGrain);

        // Subtle CRT/TV scanline texture on stage camera
        pStroke.setColor(0x10000000);
        pStroke.setStrokeWidth(1.2f);
        for (float y = 2f; y < h; y += 5f) {
            c.drawLine(0, y, w, y, pStroke);
        }

        // Subtle dark cinema edge vignette framing the whole stage!
        pFill.setColor(0xFFFFFFFF);
        pFill.setShader(new RadialGradient(w * 0.5f, h * 0.5f, Math.max(w, h) * 0.68f,
                0x00000000, 0x4804020B, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, pFill);
        pFill.setShader(null);
    }

    // ---- 1. HOME SCREEN (DuckStep Duo Club Marquee + Live Dancers + Press Start Prompt) ----

    private void drawHomeStage(Canvas c, int w, int h) {
        // Full 3D Underground Neon Nightclub on Home: DJ Booth, Speakers, Bar, Living 34-Person Crowd + P1 & P2!
        RectF vp = new RectF(0f, h * 0.14f, w, h * 0.96f);
        float beat = state.engines[0].danceState.beatPhase;
        float pulse = (float) Math.pow(1.0 - (beat - Math.floor(beat)), 2.2);
        float camOrbit = (float) Math.sin(state.globalTimeSec * 0.42f) * 1.15f;
        float camY = 1.38f + (float) Math.sin(state.globalTimeSec * 0.28f) * 0.16f;

        state.engines[0].danceState.yawRad = 0.22f;
        state.engines[1].danceState.yawRad = -0.22f;
        toon3d.beginFrame(vp, camOrbit, camY, 4.45f, 0f, 1.02f, -0.35f, 40f, -camOrbit * 1.8f, pulse);
        NightclubSceneBuilder.syncWithPlayers(state.characters[0], state.characters[1]);
        NightclubSceneBuilder.emitFullNightclub(toon3d, state.globalTimeSec, beat, true, true);
        StylizedDancerBuilder.emitCosmicStageFloor(toon3d, 0f, beat, state.livePadPressed[0], state.livePadPressed[1], true);
        StylizedDancerBuilder.emitCosmicDanceAura(toon3d, 0f, 0f, 0f, 1.22f, state.globalTimeSec, beat);
        StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState, -0.90f, 0f, 0f, 0.98f);
        StylizedDancerBuilder.emitCharacter(toon3d, 1, state.characters[1], state.engines[1].danceState,  0.90f, 0f, 0f, 0.98f);
        toon3d.renderToCanvas(c, vp,
                stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion(),
                stylizedAtlas[1].getBitmap(state.characters[1]), stylizedAtlas[1].getVersion());

        // Handcrafted Geometric Club Marquee Logo ("DUCKSTEP DUO") at Top Center!
        drawClubLogo(c, w * 0.5f, h * 0.042f, Math.min(w * 0.43f, 760f), h * 0.168f, pulse);

        // Sleek Smoked-Glass P1 & P2 Corner Cards (highlights when focused via dance pad!)
        boolean bothConfigured = state.padStore.players[0].configured && state.padStore.players[1].configured;
        int effFocus = bothConfigured ? 0 : state.homeFocusIdx;
        float cardW = w * 0.255f, cardH = h * 0.132f;
        btnPad1Top.set(w * 0.028f, h * 0.042f, w * 0.028f + cardW, h * 0.042f + cardH);
        btnPad2Top.set(w * 0.972f - cardW, h * 0.042f, w * 0.972f, h * 0.042f + cardH);
        drawHomePlayerCard(c, btnPad1Top, "PLAYER 1", state.characters[0].name,
                state.padStore.getStatusSummary(0), 0xFF00F0FF, effFocus == 1);
        drawHomePlayerCard(c, btnPad2Top, "PLAYER 2", state.characters[1].name,
                state.padStore.getStatusSummary(1), 0xFFFF2A85, effFocus == 2);

        // NO top PLAY button — authentic club/arcade pulsing PRESS START banner showing actual P1/P2 mapping!
        // When both P1 & P2 pads already have saved configs, ALWAYS keep the Home prompt on P1/P2 PRESS START TO PLAY!
        String s1 = state.padStore.getStartButtonLabel(0);
        String s2 = state.padStore.getStartButtonLabel(1);
        String startPrompt;
        if (effFocus == 1) {
            startPrompt = "PRESS  [ " + s1 + " ]  TO CONFIGURE P1 PAD";
        } else if (effFocus == 2) {
            startPrompt = "PRESS  [ " + s2 + " ]  TO CONFIGURE P2 PAD";
        } else if (s1.equals(s2)) {
            startPrompt = "PRESS  [ " + s1 + " ]  ON P1 OR P2 TO PLAY";
        } else {
            startPrompt = "PRESS  [ " + s1 + " ] (P1)  OR  [ " + s2 + " ] (P2)  TO PLAY";
        }

        float pillW = Math.min(w * 0.72f, 940f);
        float pillH = h * 0.074f;
        RectF promptR = new RectF(w * 0.5f - pillW * 0.5f, h * 0.845f, w * 0.5f + pillW * 0.5f, h * 0.845f + pillH);
        int borderCol = (effFocus == 1) ? 0xFF00F0FF : (effFocus == 2 ? 0xFFFF2A85 : 0xFFFFD166);
        int glowA = (int) ((0.65f + 0.35f * pulse) * 255);
        ClubUiStyle.drawClubPanel(c, promptR, 14f, 0xE6140D2C, 0xE6080514,
                (glowA << 24) | (borderCol & 0x00FFFFFF), 2.8f + pulse * 1.4f, pFill, pStroke);

        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.032f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(startPrompt, promptR.centerX(), promptR.centerY() + h * 0.011f, pText);

        // Subtle dance-pad & mode footer strip
        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(h * 0.022f);
        pSub.setColor(0xFFA5B4FC);
        String hint = (bothConfigured
                ? "PAD:  [START] PLAY  •  ▲/▼ "
                : "PAD:  ◀ P1 CONFIG  •  ▶ P2 CONFIG  •  ▲/▼ ")
                + (state.twoPlayerMode ? "2P LOCAL" : "1P SOLO")
                + (state.tvOptimizedMode ? "  •  TV MODE" : "")
                + "  •  TAP DECK TO CONFIG PADS";
        c.drawText(hint, w * 0.5f, h * 0.962f, pSub);
    }

    /** Handcrafted geometric nightclub marquee logo for "DUCKSTEP DUO" (crisp vector typography + VU bars). */
    private void drawClubLogo(Canvas c, float cx, float topY, float logoW, float logoH, float pulse) {
        float left = cx - logoW * 0.5f;
        float right = cx + logoW * 0.5f;
        float bot = topY + logoH;
        float skew = logoH * 0.14f;

        // Angled smoked-obsidian club marquee plate
        Path plate = new Path();
        plate.moveTo(left + skew, topY);
        plate.lineTo(right, topY);
        plate.lineTo(right - skew, bot);
        plate.lineTo(left, bot);
        plate.close();
        pFill.setShader(new LinearGradient(left, topY, right, bot,
                0xE60B091A, 0xE61A0A2A, Shader.TileMode.CLAMP));
        c.drawPath(plate, pFill);
        pFill.setShader(null);

        // Dual neon laser border (cyan left edge -> magenta right edge)
        pStroke.setShader(new LinearGradient(left, topY, right, bot,
                0xFF00F0FF, 0xFFFF2A85, Shader.TileMode.CLAMP));
        pStroke.setStrokeWidth(2.6f);
        c.drawPath(plate, pStroke);
        pStroke.setShader(null);

        // Flanking animated club VU equalizer bars cleanly inset inside the angled corners
        int bars = 4;
        float eqW = 5f, eqGap = 4f;
        for (int i = 0; i < bars; i++) {
            float lv = 0.25f + 0.75f * (float) Math.abs(Math.sin(state.globalTimeSec * 5.2f + i * 1.1f)) * (0.55f + 0.45f * pulse);
            float bh = logoH * 0.36f * lv;
            float baseY = topY + logoH * 0.68f;
            float lx = left + skew * 0.85f + 10f + i * (eqW + eqGap);
            pFill.setColor(0xCC00F0FF);
            c.drawRect(lx, baseY - bh, lx + eqW, baseY, pFill);
            float rx = right - skew * 0.85f - 10f - (i + 1) * eqW - i * eqGap;
            pFill.setColor(0xCCFF2A85);
            c.drawRect(rx, baseY - bh, rx + eqW, baseY, pFill);
        }

        // Bold geometric split wordmark: "DUCK" (crisp white) + "STEP" (electric club magenta) + "DUO" badge
        float titleSize = logoH * 0.38f;
        pText.setTextSize(titleSize);
        pText.setTextAlign(Paint.Align.LEFT);
        float wDuck = pText.measureText("DUCK");
        float wStep = pText.measureText("STEP");
        float duoW = titleSize * 1.48f;
        float totalW = wDuck + wStep + duoW + 14f;
        float maxInnerW = logoW - skew * 2f - 108f;
        if (totalW > maxInnerW && maxInnerW > 80f) {
            float sc = maxInnerW / totalW;
            titleSize *= sc;
            pText.setTextSize(titleSize);
            wDuck = pText.measureText("DUCK");
            wStep = pText.measureText("STEP");
            duoW = titleSize * 1.48f;
            totalW = wDuck + wStep + duoW + 14f;
        }
        float startX = cx - totalW * 0.5f;
        float textY = topY + logoH * 0.56f;

        // Subtle club glow behind "STEP"
        pText.setColor(0x55FF2A85);
        c.drawText("STEP", startX + wDuck + 2f, textY + 2f, pText);
        pText.setColor(0xFFFFFFFF);
        c.drawText("DUCK", startX, textY, pText);
        pText.setColor(0xFFFF2A85);
        c.drawText("STEP", startX + wDuck, textY, pText);

        // Crisp "DUO" cyan pill tag
        RectF duoR = new RectF(startX + wDuck + wStep + 10f, textY - titleSize * 0.76f,
                startX + totalW, textY + titleSize * 0.08f);
        pFill.setColor(0xFF00F0FF);
        c.drawRoundRect(duoR, 8, 8, pFill);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(titleSize * 0.56f);
        pText.setColor(0xFF070512);
        c.drawText("DUO", duoR.centerX(), duoR.centerY() + titleSize * 0.20f, pText);

        // Minimal wide-tracked club tagline cleanly tucked inside marquee plate
        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(logoH * 0.135f);
        pSub.setColor(0xFFC4B5FD);
        c.drawText("CLUB RHYTHM ARENA   •   USB DANCE PADS  +  YOUTUBE", cx, bot - logoH * 0.14f, pSub);
    }

    private void drawHomePlayerCard(Canvas c, RectF r, String tag, String charName, String padInfo, int accent, boolean focused) {
        ClubUiStyle.drawClubPanel(c, r, 15f,
                focused ? 0xEE221644 : 0xD8120D26, 0xD8080614,
                focused ? 0xFFFFD166 : accent, focused ? 3.5f : 2.2f, pFill, pStroke);
        // Sleek top laser accent bar
        pFill.setColor(accent);
        c.drawRect(r.left + 16, r.top, r.right - 14, r.top + 4f, pFill);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(r.height() * 0.24f);
        pText.setColor(accent);
        c.drawText(tag + "  •  " + charName, r.left + 18, r.top + r.height() * 0.42f, pText);

        pSub.setTextAlign(Paint.Align.LEFT);
        pSub.setTextSize(r.height() * 0.19f);
        pSub.setColor(0xFFE2E8F0);
        c.drawText(ellipsize(padInfo, 26), r.left + 18, r.top + r.height() * 0.76f, pSub);
    }

    // ---- 2. L-TEK NEXT LEVEL DANCE PAD CONFIGURATOR STAGE ----

    private void drawPadConfigStage(Canvas c, int w, int h) {
        int pIdx = state.configPlayerIdx;
        int accent = (pIdx == 0) ? 0xFF22D3EE : 0xFFF43F5E;
        PadConfigStore.PlayerPadConfig cfg = state.padStore.players[pIdx];

        // Header banner
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.056f);
        pText.setColor(accent);
        c.drawText("CONFIGURE PLAYER " + (pIdx + 1) + "  •  L-TEK NEXT LEVEL PAD", w * 0.5f, h * 0.09f, pText);

        String prompt;
        if (state.configStep < PadConfigStore.ACTION_COUNT) {
            prompt = "STEP ON OR PRESS:  " + PadConfigStore.ACTION_NAMES[state.configStep]
                    + (state.configStep >= 4 ? "  (OPTIONAL - TAP SKIP BELOW)" : "");
        } else {
            prompt = "ALL PANELS MAPPED!  STEP ON YOUR PAD TO TEST LIVE";
        }
        pText.setTextSize(h * 0.035f);
        pText.setColor(0xFFFDE047);
        c.drawText(prompt, w * 0.5f, h * 0.155f, pText);

        // Large centered L-TEK Next Level Gaming Mat visual diagram!
        RectF padArea = new RectF(w * 0.18f, h * 0.19f, w * 0.82f, h * 0.94f);
        int activeAction = (state.configStep < PadConfigStore.ACTION_COUNT) ? state.configStep : -1;
        ltekRenderer.draw(c, padArea, activeAction, state.livePadPressed[pIdx], cfg, pIdx, state.globalTimeSec);

        // Side callout card: detected hardware info & L-TEK profile tip
        RectF info = new RectF(w * 0.025f, h * 0.24f, w * 0.27f, h * 0.78f);
        pFill.setColor(0xCC11182F);
        c.drawRoundRect(info, 14, 14, pFill);
        pStroke.setColor(0x66475569);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(info, 14, 14, pStroke);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.028f);
        pText.setColor(accent);
        c.drawText("CONNECTED DEVICE", info.left + 16, info.top + 38, pText);

        pSub.setTextAlign(Paint.Align.LEFT);
        pSub.setTextSize(h * 0.024f);
        pSub.setColor(0xFFFFFFFF);
        c.drawText(ellipsize(cfg.deviceName, 22), info.left + 16, info.top + 74, pSub);

        pSub.setColor(0xFF94A3B8);
        c.drawText("Supports all L-TEK", info.left + 16, info.top + 125, pSub);
        c.drawText("Next Level profiles:", info.left + 16, info.top + 155, pSub);
        c.drawText("• White (Pad Mode)", info.left + 16, info.top + 190, pSub);
        c.drawText("• Orange/Red (Keys)", info.left + 16, info.top + 220, pSub);
        c.drawText("• Any USB Gamepad", info.left + 16, info.top + 250, pSub);
        c.drawText("• Axes & Buttons", info.left + 16, info.top + 280, pSub);

        // Right-side binding summary card
        RectF rightCard = new RectF(w * 0.73f, h * 0.24f, w * 0.975f, h * 0.78f);
        pFill.setColor(0xCC11182F);
        c.drawRoundRect(rightCard, 14, 14, pFill);
        c.drawRoundRect(rightCard, 14, 14, pStroke);

        pText.setTextSize(h * 0.028f);
        pText.setColor(0xFFFDE047);
        c.drawText("P" + (pIdx + 1) + " MAPPINGS", rightCard.left + 16, rightCard.top + 38, pText);
        float rowY = rightCard.top + 82;
        for (int a = 0; a < PadConfigStore.ACTION_COUNT; a++) {
            boolean cur = (a == state.configStep);
            pText.setTextSize(h * 0.024f);
            pText.setColor(cur ? 0xFFFDE047 : 0xFFCBD5E1);
            String shortA = a < 4 ? PadConfigStore.ACTION_NAMES[a] : (a == 4 ? "START" : "BACK");
            c.drawText(shortA, rightCard.left + 16, rowY, pText);

            pSub.setTextAlign(Paint.Align.RIGHT);
            pSub.setTextSize(h * 0.022f);
            pSub.setColor(cfg.bindings[a].isBound() ? 0xFF4ADE80 : 0xFF64748B);
            c.drawText(ellipsize(cfg.bindings[a].label, 14), rightCard.right - 14, rowY, pSub);
            pSub.setTextAlign(Paint.Align.LEFT);
            rowY += (rightCard.height() - 95) / 6f;
        }
    }

    // ---- 3. SETUP HUB PREVIEW STAGE (Live 3D Character Studio + Song Info!) ----

    private void drawSetupPreviewStage(Canvas c, int w, int h) {
        NightclubSceneBuilder.crowdStageActive = false;
        NightclubSceneBuilder.activeCrowdInteractorIdx = -1;
        float beat = state.engines[0].danceState.beatPhase;
        float pulse = (float) Math.pow(1.0 - (beat - Math.floor(beat)), 2.2);

        if (state.hubTab == GameState.HUB_TROPHIES) {
            drawTrophyShowcaseStage(c, w, h);
            return;
        }

        if (state.hubTab == GameState.HUB_CHARACTER) {
            // Dedicated 3D Cel-Shaded Character Studio Turntable Showcase (ALL 9 Bases + 45+ Unlockables!)
            int editP = state.charEditPlayer;
            int accent = (editP == 0) ? 0xFF22D3EE : 0xFFF43F5E;
            CharacterModel editModel = state.characters[editP];

            RectF vp = new RectF(w * 0.04f, h * 0.05f, w * 0.62f, h * 0.97f);
            state.engines[editP].danceState.yawRad = state.charPreviewYaw + (float) Math.sin(state.globalTimeSec * 0.6f) * 0.16f;
            toon3d.beginFrame(vp, 0f, 1.18f, 3.40f, 0f, 0.96f, 0f, 36f, 0f, pulse);
            int prevSp = state.engines[editP].danceState.seq.getActiveSpecialMoveId();
            boolean prevCrowdSp = (prevSp == DanceChoreography.SPECIAL_FOOTBALL_TACKLE
                    || prevSp == DanceChoreography.SPECIAL_SNOWMAN_CARROT
                    || prevSp == DanceChoreography.SPECIAL_CORGI_BELLYRUB
                    || prevSp == DanceChoreography.SPECIAL_GINGY_BITE
                    || prevSp == DanceChoreography.SPECIAL_TIMOTHY_SPRAY
                    || prevSp == DanceChoreography.SPECIAL_ASTRO_ZEROG
                    || (prevSp >= DanceChoreography.SPECIAL_CROWD_SPINKICK && prevSp <= DanceChoreography.SPECIAL_CROWD_DANCEOFF));
            NightclubSceneBuilder.crowdStageActive = prevCrowdSp;
            if (prevCrowdSp) {
                NightclubSceneBuilder.syncWithPlayers(editModel, null);
                NightclubSceneBuilder.ensureAtlasesBuilt(toon3d);
            }
            StylizedDancerBuilder.emitCosmicStageFloor(toon3d, 0f, beat, null, null, false);
            StylizedDancerBuilder.emitCosmicDanceAura(toon3d, 0f, 0f, 0f, 1.02f, state.globalTimeSec, beat);
            StylizedDancerBuilder.emitCharacter(toon3d, 0, editModel, state.engines[editP].danceState, 0f, 0f, 0f, 1.02f);
            toon3d.renderToCanvas(c, vp, stylizedAtlas[0].getBitmap(editModel), stylizedAtlas[0].getVersion());

            // Right-side Dancer Spec Sheet + Trophy Unlock Indicators (Chamfered Club Arcade Frame!)
            RectF card = new RectF(w * 0.64f, h * 0.08f, w * 0.96f, h * 0.92f);
            ClubUiStyle.drawClubPanel(c, card, 20f, 0xE2151232, 0xE20A0818, accent, 3f, pFill, pStroke);

            CharacterModel cm = state.characters[editP];
            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(h * 0.036f);
            pText.setColor(accent);
            c.drawText("P" + (editP + 1) + " DANCER STUDIO", card.left + 22, card.top + 46, pText);

            pText.setTextSize(h * 0.026f);
            pText.setColor(0xFFFFFFFF);
            c.drawText(cm.name + "  (" + CharacterModel.BASE_NAMES[cm.base] + ")", card.left + 22, card.top + 82, pText);

            pSub.setTextAlign(Paint.Align.RIGHT);
            pSub.setTextSize(h * 0.022f);
            pSub.setColor(0xFFFACC15);
            c.drawText("★ " + state.trophyStore.getUnlockedCount() + "/" + state.trophyStore.getTotalCount(),
                    card.right - 20, card.top + 44, pSub);

            float y = card.top + 130;
            float step = (card.height() - 155) / CharacterModel.SLOT_COUNT;
            for (int s = 0; s < CharacterModel.SLOT_COUNT; s++) {
                boolean sel = (s == state.charEditSlot);
                int req = state.trophyStore.getRequiredTrophies(s, cm.getSlotValue(s));
                boolean locked = req > state.trophyStore.getUnlockedCount();
                if (sel) {
                    pFill.setColor(locked ? 0x33F43F5E : 0x3322D3EE);
                    tmp.set(card.left + 12, y - step * 0.68f, card.right - 12, y + step * 0.24f);
                    c.drawRoundRect(tmp, 8, 8, pFill);
                }
                pSub.setTextAlign(Paint.Align.LEFT);
                pSub.setTextSize(h * 0.022f);
                pSub.setColor(sel ? 0xFFFDE047 : 0xFF94A3B8);
                c.drawText(CharacterModel.SLOT_LABELS[s], card.left + 22, y, pSub);

                pText.setTextAlign(Paint.Align.RIGHT);
                pText.setTextSize(h * 0.023f);
                pText.setColor(locked ? 0xFFFB7185 : (sel ? 0xFFFFFFFF : 0xFFE2E8F0));
                String valTxt = (locked ? ("LOCK(" + req + "★) ") : "") + cm.getSlotValueName(s);
                c.drawText(ellipsize(valTxt, 24), card.right - 20, y, pText);
                y += step;
            }
            return;
        }

        // Standard Setup Preview: Both 3D cel-shaded dancers on right + Selected Song & Difficulty Card on left!
        RectF vp = new RectF(w * 0.42f, h * 0.14f, w * 0.98f, h * 0.96f);
        state.engines[0].danceState.yawRad = 0.20f;
        state.engines[1].danceState.yawRad = -0.20f;
        toon3d.beginFrame(vp, 0f, 1.32f, state.twoPlayerMode ? 4.55f : 3.65f, 0f, 0.98f, 0f, 38f, 0f, pulse);
        StylizedDancerBuilder.emitCosmicStageFloor(toon3d, 0f, beat, null, null, state.twoPlayerMode);
        StylizedDancerBuilder.emitCosmicDanceAura(toon3d, 0f, 0f, 0f, state.twoPlayerMode ? 1.15f : 1.0f, state.globalTimeSec, beat);
        if (state.twoPlayerMode) {
            StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState, -0.92f, 0f, 0f, 0.98f);
            StylizedDancerBuilder.emitCharacter(toon3d, 1, state.characters[1], state.engines[1].danceState,  0.92f, 0f, 0f, 0.98f);
            toon3d.renderToCanvas(c, vp,
                    stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion(),
                    stylizedAtlas[1].getBitmap(state.characters[1]), stylizedAtlas[1].getVersion());
        } else {
            StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState, 0f, 0f, 0f, 1.04f);
            toon3d.renderToCanvas(c, vp, stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion());
        }

        // Song + Difficulty + High Score Preview Card (Left side)
        RectF card = new RectF(w * 0.03f, h * 0.08f, w * 0.44f, h * 0.92f);
        ClubUiStyle.drawClubPanel(c, card, 20f, 0xE214102E, 0xE2090718, 0xFF38BDF8, 3f, pFill, pStroke);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.030f);
        pText.setColor(0xFF38BDF8);
        String srcLabel = !state.selectedSavedSongId.isEmpty() ? "SAVED LOCAL TRACK"
                : (!state.selectedVideoId.isEmpty() ? "YOUTUBE TRACK READY" : "BUILT-IN ARCADE SYNTH");
        c.drawText(srcLabel, card.left + 24, card.top + 48, pText);

        pText.setTextSize(h * 0.044f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(ellipsize(state.getCurrentSongDisplayName(), 24), card.left + 24, card.top + 106, pText);

        pSub.setTextAlign(Paint.Align.LEFT);
        pSub.setTextSize(h * 0.028f);
        pSub.setColor(0xFFCBD5E1);
        c.drawText(ellipsize(state.selectedArtist, 32), card.left + 24, card.top + 148, pSub);

        // Difficulty Meter 1..10
        int d1 = state.p1Difficulty;
        int dCol = StepChart.difficultyColor(d1);
        pText.setTextSize(h * 0.032f);
        pText.setColor(dCol);
        String diffHeader = state.linkDifficulties || !state.twoPlayerMode
                ? ("DIFFICULTY  " + d1 + " / 10  •  " + StepChart.difficultyLabel(d1))
                : ("P1: LV." + d1 + "  |  P2: LV." + state.p2Difficulty);
        c.drawText(diffHeader, card.left + 24, card.top + 220, pText);

        float barW = (card.width() - 48f - 9 * 6f) / 10f;
        for (int i = 1; i <= 10; i++) {
            float bx = card.left + 24 + (i - 1) * (barW + 6f);
            tmp.set(bx, card.top + 238, bx + barW, card.top + 278);
            pFill.setColor(i <= d1 ? StepChart.difficultyColor(i) : 0xFF1E293B);
            c.drawRoundRect(tmp, 6, 6, pFill);
        }

        // High Score lookup for currently selected song
        String lookupId = !state.selectedSavedSongId.isEmpty() ? state.selectedSavedSongId
                : (!state.selectedVideoId.isEmpty() ? "yt_" + state.selectedVideoId : "");
        SongLibraryStore.HighScoreEntry hs = lookupId.isEmpty() ? null : state.libraryStore.getHighScore(lookupId, d1);

        RectF hsBox = new RectF(card.left + 22, card.top + 315, card.right - 22, card.top + 455);
        pFill.setColor(0xFF141D38);
        c.drawRoundRect(hsBox, 14, 14, pFill);
        pStroke.setColor(0x55FACC15);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(hsBox, 14, 14, pStroke);

        pText.setTextSize(h * 0.026f);
        pText.setColor(0xFFFACC15);
        c.drawText("HIGH SCORE (LV." + d1 + ")", hsBox.left + 16, hsBox.top + 36, pText);
        if (hs != null) {
            pText.setTextSize(h * 0.044f);
            pText.setColor(0xFFFFFFFF);
            c.drawText(String.format("%,d", hs.score), hsBox.left + 16, hsBox.top + 92, pText);

            pSub.setTextSize(h * 0.024f);
            pSub.setColor(0xFF94A3B8);
            c.drawText(String.format("%.1f%%  •  Max Combo %d", hs.accuracyPct, hs.maxCombo),
                    hsBox.left + 16, hsBox.top + 126, pSub);

            pText.setTextAlign(Paint.Align.RIGHT);
            pText.setTextSize(h * 0.072f);
            pText.setColor(RhythmPlayerEngine.gradeColor(hs.grade));
            c.drawText(hs.grade, hsBox.right - 20, hsBox.top + 104, pText);
            pText.setTextAlign(Paint.Align.LEFT);
        } else {
            pSub.setTextSize(h * 0.028f);
            pSub.setColor(0xFF64748B);
            c.drawText("No record yet — set the first score!", hsBox.left + 16, hsBox.top + 92, pSub);
        }

        // Live Arrow Lane Orientation, Zoom & Glyph Preview Box!
        RectF laneBox = new RectF(card.left + 22, hsBox.bottom + 16, card.right - 22, card.bottom - 82);
        if (laneBox.height() >= 96f) {
            pFill.setColor(0xFF101730);
            c.drawRoundRect(laneBox, 14, 14, pFill);
            pStroke.setColor(0x5522D3EE);
            pStroke.setStrokeWidth(2f);
            c.drawRoundRect(laneBox, 14, 14, pStroke);

            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(h * 0.022f);
            pText.setColor(0xFF38BDF8);
            c.drawText("LANE: " + GameState.LANE_ORIENT_NAMES[state.laneOrientation]
                    + "   •   ZOOM: " + state.getLaneZoomLabel(),
                    laneBox.left + 16, laneBox.top + 32, pText);

            pSub.setTextAlign(Paint.Align.LEFT);
            pSub.setTextSize(h * 0.020f);
            pSub.setColor(0xFFFDE047);
            c.drawText("GLYPH: " + GameState.ARROW_GLYPH_NAMES[state.arrowGlyphStyle],
                    laneBox.left + 16, laneBox.top + 60, pSub);

            // Live 4-arrow glyph preview (Quarter/8th/16th/Hold colors!)
            float arrowY = laneBox.bottom - Math.min(48f, (laneBox.height() - 62f) * 0.5f);
            float arrowSz = Math.min(64f, (laneBox.height() - 68f) * 0.88f) * (0.68f + 0.32f * state.getLaneZoom());
            arrowSz = Math.max(30f, Math.min(72f, arrowSz));
            int[] sampleCols = {0xFFF43F5E, 0xFF38BDF8, 0xFFFACC15, 0xFF34D399};
            float span = laneBox.width() * 0.72f;
            float startX = laneBox.centerX() - span * 0.5f;
            for (int l = 0; l < 4; l++) {
                drawArcadeArrow(c, startX + (l + 0.5f) * (span / 4f), arrowY, arrowSz, l, sampleCols[l], 0xFFFFFFFF, 2.6f);
            }
        }

        // Active mode flags + Dance-Pad control hint
        pSub.setTextSize(h * 0.023f);
        pSub.setColor(0xFFBAE6FD);
        c.drawText("Mode: " + (state.twoPlayerMode ? "2-Player Local" : "1-Player Solo")
                + "   •   " + (state.partyNoFail ? "Party No-Fail" : "Arcade Fail")
                + "   •   Sync: " + (state.audioOffsetMs >= 0 ? "+" : "") + state.audioOffsetMs + "ms",
                card.left + 24, card.bottom - 52, pSub);

        String padTip;
        if (state.hubTab == GameState.HUB_DIFFICULTY) padTip = "PAD:  ◀/▶ DIFFICULTY  •  ▲/▼ TAB  •  [START] PLAY";
        else if (state.hubTab == GameState.HUB_SAVED) padTip = "PAD:  ▲/▼ CHANGE SONG  •  ◀/▶ DIFFICULTY  •  [START] PLAY";
        else padTip = "PAD:  ▲/▼ SAVED SONGS  •  ◀/▶ DIFFICULTY  •  [START] PLAY";
        pText.setTextSize(h * 0.021f);
        pText.setColor(0xFFFFD166);
        c.drawText(padTip, card.left + 24, card.bottom - 18, pText);
    }

    // ---- 3B. TROPHY GALLERY & UNLOCKABLE WARDROBE SHOWCASE (TOP SCREEN!) ----

    private void drawTrophyShowcaseStage(Canvas c, int w, int h) {
        TrophyStore ts = state.trophyStore;
        int unlocked = ts.getUnlockedCount();
        int total = ts.getTotalCount();

        // Header banner
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.054f);
        pText.setColor(0xFFFACC15);
        c.drawText("★  COSMIC TROPHY HALL", w * 0.035f, h * 0.095f, pText);

        pText.setTextAlign(Paint.Align.RIGHT);
        pText.setTextSize(h * 0.044f);
        pText.setColor(0xFF00F0FF);
        c.drawText(unlocked + " / " + total + " UNLOCKED", w * 0.965f, h * 0.092f, pText);

        // Progress bar
        RectF barBg = new RectF(w * 0.035f, h * 0.125f, w * 0.965f, h * 0.160f);
        pFill.setColor(0xFF151C36);
        c.drawRoundRect(barBg, 10, 10, pFill);
        float frac = Math.max(0.015f, unlocked / (float) Math.max(1, total));
        pFill.setShader(new LinearGradient(barBg.left, 0, barBg.right, 0, 0xFF00F0FF, 0xFFFACC15, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(barBg.left, barBg.top, barBg.left + barBg.width() * frac, barBg.bottom), 10, 10, pFill);
        pFill.setShader(null);

        // Next Wardrobe Unlock Highlight Card
        TrophyStore.UnlockRule next = ts.getNextUnlock();
        RectF nextBox = new RectF(w * 0.035f, h * 0.185f, w * 0.965f, h * 0.285f);
        pFill.setColor(0xDD14102E);
        c.drawRoundRect(nextBox, 14, 14, pFill);
        pStroke.setColor(0xFFFF2A85);
        pStroke.setStrokeWidth(2.5f);
        c.drawRoundRect(nextBox, 14, 14, pStroke);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(h * 0.026f);
        pText.setColor(0xFFFF2A85);
        c.drawText("NEXT WARDROBE UNLOCK", nextBox.left + 22, nextBox.top + nextBox.height() * 0.36f, pText);

        pText.setTextSize(h * 0.034f);
        pText.setColor(0xFFFFFFFF);
        if (next != null) {
            int rem = Math.max(0, next.requiredTrophies - unlocked);
            c.drawText(next.label + "   (" + CharacterModel.SLOT_LABELS[next.slot] + ")",
                    nextBox.left + 22, nextBox.top + nextBox.height() * 0.78f, pText);
            pText.setTextAlign(Paint.Align.RIGHT);
            pText.setColor(0xFFFDE047);
            c.drawText("NEEDS " + rem + " MORE ★  (" + unlocked + "/" + next.requiredTrophies + ")",
                    nextBox.right - 22, nextBox.top + nextBox.height() * 0.62f, pText);
        } else {
            c.drawText("ALL 45+ COSMIC WARDROBE PIECES UNLOCKED!!", nextBox.left + 22, nextBox.top + nextBox.height() * 0.78f, pText);
        }

        // Trophy Grid (3 columns x 4 rows per page, synced to state.trophyScrollPage!)
        List<TrophyStore.Trophy> list = new java.util.ArrayList<>();
        for (int i = 0; i < ts.catalog.size(); i++) {
            TrophyStore.Trophy tr = ts.catalog.get(i);
            boolean u = ts.isUnlocked(tr.id);
            if (state.trophyFilterMode == 1 && !u) continue;
            if (state.trophyFilterMode == 2 && u) continue;
            list.add(tr);
        }
        int perPage = 12;
        int totalPages = Math.max(1, (list.size() + perPage - 1) / perPage);
        int page = Math.max(0, Math.min(totalPages - 1, state.trophyScrollPage));
        int start = page * perPage;

        float gTop = h * 0.315f, gBot = h * 0.905f;
        float gap = 14f;
        float cw = (w * 0.93f - gap * 2f) / 3f;
        float ch = (gBot - gTop - gap * 3f) / 4f;

        for (int i = 0; i < perPage && (start + i) < list.size(); i++) {
            TrophyStore.Trophy tr = list.get(start + i);
            boolean u = ts.isUnlocked(tr.id);
            int curVal = ts.getStat(tr.statKey);
            int col = i % 3, row = i / 3;
            RectF cr = new RectF(w * 0.035f + col * (cw + gap), gTop + row * (ch + gap),
                    w * 0.035f + col * (cw + gap) + cw, gTop + row * (ch + gap) + ch);
            int tierCol = TrophyStore.TIER_COLORS[tr.tier];
            pFill.setColor(u ? 0xE61B2042 : 0xCC0C1022);
            c.drawRoundRect(cr, 12, 12, pFill);
            pStroke.setColor(u ? tierCol : 0xFF334155);
            pStroke.setStrokeWidth(u ? 2.8f : 1.5f);
            c.drawRoundRect(cr, 12, 12, pStroke);

            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(ch * 0.24f);
            pText.setColor(u ? tierCol : 0xFF94A3B8);
            c.drawText((u ? "★ " : "○ ") + ellipsize(tr.title, 22), cr.left + 14, cr.top + ch * 0.34f, pText);

            pSub.setTextAlign(Paint.Align.LEFT);
            pSub.setTextSize(ch * 0.19f);
            pSub.setColor(u ? 0xFFE2E8F0 : 0xFF64748B);
            c.drawText(ellipsize(tr.desc, 30), cr.left + 14, cr.top + ch * 0.64f, pSub);

            pSub.setTextAlign(Paint.Align.RIGHT);
            pSub.setColor(u ? 0xFF4ADE80 : 0xFF38BDF8);
            String progTxt = u ? ("UNLOCKED • " + TrophyStore.TIER_NAMES[tr.tier])
                    : (Math.min(curVal, tr.targetVal) + " / " + tr.targetVal);
            c.drawText(progTxt, cr.right - 14, cr.top + ch * 0.88f, pSub);
        }

        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(h * 0.023f);
        pSub.setColor(0xFFA5B4FC);
        c.drawText("PAGE " + (page + 1) + " / " + totalPages + "   •   PAD ◀/▶ PAGE  •  USE BOTTOM DECK TO FILTER", w * 0.5f, h * 0.958f, pSub);
    }

    // ---- 4. BUILDING STEP CHART STAGE ----

    private void drawBuildingStage(Canvas c, int w, int h) {
        float beat = state.globalTimeSec * 2.2f;
        float pulse = (float) Math.pow(1.0 - (beat - Math.floor(beat)), 2.2);

        RectF vp = new RectF(w * 0.15f, h * 0.06f, w * 0.85f, h * 0.68f);
        toon3d.beginFrame(vp, 0f, 1.32f, 4.45f, 0f, 0.98f, 0f, 38f, 0f, pulse);
        StylizedDancerBuilder.emitCosmicStageFloor(toon3d, 0f, beat, null, null, state.twoPlayerMode);
        StylizedDancerBuilder.emitCosmicDanceAura(toon3d, 0f, 0f, 0f, 1.10f, state.globalTimeSec, beat);
        StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState,
                state.twoPlayerMode ? -0.92f : 0f, 0f, 0f, 0.98f);
        if (state.twoPlayerMode) {
            StylizedDancerBuilder.emitCharacter(toon3d, 1, state.characters[1], state.engines[1].danceState, 0.92f, 0f, 0f, 0.98f);
            toon3d.renderToCanvas(c, vp,
                    stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion(),
                    stylizedAtlas[1].getBitmap(state.characters[1]), stylizedAtlas[1].getVersion());
        } else {
            toon3d.renderToCanvas(c, vp, stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion());
        }

        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.052f);
        pText.setColor(0xFFFFFFFF);
        c.drawText("BUILDING BEAT-SYNCED STEP CHART", w * 0.5f, h * 0.72f, pText);

        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(h * 0.032f);
        pSub.setColor(state.buildError != null ? 0xFFFB7185 : 0xFF38BDF8);
        c.drawText(state.buildError != null ? state.buildError : state.buildStatus, w * 0.5f, h * 0.785f, pSub);

        // Glowing neon progress bar
        RectF barBg = new RectF(w * 0.18f, h * 0.825f, w * 0.82f, h * 0.885f);
        pFill.setColor(0xFF1E293B);
        c.drawRoundRect(barBg, 16, 16, pFill);
        float prog = Math.max(0.03f, Math.min(1f, state.buildProgress));
        RectF barFg = new RectF(barBg.left, barBg.top, barBg.left + barBg.width() * prog, barBg.bottom);
        pFill.setShader(new LinearGradient(barBg.left, 0, barBg.right, 0, 0xFF22D3EE, 0xFFF43F5E, Shader.TileMode.CLAMP));
        c.drawRoundRect(barFg, 16, 16, pFill);
        pFill.setShader(null);
        pStroke.setColor(0x88FFFFFF);
        pStroke.setStrokeWidth(2f);
        c.drawRoundRect(barBg, 16, 16, pStroke);
    }

    // ---- 5. LIVE 2-PLAYER RHYTHM GAMEPLAY STAGE (16:9 TV-OPTIMIZED!) ----

    private void drawGameplayStage(Canvas c, int w, int h) {
        StepChart c1 = state.activeChartP1;
        if (c1 == null) return;

        float songSec = state.songTimeSec;
        float beatPeriod = 60f / Math.max(60f, c1.bpm);
        float beatPhase = Math.max(0f, (songSec - c1.beatOffsetSec) / beatPeriod);
        float pulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.5);

        // 1. FULL-FRAME 16:9 3D Underground Neon Nightclub Stage (seamless edge-to-edge behind translucent arrow highways!)
        float topBarH = h * 0.082f;
        stageVpRect.set(0f, topBarH, w, h);

        // Dynamic Always-Alive Hovering + Angle-Shifting + Peak Fly-By Camera Director!
        float dtCam = Math.max(0.008f, Math.min(0.05f, state.engines[0].danceState.lastDt));
        StageCameraDirector.CameraFrame cam = state.cameraDirector.updateGameplayCamera(
                songSec, state.paused ? 0f : dtCam, beatPhase, state.twoPlayerMode, state);

        // In 1P vertical mode, offset camera look target slightly left (-0.52) so the solo dancer stays framed to the right of P1 arrows!
        // In horizontal lane mode (LEFT/RIGHT), keep dancer centered cleanly above the wide lower highway!
        boolean horizLanes = (state.laneOrientation == GameState.LANE_LEFT || state.laneOrientation == GameState.LANE_RIGHT);

        // Decoupled 3D Stage Cadence: in LOCKED 60 SMOOTH & LITE modes, arrows ALWAYS run at native 60fps VSync
        // while the 3D cel-shaded stage updates every 2nd VSync (30fps Cel-Comic cadence) — cutting frame time
        // in half so arrows NEVER stutter or slow down!
        gameplayFrameCounter++;
        boolean paced3D = (state.perfMode != GameState.PERF_ULTRA_60);
        boolean render3DNow = (!paced3D) || ((gameplayFrameCounter & 1) == 0);

        if (render3DNow || !toon3d.blitLastFrame(c, stageVpRect)) {
            float soloOff = (state.twoPlayerMode || horizLanes) ? 0f : -0.52f;
            toon3d.beginFrame(stageVpRect, cam.ex + soloOff, cam.ey, cam.ez, cam.cx + soloOff, cam.cy, cam.cz, cam.fovDeg, cam.rollDeg, pulse);
            int sp0 = state.engines[0].danceState.seq.getActiveSpecialMoveId();
            int sp1 = state.twoPlayerMode ? state.engines[1].danceState.seq.getActiveSpecialMoveId() : -1;
            boolean crowdSpActive = (sp0 == DanceChoreography.SPECIAL_FOOTBALL_TACKLE
                    || sp0 == DanceChoreography.SPECIAL_SNOWMAN_CARROT
                    || sp0 == DanceChoreography.SPECIAL_CORGI_BELLYRUB
                    || sp0 == DanceChoreography.SPECIAL_GINGY_BITE
                    || sp0 == DanceChoreography.SPECIAL_TIMOTHY_SPRAY
                    || sp0 == DanceChoreography.SPECIAL_ASTRO_ZEROG
                    || (sp0 >= DanceChoreography.SPECIAL_CROWD_SPINKICK && sp0 <= DanceChoreography.SPECIAL_CROWD_DANCEOFF)
                    || sp1 == DanceChoreography.SPECIAL_FOOTBALL_TACKLE
                    || sp1 == DanceChoreography.SPECIAL_SNOWMAN_CARROT
                    || sp1 == DanceChoreography.SPECIAL_CORGI_BELLYRUB
                    || sp1 == DanceChoreography.SPECIAL_GINGY_BITE
                    || sp1 == DanceChoreography.SPECIAL_TIMOTHY_SPRAY
                    || sp1 == DanceChoreography.SPECIAL_ASTRO_ZEROG
                    || (sp1 >= DanceChoreography.SPECIAL_CROWD_SPINKICK && sp1 <= DanceChoreography.SPECIAL_CROWD_DANCEOFF));
            boolean showCrowd = (state.perfMode != GameState.PERF_LITE_60);
            NightclubSceneBuilder.crowdStageActive = showCrowd;
            NightclubSceneBuilder.activeCrowdInteractorIdx = crowdSpActive ? (Math.abs((int) (songSec / 10f)) % 6) : -1;
            NightclubSceneBuilder.syncWithPlayers(state.characters[0], state.twoPlayerMode ? state.characters[1] : null);
            NightclubSceneBuilder.emitFullNightclub(toon3d, state.globalTimeSec, beatPhase, showCrowd, true);
            StylizedDancerBuilder.emitCosmicStageFloor(toon3d, 0f, beatPhase,
                    state.engines[0].laneHeld, state.engines[1].laneHeld, state.twoPlayerMode);
            state.cameraDirector.emitStageFx(toon3d, state.globalTimeSec, beatPhase, state.twoPlayerMode);

            if (state.twoPlayerMode) {
                state.engines[0].danceState.yawRad = 0.14f;
                state.engines[1].danceState.yawRad = -0.14f;
                StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState, -0.82f, 0f, 0f, 0.92f);
                StylizedDancerBuilder.emitCharacter(toon3d, 1, state.characters[1], state.engines[1].danceState,  0.82f, 0f, 0f, 0.92f);
                toon3d.renderToCanvas(c, stageVpRect,
                        stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion(),
                        stylizedAtlas[1].getBitmap(state.characters[1]), stylizedAtlas[1].getVersion());
            } else {
                state.engines[0].danceState.yawRad = 0f;
                StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState, 0f, 0f, 0f, 1.04f);
                toon3d.renderToCanvas(c, stageVpRect,
                        stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion());
            }
        }

        // Sleek Spotlight / Special Move Banner neatly docked at bottom of stage viewport (never blocks arrows!)
        if (cam.spotlightActive && cam.bannerText != null && !cam.bannerText.isEmpty() && !state.paused) {
            float bw = Math.min(stageVpRect.width() * 0.65f, 440f);
            float bh = 38f;
            bannerRect.set(stageVpRect.centerX() - bw * 0.5f, stageVpRect.bottom - bh - 12f,
                    stageVpRect.centerX() + bw * 0.5f, stageVpRect.bottom - 12f);
            ClubUiStyle.drawClubPanel(c, bannerRect, 10f, 0xD8150E30, 0xD80A071A,
                    cam.bannerText.contains("SPECIAL") ? 0xFFFACC15 : 0xFF00F0FF, 2.2f, pFill, pStroke);
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(20f);
            pText.setColor(cam.bannerText.contains("SPECIAL") ? 0xFFFDE047 : 0xFFFFFFFF);
            c.drawText(cam.bannerText, bannerRect.centerX(), bannerRect.centerY() + 7f, pText);
        }

        // 2. Top Song Title / BPM / Progress Strip
        pFill.setColor(0xCC090D1F);
        c.drawRect(0, 0, w, topBarH, pFill);

        float progress = Math.max(0f, Math.min(1f, songSec / Math.max(1f, c1.durationSec)));
        pFill.setShader(cachedProgressGrad);
        c.drawRect(0, topBarH - 5, w * progress, topBarH, pFill);
        pFill.setShader(null);

        pText.setTextAlign(singleScreenMode ? Paint.Align.LEFT : Paint.Align.CENTER);
        pText.setTextSize(Math.min(h * 0.032f, w * 0.026f));
        pText.setColor(0xFFFFFFFF);
        String topTitle = ellipsize(c1.title, singleScreenMode ? 22 : 34) + "  •  " + Math.round(c1.bpm) + " BPM";
        c.drawText(topTitle, singleScreenMode ? 18f : (w * 0.5f), topBarH * 0.62f, pText);
        pText.setTextAlign(Paint.Align.CENTER);

        // Pause button pill at top right (+ Single-Screen Touch Pad toggle ONLY on single-screen phones!)
        float pauseW = Math.min(106f, w * 0.14f);
        btnPauseTop.set(w - pauseW - 12f, 8, w - 12, topBarH - 10);
        pFill.setColor(0xFF1E293B);
        c.drawRoundRect(btnPauseTop, 10, 10, pFill);
        pText.setTextSize(Math.min(h * 0.023f, btnPauseTop.height() * 0.42f));
        pText.setColor(0xFFE2E8F0);
        c.drawText(state.paused ? "▶" : "❚❚", btnPauseTop.centerX(), btnPauseTop.centerY() + pText.getTextSize() * 0.35f, pText);

        if (singleScreenMode) {
            float togW = Math.min(132f, w * 0.22f);
            btnToggleTouchTop.set(btnPauseTop.left - togW - 10f, 8, btnPauseTop.left - 10f, topBarH - 10);
            pFill.setColor(state.singleScreenHideTouchPad ? 0xFF0F172A : 0xFF1E3A5F);
            c.drawRoundRect(btnToggleTouchTop, 10, 10, pFill);
            pStroke.setColor(0xFF38BDF8);
            pStroke.setStrokeWidth(1.8f);
            c.drawRoundRect(btnToggleTouchTop, 10, 10, pStroke);
            pText.setTextSize(Math.min(h * 0.020f, togW * 0.14f));
            pText.setColor(0xFFBAE6FD);
            c.drawText(state.singleScreenHideTouchPad ? "SHOW PAD" : "FULL STAGE",
                    btnToggleTouchTop.centerX(), btnToggleTouchTop.centerY() + pText.getTextSize() * 0.35f, pText);
        } else {
            btnToggleTouchTop.setEmpty();
        }

        // 3. Player Arrow Highways — supports ALL 4 Orientations (UP, DOWN, LEFT, RIGHT) + Lane Zoom (zero per-frame RectF allocs!)
        float highwayTop = topBarH + h * 0.018f;
        float highwayBot = h * 0.968f;
        if (!horizLanes) {
            float highwayW = state.twoPlayerMode ? w * 0.305f : w * 0.36f;
            p1HighwayRect.set(w * 0.022f, highwayTop, w * 0.022f + highwayW, highwayBot);
            drawPlayerHighway(c, p1HighwayRect, state.engines[0], 0xFF22D3EE, "P1", songSec, pulse);

            if (state.twoPlayerMode && state.activeChartP2 != null) {
                p2HighwayRect.set(w * 0.978f - highwayW, highwayTop, w * 0.978f, highwayBot);
                drawPlayerHighway(c, p2HighwayRect, state.engines[1], 0xFFF43F5E, "P2", songSec, pulse);
            }
        } else {
            // Wide 16:9 Horizontal Highways (LEFT or RIGHT scroll — extra-long look-ahead!)
            if (state.twoPlayerMode && state.activeChartP2 != null) {
                float bandH = (highwayBot - highwayTop) * 0.34f;
                p1HighwayRect.set(w * 0.022f, highwayTop, w * 0.978f, highwayTop + bandH);
                p2HighwayRect.set(w * 0.022f, highwayBot - bandH, w * 0.978f, highwayBot);
                drawPlayerHighwayHorizontal(c, p1HighwayRect, state.engines[0], 0xFF22D3EE, "P1", songSec, pulse);
                drawPlayerHighwayHorizontal(c, p2HighwayRect, state.engines[1], 0xFFF43F5E, "P2", songSec, pulse);
            } else {
                p1HighwayRect.set(w * 0.022f, h * 0.605f, w * 0.978f, highwayBot);
                drawPlayerHighwayHorizontal(c, p1HighwayRect, state.engines[0], 0xFF22D3EE, "P1", songSec, pulse);
            }
        }

        // 5. Lead-In Countdown ("GET ON THE PAD! 3... 2... 1... GO!")
        if (!state.paused && songSec < 0.65f) {
            String mainTxt;
            String subTxt;
            int col;
            float pop;
            if (songSec < -3.0f) {
                mainTxt = "GET ON THE PAD!";
                subTxt = "Steps start in 3 seconds...";
                col = 0xFF38BDF8;
                pop = 1f;
            } else if (songSec < 0f) {
                int num = (int) Math.ceil(-songSec);
                mainTxt = String.valueOf(Math.max(1, num));
                subTxt = "GET READY!";
                col = (num == 1) ? 0xFFF43F5E : (num == 2 ? 0xFFFACC15 : 0xFF22D3EE);
                float frac = (float) (-songSec - Math.floor(-songSec));
                pop = 1.0f + 0.35f * frac;
            } else {
                mainTxt = "GO!!";
                subTxt = "";
                col = 0xFF4ADE80;
                pop = 1.0f + 0.25f * (1f - songSec / 0.65f);
            }
            pFill.setColor(0x99060A18);
            tmp.set(w * 0.28f, h * 0.32f, w * 0.72f, h * 0.56f);
            c.drawRoundRect(tmp, 22, 22, pFill);
            pStroke.setColor(col);
            pStroke.setStrokeWidth(4f);
            c.drawRoundRect(tmp, 22, 22, pStroke);

            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize((songSec < -3.0f ? h * 0.056f : h * 0.115f) * pop);
            pText.setColor(col);
            c.drawText(mainTxt, w * 0.5f, tmp.centerY() + (subTxt.isEmpty() ? h * 0.04f : h * 0.015f), pText);
            if (!subTxt.isEmpty()) {
                pSub.setTextAlign(Paint.Align.CENTER);
                pSub.setTextSize(h * 0.030f);
                pSub.setColor(0xFFE2E8F0);
                c.drawText(subTxt, w * 0.5f, tmp.bottom - h * 0.035f, pSub);
            }
        }

        // 6. Pause overlay (with Quit Confirmation guard + live Latency / Sync Calibration readout!)
        if (state.paused) {
            pFill.setColor(0xCC070B18);
            c.drawRect(0, topBarH, w, h, pFill);
            float scaleRef = Math.min(w, h);
            if (state.pauseConfirmExit) {
                tmp.set(w * 0.16f, h * 0.28f, w * 0.84f, h * 0.66f);
                ClubUiStyle.drawClubPanel(c, tmp, 20f, 0xF02B0B1E, 0xF0140612, 0xFFF43F5E, 3.8f, pFill, pStroke);
                pText.setTextAlign(Paint.Align.CENTER);
                pText.setTextSize(Math.min(h * 0.074f, w * 0.085f));
                pText.setColor(0xFFFB7185);
                c.drawText("QUIT THIS SONG?", w * 0.5f, tmp.top + tmp.height() * 0.40f, pText);

                pText.setTextSize(Math.min(h * 0.032f, w * 0.032f));
                pText.setColor(0xFFFDE047);
                c.drawText("PRESS [SELECT] AGAIN (OR TAP CONFIRM) TO QUIT", w * 0.5f, tmp.top + tmp.height() * 0.65f, pText);

                pSub.setTextAlign(Paint.Align.CENTER);
                pSub.setTextSize(Math.min(h * 0.027f, w * 0.028f));
                pSub.setColor(0xFF4ADE80);
                c.drawText("PRESS [START] OR ANY ARROW TO CANCEL", w * 0.5f, tmp.top + tmp.height() * 0.84f, pSub);
            } else {
                pText.setTextAlign(Paint.Align.CENTER);
                pText.setTextSize(Math.min(h * 0.09f, w * 0.12f));
                pText.setColor(0xFFFDE047);
                c.drawText("PAUSED", w * 0.5f, h * 0.42f, pText);
                pSub.setTextAlign(Paint.Align.CENTER);
                pSub.setTextSize(Math.min(h * 0.027f, w * 0.029f));
                pSub.setColor(0xFFCBD5E1);
                c.drawText("PAD: [START] RESUME  •  ◀/▶ SYNC  •  [SELECT] QUIT", w * 0.5f, h * 0.50f, pSub);

                String syncLine = "AUDIO SYNC: " + (state.audioOffsetMs >= 0 ? "+" : "") + state.audioOffsetMs + "ms";
                if (state.engines[0].timingSampleCount >= 3) {
                    float avg = state.engines[0].getAvgTimingMs();
                    syncLine += String.format("  •  AVG: %+dms (%s)",
                            Math.round(avg), avg < -8 ? "EARLY" : (avg > 8 ? "LATE" : "ON BEAT!"));
                }
                pText.setTextSize(Math.min(h * 0.032f, scaleRef * 0.038f));
                pText.setColor(0xFF38BDF8);
                c.drawText(syncLine, w * 0.5f, h * 0.60f, pText);

                pSub.setTextSize(Math.min(h * 0.024f, w * 0.025f));
                pSub.setColor(0xFF4ADE80);
                c.drawText("VSYNC: " + GameState.PERF_MODE_SHORT[state.perfMode] + "  •  LIVE: " + state.currentFps + " FPS",
                        w * 0.5f, h * 0.67f, pSub);
            }
        }
    }

    private void drawStageVisualizer(Canvas c, RectF area, float songSec, StepChart chart, float pulse) {
        int bars = 16;
        float bw = area.width() / bars;
        float baseY = area.bottom - area.height() * 0.25f;
        for (int i = 0; i < bars; i++) {
            float wave = (float) Math.abs(Math.sin(songSec * 6.5f + i * 0.7f));
            float bh = area.height() * (0.08f + 0.24f * wave * (0.5f + 0.5f * pulse));
            pFill.setColor((i % 2 == 0) ? 0x2A22D3EE : 0x2AF43F5E);
            c.drawRect(area.left + i * bw + 3, baseY - bh, area.left + (i + 1) * bw - 3, baseY, pFill);
        }
    }

    private void drawPlayerHighway(Canvas c, RectF r, RhythmPlayerEngine eng, int playerAccent,
                                   String tag, float songSec, float beatPulse) {
        StepChart chart = eng.chart;
        if (chart == null) return;

        // Translucent dark club playfield column with chamfered neon arcade border!
        ClubUiStyle.drawClubPanel(c, r, 16f, 0xCC0D0A22, 0xCC070514, playerAccent, 2.8f, pFill, pStroke);

        // Life Gauge bar at top of highway (reusing gaugeBgRect!)
        float gaugeH = 18f;
        gaugeBgRect.set(r.left + 12, r.top + 10, r.right - 12, r.top + 10 + gaugeH);
        pFill.setColor(0xFF1E293B);
        c.drawRoundRect(gaugeBgRect, 8, 8, pFill);
        float lifeFrac = Math.max(0.02f, Math.min(1f, eng.life));
        int lifeCol = lifeFrac > 0.6f ? 0xFF4ADE80 : (lifeFrac > 0.28f ? 0xFFFACC15 : 0xFFF43F5E);
        pFill.setColor(lifeCol);
        tmp.set(gaugeBgRect.left, gaugeBgRect.top, gaugeBgRect.left + gaugeBgRect.width() * lifeFrac, gaugeBgRect.bottom);
        c.drawRoundRect(tmp, 8, 8, pFill);

        // Player Tag + Score + Difficulty
        float hudY = gaugeBgRect.bottom + 30f;
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(26f);
        pText.setColor(playerAccent);
        c.drawText(tag + " LV." + chart.difficulty, r.left + 14, hudY, pText);

        pText.setTextAlign(Paint.Align.RIGHT);
        pText.setTextSize(28f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(String.format("%,07d", eng.score), r.right - 14, hudY, pText);

        // 4 Lane geometry (Left, Down, Up, Right) — supports UP (Classic) & DOWN (Reverse) + Lane Zoom!
        boolean reverse = (state.laneOrientation == GameState.LANE_DOWN);
        float zoom = state.getLaneZoom();
        float laneAreaTop = hudY + 14f;
        float laneAreaBot = r.bottom - 10f;
        float laneW = (r.width() - 24f) / 4f;
        float arrowScale = 0.64f + 0.36f * zoom;
        float arrowSize = laneW * 0.90f * Math.min(1.06f, arrowScale);
        float receptorY = reverse ? (laneAreaBot - arrowSize * 0.62f) : (laneAreaTop + arrowSize * 0.62f);
        float scrollDir = reverse ? -1f : 1f;

        // Subtle lane divider lines & press columns
        for (int l = 0; l < 4; l++) {
            float lx = r.left + 12f + l * laneW;
            if (eng.laneHeld[l]) {
                int lc = LTekPadRenderer.laneColor(l);
                pFill.setColor((0x30 << 24) | (lc & 0x00FFFFFF));
                c.drawRect(lx + 2, laneAreaTop, lx + laneW - 2, laneAreaBot, pFill);
            }
            if (l > 0) {
                pStroke.setColor(0x2294A3B8);
                pStroke.setStrokeWidth(1.5f);
                c.drawLine(lx, laneAreaTop, lx, laneAreaBot, pStroke);
            }
        }

        // Receptors (target arrows at TOP for UP scroll, BOTTOM for DOWN scroll!)
        for (int l = 0; l < 4; l++) {
            float cx = r.left + 12f + (l + 0.5f) * laneW;
            float flash = eng.receptorFlash[l];
            float recScale = 1f + beatPulse * 0.06f + (eng.laneHeld[l] ? 0.06f : 0f) + 0.14f * flash;
            int laneCol = LTekPadRenderer.laneColor(l);
            int recBorder = flash > 0.05f ? 0xFFFFFFFF : (eng.laneHeld[l] ? laneCol : 0xFF8494AE);
            int recFill = eng.laneHeld[l] ? LowPolyEngine3D.blend(0xFF151C36, laneCol, 0.35f) : 0xFF151C36;
            drawArcadeArrow(c, cx, receptorY, arrowSize * recScale, l, recFill, recBorder, 3.6f);
        }

        // Successful-hit bursts: glowing ghost arrow + shock ring + sparks in the judgment colour
        for (int l = 0; l < 4; l++) {
            float b = eng.hitBurst[l];
            if (b <= 0.02f) continue;
            float cx = r.left + 12f + (l + 0.5f) * laneW;
            drawHitBurst(c, cx, receptorY, arrowSize, l, b, eng.hitBurstJudge[l]);
        }

        // Scroll visible notes (scaled by Lane Zoom so zoomed-out shows a much longer sightline ahead!)
        float pxPerSec = chart.scrollSpeedPxPerSec * (r.height() / 760f) * zoom;
        List<StepChart.Note> notes = chart.notes;
        int nCount = notes.size();

        c.save();
        c.clipRect(r.left + 6, laneAreaTop - 10, r.right - 6, r.bottom - 6);

        // Pass 1: Draw sleek, unobtrusive glowing link bars BEHIND simultaneous jump/chord pairs!
        float jumpPulse = 0.72f + 0.28f * beatPulse;
        for (int i = 0; i < nCount - 1; i++) {
            int st1 = eng.noteStates[i];
            if (st1 == RhythmPlayerEngine.NOTE_HIT || st1 == RhythmPlayerEngine.NOTE_MISSED) continue;
            StepChart.Note n1 = notes.get(i);
            float y1 = receptorY + scrollDir * (n1.timeSec - songSec) * pxPerSec;
            if (!reverse) {
                if (y1 < laneAreaTop - arrowSize) continue;
                if (y1 > r.bottom + arrowSize) break;
            } else {
                if (y1 > r.bottom + arrowSize) continue;
                if (y1 < laneAreaTop - arrowSize) break;
            }
            for (int j = i + 1; j < nCount; j++) {
                StepChart.Note n2 = notes.get(j);
                if (Math.abs(n2.timeSec - n1.timeSec) > 0.015f) break;
                int st2 = eng.noteStates[j];
                if (st2 == RhythmPlayerEngine.NOTE_HIT || st2 == RhythmPlayerEngine.NOTE_MISSED) continue;
                float cx1 = r.left + 12f + (n1.lane + 0.5f) * laneW;
                float cx2 = r.left + 12f + (n2.lane + 0.5f) * laneW;
                float dy = (st1 == RhythmPlayerEngine.NOTE_HOLDING) ? receptorY : y1;
                // Soft outer neon link halo + crisp thin gold-white filament
                pStroke.setColor(((int) (0x4A * jumpPulse) << 24) | 0x00FDE047);
                pStroke.setStrokeWidth(Math.max(7f, arrowSize * 0.16f));
                c.drawLine(cx1, dy, cx2, dy, pStroke);
                pStroke.setColor(((int) (0xCC * jumpPulse) << 24) | 0x00FFFBEB);
                pStroke.setStrokeWidth(Math.max(2.6f, arrowSize * 0.052f));
                c.drawLine(cx1, dy, cx2, dy, pStroke);
            }
        }

        // Pass 2: Draw holds & arrows cleanly on top (with distinct orchid-gold glow on linked simultaneous notes!)
        for (int i = 0; i < nCount; i++) {
            int st = eng.noteStates[i];
            if (st == RhythmPlayerEngine.NOTE_HIT || st == RhythmPlayerEngine.NOTE_MISSED) continue;
            StepChart.Note note = notes.get(i);
            float dt = note.timeSec - songSec;
            float y = receptorY + scrollDir * dt * pxPerSec;

            // Compute tail Y for freeze/hold arrows
            float tailY = (note.holdSec > 0.05f) ? (receptorY + scrollDir * (note.timeSec + note.holdSec - songSec) * pxPerSec) : y;
            if (!reverse) {
                if (tailY < laneAreaTop - arrowSize) continue;
                if (y > r.bottom + arrowSize) break;
            } else {
                if (tailY > r.bottom + arrowSize) continue;
                if (y < laneAreaTop - arrowSize) break;
            }

            float cx = r.left + 12f + (note.lane + 0.5f) * laneW;
            float drawY = (st == RhythmPlayerEngine.NOTE_HOLDING) ? receptorY : y;

            // Draw freeze/hold beam first
            if (note.holdSec > 0.05f) {
                float bTop = Math.min(drawY, tailY);
                float bBot = Math.max(drawY, tailY);
                if (bBot - bTop > 2f) {
                    int beamCol = (st == RhythmPlayerEngine.NOTE_HOLDING) ? 0xDD4ADE80 : 0xAA22D3EE;
                    pFill.setColor(beamCol);
                    tmp.set(cx - arrowSize * 0.25f, bTop, cx + arrowSize * 0.25f, bBot);
                    c.drawRoundRect(tmp, 10, 10, pFill);
                    pStroke.setColor(0xFFFFFFFF);
                    pStroke.setStrokeWidth(2f);
                    c.drawRoundRect(tmp, 10, 10, pStroke);
                }
            }

            boolean isLinked = isSimultaneousNote(notes, i);
            if (isLinked) {
                pFill.setColor(((int) (0x34 * jumpPulse) << 24) | 0x00FDE047);
                c.drawCircle(cx, drawY, arrowSize * 0.62f, pFill);
            }
            int fillCol = isLinked ? 0xFFD946EF : noteFillColor(note);
            int borderCol = isLinked ? 0xFFFDE047 : 0xFFFFFFFF;
            drawArcadeArrow(c, cx, drawY, arrowSize, note.lane, fillCol, borderCol, isLinked ? 3.4f : 2.8f);
        }

        c.restore();

        // Big TV-readable Judgment + Combo Popup right in center of highway!
        drawHighwayPopups(c, r, eng, playerAccent, r.centerX(), r.top + r.height() * 0.54f, receptorY + (reverse ? -55f : 55f));
    }

    /** Wide 16:9 Horizontal Arrow Highway (LEFT or RIGHT scroll) with extra-long look-ahead & Lane Zoom! */
    private void drawPlayerHighwayHorizontal(Canvas c, RectF r, RhythmPlayerEngine eng, int playerAccent,
                                             String tag, float songSec, float beatPulse) {
        StepChart chart = eng.chart;
        if (chart == null) return;

        ClubUiStyle.drawClubPanel(c, r, 16f, 0xC60D0A22, 0xC6070514, playerAccent, 2.6f, pFill, pStroke);

        // Compact top strip: Tag + Life Gauge + Score
        float topPad = r.top + 8f;
        float hudH = 26f;
        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(21f);
        pText.setColor(playerAccent);
        c.drawText(tag + " LV." + chart.difficulty, r.left + 16, topPad + 20f, pText);

        float gL = r.left + 152, gT = topPad + 6f, gR = r.right - 168, gB = topPad + 20f;
        tmp.set(gL, gT, gR, gB);
        pFill.setColor(0xFF1E293B);
        c.drawRoundRect(tmp, 7, 7, pFill);
        float lifeFrac = Math.max(0.02f, Math.min(1f, eng.life));
        int lifeCol = lifeFrac > 0.6f ? 0xFF4ADE80 : (lifeFrac > 0.28f ? 0xFFFACC15 : 0xFFF43F5E);
        pFill.setColor(lifeCol);
        tmp.set(gL, gT, gL + (gR - gL) * lifeFrac, gB);
        c.drawRoundRect(tmp, 7, 7, pFill);

        pText.setTextAlign(Paint.Align.RIGHT);
        pText.setTextSize(22f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(String.format("%,07d", eng.score), r.right - 16, topPad + 20f, pText);

        // 4 Horizontal Rows (Left, Down, Up, Right from top to bottom)
        boolean toRight = (state.laneOrientation == GameState.LANE_RIGHT);
        float zoom = state.getLaneZoom();
        float laneAreaTop = topPad + hudH + 4f;
        float laneAreaBot = r.bottom - 8f;
        float laneH = (laneAreaBot - laneAreaTop) / 4f;
        float arrowScale = 0.66f + 0.34f * zoom;
        float arrowSize = laneH * 0.88f * Math.min(1.06f, arrowScale);
        float receptorX = toRight ? (r.right - 16f - arrowSize * 0.64f) : (r.left + 16f + arrowSize * 0.64f);
        float scrollDir = toRight ? -1f : 1f;

        // Horizontal row dividers & active press glow
        for (int l = 0; l < 4; l++) {
            float ly = laneAreaTop + l * laneH;
            if (eng.laneHeld[l]) {
                int lc = LTekPadRenderer.laneColor(l);
                pFill.setColor((0x30 << 24) | (lc & 0x00FFFFFF));
                c.drawRect(r.left + 8, ly + 1.5f, r.right - 8, ly + laneH - 1.5f, pFill);
            }
            if (l > 0) {
                pStroke.setColor(0x2294A3B8);
                pStroke.setStrokeWidth(1.4f);
                c.drawLine(r.left + 8, ly, r.right - 8, ly, pStroke);
            }
        }

        // Receptors along left (LEFT scroll) or right (RIGHT scroll) edge!
        for (int l = 0; l < 4; l++) {
            float cy = laneAreaTop + (l + 0.5f) * laneH;
            float flash = eng.receptorFlash[l];
            float recScale = 1f + beatPulse * 0.06f + (eng.laneHeld[l] ? 0.06f : 0f) + 0.14f * flash;
            int laneCol = LTekPadRenderer.laneColor(l);
            int recBorder = flash > 0.05f ? 0xFFFFFFFF : (eng.laneHeld[l] ? laneCol : 0xFF8494AE);
            int recFill = eng.laneHeld[l] ? LowPolyEngine3D.blend(0xFF151C36, laneCol, 0.35f) : 0xFF151C36;
            drawArcadeArrow(c, receptorX, cy, arrowSize * recScale, l, recFill, recBorder, 3.2f);
        }

        for (int l = 0; l < 4; l++) {
            float b = eng.hitBurst[l];
            if (b <= 0.02f) continue;
            float cy = laneAreaTop + (l + 0.5f) * laneH;
            drawHitBurst(c, receptorX, cy, arrowSize, l, b, eng.hitBurstJudge[l]);
        }

        // Wide horizontal note scroll (1.55x..3.1x longer sightline across full 16:9 screen!)
        float pxPerSec = chart.scrollSpeedPxPerSec * (r.width() / 1120f) * zoom;
        List<StepChart.Note> notes = chart.notes;
        int nCount = notes.size();

        c.save();
        c.clipRect(r.left + 8, laneAreaTop - 4, r.right - 8, laneAreaBot + 4);

        // Pass 1: Sleek glowing vertical link bars connecting simultaneous jump/chord notes!
        float jumpPulse = 0.72f + 0.28f * beatPulse;
        for (int i = 0; i < nCount - 1; i++) {
            int st1 = eng.noteStates[i];
            if (st1 == RhythmPlayerEngine.NOTE_HIT || st1 == RhythmPlayerEngine.NOTE_MISSED) continue;
            StepChart.Note n1 = notes.get(i);
            float x1 = receptorX + scrollDir * (n1.timeSec - songSec) * pxPerSec;
            if (!toRight) {
                if (x1 < r.left - arrowSize) continue;
                if (x1 > r.right + arrowSize) break;
            } else {
                if (x1 > r.right + arrowSize) continue;
                if (x1 < r.left - arrowSize) break;
            }
            for (int j = i + 1; j < nCount; j++) {
                StepChart.Note n2 = notes.get(j);
                if (Math.abs(n2.timeSec - n1.timeSec) > 0.015f) break;
                int st2 = eng.noteStates[j];
                if (st2 == RhythmPlayerEngine.NOTE_HIT || st2 == RhythmPlayerEngine.NOTE_MISSED) continue;
                float cy1 = laneAreaTop + (n1.lane + 0.5f) * laneH;
                float cy2 = laneAreaTop + (n2.lane + 0.5f) * laneH;
                float dx = (st1 == RhythmPlayerEngine.NOTE_HOLDING) ? receptorX : x1;
                pStroke.setColor(((int) (0x4A * jumpPulse) << 24) | 0x00FDE047);
                pStroke.setStrokeWidth(Math.max(6f, arrowSize * 0.16f));
                c.drawLine(dx, cy1, dx, cy2, pStroke);
                pStroke.setColor(((int) (0xCC * jumpPulse) << 24) | 0x00FFFBEB);
                pStroke.setStrokeWidth(Math.max(2.4f, arrowSize * 0.052f));
                c.drawLine(dx, cy1, dx, cy2, pStroke);
            }
        }

        // Pass 2: Draw holds & arrows cleanly on top!
        for (int i = 0; i < nCount; i++) {
            int st = eng.noteStates[i];
            if (st == RhythmPlayerEngine.NOTE_HIT || st == RhythmPlayerEngine.NOTE_MISSED) continue;
            StepChart.Note note = notes.get(i);
            float dt = note.timeSec - songSec;
            float x = receptorX + scrollDir * dt * pxPerSec;
            float tailX = (note.holdSec > 0.05f) ? (receptorX + scrollDir * (note.timeSec + note.holdSec - songSec) * pxPerSec) : x;
            if (!toRight) {
                if (tailX < r.left - arrowSize) continue;
                if (x > r.right + arrowSize) break;
            } else {
                if (tailX > r.right + arrowSize) continue;
                if (x < r.left - arrowSize) break;
            }

            float cy = laneAreaTop + (note.lane + 0.5f) * laneH;
            float drawX = (st == RhythmPlayerEngine.NOTE_HOLDING) ? receptorX : x;

            if (note.holdSec > 0.05f) {
                float bL = Math.min(drawX, tailX);
                float bR = Math.max(drawX, tailX);
                if (bR - bL > 2f) {
                    int beamCol = (st == RhythmPlayerEngine.NOTE_HOLDING) ? 0xDD4ADE80 : 0xAA22D3EE;
                    pFill.setColor(beamCol);
                    tmp.set(bL, cy - arrowSize * 0.24f, bR, cy + arrowSize * 0.24f);
                    c.drawRoundRect(tmp, 9, 9, pFill);
                    pStroke.setColor(0xFFFFFFFF);
                    pStroke.setStrokeWidth(2f);
                    c.drawRoundRect(tmp, 9, 9, pStroke);
                }
            }

            boolean isLinked = isSimultaneousNote(notes, i);
            if (isLinked) {
                pFill.setColor(((int) (0x34 * jumpPulse) << 24) | 0x00FDE047);
                c.drawCircle(drawX, cy, arrowSize * 0.62f, pFill);
            }
            int fillCol = isLinked ? 0xFFD946EF : noteFillColor(note);
            int borderCol = isLinked ? 0xFFFDE047 : 0xFFFFFFFF;
            drawArcadeArrow(c, drawX, cy, arrowSize, note.lane, fillCol, borderCol, isLinked ? 3.2f : 2.5f);
        }

        c.restore();

        // Crisp judgment & combo popups neatly centered in the horizontal lane!
        drawHighwayPopups(c, r, eng, playerAccent, r.centerX(), (laneAreaTop + laneAreaBot) * 0.48f, laneAreaTop + 34f);
    }

    private static boolean isSimultaneousNote(List<StepChart.Note> notes, int idx) {
        StepChart.Note cur = notes.get(idx);
        if (cur.isJump) return true;
        if (idx > 0 && Math.abs(cur.timeSec - notes.get(idx - 1).timeSec) <= 0.015f) return true;
        if (idx + 1 < notes.size() && Math.abs(notes.get(idx + 1).timeSec - cur.timeSec) <= 0.015f) return true;
        return false;
    }

    private static int noteFillColor(StepChart.Note note) {
        if (note.holdSec > 0.05f) return 0xFF34D399;
        if (note.subdivision == 4) return 0xFFF43F5E;
        if (note.subdivision == 8) return 0xFF38BDF8;
        return 0xFFFACC15;
    }

    private void drawHighwayPopups(Canvas c, RectF r, RhythmPlayerEngine eng, int playerAccent,
                                   float popX, float centerY, float holdY) {
        float maxW = Math.min(r.width(), 520f);
        if (eng.judgeTimer > 0.02f && eng.lastJudge != RhythmPlayerEngine.JUDGE_NONE) {
            float age = 1f - eng.judgeTimer;
            float pop = age < 0.12f ? (0.7f + 0.55f * (age / 0.12f)) : (1.25f - Math.min(0.25f, (age - 0.12f) * 1.6f));
            int alpha = (int) (255 * Math.min(1f, eng.judgeTimer * 3f));
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(Math.min(46f, maxW * 0.145f) * pop);
            String label = RhythmPlayerEngine.JUDGE_LABELS[eng.lastJudge];
            pStroke.setStrokeWidth(7f);
            pStroke.setStrokeJoin(Paint.Join.ROUND);
            pStroke.setColor((alpha << 24) | 0x000000);
            pStroke.setTextAlign(Paint.Align.CENTER);
            pStroke.setTextSize(pText.getTextSize());
            pStroke.setTypeface(pText.getTypeface());
            c.drawText(label, popX, centerY, pStroke);
            pText.setColor((alpha << 24) | (RhythmPlayerEngine.JUDGE_COLORS[eng.lastJudge] & 0x00FFFFFF));
            c.drawText(label, popX, centerY, pText);

            if (eng.timingHint != null && !eng.timingHint.isEmpty()) {
                pSub.setTextAlign(Paint.Align.CENTER);
                pSub.setTextSize(19f);
                pSub.setColor(0xFFE2E8F0);
                c.drawText(eng.timingHint, popX, centerY - 38f, pSub);
            }
        }

        if (eng.combo >= 3) {
            float cp = 1f + 0.22f * eng.comboPop;
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(Math.min(62f, maxW * 0.19f) * cp);
            pStroke.setStrokeWidth(6f);
            pStroke.setStrokeJoin(Paint.Join.ROUND);
            pStroke.setColor(0xDD000000);
            pStroke.setTextAlign(Paint.Align.CENTER);
            pStroke.setTextSize(pText.getTextSize());
            pStroke.setTypeface(pText.getTypeface());
            c.drawText(String.valueOf(eng.combo), popX, centerY + 62f, pStroke);
            pText.setColor(LowPolyEngine3D.blend(0xFFFFFFFF, playerAccent, 0.45f * eng.comboPop));
            c.drawText(String.valueOf(eng.combo), popX, centerY + 62f, pText);
            pText.setTextSize(19f);
            pText.setColor(playerAccent);
            c.drawText("COMBO", popX, centerY + 86f, pText);
        }

        if (eng.holdBannerTimer > 0.02f) {
            pText.setTextAlign(Paint.Align.CENTER);
            pText.setTextSize(30f);
            pText.setColor(eng.holdBannerOk ? 0xFF4ADE80 : 0xFFF43F5E);
            c.drawText(eng.holdBannerOk ? "O.K.!!" : "N.G.", popX, holdY, pText);
        }
    }

    private void drawSingleScreenTouchArrows(Canvas c, int w, int h) {
        float yTop = h * 0.815f;
        float yBot = h * 0.985f;
        float padW = w * 0.14f;
        float gap = w * 0.02f;
        float startX = w * 0.5f - (padW * 4 + gap * 3) * 0.5f;
        for (int l = 0; l < 4; l++) {
            float x = startX + l * (padW + gap);
            singleTouchLanes[l].set(x, yTop, x + padW, yBot);
            boolean held = state.engines[0].laneHeld[l];
            int col = LTekPadRenderer.laneColor(l);
            pFill.setColor(held ? col : 0xAA131C35);
            c.drawRoundRect(singleTouchLanes[l], 16, 16, pFill);
            pStroke.setColor(col);
            pStroke.setStrokeWidth(3f);
            c.drawRoundRect(singleTouchLanes[l], 16, 16, pStroke);
            drawArcadeArrow(c, singleTouchLanes[l].centerX(), singleTouchLanes[l].centerY(),
                    Math.min(padW, yBot - yTop) * 0.65f, l, held ? 0xFFFFFFFF : col, 0xFFFFFFFF, 2f);
        }
    }

    // ---- 6. RESULTS / GRADE EVALUATION STAGE (F .. A++ / S) ----

    private void drawResultsStage(Canvas c, int w, int h) {
        float beat = state.globalTimeSec * 2.1f;
        float pulse = (float) Math.pow(1.0 - (beat - Math.floor(beat)), 2.2);

        // Center 3D cel-shaded dancers celebrating cleanly between P1 & P2 Results Cards!
        RectF vp = new RectF(w * 0.33f, h * 0.16f, w * 0.67f, h * 0.95f);
        toon3d.beginFrame(vp, 0f, 1.38f, state.twoPlayerMode ? 4.85f : 3.95f, 0f, 1.02f, 0f, 38f, 0f, pulse);
        StylizedDancerBuilder.emitCosmicStageFloor(toon3d, 0f, beat, null, null, state.twoPlayerMode);
        StylizedDancerBuilder.emitCosmicDanceAura(toon3d, 0f, 0f, 0f, 1.15f, state.globalTimeSec, beat);
        StylizedDancerBuilder.emitCharacter(toon3d, 0, state.characters[0], state.engines[0].danceState,
                state.twoPlayerMode ? -0.82f : 0f, 0f, 0f, 0.86f);
        if (state.twoPlayerMode) {
            StylizedDancerBuilder.emitCharacter(toon3d, 1, state.characters[1], state.engines[1].danceState, 0.82f, 0f, 0f, 0.86f);
            toon3d.renderToCanvas(c, vp,
                    stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion(),
                    stylizedAtlas[1].getBitmap(state.characters[1]), stylizedAtlas[1].getVersion());
        } else {
            toon3d.renderToCanvas(c, vp, stylizedAtlas[0].getBitmap(state.characters[0]), stylizedAtlas[0].getVersion());
        }

        // Title header
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.056f);
        pText.setColor(0xFFFDE047);
        String songName = state.activeChartP1 != null ? state.activeChartP1.title : "STAGE CLEAR";
        c.drawText("RESULTS  •  " + ellipsize(songName, 26), w * 0.5f, h * 0.088f, pText);

        // Winner callout in 2P mode!
        if (state.twoPlayerMode) {
            int s1 = state.engines[0].score, s2 = state.engines[1].score;
            String winTxt = (s1 > s2) ? "★ PLAYER 1 WINS! ★"
                    : (s2 > s1 ? "★ PLAYER 2 WINS! ★" : "★ PERFECT TIE! ★");
            pText.setTextSize(h * 0.036f);
            pText.setColor(s1 >= s2 ? 0xFF22D3EE : 0xFFF43F5E);
            c.drawText(winTxt, w * 0.5f, h * 0.145f, pText);
        }

        // P1 & P2 Grade Cards
        RectF p1Card = new RectF(w * 0.025f, h * 0.14f, w * 0.33f, h * 0.94f);
        drawResultCard(c, p1Card, state.engines[0], "PLAYER 1", state.characters[0].name, 0xFF22D3EE);

        if (state.twoPlayerMode) {
            RectF p2Card = new RectF(w * 0.67f, h * 0.14f, w * 0.975f, h * 0.94f);
            drawResultCard(c, p2Card, state.engines[1], "PLAYER 2", state.characters[1].name, 0xFFF43F5E);
        }
    }

    private void drawResultCard(Canvas c, RectF r, RhythmPlayerEngine eng, String tag, String charName, int accent) {
        ClubUiStyle.drawClubPanel(c, r, 20f, 0xE214102E, 0xE2090718, accent, 3f, pFill, pStroke);

        String grade = eng.computeGrade();
        int gCol = RhythmPlayerEngine.gradeColor(grade);

        pText.setTextAlign(Paint.Align.LEFT);
        pText.setTextSize(26f);
        pText.setColor(accent);
        c.drawText(tag + " • " + ellipsize(charName, 14), r.left + 18, r.top + 42, pText);

        // Giant Grade Emblem
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(r.height() * 0.24f);
        pText.setColor(0x66000000);
        c.drawText(grade, r.centerX() + 5, r.top + r.height() * 0.32f + 5, pText);
        pText.setColor(gCol);
        c.drawText(grade, r.centerX(), r.top + r.height() * 0.32f, pText);

        // New High Score / Full Combo badges
        float badgeY = r.top + r.height() * 0.38f;
        if (eng.isNewHighScore) {
            pText.setTextSize(24f);
            pText.setColor(0xFFFDE047);
            c.drawText("★ NEW HIGH SCORE! ★", r.centerX(), badgeY, pText);
            badgeY += 30f;
        }
        if (eng.isFullCombo()) {
            pText.setTextSize(22f);
            pText.setColor(0xFF4ADE80);
            c.drawText("✦ FULL COMBO ✦", r.centerX(), badgeY, pText);
        }

        // Score & Accuracy
        pText.setTextSize(38f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(String.format("%,d", eng.score), r.centerX(), r.top + r.height() * 0.50f, pText);

        pSub.setTextAlign(Paint.Align.CENTER);
        pSub.setTextSize(24f);
        pSub.setColor(0xFFBAE6FD);
        c.drawText(String.format("Accuracy %.1f%%   •   Max Combo %d", eng.getAccuracyPct(), eng.maxCombo),
                r.centerX(), r.top + r.height() * 0.56f, pSub);

        // Detailed timing breakdown
        String[] labels = {"MARVELOUS", "PERFECT", "GREAT", "GOOD", "BOO", "MISS", "HOLD OK"};
        int[] vals = {eng.countMarvelous, eng.countPerfect, eng.countGreat, eng.countGood,
                eng.countBoo, eng.countMiss, eng.countHoldOk};
        int[] cols = {0xFFFDE047, 0xFF22D3EE, 0xFF4ADE80, 0xFF60A5FA, 0xFFC084FC, 0xFFF43F5E, 0xFF34D399};

        float rowY = r.top + r.height() * 0.63f;
        float rowStep = (r.height() * 0.34f) / labels.length;
        for (int i = 0; i < labels.length; i++) {
            pText.setTextAlign(Paint.Align.LEFT);
            pText.setTextSize(21f);
            pText.setColor(cols[i]);
            c.drawText(labels[i], r.left + 22, rowY, pText);

            pText.setTextAlign(Paint.Align.RIGHT);
            pText.setColor(0xFFFFFFFF);
            c.drawText(String.valueOf(vals[i]), r.right - 22, rowY, pText);
            rowY += rowStep;
        }
    }

    // ---- Shared Arcade Drawing Helpers ----

    private void drawArcadeArrow(Canvas c, float cx, float cy, float size, int lane,
                              int fillColor, int borderColor, float strokeW) {
        float r = size * 0.5f;
        int glyph = state.arrowGlyphStyle;
        float deg = (lane == 0) ? -90f : (lane == 1 ? 180f : (lane == 3 ? 90f : 0f));

        c.save();
        c.translate(cx, cy);
        Paint.Join oldJoin = pStroke.getStrokeJoin();
        pStroke.setStrokeJoin(Paint.Join.ROUND);

        if (glyph == 3) {
            // 3: NEON ORB — Glossy Mania circle with bold directional inner chevron!
            pStroke.setColor(0xE0050814);
            pStroke.setStrokeWidth(strokeW * 2.6f);
            c.drawCircle(0f, 0f, r * 0.86f, pStroke);
            pFill.setColor(LowPolyEngine3D.blend(fillColor, 0xFF000000, 0.22f));
            c.drawCircle(0f, 0f, r * 0.86f, pFill);
            pFill.setColor(fillColor);
            c.drawCircle(0f, -r * 0.05f, r * 0.70f, pFill);
            // Gloss specular highlight arc (reuses tmp RectF — zero per-arrow GC!)
            pFill.setColor((0x66 << 24) | 0xFFFFFF);
            tmp.set(-r * 0.42f, -r * 0.64f, r * 0.42f, -r * 0.20f);
            c.drawOval(tmp, pFill);
            pStroke.setColor(borderColor);
            pStroke.setStrokeWidth(strokeW);
            c.drawCircle(0f, 0f, r * 0.86f, pStroke);
            // Crisp inner directional chevron rotated per lane
            c.rotate(deg);
            arrowPath.reset();
            arrowPath.moveTo(0f, -r * 0.48f);
            arrowPath.lineTo(r * 0.44f, r * 0.14f);
            arrowPath.lineTo(r * 0.22f, r * 0.26f);
            arrowPath.lineTo(0f, -r * 0.08f);
            arrowPath.lineTo(-r * 0.22f, r * 0.26f);
            arrowPath.lineTo(-r * 0.44f, r * 0.14f);
            arrowPath.close();
            pFill.setColor(0xF0FFFFFF);
            c.drawPath(arrowPath, pFill);
            pStroke.setStrokeJoin(oldJoin);
            c.restore();
            return;
        }

        if (glyph == 4) {
            // 4: RETRO BAR — Sleek DJMAX/IIDX neon laser bar aligned across the lane with directional notch!
            boolean horiz = (state.laneOrientation == GameState.LANE_LEFT || state.laneOrientation == GameState.LANE_RIGHT);
            float bw = horiz ? r * 0.46f : r * 0.94f;
            float bh = horiz ? r * 0.92f : r * 0.46f;
            tmp.set(-bw, -bh, bw, bh);
            float cr = Math.min(bw, bh) * 0.55f;
            pStroke.setColor(0xE0050814);
            pStroke.setStrokeWidth(strokeW * 2.5f);
            c.drawRoundRect(tmp, cr, cr, pStroke);
            pFill.setColor(LowPolyEngine3D.blend(fillColor, 0xFF000000, 0.20f));
            c.drawRoundRect(tmp, cr, cr, pFill);
            tmp.inset(bw * 0.16f, bh * 0.18f);
            pFill.setColor(fillColor);
            c.drawRoundRect(tmp, cr * 0.7f, cr * 0.7f, pFill);
            tmp.set(-bw, -bh, bw, bh);
            pStroke.setColor(borderColor);
            pStroke.setStrokeWidth(strokeW);
            c.drawRoundRect(tmp, cr, cr, pStroke);
            // Tiny glowing directional arrow pip in center so lane direction is always crystal-clear
            c.rotate(deg);
            arrowPath.reset();
            arrowPath.moveTo(0f, -r * 0.30f);
            arrowPath.lineTo(r * 0.28f, r * 0.18f);
            arrowPath.lineTo(-r * 0.28f, r * 0.18f);
            arrowPath.close();
            pFill.setColor(0xEEFFFFFF);
            c.drawPath(arrowPath, pFill);
            pStroke.setStrokeJoin(oldJoin);
            c.restore();
            return;
        }

        // Vector directional glyphs rotated per lane (0=Classic Arcade, 1=Cyber Chevron, 2=Starlight Gem, 5=Cosmic Heart!)
        arrowPath.reset();
        if (glyph == 1) {
            // 1: CYBER CHEVRON — Sharp swept fighter-wing double chevron!
            arrowPath.moveTo(0f, -r * 0.98f);
            arrowPath.lineTo(r * 0.98f, r * 0.22f);
            arrowPath.lineTo(r * 0.66f, r * 0.56f);
            arrowPath.lineTo(0f, -r * 0.18f);
            arrowPath.lineTo(-r * 0.66f, r * 0.56f);
            arrowPath.lineTo(-r * 0.98f, r * 0.22f);
            arrowPath.close();
        } else if (glyph == 2) {
            // 2: STARLIGHT GEM — Faceted directional crystal diamond!
            arrowPath.moveTo(0f, -r * 1.00f);
            arrowPath.lineTo(r * 0.76f, -r * 0.08f);
            arrowPath.lineTo(r * 0.44f, r * 0.86f);
            arrowPath.lineTo(0f, r * 0.54f);
            arrowPath.lineTo(-r * 0.44f, r * 0.86f);
            arrowPath.lineTo(-r * 0.76f, -r * 0.08f);
            arrowPath.close();
        } else if (glyph == 5) {
            // 5: COSMIC HEART — Stylized directional heart pointing UP in local space!
            arrowPath.moveTo(0f, -r * 0.98f);
            arrowPath.cubicTo(r * 0.98f, -r * 0.12f, r * 1.02f, r * 0.88f, r * 0.40f, r * 0.86f);
            arrowPath.cubicTo(r * 0.14f, r * 0.84f, 0f, r * 0.56f, 0f, r * 0.42f);
            arrowPath.cubicTo(0f, r * 0.56f, -r * 0.14f, r * 0.84f, -r * 0.40f, r * 0.86f);
            arrowPath.cubicTo(-r * 1.02f, r * 0.88f, -r * 0.98f, -r * 0.12f, 0f, -r * 0.98f);
            arrowPath.close();
        } else {
            // 0: CLASSIC ARCADE — Chunky 3D beveled arrow!
            arrowPath.moveTo(0f, -r * 0.98f);
            arrowPath.lineTo(r * 0.96f, -r * 0.04f);
            arrowPath.lineTo(r * 0.70f, r * 0.26f);
            arrowPath.lineTo(r * 0.34f, -r * 0.06f);
            arrowPath.lineTo(r * 0.34f, r * 0.94f);
            arrowPath.lineTo(-r * 0.34f, r * 0.94f);
            arrowPath.lineTo(-r * 0.34f, -r * 0.06f);
            arrowPath.lineTo(-r * 0.70f, r * 0.26f);
            arrowPath.lineTo(-r * 0.96f, -r * 0.04f);
            arrowPath.close();
        }

        c.rotate(deg);
        // 1. Dark outer outline so notes pop cleanly off any club background
        pStroke.setColor(0xE0050814);
        pStroke.setStrokeWidth(strokeW * 2.8f);
        c.drawPath(arrowPath, pStroke);
        // 2. Body fill + 3D inset bevel highlight
        pFill.setColor(LowPolyEngine3D.blend(fillColor, 0xFF000000, 0.18f));
        c.drawPath(arrowPath, pFill);
        c.save();
        c.translate(0f, -r * 0.06f);
        c.scale(0.78f, 0.78f);
        pFill.setColor(fillColor);
        c.drawPath(arrowPath, pFill);
        c.translate(0f, -r * 0.10f);
        c.scale(0.55f, 0.55f);
        pFill.setColor((0x60 << 24) | (LowPolyEngine3D.blend(fillColor, 0xFFFFFFFF, 0.7f) & 0x00FFFFFF));
        c.drawPath(arrowPath, pFill);
        c.restore();
        // 3. Crisp bright rim
        pStroke.setColor(borderColor);
        pStroke.setStrokeWidth(strokeW);
        c.drawPath(arrowPath, pStroke);
        pStroke.setStrokeJoin(oldJoin);
        c.restore();
    }

    /** Hit explosion: expanding ghost arrow, shock ring and radial sparks (stronger for better judgments). */
    private void drawHitBurst(Canvas c, float cx, float cy, float arrowSize, int lane, float b, int judge) {
        int col = RhythmPlayerEngine.JUDGE_COLORS[judge];
        float t = 1f - b;                          // 0 -> 1 over the burst lifetime
        float ease = 1f - (1f - t) * (1f - t);     // ease-out expansion
        float strength = judge == RhythmPlayerEngine.JUDGE_MARVELOUS ? 1.0f
                : (judge == RhythmPlayerEngine.JUDGE_PERFECT ? 0.9f : (judge == RhythmPlayerEngine.JUDGE_GREAT ? 0.72f : 0.5f));

        // Soft glow disc
        int ga = (int) (150 * b * strength);
        pFill.setColor((ga << 24) | (col & 0x00FFFFFF));
        c.drawCircle(cx, cy, arrowSize * (0.42f + 0.30f * ease), pFill);

        // Ghost arrow flying outward + fading (white-hot core blending to judge colour)
        int ghostCol = LowPolyEngine3D.blend(0xFFFFFFFF, col, t);
        int aa = (int) (235 * b);
        c.saveLayerAlpha(cx - arrowSize * 1.2f, cy - arrowSize * 1.2f, cx + arrowSize * 1.2f, cy + arrowSize * 1.2f, aa);
        drawArcadeArrow(c, cx, cy, arrowSize * (1.0f + 0.45f * ease * strength), lane, ghostCol, 0xFFFFFFFF, 3.5f);
        c.restore();

        // Shock ring
        Paint.Style oldStyle = pStroke.getStyle();
        pStroke.setStyle(Paint.Style.STROKE);
        pStroke.setColor(((int) (230 * b) << 24) | (col & 0x00FFFFFF));
        pStroke.setStrokeWidth(3f + 9f * b * strength);
        c.drawCircle(cx, cy, arrowSize * (0.50f + 0.48f * ease * (0.6f + 0.4f * strength)), pStroke);
        if (judge == RhythmPlayerEngine.JUDGE_MARVELOUS) {
            pStroke.setColor(((int) (200 * b) << 24) | 0xFFFFFF);
            pStroke.setStrokeWidth(2f + 4f * b);
            c.drawCircle(cx, cy, arrowSize * (0.36f + 0.70f * ease), pStroke);
        }

        // Radial sparks
        Paint.Cap oldCap = pStroke.getStrokeCap();
        pStroke.setStrokeCap(Paint.Cap.ROUND);
        pStroke.setColor(((int) (255 * b) << 24) | (LowPolyEngine3D.blend(col, 0xFFFFFFFF, 0.4f) & 0x00FFFFFF));
        pStroke.setStrokeWidth(2.5f + 3.5f * b);
        int sparks = judge <= RhythmPlayerEngine.JUDGE_PERFECT ? 10 : 7;
        float r0 = arrowSize * (0.52f + 0.40f * ease);
        float r1 = r0 + arrowSize * 0.22f * b * strength;
        for (int i = 0; i < sparks; i++) {
            double a = (i + 0.5 * lane) * Math.PI * 2.0 / sparks;
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            c.drawLine(cx + ca * r0, cy + sa * r0, cx + ca * r1, cy + sa * r1, pStroke);
        }
        pStroke.setStrokeCap(oldCap);
        pStroke.setStyle(oldStyle);
    }

    private void drawNeonButton(Canvas c, RectF r, String label, int c1, int c2, int border, boolean glow, float pulse) {
        if (glow) {
            pStroke.setColor(((int) ((0.35f + 0.40f * pulse) * 255) << 24) | (border & 0x00FFFFFF));
            pStroke.setStrokeWidth(10f);
            tmp.set(r.left - 3, r.top - 3, r.right + 3, r.bottom + 3);
            c.drawRoundRect(tmp, 22, 22, pStroke);
        }
        pFill.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom, c1, c2, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, 18, 18, pFill);
        pFill.setShader(null);
        pStroke.setColor(border);
        pStroke.setStrokeWidth(3.5f);
        c.drawRoundRect(r, 18, 18, pStroke);

        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(r.height() * 0.46f);
        pText.setColor(0xFFFFFFFF);
        c.drawText(label, r.centerX(), r.centerY() + r.height() * 0.16f, pText);
    }

    private void drawToast(Canvas c, int w, int h, String msg, float alpha) {
        int a = (int) (Math.max(0f, Math.min(1f, alpha)) * 235);
        RectF r = new RectF(w * 0.22f, h * 0.87f, w * 0.78f, h * 0.945f);
        pFill.setColor((a << 24) | 0x000F172A);
        c.drawRoundRect(r, 16, 16, pFill);
        pStroke.setColor((a << 24) | 0x0022D3EE);
        pStroke.setStrokeWidth(2.5f);
        c.drawRoundRect(r, 16, 16, pStroke);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(h * 0.028f);
        pText.setColor((a << 24) | 0x00FFFFFF);
        c.drawText(msg, r.centerX(), r.centerY() + h * 0.01f, pText);
    }

    private static String ellipsize(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 2) + "..";
    }

    // ---- Touch Handling (Home buttons + Single-Screen multi-touch gameplay arrows!) ----

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        int idx = ev.getActionIndex();
        int pid = ev.getPointerId(idx);
        float x = ev.getX(idx), y = ev.getY(idx);

        if (state.screen == GameState.SCREEN_PLAYING) {
            if (action == MotionEvent.ACTION_DOWN && btnPauseTop.contains(x, y)) {
                if (actions != null) actions.onTopPauseClicked();
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN && singleScreenMode && btnToggleTouchTop.contains(x, y)) {
                if (actions != null) actions.onToggleSingleScreenTouchPad();
                return true;
            }
            return true;
        }

        if (action == MotionEvent.ACTION_DOWN && state.screen == GameState.SCREEN_HOME) {
            if (btnPad1Top.contains(x, y)) {
                if (actions != null) actions.onTopConfigPadClicked(0);
                return true;
            }
            if (btnPad2Top.contains(x, y)) {
                if (actions != null) actions.onTopConfigPadClicked(1);
                return true;
            }
        }
        return true;
    }
}
