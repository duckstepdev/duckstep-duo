package com.ytddr.app;

import android.graphics.BitmapShader;
import android.graphics.Color;

/**
 * High-Fidelity UV-Textured 3D Character Builder & Iconic Pop Choreography Engine.
 *
 * Default Choreography: Modeled directly after classic rhythmic pop
 * (La Chanson N°1 / WoW Night Elf dance) — wide-stance hip pops with hands sliding down hips,
 * playful overhead arm waves, rhythmic double shoulder/chest shimmies, and bouncy 360° spins!
 *
 * Rendering: Uses 1024x1024 CharacterTextureAtlas mapped cleanly onto sculpted multi-ring
 * anatomical meshes via LowPolyEngine3D GPU drawVertices() (real almond eyes, feathered brows,
 * realistic Cupid's bow lips, silky hair sheets, micro-sequin couture, diamond fishnets, plush fur!).
 */
public final class DancerMeshBuilder {

    // Cached per-slot texture atlases (up to 4 simultaneous characters, zero per-frame allocations!)
    private static final CharacterTextureAtlas[] ATLAS_POOL = {
            new CharacterTextureAtlas(),
            new CharacterTextureAtlas()
    };

    public static final class DanceState {
        public float beatPhase = 0f;
        public float timeSec = 0f;
        public float yawRad = 0f;
        public int lastStepLane = -1;
        public float stepTimer = 0f;
        public float jumpTimer = 0f;
        public float missTimer = 0f;
        public int combo = 0;
        public boolean victoryMode = false;
        public boolean defeatMode = false;

        public float hairLagX = 0f;
        public float hairLagZ = 0f;
        public float hairLift = 0f;
        public float spinFlare = 0f;
        private float prevHeadYaw = 0f;
        private float prevSpinY = 0f;
        public float lastDt = 0.016f;
        public final DanceChoreography.Sequencer seq = new DanceChoreography.Sequencer();

        public void triggerStep(int lane, boolean isJump, int currentCombo) {
            this.lastStepLane = lane;
            this.stepTimer = 1.0f;
            this.combo = currentCombo;
            if (isJump || (currentCombo > 0 && currentCombo % 24 == 0)) {
                this.jumpTimer = 1.0f;
            }
        }

        public void triggerMiss() {
            this.missTimer = 1.0f;
            this.combo = 0;
        }

        public void update(float dt, float bpm) {
            lastDt = Math.max(0.008f, Math.min(0.05f, dt));
            timeSec += dt;
            float bps = Math.max(60f, Math.min(220f, bpm)) / 60f;
            beatPhase += dt * bps;
            if (stepTimer > 0f) stepTimer = Math.max(0f, stepTimer - dt * 3.4f);
            if (jumpTimer > 0f) jumpTimer = Math.max(0f, jumpTimer - dt * 2.2f);
            if (missTimer > 0f) missTimer = Math.max(0f, missTimer - dt * 2.4f);

            float targetLift = (float) Math.abs(Math.sin(beatPhase * Math.PI)) * 0.10f
                    + jumpTimer * 0.24f + spinFlare * 0.22f;
            hairLift += (targetLift - hairLift) * Math.min(1f, dt * 8f);
            hairLagZ = -0.018f - hairLift * 0.28f;
        }

        /** Updates hair lateral lag & centrifugal flare from actual head yaw and body spin. */
        void updateHairFromPose(float totalYaw, float spinY) {
            float dt = lastDt;
            float dYaw = totalYaw - prevHeadYaw;
            while (dYaw > (float) Math.PI) dYaw -= (float) (Math.PI * 2.0);
            while (dYaw < -(float) Math.PI) dYaw += (float) (Math.PI * 2.0);
            prevHeadYaw = totalYaw;

            float dSpin = spinY - prevSpinY;
            while (dSpin > (float) Math.PI) dSpin -= (float) (Math.PI * 2.0);
            while (dSpin < -(float) Math.PI) dSpin += (float) (Math.PI * 2.0);
            prevSpinY = spinY;

            float yawVel = dYaw / dt;
            float spinVel = Math.abs(dSpin / dt);
            float targetLagX = Math.max(-0.28f, Math.min(0.28f, -yawVel * 0.048f));
            float targetFlare = Math.min(1.0f, spinVel * 0.14f);
            float alpha = Math.min(1f, dt * 8.5f);
            hairLagX += (targetLagX - hairLagX) * alpha;
            spinFlare += (targetFlare - spinFlare) * alpha;
        }
    }

    public static void emitStageFloor(LowPolyEngine3D eng, float centerX, float beatPhase,
                                      boolean[] p1Pressed, boolean[] p2Pressed, boolean twoPlayer) {
        eng.bindTexture(null);
        float pulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.2);
        int cols = twoPlayer ? 8 : 6;
        int rows = 5;
        float tile = 0.66f;
        float startX = centerX - cols * tile * 0.5f;
        float startZ = -rows * tile * 0.5f;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                boolean alt = ((r + c) & 1) == 0;
                int baseCol = alt ? 0xFF131830 : 0xFF1C2344;
                int glowCol = alt ? 0xFF22D3EE : 0xFFFF3E8A;
                float wave = 0.12f + 0.18f * pulse * (float) Math.max(0, Math.sin(beatPhase * 1.5f + r + c));
                int col = LowPolyEngine3D.blend(baseCol, glowCol, wave);
                float x0 = startX + c * tile + 0.022f;
                float z0 = startZ + r * tile + 0.022f;
                eng.addFloorQuad(x0, z0, x0 + tile - 0.044f, z0 + tile - 0.044f, 0f, col);
            }
        }
        if (twoPlayer) {
            emitMiniPad(eng, centerX - 0.90f, 0.010f, 0f, p1Pressed, pulse);
            emitMiniPad(eng, centerX + 0.90f, 0.010f, 0f, p2Pressed, pulse);
        } else {
            emitMiniPad(eng, centerX, 0.010f, 0f, p1Pressed, pulse);
        }
    }

    private static void emitMiniPad(LowPolyEngine3D eng, float cx, float y, float cz, boolean[] pressed, float pulse) {
        float s = 0.28f;
        eng.addFloorQuad(cx - s * 0.5f, cz - s * 0.5f, cx + s * 0.5f, cz + s * 0.5f, y, 0xFF232C4A);
        int[] cols = {0xFFFBBF24, 0xFF22D3EE, 0xFFF43F5E, 0xFF34D399};
        float[][] off = {{-s, 0}, {0, s}, {0, -s}, {s, 0}};
        for (int i = 0; i < 4; i++) {
            boolean on = pressed != null && i < pressed.length && pressed[i];
            int c = on ? Color.WHITE : LowPolyEngine3D.blend(0xFF18203A, cols[i], 0.35f + 0.35f * pulse);
            float ox = cx + off[i][0], oz = cz + off[i][1];
            eng.addFloorQuad(ox - s * 0.44f, oz - s * 0.44f, ox + s * 0.44f, oz + s * 0.44f, y + 0.004f, c);
        }
    }

    public static void emitCharacter(LowPolyEngine3D eng, CharacterModel m, DanceState st,
                                     float posX, float posY, float posZ, float scale) {
        int atlasIdx = (posX > 0.2f) ? 1 : 0;
        BitmapShader atlasShader = ATLAS_POOL[atlasIdx].getShaderFor(m);
        eng.bindTexture(atlasShader);

        float beat = st.beatPhase;
        float halfBeat = beat * (float) Math.PI;
        float bounce = (float) Math.abs(Math.sin(halfBeat));
        float hype = st.victoryMode ? 1.24f : (st.defeatMode ? 0.25f : (0.94f + Math.min(st.combo, 50) / 115f));

        // ---- FLUID MULTI-DANCE CHOREOGRAPHY WITH SPRING-SMOOTHED TRANSITIONS & SPOTTED PIROUETTES ----
        boolean preferPop = (m.base == CharacterModel.BASE_FEMALE);
        DanceChoreography.Pose pose = st.seq.evaluate(
                beat, st.lastDt, hype, preferPop,
                st.lastStepLane, st.stepTimer, st.jumpTimer, st.missTimer,
                st.victoryMode, st.defeatMode);

        float hipX = pose.hipX;
        float hipZ = pose.hipZ;
        float hipRoll = pose.hipRoll;
        float hipPitch = pose.hipPitch;
        float hipYaw = pose.hipYaw;
        float chestRoll = pose.chestRoll;
        float chestPitch = pose.chestPitch;
        float chestYaw = pose.chestYaw;
        float headPitch = pose.headPitch;
        float headRoll = pose.headRoll;
        float headYaw = pose.headYaw;

        float lHipRoll = pose.lHipRoll;
        float rHipRoll = pose.rHipRoll;
        float lHipPitch = pose.lHipPitch;
        float rHipPitch = pose.rHipPitch;
        float lKneeBend = pose.lKneeBend;
        float rKneeBend = pose.rKneeBend;

        float spinY = pose.spinY;
        float jumpH = pose.hipY;
        boolean holdsMic = (m.base == CharacterModel.BASE_FEMALE && (m.backIdx == 0 || m.backIdx == 2));

        // Keep standing foot grounded via exact bent-leg vertical reach, while allowing lifted passé / Running Man steps!
        float lReach = 0.42f * (float) Math.cos(lHipPitch) + 0.415f * (float) Math.cos(lKneeBend - lHipPitch);
        float rReach = 0.42f * (float) Math.cos(rHipPitch) + 0.415f * (float) Math.cos(rKneeBend - rHipPitch);
        float hipDrop = Math.max(0f, 0.835f - Math.max(lReach, rReach));

        float plantComp = Math.max(-0.22f, Math.min(0.22f, -hipX * 0.88f));
        float lLegRoll = lHipRoll - hipRoll * 0.82f + plantComp;
        float rLegRoll = rHipRoll - hipRoll * 0.82f + plantComp;

        // Drive hair inertia & spin flare from real head + torso yaw + pirouette angular velocity
        st.updateHairFromPose(headYaw + chestYaw + hipYaw * 0.40f + spinY, spinY);

        int skinCol = m.getSkinColor();
        int outfitCol = m.getOutfitColor();
        int accentCol = m.getAccentColor();
        boolean isFemale = m.isFemaleProportions();
        boolean isSatin = (m.outfitIdx == 1 || m.outfitIdx == 2 || m.outfitIdx == 6);

        // Soft grounding contact shadow right on the stage floor under the dancer (anchors character to the pad!)
        eng.bindTexture(null);
        float shRad = 0.29f * scale * Math.max(0.65f, 1f - jumpH * 0.7f);
        eng.addEllipsoid(posX + hipX * scale * 0.55f, posY + 0.016f, posZ + hipZ * scale * 0.55f,
                shRad, 0.004f, shRad * 0.85f, 14, 4, 0xFF0A0D1E, 4f, 0f, true);
        eng.bindTexture(atlasShader);

        float hipBaseY = 0.985f;
        eng.push();
        eng.translate(posX + hipX * scale, posY + (jumpH - hipDrop + 0.015f) * scale, posZ + hipZ * scale);
        eng.scale(scale, scale, scale);
        eng.rotateY(st.yawRad + spinY + hipYaw * 0.42f);

        // 1. PELVIS & BOTTOMS
        eng.push();
        eng.translate(0f, hipBaseY, 0f);
        eng.rotateZ(hipRoll);
        eng.rotateX(hipPitch);

        emitPelvisAndBottoms(eng, m, isFemale, outfitCol, isSatin);
        emitSpeciesTail(eng, m, beat, bounce, skinCol, accentCol);

        // 2. ARTICULATED LEGS & THIGH-HIGH SOCKS / BOOTS / FLARES
        float hipSpan = isFemale ? 0.100f : 0.112f;
        emitArticulatedLeg(eng, m, -hipSpan, -0.068f, lHipPitch, lLegRoll, lKneeBend, pose.lFootLift, isFemale, skinCol, outfitCol, accentCol);
        emitArticulatedLeg(eng, m,  hipSpan, -0.068f, rHipPitch, rLegRoll, rKneeBend, pose.rFootLift, isFemale, skinCol, outfitCol, accentCol);

        // 3. UPPER TORSO / RIBCAGE / SAILOR ROMPER / CROP TOP / BODYSUIT
        eng.push();
        eng.translate(0f, 0.052f, 0f);
        eng.rotateX(chestPitch);
        eng.rotateZ(chestRoll);
        eng.rotateY(chestYaw);

        emitSculptedTorso(eng, m, isFemale, outfitCol, accentCol, skinCol, isSatin);
        emitBackAndWrap(eng, m, beat, bounce, outfitCol, accentCol);

        // 4. ARTICULATED ARMS (3-DOF shoulders + 1-DOF elbow hinge + 2-DOF expressive wrists!)
        float shX = isFemale ? 0.184f : 0.224f;
        float shY = 0.440f;
        boolean bareArms = (m.outfitIdx == 0 || m.outfitIdx == 1 || m.outfitIdx == 2
                || m.outfitIdx == 3 || m.outfitIdx == 6 || m.outfitIdx == 10);
        boolean elbowGloves = (m.outfitIdx == 2);
        emitArticulatedArm(eng, -shX, shY, pose.lShPitch, pose.lShRoll, pose.lShTwist, pose.lElbFlex,
                pose.lWristPitch, pose.lWristRoll, -1f, isFemale, bareArms, elbowGloves, skinCol, outfitCol, false);
        emitArticulatedArm(eng,  shX, shY, pose.rShPitch, pose.rShRoll, pose.rShTwist, pose.rElbFlex,
                pose.rWristPitch, pose.rWristRoll,  1f, isFemale, bareArms, elbowGloves, skinCol, outfitCol, holdsMic);

        // 5. NECK, COLLAR/JEWELRY, UV-TEXTURED REALISTIC HEAD & SILKY FLOWING HAIR!
        eng.push();
        eng.translate(0f, 0.486f, 0f);
        float neckLen = m.isHuman() ? 0.090f : 0.068f;
        float neckR = m.isHuman() ? (isFemale ? 0.052f : 0.065f) : 0.074f;
        // Textured warm skin neck
        eng.addTexturedLimb(neckR * 0.94f, neckR * 0.94f, neckR, neckR, neckR * 1.16f, neckR * 1.10f, -neckLen, 14,
                0.52f, 0.77f, 0.73f, 0.97f, 0xFFFFFFFF, 14f, 0.12f);

        if (m.headgearIdx == 1) {
            emitDelicateCrystalChoker(eng, neckR + 0.008f, 0.025f);
        }

        eng.translate(0f, neckLen, 0.004f);
        eng.rotateX(headPitch);
        eng.rotateZ(headRoll);
        eng.rotateY(headYaw);

        emitTexturedHead(eng, m, st, isFemale, skinCol, accentCol, beat, bounce);
        emitTexturedHair(eng, m, st, isFemale, accentCol, bounce);
        emitSculptedHeadgear(eng, m, accentCol, outfitCol, beat);

        eng.pop(); // head
        eng.pop(); // torso
        eng.pop(); // pelvis
        eng.pop(); // root
        eng.bindTexture(null);
    }

    // ---- 1. UV-TEXTURED PELVIS & TORSO (SAILOR ROMPER / GLITTER BODYSUIT / STREETWEAR) ----

    private static void emitPelvisAndBottoms(LowPolyEngine3D eng, CharacterModel m, boolean isFemale,
                                             int outfitCol, boolean satin) {
        boolean isRomperOrBodysuit = (m.outfitIdx <= 2);
        boolean isCropFlares = (m.outfitIdx == 10);
        // UV quadrant: TR (0.51..0.99, 0.01..0.49) for outfit fabric, BR-top (0.51..0.99, 0.51..74) for bottoms!
        float u0 = 0.51f, u1 = 0.99f;
        float v0 = isRomperOrBodysuit ? 0.02f : 0.51f;
        float v1 = isRomperOrBodysuit ? 0.48f : 0.74f;

        // Low-rise hip silhouette for Crop Top & Flares; tapered non-boxy hips for jackets/male/mascots
        float topY = isCropFlares ? 0.044f : 0.065f;
        float[] y  = {-0.132f, -0.062f, 0.008f, topY};
        float[] cx = {0f, 0f, 0f, 0f};
        float[] cz = {0f, -0.005f, -0.003f, 0f};
        float[] rx = isFemale
                ? new float[]{0.172f, 0.208f, 0.188f, isCropFlares ? 0.156f : 0.146f}
                : new float[]{0.168f, 0.184f, 0.176f, 0.158f};
        float[] rf = isFemale
                ? new float[]{0.118f, 0.136f, 0.120f, isCropFlares ? 0.104f : 0.096f}
                : new float[]{0.114f, 0.124f, 0.118f, 0.106f};
        float[] rb = isFemale
                ? new float[]{0.134f, 0.166f, 0.146f, isCropFlares ? 0.116f : 0.108f}
                : new float[]{0.122f, 0.134f, 0.124f, 0.112f};

        eng.addTexturedLoft(y, cx, cz, rx, rf, rb, 20, true, true, u0, v0, u1, v1,
                0xFFFFFFFF, satin ? 36f : 18f, satin ? 0.52f : 0.18f);

        // Exposed bare lower midriff above low-rise waistband when wearing Crop Top & Flares
        if (isCropFlares && isFemale) {
            float[] my = {0.036f, 0.072f}, mc = {0f, 0f};
            float[] mrx = {0.150f, 0.142f}, mrf = {0.099f, 0.094f}, mrb = {0.110f, 0.103f};
            eng.addTexturedLoft(my, mc, mc, mrx, mrf, mrb, 18, false, true,
                    0.52f, 0.77f, 0.73f, 0.97f, 0xFFFFFFFF, 14f, 0.12f);
            // Sleek low-rise silver-buckled belt accent
            float[] by = {0.022f, 0.044f}, bc = {0f, 0f};
            eng.addSolidLoft(by, bc, bc, new float[]{0.172f, 0.160f}, new float[]{0.112f, 0.106f},
                    new float[]{0.126f, 0.118f}, 0xFF1E222D, 18, true, true, 32f, 0.45f);
            eng.addTaperedBox(0f, 0.033f, 0.112f, 0.038f, 0.012f, 0.038f, 0.012f, 0.022f, 0xFFD8E0EC, false);
        }

        // Metallic waist belt on Glitter / Golden Bodysuit & Corset
        if (m.outfitIdx == 1 || m.outfitIdx == 2 || m.outfitIdx == 3) {
            int beltCol = (m.outfitIdx == 2) ? 0xFFF5D061 : 0xFFD0D9E8;
            float[] by = {0.032f, 0.064f}, bc = {0f, 0f};
            float[] brx = {isFemale ? 0.186f : 0.184f, isFemale ? 0.162f : 0.172f};
            float[] brf = {0.128f, 0.112f}, brb = {0.146f, 0.122f};
            eng.addSolidLoft(by, bc, bc, brx, brf, brb, beltCol, 18, true, true, 52f, 0.78f);
        }

        // Contoured Mini Skirt (bottoms == 1) - smoother 4-ring silhouette without boxy overhang
        if (m.bottomsIdx == 1) {
            float[] sy  = {-0.265f, -0.165f, -0.055f, 0.042f}, sc = {0f, 0f, 0f, 0f};
            float[] srx = {0.278f, 0.244f, 0.214f, 0.174f};
            float[] srf = {0.216f, 0.180f, 0.148f, 0.118f};
            float[] srb = {0.236f, 0.200f, 0.168f, 0.132f};
            eng.addTexturedLoft(sy, sc, sc, srx, srf, srb, 22, false, false, 0.51f, 0.02f, 0.99f, 0.48f,
                    0xFFFFFFFF, 20f, 0.24f);
        }
    }

    private static void emitSculptedTorso(LowPolyEngine3D eng, CharacterModel m, boolean isFemale,
                                          int outfitCol, int accentCol, int skinCol, boolean satin) {
        boolean bareChestTop = (m.outfitIdx <= 3 || m.outfitIdx == 6 || m.outfitIdx == 10);
        boolean isCropTop = (m.outfitIdx == 10);

        if (isFemale) {
            if (isCropTop) {
                // Paris Pop bare midriff (waist -> ribs) + fitted black crop top (ribs -> bust)!
                float[] yMid  = {0.00f, 0.092f, 0.186f};
                float[] cMid  = {0f, 0f, 0f};
                float[] czMid = {0f, 0.004f, 0.009f};
                float[] rxMid = {0.144f, 0.124f, 0.148f};
                float[] rfMid = {0.095f, 0.088f, 0.112f};
                float[] rbMid = {0.104f, 0.092f, 0.106f};
                eng.addTexturedLoft(yMid, cMid, czMid, rxMid, rfMid, rbMid, 20, false, false,
                        0.52f, 0.77f, 0.73f, 0.97f, 0xFFFFFFFF, 14f, 0.12f);

                float[] yTop  = {0.178f, 0.255f, 0.308f, 0.354f};
                float[] cTop  = {0f, 0f, 0f, 0f};
                float[] czTop = {0.009f, 0.020f, 0.024f, 0.015f};
                float[] rxTop = {0.153f, 0.174f, 0.180f, 0.182f};
                float[] rfTop = {0.116f, 0.152f, 0.160f, 0.138f};
                float[] rbTop = {0.110f, 0.120f, 0.122f, 0.118f};
                eng.addTexturedLoft(yTop, cTop, czTop, rxTop, rfTop, rbTop, 20, true, true,
                        0.51f, 0.02f, 0.99f, 0.48f, 0xFFFFFFFF, 20f, 0.22f);
            } else {
                // Lower sculpted bodysuit/romper (tucked -0.028 into pelvis so ZERO waist gap ever opens during body waves!)
                float[] yLow  = {-0.028f, 0.088f, 0.195f, 0.292f, 0.350f};
                float[] cLow  = {0f, 0f, 0f, 0f, 0f};
                float[] czLow = {0f, 0.004f, 0.012f, 0.028f, 0.016f};
                float[] rxLow = {0.150f, 0.126f, 0.152f, 0.180f, 0.180f};
                float[] rfLow = {0.100f, 0.090f, 0.118f, 0.168f, 0.140f};
                float[] rbLow = {0.108f, 0.095f, 0.108f, 0.122f, 0.118f};
                eng.addTexturedLoft(yLow, cLow, czLow, rxLow, rfLow, rbLow, 24, false, true,
                        0.51f, 0.02f, 0.99f, 0.48f, 0xFFFFFFFF, satin ? 38f : 16f, satin ? 0.56f : 0.16f);
            }

            // One single seamless sculpted upper chest + bare shoulder + trapezius slope (ZERO shoulder seam lines!)
            float[] yHi  = {0.348f, 0.398f, 0.438f, 0.468f, 0.492f};
            float[] cHi  = {0f, 0f, 0f, 0f, 0f};
            float[] czHi = {0.015f, 0.008f, 0.002f, 0f, 0f};
            float[] rxHi = {0.178f, 0.194f, 0.192f, 0.140f, 0.068f};
            float[] rfHi = {0.136f, 0.114f, 0.088f, 0.068f, 0.056f};
            float[] rbHi = {0.116f, 0.110f, 0.092f, 0.074f, 0.060f};
            float u0 = bareChestTop ? 0.52f : 0.51f, v0 = bareChestTop ? 0.77f : 0.02f;
            float u1 = bareChestTop ? 0.73f : 0.99f, v1 = bareChestTop ? 0.97f : 0.48f;
            eng.addTexturedLoft(yHi, cHi, czHi, rxHi, rfHi, rbHi, 24, false, true,
                    u0, v0, u1, v1, 0xFFFFFFFF, 14f, 0.12f);

            if (m.outfitIdx == 0) {
                emitPopSailorCollar(eng);
            } else if (isCropTop) {
                // Delicate matching crop-top straps hugging the collarbone cleanly
                int strapCol = darken(outfitCol, 0.95f);
                eng.addTaperedBox(-0.104f, 0.402f, 0.016f, 0.013f, 0.118f, 0.013f, 0.132f, 0.104f, strapCol, false);
                eng.addTaperedBox( 0.104f, 0.402f, 0.016f, 0.013f, 0.118f, 0.013f, 0.132f, 0.104f, strapCol, false);
            } else if (bareChestTop) {
                int strapCol = (m.outfitIdx == 2) ? 0xFFF5D061 : 0xFFDCE4F0;
                eng.addTaperedBox(-0.112f, 0.415f, 0.024f, 0.016f, 0.135f, 0.016f, 0.145f, 0.140f, strapCol, false);
                eng.addTaperedBox( 0.112f, 0.415f, 0.024f, 0.016f, 0.135f, 0.016f, 0.145f, 0.140f, strapCol, false);
            }
        } else {
            // Contoured athletic/jacket torso with tapered hem & sloped shoulders (fixes boxy P2 jacket!)
            float[] y  = {0.00f, 0.08f, 0.21f, 0.34f, 0.435f, 0.492f};
            float[] cx = {0f, 0f, 0f, 0f, 0f, 0f};
            float[] cz = {0f, 0.004f, 0.011f, 0.016f, 0.006f, 0f};
            float[] rx = {0.162f, 0.166f, 0.198f, 0.224f, 0.214f, 0.128f};
            float[] rf = {0.108f, 0.112f, 0.136f, 0.148f, 0.122f, 0.082f};
            float[] rb = {0.114f, 0.114f, 0.128f, 0.140f, 0.122f, 0.086f};
            eng.addTexturedLoft(y, cx, cz, rx, rf, rb, 20, false, true,
                    0.51f, 0.02f, 0.99f, 0.48f, 0xFFFFFFFF, satin ? 34f : 18f, satin ? 0.48f : 0.20f);

            for (int side = -1; side <= 1; side += 2) {
                eng.push();
                eng.translate(side * 0.072f, 0.478f, 0f);
                eng.rotateZ(side * 1.34f);
                eng.addTexturedLimb(0.068f, 0.074f, 0.064f, 0.068f, 0.056f, 0.058f, 0.158f, 12,
                        0.51f, 0.02f, 0.99f, 0.48f, 0xFFFFFFFF, 18f, 0.18f);
                eng.pop();
            }
        }

        if (m.outfitIdx == 7) {
            eng.addEllipsoid(0f, 0.31f, 0.158f, 0.052f, 0.052f, 0.024f, 10, 6, accentCol, 32f, 0.8f, true);
        }
    }

    /** Paris Pop's white criss-cross sailor halter collar sitting cleanly ON the collarbone & draping over shoulders (pop style)! */
    private static void emitPopSailorCollar(LowPolyEngine3D eng) {
        // Two crisp white striped sailor bands sitting cleanly outside upper chest (zero skin clipping!)
        for (int side = -1; side <= 1; side += 2) {
            eng.push();
            eng.translate(side * 0.014f, 0.418f, 0.108f);
            eng.rotateZ(side * 0.94f);
            eng.rotateX(-0.26f);
            eng.addTaperedBox(0f, 0f, 0f, 0.036f, 0.012f, 0.034f, 0.012f, 0.196f, 0xFFF8FAFC, false);
            eng.addTaperedBox(-0.008f, 0f, 0.006f, 0.0045f, 0.003f, 0.0045f, 0.003f, 0.196f, 0xFF14161F, false);
            eng.addTaperedBox( 0.008f, 0f, 0.006f, 0.0045f, 0.003f, 0.0045f, 0.003f, 0.196f, 0xFF14161F, false);
            eng.pop();
        }
        // Soft curved white sailor collar draping cleanly over the upper back & shoulders (peeking slightly like pop style)
        float[] cy = {0.446f, 0.478f}, cc = {0f, 0f}, cz = {-0.036f, -0.014f};
        eng.addSolidLoft(cy, cc, cz, new float[]{0.172f, 0.114f}, new float[]{0.072f, 0.068f},
                new float[]{0.122f, 0.084f}, 0xFFF8FAFC, 20, true, true, 16f, 0.18f);
    }

    // ---- 2. UV-TEXTURED LEGS (REAL DIAMOND FISHNETS + CRISP THIGH-HIGH BOOTS/SOCKS!) ----

    private static void emitArticulatedLeg(LowPolyEngine3D eng, CharacterModel m,
                                           float hx, float hy, float hipPitch, float hipRoll, float kneeBend, float footLift,
                                           boolean isFemale, int skinCol, int outfitCol, int accentCol) {
        eng.push();
        eng.translate(hx, hy, 0f);
        eng.rotateZ(hipRoll);
        // Negative X-rotation swings thigh FORWARD (+Z); positive kneeBend bends shin BACKWARD (-Z)!
        eng.rotateX(-hipPitch);

        boolean bareThigh = (m.bottomsIdx == 1 || m.bottomsIdx == 2);
        boolean flares = (m.bottomsIdx == 5);
        boolean thighHigh = (m.shoesIdx == 0) && !flares;
        boolean kneeBoot = (m.shoesIdx == 1 || m.shoesIdx == 5) && !flares;
        boolean isRomperOrBodysuit = (m.outfitIdx <= 2);

        // UV rect for upper thigh: Fishnet/Bottoms (BR-top) vs Bare Skin (BR-bot-left)
        float thU0 = bareThigh ? 0.52f : 0.51f, thV0 = bareThigh ? 0.77f : 0.51f;
        float thU1 = bareThigh ? 0.73f : 0.99f, thV1 = bareThigh ? 0.97f : 0.74f;
        // UV rect for patent leather thigh-high sock/boot (BR-bot-right)
        float btU0 = 0.77f, btV0 = 0.77f, btU1 = 0.98f, btV1 = 0.98f;

        float tTopR = isFemale ? 0.088f : 0.094f;
        float tMidR = isFemale ? 0.076f : 0.082f;
        float tBotR = isFemale ? 0.056f : 0.062f;
        float thighLen = 0.42f;
        float shortsDrop = (m.bottomsIdx != 1) ? 0.072f : 0f;

        // End-to-end non-overlapping upper-thigh segments (ZERO painter's-sort sawtooth flicker at shorts or stocking tops!)
        if (shortsDrop > 0f) {
            float cuffU0 = 0.51f, cuffU1 = 0.99f;
            float cuffV0 = isRomperOrBodysuit ? 0.02f : 0.51f;
            float cuffV1 = isRomperOrBodysuit ? 0.48f : 0.74f;
            float cR = isFemale ? 0.092f : 0.097f;
            eng.addTexturedLimb(cR * 1.02f, cR * 1.05f, cR * 0.99f, cR * 1.02f, cR * 0.96f, cR * 0.99f,
                    shortsDrop, 16, cuffU0, cuffV0, cuffU1, cuffV1, 0xFFFFFFFF, 16f, 0.14f);
        }

        if (thighHigh) {
            // Bare thigh segment strictly from -shortsDrop down to -0.205 (ZERO overlap with shorts or stockings!)
            float bareLen = 0.205f - shortsDrop;
            float rAtShorts = tTopR * 0.97f;
            float rAtSock = tMidR * 0.92f;
            eng.push();
            eng.translate(0f, -shortsDrop, 0f);
            eng.addTexturedLimb(rAtShorts, rAtShorts * 1.03f, (rAtShorts + rAtSock) * 0.5f, (rAtShorts + rAtSock) * 0.51f,
                    rAtSock, rAtSock * 1.02f, bareLen, 16, thU0, thV0, thU1, thV1, 0xFFFFFFFF, 14f, 0.13f);
            eng.pop();

            // Opaque matte-black thigh-high stocking strictly from -0.205 down to knee (-0.42) — razor-clean horizontal top!
            eng.push();
            eng.translate(0f, -0.205f, 0f);
            eng.addTexturedLimb(rAtSock * 1.03f, rAtSock * 1.05f, (rAtSock + tBotR) * 0.52f, (rAtSock + tBotR) * 0.53f,
                    tBotR * 1.02f, tBotR * 1.02f, thighLen - 0.205f, 16, btU0, btV0, btU1, btV1, 0xFFFFFFFF, 16f, 0.14f);
            eng.pop();
        } else {
            eng.push();
            eng.translate(0f, -shortsDrop, 0f);
            eng.addTexturedLimb(tTopR * 0.97f, tTopR * 1.00f, tMidR, tMidR * 1.03f, tBotR, tBotR,
                    thighLen - shortsDrop + 0.004f, 16, thU0, thV0, thU1, thV1, 0xFFFFFFFF, 14f, 0.14f);
            eng.pop();
        }

        // Smooth matte knee cap joint (matches matte thigh-high stocking so zero bright circle appears on knee!)
        eng.translate(0f, -thighLen, 0f);
        boolean bootCalf = (thighHigh || kneeBoot);
        int kneeCol = bootCalf ? 0xFF111218 : (bareThigh ? darken(skinCol, 0.96f) : darken(outfitCol, 0.92f));
        float kR = bootCalf ? tBotR * 1.01f : tBotR * 0.90f;
        eng.addEllipsoid(0f, 0f, 0.002f, kR, kR * 0.96f, kR * 0.98f, 12, 6, kneeCol, 16f, bootCalf ? 0.14f : 0.08f, false);

        eng.rotateX(kneeBend);

        float calfLen = 0.415f;
        if (flares) {
            // Fitted through knee, then gracefully flaring out to a wide bell-bottom hem
            float[] fy  = {-calfLen - 0.025f, -calfLen * 0.65f, -calfLen * 0.34f, 0.005f};
            float[] fcx = {0f, 0f, 0f, 0f};
            float[] fcz = {0.012f, 0.004f, 0f, 0f};
            float[] frx = {0.114f, 0.078f, 0.062f, tBotR * 1.02f};
            float[] frf = {0.124f, 0.082f, 0.064f, tBotR * 1.04f};
            float[] frb = {0.112f, 0.080f, 0.066f, tBotR * 1.04f};
            eng.addTexturedLoft(fy, fcx, fcz, frx, frf, frb, 16, true, true,
                    thU0, thV0, thU1, thV1, 0xFFFFFFFF, 16f, 0.16f);
        } else {
            // Contoured anatomical calf curve with sleek matte-satin finish on thigh-high socks
            float cTopR = bootCalf ? tBotR * 1.02f : tBotR * 0.96f;
            float cMidR = isFemale ? 0.062f : 0.070f;
            float cBotR = isFemale ? 0.039f : 0.044f;
            eng.addTexturedLimb(cTopR, cTopR, cMidR, cMidR * 1.10f, cBotR, cBotR * 1.04f, calfLen, 16,
                    bootCalf ? btU0 : thU0, bootCalf ? btV0 : thV0, bootCalf ? btU1 : thU1, bootCalf ? btV1 : thV1,
                    0xFFFFFFFF, bootCalf ? 18f : 16f, bootCalf ? 0.18f : 0.16f);
        }

        // Sleek Boot / Heel / Shoe at Ankle (level on floor when planted, gracefully pointed toe when lifted in passé/step!)
        eng.translate(0f, -calfLen, 0f);
        eng.rotateX((hipPitch - kneeBend) * 0.85f + footLift * 0.65f);

        int shoeCol = (m.shoesIdx == 0) ? 0xFF171924 : (m.shoesIdx == 1 ? darken(outfitCol, 0.72f) : accentCol);
        // Subtle matte sock/ankle collar prevents bright glowing seams between calf and sneakers
        if (!bootCalf && !flares) {
            float sockR = isFemale ? 0.044f : 0.049f;
            eng.addCylinder(0f, 0.008f, 0.004f, sockR * 0.98f, sockR * 1.08f, 0.048f, 12, darken(shoeCol, 0.55f));
        }
        if (m.shoesIdx == 0 || m.shoesIdx == 1) {
            // Sleek sculpted stage boot with subtle satin sheen highlight so feet read cleanly against floor!
            eng.addEllipsoid(0f, -0.020f, 0.068f, 0.047f, 0.034f, 0.114f, 14, 7, shoeCol, 36f, 0.52f, false);
            eng.addCylinder(0f, -0.042f, -0.015f, 0.016f, 0.013f, 0.074f, 8, 0xFF12141E);
            eng.addTaperedBox(0f, -0.056f, 0.098f, 0.082f, 0.098f, 0.078f, 0.090f, 0.022f, 0xFF1C2030, false);
        } else if (m.shoesIdx == 4) {
            eng.addEllipsoid(0f, -0.02f, 0.065f, 0.058f, 0.046f, 0.125f, 12, 6, shoeCol, 32f, 0.48f, false);
            eng.addEllipsoid(-0.042f, -0.074f, 0.106f, 0.025f, 0.025f, 0.025f, 8, 5, accentCol, 28f, 0.5f, false);
            eng.addEllipsoid( 0.042f, -0.074f, 0.106f, 0.025f, 0.025f, 0.025f, 8, 5, accentCol, 28f, 0.5f, false);
            eng.addEllipsoid(-0.042f, -0.074f, -0.01f, 0.025f, 0.025f, 0.025f, 8, 5, accentCol, 28f, 0.5f, false);
            eng.addEllipsoid( 0.042f, -0.074f, -0.01f, 0.025f, 0.025f, 0.025f, 8, 5, accentCol, 28f, 0.5f, false);
        } else {
            eng.addEllipsoid(0f, -0.02f, 0.066f, 0.056f, 0.044f, 0.126f, 12, 6, shoeCol, 28f, 0.42f, false);
            eng.addTaperedBox(0f, -0.060f, 0.062f, 0.112f, 0.232f, 0.116f, 0.240f, 0.028f, 0xFFF1F5F9, false);
        }

        eng.pop();
    }

    // ---- 3. ANATOMICAL 3-DOF ARMS & EXPRESSIVE WRISTS/HANDS (PURE 1-DOF ELBOW HINGE!) ----

    private static void emitArticulatedArm(LowPolyEngine3D eng, float sx, float sy,
                                           float shPitch, float shRoll, float shTwist, float elbFlex,
                                           float wristPitch, float wristRoll,
                                           float sideSign, boolean isFemale, boolean bareArms, boolean elbowGloves,
                                           int skinCol, int outfitCol, boolean holdStageMic) {
        eng.push();
        eng.translate(sx, sy, 0f);
        eng.rotateZ(shRoll);
        eng.rotateX(shPitch);
        eng.rotateY(shTwist);

        float rTop = isFemale ? 0.042f : 0.058f;
        float rMid = isFemale ? 0.036f : 0.051f;
        float rElb = isFemale ? 0.031f : 0.042f;
        float upperLen = 0.258f;

        // Smooth blended deltoid cap (tucked seamlessly into continuous shoulder slope)
        int upperJointCol = bareArms ? darken(skinCol, 0.98f) : outfitCol;
        eng.addEllipsoid(0f, -0.008f, 0f, rTop * 0.94f, rTop * 1.12f, rTop * 0.94f, 12, 6, upperJointCol, 14f, 0.11f, false);

        float uU0 = bareArms ? 0.52f : 0.51f, uV0 = bareArms ? 0.77f : 0.02f;
        float uU1 = bareArms ? 0.73f : 0.99f, uV1 = bareArms ? 0.97f : 0.48f;
        eng.addTexturedLimb(rTop * 0.96f, rTop * 0.98f, rMid, rMid * 1.02f, rElb, rElb, upperLen, 14,
                uU0, uV0, uU1, uV1, 0xFFFFFFFF, 14f, 0.12f);

        // Pure 1-DOF anatomical elbow hinge (only bends forward - never sideways!)
        eng.translate(0f, -upperLen, 0f);
        eng.addEllipsoid(0f, 0f, 0f, rElb * 0.94f, rElb * 1.02f, rElb * 0.94f, 12, 6,
                elbowGloves ? 0xFF1A1C24 : darken(skinCol, 0.97f), 14f, 0.11f, false);
        eng.rotateX(-Math.max(0f, Math.min(2.35f, elbFlex)));

        float foreLen = 0.236f;
        float rWri = isFemale ? 0.022f : 0.030f;
        float fU0 = elbowGloves ? 0.77f : 0.52f, fV0 = 0.77f;
        float fU1 = elbowGloves ? 0.98f : 0.73f, fV1 = 0.97f;
        eng.addTexturedLimb(rElb * 0.96f, rElb * 0.96f, rElb * 0.86f, rElb * 0.82f, rWri, rWri * 0.86f, foreLen, 14,
                fU0, fV0, fU1, fV1, 0xFFFFFFFF, elbowGloves ? 38f : 14f, elbowGloves ? 0.52f : 0.12f);

        // Expressive animated 2-DOF wrist + sculpted palm + graceful tapered fingers + thumb!
        eng.translate(0f, -foreLen, 0f);
        eng.rotateX(wristPitch);
        eng.rotateZ(wristRoll);
        int handCol = elbowGloves ? 0xFF1A1C24 : skinCol;
        eng.addEllipsoid(0f, -0.028f, 0.002f, rWri * 1.16f, 0.035f, rWri * 0.56f, 10, 6, handCol, 14f, 0.12f, false);
        eng.addTexturedLimb(rWri * 1.02f, rWri * 0.50f, rWri * 0.88f, rWri * 0.40f, rWri * 0.42f, rWri * 0.22f, 0.100f, 10,
                fU0, fV0, fU1, fV1, 0xFFFFFFFF, 14f, 0.12f);
        eng.addEllipsoid(-sideSign * rWri * 0.92f, -0.036f, 0.014f, rWri * 0.34f, 0.024f, rWri * 0.32f, 8, 5, handCol, 14f, 0.10f, false);

        if (holdStageMic) {
            eng.push();
            eng.translate(0f, -0.052f, 0.034f);
            eng.rotateX(1.32f);
            eng.addCylinder(0f, 0f, 0f, 0.017f, 0.013f, 0.175f, 10, 0xFF1A1D26);
            eng.addEllipsoid(0f, 0.106f, 0f, 0.025f, 0.029f, 0.025f, 10, 6, 0xFFCBD5E1, 52f, 0.88f, false);
            eng.pop();
        }

        eng.pop();
    }

    // ---- 4. UV-TEXTURED REALISTIC SCULPTED HEAD (ZERO BLOW-UP DOLL PRIMITIVES!) ----

    private static void emitTexturedHead(LowPolyEngine3D eng, CharacterModel m, DanceState st,
                                         boolean isFemale, int skinCol, int accentCol, float beat, float bounce) {
        if (m.isHuman()) {
            boolean female = (m.base == CharacterModel.BASE_FEMALE);
            boolean popShape = female && (m.faceIdx == 6);
            // Denser 12-ring x 24-slice sculpted human head for smooth oval cheeks, jaw, brow & chin!
            // Mapped to TL Quadrant (0..0.5, 0..0.5) where front center is u=0.25, eyes at v~0.25, lips at v~0.36!
            float[] y  = {0.000f, 0.022f, 0.048f, 0.078f, 0.110f, 0.142f, 0.174f, 0.204f, 0.234f, 0.260f, 0.280f, 0.294f};
            float[] cx = {0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f};
            float[] cz = {0.022f, 0.019f, 0.016f, 0.013f, 0.010f, 0.008f, 0.005f, 0.002f, -0.003f, -0.007f, -0.010f, -0.012f};
            float[] rx = popShape
                    // Cute, realistic French-pop oval: slender jawline, soft cheeks, petite chin
                    ? new float[]{0.024f, 0.054f, 0.080f, 0.100f, 0.113f, 0.116f, 0.115f, 0.112f, 0.105f, 0.090f, 0.067f, 0.038f}
                    : (female
                    ? new float[]{0.030f, 0.062f, 0.088f, 0.104f, 0.113f, 0.116f, 0.116f, 0.113f, 0.105f, 0.090f, 0.068f, 0.040f}
                    : new float[]{0.044f, 0.082f, 0.102f, 0.114f, 0.122f, 0.124f, 0.123f, 0.118f, 0.110f, 0.094f, 0.072f, 0.044f});
            float[] rf = popShape
                    ? new float[]{0.036f, 0.078f, 0.102f, 0.116f, 0.123f, 0.124f, 0.122f, 0.119f, 0.110f, 0.092f, 0.068f, 0.038f}
                    : (female
                    ? new float[]{0.042f, 0.084f, 0.106f, 0.118f, 0.124f, 0.124f, 0.122f, 0.119f, 0.110f, 0.092f, 0.068f, 0.039f}
                    : new float[]{0.052f, 0.094f, 0.114f, 0.124f, 0.129f, 0.128f, 0.126f, 0.123f, 0.114f, 0.096f, 0.072f, 0.042f});
            float[] rb = female
                    ? new float[]{0.028f, 0.068f, 0.098f, 0.118f, 0.130f, 0.138f, 0.141f, 0.140f, 0.132f, 0.112f, 0.082f, 0.046f}
                    : new float[]{0.036f, 0.076f, 0.106f, 0.124f, 0.136f, 0.142f, 0.145f, 0.144f, 0.136f, 0.116f, 0.086f, 0.050f};

            eng.addTexturedLoft(y, cx, cz, rx, rf, rb, 24, true, true,
                    0.005f, 0.005f, 0.495f, 0.495f, 0xFFFFFFFF, 12f, 0.10f);

            // Refined subtle 3D sculpted nose (delicate & compact on Paris Pop / female base)
            float ns = popShape ? 0.86f : (female ? 0.94f : 1.06f);
            eng.addEllipsoid(0f, 0.114f, 0.132f, 0.010f * ns, 0.012f * ns, 0.015f * ns, 10, 6, darken(skinCol, 0.97f), 14f, 0.14f, false);
            eng.addEllipsoid(0f, 0.138f, 0.127f, 0.008f * ns, 0.020f * ns, 0.011f * ns, 8, 5, skinCol, 12f, 0.10f, false);

            // Delicate Ears
            eng.addEllipsoid(-0.117f, 0.134f, -0.006f, 0.013f, 0.028f, 0.017f, 8, 5, darken(skinCol, 0.94f), 12f, 0.08f, false);
            eng.addEllipsoid( 0.117f, 0.134f, -0.006f, 0.013f, 0.028f, 0.017f, 8, 5, darken(skinCol, 0.94f), 12f, 0.08f, false);

            // Concert Headset Mic: ear clip + curved boom arm clearing the cheek + mic capsule near mouth corner
            if (m.headgearIdx == 0) {
                int micCol = 0xFF1A1E28;
                // Ear clip / over-ear anchor pad
                eng.addEllipsoid(0.123f, 0.134f, -0.006f, 0.012f, 0.024f, 0.016f, 8, 5, micCol, 28f, 0.38f, false);
                // Smooth curved wire boom hugging outside the cheek contour (never clips skin!)
                float[][] boomPts = {
                        {0.126f, 0.124f, 0.012f},
                        {0.128f, 0.112f, 0.048f},
                        {0.120f, 0.100f, 0.086f},
                        {0.104f, 0.090f, 0.118f},
                        {0.080f, 0.084f, 0.138f},
                        {0.056f, 0.082f, 0.146f}
                };
                for (int i = 0; i < boomPts.length - 1; i++) {
                    float[] a = boomPts[i], b = boomPts[i + 1];
                    float mx = (a[0] + b[0]) * 0.5f, my = (a[1] + b[1]) * 0.5f, mz = (a[2] + b[2]) * 0.5f;
                    eng.addEllipsoid(mx, my, mz, 0.0045f, 0.0045f, 0.020f, 6, 4, micCol, 28f, 0.40f, false);
                    eng.addEllipsoid(b[0], b[1], b[2], 0.0045f, 0.0045f, 0.0045f, 6, 4, micCol, 28f, 0.40f, false);
                }
                // Foam windscreen mic capsule cleanly poised beside mouth corner
                eng.addEllipsoid(0.048f, 0.081f, 0.148f, 0.012f, 0.009f, 0.010f, 8, 5, 0xFF10131A, 16f, 0.22f, false);
            } else if (m.headgearIdx == 1) {
                // Crystal Chandelier Drop Earrings
                for (float side : new float[]{-1f, 1f}) {
                    eng.addEllipsoid(side * 0.124f, 0.094f, 0.005f, 0.008f, 0.020f, 0.008f, 8, 5, 0xFFF8FAFC, 72f, 1.0f, false);
                    eng.addEllipsoid(side * 0.126f, 0.068f, 0.007f, 0.007f, 0.015f, 0.007f, 8, 5, 0xFFE2E8F0, 72f, 1.0f, false);
                }
            }
            return;
        }

        // ---- UV-TEXTURED HIGH-FIDELITY MASCOT HEADS (Star Fox / Ratchet & Clank style!) ----
        int cream = 0xFFFFF6E8;
        int dark = 0xFF141824;

        if (m.base == CharacterModel.BASE_BOT) {
            eng.addEllipsoid(0f, 0.150f, -0.012f, 0.148f, 0.154f, 0.152f, 18, 10, skinCol, 58f, 0.92f, false);
            eng.addEllipsoid(0f, 0.150f, 0.075f, 0.128f, 0.094f, 0.116f, 16, 8, 0xFF0A0F1E, 68f, 0.96f, false);
            int glow = LowPolyEngine3D.blend(accentCol, 0xFFFFFFFF, 0.30f * bounce);
            eng.addEllipsoid(-0.050f, 0.168f, 0.192f, 0.027f, 0.022f, 0.010f, 10, 5, glow, 16f, 0f, true);
            eng.addEllipsoid( 0.050f, 0.168f, 0.192f, 0.027f, 0.022f, 0.010f, 10, 5, glow, 16f, 0f, true);
            eng.addFrontDecal(0f, 0.114f, 0.194f, 0.092f, 0.014f + 0.018f * bounce, glow);
            eng.addEllipsoid(-0.154f, 0.150f, -0.008f, 0.026f, 0.054f, 0.054f, 10, 6, accentCol, 52f, 0.85f, false);
            eng.addEllipsoid( 0.154f, 0.150f, -0.008f, 0.026f, 0.054f, 0.054f, 10, 6, accentCol, 52f, 0.85f, false);
            return;
        }
        if (m.base == CharacterModel.BASE_FROG) {
            eng.addEllipsoid(0f, 0.134f, 0f, 0.168f, 0.120f, 0.148f, 16, 10, skinCol, 30f, 0.45f, false);
            eng.addEllipsoid(0f, 0.090f, 0.044f, 0.140f, 0.070f, 0.110f, 12, 6, 0xFFDCFCE7, 22f, 0.28f, false);
            for (int side = -1; side <= 1; side += 2) {
                eng.addEllipsoid(side * 0.092f, 0.244f, 0.048f, 0.056f, 0.056f, 0.056f, 12, 8, skinCol, 30f, 0.48f, false);
                eng.addEllipsoid(side * 0.092f, 0.244f, 0.092f, 0.036f, 0.036f, 0.025f, 10, 6, 0xFFFFFFFF, 52f, 0.85f, false);
                eng.addEllipsoid(side * 0.092f, 0.244f, 0.110f, 0.020f, 0.020f, 0.014f, 8, 5, dark, 56f, 0.92f, false);
            }
            return;
        }

        // Textured plush fur sculpted head loft (uses TL mascot face texture with illustrated eyes & fur!)
        float[] my  = {0.012f, 0.055f, 0.105f, 0.155f, 0.205f, 0.252f, 0.286f};
        float[] mc  = {0f, 0f, 0f, 0f, 0f, 0f, 0f};
        float[] mrx = {0.068f, 0.124f, 0.148f, 0.150f, 0.138f, 0.108f, 0.054f};
        float[] mrz = {0.064f, 0.118f, 0.142f, 0.144f, 0.134f, 0.104f, 0.052f};
        eng.addTexturedLoft(my, mc, mc, mrx, mrz, mrz, 18, true, true,
                0.005f, 0.005f, 0.495f, 0.495f, 0xFFFFFFFF, 14f, 0.14f);

        switch (m.base) {
            case CharacterModel.BASE_FOX:
                eng.addEllipsoid(-0.128f, 0.105f, 0.028f, 0.066f, 0.048f, 0.058f, 10, 6, cream, 12f, 0.10f, false);
                eng.addEllipsoid( 0.128f, 0.105f, 0.028f, 0.066f, 0.048f, 0.058f, 10, 6, cream, 12f, 0.10f, false);
                eng.push(); eng.translate(0f, 0.105f, 0.128f); eng.rotateX(1.52f);
                eng.addSolidLoft(new float[]{-0.12f, -0.06f, 0f}, new float[]{0,0,0}, new float[]{0,0,0},
                        new float[]{0.024f, 0.046f, 0.064f}, new float[]{0.022f, 0.038f, 0.052f}, new float[]{0.022f, 0.038f, 0.052f},
                        cream, 12, true, true, 14f, 0.14f);
                eng.pop();
                eng.addEllipsoid(0f, 0.110f, 0.244f, 0.026f, 0.020f, 0.020f, 10, 6, dark, 52f, 0.88f, false);
                emitSculptedEar(eng, -0.112f, 0.250f, -0.01f, 0.060f, 0.180f, -0.26f, skinCol, cream);
                emitSculptedEar(eng,  0.112f, 0.250f, -0.01f, 0.060f, 0.180f,  0.26f, skinCol, cream);
                break;
            case CharacterModel.BASE_CAT:
                eng.addEllipsoid(0f, 0.102f, 0.130f, 0.058f, 0.040f, 0.042f, 10, 6, LowPolyEngine3D.blend(skinCol, 0xFFFFFFFF, 0.35f), 14f, 0.14f, false);
                eng.addEllipsoid(0f, 0.116f, 0.168f, 0.020f, 0.014f, 0.014f, 8, 5, 0xFFF472B6, 44f, 0.72f, false);
                emitSculptedEar(eng, -0.106f, 0.248f, 0f, 0.054f, 0.148f, -0.24f, skinCol, 0xFFF9A8D4);
                emitSculptedEar(eng,  0.106f, 0.248f, 0f, 0.054f, 0.148f,  0.24f, skinCol, 0xFFF9A8D4);
                break;
            case CharacterModel.BASE_BUNNY:
                eng.addEllipsoid(0f, 0.106f, 0.132f, 0.052f, 0.038f, 0.038f, 10, 6, cream, 14f, 0.12f, false);
                eng.addEllipsoid(0f, 0.120f, 0.166f, 0.019f, 0.014f, 0.014f, 8, 5, 0xFFF472B6, 44f, 0.72f, false);
                float eb = (float) Math.sin(beat * Math.PI * 2f) * 0.16f;
                for (int side = -1; side <= 1; side += 2) {
                    eng.push(); eng.translate(side * 0.070f, 0.266f, -0.01f); eng.rotateZ(-side * (0.14f + eb));
                    eng.addEllipsoid(0f, 0.156f, 0f, 0.046f, 0.175f, 0.032f, 12, 8, skinCol, 14f, 0.15f, false);
                    eng.addEllipsoid(0f, 0.152f, 0.018f, 0.026f, 0.125f, 0.018f, 10, 6, 0xFFF9A8D4, 12f, 0.12f, false);
                    eng.pop();
                }
                break;
            case CharacterModel.BASE_BEAR:
                eng.addEllipsoid(0f, 0.106f, 0.134f, 0.072f, 0.054f, 0.056f, 12, 6, LowPolyEngine3D.blend(skinCol, 0xFFFFF4E6, 0.48f), 14f, 0.16f, false);
                eng.addEllipsoid(0f, 0.126f, 0.184f, 0.030f, 0.022f, 0.020f, 10, 6, dark, 52f, 0.88f, false);
                eng.addEllipsoid(-0.126f, 0.264f, -0.01f, 0.054f, 0.054f, 0.036f, 12, 6, skinCol, 14f, 0.15f, false);
                eng.addEllipsoid( 0.126f, 0.264f, -0.01f, 0.054f, 0.054f, 0.036f, 12, 6, skinCol, 14f, 0.15f, false);
                break;
            case CharacterModel.BASE_DUCK:
                eng.addEllipsoid(0f, 0.108f, 0.166f, 0.072f, 0.028f, 0.080f, 12, 8, 0xFFF97316, 28f, 0.48f, false);
                eng.addEllipsoid(0f, 0.088f, 0.148f, 0.054f, 0.016f, 0.060f, 10, 6, 0xFFEA580C, 24f, 0.36f, false);
                eng.addEllipsoid(0f, 0.296f, 0.01f, 0.036f, 0.050f, 0.044f, 10, 6, skinCol, 16f, 0.20f, false);
                break;
        }
    }

    private static void emitSculptedEar(LowPolyEngine3D eng, float x, float y, float z,
                                        float baseR, float h, float tiltZ, int outerCol, int innerCol) {
        eng.push();
        eng.translate(x, y, z);
        eng.rotateZ(tiltZ);
        float[] ey = {0f, h * 0.52f, h}, ec = {0f, 0f, 0f};
        float[] rx = {baseR, baseR * 0.62f, 0.008f}, rz = {baseR * 0.65f, baseR * 0.42f, 0.008f};
        eng.addSolidLoft(ey, ec, ec, rx, rz, rz, outerCol, 10, true, true, 14f, 0.16f);
        eng.addEllipsoid(0f, h * 0.36f, baseR * 0.30f, baseR * 0.42f, h * 0.28f, baseR * 0.22f, 8, 5, innerCol, 10f, 0.1f, false);
        eng.pop();
    }

    // ---- 5. SILKY UV-TEXTURED HAIR SHEETS (PARIS POP FLIPPED BOB + DUA WAVY CASCADE!) ----

    private static void emitTexturedHair(LowPolyEngine3D eng, CharacterModel m, DanceState st,
                                         boolean isFemale, int hairCol, float bounce) {
        if (m.hairIdx == 9) return;
        float lagX = st.hairLagX;
        float lagZ = st.hairLagZ;
        float flare = st.spinFlare;

        // Smooth UV-textured fitted hair crown cap with natural rounded hair volume on top (zero flat crown!)
        if (m.isHuman() && m.hairIdx != 8) {
            float[] cy  = {0.175f, 0.232f, 0.274f, 0.306f, 0.324f};
            float[] cx  = {0f, 0f, 0f, 0f, 0f};
            float[] cz  = {-0.020f, -0.014f, -0.010f, -0.008f, -0.008f};
            float[] rx  = {0.125f, 0.132f, 0.122f, 0.090f, 0.038f};
            float[] rf  = {0.016f, 0.106f, 0.122f, 0.094f, 0.038f};
            float[] rb  = {0.148f, 0.154f, 0.142f, 0.108f, 0.048f};
            eng.addTexturedLoft(cy, cx, cz, rx, rf, rb, 22, false, true,
                    0.02f, 0.52f, 0.48f, 0.78f, 0xFFFFFFFF, 30f, 0.44f);
        }

        switch (m.hairIdx) {
            case 0: // ICONIC PARIS POP CENTER-PART CHIN-LENGTH SOFT LAYERED BOB (feathered tapered tips like pop style!)
            {
                for (int side = -1; side <= 1; side += 2) {
                    float[][] bobOuter = {
                            {side * 0.028f, 0.312f, 0.046f, 0.040f, 0.011f},
                            {side * 0.102f, 0.258f, 0.064f, 0.048f, 0.013f},
                            {side * 0.122f + lagX * 0.14f, 0.158f, 0.052f, 0.046f, 0.012f},
                            {side * 0.110f + lagX * 0.24f + side * flare * 0.03f, 0.072f, 0.042f + lagZ * 0.12f, 0.034f, 0.010f},
                            {side * 0.126f + lagX * 0.40f + side * flare * 0.05f, 0.022f, 0.028f + lagZ * 0.18f, 0.016f, 0.006f}
                    };
                    eng.addTexturedHairSheet(bobOuter, 0.04f, 0.52f, 0.46f, 0.98f, 0.62f);

                    // Wispy tapered inner cheek-grazing strand curving gently under the jaw!
                    float[][] bobInner = {
                            {side * 0.046f, 0.296f, 0.070f, 0.026f, 0.009f},
                            {side * 0.094f, 0.232f, 0.088f, 0.028f, 0.009f},
                            {side * 0.104f + lagX * 0.12f, 0.136f, 0.078f, 0.024f, 0.008f},
                            {side * 0.084f + lagX * 0.22f, 0.046f, 0.066f + lagZ * 0.10f, 0.013f, 0.006f}
                    };
                    eng.addTexturedHairSheet(bobInner, 0.06f, 0.54f, 0.44f, 0.96f, 0.56f);
                }
                // 7 softly layered & tapered back bob panels curving smoothly around the nape
                float[] bxArr = {-0.120f, -0.080f, -0.040f, 0f, 0.040f, 0.080f, 0.120f};
                for (int i = 0; i < bxArr.length; i++) {
                    float bx = bxArr[i];
                    float edge = Math.abs(bx) / 0.120f;
                    float zB = -0.092f - (1f - edge * 0.72f) * 0.044f;
                    float[][] bobBack = {
                            {bx * 0.80f, 0.276f, zB * 0.68f, 0.044f, 0.012f},
                            {bx * 1.00f, 0.162f, zB - 0.014f, 0.048f, 0.013f},
                            {bx * 0.94f + lagX * 0.22f, 0.072f, zB - 0.008f + lagZ * 0.14f - flare * 0.02f, 0.038f, 0.011f},
                            {bx * 1.06f + lagX * 0.36f, 0.020f + edge * 0.012f, zB - 0.020f + lagZ * 0.20f - flare * 0.06f, 0.018f, 0.006f}
                    };
                    eng.addTexturedHairSheet(bobBack, 0.04f, 0.52f, 0.46f, 0.98f, 0.60f);
                }
                break;
            }
            case 10: // PARIS POP CUTE LAYERED BRUNETTE HAIR + SOFT SIDE-SWEPT BANGS (hugs head & curves naturally!)
            {
                // Seamless overlapping soft side-swept bangs sweeping smoothly across forehead (zero gap!)
                float[][] bangsRight = {
                        {-0.036f, 0.296f, 0.074f, 0.056f, 0.012f},
                        { 0.016f, 0.264f, 0.120f, 0.058f, 0.012f},
                        { 0.068f, 0.228f, 0.126f, 0.048f, 0.011f},
                        { 0.108f, 0.192f, 0.098f, 0.032f, 0.009f}
                };
                eng.addTexturedHairSheet(bangsRight, 0.06f, 0.54f, 0.44f, 0.94f, 0.54f);

                float[][] bangsLeft = {
                        {-0.032f, 0.295f, 0.076f, 0.048f, 0.011f},
                        {-0.074f, 0.254f, 0.114f, 0.048f, 0.011f},
                        {-0.110f, 0.204f, 0.098f, 0.040f, 0.010f},
                        {-0.126f, 0.145f, 0.068f, 0.030f, 0.009f}
                };
                eng.addTexturedHairSheet(bangsLeft, 0.06f, 0.54f, 0.44f, 0.94f, 0.52f);

                // Soft cheek- and jaw-framing tapered locks hugging the face & draping softly to shoulders
                for (int side = -1; side <= 1; side += 2) {
                    float[][] frontLock = {
                            {side * 0.028f, 0.292f, 0.066f, 0.044f, 0.011f},
                            {side * 0.104f, 0.232f, 0.068f, 0.048f, 0.012f},
                            {side * 0.126f + lagX * 0.14f, 0.132f, 0.042f, 0.046f, 0.012f},
                            {side * 0.124f + lagX * 0.30f + side * flare * 0.04f, 0.025f, 0.030f + lagZ * 0.16f, 0.042f, 0.011f},
                            {side * 0.138f + lagX * 0.52f + side * flare * 0.07f, -0.095f, 0.026f + lagZ * 0.28f, 0.030f, 0.009f}
                    };
                    eng.addTexturedHairSheet(frontLock, 0.04f, 0.52f, 0.46f, 0.98f, 0.58f);
                }

                // 7 curved, softly layered brunette back sheets hugging the neck & curving gracefully over shoulders
                float[] backX = {-0.132f, -0.088f, -0.044f, 0f, 0.044f, 0.088f, 0.132f};
                for (int i = 0; i < backX.length; i++) {
                    float bx = backX[i];
                    float edge = Math.abs(bx) / 0.132f;
                    float zB = -0.096f - (1f - edge * 0.72f) * 0.042f;
                    float swayTip = (float) Math.sin(st.timeSec * 3.0f + i * 0.75f) * 0.009f;
                    float lenY = -0.34f + edge * 0.07f; // Soft U-shaped layered hem!
                    float[][] layeredBack = {
                            {bx * 0.80f, 0.264f, zB * 0.68f, 0.046f, 0.013f},
                            {bx * 1.00f, 0.148f, zB - 0.016f, 0.050f, 0.014f},
                            {bx * 0.98f + lagX * 0.26f, 0.015f, zB - 0.018f + lagZ * 0.22f - flare * 0.03f, 0.050f, 0.013f},
                            {bx * 1.04f + lagX * 0.54f + swayTip, lenY * 0.55f, zB - 0.024f + lagZ * 0.48f - flare * 0.08f, 0.046f, 0.011f},
                            {bx * 1.12f + lagX * 0.86f - swayTip, lenY, zB - 0.040f + lagZ * 0.72f - flare * 0.14f, 0.030f, 0.008f}
                    };
                    eng.addTexturedHairSheet(layeredBack, 0.04f, 0.52f, 0.46f, 0.98f, 0.60f);
                }
                break;
            }
            case 1: // LONG WAVY CASCADE (Dua Lipa Live From Mexico)
            case 4: // GLAM SIDE WAVES
            {
                for (int side = -1; side <= 1; side += 2) {
                    float[][] wave = {
                            {side * 0.016f, 0.294f, 0.072f, 0.046f, 0.012f},
                            {side * 0.096f, 0.244f, 0.078f, 0.050f, 0.014f},
                            {side * 0.132f + lagX * 0.18f, 0.140f, 0.052f, 0.050f, 0.014f},
                            {side * 0.142f + lagX * 0.42f, 0.015f, 0.030f + lagZ * 0.22f, 0.052f, 0.014f},
                            {side * 0.152f + lagX * 0.72f, -0.155f, 0.008f + lagZ * 0.45f, 0.048f, 0.012f},
                            {side * 0.136f + lagX * 0.96f, -0.320f, -0.014f + lagZ * 0.65f, 0.032f, 0.010f}
                    };
                    eng.addTexturedHairSheet(wave, 0.04f, 0.52f, 0.46f, 0.98f, 0.60f);
                }
                float[] backOffsets = {-0.135f, -0.068f, 0f, 0.068f, 0.135f};
                for (int i = 0; i < backOffsets.length; i++) {
                    float bx = backOffsets[i];
                    float wig = (float) Math.sin(st.timeSec * 3.4f + i * 1.0f) * 0.018f;
                    float zB = -0.095f - (1f - Math.abs(bx) * 3.8f) * 0.040f;
                    float[][] backWave = {
                            {bx * 0.80f, 0.262f, zB * 0.68f, 0.058f, 0.015f},
                            {bx * 1.06f, 0.138f, zB - 0.022f, 0.064f, 0.016f},
                            {bx * 1.22f + lagX * 0.38f + wig, -0.010f, zB - 0.038f + lagZ * 0.35f, 0.066f, 0.016f},
                            {bx * 1.30f + lagX * 0.74f - wig, -0.180f, zB - 0.046f + lagZ * 0.68f, 0.062f, 0.014f},
                            {bx * 1.22f + lagX * 1.08f + wig, -0.360f, zB - 0.040f + lagZ * 0.98f, 0.048f, 0.012f},
                            {bx * 1.10f + lagX * 1.35f, -0.495f, zB - 0.030f + lagZ * 1.15f, 0.028f, 0.009f}
                    };
                    eng.addTexturedHairSheet(backWave, 0.04f, 0.52f, 0.46f, 0.98f, 0.58f);
                }
                break;
            }
            case 2: // SLEEK HIGH PONYTAIL
                eng.addEllipsoid(0f, 0.288f, -0.118f, 0.046f, 0.040f, 0.042f, 10, 6, 0xFFF43F5E, 32f, 0.55f, false);
                float[][] pony = {
                        {0f, 0.288f, -0.132f, 0.052f, 0.020f},
                        {lagX * 0.4f, 0.200f, -0.210f + lagZ * 0.4f, 0.072f, 0.024f},
                        {lagX * 0.9f, 0.030f, -0.240f + lagZ * 0.85f, 0.076f, 0.024f},
                        {lagX * 1.3f, -0.180f, -0.228f + lagZ * 1.2f, 0.056f, 0.018f},
                        {lagX * 1.6f, -0.340f, -0.198f + lagZ * 1.4f, 0.028f, 0.012f}
                };
                eng.addTexturedHairSheet(pony, 0.04f, 0.52f, 0.46f, 0.98f, 0.62f);
                break;
            case 3: // SPIKY ARCADE
                int count = m.isHuman() ? 2 : 1;
                for (int i = -count; i <= count; i++) {
                    eng.push();
                    eng.translate(i * 0.038f, 0.274f, 0.042f - Math.abs(i) * 0.020f);
                    eng.rotateZ(-i * 0.22f); eng.rotateX(0.32f);
                    eng.addEllipsoid(0f, 0.052f, 0f, 0.030f, 0.066f, 0.036f, 10, 6, hairCol, 32f, 0.52f, false);
                    eng.pop();
                }
                break;
            case 5: // TWIN SPACE BUNS
                eng.addEllipsoid(-0.134f, 0.302f + bounce * 0.014f, -0.02f, 0.062f, 0.062f, 0.062f, 12, 8, hairCol, 32f, 0.52f, false);
                eng.addEllipsoid( 0.134f, 0.302f + bounce * 0.014f, -0.02f, 0.062f, 0.062f, 0.062f, 12, 8, hairCol, 32f, 0.52f, false);
                break;
            case 6: // VOLUMINOUS CURLS
                for (int i = 0; i < 7; i++) {
                    double a = (i * Math.PI * 2.0) / 7.0;
                    eng.addEllipsoid((float) Math.cos(a) * 0.122f, 0.252f + (i % 2) * 0.026f, (float) Math.sin(a) * 0.122f - 0.02f,
                            0.080f, 0.080f, 0.080f, 10, 6, hairCol, 22f, 0.35f, false);
                }
                break;
            case 7: // POMPADOUR
                eng.addEllipsoid(0f, 0.298f, 0.050f, 0.086f, 0.060f, 0.126f, 12, 6, hairCol, 36f, 0.60f, false);
                break;
            case 8: // CYBER MOHAWK
                for (int i = 0; i < 5; i++) {
                    eng.addEllipsoid(0f, 0.298f, 0.072f - i * 0.050f, 0.022f, 0.074f, 0.038f, 10, 6, hairCol, 38f, 0.65f, false);
                }
                break;
        }
    }

    // ---- 6. JEWELRY, HEADGEAR, BACK FLAIR & TAILS ----

    private static void emitDelicateCrystalChoker(LowPolyEngine3D eng, float r, float y) {
        eng.addCylinder(0f, y, 0f, r, r * 1.04f, 0.016f, 16, 0xFFDCE4F2);
        int gems = 9;
        for (int i = 0; i < gems; i++) {
            double ang = Math.PI * 0.15 + (i * Math.PI * 0.70) / (gems - 1);
            float sx = (float) Math.cos(ang) * (r + 0.004f);
            float sz = (float) Math.sin(ang) * (r + 0.004f);
            eng.addEllipsoid(sx, y - 0.013f, sz, 0.006f, 0.011f, 0.005f, 6, 4, 0xFFFFFFFF, 80f, 1.0f, false);
        }
    }

    private static void emitSculptedHeadgear(LowPolyEngine3D eng, CharacterModel m,
                                             int accentCol, int outfitCol, float beat) {
        switch (m.headgearIdx) {
            case 3: // DJ Headphones
                eng.addEllipsoid(0f, 0.302f, 0f, 0.142f, 0.026f, 0.038f, 12, 6, 0xFF1E293B, 38f, 0.62f, false);
                eng.addEllipsoid(-0.148f, 0.148f, 0f, 0.032f, 0.062f, 0.062f, 12, 6, 0xFF1E293B, 38f, 0.62f, false);
                eng.addEllipsoid( 0.148f, 0.148f, 0f, 0.032f, 0.062f, 0.062f, 12, 6, 0xFF1E293B, 38f, 0.62f, false);
                eng.addEllipsoid(-0.172f, 0.148f, 0f, 0.012f, 0.036f, 0.036f, 8, 5, accentCol, 16f, 0f, true);
                eng.addEllipsoid( 0.172f, 0.148f, 0f, 0.012f, 0.036f, 0.036f, 8, 5, accentCol, 16f, 0f, true);
                break;
            case 4: // Concert Shades
                eng.addEllipsoid(-0.048f, 0.164f, 0.132f, 0.044f, 0.024f, 0.015f, 10, 5, 0xFF0E1018, 68f, 0.95f, false);
                eng.addEllipsoid( 0.048f, 0.164f, 0.132f, 0.044f, 0.024f, 0.015f, 10, 5, 0xFF0E1018, 68f, 0.95f, false);
                eng.addTaperedBox(0f, 0.170f, 0.138f, 0.036f, 0.01f, 0.036f, 0.01f, 0.008f, 0xFFFACC15, false);
                break;
            case 5: // Arcade Crown
                eng.addCylinder(0f, 0.302f, 0f, 0.084f, 0.076f, 0.044f, 12, 0xFFFACC15);
                for (int i = -1; i <= 1; i++) {
                    eng.addEllipsoid(i * 0.044f, 0.340f, 0.050f, 0.015f, 0.032f, 0.015f, 8, 5, 0xFFFDE047, 68f, 0.92f, false);
                }
                break;
            case 6: // Bucket Hat
                eng.addCylinder(0f, 0.294f, 0f, 0.114f, 0.140f, 0.098f, 14, outfitCol);
                eng.addCylinder(0f, 0.242f, 0f, 0.142f, 0.204f, 0.032f, 14, accentCol);
                break;
            case 7: // Backwards Cap
                eng.addEllipsoid(0f, 0.256f, 0f, 0.136f, 0.088f, 0.142f, 14, 6, outfitCol, 18f, 0.25f, false);
                eng.addEllipsoid(0f, 0.228f, -0.148f, 0.110f, 0.016f, 0.090f, 10, 5, accentCol, 18f, 0.25f, false);
                break;
            case 8: // Velvet Ribbon
                eng.addEllipsoid(-0.066f, 0.294f, 0.025f, 0.060f, 0.036f, 0.024f, 10, 6, accentCol, 24f, 0.32f, false);
                eng.addEllipsoid( 0.066f, 0.294f, 0.025f, 0.060f, 0.036f, 0.024f, 10, 6, accentCol, 24f, 0.32f, false);
                eng.addEllipsoid( 0f, 0.294f, 0.034f, 0.022f, 0.022f, 0.022f, 8, 5, 0xFFFFFFFF, 52f, 0.85f, false);
                break;
            case 9: // Floating Halo Ring
                float hy = 0.384f + (float) Math.sin(beat * Math.PI) * 0.020f;
                eng.addCylinder(0f, hy, 0f, 0.138f, 0.138f, 0.015f, 16, accentCol);
                break;
        }
    }

    private static void emitBackAndWrap(LowPolyEngine3D eng, CharacterModel m, float beat, float bounce,
                                        int outfitCol, int accentCol) {
        switch (m.backIdx) {
            case 0: // Sleek Draped Stage Shawl (flows behind back cleanly, zero pompom balls!)
                eng.push();
                eng.translate(0f, 0.34f, -0.135f);
                eng.rotateX(0.14f + bounce * 0.10f);
                eng.addTaperedBox(0f, -0.18f, -0.02f, 0.42f, 0.032f, 0.52f, 0.026f, 0.44f, 0xFF1A1620, false);
                eng.pop();
                break;
            case 3: // Graceful Mid-Back Crystal Wings
                float flap = 0.42f + bounce * 0.34f;
                for (int side = -1; side <= 1; side += 2) {
                    eng.push();
                    eng.translate(side * 0.065f, 0.30f, -0.135f);
                    eng.rotateY(-side * flap); eng.rotateZ(side * 0.32f);
                    eng.addEllipsoid(side * 0.22f, 0.09f, -0.04f, 0.23f, 0.085f, 0.022f, 12, 6, 0xFFF8FAFC, 52f, 0.85f, false);
                    eng.addEllipsoid(side * 0.16f, -0.04f, -0.04f, 0.16f, 0.065f, 0.020f, 10, 5, accentCol, 52f, 0.78f, false);
                    eng.pop();
                }
                break;
            case 4: // Twin Jet Pack
                eng.addCylinder(-0.080f, 0.26f, -0.155f, 0.054f, 0.054f, 0.26f, 12, 0xFFCBD5E1);
                eng.addCylinder( 0.080f, 0.26f, -0.155f, 0.054f, 0.054f, 0.26f, 12, 0xFFCBD5E1);
                eng.addEllipsoid(-0.080f, 0.08f - bounce * 0.05f, -0.155f, 0.040f, 0.082f + bounce * 0.06f, 0.040f, 8, 5, 0xFF22D3EE, 16f, 0f, true);
                eng.addEllipsoid( 0.080f, 0.08f - bounce * 0.05f, -0.155f, 0.040f, 0.082f + bounce * 0.06f, 0.040f, 8, 5, 0xFF22D3EE, 16f, 0f, true);
                break;
            case 5: // Hero Flowing Cape
                eng.push(); eng.translate(0f, 0.42f, -0.12f); eng.rotateX(0.18f + bounce * 0.15f);
                eng.addTaperedBox(0f, -0.34f, -0.02f, 0.32f, 0.022f, 0.54f, 0.022f, 0.70f, accentCol, false);
                eng.pop();
                break;
            case 6: // Mini Backpack
                eng.addEllipsoid(0f, 0.25f, -0.155f, 0.136f, 0.165f, 0.080f, 12, 6, accentCol, 24f, 0.36f, false);
                break;
            case 7: // Retro Boombox
                eng.push(); eng.translate(0f, 0.26f, -0.17f); eng.rotateZ(0.18f);
                eng.addBox(0f, 0f, 0f, 0.42f, 0.19f, 0.105f, 0xFF2B344B);
                eng.addEllipsoid(-0.125f, 0f, -0.058f, 0.058f, 0.058f, 0.016f, 10, 5, accentCol, 16f, 0f, true);
                eng.addEllipsoid( 0.125f, 0f, -0.058f, 0.058f, 0.058f, 0.016f, 10, 5, accentCol, 16f, 0f, true);
                eng.pop();
                break;
        }
    }

    private static void emitSpeciesTail(LowPolyEngine3D eng, CharacterModel m, float beat, float bounce,
                                        int skinCol, int accentCol) {
        float wag = (float) Math.sin(beat * Math.PI * 2f) * 0.35f;
        switch (m.base) {
            case CharacterModel.BASE_FOX:
                eng.push(); eng.translate(0f, 0f, -0.16f); eng.rotateY(wag); eng.rotateX(-0.55f);
                eng.addEllipsoid(0f, -0.04f, -0.16f, 0.092f, 0.092f, 0.195f, 12, 6, skinCol, 12f, 0.14f, false);
                eng.addEllipsoid(0f, -0.02f, -0.33f, 0.070f, 0.070f, 0.118f, 10, 6, 0xFFFFF6E8, 12f, 0.12f, false);
                eng.pop();
                break;
            case CharacterModel.BASE_CAT:
                eng.push(); eng.translate(0f, 0.02f, -0.15f); eng.rotateY(wag * 1.2f);
                eng.addEllipsoid(0f, 0.12f, -0.14f, 0.028f, 0.14f, 0.028f, 8, 5, skinCol, 16f, 0.2f, false);
                eng.addEllipsoid(wag * 0.18f, 0.28f, -0.18f, 0.024f, 0.12f, 0.024f, 8, 5, accentCol, 16f, 0.2f, false);
                eng.pop();
                break;
            case CharacterModel.BASE_BUNNY:
                eng.addEllipsoid(0f, 0f, -0.18f, 0.086f, 0.086f, 0.086f, 12, 6, 0xFFFFFFFF, 10f, 0.1f, false);
                break;
            case CharacterModel.BASE_BEAR:
                eng.addEllipsoid(0f, 0f, -0.16f, 0.060f, 0.060f, 0.060f, 10, 6, darken(skinCol, 0.88f), 12f, 0.1f, false);
                break;
            case CharacterModel.BASE_DUCK:
                eng.push(); eng.translate(0f, 0.02f, -0.16f); eng.rotateX(-0.6f - bounce * 0.2f);
                eng.addEllipsoid(0f, 0.04f, -0.06f, 0.086f, 0.054f, 0.112f, 10, 6, skinCol, 14f, 0.18f, false);
                eng.pop();
                break;
        }
    }

    private static int darken(int c, float f) {
        return Color.rgb((int) (Color.red(c) * f), (int) (Color.green(c) * f), (int) (Color.blue(c) * f));
    }
}
