package com.ytddr.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Dynamic Song-Peak Camera Director & 8-Style 3D Particle/Stage FX Catalog!
 *
 * - Pre-analyzes StepChart note density to detect musical chorus/energy peaks, plus schedules tasteful
 *   occasional random spotlight moments (smart 11-17s cooldown so camera motion pops without hurting arrow readability!).
 * - Picks P1 or P2 dynamically and executes one of 7 cinematic Cel-Comic/Cosmic-Dance camera moves:
 *     0: CAM_ORBIT_FLYBY     (sweeping 140-degree arc fly-by around the featured player!)
 *     1: CAM_HERO_ZOOM       (punchy beat-synced zoom-in to waist-up hero close-up + smooth pull-back)
 *     2: CAM_LOW_ANGLE_SWEEP (dramatic low-angle upward hero dolly)
 *     3: CAM_DIAGONAL_DOLLY  (stylish diagonal swoop past the dancer silhouette with Dutch roll)
 *     4: CAM_360_ORBIT_SPIN  (exhilarating full 360-degree spin around a featured dancer!)
 *     5: CAM_DUTCH_PUNCH     (snappy beat-locked camera punch + dynamic Cel-Comic Dutch tilt)
 *     6: CAM_DUO_PAN         (panoramic sweep gliding from P1 across to P2 and back!)
 * - ~1/3 of the time (~35%), triggers one of 6 dramatic Special Showstopper Dance Moves on the featured dancer!
 * - Fires one of 8 distinct 3D GLES20 Particle/Stage FX styles (Cosmic Ribbons, Starburst Nova,
 *   Confetti Shower, Neon Shockwaves, Floating Hearts, Laser Prism Shards, Comic Speedlines, Galaxy Fireflies)!
 */
public final class StageCameraDirector {

    // 57 Cinematic Gameplay Camera Moves (7 originals + 50 brand-new swoops, spins, zooms, crane booms, rolls & rushes!)
    public static final int CAM_ORBIT_FLYBY         = 0;
    public static final int CAM_HERO_ZOOM           = 1;
    public static final int CAM_LOW_ANGLE_SWEEP     = 2;
    public static final int CAM_DIAGONAL_DOLLY      = 3;
    public static final int CAM_360_ORBIT_SPIN      = 4;
    public static final int CAM_DUTCH_PUNCH         = 5;
    // Orbits & Spins (6..15)
    public static final int CAM_CORKSCREW_RISE      = 6;
    public static final int CAM_TORNADO_360         = 7;
    public static final int CAM_DOUBLE_720          = 8;
    public static final int CAM_REVERSE_360         = 9;
    public static final int CAM_ELLIPTICAL_COMET    = 10;
    public static final int CAM_SPIRAL_DIVEBOMB     = 11;
    public static final int CAM_LOWRIDER_360        = 12;
    public static final int CAM_HIGHCRANE_360       = 13;
    public static final int CAM_PENDULUM_ORBIT      = 14;
    public static final int CAM_INFINITY_FIG8       = 15;
    // Swoops, Slingshots & Cranes (16..25)
    public static final int CAM_SLINGSHOT_WHIP      = 16;
    public static final int CAM_OVERHEAD_SPIRAL     = 17;
    public static final int CAM_FLOORSKIM_ROCKET    = 18;
    public static final int CAM_SKYDROP_SWOOP       = 19;
    public static final int CAM_JIB_CRANE_ARCH      = 20;
    public static final int CAM_ROLLERCOASTER_DIP   = 21;
    public static final int CAM_BOOMERANG_ARC       = 22;
    public static final int CAM_CATWALK_GLIDE       = 23;
    public static final int CAM_BALCONY_NOSEDIVE    = 24;
    public static final int CAM_CORKSCREW_PULLBACK  = 25;
    // Zooms, Vertigo & Lens Tricks (26..35)
    public static final int CAM_VERTIGO_DOLLY       = 26;
    public static final int CAM_REVERSE_VERTIGO     = 27;
    public static final int CAM_CRASH_ZOOM          = 28;
    public static final int CAM_BEAT_STOMP_ZOOM     = 29;
    public static final int CAM_SNIPER_TELEPHOTO    = 30;
    public static final int CAM_FISHEYE_SKATE       = 31;
    public static final int CAM_BREATHING_MACRO     = 32;
    public static final int CAM_TRIPLE_STEP_ZOOM    = 33;
    public static final int CAM_HEARTBEAT_PULSE     = 34;
    public static final int CAM_TUNNEL_WARP         = 35;
    // Tilts, Rolls & Action-Movie Moves (36..45)
    public static final int CAM_BARREL_ROLL_SWOOP   = 36;
    public static final int CAM_HALF_INVERTED_FLIP  = 37;
    public static final int CAM_METRONOME_TILT      = 38;
    public static final int CAM_BULLET_TIME_FREEZE  = 39;
    public static final int CAM_WHIP_PAN_SNAP       = 40;
    public static final int CAM_MATRIX_ARC          = 41;
    public static final int CAM_DRIFTING_CHASE      = 42;
    public static final int CAM_SEESAW_ROCK         = 43;
    public static final int CAM_ZIGZAG_LIGHTNING    = 44;
    public static final int CAM_CORKSCREW_BARREL    = 45;
    // Concert, Crowd & Spotlight Angles (46..55)
    public static final int CAM_CROWD_POV_SURGE     = 46;
    public static final int CAM_DJ_BOOTH_OVERLOOK   = 47;
    public static final int CAM_SNEAKER_TILT_UP     = 48;
    public static final int CAM_HEAD_TO_TOE_SCAN    = 49;
    public static final int CAM_WINGSTAGE_PEEK      = 50;
    public static final int CAM_VIP_BALCONY_GLIDE   = 51;
    public static final int CAM_BACKSTAGE_HALO      = 52;
    public static final int CAM_SIDE_PROFILE_TRACK  = 53;
    public static final int CAM_TRIPLE_CUT_MONTAGE  = 54;
    public static final int CAM_EPIC_FINALE_CRANE   = 55;
    // 2-Player Exclusive (keep last so 1P cleanly excludes it via CAM_COUNT - 1)
    public static final int CAM_DUO_PAN             = 56;
    public static final int CAM_COUNT               = 57;

    public static final String[] CAM_NAMES = {
            "ORBIT FLY-BY", "HERO CLOSE-UP", "LOW-ANGLE SWEEP",
            "DIAGONAL SWOOP", "360° COSMIC ORBIT", "BEAT PUNCH",
            "CORKSCREW RISE", "360° TORNADO WAVE", "720° WHIRLWIND",
            "REVERSE 360° ORBIT", "ELLIPTICAL COMET", "SPIRAL DIVE-BOMB",
            "LOW-RIDER 360°", "HIGH-CRANE 360°", "PENDULUM HALF-ORBIT",
            "INFINITY FIGURE-8", "SLINGSHOT SWOOP", "BIRD'S-EYE SPIRAL",
            "FLOOR-SKIM ROCKET", "SKY-DROP SWOOP", "JIB CRANE ARCH",
            "ROLLERCOASTER DIP", "BOOMERANG ARC", "CATWALK GLIDE",
            "BALCONY NOSEDIVE", "CORKSCREW PULLBACK", "VERTIGO DOLLY ZOOM",
            "REVERSE VERTIGO", "CRASH-ZOOM PUNCH", "BEAT-STOMP ZOOM",
            "SNIPER TELEPHOTO", "FISHEYE SKATE-CAM", "BREATHING MACRO",
            "TRIPLE STEP-ZOOM", "HEARTBEAT PULSE", "TUNNEL WARP",
            "BARREL ROLL SWOOP", "INVERTED FLIP", "METRONOME TILT",
            "BULLET-TIME ARC", "WHIP-PAN SNAP", "MATRIX SWEEP",
            "DRIFT CHASE-CAM", "SEESAW ROCK", "ZIG-ZAG LIGHTNING",
            "CORKSCREW BARREL", "CROWD POV RUSH", "DJ BOOTH OVERLOOK",
            "SNEAKER TILT-UP", "HEAD-TO-TOE SCAN", "WING-STAGE PEEK",
            "VIP BALCONY GLIDE", "BACKSTAGE HALO", "SIDE-PROFILE TRACK",
            "TRIPLE-CUT MONTAGE", "EPIC FINALE CRANE", "DUO STAGE PAN"
    };

    // 14 3D GLES20 Particle & Club Light-Show FX Styles (8 particle styles + 6 nightclub light effects!)
    public static final int FX_COSMIC_RIBBONS    = 0;
    public static final int FX_STARBURST_NOVA    = 1;
    public static final int FX_CONFETTI_SHOWER   = 2;
    public static final int FX_NEON_SHOCKWAVES   = 3;
    public static final int FX_FLOATING_HEARTS   = 4;
    public static final int FX_LASER_PRISMS      = 5;
    public static final int FX_COMIC_SPEEDLINES  = 6;
    public static final int FX_GALAXY_FIREFLIES  = 7;
    public static final int FX_LASER_SWEEP       = 8;  // Sweeping volumetric dual club laser fans!
    public static final int FX_DISCO_BALL_DOTS   = 9;  // Spinning 3D disco-ball mirror dot shower!
    public static final int FX_CLUB_STROBE_BEAMS = 10; // Beat-synced nightclub strobe spotlight beams!
    public static final int FX_NEON_PILLARS      = 11; // Rising glowing floor spotlight columns!
    public static final int FX_UV_PLASMA_ARCS    = 12; // Ultraviolet/neon-mint electric plasma rings!
    public static final int FX_AURORA_CURTAIN    = 13; // Shimmering psychedelic club aurora light curtain!
    public static final int FX_COUNT             = 14;

    public static final class CameraFrame {
        public float ex, ey, ez;     // Eye position
        public float cx, cy, cz;     // Look-at target
        public float fovDeg = 38f;
        public float rollDeg = 0f;   // Dutch tilt!
        public boolean spotlightActive = false;
        public String bannerText = "";
    }

    public final CameraFrame out = new CameraFrame();

    private final List<Float> peakTimesSec = new ArrayList<>();
    private int nextPeakIdx = 0;
    private float nextRandomSec = 14f;
    private float cooldownUntilSec = 6f;

    // Active camera event state + non-repeating shuffled bag so all 57 moves shine before repeating!
    private boolean eventActive = false;
    private int activeCamMove = CAM_ORBIT_FLYBY;
    private int lastCamMove = -1;
    private final int[] camShuffleBag = new int[CAM_COUNT];
    private int camShuffleCursor = CAM_COUNT;
    private int activeFxStyle = FX_COSMIC_RIBBONS;
    private int featuredPlayer = 0;
    private boolean specialTriggered = false;
    private String activeSpecialName = "";
    private float eventStartSec = 0f;
    private float eventDurSec = 5.0f;

    // Always-alive Steadicam Hover + Musical Angle Changes every 8-12 beats (NEVER static!)
    private int baseAngleIdx = 0;
    private int lastAngleChangeBlock = -1;
    private float smoothEx = 0f, smoothEy = 1.32f, smoothEz = 3.95f;
    private float smoothCx = 0f, smoothCy = 1.02f, smoothCz = 0f;
    private float smoothFov = 38f, smoothRoll = 0f;
    private boolean camInitialized = false;

    // Ambient / combo-triggered secondary particle burst + autonomous random nightclub light-show!
    private int ambientFxStyle = FX_COSMIC_RIBBONS;
    private float burstTimer = 0f;
    private int burstFxStyle = FX_STARBURST_NOVA;
    private float burstCenterX = 0f;
    private int clubLightStyle = FX_LASER_SWEEP;
    private float clubLightTimer = 0f;
    private float nextClubLightSec = 5.0f;

    private final Random rng = new Random(System.nanoTime());

    /** Pre-analyzes StepChart note density to locate true musical chorus / climax peaks! */
    public void prepareForSong(StepChart chart) {
        peakTimesSec.clear();
        nextPeakIdx = 0;
        eventActive = false;
        burstTimer = 0f;
        cooldownUntilSec = 5.5f;
        nextRandomSec = 9.5f + rng.nextFloat() * 5f;
        ambientFxStyle = FX_COSMIC_RIBBONS;
        baseAngleIdx = 0;
        lastAngleChangeBlock = -1;
        camInitialized = false;

        if (chart == null || chart.notes == null || chart.notes.size() < 16) return;

        float dur = Math.max(10f, chart.durationSec);
        int bins = Math.max(1, (int) (dur / 2.0f));
        float[] density = new float[bins];
        for (int i = 0; i < chart.notes.size(); i++) {
            int b = (int) (chart.notes.get(i).timeSec / 2.0f);
            if (b >= 0 && b < bins) density[b] += 1f;
        }
        float avg = 0f;
        for (float d : density) avg += d;
        avg /= Math.max(1, bins);

        float lastPeak = 4f;
        for (int b = 4; b < bins - 3; b++) {
            float t = b * 2.0f;
            if (t - lastPeak < 13.5f) continue;
            // Local energy peak meaningfully above song average (chorus / drop!)
            if (density[b] >= avg * 1.28f && density[b] >= density[b - 1] && density[b] >= density[b + 1]) {
                peakTimesSec.add(t);
                lastPeak = t;
            }
        }
    }

    /** Fires a quick celebratory 3D particle burst (e.g., on 25/50/100 combos or Marvelous streaks!). */
    public void triggerComboBurst(int playerIdx, boolean twoPlayer) {
        burstTimer = 2.6f;
        burstFxStyle = rng.nextInt(FX_COUNT);
        burstCenterX = twoPlayer ? (playerIdx == 0 ? -0.82f : 0.82f) : 0f;
    }

    /** Updates camera trajectory & triggers peak/random fly-bys + ~1/3 chance Special Moves! */
    public CameraFrame updateGameplayCamera(float songSec, float dt, float beatPhase,
                                            boolean twoPlayer, GameState state) {
        if (burstTimer > 0f) burstTimer = Math.max(0f, burstTimer - dt);
        if (clubLightTimer > 0f) {
            clubLightTimer = Math.max(0f, clubLightTimer - dt);
        } else if (songSec >= nextClubLightSec && songSec > 2.5f) {
            // Randomly fire a vivid nightclub lighting effect (laser fans, disco ball dots, strobe beams, neon pillars, UV arcs, aurora!)
            clubLightStyle = FX_LASER_SWEEP + rng.nextInt(FX_COUNT - FX_LASER_SWEEP);
            clubLightTimer = 4.0f + rng.nextFloat() * 3.5f;
            nextClubLightSec = songSec + clubLightTimer + 2.5f + rng.nextFloat() * 4.0f;
        }

        // ALWAYS-ALIVE CINEMATIC STEADICAM HOVER + MUSICAL ANGLE SHIFTS EVERY 12 BEATS (NEVER STATIC!)
        int angleBlock = Math.max(0, (int) Math.floor(Math.max(0f, beatPhase) / 12f));
        if (angleBlock != lastAngleChangeBlock) {
            lastAngleChangeBlock = angleBlock;
            if (angleBlock == 0) {
                baseAngleIdx = 0;
            } else {
                int nextAng = (baseAngleIdx + 1 + rng.nextInt(4)) % 6;
                baseAngleIdx = nextAng;
            }
        }

        float hoverX = (float) Math.sin(beatPhase * 0.42f) * 0.58f;
        float hoverY = (float) Math.sin(beatPhase * 0.29f + 1.1f) * 0.16f;
        float hoverZ = (float) Math.cos(beatPhase * 0.34f) * 0.28f;
        float focusX = twoPlayer ? ((baseAngleIdx % 2 == 0) ? -0.35f : 0.35f) : 0f;

        float baseEx, baseEy, baseEz, baseCx = focusX, baseCy = 1.15f, baseCz = 0f, baseFov = twoPlayer ? 43f : 41f, baseRoll = 0f;
        float distScale = twoPlayer ? 1.16f : 1.0f;
        switch (baseAngleIdx) {
            case 0: // Dynamic Front Hero Hover (frames dancer + modeled crowd + DJ booth + projector wall behind!)
                baseEx = hoverX * 1.15f;
                baseEy = 1.26f + hoverY;
                baseEz = (3.85f + hoverZ) * distScale;
                baseRoll = -hoverX * 3.5f;
                break;
            case 1: // 3/4 Stage-Left Crane Angle (shows dancer + Neon Club Bar & right crowd!)
                baseEx = -1.65f + hoverX * 0.65f;
                baseEy = 1.56f + hoverY;
                baseEz = (3.35f + hoverZ) * distScale;
                baseCx = focusX + 0.18f; baseCy = 1.04f;
                baseRoll = 4.2f;
                break;
            case 2: // 3/4 Stage-Right Low Hero (dramatic upward angle + towering Speakers & DJ!)
                baseEx = 1.58f + hoverX * 0.65f;
                baseEy = 0.78f + hoverY * 0.6f;
                baseEz = (3.20f + hoverZ) * distScale;
                baseCx = focusX - 0.12f; baseCy = 1.12f;
                baseRoll = -4.8f;
                break;
            case 3: // Wide Club Floor Glide (shows dense 34-person dancing crowd, DJ & Bar!)
                baseEx = hoverX * 1.45f;
                baseEy = 1.68f + hoverY;
                baseEz = (4.35f + hoverZ) * distScale;
                baseCx = 0f; baseCy = 1.05f;
                baseFov = 42f;
                baseRoll = -hoverX * 2.5f;
                break;
            case 4: // Intimate Waist-Up Idol Hover (close-up on expressions, hair & Cosmic wrist work!)
                baseEx = focusX + hoverX * 0.90f;
                baseEy = 1.28f + hoverY * 0.5f;
                baseEz = (2.68f + hoverZ * 0.5f) * distScale;
                baseCx = focusX; baseCy = 1.20f;
                baseFov = 34f;
                baseRoll = hoverX * 4.0f;
                break;
            default: // High Club Balcony Diagonal Sweep!
                baseEx = -1.35f + hoverX * 1.10f;
                baseEy = 1.98f + hoverY;
                baseEz = (3.55f + hoverZ) * distScale;
                baseCx = 0f; baseCy = 0.98f;
                baseRoll = 3.2f;
                break;
        }

        // Check if we should launch a dramatic song-peak fly-by / orbit event!
        if (!eventActive && songSec >= cooldownUntilSec && songSec > 4.0f) {
            boolean hitPeak = false;
            while (nextPeakIdx < peakTimesSec.size() && peakTimesSec.get(nextPeakIdx) < songSec - 1.0f) {
                nextPeakIdx++;
            }
            if (nextPeakIdx < peakTimesSec.size() && songSec >= peakTimesSec.get(nextPeakIdx)) {
                hitPeak = true;
                nextPeakIdx++;
            }
            boolean hitRandom = (!hitPeak && songSec >= nextRandomSec);

            if (hitPeak || hitRandom) {
                launchSpotlightEvent(songSec, twoPlayer, hitPeak, state);
            }
        }

        float tgtEx = baseEx, tgtEy = baseEy, tgtEz = baseEz;
        float tgtCx = baseCx, tgtCy = baseCy, tgtCz = baseCz;
        float tgtFov = baseFov, tgtRoll = baseRoll;
        boolean spotActive = false;
        String banner = "";

        if (eventActive) {
            float elapsed = songSec - eventStartSec;
            if (elapsed >= eventDurSec || elapsed < 0f) {
                eventActive = false;
                // Wrap smoothRoll cleanly back into [-180, 180] so 360 barrel rolls never unwind backward!
                while (smoothRoll > 180f) smoothRoll -= 360f;
                while (smoothRoll < -180f) smoothRoll += 360f;
            } else {
                float u = elapsed / eventDurSec;
                float blendIn  = smoothstep(0.00f, 0.22f, u);
                float blendOut = 1f - smoothstep(0.78f, 1.00f, u);
                float blend = blendIn * blendOut;

                float targetX = twoPlayer ? (featuredPlayer == 0 ? -0.82f : 0.82f) : 0f;
                float fx = baseEx, fy = baseEy, fz = baseEz;
                float lx = targetX, ly = 1.08f, lz = 0f;
                float fov = 34f, roll = 0f;
                boolean additiveRoll = false;
                boolean snappyCut = false;
                float beatPulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.2);
                float dir = (featuredPlayer == 0) ? 1f : -1f;
                float easedU = u * u * (3f - 2f * u);
                float piU = u * (float) Math.PI;
                float sinPiU = (float) Math.sin(piU);

                switch (activeCamMove) {
                    case CAM_ORBIT_FLYBY: {
                        float ang = (float) Math.toRadians(-72.0 + u * 144.0) * dir;
                        float rad = 2.65f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.18f + 0.25f * sinPiU;
                        fz = (float) Math.cos(ang) * rad;
                        roll = sinPiU * (7.5f * dir);
                        break;
                    }
                    case CAM_HERO_ZOOM: {
                        fx = targetX + (float) Math.sin(piU * 1.4f) * 0.65f;
                        fy = 1.24f + 0.10f * sinPiU;
                        fz = 2.95f - 0.85f * sinPiU;
                        ly = 1.22f; roll = -5.5f * sinPiU; fov = 32f;
                        break;
                    }
                    case CAM_LOW_ANGLE_SWEEP: {
                        float sweep = (u - 0.5f) * 2.3f;
                        fx = targetX + sweep; fy = 0.52f + 0.25f * sinPiU; fz = 2.55f;
                        ly = 1.16f; roll = sweep * 5.2f; fov = 36f;
                        break;
                    }
                    case CAM_DIAGONAL_DOLLY: {
                        float s = u * 2f - 1f;
                        fx = targetX + s * 1.75f; fy = 1.76f - u * 0.90f; fz = 2.38f + 0.50f * Math.abs(s);
                        roll = -9.5f * sinPiU; fov = 35f;
                        break;
                    }
                    case CAM_360_ORBIT_SPIN: {
                        float ang = easedU * (float) (Math.PI * 2.0);
                        float rad = 2.80f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.18f + 0.30f * (float) Math.sin(ang);
                        fz = (float) Math.cos(ang) * rad;
                        roll = 6.5f * (float) Math.sin(ang); fov = 35f;
                        break;
                    }
                    case CAM_DUTCH_PUNCH: {
                        float sign = (((int) Math.floor(beatPhase)) % 2 == 0) ? 1f : -1f;
                        fx = targetX + sign * 0.72f; fy = 1.15f - 0.14f * beatPulse; fz = 2.68f - 0.44f * beatPulse;
                        ly = 1.12f; roll = sign * (7.5f + 3.0f * beatPulse); fov = 33f - 2.5f * beatPulse;
                        break;
                    }
                    // ---- ORBITS & SPINS (6..15) ----
                    case CAM_CORKSCREW_RISE: {
                        float ang = easedU * (float) Math.toRadians(300.0) * dir;
                        float rad = lerp(2.25f, 3.05f, easedU);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = lerp(0.46f, 2.38f, easedU);
                        fz = (float) Math.cos(ang) * rad;
                        ly = lerp(0.95f, 1.18f, easedU);
                        roll = dir * 10.5f * sinPiU; fov = lerp(39f, 33f, easedU);
                        break;
                    }
                    case CAM_TORNADO_360: {
                        float ang = easedU * (float) (Math.PI * 2.0) * (-dir);
                        float rad = 2.65f - 0.42f * (float) Math.sin(ang * 2f);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.28f - 0.68f * (float) Math.cos(ang);
                        fz = (float) Math.cos(ang) * rad;
                        ly = 1.12f; roll = -dir * 11.0f * (float) Math.sin(ang);
                        fov = 36f + 4.5f * sinPiU;
                        break;
                    }
                    case CAM_DOUBLE_720: {
                        float ang = easedU * (float) (Math.PI * 4.0) * dir;
                        float rad = 2.75f - 0.55f * sinPiU;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.15f + 0.42f * (float) Math.sin(ang * 0.5f);
                        fz = (float) Math.cos(ang) * rad;
                        roll = dir * 13.0f * sinPiU; fov = 38f + 4f * sinPiU;
                        break;
                    }
                    case CAM_REVERSE_360: {
                        float ang = -easedU * (float) (Math.PI * 2.0) * dir;
                        float rad = 2.55f + 0.35f * (float) Math.cos(ang);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.42f - 0.35f * (float) Math.sin(ang);
                        fz = (float) Math.cos(ang) * rad;
                        roll = -dir * 9.5f * (float) Math.sin(ang); fov = 34f;
                        break;
                    }
                    case CAM_ELLIPTICAL_COMET: {
                        float ang = easedU * (float) (Math.PI * 2.0) * dir;
                        fx = targetX + (float) Math.sin(ang) * 3.35f;
                        fy = 1.12f + 0.32f * (float) Math.sin(ang * 2f);
                        fz = (float) Math.cos(ang) * 1.95f;
                        roll = dir * 12.0f * (float) Math.cos(ang); fov = 37f + 5f * (float) Math.abs(Math.cos(ang));
                        break;
                    }
                    case CAM_SPIRAL_DIVEBOMB: {
                        float ang = easedU * (float) Math.toRadians(320.0) * (-dir);
                        float rad = lerp(3.15f, 1.98f, easedU);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = lerp(2.95f, 0.56f, easedU);
                        fz = (float) Math.cos(ang) * rad;
                        ly = lerp(1.00f, 1.24f, easedU);
                        roll = -dir * 12.0f * sinPiU; fov = lerp(42f, 32f, easedU);
                        break;
                    }
                    case CAM_LOWRIDER_360: {
                        float ang = easedU * (float) (Math.PI * 2.0) * dir;
                        float rad = 2.42f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 0.46f + 0.14f * (float) Math.sin(ang * 2f);
                        fz = (float) Math.cos(ang) * rad;
                        ly = 1.24f; roll = dir * 8.0f * (float) Math.sin(ang); fov = 41f;
                        break;
                    }
                    case CAM_HIGHCRANE_360: {
                        float ang = easedU * (float) (Math.PI * 2.0) * (-dir);
                        float rad = 3.10f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 2.55f + 0.25f * sinPiU;
                        fz = (float) Math.cos(ang) * rad;
                        ly = 0.96f; roll = -dir * 7.0f * (float) Math.sin(ang); fov = 39f;
                        break;
                    }
                    case CAM_PENDULUM_ORBIT: {
                        float ang = (float) Math.sin(u * Math.PI * 2.5f) * (float) Math.toRadians(86.0) * dir;
                        float rad = 2.55f - 0.30f * (float) Math.cos(ang * 2f);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.22f + 0.42f * (float) Math.abs(Math.sin(ang));
                        fz = (float) Math.cos(ang) * rad;
                        roll = -ang * 14f; fov = 36f;
                        break;
                    }
                    case CAM_INFINITY_FIG8: {
                        float t = u * (float) (Math.PI * 2.0);
                        fx = targetX + dir * (float) Math.sin(t) * 2.15f;
                        fy = 1.26f + (float) Math.sin(t * 2f) * 0.58f;
                        fz = 2.65f + (float) Math.cos(t) * 0.65f;
                        roll = -dir * (float) Math.cos(t) * 11.5f; fov = 36f;
                        break;
                    }
                    // ---- SWOOPS, SLINGSHOTS & CRANES (16..25) ----
                    case CAM_SLINGSHOT_WHIP: {
                        float s = u * 2f - 1f;
                        float close = 1f - s * s;
                        fx = targetX + dir * (float) Math.sin(s * Math.PI * 0.55f) * 2.55f;
                        fy = 1.48f - 0.48f * close + 0.18f * s;
                        fz = 3.15f - 1.38f * close;
                        ly = 1.12f + 0.08f * close;
                        roll = -dir * 13.5f * close * (float) Math.cos(s * Math.PI * 0.35f);
                        fov = 35f + 11f * close;
                        break;
                    }
                    case CAM_OVERHEAD_SPIRAL: {
                        float ang = (float) Math.toRadians(-110.0 + u * 230.0) * dir;
                        float rad = lerp(2.85f, 1.55f, sinPiU);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = lerp(1.35f, 3.05f, sinPiU);
                        fz = (float) Math.cos(ang) * rad;
                        ly = lerp(1.08f, 0.88f, sinPiU);
                        roll = 8.5f * (float) Math.sin(piU * 2f); fov = lerp(37f, 44f, sinPiU);
                        break;
                    }
                    case CAM_FLOORSKIM_ROCKET: {
                        float rocket = smoothstep(0.42f, 0.95f, u);
                        fx = targetX + dir * (0.45f * (1f - rocket) - 0.65f * rocket);
                        fy = lerp(0.38f, 2.75f, rocket * rocket);
                        fz = lerp(4.10f, 1.85f, smoothstep(0f, 0.55f, u)) + 0.95f * rocket;
                        ly = lerp(1.22f, 1.00f, rocket);
                        roll = dir * (-9f + 18f * rocket); fov = lerp(46f, 36f, rocket);
                        break;
                    }
                    case CAM_SKYDROP_SWOOP: {
                        float drop = smoothstep(0.05f, 0.62f, u);
                        float bounce = (float) Math.sin(Math.max(0f, u - 0.55f) * 14f) * (1f - u) * 0.18f;
                        fx = targetX + dir * lerp(-1.35f, 0.45f, u);
                        fy = lerp(3.15f, 0.85f, drop) + bounce;
                        fz = lerp(2.85f, 2.05f, drop);
                        ly = 1.18f; roll = dir * (12f * (1f - drop) - 5f * drop); fov = lerp(44f, 33f, drop);
                        break;
                    }
                    case CAM_JIB_CRANE_ARCH: {
                        float s = u * 2f - 1f;
                        fx = targetX + dir * s * 2.45f;
                        fy = 0.72f + 2.15f * sinPiU;
                        fz = 2.75f - 0.55f * sinPiU;
                        ly = 1.05f; roll = -dir * s * 10.5f; fov = 37f;
                        break;
                    }
                    case CAM_ROLLERCOASTER_DIP: {
                        float s = u * 2f - 1f;
                        fx = targetX + dir * s * 2.35f;
                        fy = 1.32f + 0.78f * (float) Math.sin(u * Math.PI * 3.0f);
                        fz = 2.45f + 0.55f * (float) Math.cos(u * Math.PI * 3.0f);
                        roll = dir * 13.0f * (float) Math.cos(u * Math.PI * 3.0f); fov = 39f;
                        break;
                    }
                    case CAM_BOOMERANG_ARC: {
                        float outArc = (float) Math.sin(piU);
                        float ang = dir * outArc * (float) Math.toRadians(105.0);
                        float rad = lerp(2.05f, 3.65f, outArc);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.08f + 0.75f * outArc;
                        fz = (float) Math.cos(ang) * rad;
                        roll = -dir * 11f * (float) Math.cos(piU); fov = lerp(32f, 43f, outArc);
                        break;
                    }
                    case CAM_CATWALK_GLIDE: {
                        float push = smoothstep(0.05f, 0.82f, u);
                        fx = targetX + (float) Math.sin(piU * 2f) * 0.42f;
                        fy = 0.58f + 0.16f * push;
                        fz = lerp(4.25f, 1.88f, push);
                        ly = 1.20f; roll = -(float) Math.sin(piU * 2f) * 6.5f; fov = lerp(38f, 31f, push);
                        break;
                    }
                    case CAM_BALCONY_NOSEDIVE: {
                        float dive = easedU;
                        fx = targetX + dir * lerp(-2.65f, 1.25f, dive);
                        fy = lerp(2.85f, 0.62f, dive);
                        fz = lerp(3.45f, 1.92f, dive);
                        ly = lerp(1.02f, 1.22f, dive);
                        roll = dir * lerp(14f, -10f, dive); fov = lerp(42f, 34f, dive);
                        break;
                    }
                    case CAM_CORKSCREW_PULLBACK: {
                        float ang = easedU * (float) Math.toRadians(220.0) * dir;
                        float rad = lerp(1.75f, 4.35f, easedU);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = lerp(1.28f, 2.05f, easedU);
                        fz = (float) Math.cos(ang) * rad;
                        ly = 1.12f; roll = dir * 9f * sinPiU; fov = lerp(30f, 44f, easedU);
                        break;
                    }
                    // ---- ZOOMS, VERTIGO & LENS TRICKS (26..35) ----
                    case CAM_VERTIGO_DOLLY: {
                        float driftX = (float) Math.sin(piU * 1.5f) * 0.52f;
                        fx = targetX + driftX; fy = 1.16f - 0.14f * sinPiU;
                        fz = lerp(2.05f, 4.45f, sinPiU);
                        ly = 1.14f; fov = lerp(52f, 23f, sinPiU); roll = -driftX * 8.0f;
                        break;
                    }
                    case CAM_REVERSE_VERTIGO: {
                        float driftX = (float) Math.sin(piU * 1.5f) * -0.45f;
                        fx = targetX + driftX; fy = 1.06f + 0.12f * sinPiU;
                        fz = lerp(4.55f, 1.85f, sinPiU);
                        ly = 1.16f; fov = lerp(23f, 55f, sinPiU); roll = driftX * 9.0f;
                        break;
                    }
                    case CAM_CRASH_ZOOM: {
                        float snap = smoothstep(0.08f, 0.24f, u) * (1f - smoothstep(0.72f, 0.90f, u));
                        fx = targetX + dir * 0.28f * snap;
                        fy = 1.32f; fz = lerp(3.85f, 1.68f, snap);
                        ly = 1.32f; fov = lerp(42f, 25f, snap); roll = -dir * 7.5f * snap;
                        snappyCut = true;
                        break;
                    }
                    case CAM_BEAT_STOMP_ZOOM: {
                        float sweepX = (float) Math.sin(piU * 2f) * 0.95f;
                        fx = targetX + sweepX;
                        fy = 1.14f - 0.16f * beatPulse;
                        fz = 2.85f - 0.72f * beatPulse;
                        ly = 1.15f; fov = 38f - 8.5f * beatPulse; roll = -sweepX * 6f;
                        snappyCut = true;
                        break;
                    }
                    case CAM_SNIPER_TELEPHOTO: {
                        float pan = (u - 0.5f) * 2.2f * dir;
                        fx = targetX + pan; fy = 1.24f; fz = 5.45f;
                        ly = 1.18f; fov = 19f; roll = -pan * 2.5f;
                        break;
                    }
                    case CAM_FISHEYE_SKATE: {
                        float ang = (float) Math.toRadians(-55.0 + u * 110.0) * dir;
                        float rad = 1.72f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 0.54f + 0.18f * (float) Math.sin(beatPhase * 2.2f);
                        fz = (float) Math.cos(ang) * rad;
                        ly = 1.14f; fov = 58f; roll = dir * 15f * (float) Math.cos(piU);
                        break;
                    }
                    case CAM_BREATHING_MACRO: {
                        float breath = (float) Math.sin(u * Math.PI * 3f);
                        fx = targetX + dir * (0.48f * (float) Math.cos(piU));
                        fy = 1.34f + 0.10f * breath;
                        fz = 1.98f + 0.34f * breath;
                        ly = 1.30f; fov = 29f + 4f * breath; roll = dir * 5.5f * breath;
                        break;
                    }
                    case CAM_TRIPLE_STEP_ZOOM: {
                        int step = (u < 0.25f) ? 0 : (u < 0.50f ? 1 : (u < 0.78f ? 2 : 0));
                        fx = targetX + dir * (step == 1 ? -0.45f : (step == 2 ? 0.35f : 0f));
                        fy = 1.16f + step * 0.08f;
                        fz = 3.65f - step * 0.85f;
                        ly = 1.18f + step * 0.06f;
                        fov = 40f - step * 6.5f;
                        roll = dir * (step == 1 ? -8f : (step == 2 ? 10f : 0f));
                        snappyCut = true;
                        break;
                    }
                    case CAM_HEARTBEAT_PULSE: {
                        float m = (beatPhase * 0.5f) - (float) Math.floor(beatPhase * 0.5f);
                        float p1 = (float) Math.exp(-Math.pow((m - 0.08f) * 14f, 2));
                        float p2 = (float) Math.exp(-Math.pow((m - 0.26f) * 16f, 2)) * 0.75f;
                        float hb = Math.min(1f, p1 + p2);
                        fx = targetX + (float) Math.sin(piU) * 0.65f * dir;
                        fy = 1.15f; fz = 2.72f - 0.58f * hb;
                        fov = 36f - 7.5f * hb; roll = dir * 7f * hb;
                        snappyCut = true;
                        break;
                    }
                    case CAM_TUNNEL_WARP: {
                        float warp = sinPiU;
                        fx = targetX + (float) Math.sin(piU * 2f) * 0.45f;
                        fy = 1.16f + 0.24f * warp;
                        fz = lerp(2.25f, 5.15f, warp);
                        fov = lerp(34f, 58f, warp); roll = 12f * (float) Math.sin(piU * 2f);
                        break;
                    }
                    // ---- TILTS, ROLLS & ACTION-MOVIE MOVES (36..45) ----
                    case CAM_BARREL_ROLL_SWOOP: {
                        float s = u * 2f - 1f;
                        fx = targetX + dir * s * 1.45f;
                        fy = 1.24f + 0.22f * sinPiU;
                        fz = 2.65f - 0.40f * sinPiU;
                        fov = 38f;
                        roll = dir * easedU * 360f;
                        additiveRoll = true;
                        break;
                    }
                    case CAM_HALF_INVERTED_FLIP: {
                        float flip = smoothstep(0.14f, 0.40f, u) * (1f - smoothstep(0.60f, 0.86f, u));
                        fx = targetX + dir * (float) Math.sin(piU) * 1.15f;
                        fy = 1.22f; fz = 2.75f - 0.35f * flip;
                        fov = 37f; roll = dir * 180f * flip;
                        additiveRoll = true;
                        break;
                    }
                    case CAM_METRONOME_TILT: {
                        float beatSign = (((int) Math.floor(beatPhase)) % 2 == 0) ? 1f : -1f;
                        fx = targetX + beatSign * 0.88f;
                        fy = 1.14f; fz = 2.55f - 0.25f * beatPulse;
                        roll = beatSign * 22f; fov = 36f;
                        snappyCut = true;
                        break;
                    }
                    case CAM_BULLET_TIME_FREEZE: {
                        // Fast swoop in, ultra-slow bullet-time arc across the middle, fast whip out!
                        float s = u * 2f - 1f; // -1..1
                        float bt = (s * s * s) * 0.72f + s * 0.28f; // plateaus right through center!
                        float ang = bt * (float) Math.toRadians(115.0) * dir;
                        float rad = 2.15f + 0.65f * Math.abs(bt);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.16f - 0.16f * (1f - Math.abs(bt));
                        fz = (float) Math.cos(ang) * rad;
                        roll = dir * 9f * (1f - Math.abs(bt)); fov = 33f;
                        break;
                    }
                    case CAM_WHIP_PAN_SNAP: {
                        float whip = (float) Math.tanh((u - 0.5f) * 6.5f);
                        fx = targetX + dir * whip * 2.55f;
                        fy = 1.12f + 0.15f * (1f - whip * whip);
                        fz = 2.18f + 0.80f * Math.abs(whip);
                        roll = -dir * 16f * (1f - whip * whip); fov = 40f + 8f * (1f - whip * whip);
                        snappyCut = true;
                        break;
                    }
                    case CAM_MATRIX_ARC: {
                        float ang = (float) Math.toRadians(-82.0 + easedU * 164.0) * dir;
                        float rad = 2.28f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 0.88f + 0.34f * easedU;
                        fz = (float) Math.cos(ang) * rad;
                        ly = 1.14f; roll = dir * lerp(-14f, 14f, easedU); fov = 35f;
                        break;
                    }
                    case CAM_DRIFTING_CHASE: {
                        float ang = (float) Math.toRadians(-40.0 + easedU * 195.0) * dir;
                        float rad = lerp(2.10f, 2.75f, sinPiU);
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 0.92f + 0.35f * sinPiU;
                        fz = (float) Math.cos(ang) * rad;
                        roll = -dir * 18.5f * sinPiU; fov = 42f;
                        break;
                    }
                    case CAM_SEESAW_ROCK: {
                        float rock = (float) Math.sin(u * Math.PI * 2.5f);
                        fx = targetX + rock * 1.55f;
                        fy = 1.18f + rock * 0.52f;
                        fz = 2.68f;
                        roll = rock * 17.5f; fov = 36f;
                        break;
                    }
                    case CAM_ZIGZAG_LIGHTNING: {
                        int seg = Math.min(3, (int) (u * 4f));
                        float[] zx = {-1.85f, 1.65f, -1.25f, 1.35f};
                        float[] zy = {0.62f, 1.88f, 1.55f, 0.76f};
                        float[] zz = {2.35f, 2.55f, 2.05f, 2.20f};
                        float[] zr = {12f, -14f, 10f, -11f};
                        fx = targetX + dir * zx[seg]; fy = zy[seg]; fz = zz[seg];
                        roll = dir * zr[seg]; fov = 35f;
                        snappyCut = true;
                        break;
                    }
                    case CAM_CORKSCREW_BARREL: {
                        float ang = easedU * (float) Math.toRadians(180.0) * dir;
                        float rad = 2.75f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.25f + 0.45f * sinPiU;
                        fz = (float) Math.cos(ang) * rad;
                        fov = 39f; roll = dir * easedU * 360f;
                        additiveRoll = true;
                        break;
                    }
                    // ---- CONCERT, CROWD & SPOTLIGHT ANGLES (46..55) ----
                    case CAM_CROWD_POV_SURGE: {
                        float rush = smoothstep(0.05f, 0.72f, u);
                        float sway = (float) Math.sin(beatPhase * 1.8f) * 0.14f;
                        fx = targetX + sway + (1f - rush) * (-0.55f * dir);
                        fy = lerp(0.76f, 0.98f, rush) + 0.06f * beatPulse;
                        fz = lerp(4.35f, 1.92f, rush);
                        ly = lerp(1.18f, 1.15f, rush);
                        roll = sway * 18f - 4.5f * rush; fov = lerp(43f, 32f, rush);
                        break;
                    }
                    case CAM_DJ_BOOTH_OVERLOOK: {
                        float pan = (u - 0.5f) * 2.0f * dir;
                        fx = targetX + pan; fy = 2.15f + 0.20f * sinPiU; fz = -2.55f;
                        ly = 1.05f; roll = -pan * 4.5f; fov = 42f;
                        break;
                    }
                    case CAM_SNEAKER_TILT_UP: {
                        float tilt = smoothstep(0.08f, 0.85f, u);
                        fx = targetX + dir * lerp(-0.55f, 0.45f, tilt);
                        fy = lerp(0.40f, 1.42f, tilt);
                        fz = lerp(1.92f, 2.35f, tilt);
                        ly = lerp(0.32f, 1.38f, tilt);
                        roll = dir * lerp(8f, -5f, tilt); fov = lerp(40f, 31f, tilt);
                        break;
                    }
                    case CAM_HEAD_TO_TOE_SCAN: {
                        float scan = (float) Math.sin(piU);
                        fx = targetX + dir * (0.45f * (float) Math.cos(piU));
                        fy = lerp(1.48f, 0.48f, scan);
                        fz = 2.02f;
                        ly = lerp(1.42f, 0.36f, scan);
                        roll = -dir * 6f * scan; fov = 32f;
                        break;
                    }
                    case CAM_WINGSTAGE_PEEK: {
                        float reveal = smoothstep(0.05f, 0.80f, u);
                        fx = targetX + dir * lerp(3.45f, 1.45f, reveal);
                        fy = lerp(1.05f, 1.28f, reveal);
                        fz = lerp(0.45f, 2.35f, reveal);
                        ly = 1.14f; roll = dir * lerp(-10f, 5f, reveal); fov = lerp(38f, 33f, reveal);
                        break;
                    }
                    case CAM_VIP_BALCONY_GLIDE: {
                        float s = u * 2f - 1f;
                        fx = targetX + dir * s * 2.85f;
                        fy = 2.75f - 0.25f * sinPiU;
                        fz = 3.35f;
                        ly = 1.02f; roll = -dir * s * 6.5f; fov = 39f;
                        break;
                    }
                    case CAM_BACKSTAGE_HALO: {
                        float ang = (float) Math.toRadians(135.0 + easedU * 90.0) * dir;
                        float rad = 2.48f;
                        fx = targetX + (float) Math.sin(ang) * rad;
                        fy = 1.08f + 0.30f * sinPiU;
                        fz = (float) Math.cos(ang) * rad;
                        ly = 1.15f; roll = dir * 7.5f * sinPiU; fov = 39f;
                        break;
                    }
                    case CAM_SIDE_PROFILE_TRACK: {
                        float s = u * 2f - 1f;
                        fx = targetX + dir * 2.55f;
                        fy = 1.12f + 0.16f * sinPiU;
                        fz = s * 1.45f;
                        ly = 1.12f; roll = -dir * 6.5f * s; fov = 34f;
                        break;
                    }
                    case CAM_TRIPLE_CUT_MONTAGE: {
                        int cut = (u < 0.33f) ? 0 : (u < 0.66f ? 1 : 2);
                        if (cut == 0) {
                            fx = targetX - 1.55f * dir; fy = 0.62f; fz = 2.15f; ly = 1.20f; roll = 11f * dir; fov = 38f;
                        } else if (cut == 1) {
                            fx = targetX + 0.25f * dir; fy = 1.32f; fz = 1.85f; ly = 1.28f; roll = -6f * dir; fov = 30f;
                        } else {
                            fx = targetX + 1.85f * dir; fy = 2.25f; fz = 2.35f; ly = 1.05f; roll = -12f * dir; fov = 40f;
                        }
                        snappyCut = true;
                        break;
                    }
                    case CAM_EPIC_FINALE_CRANE: {
                        float soar = easedU;
                        fx = targetX + dir * (float) Math.sin(piU) * 1.25f;
                        fy = lerp(0.95f, 3.15f, soar);
                        fz = lerp(2.15f, 4.95f, soar);
                        ly = lerp(1.18f, 0.95f, soar);
                        roll = dir * 9f * sinPiU; fov = lerp(33f, 46f, soar);
                        break;
                    }
                    default: { // CAM_DUO_PAN
                        float panX = (float) Math.sin(u * Math.PI * 2f - Math.PI * 0.5f) * (twoPlayer ? 1.18f : 0.85f);
                        fx = panX; fy = 1.14f; fz = 2.75f; lx = panX * 0.80f; roll = -panX * 4.5f; fov = 35f;
                        break;
                    }
                }

                // Safety clamps so camera never clips through the club floor or blows out perspective
                fy = Math.max(0.36f, fy);
                fov = Math.max(17f, Math.min(62f, fov));

                tgtEx = lerp(baseEx, fx, blend); tgtEy = lerp(baseEy, fy, blend); tgtEz = lerp(baseEz, fz, blend);
                tgtCx = lerp(baseCx, lx, blend); tgtCy = lerp(baseCy, ly, blend); tgtCz = lerp(baseCz, lz, blend);
                tgtFov = lerp(baseFov, fov, blend);
                tgtRoll = additiveRoll ? (baseRoll + roll) : lerp(baseRoll, roll, blend);
                spotActive = blend > 0.15f;
                banner = specialTriggered
                        ? ("★ P" + (featuredPlayer + 1) + " SPECIAL: " + activeSpecialName + " ★")
                        : ("✦ " + CAM_NAMES[activeCamMove] + (twoPlayer && activeCamMove != CAM_DUO_PAN ? (" • P" + (featuredPlayer + 1)) : "") + " ✦");
                if (snappyCut) {
                    // Use extra-crisp response during beat-synced jump cuts & crash zooms
                    float kSnap = (!camInitialized || dt <= 0f) ? 1f : (1f - (float) Math.exp(-dt * 10.5f));
                    camInitialized = true;
                    smoothEx += (tgtEx - smoothEx) * kSnap;
                    smoothEy += (tgtEy - smoothEy) * kSnap;
                    smoothEz += (tgtEz - smoothEz) * kSnap;
                    smoothCx += (tgtCx - smoothCx) * kSnap;
                    smoothCy += (tgtCy - smoothCy) * kSnap;
                    smoothCz += (tgtCz - smoothCz) * kSnap;
                    smoothFov += (tgtFov - smoothFov) * kSnap;
                    smoothRoll += (tgtRoll - smoothRoll) * kSnap;
                    out.ex = smoothEx; out.ey = smoothEy; out.ez = smoothEz;
                    out.cx = smoothCx; out.cy = smoothCy; out.cz = smoothCz;
                    out.fovDeg = smoothFov; out.rollDeg = smoothRoll;
                    out.spotlightActive = spotActive;
                    out.bannerText = banner;
                    return out;
                }
            }
        }

        // Critically-damped smooth camera glide (slightly snappier during active swoops/spins so trajectories shine!)
        float dampRate = eventActive ? 6.4f : 4.2f;
        float k = (!camInitialized || dt <= 0f) ? 1f : (1f - (float) Math.exp(-dt * dampRate));
        camInitialized = true;
        smoothEx += (tgtEx - smoothEx) * k;
        smoothEy += (tgtEy - smoothEy) * k;
        smoothEz += (tgtEz - smoothEz) * k;
        smoothCx += (tgtCx - smoothCx) * k;
        smoothCy += (tgtCy - smoothCy) * k;
        smoothCz += (tgtCz - smoothCz) * k;
        smoothFov += (tgtFov - smoothFov) * k;
        smoothRoll += (tgtRoll - smoothRoll) * k;

        out.ex = smoothEx; out.ey = smoothEy; out.ez = smoothEz;
        out.cx = smoothCx; out.cy = smoothCy; out.cz = smoothCz;
        out.fovDeg = smoothFov; out.rollDeg = smoothRoll;
        out.spotlightActive = spotActive;
        out.bannerText = banner;
        return out;
    }

    private int drawNextCamMove(int poolSize) {
        if (camShuffleCursor >= poolSize) {
            for (int i = 0; i < poolSize; i++) camShuffleBag[i] = i;
            for (int i = poolSize - 1; i > 0; i--) {
                int j = rng.nextInt(i + 1);
                int tmp = camShuffleBag[i];
                camShuffleBag[i] = camShuffleBag[j];
                camShuffleBag[j] = tmp;
            }
            if (poolSize > 1 && camShuffleBag[0] == lastCamMove) {
                int swapIdx = 1 + rng.nextInt(poolSize - 1);
                int tmp = camShuffleBag[0];
                camShuffleBag[0] = camShuffleBag[swapIdx];
                camShuffleBag[swapIdx] = tmp;
            }
            camShuffleCursor = 0;
        }
        return camShuffleBag[camShuffleCursor++];
    }

    private void launchSpotlightEvent(float songSec, boolean twoPlayer, boolean isPeak, GameState state) {
        eventActive = true;
        eventStartSec = songSec;
        eventDurSec = isPeak ? (5.2f + rng.nextFloat() * 1.4f) : (4.2f + rng.nextFloat() * 1.2f);
        featuredPlayer = twoPlayer ? rng.nextInt(2) : 0;
        int camPool = twoPlayer ? CAM_COUNT : (CAM_COUNT - 1);
        activeCamMove = drawNextCamMove(camPool);
        lastCamMove = activeCamMove;
        activeFxStyle = rng.nextInt(FX_COUNT);
        ambientFxStyle = activeFxStyle;

        // ~1/3 of the time (~36%) trigger a Special Showstopper Dance Move (58% for signature characters so their exclusive moves shine!)
        CharacterModel fcm = (state != null) ? state.characters[featuredPlayer] : null;
        boolean isBubs      = (fcm != null && (fcm.faceIdx == 11 || fcm.headgearIdx == 16 || "Bubs".equalsIgnoreCase(fcm.name) ));
        boolean isSanta     = (fcm != null && (fcm.faceIdx == 12 || fcm.headgearIdx == 17 || fcm.outfitIdx == 18 || "Santa".equalsIgnoreCase(fcm.name)));
        boolean isKarate    = (fcm != null && (fcm.faceIdx == 13 || fcm.outfitIdx == 19 || "Karate Guy".equalsIgnoreCase(fcm.name)));
        boolean isKnight    = (fcm != null && (fcm.faceIdx == 14 || fcm.headgearIdx == 19 || fcm.outfitIdx == 20 || "Knight".equalsIgnoreCase(fcm.name)));
        boolean isSciFiGirl = (fcm != null && (fcm.faceIdx == 15 || fcm.outfitIdx == 21 || fcm.backIdx == 14 || "Future SciFi Girl".equalsIgnoreCase(fcm.name)));
        boolean isGhost     = (fcm != null && (fcm.faceIdx == 16 || fcm.outfitIdx == 22 || "Sheet Ghost".equalsIgnoreCase(fcm.name)));
        boolean isMummy     = (fcm != null && (fcm.faceIdx == 17 || fcm.outfitIdx == 23 || "Mummy".equalsIgnoreCase(fcm.name)));
        boolean isWerewolf  = (fcm != null && (fcm.faceIdx == 18 || fcm.outfitIdx == 24 || "Werewolf".equalsIgnoreCase(fcm.name)));
        boolean isSwole     = (fcm != null && (fcm.faceIdx == 19 || fcm.outfitIdx == 25 || "Swole Guy".equalsIgnoreCase(fcm.name)));
        boolean isDude      = (fcm != null && (fcm.faceIdx == 20 || fcm.outfitIdx == 26 || "Duder".equalsIgnoreCase(fcm.name) || "Duder".equalsIgnoreCase(fcm.name)));
        boolean isDan       = (fcm != null && (fcm.faceIdx == 21 || fcm.outfitIdx == 28 || "Dan".equalsIgnoreCase(fcm.name)));
        boolean isWizard    = (fcm != null && (fcm.faceIdx == 22 || fcm.headgearIdx == 22 || fcm.outfitIdx == 29 || "Wizard".equalsIgnoreCase(fcm.name)));
        boolean isSasquatch = (fcm != null && (fcm.faceIdx == 23 || fcm.outfitIdx == 30 || "Sasquatch".equalsIgnoreCase(fcm.name)));
        boolean isNinja     = (fcm != null && (fcm.faceIdx == 24 || fcm.headgearIdx == 23 || fcm.outfitIdx == 31 || "Ninja".equalsIgnoreCase(fcm.name)));
        boolean isAlien     = (fcm != null && (fcm.faceIdx == 25 || fcm.outfitIdx == 32 || "Alien".equalsIgnoreCase(fcm.name)));
        boolean isFootball  = (fcm != null && (fcm.faceIdx == 26 || fcm.headgearIdx == 24 || fcm.outfitIdx == 33 || "Football Player".equalsIgnoreCase(fcm.name)));
        boolean isSkater    = (fcm != null && (fcm.faceIdx == 27 || fcm.headgearIdx == 25 || fcm.outfitIdx == 34 || "Skateboarder".equalsIgnoreCase(fcm.name)));
        boolean isHotdog    = (fcm != null && (fcm.faceIdx == 28 || fcm.outfitIdx == 35 || "Hotdog Man".equalsIgnoreCase(fcm.name)));
        boolean isSnowman   = (fcm != null && (fcm.faceIdx == 29 || fcm.headgearIdx == 26 || fcm.outfitIdx == 36 || "Snowman".equalsIgnoreCase(fcm.name)));
        boolean isCorgi     = (fcm != null && (fcm.faceIdx == 30 || fcm.outfitIdx == 37 || "Corgi".equalsIgnoreCase(fcm.name)));
        boolean isGingy     = (fcm != null && (fcm.faceIdx == 31 || fcm.outfitIdx == 38 || "Gingy".equalsIgnoreCase(fcm.name)));
        boolean isTimothy   = (fcm != null && (fcm.faceIdx == 32 || fcm.outfitIdx == 39 || "Timothy".equalsIgnoreCase(fcm.name)));
        boolean isFarmer    = (fcm != null && (fcm.faceIdx == 33 || fcm.outfitIdx == 40 || "Farmer".equalsIgnoreCase(fcm.name)));
        boolean isAstronaut = (fcm != null && (fcm.faceIdx == 34 || fcm.outfitIdx == 41 || fcm.headgearIdx == 28 || "Astronaut".equalsIgnoreCase(fcm.name)));
        boolean isBot       = (fcm != null && fcm.base == CharacterModel.BASE_BOT);
        int customSolo  = (fcm != null) ? fcm.getChosenSoloSpecialId() : -1;
        int customCrowd = (fcm != null) ? fcm.getChosenCrowdSpecialId() : -1;
        boolean hasSig = (customSolo >= 0 || customCrowd >= 0 || isBubs || isSanta || isKarate || isKnight || isSciFiGirl || isGhost || isMummy || isWerewolf || isSwole || isDude || isDan || isWizard || isSasquatch || isNinja || isAlien || isFootball || isSkater || isHotdog || isSnowman || isCorgi || isGingy || isTimothy || isFarmer || isAstronaut);
        specialTriggered = (rng.nextFloat() < (hasSig ? 0.62f : 0.44f));
        if (specialTriggered && state != null) {
            // Every character gets BOTH their signature solo move AND a character-matched Crowd Interaction special!
            boolean doCrowdSpecial = (rng.nextFloat() < 0.44f);
            int spMove;
            if (doCrowdSpecial && customCrowd >= 0) {
                spMove = customCrowd;
                activeFxStyle = (customCrowd == DanceChoreography.SPECIAL_CROWD_ZAP_FLOAT || customCrowd == DanceChoreography.SPECIAL_TIMOTHY_SPRAY)
                        ? FX_UV_PLASMA_ARCS
                        : ((customCrowd == DanceChoreography.SPECIAL_ASTRO_ZEROG)
                                ? FX_GALAXY_FIREFLIES
                                : ((customCrowd == DanceChoreography.SPECIAL_CORGI_BELLYRUB || customCrowd == DanceChoreography.SPECIAL_CROWD_DANCEOFF)
                                        ? FX_FLOATING_HEARTS : FX_STARBURST_NOVA));
            } else if (!doCrowdSpecial && customSolo >= 0) {
                spMove = customSolo;
                activeFxStyle = (customSolo == DanceChoreography.SPECIAL_FARMER_SPRINKLER || customSolo == DanceChoreography.SPECIAL_ASTRO_SHUTTLE)
                        ? FX_GALAXY_FIREFLIES
                        : ((customSolo == DanceChoreography.SPECIAL_WIZARD_LIGHTNING || customSolo == DanceChoreography.SPECIAL_LIGHT_DISC)
                                ? FX_UV_PLASMA_ARCS : FX_STARBURST_NOVA);
            } else if (isAstronaut && rng.nextFloat() < 0.90f) {
                if (doCrowdSpecial) {
                    spMove = DanceChoreography.SPECIAL_ASTRO_ZEROG;
                    activeFxStyle = FX_GALAXY_FIREFLIES;
                } else {
                    spMove = DanceChoreography.SPECIAL_ASTRO_SHUTTLE;
                    activeFxStyle = FX_STARBURST_NOVA;
                }
            } else if (isFarmer && !doCrowdSpecial && rng.nextFloat() < 0.90f) {
                spMove = DanceChoreography.SPECIAL_FARMER_SPRINKLER;
                activeFxStyle = FX_GALAXY_FIREFLIES;
            } else if (isTimothy && rng.nextFloat() < 0.88f) {
                if (doCrowdSpecial) {
                    spMove = DanceChoreography.SPECIAL_TIMOTHY_SPRAY;
                    activeFxStyle = FX_UV_PLASMA_ARCS;
                } else {
                    spMove = DanceChoreography.SPECIAL_TIMOTHY_SQUISH;
                    activeFxStyle = FX_STARBURST_NOVA;
                }
            } else if (isGingy && rng.nextFloat() < 0.88f) {
                if (doCrowdSpecial) {
                    spMove = DanceChoreography.SPECIAL_GINGY_BITE;
                    activeFxStyle = FX_STARBURST_NOVA;
                } else {
                    spMove = DanceChoreography.SPECIAL_GINGY_MILK;
                    activeFxStyle = FX_FLOATING_HEARTS;
                }
            } else if (isCorgi && rng.nextFloat() < 0.88f) {
                if (doCrowdSpecial) {
                    spMove = DanceChoreography.SPECIAL_CORGI_BELLYRUB;
                    activeFxStyle = FX_FLOATING_HEARTS;
                } else {
                    spMove = rng.nextBoolean() ? DanceChoreography.SPECIAL_CORGI_TURKEY : DanceChoreography.SPECIAL_CORGI_SPLOOT;
                    activeFxStyle = FX_FLOATING_HEARTS;
                }
            } else if (isFootball && rng.nextFloat() < 0.84f) {
                spMove = DanceChoreography.SPECIAL_FOOTBALL_TACKLE;
                activeFxStyle = FX_COMIC_SPEEDLINES;
            } else if (isSnowman && rng.nextFloat() < 0.84f) {
                spMove = DanceChoreography.SPECIAL_SNOWMAN_CARROT;
                activeFxStyle = FX_STARBURST_NOVA;
            } else if (isSkater && rng.nextFloat() < 0.84f) {
                spMove = doCrowdSpecial ? DanceChoreography.SPECIAL_CROWD_OLLIE : DanceChoreography.SPECIAL_SKATER_900;
                activeFxStyle = doCrowdSpecial ? FX_STARBURST_NOVA : FX_COMIC_SPEEDLINES;
            } else if (doCrowdSpecial) {
                // Tailored Crowd Interaction Special for EVERY character in the roster!
                if (isKarate || isNinja || isKnight || isWerewolf || isSwole) {
                    spMove = DanceChoreography.SPECIAL_CROWD_SPINKICK;
                    activeFxStyle = FX_COMIC_SPEEDLINES;
                } else if (isWizard || isGhost || isMummy || isAlien || isSciFiGirl || isBot) {
                    spMove = DanceChoreography.SPECIAL_CROWD_ZAP_FLOAT;
                    activeFxStyle = FX_UV_PLASMA_ARCS;
                } else if (isBubs || isSanta || isDude || isDan || isSasquatch || isHotdog || isSnowman) {
                    spMove = DanceChoreography.SPECIAL_CROWD_CHESTBUMP;
                    activeFxStyle = FX_STARBURST_NOVA;
                } else {
                    spMove = DanceChoreography.SPECIAL_CROWD_DANCEOFF;
                    activeFxStyle = FX_FLOATING_HEARTS;
                }
            } else if (isFarmer && rng.nextFloat() < 0.88f) {
                spMove = DanceChoreography.SPECIAL_FARMER_SPRINKLER;
                activeFxStyle = FX_GALAXY_FIREFLIES;
            } else if (isHotdog && rng.nextFloat() < 0.85f) {
                spMove = DanceChoreography.SPECIAL_HOTDOG_SQUIRT;
                activeFxStyle = FX_STARBURST_NOVA;
            } else if (isSnowman && rng.nextFloat() < 0.85f) {
                spMove = DanceChoreography.SPECIAL_SNOWMAN_CARROT;
                activeFxStyle = FX_STARBURST_NOVA;
            } else if (isBubs && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_KITTEN_TWIRL;
                activeFxStyle = FX_FLOATING_HEARTS;
            } else if (isSanta && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_SANTA_GIFTS;
                activeFxStyle = FX_STARBURST_NOVA;
            } else if (isKarate && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_KARATE_STRIKE;
                activeFxStyle = FX_COMIC_SPEEDLINES;
            } else if (isKnight && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_KNIGHT_SWORD;
                activeFxStyle = FX_LASER_PRISMS;
            } else if (isSciFiGirl && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_LIGHT_DISC;
                activeFxStyle = FX_NEON_SHOCKWAVES;
            } else if (isGhost && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_GHOST_FLOAT;
                activeFxStyle = FX_GALAXY_FIREFLIES;
            } else if (isMummy && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_MUMMY_STOMP;
                activeFxStyle = FX_COSMIC_RIBBONS;
            } else if (isWerewolf && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_WEREWOLF_HOWL;
                activeFxStyle = FX_COMIC_SPEEDLINES;
            } else if (isSwole && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_SWOLE_FLEX;
                activeFxStyle = FX_STARBURST_NOVA;
            } else if (isDude && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_DUDE_ABIDES;
                activeFxStyle = FX_AURORA_CURTAIN;
            } else if (isDan && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_DAN_FASTBALL;
                activeFxStyle = FX_COMIC_SPEEDLINES;
            } else if (isWizard && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_WIZARD_LIGHTNING;
                activeFxStyle = FX_UV_PLASMA_ARCS;
            } else if (isSasquatch && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_SASQUATCH_ROAR;
                activeFxStyle = FX_NEON_SHOCKWAVES;
            } else if (isNinja && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_NINJA_SMOKE;
                activeFxStyle = FX_LASER_PRISMS;
            } else if (isAlien && rng.nextFloat() < 0.80f) {
                spMove = DanceChoreography.SPECIAL_ALIEN_BEAM;
                activeFxStyle = FX_GALAXY_FIREFLIES;
            } else {
                // Standard 6 special moves for everyone else (keep signature moves exclusive!)
                spMove = rng.nextInt(DanceChoreography.SPECIAL_KITTEN_TWIRL);
            }
            // Give multi-stage crowd specials a generous, smooth cinematic duration (~5.8s+) so nothing feels rushed!
            boolean isCrowdSp = (spMove >= DanceChoreography.SPECIAL_CROWD_SPINKICK && spMove <= DanceChoreography.SPECIAL_CROWD_DANCEOFF)
                    || spMove == DanceChoreography.SPECIAL_FOOTBALL_TACKLE
                    || spMove == DanceChoreography.SPECIAL_SNOWMAN_CARROT
                    || spMove == DanceChoreography.SPECIAL_CORGI_BELLYRUB
                    || spMove == DanceChoreography.SPECIAL_GINGY_BITE
                    || spMove == DanceChoreography.SPECIAL_TIMOTHY_SPRAY
                    || spMove == DanceChoreography.SPECIAL_ASTRO_ZEROG;
            if (isCrowdSp && eventDurSec < 5.8f) {
                eventDurSec = 5.8f;
            }
            activeSpecialName = DanceChoreography.SPECIAL_NAMES[spMove];
            state.engines[featuredPlayer].danceState.seq.triggerSpecialMove(spMove, eventDurSec);
        } else {
            activeSpecialName = "";
        }

        // Lively but tasteful cooldown (6-10 seconds between big fly-bys, while smooth hovering & angle shifts run continuously!)
        cooldownUntilSec = songSec + eventDurSec + 5.5f + rng.nextFloat() * 4.5f;
        nextRandomSec = cooldownUntilSec + 2.5f + rng.nextFloat() * 5.0f;
    }

    // =========================================================================
    //  8-STYLE 3D GLES20 PARTICLE & STAGE FX CATALOG!
    // =========================================================================

    public void emitStageFx(ToonEngine3D eng, float timeSec, float beatPhase, boolean twoPlayer) {
        float pulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.2);
        float centerX = eventActive
                ? (twoPlayer ? (featuredPlayer == 0 ? -0.82f : 0.82f) : 0f)
                : 0f;
        float scale = twoPlayer ? 1.18f : 1.04f;

        // Always keep subtle background cosmic aura, and intensify with the active FX catalog style during peaks!
        int style = eventActive ? activeFxStyle : ambientFxStyle;
        float intensity = eventActive ? 1.0f : 0.55f;
        emitFxByStyle(eng, style, centerX, scale, timeSec, beatPhase, pulse, intensity);

        // Additional celebratory combo burst FX if triggered!
        if (burstTimer > 0.05f) {
            float bAlpha = Math.min(1f, burstTimer / 1.2f);
            emitFxByStyle(eng, burstFxStyle, burstCenterX, 0.95f, timeSec * 1.4f, beatPhase, pulse, bAlpha);
        }

        // Autonomous Random Nightclub Light-Show Effects (lasers, disco ball dots, strobe beams, neon pillars, aurora!)
        if (clubLightTimer > 0.05f) {
            float cAlpha = Math.min(1f, clubLightTimer / 1.0f) * 0.85f;
            emitFxByStyle(eng, clubLightStyle, 0f, scale, timeSec, beatPhase, pulse, cAlpha);
        }
    }

    private void emitFxByStyle(ToonEngine3D eng, int style, float cx, float scale,
                               float tSec, float beat, float pulse, float intensity) {
        switch (style) {
            case FX_COSMIC_RIBBONS:
                StylizedDancerBuilder.emitCosmicDanceAura(eng, cx, 0f, 0f, scale, tSec, beat);
                break;

            case FX_STARBURST_NOVA: {
                // Radiant exploding 3D 4-point comic stars bursting outward on the beat!
                for (int i = 0; i < 24; i++) {
                    float ph = ((tSec * (0.55f + (i % 4) * 0.12f) + i * 0.17f) % 1f);
                    float ang = i * 2.39996f + tSec * 0.45f;
                    float rad = (0.35f + ph * 1.35f) * scale;
                    float sx = cx + (float) Math.cos(ang) * rad;
                    float sy = (0.30f + ((i * 37) % 100) / 100f * 1.55f + ph * 0.25f) * scale;
                    float sz = -0.25f + (float) Math.sin(ang) * rad * 0.72f;
                    float szStar = (0.032f + 0.036f * (1f - ph) + 0.014f * pulse) * scale;
                    float a = (float) Math.sin(ph * Math.PI) * 0.92f * intensity;
                    float[] col = paletteCol(i);
                    StylizedDancerBuilder.emitStar4(eng, sx, sy, sz, szStar, col[0], col[1], col[2], a);
                }
                break;
            }

            case FX_CONFETTI_SHOWER: {
                // Colorful tumbling 3D club confetti fluttering down through the spotlight!
                for (int i = 0; i < 34; i++) {
                    float fall = ((tSec * (0.32f + (i % 5) * 0.07f) + i * 0.13f) % 1f);
                    float ang = i * 1.91f + (float) Math.sin(tSec * 2.5f + i) * 0.4f;
                    float rad = (0.35f + ((i * 29) % 100) / 100f * 1.05f) * scale;
                    float x = cx + (float) Math.cos(ang) * rad;
                    float y = (2.15f - fall * 2.10f) * scale;
                    float z = -0.15f + (float) Math.sin(ang) * rad * 0.75f;
                    float spin = tSec * 5.5f + i;
                    float dx = (float) Math.cos(spin) * 0.032f;
                    float dy = (float) Math.sin(spin) * 0.024f;
                    float[] col = paletteCol(i);
                    float a = (1f - Math.abs(fall - 0.5f) * 1.6f) * 0.90f * intensity;
                    if (a > 0.05f) {
                        eng.addAuraQuad(x - dx, y - dy, z, x + dx, y - dy * 0.5f, z + 0.015f,
                                x + dx, y + dy, z, x - dx, y + dy * 0.5f, z - 0.015f,
                                col[0], col[1], col[2], a);
                    }
                }
                break;
            }

            case FX_NEON_SHOCKWAVES: {
                // Expanding concentric 3D neon energy rings pulsing outward across the stage!
                for (int r = 0; r < 3; r++) {
                    float ph = ((beat * 0.5f + r * 0.333f) % 1f);
                    float rad = (0.35f + ph * 1.45f) * scale;
                    float ry = 0.05f + r * 0.48f + ph * 0.25f;
                    float a = (1f - ph) * 0.75f * intensity;
                    float[] col = paletteCol(r);
                    int segs = 24;
                    float w = 0.035f;
                    for (int s = 0; s < segs; s++) {
                        float a0 = (float) (s * Math.PI * 2.0 / segs);
                        float a1 = (float) ((s + 1) * Math.PI * 2.0 / segs);
                        float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                        float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                        eng.addAuraQuad(
                                cx + c0 * rad, ry, s0 * rad,
                                cx + c0 * (rad + w), ry, s0 * (rad + w),
                                cx + c1 * (rad + w), ry, s1 * (rad + w),
                                cx + c1 * rad, ry, s1 * rad,
                                col[0], col[1], col[2], a);
                    }
                }
                break;
            }

            case FX_FLOATING_HEARTS: {
                // Glowing 3D cel-pop pink/magenta/gold hearts rising joyfully around the dancer!
                for (int i = 0; i < 18; i++) {
                    float rise = ((tSec * (0.28f + (i % 3) * 0.09f) + i * 0.21f) % 1f);
                    float ang = i * 2.1f + (float) Math.sin(tSec * 2f + i) * 0.35f;
                    float rad = (0.50f + ((i * 41) % 100) / 100f * 0.65f) * scale;
                    float x = cx + (float) Math.cos(ang) * rad;
                    float y = (0.18f + rise * 1.75f) * scale;
                    float z = -0.20f + (float) Math.sin(ang) * rad * 0.65f;
                    float sz = (0.045f + 0.018f * pulse) * scale;
                    float a = (float) Math.sin(rise * Math.PI) * 0.88f * intensity;
                    float rC = 1.0f, gC = (i % 2 == 0) ? 0.26f : 0.65f, bC = (i % 2 == 0) ? 0.64f : 0.85f;
                    // Stylized 3-triangle pop heart!
                    eng.addAuraTri(x, y - sz, z, x - sz * 0.9f, y + sz * 0.2f, z, x + sz * 0.9f, y + sz * 0.2f, z, rC, gC, bC, a);
                    eng.addAuraTri(x - sz * 0.9f, y + sz * 0.2f, z, x - sz * 0.45f, y + sz * 0.85f, z, x, y + sz * 0.2f, z, rC, gC, bC, a);
                    eng.addAuraTri(x, y + sz * 0.2f, z, x + sz * 0.45f, y + sz * 0.85f, z, x + sz * 0.9f, y + sz * 0.2f, z, rC, gC, bC, a);
                }
                break;
            }

            case FX_LASER_PRISMS: {
                // Orbiting Cel-Comic geometric crystal/diamond shards!
                for (int i = 0; i < 16; i++) {
                    float ang = tSec * (0.9f + (i % 3) * 0.3f) * ((i % 2 == 0) ? 1f : -1f) + i * 1.4f;
                    float rad = (0.68f + (i % 4) * 0.16f) * scale;
                    float x = cx + (float) Math.cos(ang) * rad;
                    float y = (0.32f + ((i * 47) % 100) / 100f * 1.45f + 0.08f * (float) Math.sin(tSec * 3f + i)) * scale;
                    float z = -0.22f + (float) Math.sin(ang) * rad * 0.70f;
                    float h = (0.068f + 0.025f * pulse) * scale;
                    float w = h * 0.45f;
                    float[] col = paletteCol(i);
                    float a = 0.78f * intensity;
                    eng.addAuraTri(x, y + h, z, x - w, y, z, x + w, y, z, col[0], col[1], col[2], a);
                    eng.addAuraTri(x, y - h, z, x + w, y, z, x - w, y, z, col[0], col[1], col[2], a * 0.75f);
                }
                break;
            }

            case FX_COMIC_SPEEDLINES: {
                // Radiant anime/Cel-Comic starburst speedlines fanning behind the hero!
                int rays = 20;
                float cy = 1.05f * scale;
                float cz = -0.68f;
                for (int i = 0; i < rays; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / rays + tSec * 0.35f);
                    float rIn = (0.52f + 0.12f * (float) Math.sin(tSec * 6f + i)) * scale;
                    float rOut = (1.65f + 0.35f * pulse) * scale;
                    float spread = 0.032f;
                    float[] col = paletteCol(i);
                    float a = (0.35f + 0.30f * pulse) * intensity;
                    eng.addAuraTri(
                            cx + (float) Math.cos(a0) * rIn, cy + (float) Math.sin(a0) * rIn, cz,
                            cx + (float) Math.cos(a0 - spread) * rOut, cy + (float) Math.sin(a0 - spread) * rOut, cz,
                            cx + (float) Math.cos(a0 + spread) * rOut, cy + (float) Math.sin(a0 + spread) * rOut, cz,
                            col[0], col[1], col[2], a);
                }
                break;
            }

            case FX_LASER_SWEEP: {
                // Sweeping Dual Volumetric Nightclub Laser Fans slicing down from the upper lighting rig!
                for (int side = -1; side <= 1; side += 2) {
                    float ox = side * 2.15f * scale, oy = 3.10f * scale, oz = -1.65f;
                    float sweep = (float) Math.sin(tSec * 1.65f + (side < 0 ? 0f : 1.4f)) * 0.55f;
                    for (int r = -2; r <= 2; r++) {
                        float ang = sweep + r * 0.16f - side * 0.42f;
                        float ex = ox + (float) Math.sin(ang) * 4.4f;
                        float ey = 0.02f;
                        float ez = oz + 2.35f + (float) Math.cos(tSec * 1.2f + r) * 0.8f;
                        float hw = 0.065f + 0.035f * pulse;
                        float[] col = (side < 0) ? new float[]{0.05f, 0.96f, 1.00f} : new float[]{1.00f, 0.18f, 0.72f};
                        eng.addAuraTri(ox, oy, oz, ex - hw, ey, ez, ex + hw, ey, ez, col[0], col[1], col[2], (0.28f + 0.24f * pulse) * intensity);
                    }
                }
                break;
            }

            case FX_DISCO_BALL_DOTS: {
                // Spinning 3D Club Disco-Ball Reflections showering sparkling rainbow/silver dots across the stage!
                for (int i = 0; i < 42; i++) {
                    float a = i * 2.39996f + tSec * (0.75f + (i % 3) * 0.15f);
                    float rad = (0.45f + ((i * 31) % 100) / 100f * 2.15f) * scale;
                    float x = (float) Math.cos(a) * rad;
                    float y = (0.12f + ((i * 53) % 100) / 100f * 2.35f) * scale;
                    float z = -1.10f + (float) Math.sin(a) * rad * 0.75f;
                    float tw = 0.45f + 0.55f * (float) Math.abs(Math.sin(tSec * 4.5f + i));
                    float[] col = (i % 3 == 0) ? new float[]{1f, 1f, 1f} : paletteCol(i);
                    StylizedDancerBuilder.emitStar4(eng, x, y, z, (0.028f + 0.028f * tw) * scale,
                            col[0], col[1], col[2], 0.88f * tw * intensity);
                }
                break;
            }

            case FX_CLUB_STROBE_BEAMS: {
                // Beat-Locked Club Strobe Spotlight Cones criss-crossing dramatically on the downbeat!
                int activeBeat = ((int) Math.floor(beat)) % 4;
                for (int b = 0; b < 4; b++) {
                    float bx = (-1.65f + b * 1.10f) * scale;
                    float by = 3.25f * scale;
                    float swayX = (float) Math.sin(beat * 0.85f + b * 1.5f) * 1.15f;
                    float isHot = (b == activeBeat || b == (activeBeat + 2) % 4) ? 1.0f : 0.35f;
                    float a = (0.14f + 0.32f * pulse) * isHot * intensity;
                    float[] col = paletteCol(b + activeBeat);
                    eng.addAuraTri(bx, by, -1.25f, bx + swayX - 0.52f, 0.02f, 0.35f, bx + swayX + 0.52f, 0.02f, 0.35f,
                            col[0], col[1], col[2], a);
                }
                break;
            }

            case FX_NEON_PILLARS: {
                // Glowing Translucent Floor Light Columns pulsing up around the dance floor perimeter!
                for (int i = 0; i < 6; i++) {
                    float a = (float) (i * Math.PI / 5.0 - Math.PI * 0.95);
                    float px = (float) Math.cos(a) * 2.15f * scale;
                    float pz = -0.35f + (float) Math.sin(a) * 1.45f * scale;
                    float h = (1.35f + 1.15f * (float) Math.abs(Math.sin(beat * 0.7f + i)) + 0.45f * pulse) * scale;
                    float w = 0.14f * scale;
                    float[] col = paletteCol(i);
                    float al = (0.26f + 0.24f * pulse) * intensity;
                    eng.addAuraQuad(px - w, 0.02f, pz, px + w, 0.02f, pz, px + w * 0.6f, h, pz, px - w * 0.6f, h, pz,
                            col[0], col[1], col[2], al);
                }
                break;
            }

            case FX_UV_PLASMA_ARCS: {
                // Electric Ultraviolet & Neon-Mint Rising Energy Arcs!
                for (int r = 0; r < 3; r++) {
                    float ph = ((tSec * 0.45f + r * 0.333f) % 1f);
                    float ry = (0.08f + ph * 2.25f) * scale;
                    float rad = (1.15f + 0.35f * (float) Math.sin(ph * Math.PI)) * scale;
                    float al = (float) Math.sin(ph * Math.PI) * 0.68f * intensity;
                    int segs = 20;
                    for (int s = 0; s < segs; s++) {
                        float a0 = (float) (s * Math.PI * 2.0 / segs + tSec * (r % 2 == 0 ? 1.2f : -1.2f));
                        float a1 = (float) ((s + 1) * Math.PI * 2.0 / segs + tSec * (r % 2 == 0 ? 1.2f : -1.2f));
                        float zig = ((s % 2 == 0) ? 0.06f : -0.06f) * scale;
                        eng.addAuraQuad(
                                cx + (float) Math.cos(a0) * rad, ry + zig, (float) Math.sin(a0) * rad,
                                cx + (float) Math.cos(a0) * rad, ry + zig + 0.045f, (float) Math.sin(a0) * rad,
                                cx + (float) Math.cos(a1) * rad, ry - zig + 0.045f, (float) Math.sin(a1) * rad,
                                cx + (float) Math.cos(a1) * rad, ry - zig, (float) Math.sin(a1) * rad,
                                r % 2 == 0 ? 0.68f : 0.16f, r % 2 == 0 ? 0.25f : 1.00f, 1.00f, al);
                    }
                }
                break;
            }

            case FX_AURORA_CURTAIN: {
                // Shimmering Space-Psychedelic Club Aurora Light Curtains waving behind the dancers!
                int segs = 18;
                for (int i = 0; i < segs; i++) {
                    float f0 = i / (float) segs, f1 = (i + 1) / (float) segs;
                    float x0 = (-2.6f + f0 * 5.2f) * scale;
                    float x1 = (-2.6f + f1 * 5.2f) * scale;
                    float z0 = -1.75f + (float) Math.sin(f0 * 5.5f + tSec * 1.4f) * 0.45f;
                    float z1 = -1.75f + (float) Math.sin(f1 * 5.5f + tSec * 1.4f) * 0.45f;
                    float topY = (2.65f + 0.35f * (float) Math.sin(f0 * 4f + tSec * 2f) + 0.22f * pulse) * scale;
                    float botY = (0.65f + 0.20f * (float) Math.cos(f0 * 6f + tSec * 1.8f)) * scale;
                    float cr = 0.15f + 0.85f * f0;
                    float cg = 0.92f - 0.55f * Math.abs(f0 - 0.5f);
                    float cb = 1.00f - 0.30f * f0;
                    eng.addAuraQuad(x0, botY, z0, x1, botY, z1, x1, topY, z1, x0, topY, z0,
                            cr, cg, cb, (0.22f + 0.16f * pulse) * intensity);
                }
                break;
            }

            default: { // FX_GALAXY_FIREFLIES
                // Swirling warm golden-cyan bokeh sparks drifting upward!
                for (int i = 0; i < 28; i++) {
                    float rise = ((tSec * (0.22f + (i % 4) * 0.06f) + i * 0.19f) % 1f);
                    float ang = i * 2.3f + tSec * 0.65f + rise * 2.2f;
                    float rad = (0.48f + 0.42f * (float) Math.sin(rise * Math.PI + i)) * scale;
                    float x = cx + (float) Math.cos(ang) * rad;
                    float y = (0.12f + rise * 1.85f) * scale;
                    float z = -0.18f + (float) Math.sin(ang) * rad * 0.68f;
                    float sz = (0.020f + 0.018f * pulse) * scale;
                    float a = (float) Math.sin(rise * Math.PI) * 0.92f * intensity;
                    float[] col = paletteCol(i);
                    StylizedDancerBuilder.emitStar4(eng, x, y, z, sz, col[0], col[1], col[2], a);
                }
                break;
            }
        }
    }

    private static float[] paletteCol(int idx) {
        switch (idx % 4) {
            case 0:  return new float[]{0.06f, 0.95f, 1.00f}; // Electric Cyan
            case 1:  return new float[]{1.00f, 0.24f, 0.68f}; // Hot Magenta
            case 2:  return new float[]{1.00f, 0.88f, 0.30f}; // Comic Gold
            default: return new float[]{0.68f, 0.38f, 1.00f}; // Cosmic Violet
        }
    }

    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    private static float smoothstep(float e0, float e1, float x) {
        float t = Math.max(0f, Math.min(1f, (x - e0) / Math.max(1e-5f, e1 - e0)));
        return t * t * (3f - 2f * t);
    }
}
