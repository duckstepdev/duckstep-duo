package com.ytddr.app;

import java.util.Random;

/**
 * Fluid, life-like rhythmic dance choreography engine with:
 *  - 10 distinct popular dance styles that string together randomly in musical 8-beat phrases
 *  - Authentic 4-beat spotted passé pirouette (wind-up plié -> passé leg lift -> head spotting whip -> cushioned landing)
 *  - Organic phase-lagged secondary motion (pelvis leads -> chest lags -> shoulders lag -> head & wrists follow through)
 *  - Critically-damped spring smoothing across ALL joints so transitions between completely different dances
 *    flow seamlessly with real momentum, weight, and zero robotic rigidity!
 */
public final class DanceChoreography {

    public static final int MOVE_POP_HIP_SLIDE   = 0; // Signature Paris Pop wide-stance hip pops + hands gliding down hips
    public static final int MOVE_POP_WAVE_TEASE  = 1; // Paris Pop playful overhead sway + cheek/hair-frame sass
    public static final int MOVE_POP_SHIMMY_DIP  = 2; // Cute rhythmic plié bounce + double shoulder shimmy
    public static final int MOVE_DISCO_POINT        = 3; // Saturday Night Fever diagonal up-right / down-left disco point
    public static final int MOVE_RUNNING_MAN        = 4; // 90s/00s Pop Running Man / energetic shuffle bounce
    public static final int MOVE_HIPHOP_BODY_WAVE   = 5; // Two-step groove + fluid chest-to-pelvis S-wave isolation
    public static final int MOVE_KPOP_CHORUS_POP    = 6; // Crisp-soft K-Pop point choreography + snappy hip isolations
    public static final int MOVE_CHARLESTON_TWIST   = 7; // House/Charleston swivel-hip footwork + swinging bent arms
    public static final int MOVE_LATIN_FIGURE8      = 8; // Sensual figure-8 hip glide + alternating shoulder rolls
    public static final int MOVE_SPOTTED_PIROUETTE  = 9; // Authentic 4-beat rhythmic prep -> spotted passé spin -> landing pose
    public static final int MOVE_COSMIC_DANCE       = 10; // Exaggerated fluid Cosmic Dance (W70DODF): sweeping wrists, leg kicks & star poses!
    public static final int MOVE_MACARENA           = 11; // Iconic 8-beat Macarena arm sequence + cheeky hip wiggle & hop!
    public static final int MOVE_CHICKEN_DANCE      = 12; // Classic Chicken Dance: snapping beaks, flapping wings & tail-feather wiggle!
    public static final int MOVE_ELECTRIC_SLIDE     = 13; // Smooth Electric Slide grapevine glide & quarter-turn pivot!
    public static final int MOVE_HARLEM_SHAKE       = 14; // Wild viral Harlem Shake rapid shoulder pops & chaotic bass-drop thrash!
    public static final int MOVE_FLOSS              = 15; // Viral Floss rapid counter-swinging straight arms & crisp hip swings!
    public static final int MOVE_GANGNAM_STYLE      = 16; // Comical pretend horse-riding bowlegged gallop + overhead spinning lasso!
    public static final int MOVE_YMCA               = 17; // Classic Y-M-C-A bouncy 2-beat letter poses!
    public static final int MOVE_MOONWALK_GLIDE     = 18; // Silky side-profile Moonwalk back-glide + fedora tip & 360 toe-stand!
    public static final int MOVE_DAB_WHIP_NAENAE    = 19; // Viral Whip drop, Nae-Nae overhead wave & double Dab snap!
    public static final int MOVE_THE_WORM           = 20; // Comical full-body floor S-wave Worm ripple from chest to heels!
    public static final int MOVE_THE_ROBOT          = 21; // Classic mechanical servo-tick Robot dance (boosted chance for Cyber Bot!)
    public static final int MOVE_BREAKDANCE_HEADSPIN  = 22; // Rare breakdance pop-out: inverted 1080-degree Headspin with V-leg flares!
    public static final int MOVE_BREAKDANCE_WINDMILL  = 23; // Rare breakdance pop-out: rapid scissoring floor Windmill sweeps!
    public static final int MOVE_BREAKDANCE_HANDSTAND = 24; // Rare breakdance pop-out: explosive inverted Air-Freeze Handstand splits!
    public static final int MOVE_COUNT              = 25;

    // 20 Showstopper Special Moves (6 universal + 14 character-exclusive signature moves!)
    public static final int SPECIAL_STAR_LEAP         = 0;
    public static final int SPECIAL_COSMIC_TWIRL      = 1;
    public static final int SPECIAL_HIGH_KICK_WAVE    = 2;
    public static final int SPECIAL_VOGUE_POSE_DROP   = 3;
    public static final int SPECIAL_DOUBLE_PIROUETTE  = 4;
    public static final int SPECIAL_HEART_CROWN_SWEEP = 5;
    public static final int SPECIAL_KITTEN_TWIRL      = 6;  // Bubs exclusive! Holds & twirls a 3D kitten!
    public static final int SPECIAL_SANTA_GIFTS       = 7;  // Santa exclusive! Jolly belly laugh + 3D Gift Toss!
    public static final int SPECIAL_KARATE_STRIKE     = 8;  // Karate Guy exclusive! Flying Tornado Kick + Board Smash!
    public static final int SPECIAL_KNIGHT_SWORD      = 9;  // Knight exclusive! Sweeping 3D Excalibur Broadsword Slash!
    public static final int SPECIAL_LIGHT_DISC        = 10; // Future SciFi Girl exclusive! Orbiting 3D Neon Identity Disc!
    public static final int SPECIAL_GHOST_FLOAT       = 11; // Sheet Ghost exclusive! Spooky Levitating Boo Float!
    public static final int SPECIAL_MUMMY_STOMP       = 12; // Mummy exclusive! Ancient Tomb Unravel & Pharaoh Curse!
    public static final int SPECIAL_WEREWOLF_HOWL     = 13; // Werewolf exclusive! Beast Claw Slash & Full Moon Howl!
    public static final int SPECIAL_SWOLE_FLEX        = 14; // Swole Guy exclusive! Funny 4-Pose Championship Flex-Off!
    public static final int SPECIAL_DUDE_ABIDES       = 15; // Duder exclusive! White Russian + Bowling Strike + Persian Rug!
    public static final int SPECIAL_DAN_FASTBALL      = 16; // Dan exclusive! 100 MPH Flaming Fastball Pitch + Cocky Swagger!
    public static final int SPECIAL_WIZARD_LIGHTNING  = 17; // Wizard exclusive! Gnarled Staff + Conjuring Magic Lightning Bolts!
    public static final int SPECIAL_SASQUATCH_ROAR    = 18; // Sasquatch exclusive! Gorilla Ground-Pound Slams & Primal Roar!
    public static final int SPECIAL_NINJA_SMOKE       = 19; // Ninja exclusive! Smoke-Bomb Vanish & Dramatic Reappear!
    public static final int SPECIAL_ALIEN_BEAM        = 20; // Alien exclusive! UFO Tractor Beam-Up & Rematerialization!
    public static final int SPECIAL_FOOTBALL_TACKLE   = 21; // Football Player exclusive! Catch, Crowd Tackle, Get Up & Dust Off!
    public static final int SPECIAL_SKATER_900        = 22; // Skateboarder exclusive! 900-Degree Vert Grab & Kickflip Air!
    public static final int SPECIAL_CROWD_SPINKICK    = 23; // Crowd Interaction (Martial/Action): Crowd fan spin-kicks dancer over -> gets up & counters!
    public static final int SPECIAL_CROWD_OLLIE       = 24; // Crowd Interaction (Skater): Crowd fan crouches -> Skater ollies right over their head!
    public static final int SPECIAL_CROWD_ZAP_FLOAT   = 25; // Crowd Interaction (Magic/SciFi/Spooky): Crowd fan runs up -> zapped & levitated overhead!
    public static final int SPECIAL_CROWD_CHESTBUMP   = 26; // Crowd Interaction (Comedy/Party): Crowd fan runs in for a comic chest-bump & recovery!
    public static final int SPECIAL_CROWD_DANCEOFF    = 27; // Crowd Interaction (Pop/Mascot/All): Crowd fan joins onstage for synced spin & high-five!
    public static final int SPECIAL_HOTDOG_SQUIRT     = 28; // Hotdog Man exclusive! Ketchup & Mustard squeeze bottles overhead dousing himself!
    public static final int SPECIAL_SNOWMAN_CARROT    = 29; // Snowman exclusive! Plucks & eats his carrot nose, crowd fan runs up & sticks a new one on!
    public static final int SPECIAL_CORGI_TURKEY      = 30; // Corgi exclusive! Pulls out a giant roasted 3D turkey leg & happily chomps it down!
    public static final int SPECIAL_CORGI_SPLOOT      = 31; // Corgi exclusive! Drops flat on tummy with stubby hind legs kicked straight back in the iconic Corgi Sploot!
    public static final int SPECIAL_CORGI_BELLYRUB    = 32; // Corgi crowd exclusive! Rolls happily on his back while a real crowd fan sprints up & belly rubs him!
    public static final int SPECIAL_GINGY_MILK        = 33; // Gingy exclusive! Giant 3D glass of cold milk appears -> cannonball-dunks in with massive milk splash & pops back out!
    public static final int SPECIAL_GINGY_BITE        = 34; // Gingy crowd exclusive! Crowd member sprints onstage & takes a chomp out of Gingy -> crumbs fly & Gingy indignantly recovers!
    public static final int SPECIAL_TIMOTHY_SQUISH    = 35; // Timothy Termite exclusive! Gigantic 3D foot descends from above, squishes him pancake-flat, lifts off & he pops back up!
    public static final int SPECIAL_TIMOTHY_SPRAY     = 36; // Timothy crowd exclusive! Crowd member sprints onstage blasting him with a giant aerosol bug spray can!
    public static final int SPECIAL_FARMER_SPRINKLER  = 37; // Farmer exclusive! Classic Lawn Sprinkler Dance shooting real 3D water jets while Sunflowers bloom all around him!
    public static final int SPECIAL_ASTRO_SHUTTLE     = 38; // Astronaut exclusive! Low-gravity Moon-Bounce + 3D Space Shuttle liftoff & orbit overhead!
    public static final int SPECIAL_ASTRO_ZEROG       = 39; // Astronaut crowd exclusive! Anti-gravity field lifts Astronaut & real crowd fan into hilarious Zero-G float!
    public static final int SPECIAL_COUNT             = 40;

    public static final String[] SPECIAL_NAMES = {
            "COSMIC STAR LEAP", "NEBULA TWIRL", "HIGH-KICK WAVE",
            "VOGUE DROP POSE", "DOUBLE PIROUETTE", "STARLIGHT SWEEP",
            "KITTY TWIRL!!", "HO-HO GIFT TOSS!!", "DRAGON KICK!!", "EXCALIBUR SLASH!!", "GRID DISC SPIN!!",
            "SPOOKY FLOAT!!", "TOMB UNRAVEL!!", "FULL MOON HOWL!!", "MEGA POSEDOWN!!", "BOWLING STRIKE!!",
            "100 MPH FASTBALL!!", "ARCANE LIGHTNING!!", "BIGFOOT POUND!!", "SMOKE VANISH!!",
            "UFO BEAM-UP!!", "HAIL MARY TACKLE!!", "900° KICKFLIP AIR!!",
            "CROWD DOJO DUEL!!", "OLLIE OVER FAN!!", "CROWD LEVITATION!!", "CROWD HYPE BUMP!!", "CROWD DANCE-OFF!!",
            "CONDIMENT SHOWER!!", "CARROT SNACK!!", "TURKEY LEG FEAST!!", "ULTIMATE SPLOOT!!", "BELLY RUB TIME!!",
            "MILK DUNK!!", "COOKIE BITE!!", "SQUISH!!", "BUG SPRAY!!", "SPRINKLER!!",
            "SHUTTLE LAUNCH!!", "ZERO-G FLOAT!!"
    };

    /** Full articulated skeletal pose (angles in radians, offsets in world meters). */
    public static final class Pose {
        public float hipX, hipY, hipZ;
        public float hipRoll, hipPitch, hipYaw;
        public float chestRoll, chestPitch, chestYaw;
        public float headPitch, headRoll, headYaw;

        public float lHipRoll, rHipRoll, lHipPitch, rHipPitch;
        public float lKneeBend, rKneeBend;
        public float lFootLift, rFootLift; // Extra ankle/toe flex when stepping or in passé

        // 3-DOF shoulder (roll = abduction, pitch = forward/up, twist = axial) + 1-DOF elbow hinge + 2-DOF wrist
        public float lShRoll, rShRoll, lShPitch, rShPitch, lShTwist, rShTwist;
        public float lElbFlex, rElbFlex;
        public float lWristPitch, rWristPitch, lWristRoll, rWristRoll;

        // World Y spin angle (for rhythmic spotted turns)
        public float spinY;

        public void reset() {
            hipX = hipY = hipZ = 0f;
            hipRoll = hipPitch = hipYaw = 0f;
            chestRoll = chestPitch = chestYaw = 0f;
            headPitch = headRoll = headYaw = 0f;
            lHipRoll = -0.11f; rHipRoll = 0.11f;
            lHipPitch = 0.09f; rHipPitch = 0.09f;
            lKneeBend = 0.18f; rKneeBend = 0.18f;
            lFootLift = 0f; rFootLift = 0f;
            lShRoll = -0.30f; rShRoll = 0.30f;
            lShPitch = -0.08f; rShPitch = -0.08f;
            lShTwist = 0.78f; rShTwist = -0.78f;
            lElbFlex = 1.02f; rElbFlex = 1.02f;
            lWristPitch = -0.15f; rWristPitch = -0.15f;
            lWristRoll = 0f; rWristRoll = 0f;
            spinY = 0f;
        }

        public void copyFrom(Pose o) {
            hipX = o.hipX; hipY = o.hipY; hipZ = o.hipZ;
            hipRoll = o.hipRoll; hipPitch = o.hipPitch; hipYaw = o.hipYaw;
            chestRoll = o.chestRoll; chestPitch = o.chestPitch; chestYaw = o.chestYaw;
            headPitch = o.headPitch; headRoll = o.headRoll; headYaw = o.headYaw;
            lHipRoll = o.lHipRoll; rHipRoll = o.rHipRoll;
            lHipPitch = o.lHipPitch; rHipPitch = o.rHipPitch;
            lKneeBend = o.lKneeBend; rKneeBend = o.rKneeBend;
            lFootLift = o.lFootLift; rFootLift = o.rFootLift;
            lShRoll = o.lShRoll; rShRoll = o.rShRoll;
            lShPitch = o.lShPitch; rShPitch = o.rShPitch;
            lShTwist = o.lShTwist; rShTwist = o.rShTwist;
            lElbFlex = o.lElbFlex; rElbFlex = o.rElbFlex;
            lWristPitch = o.lWristPitch; rWristPitch = o.rWristPitch;
            lWristRoll = o.lWristRoll; rWristRoll = o.rWristRoll;
            spinY = o.spinY;
        }

        /** Smooth exponential + soft-overshoot damping toward target pose (prevents ALL robotic snaps!). */
        public void smoothToward(Pose target, float dt) {
            // Different speeds per body region create real organic follow-through:
            // Legs & hips are snappy; chest & shoulders glide; head & wrists trail gracefully!
            float kFast = 1f - (float) Math.exp(-dt * 15.5f);
            float kMid  = 1f - (float) Math.exp(-dt * 11.5f);
            float kSoft = 1f - (float) Math.exp(-dt * 9.0f);

            hipX += (target.hipX - hipX) * kFast;
            hipY += (target.hipY - hipY) * kFast;
            hipZ += (target.hipZ - hipZ) * kFast;
            hipRoll  += (target.hipRoll  - hipRoll)  * kFast;
            hipPitch += (target.hipPitch - hipPitch) * kFast;
            hipYaw   += (target.hipYaw   - hipYaw)   * kFast;

            chestRoll  += (target.chestRoll  - chestRoll)  * kMid;
            chestPitch += (target.chestPitch - chestPitch) * kMid;
            chestYaw   += (target.chestYaw   - chestYaw)   * kMid;

            headPitch += (target.headPitch - headPitch) * kSoft;
            headRoll  += (target.headRoll  - headRoll)  * kSoft;
            headYaw   += (target.headYaw   - headYaw)   * kFast; // Fast enough for crisp head-spotting whip!

            lHipRoll  += (target.lHipRoll  - lHipRoll)  * kFast;
            rHipRoll  += (target.rHipRoll  - rHipRoll)  * kFast;
            lHipPitch += (target.lHipPitch - lHipPitch) * kFast;
            rHipPitch += (target.rHipPitch - rHipPitch) * kFast;
            lKneeBend += (target.lKneeBend - lKneeBend) * kFast;
            rKneeBend += (target.rKneeBend - rKneeBend) * kFast;
            lFootLift += (target.lFootLift - lFootLift) * kFast;
            rFootLift += (target.rFootLift - rFootLift) * kFast;

            lShRoll   += (target.lShRoll   - lShRoll)   * kMid;
            rShRoll   += (target.rShRoll   - rShRoll)   * kMid;
            lShPitch  += (target.lShPitch  - lShPitch)  * kMid;
            rShPitch  += (target.rShPitch  - rShPitch)  * kMid;
            lShTwist  += (target.lShTwist  - lShTwist)  * kMid;
            rShTwist  += (target.rShTwist  - rShTwist)  * kMid;
            lElbFlex  += (target.lElbFlex  - lElbFlex)  * kMid;
            rElbFlex  += (target.rElbFlex  - rElbFlex)  * kMid;

            lWristPitch += (target.lWristPitch - lWristPitch) * kSoft;
            rWristPitch += (target.rWristPitch - rWristPitch) * kSoft;
            lWristRoll  += (target.lWristRoll  - lWristRoll)  * kSoft;
            rWristRoll  += (target.rWristRoll  - rWristRoll)  * kSoft;

            // Shortest-angle wrap for continuous rhythmic spin
            float dSpin = target.spinY - spinY;
            while (dSpin > (float) Math.PI) dSpin -= (float) (Math.PI * 2.0);
            while (dSpin < -(float) Math.PI) dSpin += (float) (Math.PI * 2.0);
            spinY += dSpin * (1f - (float) Math.exp(-dt * 20f));
        }
    }

    /** Per-dancer randomized phrase playlist + smooth pose state (zero per-frame allocations!). */
    public static final class Sequencer {
        public final Pose target = new Pose();
        public final Pose current = new Pose();
        private boolean initialized = false;
        private int lastPhraseIdx = -1;
        public int activeMove = MOVE_POP_HIP_SLIDE;
        private int prevMove = -1;
        private int phrasesSinceSpin = 0;
        private int phrasesSinceBreak = 0;
        private int forcedDebugMove = -1;
        private final Random rng = new Random(System.nanoTime());

        public void setDebugMove(int moveId) {
            this.forcedDebugMove = (moveId >= 0 && moveId < MOVE_COUNT) ? moveId : -1;
            if (this.forcedDebugMove >= 0) this.activeMove = this.forcedDebugMove;
        }

        // Active Special Showstopper Move (triggered by StageCameraDirector on ~1/3 of peak camera shots!)
        private int specialMoveId = -1;
        private float specialElapsed = 0f;
        private float specialDur = 0f;

        public void triggerSpecialMove(int moveId, float durationSec) {
            this.specialMoveId = Math.max(0, moveId % SPECIAL_COUNT);
            this.specialElapsed = 0f;
            this.specialDur = Math.max(2.0f, durationSec);
        }

        public int getActiveSpecialMoveId() {
            return specialMoveId;
        }

        public float getActiveSpecialPhase() {
            if (specialMoveId < 0 || specialDur <= 0.05f) return 0f;
            return Math.max(0f, Math.min(1f, specialElapsed / specialDur));
        }

        public void reset(boolean preferPop) {
            initialized = false;
            lastPhraseIdx = -1;
            activeMove = (forcedDebugMove >= 0) ? forcedDebugMove : (preferPop ? MOVE_COSMIC_DANCE : MOVE_HIPHOP_BODY_WAVE);
            prevMove = -1;
            phrasesSinceSpin = 0;
            phrasesSinceBreak = 0;
            specialMoveId = -1;
            specialElapsed = 0f;
            specialDur = 0f;
            target.reset();
            current.reset();
        }

        public Pose evaluate(float beat, float dt, float hype, boolean preferPop,
                             int lastStepLane, float stepTimer, float jumpTimer, float missTimer,
                             boolean victoryMode, boolean defeatMode) {
            return evaluate(beat, dt, hype, preferPop, false,
                    lastStepLane, stepTimer, jumpTimer, missTimer, victoryMode, defeatMode);
        }

        public Pose evaluate(float beat, float dt, float hype, boolean preferPop, boolean preferRobot,
                             int lastStepLane, float stepTimer, float jumpTimer, float missTimer,
                             boolean victoryMode, boolean defeatMode) {
            return evaluate(beat, dt, hype, preferPop, preferRobot, false,
                    lastStepLane, stepTimer, jumpTimer, missTimer, victoryMode, defeatMode);
        }

        public Pose evaluate(float beat, float dt, float hype, boolean preferPop, boolean preferRobot, boolean isCrowd,
                             int lastStepLane, float stepTimer, float jumpTimer, float missTimer,
                             boolean victoryMode, boolean defeatMode) {
            return evaluate(beat, dt, hype, preferPop, preferRobot, isCrowd, true,
                    lastStepLane, stepTimer, jumpTimer, missTimer, victoryMode, defeatMode);
        }

        public Pose evaluate(float beat, float dt, float hype, boolean preferPop, boolean preferRobot,
                             boolean isCrowd, boolean allowBreakdance,
                             int lastStepLane, float stepTimer, float jumpTimer, float missTimer,
                             boolean victoryMode, boolean defeatMode) {
            return evaluate(beat, dt, hype, preferPop, preferRobot, false, isCrowd, allowBreakdance,
                    lastStepLane, stepTimer, jumpTimer, missTimer, victoryMode, defeatMode);
        }

        public Pose evaluate(float beat, float dt, float hype, boolean preferPop, boolean preferRobot,
                             boolean preferMoonwalk, boolean isCrowd, boolean allowBreakdance,
                             int lastStepLane, float stepTimer, float jumpTimer, float missTimer,
                             boolean victoryMode, boolean defeatMode) {
            int phraseIdx = (int) Math.floor(beat / 8f);
            if (forcedDebugMove >= 0) {
                activeMove = forcedDebugMove;
                lastPhraseIdx = phraseIdx;
            } else if (phraseIdx != lastPhraseIdx || (!allowBreakdance && isBreakdanceMove(activeMove))) {
                lastPhraseIdx = phraseIdx;
                if (phraseIdx == 0) {
                    activeMove = preferMoonwalk ? MOVE_MOONWALK_GLIDE : (preferRobot ? MOVE_THE_ROBOT : (preferPop ? MOVE_COSMIC_DANCE : MOVE_HIPHOP_BODY_WAVE));
                } else {
                    activeMove = pickNextMove(preferPop, preferRobot, preferMoonwalk, isCrowd, allowBreakdance);
                }
            }
            float pPhase = (beat - phraseIdx * 8f) / 8f; // 0..1 across 8 beats

            if (!victoryMode && !defeatMode && specialMoveId >= 0) {
                specialElapsed += dt;
                if (specialElapsed >= specialDur) {
                    specialMoveId = -1;
                }
            }

            if (!victoryMode && !defeatMode) {
                if (specialMoveId >= 0) {
                    float spPhase = Math.max(0f, Math.min(1f, specialElapsed / Math.max(0.1f, specialDur)));
                    evalSpecialMove(specialMoveId, spPhase, beat, hype, target);
                } else {
                    evalMove(activeMove, pPhase, beat, hype, target);
                }
            } else {
                target.reset();
                float bounce = (float) Math.abs(Math.sin(beat * (float) Math.PI));
                if (victoryMode) {
                    target.lShRoll = 0.24f; target.rShRoll = -0.24f;
                    target.lShPitch = -2.50f - 0.14f * bounce; target.rShPitch = -2.50f - 0.14f * bounce;
                    target.lShTwist = 0.40f; target.rShTwist = -0.40f;
                    target.lElbFlex = 0.45f; target.rElbFlex = 0.45f;
                    target.lWristPitch = 0.25f * (float) Math.sin(beat * Math.PI * 2f);
                    target.rWristPitch = -target.lWristPitch;
                    target.headPitch = -0.10f;
                    target.hipY = bounce * 0.14f;
                    target.spinY = (float) Math.sin(beat * 0.7f) * 0.30f;
                } else {
                    target.chestPitch = 0.24f; target.headPitch = 0.28f;
                    target.lShRoll = -0.15f; target.rShRoll = 0.15f;
                    target.lShPitch = -0.04f; target.rShPitch = -0.04f;
                    target.lElbFlex = 0.32f; target.rElbFlex = 0.32f;
                }
            }

            // Organic step-reactive dance-pad footwork layered smoothly onto the current dance!
            if (stepTimer > 0.01f && !defeatMode && !victoryMode) {
                float stepA = (float) Math.sin(stepTimer * Math.PI) * 0.65f;
                switch (lastStepLane) {
                    case 0: // Left step accent
                        target.hipX -= 0.11f * stepA;
                        target.lHipRoll -= 0.20f * stepA;
                        target.lHipPitch += 0.20f * stepA;
                        target.lKneeBend += 0.28f * stepA;
                        target.chestRoll += 0.12f * stepA;
                        break;
                    case 1: // Down step accent (crisp bounce dip)
                        target.lHipPitch += 0.24f * stepA;
                        target.rHipPitch += 0.22f * stepA;
                        target.lKneeBend += 0.42f * stepA;
                        target.rKneeBend += 0.38f * stepA;
                        target.chestPitch += 0.12f * stepA;
                        break;
                    case 2: // Up step accent (energetic lift)
                        target.hipZ -= 0.06f * stepA;
                        target.rHipPitch += 0.26f * stepA;
                        target.rKneeBend += 0.34f * stepA;
                        target.headPitch -= 0.10f * stepA;
                        break;
                    case 3: // Right step accent
                        target.hipX += 0.11f * stepA;
                        target.rHipRoll += 0.20f * stepA;
                        target.rHipPitch += 0.20f * stepA;
                        target.rKneeBend += 0.28f * stepA;
                        target.chestRoll -= 0.12f * stepA;
                        break;
                }
            }

            if (jumpTimer > 0.01f && !defeatMode) {
                float jA = (float) Math.sin(jumpTimer * Math.PI);
                target.hipY = Math.max(target.hipY, jA * 0.26f);
                target.lKneeBend += 0.35f * jA;
                target.rKneeBend += 0.35f * jA;
            }
            if (missTimer > 0.05f && !defeatMode) {
                target.chestRoll += (float) Math.sin(missTimer * 18f) * 0.14f * missTimer;
                target.chestPitch += 0.12f * missTimer;
                target.headPitch += 0.12f * missTimer;
            }

            if (!initialized) {
                current.copyFrom(target);
                initialized = true;
            } else {
                current.smoothToward(target, Math.max(0.004f, Math.min(0.05f, dt)));
            }
            return current;
        }

        private static final int[] BREAKDANCE_MOVES = {
                MOVE_THE_WORM, MOVE_BREAKDANCE_HEADSPIN, MOVE_BREAKDANCE_WINDMILL, MOVE_BREAKDANCE_HANDSTAND
        };

        private static boolean isBreakdanceMove(int move) {
            return move == MOVE_THE_WORM
                    || (move >= MOVE_BREAKDANCE_HEADSPIN && move <= MOVE_BREAKDANCE_HANDSTAND);
        }

        private int pickNextMove(boolean preferPop, boolean preferRobot, boolean preferMoonwalk, boolean isCrowd, boolean allowBreakdance) {
            prevMove = activeMove;
            phrasesSinceSpin++;
            phrasesSinceBreak++;
            // Higher probability of triggering Moonwalk for Astronaut (silky low-gravity lunar glides!)
            if (preferMoonwalk && prevMove != MOVE_MOONWALK_GLIDE && rng.nextFloat() < 0.36f) {
                return MOVE_MOONWALK_GLIDE;
            }
            // Higher probability of triggering The Robot for the Cyber Bot character (never locked endlessly, mixes naturally!)
            if (preferRobot && prevMove != MOVE_THE_ROBOT && rng.nextFloat() < 0.38f) {
                return MOVE_THE_ROBOT;
            }
            // Truly rare show-stopping Breakdance pop-out (Worm, Headspin, Windmill, Handstand):
            // Skipped completely when Breakdancing is disabled on the dancer!
            boolean prevWasBreak = isBreakdanceMove(prevMove);
            int minBreakPhrases = isCrowd ? 16 : 8;
            float breakChance   = isCrowd ? 0.012f : 0.055f;
            if (allowBreakdance && !prevWasBreak && phrasesSinceBreak >= minBreakPhrases && rng.nextFloat() < breakChance) {
                phrasesSinceBreak = 0;
                return BREAKDANCE_MOVES[rng.nextInt(BREAKDANCE_MOVES.length)];
            }
            // Occasional rhythmic spotted pirouette as a musical flourish (never back-to-back!)
            if (phrasesSinceSpin >= 4 && rng.nextFloat() < 0.28f) {
                phrasesSinceSpin = 0;
                return MOVE_SPOTTED_PIROUETTE;
            }
            // Weighted random selection mixing Cosmic Dance, Viral/Comical Dances (incl. Robot, Horse-Riding, Moonwalk), and club grooves!
            int candidate;
            int standardViralCount = (MOVE_THE_ROBOT - MOVE_MACARENA) + 1; // Macarena..The Robot (skips MOVE_THE_WORM -> rare breakdance!)
            for (int tries = 0; tries < 10; tries++) {
                float r = rng.nextFloat();
                if (r < 0.14f) {
                    candidate = MOVE_COSMIC_DANCE;
                } else if (r < 0.68f) {
                    candidate = MOVE_MACARENA + rng.nextInt(standardViralCount);
                } else if (preferPop && r < 0.82f) {
                    candidate = rng.nextInt(3); // 0..2 signature pop moves
                } else {
                    candidate = rng.nextInt(MOVE_THE_ROBOT + 1);
                    if (candidate == MOVE_SPOTTED_PIROUETTE) candidate = MOVE_COSMIC_DANCE;
                }
                if (candidate == MOVE_THE_WORM) candidate = MOVE_THE_ROBOT;
                if (candidate != prevMove) return candidate;
            }
            int fallback = (prevMove + 1) % (MOVE_THE_ROBOT + 1);
            return (fallback == MOVE_THE_WORM) ? MOVE_THE_ROBOT : fallback;
        }
    }

    /** Evaluates any of the 10 popular dance routines with phase-lagged organic spine, arms, legs & wrists! */
    private static void evalMove(int move, float pPhase, float beat, float hype, Pose p) {
        p.reset();

        // Phase-lagged rhythmic oscillators: pelvis leads -> chest lags 0.12 beats -> head lags 0.24 beats!
        float pi = (float) Math.PI;
        float halfBeat      = beat * pi;                  // 2-beat cycle (left-right groove)
        float halfBeatChest = (beat - 0.12f) * pi;        // Natural spine follow-through lag!
        float halfBeatHead  = (beat - 0.24f) * pi;        // Natural head follow-through lag!
        float fullBeat      = beat * pi * 2f;             // 1-beat cycle (crisp downbeat bounce)
        float fullBeatLag   = (beat - 0.14f) * pi * 2f;   // Trailing wrist/shoulder bounce!

        float sway       = (float) Math.sin(halfBeat);
        float cosSway    = (float) Math.cos(halfBeat);
        float swayChest  = (float) Math.sin(halfBeatChest);
        float swayHead   = (float) Math.sin(halfBeatHead);
        float bounce     = (float) Math.abs(Math.sin(halfBeat));
        float dip        = 1f - bounce;                   // Deepest right on the beat!
        float doubleSway = (float) Math.sin(fullBeat);
        float wristWave  = (float) Math.sin(fullBeatLag);

        // Exaggerated elastic Cosmic-Dance base groove: dynamic hip pop, bouncy knees, toe-lifts & trailing wrists!
        p.hipX = sway * 0.19f * hype;
        p.hipRoll = sway * 0.28f * hype;
        p.hipYaw = cosSway * 0.26f * hype;
        p.hipPitch = 0.05f * dip;

        p.chestRoll = -swayChest * 0.25f * hype;
        p.chestPitch = 0.05f + 0.08f * dip;
        p.chestYaw = -cosSway * 0.25f * hype;

        p.headPitch = -0.03f + 0.07f * (float) Math.sin(fullBeatLag);
        p.headRoll = swayHead * 0.20f * hype;
        p.headYaw = -swayHead * 0.19f * hype;

        // Expressive athletic leg work (deep plié bounce + dynamic alternating knee drive & pointed toe pop!)
        float baseBend = 0.14f + 0.22f * dip * hype;
        p.lHipRoll = -0.14f - 0.08f * Math.max(0f, sway);
        p.rHipRoll =  0.14f + 0.08f * Math.max(0f, -sway);
        p.lHipPitch = baseBend + 0.28f * Math.max(0f, sway);
        p.rHipPitch = baseBend + 0.28f * Math.max(0f, -sway);
        p.lKneeBend = p.lHipPitch * 1.82f + 0.08f;
        p.rKneeBend = p.rHipPitch * 1.82f + 0.08f;
        p.lFootLift = 0.34f * Math.max(0f, sway);
        p.rFootLift = 0.34f * Math.max(0f, -sway);

        // Fluid expressive trailing wrists shared baseline (overridden/amplified per dance!)
        p.lWristPitch = -0.30f + 0.42f * wristWave;
        p.rWristPitch = -0.30f - 0.42f * wristWave;
        p.lWristRoll  =  0.34f * (float) Math.cos(fullBeatLag);
        p.rWristRoll  = -0.34f * (float) Math.cos(fullBeatLag);

        switch (move) {
            case MOVE_POP_HIP_SLIDE:
                // Iconic Paris Pop S-curve hip pops + hands gliding softly down front hips/thighs!
                p.hipX = sway * 0.18f * hype;
                p.hipRoll = sway * 0.27f * hype;
                p.hipYaw = cosSway * 0.24f * hype;
                p.chestRoll = -swayChest * 0.22f * hype;
                p.chestYaw = -swayChest * 0.24f * hype;
                p.headRoll = swayHead * 0.18f * hype;
                p.headYaw = swayHead * 0.16f * hype;

                // Hands trace softly up and down the front of her hips/thighs with feminine wrist curve!
                p.lShRoll = -0.35f - 0.05f * bounce;
                p.rShRoll =  0.35f + 0.05f * bounce;
                p.lShPitch =  0.04f + 0.12f * sway;
                p.rShPitch =  0.04f - 0.12f * sway;
                p.lShTwist =  0.88f;
                p.rShTwist = -0.88f;
                p.lElbFlex =  1.10f + 0.14f * sway;
                p.rElbFlex =  1.10f - 0.14f * sway;
                p.lWristPitch = -0.28f - 0.18f * wristWave;
                p.rWristPitch = -0.28f + 0.18f * wristWave;
                p.lWristRoll =  0.18f * sway;
                p.rWristRoll = -0.18f * sway;
                break;

            case MOVE_POP_WAVE_TEASE:
            {
                // First 4 beats: graceful overhead sway; next 4 beats: cheeky one-hand-on-hip, one-hand-by-cheek!
                if (pPhase < 0.50f) {
                    p.hipX = sway * 0.16f * hype;
                    p.hipRoll = sway * 0.24f * hype;
                    p.chestRoll = -swayChest * 0.21f * hype;
                    p.headRoll = -swayHead * 0.16f * hype;
                    p.lShRoll =  0.24f + swayChest * 0.16f;
                    p.rShRoll = -0.24f + swayChest * 0.16f;
                    p.lShPitch = -2.35f + 0.14f * bounce;
                    p.rShPitch = -2.35f + 0.14f * bounce;
                    p.lShTwist =  0.52f;
                    p.rShTwist = -0.52f;
                    p.lElbFlex =  0.88f + 0.16f * dip;
                    p.rElbFlex =  0.88f + 0.16f * dip;
                    p.lWristPitch = -0.35f + 0.28f * wristWave;
                    p.rWristPitch = -0.35f - 0.28f * wristWave;
                } else {
                    float dir = (pPhase < 0.75f) ? 1f : -1f;
                    p.hipX = (dir * 0.11f + sway * 0.08f) * hype;
                    p.hipRoll = (dir * 0.18f + sway * 0.12f) * hype;
                    p.chestRoll = -p.hipRoll * 0.82f;
                    p.headRoll = dir * 0.20f + swayHead * 0.08f;
                    p.headYaw = -dir * 0.18f;
                    if (dir > 0f) {
                        p.rShRoll = -0.24f; p.rShPitch = -2.02f - 0.10f * bounce; p.rShTwist = -0.60f; p.rElbFlex = 1.38f;
                        p.rWristPitch = -0.40f + 0.22f * wristWave;
                        p.lShRoll = -0.35f; p.lShPitch =  0.05f; p.lShTwist =  0.88f; p.lElbFlex = 1.12f;
                    } else {
                        p.lShRoll =  0.24f; p.lShPitch = -2.02f - 0.10f * bounce; p.lShTwist =  0.60f; p.lElbFlex = 1.38f;
                        p.lWristPitch = -0.40f + 0.22f * wristWave;
                        p.rShRoll =  0.35f; p.rShPitch =  0.05f; p.rShTwist = -0.88f; p.rElbFlex = 1.12f;
                    }
                }
                break;
            }

            case MOVE_POP_SHIMMY_DIP:
            {
                // Bouncy Paris Pop plié crouch + crisp double-beat shoulder shimmy!
                float crouch = (pPhase < 0.55f) ? 1f : 0f;
                p.hipX = sway * 0.13f * hype;
                p.chestPitch = 0.14f + 0.10f * crouch + 0.05f * dip;
                p.chestYaw = doubleSway * 0.30f * hype;
                p.chestRoll = -doubleSway * 0.13f * hype;
                p.headPitch = -0.08f * crouch;
                p.headYaw = -doubleSway * 0.20f;
                p.lHipPitch = (0.26f + 0.12f * dip) * crouch + (0.14f + 0.14f * Math.max(0f, sway)) * (1f - crouch);
                p.rHipPitch = (0.26f + 0.12f * dip) * crouch + (0.14f + 0.14f * Math.max(0f, -sway)) * (1f - crouch);
                p.lKneeBend = p.lHipPitch * 1.85f + 0.08f;
                p.rKneeBend = p.rHipPitch * 1.85f + 0.08f;

                p.lShRoll = -0.24f; p.rShRoll = 0.24f;
                p.lShPitch = -0.26f - 0.20f * Math.max(0f, doubleSway);
                p.rShPitch = -0.26f - 0.20f * Math.max(0f, -doubleSway);
                p.lShTwist =  0.56f; p.rShTwist = -0.56f;
                p.lElbFlex =  1.38f + 0.22f * Math.max(0f, doubleSway);
                p.rElbFlex =  1.38f + 0.22f * Math.max(0f, -doubleSway);
                p.lWristPitch = -0.14f + 0.18f * wristWave;
                p.rWristPitch = -0.14f - 0.18f * wristWave;
                break;
            }

            case MOVE_DISCO_POINT:
            {
                // Classic Saturday Night Fever diagonal disco point (Right arm points UP-RIGHT -> DOWN-LEFT across waist!)
                float upAmt = 0.5f + 0.5f * sway; // 1 = high diagonal point, 0 = low cross-body hip point
                p.hipX = (upAmt - 0.5f) * 0.32f * hype;
                p.hipRoll = (upAmt - 0.5f) * 0.42f * hype;
                p.hipYaw = (upAmt - 0.5f) * 0.34f * hype;
                p.chestRoll = -(upAmt - 0.5f) * 0.30f * hype;
                p.chestYaw = (upAmt - 0.5f) * 0.30f * hype;
                p.headYaw = -(upAmt - 0.5f) * 0.22f;
                p.headPitch = -0.10f * upAmt + 0.05f * (1f - upAmt);

                // Left hand rests stylishly on left hip throughout
                p.lShRoll = -0.36f; p.lShPitch = 0.06f; p.lShTwist = 0.90f; p.lElbFlex = 1.15f;
                p.lWristPitch = -0.22f;

                // Right arm swings smoothly between high disco point & low cross-body point!
                p.rShRoll  = -0.34f * upAmt + (-0.18f) * (1f - upAmt);
                p.rShPitch = -2.38f * upAmt + (-0.52f) * (1f - upAmt);
                p.rShTwist =  0.15f * upAmt + (-0.95f) * (1f - upAmt);
                p.rElbFlex =  0.22f * upAmt +  0.55f * (1f - upAmt);
                p.rWristPitch = 0.10f * upAmt - 0.18f * (1f - upAmt);

                // Bouncy disco knee pop on every beat
                p.lHipPitch = 0.12f + 0.22f * dip;
                p.rHipPitch = 0.12f + 0.22f * dip;
                p.lKneeBend = p.lHipPitch * 1.75f + 0.06f;
                p.rKneeBend = p.rHipPitch * 1.75f + 0.06f;
                break;
            }

            case MOVE_RUNNING_MAN:
            {
                // Energetic 90s/00s Pop Running Man / Shuffle Bounce!
                float stepL = Math.max(0f, sway);
                float stepR = Math.max(0f, -sway);
                p.hipX = sway * 0.08f * hype;
                p.hipZ = 0.04f * dip;
                p.hipY = 0.04f * bounce;
                p.hipRoll = sway * 0.14f * hype;
                p.chestPitch = 0.12f + 0.06f * dip;
                p.chestYaw = -swayChest * 0.26f * hype;
                p.headPitch = -0.06f + 0.09f * dip; // Snappy head nod on every beat!

                // Alternating high-knee drive + back slide!
                p.lHipPitch = 0.56f * stepL - 0.16f * stepR + 0.08f;
                p.rHipPitch = 0.56f * stepR - 0.16f * stepL + 0.08f;
                p.lKneeBend = 1.02f * stepL + 0.22f * stepR + 0.10f;
                p.rKneeBend = 1.02f * stepR + 0.22f * stepL + 0.10f;
                p.lFootLift = 0.35f * stepL;
                p.rFootLift = 0.35f * stepR;

                // Natural athletic opposite-arm pump!
                p.lShRoll = -0.18f; p.rShRoll = 0.18f;
                p.lShPitch = -0.68f * stepR + 0.30f * stepL;
                p.rShPitch = -0.68f * stepL + 0.30f * stepR;
                p.lShTwist =  0.26f; p.rShTwist = -0.26f;
                p.lElbFlex =  1.45f; p.rElbFlex =  1.45f;
                p.lWristPitch = -0.10f; p.rWristPitch = -0.10f;
                break;
            }

            case MOVE_HIPHOP_BODY_WAVE:
            {
                // Fluid Hip-Hop Two-Step Groove + Spine Body Wave Isolation!
                float wavePelvis = (float) Math.sin(fullBeat);
                float waveChest  = (float) Math.sin(fullBeat - 0.95f);
                float waveHead   = (float) Math.sin(fullBeat - 1.85f);

                p.hipX = sway * 0.19f * hype;
                p.hipZ = 0.06f * wavePelvis * hype;
                p.hipRoll = sway * 0.16f * hype;
                p.hipPitch = 0.08f * wavePelvis;

                p.chestPitch = 0.10f + 0.16f * waveChest * hype;
                p.chestRoll = -swayChest * 0.22f * hype;
                p.chestYaw = swayChest * 0.24f * hype;

                p.headPitch = -0.05f + 0.14f * waveHead;
                p.headRoll = -swayHead * 0.15f;

                // Deep relaxed hip-hop bounce in knees
                p.lHipPitch = 0.18f + 0.22f * dip + 0.10f * Math.max(0f, sway);
                p.rHipPitch = 0.18f + 0.22f * dip + 0.10f * Math.max(0f, -sway);
                p.lKneeBend = p.lHipPitch * 1.85f + 0.08f;
                p.rKneeBend = p.rHipPitch * 1.85f + 0.08f;

                // Loose, swaggering bent arms grooving side-to-side
                p.lShRoll = -0.26f - 0.08f * Math.max(0f, -swayChest);
                p.rShRoll =  0.26f + 0.08f * Math.max(0f,  swayChest);
                p.lShPitch = -0.34f - 0.26f * Math.max(0f,  swayChest);
                p.rShPitch = -0.34f - 0.26f * Math.max(0f, -swayChest);
                p.lShTwist =  0.64f; p.rShTwist = -0.64f;
                p.lElbFlex =  1.25f + 0.25f * dip;
                p.rElbFlex =  1.25f + 0.25f * dip;
                p.lWristPitch = -0.16f + 0.22f * wristWave;
                p.rWristPitch = -0.16f + 0.22f * wristWave;
                break;
            }

            case MOVE_KPOP_CHORUS_POP:
            {
                // Sharp-yet-cute K-Pop point choreography: alternating high-frame & heart-level snaps!
                float side = (Math.sin(halfBeat) >= 0) ? 1f : -1f;
                float snap = (float) Math.pow(Math.abs(sway), 0.55f) * side;
                p.hipX = snap * 0.16f * hype;
                p.hipRoll = snap * 0.24f * hype;
                p.chestRoll = -snap * 0.18f * hype;
                p.chestYaw = -snap * 0.22f * hype;
                p.headRoll = snap * 0.18f;
                p.headYaw = -snap * 0.16f;

                // Snappy alternating idol arm geometry (one up-frame, one tucked by chest!)
                float rHi = 0.5f + 0.5f * snap;
                float lHi = 1f - rHi;
                p.lShRoll  =  0.18f * lHi + (-0.28f) * (1f - lHi);
                p.lShPitch = -1.95f * lHi + (-0.32f) * (1f - lHi);
                p.lShTwist =  0.55f * lHi +  0.82f * (1f - lHi);
                p.lElbFlex =  1.15f * lHi +  1.58f * (1f - lHi);

                p.rShRoll  = -0.18f * rHi +  0.28f * (1f - rHi);
                p.rShPitch = -1.95f * rHi + (-0.32f) * (1f - rHi);
                p.rShTwist = -0.55f * rHi + (-0.82f) * (1f - rHi);
                p.rElbFlex =  1.15f * rHi +  1.58f * (1f - rHi);

                p.lWristPitch = -0.32f * lHi + 0.18f * wristWave;
                p.rWristPitch = -0.32f * rHi - 0.18f * wristWave;

                p.lHipPitch = 0.14f + 0.20f * Math.max(0f, snap);
                p.rHipPitch = 0.14f + 0.20f * Math.max(0f, -snap);
                p.lKneeBend = p.lHipPitch * 1.75f + 0.06f;
                p.rKneeBend = p.rHipPitch * 1.75f + 0.06f;
                break;
            }

            case MOVE_CHARLESTON_TWIST:
            {
                // Playful House / Charleston twist footwork + swinging bent arms!
                float kickL = Math.max(0f, sway);
                float kickR = Math.max(0f, -sway);
                p.hipX = sway * 0.12f * hype;
                p.hipYaw = doubleSway * 0.34f * hype;
                p.hipRoll = sway * 0.16f * hype;
                p.chestYaw = -doubleSway * 0.28f * hype;
                p.chestRoll = -swayChest * 0.16f * hype;
                p.headRoll = swayHead * 0.15f;

                p.lHipRoll = -0.14f - 0.10f * doubleSway;
                p.rHipRoll =  0.14f - 0.10f * doubleSway;
                p.lHipPitch = 0.44f * kickL + 0.08f;
                p.rHipPitch = 0.44f * kickR + 0.08f;
                p.lKneeBend = 0.64f * kickL + 0.22f;
                p.rKneeBend = 0.64f * kickR + 0.22f;
                p.lFootLift = 0.25f * kickL;
                p.rFootLift = 0.25f * kickR;

                // Rhythmic counter-swinging Charleston arms
                p.lShRoll = -0.24f; p.rShRoll = 0.24f;
                p.lShPitch = -0.78f * kickR + 0.26f * kickL;
                p.rShPitch = -0.78f * kickL + 0.26f * kickR;
                p.lShTwist =  0.34f; p.rShTwist = -0.34f;
                p.lElbFlex =  1.32f; p.rElbFlex =  1.32f;
                p.lWristPitch = -0.24f * sway;
                p.rWristPitch =  0.24f * sway;
                break;
            }

            case MOVE_LATIN_FIGURE8:
            {
                // Fluid continuous Latin / Pop figure-8 hip glide + alternating sensual shoulder rolls!
                float fig8X = (float) Math.sin(halfBeat);
                float fig8Z = (float) Math.sin(fullBeat) * 0.55f;
                p.hipX = fig8X * 0.20f * hype;
                p.hipZ = fig8Z * 0.08f * hype;
                p.hipRoll = fig8X * 0.28f * hype;
                p.hipYaw = cosSway * 0.30f * hype;

                p.chestRoll = -swayChest * 0.20f * hype;
                p.chestYaw = -cosSway * 0.22f * hype;
                p.headYaw = swayHead * 0.24f * hype;
                p.headRoll = -swayHead * 0.16f * hype;

                // Soft graceful expressive arms floating near waist/ribs
                p.lShRoll = -0.34f - 0.08f * bounce;
                p.rShRoll =  0.34f + 0.08f * bounce;
                p.lShPitch = -0.20f + 0.22f * cosSway;
                p.rShPitch = -0.20f - 0.22f * cosSway;
                p.lShTwist =  0.58f; p.rShTwist = -0.58f;
                p.lElbFlex =  1.15f + 0.22f * swayChest;
                p.rElbFlex =  1.15f - 0.22f * swayChest;
                p.lWristPitch = -0.35f + 0.30f * (float) Math.sin(halfBeatHead);
                p.rWristPitch = -0.35f - 0.30f * (float) Math.sin(halfBeatHead);
                break;
            }

            case MOVE_COSMIC_DANCE:
            {
                // DIRECTLY INSPIRED BY COSMIC DANCE (W70DODF.mp4):
                // Exaggerated elastic diagonal leans, wide sweeping star-arms with super fluid bent-wrist flicks,
                // playful high-knee kicks & alternating toe-pop leg sweeps, and joyful sassy head tilts!
                float kickL = Math.max(0f, sway);
                float kickR = Math.max(0f, -sway);
                float halfPhrase = (pPhase < 0.50f) ? 1f : -1f;

                p.hipX = sway * 0.24f * hype;
                p.hipY = 0.06f * bounce * hype;
                p.hipRoll = sway * 0.34f * hype;
                p.hipYaw = cosSway * 0.34f * hype;
                p.chestRoll = -swayChest * 0.30f * hype + halfPhrase * 0.12f;
                p.chestYaw = -swayChest * 0.32f * hype;
                p.chestPitch = 0.06f + 0.10f * dip;
                p.headRoll = swayHead * 0.26f * hype;
                p.headYaw = -swayHead * 0.24f * hype;
                p.headPitch = -0.08f + 0.10f * bounce;

                // Exaggerated playful bouncy legs: high knee pop + outward leg kick + crisp pointed toes!
                p.lHipRoll = -0.18f - 0.26f * kickL;
                p.rHipRoll =  0.18f + 0.26f * kickR;
                p.lHipPitch = 0.16f + 0.56f * kickL + 0.16f * dip;
                p.rHipPitch = 0.16f + 0.56f * kickR + 0.16f * dip;
                p.lKneeBend = 0.88f * kickL + 0.30f * dip + 0.12f;
                p.rKneeBend = 0.88f * kickR + 0.30f * dip + 0.12f;
                p.lFootLift = 0.68f * kickL;
                p.rFootLift = 0.68f * kickR;

                if (pPhase < 0.50f) {
                    // Wide cosmic sky-arc arm sweep with dramatic bent-wrist flourishes (frames 00:05-00:08!)
                    p.lShRoll  = -0.92f + 0.45f * swayChest;
                    p.rShRoll  =  0.92f + 0.45f * swayChest;
                    p.lShPitch = -1.65f - 0.55f * kickL;
                    p.rShPitch = -1.65f - 0.55f * kickR;
                    p.lShTwist =  0.55f + 0.30f * cosSway;
                    p.rShTwist = -0.55f - 0.30f * cosSway;
                    p.lElbFlex =  0.42f + 0.55f * kickR;
                    p.rElbFlex =  0.42f + 0.55f * kickL;
                    p.lWristPitch = -0.62f + 0.58f * wristWave;
                    p.rWristPitch = -0.62f - 0.58f * wristWave;
                    p.lWristRoll  =  0.52f * swayHead;
                    p.rWristRoll  = -0.52f * swayHead;
                } else {
                    // Dynamic diagonal star-reach + sassy flicking cheek-frame (frames 00:01-00:04!)
                    float rUp = 0.5f + 0.5f * swayChest;
                    float lUp = 1f - rUp;
                    p.lShRoll  = -0.82f * lUp - 0.25f * rUp;
                    p.lShPitch = -2.35f * lUp - 0.48f * rUp;
                    p.lShTwist =  0.38f * lUp + 0.85f * rUp;
                    p.lElbFlex =  0.25f * lUp + 1.48f * rUp;

                    p.rShRoll  =  0.82f * rUp + 0.25f * lUp;
                    p.rShPitch = -2.35f * rUp - 0.48f * lUp;
                    p.rShTwist = -0.38f * rUp - 0.85f * lUp;
                    p.rElbFlex =  0.25f * rUp + 1.48f * lUp;

                    p.lWristPitch = -0.55f + 0.62f * wristWave;
                    p.rWristPitch = -0.55f - 0.62f * wristWave;
                    p.lWristRoll  =  0.48f * doubleSway;
                    p.rWristRoll  = -0.48f * doubleSway;
                }
                break;
            }

            case MOVE_MACARENA: {
                // Iconic 8-Beat Macarena! (R out -> L out -> R flip -> L flip -> R to L shoulder -> L to R shoulder -> head -> hips + HEY MACARENA wiggle!)
                int step = Math.min(7, (int) (pPhase * 8f));
                p.hipX = sway * 0.14f * hype;
                p.hipRoll = sway * 0.22f * hype;
                if (step == 0) {
                    p.rShPitch = -1.52f; p.rElbFlex = 0.08f; p.lShPitch = -0.15f; p.lElbFlex = 0.85f;
                } else if (step == 1) {
                    p.rShPitch = -1.52f; p.rElbFlex = 0.08f; p.lShPitch = -1.52f; p.lElbFlex = 0.08f;
                } else if (step == 2) {
                    p.rShPitch = -1.52f; p.rShTwist = 1.15f; p.rElbFlex = 0.08f; p.lShPitch = -1.52f; p.lElbFlex = 0.08f;
                } else if (step == 3) {
                    p.rShPitch = -1.52f; p.rShTwist = 1.15f; p.lShPitch = -1.52f; p.lShTwist = -1.15f; p.rElbFlex = 0.08f; p.lElbFlex = 0.08f;
                } else if (step == 4) {
                    p.rShPitch = -1.15f; p.rShTwist = -0.95f; p.rElbFlex = 1.85f; p.lShPitch = -1.52f; p.lElbFlex = 0.08f;
                } else if (step == 5) {
                    p.rShPitch = -1.15f; p.rShTwist = -0.95f; p.rElbFlex = 1.85f;
                    p.lShPitch = -1.15f; p.lShTwist =  0.95f; p.lElbFlex = 1.85f;
                } else if (step == 6) {
                    p.lShRoll = -0.55f; p.rShRoll = 0.55f; p.lShPitch = -2.25f; p.rShPitch = -2.25f; p.lElbFlex = 1.75f; p.rElbFlex = 1.75f;
                } else {
                    // HEY MACARENA! Hands on hips + sassy figure-8 wiggle + playful hop!
                    p.hipX = doubleSway * 0.24f * hype;
                    p.hipRoll = doubleSway * 0.36f * hype;
                    p.hipY = 0.14f * Math.max(0f, (pPhase - 0.92f) / 0.08f);
                    p.lShRoll = -0.52f; p.rShRoll = 0.52f; p.lShPitch = 0.05f; p.rShPitch = 0.05f;
                    p.lShTwist = 0.90f; p.rShTwist = -0.90f; p.lElbFlex = 1.45f; p.rElbFlex = 1.45f;
                }
                break;
            }

            case MOVE_CHICKEN_DANCE: {
                // Classic Chicken Dance: Beak snaps (0..0.25) -> Flapping Chicken Wings (0.25..0.55) -> Tail-Feather Wiggle (0.55..0.82) -> 4 Claps!
                float flap = (float) Math.sin(beat * pi * 4f);
                if (pPhase < 0.25f) {
                    p.lShRoll = -0.45f; p.rShRoll = 0.45f; p.lShPitch = -1.25f; p.rShPitch = -1.25f;
                    p.lElbFlex = 1.25f; p.rElbFlex = 1.25f;
                    p.lWristPitch = -0.25f + 0.65f * flap; p.rWristPitch = -0.25f + 0.65f * flap;
                } else if (pPhase < 0.55f) {
                    p.lShRoll = -0.82f - 0.48f * flap; p.rShRoll = 0.82f + 0.48f * flap;
                    p.lShPitch = -0.25f; p.rShPitch = -0.25f;
                    p.lShTwist = 1.05f; p.rShTwist = -1.05f; p.lElbFlex = 2.05f; p.rElbFlex = 2.05f;
                    p.headPitch = 0.14f * flap;
                } else if (pPhase < 0.82f) {
                    // Wiggly crouched tail-feather shimmy!
                    p.hipX = doubleSway * 0.24f * hype;
                    p.hipRoll = doubleSway * 0.35f * hype;
                    p.chestPitch = 0.28f;
                    p.lHipPitch = 0.46f; p.rHipPitch = 0.46f; p.lKneeBend = 0.92f; p.rKneeBend = 0.92f;
                    p.lShRoll = -0.58f; p.rShRoll = 0.58f; p.lShPitch = 0.35f; p.rShPitch = 0.35f; p.lElbFlex = 1.15f; p.rElbFlex = 1.15f;
                } else {
                    float clap = (float) Math.abs(Math.sin(beat * pi * 4f));
                    p.lShRoll = -0.28f * clap; p.rShRoll = 0.28f * clap;
                    p.lShPitch = -1.25f; p.rShPitch = -1.25f; p.lShTwist = 0.85f; p.rShTwist = -0.85f; p.lElbFlex = 1.35f; p.rElbFlex = 1.35f;
                }
                break;
            }

            case MOVE_ELECTRIC_SLIDE: {
                // Smooth Electric Slide: Grapevine Right -> Grapevine Left -> Step Back -> Funky Pivot Bounce!
                if (pPhase < 0.30f) {
                    float t = pPhase / 0.30f;
                    p.hipX = -0.18f + t * 0.46f;
                    p.hipRoll = 0.20f * sway; p.chestYaw = -0.28f;
                } else if (pPhase < 0.60f) {
                    float t = (pPhase - 0.30f) / 0.30f;
                    p.hipX = 0.28f - t * 0.52f;
                    p.hipRoll = -0.20f * sway; p.chestYaw = 0.28f;
                } else if (pPhase < 0.82f) {
                    p.hipZ = -0.16f * (float) Math.sin(((pPhase - 0.60f) / 0.22f) * pi);
                    p.chestPitch = 0.14f;
                } else {
                    p.spinY = 0.45f * (float) Math.sin(((pPhase - 0.82f) / 0.18f) * pi);
                    p.hipY = 0.08f * bounce;
                }
                p.lShRoll = -0.35f; p.rShRoll = 0.35f;
                p.lShPitch = -0.55f + 0.35f * sway; p.rShPitch = -0.55f - 0.35f * sway;
                p.lElbFlex = 1.25f; p.rElbFlex = 1.25f;
                break;
            }

            case MOVE_HARLEM_SHAKE: {
                // Viral Harlem Shake: Wild rapid alternating shoulder pops, chaotic chest shakes & rubbery floppy arms!
                float rapid = (float) Math.sin(beat * pi * 4.0f);
                float rapidCos = (float) Math.cos(beat * pi * 4.0f);
                p.hipX = sway * 0.20f * hype;
                p.hipRoll = rapid * 0.28f * hype;
                p.chestRoll = -rapid * 0.36f * hype;
                p.chestYaw = rapidCos * 0.48f * hype;
                p.chestPitch = 0.14f + 0.16f * Math.abs(rapid);
                p.headRoll = rapid * 0.34f; p.headYaw = -rapidCos * 0.32f;
                p.lShRoll = -0.75f - 0.55f * rapid; p.rShRoll = 0.75f - 0.55f * rapid;
                p.lShPitch = -1.15f + 0.85f * rapidCos; p.rShPitch = -1.15f - 0.85f * rapidCos;
                p.lElbFlex = 0.95f + 0.65f * rapid; p.rElbFlex = 0.95f - 0.65f * rapid;
                p.lWristPitch = -0.60f + 0.70f * rapid; p.rWristPitch = -0.60f - 0.70f * rapid;
                break;
            }

            case MOVE_FLOSS: {
                // Viral Floss: Rapid crisp side-to-side hip swings + counter-swinging straight arms front/back around the hips!
                float fl = (float) Math.sin(beat * pi * 2.0f);
                float fb = (float) Math.cos(beat * pi * 4.0f); // alternates arms front vs behind hips!
                p.hipX = fl * 0.28f * hype;
                p.hipRoll = fl * 0.38f * hype;
                p.chestRoll = -fl * 0.18f * hype;
                p.headRoll = fl * 0.14f;
                p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                p.lShRoll = -0.25f - fl * 0.55f;
                p.rShRoll =  0.25f - fl * 0.55f;
                p.lShPitch = -0.18f + 0.42f * fb;
                p.rShPitch = -0.18f - 0.42f * fb;
                p.lElbFlex = 0.10f; p.rElbFlex = 0.10f;
                break;
            }

            case MOVE_GANGNAM_STYLE: {
                // Exaggerated Comical Pretend Horse-Riding Gallop: bowlegged elastic trot, rhythmic side hops, crossed-wrist reins -> HUGE spinning cowboy lasso!
                float gall = (float) Math.abs(Math.sin(beat * pi * 2.0f));
                float hopDir = (float) Math.sin(beat * pi);
                p.hipY = 0.15f * gall;
                p.hipX = hopDir * 0.24f * hype;
                p.hipRoll = hopDir * 0.24f;
                p.chestPitch = 0.14f - 0.10f * gall;
                p.headPitch = -0.06f + 0.16f * gall;
                p.headYaw = -hopDir * 0.22f;
                // Wide comical bowlegged horse-straddle stance with alternating heel pops!
                p.lHipRoll = -0.44f; p.rHipRoll = 0.44f;
                p.lHipPitch = 0.40f + 0.36f * Math.max(0f, hopDir);
                p.rHipPitch = 0.40f + 0.36f * Math.max(0f, -hopDir);
                p.lKneeBend = p.lHipPitch * 1.88f; p.rKneeBend = p.rHipPitch * 1.88f;
                p.lFootLift = 0.65f * Math.max(0f, hopDir);
                p.rFootLift = 0.65f * Math.max(0f, -hopDir);
                if (pPhase < 0.50f) {
                    // Holding invisible horse reins crossed right in front of chest, bouncing sharply up & down!
                    p.lShRoll = -0.10f; p.rShRoll = 0.10f;
                    p.lShPitch = -1.05f - 0.28f * gall; p.rShPitch = -1.05f - 0.28f * gall;
                    p.lShTwist = 0.96f; p.rShTwist = -0.96f;
                    p.lElbFlex = 1.68f - 0.22f * gall; p.rElbFlex = 1.68f - 0.22f * gall;
                    p.lWristPitch = -0.35f + 0.45f * gall; p.rWristPitch = -0.35f + 0.45f * gall;
                } else {
                    // Huge comical fast swirling overhead cowboy lasso with right arm while left holds reins!
                    float lassoAng = beat * pi * 4.0f;
                    p.chestRoll = -0.16f;
                    p.lShRoll = -0.12f; p.lShPitch = -1.02f - 0.18f * gall; p.lShTwist = 0.92f; p.lElbFlex = 1.60f;
                    p.rShRoll = 0.55f + 0.42f * (float) Math.sin(lassoAng);
                    p.rShPitch = -2.55f + 0.34f * (float) Math.cos(lassoAng);
                    p.rShTwist = -0.25f;
                    p.rElbFlex = 0.45f + 0.20f * (float) Math.sin(lassoAng);
                    p.rWristPitch = -0.45f;
                    p.rWristRoll = lassoAng;
                }
                break;
            }

            case MOVE_YMCA: {
                // Classic Y-M-C-A! 4 crisp 2-beat letter poses with joyful disco bounce!
                int letter = Math.min(3, (int) (pPhase * 4f));
                p.hipY = 0.08f * bounce;
                p.hipRoll = sway * 0.16f;
                if (letter == 0) { // Y
                    p.lShRoll = -0.85f; p.rShRoll = 0.85f; p.lShPitch = -2.35f; p.rShPitch = -2.35f; p.lElbFlex = 0.10f; p.rElbFlex = 0.10f;
                } else if (letter == 1) { // M
                    p.lShRoll = -0.95f; p.rShRoll = 0.95f; p.lShPitch = -1.95f; p.rShPitch = -1.95f; p.lElbFlex = 2.05f; p.rElbFlex = 2.05f;
                } else if (letter == 2) { // C
                    p.chestRoll = 0.22f;
                    p.lShRoll = -0.35f; p.lShPitch = -2.25f; p.lElbFlex = 0.72f;
                    p.rShRoll = -0.45f; p.rShPitch = -0.95f; p.rElbFlex = 0.82f;
                } else { // A
                    p.lShRoll = -0.25f; p.rShRoll = 0.25f; p.lShPitch = -2.65f; p.rShPitch = -2.65f;
                    p.lShTwist = 0.65f; p.rShTwist = -0.65f; p.lElbFlex = 0.85f; p.rElbFlex = 0.85f;
                }
                break;
            }

            case MOVE_MOONWALK_GLIDE: {
                // Silky Side-Profile Moonwalk Back-Glide (0..0.72) -> Snappy 360 Spin & Dramatic Toe-Stand Freeze (0.72..1.0)!
                if (pPhase < 0.72f) {
                    float mt = pPhase / 0.72f;
                    float cyc = (float) Math.sin(mt * pi * 6.0f);
                    float stepPhase = (mt * 3.0f) % 1.0f;
                    // Turn 68 degrees sideways so the classic moonwalk silhouette & gliding feet pop to camera!
                    p.spinY = 1.18f;
                    // Smooth horizontal back-glide sweep across the stage!
                    p.hipX = 0.28f - mt * 0.56f;
                    p.hipY = 0.02f;
                    p.chestPitch = 0.18f;
                    // Iconic rhythmic chicken-neck / smooth head-bob glide + eyes glancing coolly at camera!
                    p.headPitch = -0.16f + 0.18f * (float) Math.sin(stepPhase * pi * 2.0f);
                    p.headYaw = -0.82f;
                    // Crisp alternating planted heel-pop vs straight sliding back-foot!
                    float lBent = Math.max(0f, cyc);
                    float rBent = Math.max(0f, -cyc);
                    p.lHipPitch = 0.42f * lBent - 0.34f * rBent;
                    p.rHipPitch = 0.42f * rBent - 0.34f * lBent;
                    p.lKneeBend = 0.92f * lBent + 0.06f;
                    p.rKneeBend = 0.92f * rBent + 0.06f;
                    p.lFootLift = 0.95f * lBent;
                    p.rFootLift = 0.95f * rBent;
                    // Right hand coolly tipping imaginary fedora hat; left arm swinging silky counter-tempo!
                    p.rShRoll = 0.38f; p.rShPitch = -2.10f; p.rShTwist = -0.65f; p.rElbFlex = 1.55f;
                    p.lShRoll = -0.34f; p.lShPitch = -0.58f * cyc; p.lElbFlex = 0.82f;
                    p.lWristPitch = -0.35f + 0.40f * cyc;
                } else if (pPhase < 0.88f) {
                    // Lightning-fast 360 spin out of the moonwalk!
                    float st = (pPhase - 0.72f) / 0.16f;
                    float ease = st * st * (3f - 2f * st);
                    p.spinY = 1.18f + ease * (pi * 2.0f - 1.18f);
                    p.hipX = -0.28f * (1f - ease);
                    p.lShRoll = -0.18f; p.rShRoll = 0.18f; p.lShPitch = -0.75f; p.rShPitch = -0.75f;
                    p.lElbFlex = 1.45f; p.rElbFlex = 1.45f;
                } else {
                    // Dramatic iconic Toe-Stand + Crotch-Grab / Hat-Tip Freeze!
                    p.spinY = 0f;
                    p.hipY = 0.10f;
                    p.hipRoll = 0.18f;
                    p.chestRoll = -0.14f;
                    p.headPitch = 0.18f;
                    p.lHipPitch = 0.10f; p.rHipPitch = 0.10f; p.lKneeBend = 0.12f; p.rKneeBend = 0.12f;
                    p.lFootLift = 0.95f; p.rFootLift = 0.95f;
                    p.rShRoll = 0.42f; p.rShPitch = -2.18f; p.rElbFlex = 1.50f;
                    p.lShRoll = -0.78f; p.lShPitch = -1.65f; p.lElbFlex = 0.15f;
                }
                break;
            }

            case MOVE_THE_WORM: {
                // Exaggerated Comical Full-Body Floor Worm!!
                //   0.00..0.14: Smooth dive down onto hands & stomach
                //   0.14..0.84: 4 HUGE elastic S-wave ripples (chest pops high -> belly waves -> hips & heels kick skyward!)
                //   0.84..1.00: Snappy push-up spring back to standing!
                if (pPhase < 0.14f) {
                    float t = pPhase / 0.14f;
                    float s = t * t * (3f - 2f * t);
                    p.spinY = 1.15f * s; // Angle ~66 deg sideways so the ENTIRE S-wave silhouette is crystal clear to camera!
                    p.hipPitch = 1.48f * s;
                    p.hipY = -0.74f * s;
                    p.chestPitch = -0.35f * s;
                    p.headPitch = -0.55f * s;
                    p.lShPitch = -1.55f * s; p.rShPitch = -1.55f * s;
                    p.lShRoll = -0.28f; p.rShRoll = 0.28f;
                    p.lElbFlex = 0.35f; p.rElbFlex = 0.35f;
                    p.lHipPitch = -0.15f * s; p.rHipPitch = -0.15f * s;
                    p.lKneeBend = 0.25f * s; p.rKneeBend = 0.25f * s;
                } else if (pPhase < 0.84f) {
                    float wt = (pPhase - 0.14f) / 0.70f;
                    float wAng = wt * pi * 8.0f; // 4 big juicy rhythmic worm ripples!
                    float chestWave = (float) Math.sin(wAng);
                    float hipWave   = (float) Math.sin(wAng - 1.35f);
                    float legWave   = (float) Math.sin(wAng - 2.45f);
                    // Side-3/4 angle so the camera sees the full comical worm wave!
                    p.spinY = 1.15f;
                    p.hipX = (wt - 0.5f) * 0.26f;
                    p.hipPitch = 1.48f - 0.24f * chestWave + 0.18f * hipWave;
                    p.hipY = -0.74f + 0.24f * Math.max(0f, hipWave) + 0.06f * Math.max(0f, chestWave);
                    // Huge exaggerated arched cobra chest pop alternating with high hip-kick!
                    p.chestPitch = -0.58f - 0.42f * chestWave;
                    p.headPitch = -0.68f - 0.28f * chestWave;
                    p.headYaw = -0.55f; // Cheeky look toward camera while worming!
                    // Arms press vigorously off the floor on each chest wave!
                    float push = Math.max(0f, chestWave);
                    p.lShRoll = -0.32f; p.rShRoll = 0.32f;
                    p.lShPitch = -1.35f - 0.48f * push;
                    p.rShPitch = -1.35f - 0.48f * push;
                    p.lElbFlex = 1.05f - 0.78f * push;
                    p.rElbFlex = 1.05f - 0.78f * push;
                    p.lWristPitch = -0.85f; p.rWristPitch = -0.85f;
                    // Trailing heels whip joyfully up behind the wave!
                    float legKick = Math.max(0f, legWave);
                    p.lHipPitch = -0.38f * legKick - 0.10f;
                    p.rHipPitch = -0.38f * legKick - 0.10f;
                    p.lKneeBend = 0.25f + 1.25f * legKick;
                    p.rKneeBend = 0.25f + 1.25f * legKick;
                    p.lFootLift = 0.65f * legKick; p.rFootLift = 0.65f * legKick;
                } else {
                    float t = (pPhase - 0.84f) / 0.16f;
                    float s = 1f - t * t * (3f - 2f * t);
                    p.spinY = 1.15f * s;
                    p.hipPitch = 1.48f * s;
                    p.hipY = -0.74f * s + 0.14f * (float) Math.sin(t * pi);
                    p.chestPitch = -0.30f * s;
                    p.lShPitch = -1.45f * s; p.rShPitch = -1.45f * s;
                    p.lElbFlex = 0.45f; p.rElbFlex = 0.45f;
                }
                break;
            }

            case MOVE_THE_ROBOT: {
                // Classic Mechanical Servo-Tick Robot Dance: crisp quantized 90-degree arm ticks, isolated head/chest snaps & comical power-down reboot!
                // Zero out organic fluid sway so every joint locks with authentic mechanical stillness between ticks!
                p.reset();
                float tickRaw = beat * 2.0f;
                int tickIdx = Math.abs((int) Math.floor(tickRaw));
                float tf = tickRaw - (float) Math.floor(tickRaw); // 0..1 within half-beat tick
                // Sharp 22% servo-snap + subtle 10% mechanical stop-rebound + dead-still robotic freeze!
                float snap = Math.min(1f, tf / 0.22f);
                float servo = snap * snap * (3f - 2f * snap);
                float tickBounce = (tf < 0.34f) ? (float) Math.sin((tf / 0.34f) * pi) * 0.06f : 0f;
                float dir = ((tickIdx & 1) == 0) ? 1f : -1f;

                if (pPhase < 0.30f) {
                    // 1. Classic 90-degree alternating mechanical piston arms + crisp left/center/right head ticks!
                    int hStep = tickIdx % 4;
                    p.headYaw = (hStep == 0) ? -0.52f : ((hStep == 2) ? 0.52f : 0f);
                    p.headRoll = (hStep == 1 || hStep == 3) ? (0.14f * dir) : 0f;
                    p.chestYaw = 0.22f * dir * servo;
                    p.lShRoll = -0.32f; p.rShRoll = 0.32f;
                    p.lShPitch = (dir > 0f) ? (-1.57f - tickBounce) : (-0.35f + tickBounce);
                    p.rShPitch = (dir > 0f) ? (-0.35f + tickBounce) : (-1.57f - tickBounce);
                    p.lElbFlex = 1.57f; p.rElbFlex = 1.57f;
                    p.lWristPitch = -0.55f * dir; p.rWristPitch = 0.55f * dir;
                    p.lHipPitch = 0.10f; p.rHipPitch = 0.10f; p.lKneeBend = 0.16f; p.rKneeBend = 0.16f;
                } else if (pPhase < 0.58f) {
                    // 2. Isolated Robotic Torso Torque-Lock + Horizontal 90-degree Robot Arm Box!
                    int step4 = tickIdx % 4;
                    p.hipX = (step4 < 2 ? -0.14f : 0.14f) * servo;
                    p.chestRoll = 0.24f * dir;
                    p.chestYaw = -0.44f * dir;
                    p.headYaw = 0.44f * dir; // Head counter-locks dead straight like a gyro-stabilized robot!
                    p.lShRoll = -1.32f; p.rShRoll = 1.32f;
                    p.lShPitch = (step4 % 2 == 0) ? -1.45f : -0.10f;
                    p.rShPitch = (step4 % 2 == 0) ? -0.10f : -1.45f;
                    p.lElbFlex = 1.57f; p.rElbFlex = 1.57f;
                    p.lWristRoll = 0.85f * dir; p.rWristRoll = -0.85f * dir;
                    p.lHipRoll = -0.20f; p.rHipRoll = 0.20f;
                    p.lKneeBend = 0.22f; p.rKneeBend = 0.22f;
                } else if (pPhase < 0.82f) {
                    // 3. Stiff Mechanical Stomp-March with high 90-degree robotic knee lifts & piston arms!
                    boolean leftUp = ((tickIdx & 1) == 0);
                    p.hipY = 0.04f * tickBounce;
                    p.chestPitch = 0.08f;
                    p.headPitch = -0.12f * dir;
                    p.lHipPitch = leftUp ? (0.82f * servo + 0.10f) : 0.08f;
                    p.rHipPitch = leftUp ? 0.08f : (0.82f * servo + 0.10f);
                    p.lKneeBend = leftUp ? 1.52f : 0.10f;
                    p.rKneeBend = leftUp ? 0.10f : 1.52f;
                    p.lShRoll = -0.22f; p.rShRoll = 0.22f;
                    p.lShPitch = leftUp ? -0.25f : -1.55f;
                    p.rShPitch = leftUp ? -1.55f : -0.25f;
                    p.lElbFlex = 1.57f; p.rElbFlex = 1.57f;
                } else {
                    // 4. Comical Short-Circuit Power-Down Droop (0.82..0.92) -> Instant Crisp Reboot Snap (0.92..1.00)!
                    if (pPhase < 0.92f) {
                        float dtDown = (pPhase - 0.82f) / 0.10f;
                        p.chestPitch = 0.42f * dtDown;
                        p.headPitch = 0.55f * dtDown;
                        p.headRoll = 0.36f * dtDown;
                        p.lShRoll = -0.20f; p.rShRoll = 0.20f;
                        p.lShPitch = -0.25f; p.rShPitch = -0.25f;
                        p.lElbFlex = 0.45f; p.rElbFlex = 0.45f;
                        p.lHipPitch = 0.28f * dtDown; p.rHipPitch = 0.28f * dtDown;
                        p.lKneeBend = 0.56f * dtDown; p.rKneeBend = 0.56f * dtDown;
                    } else {
                        // Instant crisp powered-up robot salute!
                        p.chestPitch = -0.04f;
                        p.headPitch = 0f; p.headRoll = 0f;
                        p.lShRoll = -1.45f; p.rShRoll = 1.45f;
                        p.lShPitch = -1.57f; p.rShPitch = -1.57f;
                        p.lElbFlex = 1.57f; p.rElbFlex = 1.57f;
                    }
                }
                break;
            }

            case MOVE_BREAKDANCE_HEADSPIN: {
                // Rare Showstopper Breakdance Move: Upside-Down 1080-Degree HEADSPIN with Dynamic V-Leg Flares & Kip-Up!!
                if (pPhase < 0.14f) {
                    // Explosive cartwheel dive into inverted headstand!
                    float t = pPhase / 0.14f;
                    float s = t * t * (3f - 2f * t);
                    p.hipPitch = 3.12f * s;
                    p.hipY = -0.07f * s + 0.12f * (float) Math.sin(t * pi);
                    p.lShRoll = -0.65f * s; p.rShRoll = 0.65f * s;
                    p.lShPitch = -2.45f * s; p.rShPitch = -2.45f * s;
                    p.lElbFlex = 0.30f; p.rElbFlex = 0.30f;
                    p.lHipRoll = -0.55f * s; p.rHipRoll = 0.55f * s;
                } else if (pPhase < 0.84f) {
                    // FULL INVERTED HIGH-SPEED HEADSPIN! Crown sits cleanly on stage floor (hipY=-0.07m)!
                    float st = (pPhase - 0.14f) / 0.70f;
                    float flareOsc = (float) Math.sin(st * pi * 4.0f);
                    p.hipPitch = 3.12f;
                    p.hipY = -0.07f;
                    p.spinY = st * pi * 6.0f; // 3 full blazing 360° rotations!
                    p.chestPitch = 0.06f;
                    p.headPitch = 0f;
                    // Alternating wide helicopter V-split -> stylish tucked B-Boy knee-cross -> wide split!
                    float wide = 0.50f + 0.50f * flareOsc;
                    p.lHipRoll = -0.22f - 0.68f * wide;
                    p.rHipRoll =  0.22f + 0.68f * wide;
                    p.lHipPitch = 0.25f * (1f - wide);
                    p.rHipPitch = 0.45f * (1f - wide);
                    p.lKneeBend = 0.15f + 1.15f * (1f - wide);
                    p.rKneeBend = 0.25f + 0.85f * (1f - wide);
                    p.lFootLift = 0.75f; p.rFootLift = 0.75f;
                    // Arms pumping to boost spin then folding coolly or flaring wide!
                    p.lShRoll = -0.95f * wide - 0.30f;
                    p.rShRoll =  0.95f * wide + 0.30f;
                    p.lShPitch = -1.65f + 0.55f * wide;
                    p.rShPitch = -1.65f + 0.55f * wide;
                    p.lElbFlex = 0.85f - 0.50f * wide;
                    p.rElbFlex = 0.85f - 0.50f * wide;
                } else {
                    // Snappy B-Boy kip-up back onto feet with arms thrown wide!
                    float t = (pPhase - 0.84f) / 0.16f;
                    float s = 1f - t * t * (3f - 2f * t);
                    p.hipPitch = 3.12f * s;
                    p.hipY = -0.07f * s + 0.22f * (float) Math.sin(t * pi);
                    p.lShRoll = -0.92f; p.rShRoll = 0.92f;
                    p.lShPitch = -1.75f; p.rShPitch = -1.75f;
                    p.lElbFlex = 0.20f; p.rElbFlex = 0.20f;
                }
                break;
            }

            case MOVE_BREAKDANCE_WINDMILL: {
                // Rare Showstopper Breakdance Move: Rapid Scissoring Floor WINDMILL!!
                if (pPhase < 0.14f) {
                    float t = pPhase / 0.14f;
                    float s = t * t * (3f - 2f * t);
                    p.hipPitch = -1.72f * s;
                    p.hipY = -0.62f * s;
                    p.lHipRoll = -0.65f * s; p.rHipRoll = 0.65f * s;
                } else if (pPhase < 0.84f) {
                    float st = (pPhase - 0.14f) / 0.70f;
                    float whip = st * pi * 6.0f;
                    // Spinning on upper shoulders/back with continuous body roll & giant whipping V-legs!
                    p.hipPitch = -1.72f + 0.30f * (float) Math.sin(whip);
                    p.hipRoll  = 0.55f * (float) Math.cos(whip);
                    p.hipY = -0.62f + 0.10f * (float) Math.abs(Math.sin(whip));
                    p.spinY = whip;
                    p.chestPitch = 0.35f;
                    p.headPitch = 0.45f;
                    // Huge wide straight scissoring V-legs whipping through the air!
                    p.lHipRoll = -0.82f; p.rHipRoll = 0.82f;
                    p.lHipPitch = 0.45f + 0.42f * (float) Math.sin(whip);
                    p.rHipPitch = 0.45f - 0.42f * (float) Math.sin(whip);
                    p.lKneeBend = 0.14f; p.rKneeBend = 0.14f;
                    p.lFootLift = 0.85f; p.rFootLift = 0.85f;
                    // Arms tucked/stabbing rapidly like an authentic windmill!
                    p.lShRoll = -0.55f; p.rShRoll = 0.55f;
                    p.lShPitch = -1.25f + 0.45f * (float) Math.cos(whip);
                    p.rShPitch = -1.25f - 0.45f * (float) Math.cos(whip);
                    p.lElbFlex = 1.25f; p.rElbFlex = 1.25f;
                } else {
                    float t = (pPhase - 0.84f) / 0.16f;
                    float s = 1f - t * t * (3f - 2f * t);
                    p.hipPitch = -1.72f * s;
                    p.hipY = -0.62f * s + 0.24f * (float) Math.sin(t * pi);
                    p.lShRoll = -0.85f; p.rShRoll = 0.85f; p.lShPitch = -1.85f; p.rShPitch = -1.85f;
                }
                break;
            }

            case MOVE_BREAKDANCE_HANDSTAND: {
                // Rare Showstopper Breakdance Move: Explosive Inverted AIR-FREEZE HANDSTAND with Rhythmic Mid-Air Splits!!
                if (pPhase < 0.16f) {
                    float t = pPhase / 0.16f;
                    float s = t * t * (3f - 2f * t);
                    p.hipPitch = 3.06f * s;
                    p.hipY = 0.12f * s;
                    p.lShPitch = -2.96f * s; p.rShPitch = -2.96f * s;
                    p.lShRoll = -0.18f; p.rShRoll = 0.18f;
                    p.lElbFlex = 0.08f; p.rElbFlex = 0.08f;
                } else if (pPhase < 0.84f) {
                    float st = (pPhase - 0.16f) / 0.68f;
                    float beatPop = (float) Math.sin(beat * pi * 2.0f);
                    // Balanced inverted on hands (palms planted overhead on stage floor!) with rhythmic hops & stylish splits!
                    p.hipPitch = 3.06f;
                    p.hipY = 0.12f + 0.07f * Math.max(0f, beatPop);
                    p.hipRoll = 0.18f * (float) Math.sin(st * pi * 2.0f);
                    p.spinY = 0.45f * (float) Math.sin(st * pi * 2.0f);
                    p.headPitch = -0.35f;
                    // Palms firmly planted downward on the club floor!
                    p.lShRoll = -0.20f; p.rShRoll = 0.20f;
                    p.lShPitch = -2.96f; p.rShPitch = -2.96f;
                    p.lElbFlex = 0.06f; p.rElbFlex = 0.06f;
                    p.lWristPitch = -1.15f; p.rWristPitch = -1.15f;
                    // Alternating Air-Freeze leg poses: wide straddle split -> stylish B-Boy stag tuck -> scissors!
                    if (st < 0.35f) {
                        p.lHipRoll = -0.88f; p.rHipRoll = 0.88f;
                        p.lHipPitch = 0.10f; p.rHipPitch = 0.10f;
                        p.lKneeBend = 0.10f; p.rKneeBend = 0.10f;
                    } else if (st < 0.68f) {
                        // Iconic B-Boy hollowback / stag freeze!
                        p.lHipRoll = -0.58f; p.rHipRoll = 0.32f;
                        p.lHipPitch = 0.65f; p.rHipPitch = -0.35f;
                        p.lKneeBend = 1.45f; p.rKneeBend = 0.25f;
                    } else {
                        // Rhythmic mid-air scissor kicks!
                        p.lHipRoll = -0.35f; p.rHipRoll = 0.35f;
                        p.lHipPitch = 0.72f * beatPop; p.rHipPitch = -0.72f * beatPop;
                        p.lKneeBend = 0.20f; p.rKneeBend = 0.20f;
                    }
                    p.lFootLift = 0.85f; p.rFootLift = 0.85f;
                } else {
                    float t = (pPhase - 0.84f) / 0.16f;
                    float s = 1f - t * t * (3f - 2f * t);
                    p.hipPitch = 3.06f * s;
                    p.hipY = 0.12f * s + 0.12f * (float) Math.sin(t * pi);
                    p.lShPitch = -2.96f * s; p.rShPitch = -2.96f * s;
                    p.lElbFlex = 0.15f; p.rElbFlex = 0.15f;
                }
                break;
            }

            case MOVE_DAB_WHIP_NAENAE: {
                // Viral Whip Lunge (0..0.35) -> Nae-Nae Overhead Wave (0.35..0.68) -> Crisp Double Dab Snap (0.68..1.0)!
                if (pPhase < 0.35f) {
                    p.hipX = 0.16f; p.chestPitch = 0.22f; p.chestYaw = -0.45f;
                    p.lHipPitch = 0.42f; p.rHipPitch = 0.42f; p.lKneeBend = 0.85f; p.rKneeBend = 0.85f;
                    p.rShRoll = 0.35f; p.rShPitch = -1.45f; p.rElbFlex = 0.22f;
                    p.lShRoll = -0.55f; p.lShPitch = -0.35f; p.lElbFlex = 1.45f;
                } else if (pPhase < 0.68f) {
                    p.hipX = sway * 0.20f; p.hipRoll = sway * 0.28f;
                    p.rShRoll = 0.45f + 0.35f * doubleSway; p.rShPitch = -2.35f; p.rElbFlex = 0.55f;
                    p.lShRoll = -0.45f; p.lShPitch = 0.05f; p.lElbFlex = 1.25f;
                } else {
                    float dir = (pPhase < 0.84f) ? 1f : -1f;
                    p.chestPitch = 0.18f; p.chestRoll = -dir * 0.22f;
                    p.headPitch = 0.38f; p.headYaw = dir * 0.55f;
                    if (dir > 0f) {
                        p.lShRoll = -1.15f; p.lShPitch = -1.95f; p.lElbFlex = 0.08f;
                        p.rShRoll =  0.25f; p.rShPitch = -1.55f; p.rShTwist = -1.05f; p.rElbFlex = 1.85f;
                    } else {
                        p.rShRoll =  1.15f; p.rShPitch = -1.95f; p.rElbFlex = 0.08f;
                        p.lShRoll = -0.25f; p.lShPitch = -1.55f; p.lShTwist =  1.05f; p.lElbFlex = 1.85f;
                    }
                }
                break;
            }

            case MOVE_SPOTTED_PIROUETTE:
            default:
            {
                // AUTHENTIC 8-BEAT MUSICAL TURN SEQUENCE:
                //   Beats 0..2 (pPhase 0.00..0.25): Groove into deep preparation plié + wind-up opposite spin!
                //   Beats 2..5 (pPhase 0.25..0.68): Rhythmic 360° PASSÉ PIROUETTE with REAL HEAD SPOTTING WHIP!
                //   Beats 5..8 (pPhase 0.68..1.00): Cushioned landing plié -> flourishing open pop pose -> groove!
                if (pPhase < 0.25f) {
                    // 1. Preparation plié & shoulder wind-up
                    float t = pPhase / 0.25f;
                    float s = t * t * (3f - 2f * t);
                    p.hipX = -0.06f * s;
                    p.hipYaw = -0.34f * s;
                    p.chestYaw = -0.44f * s;
                    p.chestPitch = 0.10f * s;
                    p.headYaw = 0.38f * s; // Eyes locked onto camera!
                    p.lHipPitch = 0.26f * s + 0.08f;
                    p.rHipPitch = 0.30f * s + 0.08f;
                    p.lKneeBend = 0.54f * s + 0.12f;
                    p.rKneeBend = 0.62f * s + 0.12f;
                    // Prep arms: right arm opens slightly forward-side, left gathers in front
                    p.lShRoll = -0.26f; p.lShPitch = -0.55f * s; p.lShTwist =  0.75f; p.lElbFlex = 1.25f;
                    p.rShRoll =  0.46f; p.rShPitch = -0.42f * s; p.rShTwist = -0.35f; p.rElbFlex = 0.72f;
                } else if (pPhase < 0.68f) {
                    // 2. Rhythmic 360° Passé Pirouette!
                    float spT = (pPhase - 0.25f) / 0.43f;
                    // Snappy dancer acceleration out of prep, crisp finish into landing
                    float ease = spT * spT * (3f - 2f * spT);
                    float turnAngle = ease * (float) (Math.PI * 2.0);
                    p.spinY = turnAngle;

                    // Supporting LEFT leg tall & lifted on relevé; RIGHT leg tucked in classic jazz PASSÉ!
                    float passeAmt = (float) Math.sin(spT * Math.PI);
                    p.hipX = 0f;
                    p.hipY = 0.055f * passeAmt; // Relevé rise!
                    p.hipRoll = -0.06f * passeAmt;
                    p.hipYaw = 0f;
                    p.chestRoll = 0.04f * passeAmt;
                    p.chestPitch = 0.02f;
                    p.chestYaw = 0f;

                    p.lHipRoll = -0.04f; p.lHipPitch = 0.04f; p.lKneeBend = 0.08f;
                    p.rHipRoll =  0.34f * passeAmt + 0.08f;
                    p.rHipPitch = 0.72f * passeAmt + 0.08f;
                    p.rKneeBend = 1.48f * passeAmt + 0.12f;
                    p.rFootLift = 0.55f * passeAmt;

                    // REAL HEAD SPOTTING: eyes stay locked forward, then whip smoothly across the back!
                    if (spT < 0.34f) {
                        p.headYaw = -Math.min(0.95f, turnAngle);
                    } else if (spT < 0.62f) {
                        float whip = (spT - 0.34f) / 0.28f;
                        float ws = whip * whip * (3f - 2f * whip);
                        p.headYaw = -0.95f + ws * 1.90f;
                    } else {
                        float rem = (float) (Math.PI * 2.0) - turnAngle;
                        p.headYaw = Math.min(0.95f, rem);
                    }

                    // Arms gathered gracefully in first-position curve in front of chest (compact & rhythmic!)
                    p.lShRoll = -0.22f; p.rShRoll =  0.22f;
                    p.lShPitch = -0.64f; p.rShPitch = -0.64f;
                    p.lShTwist =  0.94f; p.rShTwist = -0.94f;
                    p.lElbFlex =  1.52f; p.rElbFlex =  1.52f;
                    p.lWristPitch = -0.25f; p.rWristPitch = -0.25f;
                } else {
                    // 3. Cushioned landing plié -> flourish pose right on the beat!
                    float lt = (pPhase - 0.68f) / 0.32f;
                    float absorb = (float) Math.sin(Math.min(1f, lt * 1.6f) * Math.PI);
                    p.spinY = 0f;
                    p.hipX = 0.11f * (1f - absorb * 0.4f);
                    p.hipRoll = 0.20f * (1f - absorb * 0.4f);
                    p.chestRoll = -0.16f;
                    p.headRoll = 0.14f;
                    p.headYaw = -0.12f;
                    p.lHipPitch = 0.12f + 0.24f * absorb;
                    p.rHipPitch = 0.12f + 0.22f * absorb;
                    p.lKneeBend = p.lHipPitch * 1.80f + 0.06f;
                    p.rKneeBend = p.rHipPitch * 1.80f + 0.06f;
                    // Graceful landing release: left hand to hip, right arm opens playfully!
                    p.lShRoll = -0.35f; p.lShPitch = 0.05f; p.lShTwist = 0.88f; p.lElbFlex = 1.12f;
                    p.rShRoll =  0.32f; p.rShPitch = -1.15f + 0.20f * absorb; p.rShTwist = -0.40f; p.rElbFlex = 0.92f;
                    p.rWristPitch = -0.30f;
                }
                break;
            }
        }
    }

    /** Evaluates one of 6 dramatic Showstopper Special Moves during Song-Peak Camera Fly-Bys! */
    private static void evalSpecialMove(int specialId, float u, float beat, float hype, Pose p) {
        p.reset();
        float pi = (float) Math.PI;
        float arc = (float) Math.sin(u * pi);
        float fastWave = (float) Math.sin(beat * pi * 2f);
        float wristFlu = (float) Math.sin((beat - 0.14f) * pi * 2f);

        switch (specialId) {
            case SPECIAL_STAR_LEAP: {
                // Explosive joyous mid-air Cosmic Star Leap -> graceful cushioned hero landing!
                float jumpEnv = (u > 0.18f && u < 0.78f) ? (float) Math.sin(((u - 0.18f) / 0.60f) * pi) : 0f;
                float prep = (u <= 0.18f) ? (u / 0.18f) : (u >= 0.78f ? (1f - (u - 0.78f) / 0.22f) : 0f);
                p.hipY = 0.36f * jumpEnv;
                p.hipRoll = 0.18f * (float) Math.sin(u * pi * 2f);
                p.chestPitch = -0.14f * jumpEnv + 0.22f * prep;
                p.headPitch = -0.18f * jumpEnv;
                p.headRoll = 0.22f * jumpEnv;
                // Wide soaring star legs & tucked springy prep!
                p.lHipRoll = -0.55f * jumpEnv - 0.12f;
                p.rHipRoll =  0.55f * jumpEnv + 0.12f;
                p.lHipPitch = 0.25f * jumpEnv + 0.45f * prep;
                p.rHipPitch = 0.25f * jumpEnv + 0.45f * prep;
                p.lKneeBend = 0.45f * jumpEnv + 0.88f * prep;
                p.rKneeBend = 0.45f * jumpEnv + 0.88f * prep;
                p.lFootLift = 0.75f * jumpEnv;
                p.rFootLift = 0.75f * jumpEnv;
                // Soaring cosmic arms wide overhead with fluttering wrists!
                p.lShRoll = -0.95f * jumpEnv - 0.25f;
                p.rShRoll =  0.95f * jumpEnv + 0.25f;
                p.lShPitch = -2.45f * jumpEnv - 0.20f;
                p.rShPitch = -2.45f * jumpEnv - 0.20f;
                p.lElbFlex = 0.18f * jumpEnv + 1.10f * prep;
                p.rElbFlex = 0.18f * jumpEnv + 1.10f * prep;
                p.lWristPitch = -0.45f + 0.55f * wristFlu;
                p.rWristPitch = -0.45f - 0.55f * wristFlu;
                break;
            }
            case SPECIAL_COSMIC_TWIRL: {
                // Graceful continuous sweeping ballet-pop twirl with floating ribbons arms!
                float ease = u * u * (3f - 2f * u);
                p.spinY = ease * pi * 2f;
                p.hipY = 0.08f * arc;
                p.chestRoll = 0.22f * arc;
                p.headRoll = -0.22f * arc;
                p.lHipPitch = 0.12f; p.lKneeBend = 0.18f;
                p.rHipRoll = 0.42f * arc + 0.10f;
                p.rHipPitch = 0.82f * arc + 0.10f;
                p.rKneeBend = 1.55f * arc + 0.14f;
                p.rFootLift = 0.75f * arc;
                p.lShRoll = -0.95f; p.rShRoll = 0.95f;
                p.lShPitch = -1.95f + 0.35f * fastWave;
                p.rShPitch = -1.95f - 0.35f * fastWave;
                p.lElbFlex = 0.48f; p.rElbFlex = 0.48f;
                p.lWristPitch = -0.65f + 0.48f * wristFlu;
                p.rWristPitch = -0.65f - 0.48f * wristFlu;
                break;
            }
            case SPECIAL_HIGH_KICK_WAVE: {
                // Showstopping alternating high front leg kicks + sweeping contralateral arm flair!
                float kL = Math.max(0f, (float) Math.sin(u * pi * 2f));
                float kR = Math.max(0f, -(float) Math.sin(u * pi * 2f));
                p.hipX = (kR - kL) * 0.16f;
                p.hipRoll = (kR - kL) * 0.26f;
                p.chestRoll = (kL - kR) * 0.24f;
                p.chestPitch = -0.14f * (kL + kR);
                p.headRoll = (kR - kL) * 0.22f;
                p.lHipPitch = 1.18f * kL + 0.12f;
                p.rHipPitch = 1.18f * kR + 0.12f;
                p.lKneeBend = 0.22f * kL + 0.28f * kR + 0.10f;
                p.rKneeBend = 0.22f * kR + 0.28f * kL + 0.10f;
                p.lFootLift = 0.82f * kL;
                p.rFootLift = 0.82f * kR;
                p.lShRoll = -0.85f * kR - 0.30f;
                p.rShRoll =  0.85f * kL + 0.30f;
                p.lShPitch = -2.25f * kR - 0.40f * kL;
                p.rShPitch = -2.25f * kL - 0.40f * kR;
                p.lElbFlex = 0.28f; p.rElbFlex = 0.28f;
                p.lWristPitch = -0.58f + 0.45f * wristFlu;
                p.rWristPitch = -0.58f - 0.45f * wristFlu;
                break;
            }
            case SPECIAL_VOGUE_POSE_DROP: {
                // Fierce Cel-Comic / Runway Vogue face-framing hand snaps + deep stylish hip drop!
                float poseIdx = (u < 0.33f) ? 0f : (u < 0.66f ? 1f : 2f);
                float dir = (poseIdx == 0f) ? 1f : (poseIdx == 1f ? -1f : 0f);
                p.hipX = dir * 0.22f;
                p.hipRoll = dir * 0.36f;
                p.chestRoll = -dir * 0.28f;
                p.headRoll = dir * 0.26f;
                p.headYaw = -dir * 0.28f;
                float dipDrop = (poseIdx == 2f) ? 1f : 0.35f;
                p.lHipPitch = 0.28f + 0.32f * dipDrop;
                p.rHipPitch = 0.22f + 0.32f * dipDrop;
                p.lKneeBend = p.lHipPitch * 1.90f;
                p.rKneeBend = p.rHipPitch * 1.90f;
                p.lShRoll = 0.25f * dir - 0.45f;
                p.rShRoll = 0.25f * dir + 0.45f;
                p.lShPitch = (poseIdx == 1f) ? -2.15f : -1.55f;
                p.rShPitch = (poseIdx == 0f) ? -2.15f : -1.55f;
                p.lShTwist = 0.72f; p.rShTwist = -0.72f;
                p.lElbFlex = 1.65f; p.rElbFlex = 1.65f;
                p.lWristPitch = -0.68f + 0.35f * wristFlu;
                p.rWristPitch = -0.68f - 0.35f * wristFlu;
                break;
            }
            case SPECIAL_DOUBLE_PIROUETTE: {
                // Dazzling rhythmic 720-degree double pirouette with crisp head spotting & triumph finish!
                if (u < 0.78f) {
                    float spT = u / 0.78f;
                    float ease = spT * spT * (3f - 2f * spT);
                    p.spinY = ease * pi * 4f;
                    float pAmt = (float) Math.sin(spT * pi);
                    p.hipY = 0.08f * pAmt;
                    p.rHipRoll = 0.38f * pAmt; p.rHipPitch = 0.78f * pAmt; p.rKneeBend = 1.54f * pAmt;
                    p.rFootLift = 0.65f * pAmt;
                    p.lShRoll = -0.18f; p.rShRoll = 0.18f;
                    p.lShPitch = -2.35f * pAmt - 0.45f; p.rShPitch = -2.35f * pAmt - 0.45f;
                    p.lShTwist = 0.75f; p.rShTwist = -0.75f;
                    p.lElbFlex = 1.15f; p.rElbFlex = 1.15f;
                } else {
                    // Triumphant open star flourish!
                    p.hipX = 0.14f; p.hipRoll = 0.22f; p.chestRoll = -0.18f; p.headRoll = 0.18f;
                    p.lShRoll = -0.88f; p.rShRoll = 0.88f;
                    p.lShPitch = -2.20f; p.rShPitch = -2.20f;
                    p.lElbFlex = 0.20f; p.rElbFlex = 0.20f;
                }
                p.lWristPitch = -0.40f + 0.45f * wristFlu;
                p.rWristPitch = -0.40f - 0.45f * wristFlu;
                break;
            }
            case SPECIAL_KITTEN_TWIRL: {
                // Bubs' Signature Move: Scoop up a 3D kitten, joyous 720-degree waltz twirl, & proud Heroic Kitty Lift!
                float bounce = (float) Math.abs(Math.sin(beat * pi));
                if (u < 0.20f) {
                    // Scoop & cradle the kitty forward
                    float t = u / 0.20f;
                    p.chestPitch = 0.20f * (1f - t);
                    p.headPitch = 0.14f * (1f - t) - 0.10f * t;
                    p.lHipPitch = 0.28f * (1f - t) + 0.10f;
                    p.rHipPitch = 0.28f * (1f - t) + 0.10f;
                    p.lKneeBend = p.lHipPitch * 1.85f;
                    p.rKneeBend = p.rHipPitch * 1.85f;
                    p.lShRoll = -0.14f; p.rShRoll = 0.14f;
                    p.lShPitch = -0.75f - 0.55f * t;
                    p.rShPitch = -0.75f - 0.55f * t;
                    p.lShTwist = 0.45f; p.rShTwist = -0.45f;
                    p.lElbFlex = 0.92f; p.rElbFlex = 0.92f;
                } else if (u < 0.78f) {
                    // Joyous 720-degree kitty-holding waltz twirl!
                    float spT = (u - 0.20f) / 0.58f;
                    float ease = spT * spT * (3f - 2f * spT);
                    p.spinY = ease * pi * 4f;
                    p.hipY = 0.08f * bounce;
                    p.hipRoll = 0.16f * (float) Math.sin(spT * pi * 4f);
                    p.chestPitch = -0.10f;
                    p.headRoll = 0.22f * (float) Math.sin(spT * pi * 2f);
                    p.headPitch = -0.14f;
                    // Playful bouncy waltz step legs
                    p.lHipPitch = 0.18f + 0.24f * bounce;
                    p.rHipPitch = 0.18f + 0.24f * (1f - bounce);
                    p.lKneeBend = 0.34f + 0.40f * bounce;
                    p.rKneeBend = 0.34f + 0.40f * (1f - bounce);
                    p.lFootLift = 0.35f * bounce;
                    p.rFootLift = 0.35f * (1f - bounce);
                    // Both hands outstretched forward cradling & lifting the kitten cleanly!
                    p.lShRoll = -0.10f; p.rShRoll = 0.10f;
                    p.lShPitch = -1.48f - 0.18f * bounce;
                    p.rShPitch = -1.48f - 0.18f * bounce;
                    p.lShTwist = 0.50f; p.rShTwist = -0.50f;
                    p.lElbFlex = 0.78f; p.rElbFlex = 0.78f;
                    p.lWristPitch = -0.35f; p.rWristPitch = -0.35f;
                } else {
                    // Triumphant Triumphant overhead Heroic Kitty Lift!!
                    float lf = (u - 0.78f) / 0.22f;
                    float lift = (float) Math.sin(Math.min(1f, lf * 1.35f) * pi * 0.5f);
                    p.hipY = 0.06f * bounce;
                    p.chestPitch = -0.16f * lift;
                    p.headPitch = -0.26f * lift;
                    p.headRoll = 0.14f * (float) Math.sin(beat * pi);
                    p.lHipRoll = -0.16f; p.rHipRoll = 0.16f;
                    p.lHipPitch = 0.12f; p.rHipPitch = 0.12f;
                    p.lKneeBend = 0.22f; p.rKneeBend = 0.22f;
                    p.lShRoll = -0.08f; p.rShRoll = 0.08f;
                    p.lShPitch = -1.55f - 0.38f * lift;
                    p.rShPitch = -1.55f - 0.38f * lift;
                    p.lShTwist = 0.42f; p.rShTwist = -0.42f;
                    p.lElbFlex = 0.56f - 0.14f * lift;
                    p.rElbFlex = 0.56f - 0.14f * lift;
                    p.lWristPitch = -0.30f; p.rWristPitch = -0.30f;
                }
                break;
            }
            case SPECIAL_SANTA_GIFTS: {
                // Santa's Exclusive Special Move: Jolly Ho-Ho-Ho Belly Laugh -> Spinning Gift-Box Fountain Toss -> Merry Christmas Cheer!
                float bounce = (float) Math.abs(Math.sin(beat * pi));
                if (u < 0.26f) {
                    // Jolly hands-on-belly "HO! HO! HO!" laugh bounce!
                    float laugh = (float) Math.abs(Math.sin(beat * pi * 2.0f));
                    p.hipY = 0.06f * laugh;
                    p.chestPitch = -0.18f - 0.10f * laugh;
                    p.headPitch = -0.22f - 0.08f * laugh;
                    p.headRoll = 0.16f * (float) Math.sin(beat * pi);
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    p.lHipPitch = 0.18f * laugh + 0.10f; p.rHipPitch = 0.18f * laugh + 0.10f;
                    p.lKneeBend = p.lHipPitch * 1.85f; p.rKneeBend = p.rHipPitch * 1.85f;
                    p.lShRoll = -0.58f; p.rShRoll = 0.58f;
                    p.lShPitch = -0.35f; p.rShPitch = -0.35f;
                    p.lShTwist = 0.95f; p.rShTwist = -0.95f;
                    p.lElbFlex = 1.45f; p.rElbFlex = 1.45f;
                } else if (u < 0.78f) {
                    // Joyous 360-degree Santa Jig tossing 3D Christmas Presents skyward!
                    float spT = (u - 0.26f) / 0.52f;
                    float ease = spT * spT * (3f - 2f * spT);
                    p.spinY = ease * pi * 2f;
                    p.hipY = 0.12f * bounce;
                    p.hipRoll = 0.20f * (float) Math.sin(spT * pi * 4f);
                    p.chestRoll = -0.16f * (float) Math.sin(spT * pi * 4f);
                    p.headPitch = -0.12f;
                    // Alternating high-stepping Santa jig!
                    p.lHipPitch = 0.14f + 0.42f * bounce;
                    p.rHipPitch = 0.14f + 0.42f * (1f - bounce);
                    p.lKneeBend = 0.22f + 0.78f * bounce;
                    p.rKneeBend = 0.22f + 0.78f * (1f - bounce);
                    p.lFootLift = 0.45f * bounce; p.rFootLift = 0.45f * (1f - bounce);
                    // Alternating sweeping gift-tossing arms!
                    float toss = (float) Math.sin(beat * pi * 2.0f);
                    p.lShRoll = -0.55f - 0.35f * Math.max(0f, toss);
                    p.rShRoll =  0.55f + 0.35f * Math.max(0f, -toss);
                    p.lShPitch = -1.65f - 0.65f * Math.max(0f, toss);
                    p.rShPitch = -1.65f - 0.65f * Math.max(0f, -toss);
                    p.lElbFlex = 0.55f - 0.25f * Math.max(0f, toss);
                    p.rElbFlex = 0.55f - 0.25f * Math.max(0f, -toss);
                    p.lWristPitch = -0.45f; p.rWristPitch = -0.45f;
                } else {
                    // "MERRY CHRISTMAS!!" Wide Open Star Cheer with Presents & Snowflakes!
                    p.hipY = 0.08f * bounce;
                    p.chestPitch = -0.14f;
                    p.headPitch = -0.18f;
                    p.lHipRoll = -0.16f; p.rHipRoll = 0.16f;
                    p.lShRoll = -0.88f; p.rShRoll = 0.88f;
                    p.lShPitch = -2.25f; p.rShPitch = -2.25f;
                    p.lElbFlex = 0.25f; p.rElbFlex = 0.25f;
                    p.lWristPitch = -0.35f + 0.35f * wristFlu;
                    p.rWristPitch = -0.35f - 0.35f * wristFlu;
                }
                break;
            }
            case SPECIAL_KARATE_STRIKE: {
                // Karate Guy Exclusive Martial Arts Kata: Horse-Stance Rapid Karate Chops -> Flying 360 Tornado Kick -> Crane Stance!
                if (u < 0.28f) {
                    // Deep Horse Stance + Rapid Alternating Straight Karate Punches & Chops ("HI-YA!!")
                    float punch = (float) Math.sin(u / 0.28f * pi * 4f);
                    p.hipY = -0.06f;
                    p.hipYaw = punch * 0.34f;
                    p.chestYaw = -punch * 0.42f;
                    p.chestPitch = 0.12f;
                    p.lHipRoll = -0.34f; p.rHipRoll = 0.34f;
                    p.lHipPitch = 0.48f; p.rHipPitch = 0.48f;
                    p.lKneeBend = 0.96f; p.rKneeBend = 0.96f;
                    float lExt = Math.max(0f, punch);
                    float rExt = Math.max(0f, -punch);
                    p.lShRoll = -0.18f; p.rShRoll = 0.18f;
                    p.lShPitch = -0.25f - 1.35f * lExt;
                    p.rShPitch = -0.25f - 1.35f * rExt;
                    p.lElbFlex = 1.65f * (1f - lExt) + 0.12f;
                    p.rElbFlex = 1.65f * (1f - rExt) + 0.12f;
                } else if (u < 0.70f) {
                    // Flying 360-Degree Spinning Tornado Jump Kick smashing 3D Karate Boards!
                    float kt = (u - 0.28f) / 0.42f;
                    float air = (float) Math.sin(kt * pi);
                    float kickSnap = (float) Math.pow(air, 0.75);
                    p.spinY = kt * pi * 2f;
                    p.hipY = 0.34f * air;
                    p.hipRoll = -0.32f * kickSnap;
                    p.chestRoll = 0.24f * kickSnap;
                    p.chestPitch = -0.16f * kickSnap;
                    p.headRoll = -0.18f * kickSnap;
                    // Left leg tucked tight, right leg blasting out in a blazing high martial arts kick!
                    p.lHipPitch = 0.85f * air;
                    p.lKneeBend = 1.65f * air;
                    p.rHipRoll = 0.48f * kickSnap;
                    p.rHipPitch = 1.32f * kickSnap;
                    p.rKneeBend = 0.14f + 0.65f * (1f - kickSnap);
                    p.rFootLift = 0.85f * kickSnap;
                    // Tight martial arts guard fists!
                    p.lShRoll = -0.45f; p.rShRoll = 0.55f;
                    p.lShPitch = -1.10f; p.rShPitch = -0.85f;
                    p.lShTwist = 0.70f; p.rShTwist = -0.70f;
                    p.lElbFlex = 1.55f; p.rElbFlex = 1.40f;
                } else {
                    // Iconic Karate Crane Stance Balance Finish ("WA-TAA!!")
                    float cr = Math.min(1f, (u - 0.70f) / 0.14f);
                    p.hipY = 0.04f * cr;
                    p.hipRoll = -0.12f * cr;
                    p.chestRoll = 0.10f * cr;
                    p.headYaw = 0.08f * (float) Math.sin(beat * pi);
                    // Balanced on left foot, right knee hiked high!
                    p.lHipPitch = 0.08f; p.lKneeBend = 0.14f;
                    p.rHipPitch = 1.18f * cr; p.rKneeBend = 1.85f * cr;
                    p.rFootLift = 0.75f * cr;
                    // Wide raised crane-wing karate-chop arms!
                    p.lShRoll = -1.15f * cr; p.rShRoll = 1.15f * cr;
                    p.lShPitch = -1.65f * cr; p.rShPitch = -1.65f * cr;
                    p.lElbFlex = 0.85f * cr; p.rElbFlex = 0.85f * cr;
                    p.lWristPitch = -0.85f * cr; p.rWristPitch = -0.85f * cr;
                }
                break;
            }
            case SPECIAL_KNIGHT_SWORD: {
                // Knight Exclusive Special Move: Heroic Broadsword Draw -> 360 Whirlwind Cleave -> Excalibur Skyward Salute!
                if (u < 0.22f) {
                    // Draw sword across body & raise into ready battle guard!
                    float dt = u / 0.22f;
                    p.hipYaw = -0.35f + 0.50f * dt;
                    p.chestYaw = -0.40f + 0.65f * dt;
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.24f;
                    p.lHipPitch = 0.24f; p.rHipPitch = 0.30f;
                    p.lKneeBend = 0.48f; p.rKneeBend = 0.56f;
                    p.rShRoll = -0.30f + 1.15f * dt;
                    p.rShPitch = -0.75f - 1.35f * dt;
                    p.rElbFlex = 0.95f - 0.65f * dt;
                    p.lShRoll = -0.48f; p.lShPitch = -0.75f; p.lElbFlex = 1.15f;
                } else if (u < 0.76f) {
                    // Sweeping 360-degree Whirlwind Broadsword Slashes!
                    float st = (u - 0.22f) / 0.54f;
                    float ease = st * st * (3f - 2f * st);
                    p.spinY = ease * pi * 2f;
                    float slashWave = (float) Math.sin(st * pi * 3f);
                    p.hipY = 0.14f * (float) Math.sin(st * pi);
                    p.hipRoll = 0.18f * slashWave;
                    p.chestPitch = 0.14f;
                    p.chestYaw = 0.45f * slashWave;
                    p.lHipRoll = -0.26f; p.rHipRoll = 0.26f;
                    p.lHipPitch = 0.30f; p.rHipPitch = 0.36f;
                    p.lKneeBend = 0.58f; p.rKneeBend = 0.62f;
                    // Right arm sweeps wide in dramatic horizontal & diagonal broadsword arcs!
                    p.rShRoll = 0.85f + 0.45f * slashWave;
                    p.rShPitch = -1.35f + 0.65f * (float) Math.cos(st * pi * 3f);
                    p.rShTwist = -0.55f + 0.55f * slashWave;
                    p.rElbFlex = 0.24f;
                    p.rWristPitch = -0.55f;
                    // Left shield-arm balances the whirlwind!
                    p.lShRoll = -0.78f; p.lShPitch = -0.85f; p.lElbFlex = 1.05f;
                } else {
                    // Triumphant Excalibur Overhead Skyward Sword Salute!!
                    float sal = Math.min(1f, (u - 0.76f) / 0.14f);
                    p.hipY = 0.04f * sal;
                    p.chestPitch = -0.14f * sal;
                    p.headPitch = -0.22f * sal;
                    p.lHipRoll = -0.24f; p.rHipRoll = 0.24f;
                    p.lHipPitch = 0.18f; p.rHipPitch = 0.18f;
                    p.lKneeBend = 0.34f; p.rKneeBend = 0.34f;
                    // Right arm thrusts the broadsword proudly skyward!
                    p.rShRoll = 0.16f;
                    p.rShPitch = -2.75f * sal - 0.20f * (1f - sal);
                    p.rShTwist = -0.20f;
                    p.rElbFlex = 0.10f;
                    p.rWristPitch = -0.60f;
                    // Left hand planted heroically on hip!
                    p.lShRoll = -0.45f; p.lShPitch = 0.05f; p.lShTwist = 0.85f; p.lElbFlex = 1.35f;
                }
                break;
            }
            case SPECIAL_LIGHT_DISC: {
                // Future SciFi Girl Exclusive: Detach Back Light Disc -> Acrobatic 360 Neon Grid Spin Launch -> Heroic Disc Catch!
                if (u < 0.20f) {
                    // Sleek over-shoulder reach back to detach Neon Identity Disc!
                    float dt = u / 0.20f;
                    p.hipYaw = -0.30f + 0.55f * dt;
                    p.chestYaw = -0.35f + 0.65f * dt;
                    p.headYaw = 0.25f * (1f - dt);
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.22f;
                    p.lHipPitch = 0.22f; p.rHipPitch = 0.16f;
                    p.lKneeBend = 0.42f; p.rKneeBend = 0.28f;
                    p.rShRoll = 0.45f + 0.55f * dt;
                    p.rShPitch = -2.35f + 0.85f * dt;
                    p.rElbFlex = 1.45f * (1f - dt) + 0.25f;
                    p.lShRoll = -0.52f; p.lShPitch = -0.75f; p.lElbFlex = 0.95f;
                } else if (u < 0.78f) {
                    // Sleek Acrobatic 720° Sci-Fi Cyber Spin hurling orbiting 3D Neon Identity Discs!
                    float st = (u - 0.20f) / 0.58f;
                    float ease = st * st * (3f - 2f * st);
                    p.spinY = ease * pi * 4f;
                    float air = (float) Math.sin(st * pi);
                    p.hipY = 0.18f * air;
                    p.hipRoll = 0.20f * (float) Math.sin(st * pi * 2f);
                    p.chestPitch = 0.10f;
                    p.headRoll = -0.16f * air;
                    // Sleek poised cyber-acrobat passe leg!
                    p.lHipPitch = 0.14f; p.lKneeBend = 0.22f;
                    p.rHipRoll = 0.42f * air + 0.10f;
                    p.rHipPitch = 0.82f * air + 0.12f;
                    p.rKneeBend = 1.45f * air + 0.18f;
                    p.rFootLift = 0.78f * air;
                    // Wide sweeping light-disc launch & duel arms!
                    p.rShRoll = 1.05f;
                    p.rShPitch = -1.45f + 0.35f * (float) Math.sin(st * pi * 4f);
                    p.rElbFlex = 0.18f;
                    p.rWristPitch = -0.55f;
                    p.lShRoll = -0.95f;
                    p.lShPitch = -1.30f - 0.30f * (float) Math.sin(st * pi * 4f);
                    p.lElbFlex = 0.28f;
                } else {
                    // Iconic Over-the-Shoulder Sci-Fi Heroine Disc-Catch Pose!
                    float cf = Math.min(1f, (u - 0.78f) / 0.14f);
                    p.hipX = 0.16f * cf;
                    p.hipRoll = 0.24f * cf;
                    p.chestRoll = -0.18f * cf;
                    p.chestYaw = -0.32f * cf;
                    p.headYaw = 0.30f * cf;
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lHipPitch = 0.16f; p.rHipPitch = 0.22f;
                    p.lKneeBend = 0.28f; p.rKneeBend = 0.38f;
                    p.rShRoll = 0.88f * cf;
                    p.rShPitch = -1.65f * cf;
                    p.rElbFlex = 0.22f;
                    p.rWristPitch = -0.60f;
                    p.lShRoll = -0.42f; p.lShPitch = 0.04f; p.lShTwist = 0.86f; p.lElbFlex = 1.18f;
                }
                break;
            }
            case SPECIAL_GHOST_FLOAT: {
                // Sheet Ghost Exclusive: Levitates eerily off the stage, spooky wavy-arm "BOOOO!!" hover & playful haunt-spin!
                float hover = (float) Math.sin(u * pi);
                float bob = (float) Math.sin(beat * pi * 2.0f);
                p.hipY = 0.20f * hover + 0.06f * bob * hover;
                p.hipX = (float) Math.sin(u * pi * 2.0f) * 0.22f;
                p.hipRoll = (float) Math.sin(u * pi * 2.0f) * 0.26f;
                p.chestPitch = 0.16f * hover;
                p.headRoll = -0.22f * (float) Math.sin(beat * pi);
                if (u > 0.30f && u < 0.72f) {
                    float spT = (u - 0.30f) / 0.42f;
                    p.spinY = spT * spT * (3f - 2f * spT) * pi * 2f;
                }
                // Trailing floating ghost legs dangling gently beneath the sheet!
                p.lHipPitch = -0.18f * hover; p.rHipPitch = -0.12f * hover;
                p.lKneeBend = 0.36f * hover; p.rKneeBend = 0.24f * hover;
                p.lFootLift = 0.65f * hover; p.rFootLift = 0.65f * hover;
                // Classic spooky outstretched wavy "OOOOOO-BOOOO!" ghost arms & fluttering hands!
                p.lShRoll = -0.65f - 0.25f * bob;
                p.rShRoll =  0.65f + 0.25f * bob;
                p.lShPitch = -1.35f + 0.30f * (float) Math.cos(beat * pi * 2f);
                p.rShPitch = -1.35f - 0.30f * (float) Math.cos(beat * pi * 2f);
                p.lElbFlex = 0.72f + 0.22f * bob;
                p.rElbFlex = 0.72f - 0.22f * bob;
                p.lWristPitch = -0.85f + 0.45f * wristFlu;
                p.rWristPitch = -0.85f - 0.45f * wristFlu;
                break;
            }
            case SPECIAL_MUMMY_STOMP: {
                // Mummy Exclusive: Stiff-Arm Ancient Tomb Lurch -> Crazy Bandage Unravel Spin -> Pharaoh Arms-Crossed Curse!
                float stomp = (float) Math.sin(beat * pi * 2.0f);
                if (u < 0.35f) {
                    // Classic shambling stiff-arm mummy march!
                    p.hipX = stomp * 0.18f;
                    p.hipRoll = stomp * 0.28f;
                    p.chestRoll = stomp * 0.18f;
                    p.chestPitch = 0.18f;
                    p.headRoll = -stomp * 0.24f;
                    p.lHipPitch = Math.max(0f, stomp) * 0.62f;
                    p.rHipPitch = Math.max(0f, -stomp) * 0.62f;
                    p.lKneeBend = 0.12f + Math.max(0f, stomp) * 0.45f;
                    p.rKneeBend = 0.12f + Math.max(0f, -stomp) * 0.45f;
                    // Outstretched rigid mummy arms!
                    p.lShRoll = -0.10f; p.rShRoll = 0.10f;
                    p.lShPitch = -1.52f + 0.14f * stomp;
                    p.rShPitch = -1.52f - 0.14f * stomp;
                    p.lElbFlex = 0.14f; p.rElbFlex = 0.14f;
                    p.lWristPitch = -0.68f; p.rWristPitch = -0.68f;
                } else if (u < 0.74f) {
                    // Crazy Mummy Bandage-Unraveling 720° Spin!
                    float spT = (u - 0.35f) / 0.39f;
                    p.spinY = spT * pi * 4f;
                    p.hipY = 0.10f * (float) Math.sin(spT * pi);
                    p.lShRoll = -1.15f; p.rShRoll = 1.15f;
                    p.lShPitch = -1.45f; p.rShPitch = -1.45f;
                    p.lElbFlex = 0.16f; p.rElbFlex = 0.16f;
                } else {
                    // Iconic Pharaoh Sarcophagus Arms-Crossed X-Pose!
                    p.chestPitch = -0.10f;
                    p.headPitch = -0.12f;
                    p.lHipRoll = -0.14f; p.rHipRoll = 0.14f;
                    p.lShRoll = 0.22f; p.rShRoll = -0.22f;
                    p.lShPitch = -0.82f; p.rShPitch = -0.82f;
                    p.lShTwist = 1.05f; p.rShTwist = -1.05f;
                    p.lElbFlex = 1.92f; p.rElbFlex = 1.92f;
                }
                break;
            }
            case SPECIAL_WEREWOLF_HOWL: {
                // Werewolf Exclusive: Primal Prowl -> Twin Beast Claw Slashes -> Epic Skyward Full-Moon Howl ("AWOOOO!!")
                if (u < 0.45f) {
                    // Feral prowling crouch + alternating blazing beast claw slashes!
                    float slash = (float) Math.sin(u / 0.45f * pi * 3f);
                    p.hipY = -0.10f;
                    p.chestPitch = 0.34f;
                    p.chestYaw = slash * 0.55f;
                    p.headPitch = -0.18f;
                    p.lHipRoll = -0.32f; p.rHipRoll = 0.32f;
                    p.lHipPitch = 0.56f; p.rHipPitch = 0.56f;
                    p.lKneeBend = 1.08f; p.rKneeBend = 1.08f;
                    float lSw = Math.max(0f, slash), rSw = Math.max(0f, -slash);
                    p.lShRoll = -0.65f - 0.55f * lSw;
                    p.rShRoll =  0.65f + 0.55f * rSw;
                    p.lShPitch = -1.10f - 0.95f * lSw;
                    p.rShPitch = -1.10f - 0.95f * rSw;
                    p.lElbFlex = 0.95f - 0.55f * lSw;
                    p.rElbFlex = 0.95f - 0.55f * rSw;
                    p.lWristPitch = -0.75f; p.rWristPitch = -0.75f;
                } else {
                    // Epic Full-Moon Skyward Werewolf Howl ("AWOOOOOOOO!!")
                    float hT = Math.min(1f, (u - 0.45f) / 0.18f);
                    float pulse = (float) Math.sin(beat * pi * 2f) * 0.06f;
                    p.hipY = 0.08f * hT;
                    p.chestPitch = -0.32f * hT + pulse;
                    p.headPitch = -0.62f * hT; // Snout tilted straight up howling at the Full Moon!
                    p.lHipRoll = -0.28f; p.rHipRoll = 0.28f;
                    p.lHipPitch = 0.32f; p.rHipPitch = 0.32f;
                    p.lKneeBend = 0.64f; p.rKneeBend = 0.64f;
                    // Massive wide beast claws thrown open howling at the sky!
                    p.lShRoll = -1.05f * hT; p.rShRoll = 1.05f * hT;
                    p.lShPitch = -1.75f * hT; p.rShPitch = -1.75f * hT;
                    p.lElbFlex = 0.95f * hT; p.rElbFlex = 0.95f * hT;
                    p.lWristPitch = -0.75f; p.rWristPitch = -0.75f;
                }
                break;
            }
            case SPECIAL_SWOLE_FLEX: {
                // Swole Guy Exclusive: Hilarious Rapid-Fire 4-Pose Mr. Olympia Bodybuilding Flex-Off ("YEAH BUDDY!! LIGHTWEIGHT!!")
                float pump = (float) Math.abs(Math.sin(beat * pi * 2.0f));
                if (u < 0.26f) {
                    // POSE 1: CLASSIC FRONT DOUBLE BICEPS!!
                    p.hipY = 0.02f * pump;
                    p.chestPitch = -0.14f - 0.05f * pump;
                    p.headPitch = -0.06f;
                    p.lHipRoll = -0.24f; p.rHipRoll = 0.24f;
                    p.lHipPitch = 0.14f; p.rHipPitch = 0.14f;
                    p.lKneeBend = 0.26f; p.rKneeBend = 0.26f;
                    p.lShRoll = -1.48f; p.rShRoll = 1.48f;
                    p.lShPitch = -0.15f; p.rShPitch = -0.15f;
                    p.lShTwist = -1.15f; p.rShTwist = 1.15f;
                    p.lElbFlex = 2.05f + 0.15f * pump;
                    p.rElbFlex = 2.05f + 0.15f * pump;
                } else if (u < 0.50f) {
                    // POSE 2: SIDE CHEST FLEX!!
                    p.spinY = 0.85f;
                    p.chestPitch = -0.08f;
                    p.chestYaw = -0.35f;
                    p.headYaw = -0.45f; // Looks proudly straight at the camera!
                    p.lHipPitch = 0.26f; p.lKneeBend = 0.52f;
                    p.rHipPitch = 0.10f; p.rKneeBend = 0.16f;
                    p.lShRoll = -0.30f; p.lShPitch = -0.38f; p.lShTwist = 0.95f; p.lElbFlex = 1.75f + 0.12f * pump;
                    p.rShRoll =  0.22f; p.rShPitch = -0.42f; p.rShTwist = -0.85f; p.rElbFlex = 1.85f + 0.12f * pump;
                } else if (u < 0.74f) {
                    // POSE 3: MOST MUSCULAR "CRAB" FLEX (Hunched Traps & Exploding Pecs!)
                    p.hipY = -0.04f;
                    p.chestPitch = 0.24f + 0.06f * pump;
                    p.headPitch = -0.22f;
                    p.lHipRoll = -0.28f; p.rHipRoll = 0.28f;
                    p.lHipPitch = 0.28f; p.rHipPitch = 0.28f;
                    p.lKneeBend = 0.52f; p.rKneeBend = 0.52f;
                    p.lShRoll = -0.78f; p.rShRoll = 0.78f;
                    p.lShPitch = -0.58f; p.rShPitch = -0.58f;
                    p.lShTwist = 1.25f; p.rShTwist = -1.25f;
                    p.lElbFlex = 1.88f + 0.16f * pump;
                    p.rElbFlex = 1.88f + 0.16f * pump;
                } else {
                    // POSE 4: PRO BODYBUILDER COBRA LAT SPREAD
                    p.hipY = 0.03f * pump;
                    p.chestPitch = -0.10f;
                    p.headPitch = 0.04f;
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lHipPitch = 0.14f; p.rHipPitch = 0.14f;
                    p.lKneeBend = 0.24f; p.rKneeBend = 0.24f;
                    // Elbows flared maximally wide + fists jammed onto waist!
                    p.lShRoll = -1.18f - 0.12f * pump;
                    p.rShRoll =  1.18f + 0.12f * pump;
                    p.lShPitch = -0.10f; p.rShPitch = -0.10f;
                    p.lShTwist = 1.35f; p.rShTwist = -1.35f;
                    p.lElbFlex = 1.85f; p.rElbFlex = 1.85f;
                }
                break;
            }
            case SPECIAL_DUDE_ABIDES: {
                // Duder Exclusive: Drink-in-Hand -> Bowling Strike Roll! -> Laid-Back White Russian Toast on Persian Rug!
                float groove = (float) Math.sin(beat * pi);
                if (u < 0.32f) {
                    // Chill laid-back Dude sway holding his White Russian safely aloft in left hand!
                    p.hipX = groove * 0.14f;
                    p.hipRoll = groove * 0.16f;
                    p.chestRoll = -groove * 0.12f;
                    p.headRoll = 0.14f * groove;
                    p.lShRoll = -0.28f; p.lShPitch = -0.95f; p.lElbFlex = 1.35f; // Safely holds White Russian!
                    p.rShRoll =  0.48f; p.rShPitch = -0.55f + 0.25f * groove; p.rElbFlex = 0.72f;
                } else if (u < 0.70f) {
                    // Iconic Duder Bowling Approach & Smooth Underhand Strike Release!!
                    float bt = (u - 0.32f) / 0.38f;
                    float swing = (float) Math.sin(bt * pi * 1.5f);
                    p.chestPitch = 0.36f * Math.min(1f, bt * 1.8f);
                    p.chestYaw = -0.30f + 0.55f * bt;
                    p.lHipPitch = 0.52f; p.lKneeBend = 1.02f;
                    p.rHipPitch = -0.35f * bt; p.rKneeBend = 0.35f;
                    // Left hand STILL keeps his White Russian steady!! Right arm swings back then forward bowling the ball!
                    p.lShRoll = -0.45f; p.lShPitch = -0.95f; p.lElbFlex = 1.25f;
                    p.rShRoll =  0.22f;
                    p.rShPitch = (bt < 0.45f) ? (0.85f * (bt / 0.45f)) : (-1.65f * ((bt - 0.45f) / 0.55f));
                    p.rElbFlex = 0.18f;
                } else {
                    // "Duder Strike" Victory Toast on his glowing Persian Rug!
                    p.hipX = 0.10f * groove;
                    p.chestPitch = -0.10f;
                    p.headPitch = -0.08f;
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    // Raises White Russian glass proudly in left hand + chill peace/abide wave with right!
                    p.lShRoll = -0.42f; p.lShPitch = -1.78f; p.lElbFlex = 0.78f;
                    p.rShRoll =  0.65f; p.rShPitch = -1.45f + 0.18f * groove; p.rElbFlex = 0.65f;
                }
                break;
            }
            case SPECIAL_DAN_FASTBALL: {
                // Dan (Pro Pitcher) Exclusive: High-Leg Pitcher Windup -> Blazing 100 MPH Flaming Fastball -> Cocky Swagger Thrust!
                if (u < 0.34f) {
                    // Dramatic Major-League High-Leg Pitcher Wind-Up!
                    float wt = u / 0.34f;
                    p.hipYaw = 0.55f * wt;
                    p.chestYaw = 0.72f * wt;
                    p.chestRoll = -0.16f * wt;
                    p.lHipPitch = 1.15f * wt; p.lKneeBend = 1.85f * wt;
                    p.rHipPitch = 0.14f; p.rKneeBend = 0.24f;
                    // Right pitching arm cocks way back behind his head!
                    p.rShRoll = 0.95f * wt; p.rShPitch = -2.35f * wt; p.rElbFlex = 1.25f * wt;
                    p.lShRoll = -0.45f * wt; p.lShPitch = -1.15f * wt; p.lElbFlex = 1.15f;
                } else if (u < 0.62f) {
                    // EXPLOSIVE 100 MPH FASTBALL RELEASE!!
                    float pt = (u - 0.34f) / 0.28f;
                    p.hipYaw = 0.55f - 1.15f * pt;
                    p.chestYaw = 0.72f - 1.48f * pt;
                    p.chestPitch = 0.34f * pt;
                    p.lHipPitch = 0.55f; p.lKneeBend = 0.95f;
                    p.rHipPitch = -0.35f * pt; p.rKneeBend = 0.40f;
                    // Right arm whips forward in a blazing overhand strike!
                    p.rShRoll = 0.65f - 0.90f * pt;
                    p.rShPitch = -2.35f + 1.85f * pt;
                    p.rElbFlex = 0.22f;
                    p.lShRoll = -0.75f; p.lShPitch = 0.25f; p.lElbFlex = 1.20f;
                } else {
                    // Cocky Hands-on-Hips Swagger Strut + Double Finger Guns!!
                    float sw = (float) Math.sin(beat * pi * 2f);
                    p.hipX = sw * 0.22f;
                    p.hipRoll = sw * 0.26f;
                    p.chestPitch = -0.14f;
                    p.headRoll = -sw * 0.16f;
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lShRoll = -0.35f; p.rShRoll = 0.35f;
                    p.lShPitch = -1.35f + 0.18f * sw; p.rShPitch = -1.35f - 0.18f * sw;
                    p.lElbFlex = 0.35f; p.rElbFlex = 0.35f;
                }
                break;
            }
            case SPECIAL_WIZARD_LIGHTNING: {
                // Wizard Exclusive: Plant Staff -> Channel Crackling Magic Lightning Orb -> Unleash Arcane Lightning Storm!
                float surge = (float) Math.sin(beat * pi * 2.0f);
                if (u < 0.30f) {
                    // Classic wizard pose: right hand plants Wizard Staff firmly, left hand conjures glowing lightning orb!
                    float ct = u / 0.30f;
                    p.chestPitch = -0.06f * ct;
                    p.headPitch = -0.05f;
                    p.lHipRoll = -0.16f; p.rHipRoll = 0.16f;
                    // Right hand holds gnarled wooden staff steady at side
                    p.rShRoll = 0.34f; p.rShPitch = -0.78f; p.rElbFlex = 0.85f;
                    // Left hand extends palm-up conjuring crackling blue-white lightning!
                    p.lShRoll = -0.62f * ct; p.lShPitch = -1.25f * ct; p.lElbFlex = 0.55f;
                    p.lWristPitch = -0.45f;
                } else if (u < 0.75f) {
                    // Levitating Arcane Storm Channel — thrusts staff skyward & unleashes jagged branching magic lightning bolts!!
                    float st = (u - 0.30f) / 0.45f;
                    float hover = (float) Math.sin(st * pi);
                    p.hipY = 0.18f * hover;
                    p.chestPitch = -0.18f * hover;
                    p.headPitch = -0.22f * hover;
                    p.chestRoll = 0.14f * surge;
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    p.rShRoll = 0.55f; p.rShPitch = -2.45f - 0.12f * surge; p.rElbFlex = 0.22f;
                    p.lShRoll = -0.88f; p.lShPitch = -1.55f + 0.25f * surge; p.lElbFlex = 0.32f;
                    p.lWristPitch = -0.55f + 0.35f * wristFlu;
                } else {
                    // Dramatic "YOU SHALL NOT PASS!!" Staff Slam & Lightning Surge Finale!
                    float ft = Math.min(1f, (u - 0.75f) / 0.14f);
                    p.chestPitch = 0.16f * ft;
                    p.lHipPitch = 0.26f; p.rHipPitch = 0.26f;
                    p.lKneeBend = 0.52f; p.rKneeBend = 0.52f;
                    p.rShRoll = 0.32f; p.rShPitch = -1.05f; p.rElbFlex = 0.78f;
                    p.lShRoll = -0.75f; p.lShPitch = -1.48f; p.lElbFlex = 0.38f;
                }
                break;
            }
            case SPECIAL_SASQUATCH_ROAR: {
                // Sasquatch Exclusive: Primal Gorilla Ground-Pound Fist Slams -> Chest Beat -> Thunderous Skyward Bigfoot Roar!!
                if (u < 0.50f) {
                    // Alternating & Double-Fist Gorilla Ground Pounds shaking the earth!
                    float slam = (float) Math.sin(u / 0.50f * pi * 4.0f);
                    float down = Math.max(0f, slam);
                    p.hipY = -0.14f * down;
                    p.chestPitch = 0.52f * down + 0.16f;
                    p.headPitch = -0.22f * down;
                    p.lHipRoll = -0.36f; p.rHipRoll = 0.36f;
                    p.lHipPitch = 0.58f + 0.25f * down; p.rHipPitch = 0.58f + 0.25f * down;
                    p.lKneeBend = 1.15f + 0.35f * down; p.rKneeBend = 1.15f + 0.35f * down;
                    // Massive arms raise high then SMASH straight down onto the ground!
                    p.lShRoll = -0.45f; p.rShRoll = 0.45f;
                    p.lShPitch = -2.25f * (1f - down) - 0.55f * down;
                    p.rShPitch = -2.25f * (1f - down) - 0.55f * down;
                    p.lElbFlex = 0.65f * (1f - down) + 0.18f * down;
                    p.rElbFlex = 0.65f * (1f - down) + 0.18f * down;
                } else {
                    // Rises tall & throws massive shaggy arms wide for a THUNDEROUS PRIMAL ROAR!!
                    float rt = Math.min(1f, (u - 0.50f) / 0.16f);
                    float tremble = (float) Math.sin(beat * pi * 6.0f) * 0.05f;
                    p.hipY = 0.06f * rt;
                    p.chestPitch = -0.28f * rt + tremble;
                    p.headPitch = -0.52f * rt;
                    p.lHipRoll = -0.32f; p.rHipRoll = 0.32f;
                    p.lHipPitch = 0.24f; p.rHipPitch = 0.24f;
                    p.lKneeBend = 0.48f; p.rKneeBend = 0.48f;
                    p.lShRoll = -1.18f * rt; p.rShRoll = 1.18f * rt;
                    p.lShPitch = -1.78f * rt; p.rShPitch = -1.78f * rt;
                    p.lElbFlex = 0.85f * rt; p.rElbFlex = 0.85f * rt;
                }
                break;
            }
            case SPECIAL_NINJA_SMOKE: {
                // Ninja Exclusive: Hand-Seals + Smoke-Bomb Slam -> VANISH IN SMOKE! -> Aerial Drop Reappear into Low Shinobi Stance!
                if (u < 0.28f) {
                    // Rapid ninja hand-seals & downward smoke-bomb slam!
                    float st = u / 0.28f;
                    p.chestPitch = 0.24f * st;
                    p.lHipRoll = -0.24f; p.rHipRoll = 0.24f;
                    p.lHipPitch = 0.36f * st; p.rHipPitch = 0.36f * st;
                    p.lKneeBend = 0.72f * st; p.rKneeBend = 0.72f * st;
                    p.lShRoll = -0.22f; p.rShRoll = 0.22f;
                    p.lShPitch = -1.15f + 0.45f * st; p.rShPitch = -1.15f + 0.85f * st;
                    p.lElbFlex = 1.45f; p.rElbFlex = 1.45f * (1f - st) + 0.25f;
                } else if (u < 0.66f) {
                    // Vanished inside smoke cloud — poised ready to reappear from above!
                    p.hipY = 0.42f;
                    p.spinY = (u - 0.28f) / 0.38f * pi * 2f;
                    p.lHipPitch = 0.75f; p.rHipPitch = 0.75f;
                    p.lKneeBend = 1.45f; p.rKneeBend = 1.45f;
                } else {
                    // POOF! Reappears dropping into iconic low crouched shinobi combat stance
                    float lt = Math.min(1f, (u - 0.66f) / 0.14f);
                    p.hipY = 0.38f * (1f - lt);
                    p.chestPitch = 0.26f * lt;
                    p.chestYaw = -0.28f * lt;
                    p.lHipRoll = -0.44f * lt; p.rHipRoll = 0.44f * lt;
                    p.lHipPitch = 0.62f * lt; p.rHipPitch = 0.56f * lt;
                    p.lKneeBend = 1.18f * lt; p.rKneeBend = 1.08f * lt;
                    // Wide razor-sharp ninja open-palm martial guard!
                    p.lShRoll = -0.82f * lt; p.rShRoll = 0.88f * lt;
                    p.lShPitch = -1.28f * lt; p.rShPitch = -1.38f * lt;
                    p.lElbFlex = 0.68f; p.rElbFlex = 0.45f;
                    p.lWristPitch = -0.65f; p.rWristPitch = -0.65f;
                }
                break;
            }
            case SPECIAL_ALIEN_BEAM: {
                // Alien Exclusive: UFO Tractor Beam lifts him weightlessly -> VANISHES into beam -> Rematerializes smoothly & salutes!
                if (u < 0.26f) {
                    // Tractor beam lock-on: floats skyward weightlessly, head tilted up, arms drifting out!
                    float bt = u / 0.26f;
                    p.hipY = 0.62f * bt * bt;
                    p.spinY = bt * pi * 1.4f;
                    p.headPitch = -0.42f * bt;
                    p.chestPitch = -0.18f * bt;
                    p.lHipRoll = -0.14f; p.rHipRoll = 0.14f;
                    p.lHipPitch = -0.18f * bt; p.rHipPitch = 0.12f * bt;
                    p.lKneeBend = 0.25f * bt; p.rKneeBend = 0.35f * bt;
                    p.lShRoll = -0.95f * bt; p.rShRoll = 0.95f * bt;
                    p.lShPitch = -1.15f * bt; p.rShPitch = -1.15f * bt;
                    p.lElbFlex = 0.35f; p.rElbFlex = 0.35f;
                } else if (u < 0.64f) {
                    // Dematerialized & beamed up inside UFO!
                    p.hipY = 0.85f;
                    p.spinY = pi * 2f;
                } else {
                    // Rematerializes gliding smoothly back onto the dance floor & strikes an alien peace/salute groove!
                    float rt = Math.min(1f, (u - 0.64f) / 0.20f);
                    float ease = 1f - (1f - rt) * (1f - rt);
                    p.hipY = 0.52f * (1f - ease);
                    p.spinY = (1f - ease) * pi * 1.5f;
                    p.headRoll = 0.14f * (float) Math.sin(beat * pi);
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    p.lKneeBend = 0.28f * (1f - ease) + 0.18f;
                    p.rKneeBend = 0.28f * (1f - ease) + 0.18f;
                    p.lShRoll = -0.45f; p.rShRoll = 0.62f * ease;
                    p.lShPitch = -0.35f; p.rShPitch = -1.85f * ease;
                    p.lElbFlex = 0.72f; p.rElbFlex = 0.95f * ease;
                    p.rWristRoll = 0.35f * (float) Math.sin(beat * pi * 2f);
                }
                break;
            }
            case SPECIAL_FOOTBALL_TACKLE: {
                // Football Player Exclusive: Leap & Catch Football -> Crowd Member Runs Out & TACKLES Him Flat -> Gets Up -> Dusts Off Both Shoulders & Keeps Dancing!!
                if (u < 0.26f) {
                    // 1. Reaches high & hops up to CATCH the spiraling football with both hands, then tucks it!
                    float ct = u / 0.26f;
                    float leap = (float) Math.sin(Math.min(1f, ct * 1.35f) * pi);
                    p.hipY = 0.26f * leap;
                    p.chestPitch = -0.14f * leap + 0.10f * ct;
                    p.headPitch = -0.22f * leap;
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lKneeBend = 0.38f; p.rKneeBend = 0.38f;
                    if (ct < 0.62f) {
                        // Hands reach up & right to snag the pass!
                        p.lShRoll = -0.32f; p.rShRoll = 0.58f;
                        p.lShPitch = -1.95f; p.rShPitch = -2.15f;
                        p.lElbFlex = 0.45f; p.rElbFlex = 0.40f;
                    } else {
                        // Tucks the football snugly against his right chest!
                        p.lShRoll = -0.45f; p.rShRoll = 0.26f;
                        p.lShPitch = -0.65f; p.rShPitch = -0.88f;
                        p.lElbFlex = 0.85f; p.rElbFlex = 1.65f;
                    }
                } else if (u < 0.38f) {
                    // 2. Spots the charging crowd fan & braces for impact!
                    float bt = (u - 0.26f) / 0.12f;
                    p.hipX = 0.08f * bt;
                    p.chestYaw = -0.45f * bt;
                    p.headYaw = -0.35f * bt;
                    p.lHipRoll = -0.28f; p.rHipRoll = 0.28f;
                    p.lKneeBend = 0.55f; p.rKneeBend = 0.55f;
                    p.lShRoll = -0.52f; p.rShRoll = 0.24f;
                    p.lShPitch = -1.15f; p.rShPitch = -0.85f;
                    p.lElbFlex = 0.80f; p.rElbFlex = 1.65f;
                } else if (u < 0.58f) {
                    // 3. WHAM!! TACKLED FLAT ONTO HIS BACK ON THE DANCE FLOOR!
                    float kt = Math.min(1f, (u - 0.38f) / 0.09f);
                    float bounce = (float) Math.sin(Math.min(1f, (u - 0.38f) / 0.18f) * pi * 2f) * 0.06f;
                    p.hipX = 0.34f * kt;
                    p.hipY = -0.74f * kt + Math.max(0f, bounce);
                    p.hipPitch = -1.36f * kt; // Flat on his back!
                    p.hipRoll = 0.22f * kt;
                    p.chestPitch = -0.18f * kt;
                    p.headPitch = 0.35f * kt;
                    p.lHipRoll = -0.34f; p.rHipRoll = 0.34f;
                    p.lHipPitch = 0.65f * kt; p.rHipPitch = 0.45f * kt;
                    p.lKneeBend = 0.85f * kt; p.rKneeBend = 0.65f * kt;
                    p.lShRoll = -1.25f * kt; p.rShRoll = 1.15f * kt;
                    p.lShPitch = -0.55f * kt; p.rShPitch = -0.45f * kt;
                    p.lElbFlex = 0.60f; p.rElbFlex = 0.65f;
                } else if (u < 0.76f) {
                    // 4. Scrambles & pushes himself smoothly back UP onto his cleats!
                    float gt = (u - 0.58f) / 0.18f;
                    float up = gt * gt * (3f - 2f * gt);
                    p.hipX = 0.34f * (1f - up);
                    p.hipY = -0.74f * (1f - up);
                    p.hipPitch = -1.36f * (1f - up) + 0.22f * (float) Math.sin(gt * pi);
                    p.hipRoll = 0.22f * (1f - up);
                    p.chestPitch = 0.34f * (float) Math.sin(gt * pi);
                    p.lHipRoll = -0.26f; p.rHipRoll = 0.26f;
                    p.lHipPitch = 0.65f * (1f - up) + 0.25f; p.rHipPitch = 0.45f * (1f - up) + 0.25f;
                    p.lKneeBend = 0.95f * (1f - up) + 0.35f; p.rKneeBend = 0.85f * (1f - up) + 0.35f;
                    p.lShRoll = -0.45f; p.rShRoll = 0.45f;
                    p.lShPitch = -0.75f; p.rShPitch = -0.75f;
                    p.lElbFlex = 0.85f; p.rElbFlex = 0.85f;
                } else {
                    // 5. DUSTS OFF BOTH SHOULDER PADS ("No biggie!") & BOUNCES RIGHT BACK INTO DANCING!!
                    float dt = (u - 0.76f) / 0.24f;
                    float brush = (float) Math.sin(dt * pi * 6.0f);
                    p.hipRoll = 0.16f * (float) Math.sin(dt * pi * 4.0f);
                    p.hipY = 0.05f * (float) Math.abs(Math.sin(dt * pi * 4.0f));
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lKneeBend = 0.26f; p.rKneeBend = 0.26f;
                    if (dt < 0.42f) {
                        // Right hand brushes dust off left shoulder pad!
                        p.chestYaw = 0.20f;
                        p.rShRoll = -0.35f; p.rShPitch = -1.25f + 0.25f * brush; p.rElbFlex = 1.65f;
                        p.lShRoll = -0.45f; p.lShPitch = -0.25f; p.lElbFlex = 0.75f;
                    } else if (dt < 0.80f) {
                        // Left hand brushes dust off right shoulder pad!
                        p.chestYaw = -0.20f;
                        p.lShRoll = 0.35f; p.lShPitch = -1.25f + 0.25f * brush; p.lElbFlex = 1.65f;
                        p.rShRoll = 0.45f; p.rShPitch = -0.25f; p.rElbFlex = 0.75f;
                    } else {
                        // Cool touchdown swagger nod & groove!
                        p.headPitch = 0.18f * brush;
                        p.lShRoll = -0.72f; p.rShRoll = 0.72f;
                        p.lShPitch = -0.85f; p.rShPitch = -0.85f;
                        p.lElbFlex = 1.15f; p.rElbFlex = 1.15f;
                    }
                }
                break;
            }
            case SPECIAL_SKATER_900: {
                // Skateboarder Exclusive: Deep Vert Crouch -> Massive 900-Degree Mid-Air Indy Grab Spin -> Stomp Landing!
                if (u < 0.18f) {
                    float ct = u / 0.18f;
                    p.hipY = -0.22f * ct;
                    p.chestPitch = 0.34f * ct;
                    p.lHipPitch = 0.55f * ct; p.rHipPitch = 0.55f * ct;
                    p.lKneeBend = 1.05f * ct; p.rKneeBend = 1.05f * ct;
                    p.lShRoll = -0.62f; p.rShRoll = 0.62f;
                    p.lShPitch = -0.55f; p.rShPitch = -0.55f;
                } else if (u < 0.78f) {
                    // HUGE VERT AIR + TUCKED INDY BOARD GRAB + 900° SPIN
                    float at = (u - 0.18f) / 0.60f;
                    float air = (float) Math.sin(at * pi);
                    p.hipY = 0.96f * air;
                    p.spinY = at * pi * 5.0f; // 900 degrees (2.5 full revolutions!)
                    p.hipRoll = 0.36f * air;
                    p.chestPitch = 0.42f * air;
                    p.lHipRoll = -0.35f; p.rHipRoll = 0.38f;
                    p.lHipPitch = 1.25f * air; p.rHipPitch = 1.10f * air;
                    p.lKneeBend = 1.65f * air; p.rKneeBend = 1.50f * air;
                    // Left hand reaches down to grab skateboard rail, right arm flung wide for style balance!
                    p.lShRoll = -0.22f; p.lShPitch = -1.28f * air; p.lElbFlex = 0.45f;
                    p.rShRoll = 1.38f * air; p.rShPitch = -0.55f * air; p.rElbFlex = 0.18f;
                } else {
                    // Clean stomp landing & casual skate carve!
                    float lt = (u - 0.78f) / 0.22f;
                    float absorb = (float) Math.sin(Math.min(1f, lt * 1.8f) * pi);
                    p.hipY = -0.14f * absorb;
                    p.chestPitch = 0.18f * absorb;
                    p.lHipRoll = -0.26f; p.rHipRoll = 0.26f;
                    p.lKneeBend = 0.55f * absorb + 0.20f; p.rKneeBend = 0.55f * absorb + 0.20f;
                    p.lShRoll = -0.78f; p.rShRoll = 0.78f;
                    p.lShPitch = -0.45f; p.rShPitch = -0.45f;
                }
                break;
            }
            case SPECIAL_CROWD_SPINKICK: {
                // Crowd Dojo Duel: Crowd fan rushes in & spin-kicks dancer FLAT OVER -> Snappy Martial Kip-Up -> Blazing 360° Counter Spin-Kick blasting fan skyward!
                if (u < 0.24f) {
                    // Spots charging crowd martial artist, shifts sideways & raises tight martial guard!
                    float rt = u / 0.24f;
                    p.spinY = -0.52f * rt;
                    p.chestYaw = -0.24f * rt;
                    p.hipY = -0.10f * rt;
                    p.lHipRoll = -0.28f; p.rHipRoll = 0.28f;
                    p.lKneeBend = 0.55f; p.rKneeBend = 0.55f;
                    p.lShRoll = -0.45f; p.rShRoll = 0.45f;
                    p.lShPitch = -1.30f; p.rShPitch = -1.18f;
                    p.lElbFlex = 1.45f; p.rElbFlex = 1.45f;
                } else if (u < 0.48f) {
                    // BAM!! Knocked flat onto back with comical floor bounce!
                    float kt = Math.min(1f, (u - 0.24f) / 0.10f);
                    float bnc = (u > 0.34f && u < 0.44f) ? 0.08f * (float) Math.sin((u - 0.34f) / 0.10f * pi) : 0f;
                    p.hipX = 0.36f * kt;
                    p.hipY = -0.74f * kt + bnc;
                    p.hipPitch = -1.38f * kt;
                    p.hipRoll = 0.24f * kt;
                    p.lHipPitch = 0.72f * kt; p.rHipPitch = 0.50f * kt;
                    p.lKneeBend = 0.92f * kt; p.rKneeBend = 0.72f * kt;
                    p.lShRoll = -1.25f * kt; p.rShRoll = 1.25f * kt;
                    p.lShPitch = -0.45f; p.rShPitch = -0.45f;
                } else if (u < 0.64f) {
                    // SNAPPY MARTIAL KIP-UP! Kicks legs skyward & springs explosively onto both feet!
                    float gt = (u - 0.48f) / 0.16f;
                    float spring = (float) Math.sin(gt * pi);
                    float up = gt * gt * (3f - 2f * gt);
                    p.hipX = 0.36f * (1f - up) - 0.10f * up;
                    p.hipY = -0.74f * (1f - up) + 0.38f * spring;
                    p.hipPitch = -1.38f * (1f - up) + 0.35f * spring;
                    p.hipRoll = 0.24f * (1f - up);
                    p.lHipPitch = 1.25f * spring + 0.22f; p.rHipPitch = 1.25f * spring + 0.22f;
                    p.lKneeBend = 1.10f * spring + 0.35f; p.rKneeBend = 1.10f * spring + 0.35f;
                    p.lShPitch = -1.65f * spring - 0.65f; p.rShPitch = -1.65f * spring - 0.65f;
                    p.lElbFlex = 1.15f; p.rElbFlex = 1.15f;
                } else if (u < 0.86f) {
                    // BLAZING COUNTER 360° FLYING TORNADO SPIN-KICK knocking the crowd fan tumbling sky-high!
                    float st = (u - 0.64f) / 0.22f;
                    float air = (float) Math.sin(st * pi);
                    p.hipX = -0.10f - 0.26f * air;
                    p.hipY = 0.56f * air;
                    p.spinY = st * pi * 2.0f;
                    p.chestPitch = -0.22f * air;
                    p.hipRoll = -0.32f * air;
                    p.rHipRoll = 0.72f * air; p.rHipPitch = 1.42f * air; p.rKneeBend = 0.08f;
                    p.lHipPitch = 0.52f * air; p.lKneeBend = 1.32f * air;
                    p.lShRoll = -1.05f; p.rShRoll = 1.05f;
                    p.lShPitch = -1.15f; p.rShPitch = -1.15f;
                } else {
                    // Cool martial dust-off & respectful fist-palm salute!
                    float bt = (u - 0.86f) / 0.14f;
                    float sw = (float) Math.sin(bt * pi * 2f);
                    p.hipX = -0.10f * (1f - bt);
                    p.chestPitch = 0.16f * (float) Math.sin(bt * pi);
                    p.rShRoll = -0.25f; p.rShPitch = -1.18f + 0.18f * sw; p.rElbFlex = 1.55f;
                    p.lShRoll = -0.38f; p.lShPitch = -0.55f; p.lElbFlex = 0.95f;
                }
                break;
            }
            case SPECIAL_CROWD_OLLIE: {
                // Crowd Ollie Over Fan: Rides left on 3D Skateboard -> Deep Coiled Crouch -> MASSIVE High-Flying Kickflip/Indy-Grab 360° RIGHT OVER Tucked Fan -> Stomped Landing + Mid-Air High-Five!!
                if (u < 0.24f) {
                    // Glides left in sideways skater stance & coils deep over the tail ready to pop!
                    float ct = u / 0.24f;
                    float ease = ct * ct * (3f - 2f * ct);
                    float coil = Math.max(0f, (ct - 0.35f) / 0.65f);
                    p.hipX = -0.88f * ease;
                    p.hipY = -0.24f * coil;
                    p.spinY = 1.28f * ease; // Authentic sideways skate stance facing right toward the fan!
                    p.chestPitch = 0.36f * coil;
                    p.headYaw = -0.65f * ease; // Looking straight ahead over front shoulder at the crouching fan!
                    p.lHipRoll = -0.24f; p.rHipRoll = 0.24f;
                    p.lHipPitch = 0.55f * coil; p.rHipPitch = 0.50f * coil;
                    p.lKneeBend = 1.15f * coil; p.rKneeBend = 1.18f * coil;
                    p.lShRoll = -0.65f * coil; p.rShRoll = 0.65f * coil;
                    p.lShPitch = -0.35f * coil; p.rShPitch = 0.48f * coil;
                    p.lElbFlex = 0.65f; p.rElbFlex = 0.72f;
                } else if (u < 0.66f) {
                    // EXPLOSIVE OLLIE POP -> SOARING 1.42m HIGH INDY-GRAB + 360° SPIN WIDE OVER THE CROUCHED FAN!!
                    float jt = (u - 0.24f) / 0.42f;
                    float jArc = (float) Math.sin(jt * pi);
                    float easeX = jt * jt * (3f - 2f * jt);
                    float grab = (float) Math.sin(Math.min(1f, Math.max(0f, (jt - 0.14f) / 0.72f)) * pi);
                    p.hipX = -0.88f + 1.72f * (0.65f * jt + 0.35f * easeX); // Silky wide horizontal flight cleanly clearing the fan!
                    p.hipY = -0.24f * (1f - Math.min(1f, jt * 5f)) + 1.12f * jArc;
                    // Silky smoothstep 360° air spin starting right after the snap pop!
                    float spinT = Math.min(1f, Math.max(0f, (jt - 0.10f) / 0.78f));
                    float spinEase = spinT * spinT * (3f - 2f * spinT);
                    p.spinY = 1.28f + spinEase * pi * 2.0f;
                    p.hipRoll = 0.28f * jArc;
                    p.chestPitch = 0.30f * grab;
                    // Deep tucked skater knees pulled high above the tucked fan!
                    p.lHipRoll = -0.26f; p.rHipRoll = 0.26f;
                    p.lHipPitch = 1.38f * jArc; p.rHipPitch = 1.28f * jArc;
                    p.lKneeBend = 1.82f * jArc; p.rKneeBend = 1.70f * jArc;
                    // Left hand reaches down for stylish Indy Grab; right arm flings high for style!
                    p.lShRoll = -0.28f; p.lShPitch = -1.05f * grab; p.lElbFlex = 0.35f;
                    p.rShRoll = 1.38f * jArc; p.rShPitch = -1.72f * jArc; p.rElbFlex = 0.22f;
                } else if (u < 0.75f) {
                    // STOMPED LANDING on the right side absorbing impact with knees!
                    float lt = (u - 0.66f) / 0.09f;
                    float squat = (float) Math.sin(lt * pi);
                    p.hipX = 0.84f - 0.14f * lt;
                    p.hipY = -0.24f * squat;
                    p.spinY = 1.28f * (1f - lt) - 0.72f * lt;
                    p.chestPitch = 0.32f * squat;
                    p.lHipRoll = -0.24f; p.rHipRoll = 0.24f;
                    p.lKneeBend = 1.15f * squat + 0.25f; p.rKneeBend = 1.15f * squat + 0.25f;
                    p.lShRoll = -1.05f * squat; p.rShRoll = 1.05f * squat;
                    p.lShPitch = -0.45f; p.rShPitch = -0.45f;
                } else if (u < 0.90f) {
                    // GLIDES IN & LEAPS FOR AN ALIGNED MID-AIR HIGH-FIVE WITH THE HYPED FAN!!
                    float ht = (u - 0.75f) / 0.15f;
                    float jmp = (float) Math.sin(ht * pi);
                    p.hipX = 0.70f * (1f - ht) + 0.34f * ht;
                    p.hipY = 0.36f * jmp;
                    p.spinY = -0.78f; // Facing left toward the jumping fan!
                    p.chestPitch = -0.14f * jmp;
                    p.lHipRoll = -0.20f; p.rHipRoll = 0.20f;
                    p.lKneeBend = 0.55f * jmp; p.rKneeBend = 0.55f * jmp;
                    // Left hand reaches across & high to slap the fan's raised right palm!
                    p.lShRoll = -0.68f * jmp; p.lShPitch = -2.42f * jmp; p.lElbFlex = 0.18f;
                    p.rShRoll = 0.85f * jmp; p.rShPitch = -1.55f * jmp; p.rElbFlex = 0.35f;
                } else {
                    // Smooth return glide back to center dance mark!
                    float et = (u - 0.90f) / 0.10f;
                    float ease = et * et * (3f - 2f * et);
                    p.hipX = 0.34f * (1f - ease);
                    p.spinY = -0.78f * (1f - ease);
                }
                break;
            }
            case SPECIAL_CROWD_ZAP_FLOAT: {
                // Crowd Telekinetic Levitation: Charges glowing psychic orbs -> Sweeps fan orbiting wildly overhead on crackling beams -> Snaps fingers to drop them + Smug Bow!
                if (u < 0.22f) {
                    // Turns toward curious fan & coils down charging energy orbs in both hands!
                    float ct = u / 0.22f;
                    p.spinY = -0.72f * ct;
                    p.hipY = -0.14f * ct;
                    p.chestPitch = 0.18f * ct;
                    p.lKneeBend = 0.52f * ct; p.rKneeBend = 0.52f * ct;
                    p.lShRoll = -0.35f * ct; p.rShRoll = 0.35f * ct;
                    p.lShPitch = -1.18f * ct; p.rShPitch = -1.18f * ct;
                    p.lElbFlex = 1.15f * ct; p.rElbFlex = 1.15f * ct;
                } else if (u < 0.74f) {
                    // TELEKINETIC CONDUCTOR! Rises slightly & dynamically steers the orbiting fan with glowing hands!
                    float zt = (u - 0.22f) / 0.52f;
                    float steer = (float) Math.sin(zt * pi * 2.0f);
                    float lift = (float) Math.sin(zt * pi);
                    p.spinY = -0.72f + 0.36f * steer;
                    p.hipY = 0.12f * lift;
                    p.chestPitch = -0.18f * lift;
                    p.headPitch = -0.32f * lift;
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lKneeBend = 0.28f; p.rKneeBend = 0.28f;
                    p.lShRoll = -0.58f + 0.28f * steer; p.rShRoll = 0.58f + 0.28f * steer;
                    p.lShPitch = -1.88f + 0.34f * steer; p.rShPitch = -1.96f - 0.34f * steer;
                    p.lElbFlex = 0.30f; p.rElbFlex = 0.30f;
                    p.lWristPitch = -0.62f; p.rWristPitch = -0.62f;
                } else if (u < 0.84f) {
                    // SHARP SNAP DROP! Slashes both hands downward cutting the levitation beam!
                    float st = (u - 0.74f) / 0.10f;
                    p.spinY = -0.72f * (1f - st * 0.5f);
                    p.hipY = -0.10f * (float) Math.sin(st * pi);
                    p.chestPitch = 0.18f * (float) Math.sin(st * pi);
                    p.lShRoll = -0.75f; p.rShRoll = 0.75f;
                    p.lShPitch = -1.85f * (1f - st) + 0.25f * st;
                    p.rShPitch = -1.85f * (1f - st) + 0.25f * st;
                } else {
                    // Smug magician flourish bow!
                    float bt = (u - 0.84f) / 0.16f;
                    float bow = (float) Math.sin(bt * pi);
                    p.spinY = -0.36f * (1f - bt);
                    p.chestPitch = 0.38f * bow;
                    p.lShRoll = -1.05f * bow; p.rShRoll = 0.25f;
                    p.lShPitch = -0.65f * bow; p.rShPitch = -0.95f * bow;
                    p.rElbFlex = 1.35f * bow;
                }
                break;
            }
            case SPECIAL_CROWD_CHESTBUMP: {
                // Crowd Mega Chest-Bump: Turns & Charges Fan -> EXPLOSIVE Mid-Air Chest-to-Chest Collision -> Comical Backward Rocket Launch -> Synchronized Double Fist-Pumps!!
                if (u < 0.28f) {
                    // Turns left toward charging fan, backs up slightly then sprints in & LEAPS chest-first!
                    float rt = u / 0.28f;
                    float jump = (rt > 0.55f) ? (float) Math.sin((rt - 0.55f) / 0.45f * pi * 0.65f) : 0f;
                    p.spinY = -1.38f * Math.min(1f, rt * 2.5f); // Faces straight at the charging fan!
                    p.hipX = (rt < 0.45f) ? (0.42f * (rt / 0.45f)) : (0.42f * (1f - (rt - 0.45f) / 0.55f) - 0.04f);
                    p.hipY = 0.40f * jump;
                    p.chestPitch = -0.28f * jump; // Chest puffed boldly forward!
                    p.lHipPitch = 0.35f * jump; p.rHipPitch = 0.25f * jump;
                    p.lKneeBend = 0.55f * jump + 0.22f; p.rKneeBend = 0.55f * jump + 0.22f;
                    p.lShRoll = -1.22f * rt; p.rShRoll = 1.22f * rt;
                    p.lShPitch = 0.42f * jump; p.rShPitch = 0.42f * jump; // Arms thrown wide back!
                } else if (u < 0.64f) {
                    // BOING!! BLASTED COMICALLY BACKWARD THROUGH THE AIR WITH PINWHEELING ARMS!!
                    float bt = (u - 0.28f) / 0.36f;
                    float bArc = (float) Math.sin(bt * pi);
                    float pin = (float) Math.sin(bt * pi * 3.0f);
                    p.spinY = -1.38f * (1f - Math.min(1f, Math.max(0f, (bt - 0.65f) / 0.35f)));
                    p.hipX = -0.04f + 0.80f * (float) Math.sin(Math.min(1f, bt * 1.15f) * pi * 0.5f);
                    p.hipY = 0.44f * bArc;
                    p.chestPitch = -0.56f * bArc; // Dramatic comic knockback arch!
                    p.headPitch = -0.35f * bArc;
                    p.lHipPitch = 0.85f * bArc; p.rHipPitch = 0.62f * bArc;
                    p.lKneeBend = 0.45f * bArc; p.rKneeBend = 0.65f * bArc;
                    p.lShRoll = -1.35f; p.rShRoll = 1.35f;
                    p.lShPitch = -1.25f + 0.62f * pin; p.rShPitch = -1.25f - 0.62f * pin;
                } else {
                    // Slides cleanly back to center throwing HUGE hyped double fist-pumps!
                    float ft = (u - 0.64f) / 0.36f;
                    float ease = ft * ft * (3f - 2f * ft);
                    float pump = (float) Math.abs(Math.sin(ft * pi * 2.0f));
                    p.hipX = 0.76f * (1f - ease);
                    p.hipY = 0.16f * pump;
                    p.chestPitch = -0.12f * pump;
                    p.lHipRoll = -0.24f; p.rHipRoll = 0.24f;
                    p.lKneeBend = 0.36f * (1f - pump); p.rKneeBend = 0.36f * (1f - pump);
                    p.lShRoll = -0.72f; p.rShRoll = 0.72f;
                    p.lShPitch = -1.85f - 0.58f * pump; p.rShPitch = -1.85f - 0.58f * pump;
                    p.lElbFlex = 0.68f * (1f - pump) + 0.18f; p.rElbFlex = 0.68f * (1f - pump) + 0.18f;
                }
                break;
            }
            case SPECIAL_CROWD_DANCEOFF: {
                // Crowd Call-and-Response Dance Battle: Challenge Point -> Fan Solo (Hero nods impressed) -> Hero Counter-Solo Flashy Spin & Drop -> Synced Groove -> Aligned Mid-Air High-Five!!
                float bounce = (float) Math.abs(Math.sin(beat * pi * 2f));
                if (u < 0.16f) {
                    // Spots challenging fan & points cheeky "You're on!" finger guns!
                    float ct = u / 0.16f;
                    p.spinY = -0.45f * ct;
                    p.hipY = 0.08f * bounce;
                    p.lShRoll = -0.65f; p.lShPitch = -1.48f * ct; p.lElbFlex = 0.22f;
                    p.rShRoll = 0.45f; p.rShPitch = -0.85f * ct; p.rElbFlex = 1.15f;
                } else if (u < 0.38f) {
                    // FAN'S SOLO TURN! Hero crosses arms coolly, leans back & nods impressed to the beat!
                    float wt = (u - 0.16f) / 0.22f;
                    float nod = (float) Math.sin(wt * pi * 2.0f);
                    p.spinY = -0.52f;
                    p.hipX = 0.20f;
                    p.hipRoll = 0.14f * nod;
                    p.chestPitch = -0.14f;
                    p.headPitch = 0.22f * Math.abs(nod);
                    p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                    p.lKneeBend = 0.25f + 0.15f * Math.abs(nod); p.rKneeBend = 0.25f;
                    // Cool crossed-arms stance!
                    p.lShRoll = 0.22f; p.rShRoll = -0.22f;
                    p.lShPitch = -0.85f; p.rShPitch = -0.85f;
                    p.lElbFlex = 1.75f; p.rElbFlex = 1.75f;
                } else if (u < 0.62f) {
                    // HERO'S COUNTER-SOLO! Smooth stylish 360° jump-kick into a slick low freeze drop!!
                    float st = (u - 0.38f) / 0.24f;
                    p.hipX = 0.20f * (1f - st);
                    if (st < 0.65f) {
                        float sp = st / 0.65f;
                        float spEase = sp * sp * (3f - 2f * sp);
                        float air = (float) Math.sin(sp * pi);
                        p.hipY = 0.38f * air;
                        p.spinY = spEase * pi * 2.0f; // Silky readable 360° battle spin!
                        p.rHipPitch = 1.12f * air; p.rKneeBend = 0.22f;
                        p.lKneeBend = 0.92f * air;
                        p.lShRoll = -1.25f; p.rShRoll = 1.25f;
                        p.lShPitch = -1.65f; p.rShPitch = -1.65f;
                    } else {
                        // Slick deep knee-drop freeze pose!
                        float dt = (st - 0.65f) / 0.35f;
                        p.hipY = -0.34f * Math.min(1f, dt * 2.2f);
                        p.hipRoll = -0.26f;
                        p.lHipRoll = -0.42f; p.rHipRoll = 0.42f;
                        p.lKneeBend = 1.45f; p.rKneeBend = 1.15f;
                        p.lShRoll = -1.15f; p.rShRoll = 0.95f;
                        p.lShPitch = -2.15f; p.rShPitch = -0.45f;
                    }
                } else if (u < 0.76f) {
                    // SYNCED DUO GROOVE! Smooth funky shoulder pops & sway side-by-side!
                    float gt = (u - 0.62f) / 0.14f;
                    float sway = (float) Math.sin(gt * pi * 2.0f);
                    p.hipX = -0.08f * gt + 0.10f * sway;
                    p.hipY = 0.10f * bounce;
                    p.hipRoll = 0.28f * sway;
                    p.lShRoll = -0.92f; p.rShRoll = 0.92f;
                    p.lShPitch = -1.45f - 0.55f * sway; p.rShPitch = -1.45f + 0.55f * sway;
                    p.lElbFlex = 0.55f; p.rElbFlex = 0.55f;
                } else if (u < 0.90f) {
                    // TRUE ALIGNED JUMPING HIGH-FIVE WITH FAN!
                    float ht = (u - 0.76f) / 0.14f;
                    float jmp = (float) Math.sin(ht * pi);
                    p.hipX = -0.10f;
                    p.spinY = -0.68f; // Angled right toward fan!
                    p.hipY = 0.38f * jmp;
                    p.lKneeBend = 0.52f * jmp; p.rKneeBend = 0.52f * jmp;
                    p.lShRoll = -0.68f * jmp; p.lShPitch = -2.42f * jmp; p.lElbFlex = 0.18f;
                    p.rShRoll = 0.72f * jmp; p.rShPitch = -1.65f * jmp; p.rElbFlex = 0.35f;
                } else {
                    float et = (u - 0.90f) / 0.10f;
                    p.hipX = -0.10f * (1f - et);
                    p.spinY = -0.68f * (1f - et);
                }
                break;
            }
            case SPECIAL_HOTDOG_SQUIRT: {
                // Hotdog Man Exclusive: Whip out Giant Ketchup & Mustard Bottles -> Hold BOTH Overhead & Pump/Squirt All Over Himself!
                float bounce = (float) Math.abs(Math.sin(beat * pi * 2f));
                if (u < 0.16f) {
                    // Proud reveal holding both giant squeeze bottles forward
                    float rt = u / 0.16f;
                    p.hipY = -0.05f * rt;
                    p.lHipPitch = 0.14f; p.rHipPitch = 0.14f;
                    p.lKneeBend = 0.28f; p.rKneeBend = 0.28f;
                    p.lShRoll = -0.35f * rt; p.rShRoll = 0.35f * rt;
                    p.lShPitch = -1.10f * rt; p.rShPitch = -1.10f * rt;
                    p.lElbFlex = 0.85f * rt; p.rElbFlex = 0.85f * rt;
                } else if (u < 0.86f) {
                    // OVERHEAD CONDIMENT SHOWER! Both hands high above his hot dog head, rapidly pumping/squeezing!
                    float st = (u - 0.16f) / 0.70f;
                    float pump = (float) Math.sin(st * pi * 14f);
                    float wiggle = (float) Math.sin(st * pi * 6f);
                    p.hipX = 0.12f * wiggle;
                    p.hipY = -0.06f + 0.08f * Math.abs(pump);
                    p.hipRoll = 0.18f * wiggle;
                    p.chestPitch = -0.16f - 0.06f * pump;
                    p.headPitch = -0.24f;
                    p.headRoll = 0.16f * wiggle;
                    p.lHipPitch = 0.16f + 0.08f * bounce; p.rHipPitch = 0.16f + 0.08f * bounce;
                    p.lKneeBend = 0.32f; p.rKneeBend = 0.32f;
                    // Raise arms wide & high OVER the tall inflatable hot dog dome, wrists angled inward/down!
                    p.lShRoll = -0.52f + 0.14f * pump;
                    p.rShRoll =  0.52f - 0.14f * pump;
                    p.lShPitch = -2.62f + 0.16f * pump;
                    p.rShPitch = -2.62f - 0.16f * pump;
                    p.lShTwist =  0.45f;
                    p.rShTwist = -0.45f;
                    p.lElbFlex = 1.05f + 0.22f * pump;
                    p.rElbFlex = 1.05f - 0.22f * pump;
                    p.lWristPitch = -0.35f + 0.25f * pump;
                    p.rWristPitch = -0.35f - 0.25f * pump;
                } else {
                    // Proud drenched victory pose!
                    float vt = (u - 0.86f) / 0.14f;
                    float pop = (float) Math.sin(vt * pi);
                    p.hipY = 0.14f * pop;
                    p.lShRoll = -0.95f; p.rShRoll = 0.95f;
                    p.lShPitch = -1.65f; p.rShPitch = -1.65f;
                    p.lElbFlex = 0.45f; p.rElbFlex = 0.45f;
                }
                break;
            }
            case SPECIAL_SNOWMAN_CARROT: {
                // Snowman Exclusive: Plucks his 3D carrot nose -> chomps/eats it -> grumpy shrug -> real crowd fan sprints up & sticks a brand-new carrot on him!
                if (u < 0.16f) {
                    // Reach right twig-hand up to grab his carrot nose!
                    float t = u / 0.16f;
                    p.rShRoll = 0.22f * t;
                    p.rShPitch = -1.65f * t;
                    p.rShTwist = -0.58f * t;
                    p.rElbFlex = 1.68f * t;
                    p.headPitch = -0.08f * t;
                } else if (u < 0.44f) {
                    // Pluck carrot off & CHOMP IT IN 3 BIG BITES with head tilted back!
                    float ct = (u - 0.16f) / 0.28f;
                    float chomp = (float) Math.abs(Math.sin(ct * pi * 3.0f));
                    p.headPitch = -0.30f + 0.24f * chomp;
                    p.chestPitch = -0.10f;
                    p.rShRoll = 0.24f;
                    p.rShPitch = -1.52f - 0.16f * chomp;
                    p.rShTwist = -0.55f;
                    p.rElbFlex = 1.65f + 0.18f * chomp;
                    p.lShRoll = -0.38f; p.lShPitch = -0.42f; p.lElbFlex = 0.85f;
                } else if (u < 0.68f) {
                    // Grumpy "where did my nose go?!" arms-out shrug while real crowd fan sprints onstage with a fresh carrot!
                    float st = (u - 0.44f) / 0.24f;
                    p.headYaw = 0.35f * (float) Math.sin(st * pi * 2.0f);
                    p.headRoll = 0.18f * (float) Math.sin(st * pi);
                    p.lShRoll = -0.82f; p.rShRoll = 0.82f;
                    p.lShPitch = -0.95f; p.rShPitch = -0.95f;
                    p.lElbFlex = 1.15f; p.rElbFlex = 1.15f;
                } else if (u < 0.80f) {
                    // Crowd fan jams the brand-new carrot right onto Snowman's face — slight comic recoil!
                    float jt = (u - 0.68f) / 0.12f;
                    float pop = (float) Math.sin(jt * pi);
                    p.headPitch = -0.22f * pop;
                    p.chestPitch = -0.14f * pop;
                    p.headYaw = -0.32f * (1f - jt);
                    p.lShRoll = -0.65f; p.rShRoll = 0.65f;
                    p.lShPitch = -0.65f; p.rShPitch = -0.65f;
                    p.lElbFlex = 0.95f; p.rElbFlex = 0.95f;
                } else {
                    // Mean, proud triumphant Snowman victory flex with his fresh new carrot!
                    float vt = (u - 0.80f) / 0.20f;
                    float jmp = (float) Math.sin(vt * pi);
                    p.hipY = 0.14f * jmp;
                    p.chestPitch = -0.12f;
                    p.lShRoll = -1.05f; p.rShRoll = 1.05f;
                    p.lShPitch = -1.85f; p.rShPitch = -1.85f;
                    p.lElbFlex = 1.35f; p.rElbFlex = 1.35f;
                }
                break;
            }
            case SPECIAL_CORGI_TURKEY: {
                // Corgi Exclusive: Pulls out a GIANT roasted 3D turkey leg, holds it with BOTH cute paws & happily chomps it down!
                float bounce = (float) Math.abs(Math.sin(beat * pi * 2f));
                if (u < 0.16f) {
                    // Excited little doggy hop pulling out the huge turkey drumstick!
                    float t = u / 0.16f;
                    p.hipY = 0.14f * (float) Math.sin(t * pi);
                    p.lShRoll = -0.18f; p.rShRoll = 0.18f;
                    p.lShPitch = -1.25f * t; p.rShPitch = -1.25f * t;
                    p.lShTwist = 0.72f; p.rShTwist = -0.72f;
                    p.lElbFlex = 1.35f * t; p.rElbFlex = 1.35f * t;
                } else if (u < 0.80f) {
                    // Joyous 4-bite Turkey Leg chomp-fest! Head bobs eagerly into the drumstick while paws hold it tight!
                    float ct = (u - 0.16f) / 0.64f;
                    float chomp = (float) Math.abs(Math.sin(ct * pi * 4.0f));
                    float wiggle = (float) Math.sin(ct * pi * 6.0f);
                    p.hipX = 0.08f * wiggle;
                    p.hipY = 0.05f * bounce;
                    p.hipRoll = 0.16f * wiggle;
                    p.chestPitch = 0.10f + 0.10f * chomp;
                    p.headPitch = 0.24f + 0.20f * chomp;
                    p.headRoll = 0.18f * wiggle;
                    p.lHipPitch = 0.16f; p.rHipPitch = 0.16f;
                    p.lKneeBend = 0.34f; p.rKneeBend = 0.34f;
                    // Both paws cradling the giant drumstick right in front of his corgi snout!
                    p.lShRoll = -0.14f; p.rShRoll = 0.14f;
                    p.lShPitch = -1.32f - 0.14f * chomp; p.rShPitch = -1.32f - 0.14f * chomp;
                    p.lShTwist = 0.85f; p.rShTwist = -0.85f;
                    p.lElbFlex = 1.62f; p.rElbFlex = 1.62f;
                } else {
                    // Happy satisfied corgi hop & double-paw celebration!
                    float vt = (u - 0.80f) / 0.20f;
                    float jmp = (float) Math.sin(vt * pi);
                    p.hipY = 0.22f * jmp;
                    p.headPitch = -0.18f;
                    p.lShRoll = -0.78f; p.rShRoll = 0.78f;
                    p.lShPitch = -2.25f; p.rShPitch = -2.25f;
                    p.lElbFlex = 0.45f; p.rElbFlex = 0.45f;
                }
                break;
            }
            case SPECIAL_CORGI_SPLOOT: {
                // Corgi Exclusive: Iconic ADORABLE CORGI "SPLOOT" — flops flat on tummy with stubby hind legs kicked straight back & wiggling!!
                if (u < 0.16f) {
                    float t = u / 0.16f;
                    float s = t * t * (3f - 2f * t);
                    p.spinY = 0.95f * s; // 3/4 side-front angle so camera sees BOTH cute face & splooted back drumsticks!
                    p.hipPitch = 1.50f * s;
                    p.hipY = -0.76f * s;
                    p.chestPitch = -0.45f * s;
                    p.headPitch = -0.72f * s;
                    p.lShPitch = -1.35f * s; p.rShPitch = -1.35f * s;
                } else if (u < 0.84f) {
                    float st = (u - 0.16f) / 0.68f;
                    float wig = (float) Math.sin(st * pi * 8.0f);
                    float footKick = (float) Math.sin(st * pi * 10.0f);
                    // Classic Corgi Sploot silhouette: belly flat on dance floor, chest & cute face propped up looking at camera,
                    // stubby back legs stretched STRAIGHT BACK flat with toes pointed & wiggling!
                    p.spinY = 0.95f + 0.18f * (float) Math.sin(st * pi * 2.0f);
                    p.hipPitch = 1.50f;
                    p.hipY = -0.76f;
                    p.hipRoll = 0.14f * wig;
                    p.chestPitch = -0.58f;
                    p.headPitch = -0.76f;
                    p.headYaw = -0.72f; // Looks adorably right at the camera!
                    p.headRoll = 0.24f * (float) Math.sin(st * pi * 3.0f); // Cute curious dog head-tilt!
                    // Front paws resting cutely forward on the floor!
                    p.lShRoll = -0.22f; p.rShRoll = 0.22f;
                    p.lShPitch = -1.42f; p.rShPitch = -1.42f;
                    p.lElbFlex = 0.35f; p.rElbFlex = 0.35f;
                    // Signature STRAIGHT-BACK SPLOOT HIND LEGS with subtle happy paw wiggles!
                    p.lHipRoll = -0.14f; p.rHipRoll = 0.14f;
                    p.lHipPitch = -0.06f + 0.14f * Math.max(0f, footKick);
                    p.rHipPitch = -0.06f + 0.14f * Math.max(0f, -footKick);
                    p.lKneeBend = 0.08f + 0.16f * Math.max(0f, footKick);
                    p.rKneeBend = 0.08f + 0.16f * Math.max(0f, -footKick);
                    p.lFootLift = 0.85f; p.rFootLift = 0.85f;
                } else {
                    float t = (u - 0.84f) / 0.16f;
                    float s = 1f - t * t * (3f - 2f * t);
                    p.spinY = 0.95f * s;
                    p.hipPitch = 1.50f * s;
                    p.hipY = -0.76f * s + 0.18f * (float) Math.sin(t * pi);
                    p.chestPitch = -0.40f * s;
                }
                break;
            }
            case SPECIAL_CORGI_BELLYRUB: {
                // Corgi Crowd Special: Flops happily onto his BACK -> Real crowd fan sprints up & gives him vigorous BELLY RUBS while his hind leg thumps wildly!!
                if (u < 0.16f) {
                    float t = u / 0.16f;
                    float s = t * t * (3f - 2f * t);
                    p.hipPitch = -1.52f * s;
                    p.hipY = -0.72f * s;
                    p.spinY = 0.35f * s;
                    p.lShPitch = -1.15f * s; p.rShPitch = -1.15f * s;
                    p.lElbFlex = 1.35f * s; p.rElbFlex = 1.35f * s;
                } else if (u < 0.84f) {
                    float bt = (u - 0.16f) / 0.68f;
                    boolean beingRubbed = (u >= 0.30f && u <= 0.76f);
                    float thump = beingRubbed ? (float) Math.sin(bt * pi * 26.0f) : (float) Math.sin(bt * pi * 6.0f);
                    float wriggle = (float) Math.sin(bt * pi * 10.0f);
                    // Lying blissfully belly-up on his back on the dance floor!
                    p.hipPitch = -1.52f;
                    p.hipY = -0.72f;
                    p.spinY = 0.35f;
                    p.hipRoll = 0.16f * wriggle;
                    p.chestRoll = -0.14f * wriggle;
                    p.headPitch = 0.38f;
                    p.headRoll = 0.22f * wriggle;
                    // Cute curled-up doggy front paws waving happily in the air!
                    p.lShRoll = -0.42f; p.rShRoll = 0.42f;
                    p.lShPitch = -1.22f + 0.20f * wriggle; p.rShPitch = -1.22f - 0.20f * wriggle;
                    p.lElbFlex = 1.65f; p.rElbFlex = 1.65f;
                    // Ecstatic rapid hind-leg "belly rub sweet-spot" thumping kick!!
                    p.lHipRoll = -0.32f; p.rHipRoll = 0.32f;
                    p.lHipPitch = 0.65f + 0.42f * thump;
                    p.rHipPitch = 0.65f - 0.18f * thump;
                    p.lKneeBend = 1.15f + 0.55f * thump;
                    p.rKneeBend = 1.25f;
                } else {
                    float t = (u - 0.84f) / 0.16f;
                    float s = 1f - t * t * (3f - 2f * t);
                    p.hipPitch = -1.52f * s;
                    p.hipY = -0.72f * s + 0.20f * (float) Math.sin(t * pi);
                    p.spinY = 0.35f * s;
                }
                break;
            }
            case SPECIAL_GINGY_MILK: {
                // Gingy Exclusive: Giant 3D Glass of Cold Milk pops up IN FRONT of him (z = +0.56m) ->
                // Gingy spots it, launches into a joyful swan-dive INTO the milk -> massive splash -> hops back out!
                if (u < 0.22f) {
                    // Spots the giant milk glass in front of him, crouches eagerly & winds arms back for a dive!
                    float t = u / 0.22f;
                    float wig = (float) Math.sin(t * pi * 3.0f);
                    p.hipZ = -0.06f * t;
                    p.hipY = -0.22f * t;
                    p.hipRoll = 0.12f * wig;
                    p.chestPitch = 0.34f * t;
                    p.headPitch = -0.18f * t;
                    p.lHipPitch = 0.44f * t; p.rHipPitch = 0.44f * t;
                    p.lKneeBend = 0.85f * t; p.rKneeBend = 0.85f * t;
                    // Arms swept back ready to launch forward!
                    p.lShRoll = -0.35f; p.rShRoll = 0.35f;
                    p.lShPitch = 0.72f * t; p.rShPitch = 0.72f * t;
                    p.lElbFlex = 0.35f; p.rElbFlex = 0.35f;
                } else if (u < 0.46f) {
                    // Clean forward diving arc UP over the rim and HEADFIRST INTO the giant glass of milk at z = +0.56m!
                    float t = (u - 0.22f) / 0.24f;
                    float jumpArc = (float) Math.sin(t * pi);
                    p.hipZ = -0.06f + 0.62f * t; // Smoothly travels straight into glass center (+0.56m)
                    p.hipY = 0.96f * jumpArc - 0.30f * t;
                    // Graceful swan-dive forward pitch arching over the rim & plunging headfirst into the milk!
                    p.hipPitch = 2.45f * (float) Math.sin(t * pi * 0.65f);
                    p.chestPitch = -0.28f * jumpArc;
                    p.headPitch = -0.35f * jumpArc;
                    // Arms outstretched straight ahead in classic diving form!
                    p.lShRoll = -0.14f; p.rShRoll = 0.14f;
                    p.lShPitch = -2.85f; p.rShPitch = -2.85f;
                    p.lElbFlex = 0.12f; p.rElbFlex = 0.12f;
                    p.lHipPitch = -0.18f; p.rHipPitch = -0.18f;
                    p.lKneeBend = 0.15f; p.rKneeBend = 0.15f;
                } else if (u < 0.72f) {
                    // SPLASH!! Pops right back upright inside the milk glass at z = +0.56m, bobbing happily & waving arms!
                    float mt = (u - 0.46f) / 0.26f;
                    float bob = (float) Math.sin(mt * pi * 3.0f);
                    float popUp = Math.min(1f, mt * 2.4f);
                    p.hipZ = 0.56f;
                    p.hipY = -0.44f + 0.26f * popUp + 0.08f * bob;
                    p.hipPitch = 0f;
                    p.hipRoll = 0.20f * (float) Math.sin(mt * pi * 4.0f);
                    p.headPitch = -0.18f;
                    p.lShRoll = -0.92f; p.rShRoll = 0.92f;
                    p.lShPitch = -2.35f + 0.24f * bob; p.rShPitch = -2.35f - 0.24f * bob;
                    p.lElbFlex = 0.35f; p.rElbFlex = 0.35f;
                } else {
                    // Hops cleanly UP & BACK out of the glass to his dance spot (z: +0.56 -> 0), shakes off milk & strikes a pose!
                    float vt = (u - 0.72f) / 0.28f;
                    float hopBack = Math.min(1f, vt / 0.62f);
                    float jmp = (float) Math.sin(hopBack * pi);
                    float shake = (vt > 0.62f) ? (float) Math.sin((vt - 0.62f) / 0.38f * pi * 6.0f) : 0f;
                    p.hipZ = 0.56f * (1f - hopBack);
                    p.hipY = -0.18f * (1f - hopBack) + 0.62f * jmp;
                    p.hipPitch = -0.35f * jmp;
                    p.chestRoll = 0.24f * shake;
                    p.headRoll = -0.26f * shake;
                    p.lShRoll = -0.92f; p.rShRoll = 0.92f;
                    p.lShPitch = -2.15f; p.rShPitch = -2.15f;
                    p.lElbFlex = 0.28f; p.rElbFlex = 0.28f;
                }
                break;
            }
            case SPECIAL_GINGY_BITE: {
                // Gingy Crowd Special: Real crowd fan sprints onstage & TAKES A CHOMP out of Gingy -> crumbs fly -> Gingy indignantly shakes fist & pops back whole!!
                if (u < 0.36f) {
                    // Cheerful oblivious gingerbread groove right before the ambush!
                    float sw = (float) Math.sin(beat * pi * 2f);
                    p.hipX = 0.08f * sw;
                    p.hipRoll = 0.16f * sw;
                    p.lShRoll = -0.68f; p.rShRoll = 0.68f;
                    p.lShPitch = -1.25f + 0.30f * sw; p.rShPitch = -1.25f - 0.30f * sw;
                } else if (u < 0.54f) {
                    // CHOMP IMPACT!! Recoils violently sideways in comedic cookie shock!
                    float ct = (u - 0.36f) / 0.18f;
                    float shock = (float) Math.sin(ct * pi);
                    p.hipX = 0.24f * ct;
                    p.hipY = 0.26f * shock;
                    p.hipRoll = -0.45f * shock;
                    p.chestRoll = -0.35f * shock;
                    p.headRoll = 0.42f * shock;
                    p.headPitch = -0.30f * shock;
                    p.lShRoll = -1.15f; p.rShRoll = 1.15f;
                    p.lShPitch = -2.45f; p.rShPitch = -2.45f;
                    p.lElbFlex = 0.25f; p.rElbFlex = 0.25f;
                } else if (u < 0.84f) {
                    // Indignantly clutches bitten shoulder with left hand while furiously shaking right cookie fist at the fleeing crowd member!!
                    float it = (u - 0.54f) / 0.30f;
                    float fistShake = (float) Math.sin(it * pi * 10.0f);
                    p.hipX = 0.24f * (1f - it * 0.65f);
                    p.spinY = -0.55f; // Turning toward the fleeing fan on stage-left!
                    p.chestPitch = 0.18f;
                    p.headYaw = -0.32f;
                    p.headRoll = 0.15f * fistShake;
                    // Right hand clutching bitten shoulder/side
                    p.rShRoll = 0.18f; p.rShPitch = -1.15f; p.rElbFlex = 1.75f;
                    // Left arm shaking cookie fist indignantly!
                    p.lShRoll = -0.45f; p.lShPitch = -2.25f + 0.38f * fistShake; p.lElbFlex = 0.65f + 0.35f * fistShake;
                } else {
                    // Magical frosting-sparkle shake-off! Bite heals right back & Gingy hops back into groove!
                    float rt = (u - 0.84f) / 0.16f;
                    float jmp = (float) Math.sin(rt * pi);
                    p.hipY = 0.28f * jmp;
                    p.spinY = -0.55f * (1f - rt) + 6.283f * rt;
                    p.lShRoll = -0.88f; p.rShRoll = 0.88f;
                    p.lShPitch = -2.15f; p.rShPitch = -2.15f;
                }
                break;
            }
            case SPECIAL_TIMOTHY_SQUISH: {
                // Timothy Termite Exclusive: Looks up in terror -> GIGANTIC 3D FOOT slams down & squishes him paper-flat (handled via non-uniform root scale!) -> pops back up & shakes it off!
                if (u < 0.24f) {
                    // Looks straight UP at the descending giant foot waving his little bug arms in panic!
                    float t = u / 0.24f;
                    float panic = (float) Math.sin(t * pi * 8.0f);
                    p.headPitch = -0.85f * Math.min(1f, t * 2f);
                    p.chestPitch = -0.22f * Math.min(1f, t * 2f);
                    p.hipY = -0.06f * t;
                    p.lShRoll = -0.95f; p.rShRoll = 0.95f;
                    p.lShPitch = -2.55f + 0.32f * panic; p.rShPitch = -2.55f - 0.32f * panic;
                    p.lElbFlex = 0.30f; p.rElbFlex = 0.30f;
                } else if (u < 0.72f) {
                    // SQUISHED PAPER-FLAT! Arms & legs splayed wide like a cartoon pancake!
                    p.hipY = 0f;
                    p.lShRoll = -1.35f; p.rShRoll = 1.35f;
                    p.lShPitch = -1.45f; p.rShPitch = -1.45f;
                    p.lElbFlex = 0.15f; p.rElbFlex = 0.15f;
                    p.lHipRoll = -0.45f; p.rHipRoll = 0.45f;
                } else {
                    // BOING!! Elastic cartoon pop-back-up + dizzy head-shake & triumphant bug pose!
                    float rt = (u - 0.72f) / 0.28f;
                    float jmp = (float) Math.sin(Math.min(1f, rt * 1.45f) * pi);
                    float shake = (float) Math.sin(rt * pi * 6.0f);
                    p.hipY = 0.34f * jmp;
                    p.headRoll = 0.30f * shake * (1f - rt);
                    p.chestRoll = -0.18f * shake * (1f - rt);
                    p.lShRoll = -0.88f; p.rShRoll = 0.88f;
                    p.lShPitch = -2.25f; p.rShPitch = -2.25f;
                    p.lElbFlex = 0.40f; p.rElbFlex = 0.40f;
                }
                break;
            }
            case SPECIAL_TIMOTHY_SPRAY: {
                // Timothy Crowd Special: Real crowd fan sprints onstage blasting giant aerosol BUG SPRAY -> Timothy coughs, fans mist away, flops dramatically on back with kicking bug legs -> pops right back up invincible!
                if (u < 0.26f) {
                    float sw = (float) Math.sin(beat * pi * 2f);
                    p.hipX = 0.08f * sw;
                    p.lShRoll = -0.65f; p.rShRoll = 0.65f;
                    p.lShPitch = -1.25f + 0.25f * sw; p.rShPitch = -1.25f - 0.25f * sw;
                } else if (u < 0.52f) {
                    // Blasted by toxic-green aerosol mist! Frantically fanning both arms in front of his face & coughing!
                    float ct = (u - 0.26f) / 0.26f;
                    float fan = (float) Math.sin(ct * pi * 12.0f);
                    p.hipX = 0.18f * ct;
                    p.chestPitch = -0.18f + 0.24f * Math.abs(fan);
                    p.headPitch = -0.22f + 0.28f * fan;
                    p.headYaw = -0.28f;
                    p.lShRoll = -0.35f + 0.45f * fan; p.rShRoll = 0.35f - 0.45f * fan;
                    p.lShPitch = -1.85f; p.rShPitch = -1.85f;
                    p.lElbFlex = 1.15f + 0.45f * fan; p.rElbFlex = 1.15f - 0.45f * fan;
                } else if (u < 0.78f) {
                    // Dramatic cartoon bug flop onto his back with all legs kicking furiously in the air!!
                    float ft = (u - 0.52f) / 0.26f;
                    float kick = (float) Math.sin(ft * pi * 14.0f);
                    float drop = Math.min(1f, ft * 3.5f);
                    p.hipX = 0.18f;
                    p.hipPitch = -1.52f * drop;
                    p.hipY = -0.64f * drop;
                    p.lHipRoll = -0.28f; p.rHipRoll = 0.28f;
                    p.lHipPitch = 0.75f + 0.48f * kick; p.rHipPitch = 0.75f - 0.48f * kick;
                    p.lKneeBend = 1.15f + 0.45f * kick; p.rKneeBend = 1.15f - 0.45f * kick;
                    p.lShRoll = -0.55f; p.rShRoll = 0.55f;
                    p.lShPitch = -1.35f + 0.35f * kick; p.rShPitch = -1.35f - 0.35f * kick;
                    p.lElbFlex = 1.45f; p.rElbFlex = 1.45f;
                } else {
                    // Pops right back up invincible! Shakes off the bug spray & flexes cheekily!
                    float rt = (u - 0.78f) / 0.22f;
                    float s = 1f - rt * rt * (3f - 2f * rt);
                    float jmp = (float) Math.sin(rt * pi);
                    p.hipX = 0.18f * s;
                    p.hipPitch = -1.52f * s;
                    p.hipY = -0.64f * s + 0.32f * jmp;
                    p.lShRoll = -0.95f; p.rShRoll = 0.95f;
                    p.lShPitch = -2.25f; p.rShPitch = -2.25f;
                }
                break;
            }
            case SPECIAL_FARMER_SPRINKLER: {
                // Farmer Exclusive: Iconic Lawn Sprinkler Dance! Hand behind head + outstretched arm ticking in rhythmic lawn-sprinkler pulses shooting water while sunflowers sprout all around him!
                float bounce = (float) Math.abs(Math.sin(beat * pi * 2.0f));
                if (u < 0.46f) {
                    // Phase 1: Left hand behind head, RIGHT arm extended straight out ticking clockwise (tick-tick-tick-tick-tick -> zip back!)
                    float ph = u / 0.46f;
                    float tickPos;
                    float snapPulse;
                    if (ph < 0.80f) {
                        float stepF = (ph / 0.80f) * 5.0f;
                        int stepI = (int) Math.floor(stepF);
                        float frac = stepF - stepI;
                        // Crisp mechanical lawn-sprinkler tick with brief hold!
                        float smoothStep = Math.min(1f, frac * 3.2f);
                        tickPos = (stepI + smoothStep) / 5.0f;
                        snapPulse = (float) Math.sin(Math.min(1f, frac * 3.5f) * pi);
                    } else {
                        float zip = (ph - 0.80f) / 0.20f;
                        tickPos = 1f - zip;
                        snapPulse = 0.35f;
                    }
                    float yawSweep = 0.62f - tickPos * 1.45f; // Sweeps cleanly across the stage!
                    p.hipY = 0.04f * bounce - 0.05f;
                    p.hipYaw = yawSweep * 0.55f;
                    p.chestYaw = yawSweep * 0.45f;
                    p.headYaw = yawSweep * 0.30f;
                    p.hipRoll = 0.10f * (float) Math.sin(beat * pi * 2.0f);
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    p.lHipPitch = 0.18f + 0.12f * bounce; p.rHipPitch = 0.18f + 0.12f * (1f - bounce);
                    p.lKneeBend = 0.36f + 0.20f * bounce; p.rKneeBend = 0.36f + 0.20f * (1f - bounce);
                    // Left hand tucked cleanly behind head!
                    p.lShRoll = -0.95f; p.lShPitch = -2.28f; p.lShTwist = 0.55f; p.lElbFlex = 1.98f;
                    // Right arm extended straight out pulsing like a lawn sprinkler nozzle!
                    p.rShRoll = 1.46f;
                    p.rShPitch = -0.14f - 0.18f * snapPulse;
                    p.rElbFlex = 0.08f;
                    p.rWristPitch = -0.25f * snapPulse;
                } else if (u < 0.88f) {
                    // Phase 2: Switch sides! Right hand behind head, LEFT arm extended straight out ticking counter-clockwise watering the other side!
                    float ph = (u - 0.46f) / 0.42f;
                    float tickPos;
                    float snapPulse;
                    if (ph < 0.82f) {
                        float stepF = (ph / 0.82f) * 5.0f;
                        int stepI = (int) Math.floor(stepF);
                        float frac = stepF - stepI;
                        float smoothStep = Math.min(1f, frac * 3.2f);
                        tickPos = (stepI + smoothStep) / 5.0f;
                        snapPulse = (float) Math.sin(Math.min(1f, frac * 3.5f) * pi);
                    } else {
                        float zip = (ph - 0.82f) / 0.18f;
                        tickPos = 1f - zip;
                        snapPulse = 0.35f;
                    }
                    float yawSweep = -0.62f + tickPos * 1.45f;
                    p.hipY = 0.04f * bounce - 0.05f;
                    p.hipYaw = yawSweep * 0.55f;
                    p.chestYaw = yawSweep * 0.45f;
                    p.headYaw = yawSweep * 0.30f;
                    p.hipRoll = -0.10f * (float) Math.sin(beat * pi * 2.0f);
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    p.lHipPitch = 0.18f + 0.12f * bounce; p.rHipPitch = 0.18f + 0.12f * (1f - bounce);
                    p.lKneeBend = 0.36f + 0.20f * bounce; p.rKneeBend = 0.36f + 0.20f * (1f - bounce);
                    // Right hand tucked cleanly behind head!
                    p.rShRoll = 0.95f; p.rShPitch = -2.28f; p.rShTwist = -0.55f; p.rElbFlex = 1.98f;
                    // Left arm extended straight out pulsing like a lawn sprinkler!
                    p.lShRoll = -1.46f;
                    p.lShPitch = -0.14f - 0.18f * snapPulse;
                    p.lElbFlex = 0.08f;
                    p.lWristPitch = -0.25f * snapPulse;
                } else {
                    // Proud Farmer Harvest Cheer admiring his blooming sunflower ring!
                    float ct = (u - 0.88f) / 0.12f;
                    float jmp = (float) Math.sin(ct * pi);
                    p.hipY = 0.24f * jmp;
                    p.chestPitch = -0.12f;
                    p.lHipRoll = -0.18f; p.rHipRoll = 0.18f;
                    p.lShRoll = -0.92f; p.rShRoll = 0.92f;
                    p.lShPitch = -2.35f; p.rShPitch = -2.35f;
                    p.lElbFlex = 0.25f; p.rElbFlex = 0.25f;
                }
                break;
            }
            case SPECIAL_ASTRO_SHUTTLE: {
                // Astronaut Exclusive: Low-Gravity Lunar Bounce + Slow-Motion Zero-G Air-Moonwalk while a 3D Space Shuttle blasts off & orbits overhead!
                if (u < 0.16f) {
                    // Countdown crouch -> dramatic salute/pointing up at the launching Space Shuttle!
                    float t = u / 0.16f;
                    p.hipY = -0.14f * (float) Math.sin(t * pi);
                    p.lKneeBend = 0.48f * (float) Math.sin(t * pi); p.rKneeBend = 0.48f * (float) Math.sin(t * pi);
                    p.headPitch = -0.35f * t;
                    p.rShPitch = -2.35f * t; p.rShRoll = 0.28f; p.rElbFlex = 0.18f;
                    p.lShPitch = -0.45f; p.lShRoll = -0.35f; p.lElbFlex = 0.85f;
                } else if (u < 0.84f) {
                    // Weightless Low-Gravity Float high above the stage floor with dreamy slow-mo moonwalk strides & graceful 360 orbital spin!
                    float f = (u - 0.16f) / 0.68f;
                    float hover = (float) Math.sin(f * pi);
                    float stride = (float) Math.sin(f * pi * 5.0f);
                    p.hipY = 0.42f * hover + 0.08f * (float) Math.sin(f * pi * 4.0f);
                    p.hipPitch = 0.28f * (float) Math.sin(f * pi * 2.0f);
                    p.hipRoll = 0.22f * (float) Math.cos(f * pi * 2.0f);
                    p.spinY = f * (float) (Math.PI * 2.0);
                    p.chestPitch = -0.15f;
                    p.headPitch = -0.22f; // Watching the orbiting Space Shuttle!
                    // Slow-motion lunar stride in mid-air
                    p.lHipPitch = 0.45f * stride; p.rHipPitch = -0.45f * stride;
                    p.lKneeBend = 0.35f + 0.45f * Math.max(0f, stride);
                    p.rKneeBend = 0.35f + 0.45f * Math.max(0f, -stride);
                    p.lFootLift = 0.35f * stride; p.rFootLift = -0.35f * stride;
                    // Buoyant zero-G swimming / floating arms!
                    p.lShRoll = -0.95f - 0.25f * stride; p.rShRoll = 0.95f - 0.25f * stride;
                    p.lShPitch = -1.25f - 0.38f * stride; p.rShPitch = -1.25f + 0.38f * stride;
                    p.lElbFlex = 0.55f + 0.25f * stride; p.rElbFlex = 0.55f - 0.25f * stride;
                } else {
                    // Soft bouncy low-gravity lunar touchdown + heroic mission salute!
                    float lt = (u - 0.84f) / 0.16f;
                    float bounce = (float) Math.sin(lt * pi);
                    p.hipY = -0.10f * bounce;
                    p.lKneeBend = 0.38f * bounce; p.rKneeBend = 0.38f * bounce;
                    p.rShPitch = -2.20f; p.rShRoll = 0.35f; p.rElbFlex = 1.65f;
                    p.lShPitch = -0.25f; p.lShRoll = -0.45f; p.lElbFlex = 0.55f;
                }
                break;
            }
            case SPECIAL_ASTRO_ZEROG: {
                // Astronaut Crowd Special: Hits chest gravity switch -> BOTH Astronaut & real crowd fan float weightlessly in hilarious slow-motion Zero-G & mid-air high-five!
                if (u < 0.18f) {
                    // Reaches hand to chest RCU control box to flip LOW-GRAVITY ON!
                    float t = u / 0.18f;
                    p.chestPitch = 0.10f;
                    p.rShPitch = -1.25f * t; p.rShRoll = -0.35f * t; p.rElbFlex = 1.65f * t;
                    p.lShPitch = -0.45f; p.lShRoll = -0.35f; p.lElbFlex = 0.55f;
                } else if (u < 0.84f) {
                    // Full Zero-G Weightless Levitation & Gentle Slow-Motion Tumble!
                    float f = (u - 0.18f) / 0.66f;
                    float lift = (float) Math.sin(f * pi);
                    float bob = (float) Math.sin(f * pi * 4.0f);
                    p.hipY = 0.48f * lift + 0.06f * bob;
                    p.hipX = 0.18f * (float) Math.sin(f * pi * 2.0f);
                    // Slow-motion weightless tilt & playful floating roll
                    p.hipRoll = 0.55f * (float) Math.sin(f * pi * 2.0f);
                    p.hipPitch = 0.35f * (float) Math.sin(f * pi * 3.0f);
                    p.spinY = 0.45f * (float) Math.sin(f * pi * 2.0f);
                    // Dreamy weightless swimming limbs & reaching over to mid-air high-five the floating crowd fan!
                    p.lHipPitch = 0.35f + 0.32f * bob; p.rHipPitch = 0.35f - 0.32f * bob;
                    p.lKneeBend = 0.55f + 0.25f * bob; p.rKneeBend = 0.55f - 0.25f * bob;
                    p.lShRoll = -1.25f; p.lShPitch = -1.65f + 0.28f * bob; p.lElbFlex = 0.45f;
                    p.rShRoll =  0.95f; p.rShPitch = -1.45f - 0.28f * bob; p.rElbFlex = 0.55f;
                } else {
                    // Gravity clicks back on -> soft bouncy landing!
                    float lt = (u - 0.84f) / 0.16f;
                    float bounce = (float) Math.sin(lt * pi);
                    p.hipY = -0.14f * bounce;
                    p.lKneeBend = 0.52f * bounce; p.rKneeBend = 0.52f * bounce;
                    p.lShRoll = -0.65f; p.rShRoll = 0.65f;
                    p.lShPitch = -1.55f * (1f - lt); p.rShPitch = -1.55f * (1f - lt);
                    p.lElbFlex = 0.45f; p.rElbFlex = 0.45f;
                }
                break;
            }
            default: { // SPECIAL_HEART_CROWN_SWEEP
                // Adorable pop-idol overhead heart-crown pose -> wide sparkling ribbon sweep!
                float heart = (u < 0.55f) ? (float) Math.sin((u / 0.55f) * pi) : 0f;
                float sweep = (u >= 0.55f) ? (float) Math.sin(((u - 0.55f) / 0.45f) * pi) : 0f;
                p.hipX = 0.18f * (float) Math.sin(u * pi * 2f);
                p.hipRoll = 0.28f * (float) Math.sin(u * pi * 2f);
                p.chestRoll = -0.22f * (float) Math.sin(u * pi * 2f);
                p.headRoll = 0.24f * heart - 0.18f * sweep;
                p.lHipPitch = 0.16f + 0.36f * heart; p.rHipPitch = 0.16f + 0.36f * sweep;
                p.lKneeBend = p.lHipPitch * 1.85f; p.rKneeBend = p.rHipPitch * 1.85f;
                p.lFootLift = 0.45f * heart; p.rFootLift = 0.45f * sweep;
                p.lShRoll =  0.34f * heart - 0.96f * sweep;
                p.rShRoll = -0.34f * heart + 0.96f * sweep;
                p.lShPitch = -2.42f * heart - 1.45f * sweep;
                p.rShPitch = -2.42f * heart - 1.45f * sweep;
                p.lShTwist =  0.65f * heart + 0.20f * sweep;
                p.rShTwist = -0.65f * heart - 0.20f * sweep;
                p.lElbFlex =  1.45f * heart + 0.22f * sweep;
                p.rElbFlex =  1.45f * heart + 0.22f * sweep;
                p.lWristPitch = -0.70f * heart + 0.50f * wristFlu;
                p.rWristPitch = -0.70f * heart - 0.50f * wristFlu;
                break;
            }
        }
    }
}
