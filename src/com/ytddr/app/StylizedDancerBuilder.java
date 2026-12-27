package com.ytddr.app;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Universal High-Fidelity Smooth-Skinned (LBS) Stylized 3D Dancer Builder ("Cosmic Dance / Cel-Comic" Style).
 *
 * Builds cached, smooth-normal, 22-bone Linear-Blend-Skinned meshes for:
 *  - ALL 9 Character Bases: Female (Pop), Male, Fox, Cat, Bunny, Bear, Frog, Cyber Bot, Duck!
 *  - ALL 17 Volumetric Hairstyles (including 6 new Trophy-Unlockable Cosmic styles!)
 *  - ALL 16 3D Headgear pieces (Headset Mic, DJ Headphones, Crown, Neon Cat Ears, Star Tiara, Holo Visor, Angel Halo+Wings...)
 *  - ALL 14 3D Back Flair pieces (Fur Wrap, Crystal Wings, Jetpack, Cape, Boombox, Cosmic Ribbon Wings, Neon Butterfly Wings, Holo Guitar, Planet Rings!)
 *  - ALL Skirts, Disco Flares, Boots, Sneakers, Hover Kicks & Roller Skates!
 *  - 2-Player simultaneous rendering via ToonEngine3D multi-slot Z-buffer!
 */
public final class StylizedDancerBuilder {

    // 22-bone skeletal hierarchy (including dynamic hair + tail/wing bones!)
    private static final int B_PELVIS   = 0;
    private static final int B_SPINE    = 1;
    private static final int B_CHEST    = 2;
    private static final int B_NECK     = 3;
    private static final int B_HEAD     = 4;
    private static final int B_L_THIGH  = 5;
    private static final int B_L_SHIN   = 6;
    private static final int B_L_FOOT   = 7;
    private static final int B_R_THIGH  = 8;
    private static final int B_R_SHIN   = 9;
    private static final int B_R_FOOT   = 10;
    private static final int B_L_UARM   = 11;
    private static final int B_L_FARM   = 12;
    private static final int B_L_HAND   = 13;
    private static final int B_R_UARM   = 14;
    private static final int B_R_FARM   = 15;
    private static final int B_R_HAND   = 16;
    private static final int B_HAIR_L   = 17;
    private static final int B_HAIR_R   = 18;
    private static final int B_HAIR_B   = 19;
    private static final int B_TAIL     = 20;
    private static final int B_WINGS    = 21;
    private static final int B_L_UARM2  = 22;
    private static final int B_L_FARM2  = 23;
    private static final int B_L_HAND2  = 24;
    private static final int B_R_UARM2  = 25;
    private static final int B_R_FARM2  = 26;
    private static final int B_R_HAND2  = 27;
    private static final int BONE_COUNT = 28;

    private static final float HIP_BASE_Y  = 0.985f;
    private static final float THIGH_LEN   = 0.420f;
    private static final float CALF_LEN    = 0.415f;
    private static final float SH_Y_REL    = 0.440f;
    private static final float UARM_LEN    = 0.258f;
    private static final float FARM_LEN    = 0.236f;
    private static final float NECK_Y_REL  = 0.486f;
    private static final float NECK_LEN    = 0.088f;

    /** Prebuilt static rest-pose skinned mesh (cached per wardrobe geometry key!). */
    private static final class SkinnedMesh {
        private static final int MAX_V = 9200;
        private static final int MAX_I = 40000;

        final float[][] restPos = new float[BONE_COUNT][3];
        final boolean isCorgi;
        final boolean isGingy;
        final boolean isTimothy;
        final boolean isDuck;
        final boolean isBunny;
        final boolean isFox;
        final boolean isWerewolf;
        final float hipSpan;
        final float shX;
        final float hipBaseY, hipJointDrop, thighLen, calfLen;
        final float chestYOff, shYRel, uarmLen, farmLen, neckYRel, neckLen;

        final float[] px = new float[MAX_V], py = new float[MAX_V], pz = new float[MAX_V];
        final float[] nx = new float[MAX_V], ny = new float[MAX_V], nz = new float[MAX_V];
        final float[] u  = new float[MAX_V], v  = new float[MAX_V];
        final float[] outScale = new float[MAX_V], spec = new float[MAX_V];
        final byte[]  b0 = new byte[MAX_V], b1 = new byte[MAX_V];
        final float[] w0 = new float[MAX_V], w1 = new float[MAX_V];
        int vCount = 0;

        final int[] idx = new int[MAX_I];
        int iCount = 0;

        final int[] seamA = new int[1536];
        final int[] seamB = new int[1536];
        int seamCount = 0;

        // Per-frame skinned output arrays
        final float[] spx = new float[MAX_V], spy = new float[MAX_V], spz = new float[MAX_V];
        final float[] snx = new float[MAX_V], sny = new float[MAX_V], snz = new float[MAX_V];

        SkinnedMesh(boolean femaleProp, boolean corgi, boolean gingy, boolean timothy, boolean duck, boolean bunny, boolean fox, boolean werewolf) {
            this.isCorgi = corgi;
            this.isGingy = gingy;
            this.isTimothy = timothy;
            this.isDuck = duck;
            this.isBunny = bunny;
            this.isFox = fox;
            this.isWerewolf = werewolf;
            if (corgi) {
                // Authentic Upright Standing Pembroke Welsh Corgi Proportions:
                // Long cylindrical plush loaf torso + SUPER short stubby hind legs + short stubby front paws!
                this.hipSpan      = 0.108f;
                this.shX          = 0.184f;
                this.hipBaseY     = 0.355f;
                this.hipJointDrop = 0.048f;
                this.thighLen     = 0.125f;
                this.calfLen      = 0.125f;
                this.chestYOff    = 0.215f;
                this.shYRel       = 0.545f;
                this.uarmLen      = 0.145f;
                this.farmLen      = 0.130f;
                this.neckYRel     = 0.625f;
                this.neckLen      = 0.068f;
            } else if (gingy) {
                // Authentic Chunky Baked Gingerbread Man Proportions:
                // Compact cute cookie stature (~1.44m), wide cookie-cutter stance, stout stubby arms & cozy round cookie head!
                this.hipSpan      = 0.118f;
                this.shX          = 0.212f;
                this.hipBaseY     = 0.560f;
                this.hipJointDrop = 0.052f;
                this.thighLen     = 0.225f;
                this.calfLen      = 0.225f;
                this.chestYOff    = 0.165f;
                this.shYRel       = 0.388f;
                this.uarmLen      = 0.172f;
                this.farmLen      = 0.162f;
                this.neckYRel     = 0.448f;
                this.neckLen      = 0.072f;
            } else if (timothy) {
                // Stylized Cartoon Termite ("Timothy"): Compact nimble bug stature (~1.46m), segmented thorax, 6 insect limbs & expressive bug head!
                this.hipSpan      = 0.106f;
                this.shX          = 0.186f;
                this.hipBaseY     = 0.565f;
                this.hipJointDrop = 0.050f;
                this.thighLen     = 0.228f;
                this.calfLen      = 0.225f;
                this.chestYOff    = 0.162f;
                this.shYRel       = 0.398f;
                this.uarmLen      = 0.188f;
                this.farmLen      = 0.175f;
                this.neckYRel     = 0.468f;
                this.neckLen      = 0.072f;
            } else if (duck) {
                // Reworked Stylized Cartoon Duck: Plump pear-shaped feathered duck body, shorter orange duck legs & feathered wing span!
                this.hipSpan      = 0.124f;
                this.shX          = 0.216f;
                this.hipBaseY     = 0.445f;
                this.hipJointDrop = 0.052f;
                this.thighLen     = 0.175f;
                this.calfLen      = 0.175f;
                this.chestYOff    = 0.185f;
                this.shYRel       = 0.445f;
                this.uarmLen      = 0.215f;
                this.farmLen      = 0.220f;
                this.neckYRel     = 0.520f;
                this.neckLen      = 0.082f;
            } else if (bunny) {
                // Reworked Stylized Cartoon Rabbit: Cute springy plush rabbit stature, fluffy hips, short bunny arms & expressive tall-eared head!
                this.hipSpan      = 0.112f;
                this.shX          = 0.178f;
                this.hipBaseY     = 0.590f;
                this.hipJointDrop = 0.055f;
                this.thighLen     = 0.245f;
                this.calfLen      = 0.240f;
                this.chestYOff    = 0.165f;
                this.shYRel       = 0.418f;
                this.uarmLen      = 0.195f;
                this.farmLen      = 0.175f;
                this.neckYRel     = 0.488f;
                this.neckLen      = 0.078f;
            } else if (fox) {
                // Reworked Stylized Cartoon Red Fox: Agile sleek stylized fox proportions, expressive fox head & bushy tail!
                this.hipSpan      = 0.104f;
                this.shX          = 0.192f;
                this.hipBaseY     = 0.725f;
                this.hipJointDrop = 0.060f;
                this.thighLen     = 0.305f;
                this.calfLen      = 0.295f;
                this.chestYOff    = 0.155f;
                this.shYRel       = 0.420f;
                this.uarmLen      = 0.228f;
                this.farmLen      = 0.208f;
                this.neckYRel     = 0.490f;
                this.neckLen      = 0.082f;
            } else if (werewolf) {
                // Reworked Hulking Lycan Werewolf Beast: Towering broad hunched wolf shoulders, long powerful clawed arms & beastly stance!
                this.hipSpan      = 0.122f;
                this.shX          = 0.246f;
                this.hipBaseY     = 0.960f;
                this.hipJointDrop = 0.068f;
                this.thighLen     = 0.415f;
                this.calfLen      = 0.410f;
                this.chestYOff    = 0.170f;
                this.shYRel       = 0.495f;
                this.uarmLen      = 0.312f;
                this.farmLen      = 0.290f;
                this.neckYRel     = 0.540f;
                this.neckLen      = 0.075f;
            } else {
                this.hipSpan      = femaleProp ? 0.100f : 0.106f;
                this.shX          = femaleProp ? 0.184f : 0.196f;
                this.hipBaseY     = HIP_BASE_Y;
                this.hipJointDrop = 0.068f;
                this.thighLen     = THIGH_LEN;
                this.calfLen      = CALF_LEN;
                this.chestYOff    = 0.145f;
                this.shYRel       = SH_Y_REL;
                this.uarmLen      = UARM_LEN;
                this.farmLen      = FARM_LEN;
                this.neckYRel     = NECK_Y_REL;
                this.neckLen      = NECK_LEN;
            }
            float pelvisY = hipBaseY;
            float spineY  = pelvisY + 0.052f;
            float chestY  = spineY + chestYOff;
            float neckY   = spineY + neckYRel;
            float headY   = neckY + neckLen;
            float hipJY   = pelvisY - hipJointDrop;
            float kneeY   = hipJY - thighLen;
            float ankleY  = kneeY - calfLen;
            float shY     = spineY + shYRel;
            float elbY    = shY - uarmLen;
            float wriY    = elbY - farmLen;

            restPos[B_PELVIS]  = new float[]{0f, pelvisY, 0f};
            restPos[B_SPINE]   = new float[]{0f, spineY, 0f};
            restPos[B_CHEST]   = new float[]{0f, chestY, 0f};
            restPos[B_NECK]    = new float[]{0f, neckY, 0f};
            restPos[B_HEAD]    = new float[]{0f, headY, 0.004f};
            restPos[B_L_THIGH] = new float[]{-hipSpan, hipJY, 0f};
            restPos[B_L_SHIN]  = new float[]{-hipSpan, kneeY, 0f};
            restPos[B_L_FOOT]  = new float[]{-hipSpan, ankleY, 0f};
            restPos[B_R_THIGH] = new float[]{ hipSpan, hipJY, 0f};
            restPos[B_R_SHIN]  = new float[]{ hipSpan, kneeY, 0f};
            restPos[B_R_FOOT]  = new float[]{ hipSpan, ankleY, 0f};
            restPos[B_L_UARM]  = new float[]{-shX, shY, 0f};
            restPos[B_L_FARM]  = new float[]{-shX, elbY, 0f};
            restPos[B_L_HAND]  = new float[]{-shX, wriY, 0f};
            restPos[B_R_UARM]  = new float[]{ shX, shY, 0f};
            restPos[B_R_FARM]  = new float[]{ shX, elbY, 0f};
            restPos[B_R_HAND]  = new float[]{ shX, wriY, 0f};
            restPos[B_HAIR_L]  = new float[]{-0.095f, headY + 0.085f, 0.00f};
            restPos[B_HAIR_R]  = new float[]{ 0.095f, headY + 0.085f, 0.00f};
            restPos[B_HAIR_B]  = new float[]{ 0.000f, headY + 0.075f, -0.075f};
            restPos[B_TAIL]    = new float[]{ 0.000f, pelvisY - 0.04f, -0.14f};
            restPos[B_WINGS]   = new float[]{ 0.000f, chestY + 0.14f, -0.12f};
            // Dedicated lower-torso secondary arm bones (for 4-armed insect characters like Timothy!)
            float shX2 = shX - 0.012f;
            float loOffY = -0.155f;
            float loOffZ =  0.022f;
            restPos[B_L_UARM2] = new float[]{-shX2, shY  + loOffY, loOffZ};
            restPos[B_L_FARM2] = new float[]{-shX2, elbY + loOffY, loOffZ};
            restPos[B_L_HAND2] = new float[]{-shX2, wriY + loOffY, loOffZ};
            restPos[B_R_UARM2] = new float[]{ shX2, shY  + loOffY, loOffZ};
            restPos[B_R_FARM2] = new float[]{ shX2, elbY + loOffY, loOffZ};
            restPos[B_R_HAND2] = new float[]{ shX2, wriY + loOffY, loOffZ};
        }

        int addVert(float x, float y, float z, float uVal, float vVal,
                    float oScale, float sp, int bone0, float weight0, int bone1, float weight1) {
            if (vCount >= MAX_V) return MAX_V - 1;
            int id = vCount++;
            px[id] = x; py[id] = y; pz[id] = z;
            nx[id] = 0f; ny[id] = 0f; nz[id] = 0f;
            u[id] = uVal; v[id] = vVal;
            outScale[id] = oScale; spec[id] = sp;
            float sum = weight0 + weight1;
            if (sum < 1e-5f) { weight0 = 1f; weight1 = 0f; sum = 1f; }
            b0[id] = (byte) bone0; b1[id] = (byte) bone1;
            w0[id] = weight0 / sum; w1[id] = weight1 / sum;
            return id;
        }

        void addTri(int a, int b, int c) {
            if (iCount + 3 > MAX_I) return;
            idx[iCount++] = a; idx[iCount++] = b; idx[iCount++] = c;
        }

        void addSeamPair(int a, int b) {
            if (seamCount < seamA.length) {
                seamA[seamCount] = a; seamB[seamCount] = b; seamCount++;
            }
        }

        void computeSmoothNormals() {
            for (int i = 0; i < vCount; i++) { nx[i] = 0f; ny[i] = 0f; nz[i] = 0f; }
            for (int i = 0; i < iCount; i += 3) {
                int a = idx[i], b = idx[i + 1], c = idx[i + 2];
                float e1x = px[b] - px[a], e1y = py[b] - py[a], e1z = pz[b] - pz[a];
                float e2x = px[c] - px[a], e2y = py[c] - py[a], e2z = pz[c] - pz[a];
                float fnx = e1y * e2z - e1z * e2y;
                float fny = e1z * e2x - e1x * e2z;
                float fnz = e1x * e2y - e1y * e2x;
                nx[a] += fnx; ny[a] += fny; nz[a] += fnz;
                nx[b] += fnx; ny[b] += fny; nz[b] += fnz;
                nx[c] += fnx; ny[c] += fny; nz[c] += fnz;
            }
            for (int i = 0; i < seamCount; i++) {
                int a = seamA[i], b = seamB[i];
                float sx = nx[a] + nx[b], sy = ny[a] + ny[b], sz = nz[a] + nz[b];
                nx[a] = nx[b] = sx; ny[a] = ny[b] = sy; nz[a] = nz[b] = sz;
            }
            for (int i = 0; i < vCount; i++) {
                float len = (float) Math.sqrt(nx[i] * nx[i] + ny[i] * ny[i] + nz[i] * nz[i]);
                if (len > 1e-6f) { nx[i] /= len; ny[i] /= len; nz[i] /= len; }
                else { ny[i] = 1f; }
            }
        }
    }

    // Small LRU cache of prebuilt skinned meshes (hero high-detail + lightweight crowd LOD!)
    private static final LinkedHashMap<String, SkinnedMesh> MESH_CACHE =
            new LinkedHashMap<String, SkinnedMesh>(8, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, SkinnedMesh> eldest) {
                    return size() > 6;
                }
            };
    private static final LinkedHashMap<String, SkinnedMesh> LOD_MESH_CACHE =
            new LinkedHashMap<String, SkinnedMesh>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, SkinnedMesh> eldest) {
                    return size() > 14;
                }
            };
    private static boolean lodBuild = false;

    private static final float[][] worldMat = new float[BONE_COUNT][16];
    private static final float[][] skinMat  = new float[BONE_COUNT][16];
    private static final float[] tmpM       = new float[16];

    private static SkinnedMesh getMeshFor(CharacterModel m, boolean lod) {
        String key = m.base + "_" + m.hairIdx + "_" + m.headgearIdx + "_" + m.outfitIdx + "_"
                + m.bottomsIdx + "_" + m.shoesIdx + "_" + m.backIdx;
        LinkedHashMap<String, SkinnedMesh> cache = lod ? LOD_MESH_CACHE : MESH_CACHE;
        SkinnedMesh cached = cache.get(key);
        if (cached != null) return cached;
        SkinnedMesh built = buildMeshFor(m, lod);
        cache.put(key, built);
        return built;
    }

    // ---- STAGE FLOOR & STUDIO AURA ----

    public static void emitCosmicStageFloor(ToonEngine3D eng, float centerX, float beatPhase,
                                            boolean[] p1Pressed, boolean[] p2Pressed, boolean twoPlayer) {
        float pulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.2);

        float outerR = twoPlayer ? 2.25f : 1.40f;
        float innerR = twoPlayer ? 1.68f : 0.94f;
        int segs = 36;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            boolean alt = (i & 1) == 0;
            float wave = 0.25f + 0.35f * pulse * (float) Math.max(0, Math.sin(beatPhase * 2f + i * 0.6f));
            float cr = alt ? 0.08f : 0.11f;
            float cg = alt ? 0.09f : 0.08f;
            float cb = alt ? 0.21f : 0.25f;
            eng.addFxTri(centerX, 0f, 0f,
                    centerX + c0 * innerR, 0f, s0 * innerR,
                    centerX + c1 * innerR, 0f, s1 * innerR,
                    cr, cg, cb, 0.92f);
            float rr = alt ? (0.04f + 0.06f * wave) : (0.40f + 0.55f * wave);
            float rg = alt ? (0.45f + 0.48f * wave) : (0.08f + 0.14f * wave);
            float rb = alt ? (0.65f + 0.35f * wave) : (0.35f + 0.45f * wave);
            eng.addFxQuad(
                    centerX + c0 * innerR, 0.002f, s0 * innerR,
                    centerX + c0 * (innerR + 0.07f), 0.002f, s0 * (innerR + 0.07f),
                    centerX + c1 * (innerR + 0.07f), 0.002f, s1 * (innerR + 0.07f),
                    centerX + c1 * innerR, 0.002f, s1 * innerR,
                    rr, rg, rb, 0.85f);
            eng.addFxQuad(
                    centerX + c0 * (innerR + 0.07f), -0.002f, s0 * (innerR + 0.07f),
                    centerX + c0 * outerR, -0.002f, s0 * outerR,
                    centerX + c1 * outerR, -0.002f, s1 * outerR,
                    centerX + c1 * (innerR + 0.07f), -0.002f, s1 * (innerR + 0.07f),
                    0.07f, 0.06f, 0.18f, 0.30f);
        }

        if (twoPlayer) {
            emitMiniPad(eng, centerX - 0.90f, 0.008f, 0f, p1Pressed, pulse);
            emitMiniPad(eng, centerX + 0.90f, 0.008f, 0f, p2Pressed, pulse);
        } else {
            emitMiniPad(eng, centerX, 0.008f, 0f, p1Pressed, pulse);
        }
    }

    private static void emitMiniPad(ToonEngine3D eng, float cx, float y, float cz, boolean[] pressed, float pulse) {
        float s = 0.28f;
        eng.addFxQuad(cx - s * 0.5f, y, cz - s * 0.5f, cx - s * 0.5f, y, cz + s * 0.5f,
                cx + s * 0.5f, y, cz + s * 0.5f, cx + s * 0.5f, y, cz - s * 0.5f,
                0.14f, 0.17f, 0.30f, 0.95f);
        float[][] cols = {
                {1.00f, 0.78f, 0.16f}, {0.08f, 0.88f, 1.00f},
                {1.00f, 0.24f, 0.56f}, {0.20f, 0.92f, 0.62f}
        };
        float[][] off = {{-s, 0}, {0, s}, {0, -s}, {s, 0}};
        for (int i = 0; i < 4; i++) {
            boolean on = pressed != null && i < pressed.length && pressed[i];
            float k = on ? 1.0f : (0.38f + 0.36f * pulse);
            float r = on ? 1f : (0.10f * (1f - k) + cols[i][0] * k);
            float g = on ? 1f : (0.12f * (1f - k) + cols[i][1] * k);
            float b = on ? 1f : (0.24f * (1f - k) + cols[i][2] * k);
            float ox = cx + off[i][0], oz = cz + off[i][1];
            float hs = s * 0.44f;
            eng.addFxQuad(ox - hs, y + 0.003f, oz - hs, ox - hs, y + 0.003f, oz + hs,
                    ox + hs, y + 0.003f, oz + hs, ox + hs, y + 0.003f, oz - hs, r, g, b, 0.95f);
        }
    }

    /** Ambient studio/home Cosmic Dance ribbons & twinkling 4-point comic stars! */
    public static void emitCosmicDanceAura(ToonEngine3D eng, float cx, float cy, float cz,
                                           float scale, float timeSec, float beatPhase) {
        float pulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.2);
        for (int rib = 0; rib < 2; rib++) {
            float phaseOff = rib * (float) Math.PI;
            float rCol = (rib == 0) ? 0.06f : 1.00f;
            float gCol = (rib == 0) ? 0.95f : 0.24f;
            float bCol = (rib == 0) ? 1.00f : 0.72f;
            int segs = 36;
            float prevX = 0, prevY = 0, prevZ = 0, prevW = 0;
            for (int i = 0; i <= segs; i++) {
                float t = i / (float) segs;
                float ang = t * (float) (Math.PI * 2.15) + timeSec * (rib == 0 ? 1.05f : -0.88f) + phaseOff;
                float rad = (0.64f + 0.24f * (float) Math.sin(t * Math.PI) + 0.04f * pulse) * scale;
                float px = cx + (float) Math.cos(ang) * rad;
                float py = cy + (0.14f + t * 1.48f + 0.05f * (float) Math.sin(t * 8f + timeSec * 2.8f)) * scale;
                float sinA = (float) Math.sin(ang);
                float uRamp = clamp01((t - 0.25f) / 0.45f);
                uRamp = uRamp * uRamp * (3f - 2f * uRamp);
                float zPush = -0.10f * (1f - uRamp) + (-0.28f - 0.34f * Math.max(0f, sinA)) * uRamp;
                float zRadScale = 0.85f * (1f - uRamp) + 0.55f * uRamp;
                float pz = cz + sinA * rad * zRadScale + zPush * scale;
                float halfW = (0.012f + 0.022f * (float) Math.sin(t * Math.PI)) * scale * (0.85f + 0.28f * pulse);
                float alpha = (float) Math.sin(t * Math.PI) * (0.42f + 0.20f * pulse);
                if (i > 0) {
                    eng.addAuraQuad(prevX, prevY - prevW, prevZ, px, py - halfW, pz,
                            px, py + halfW, pz, prevX, prevY + prevW, prevZ, rCol, gCol, bCol, alpha);
                }
                prevX = px; prevY = py; prevZ = pz; prevW = halfW;
            }
        }
        for (int s = 0; s < 16; s++) {
            float seed = s * 1.6180339f;
            float ang = seed * 6.283f + timeSec * (0.26f + (s % 3) * 0.11f) * ((s % 2 == 0) ? 1f : -1f);
            float rad = (0.58f + ((s * 37) % 100) / 100f * 0.62f) * scale;
            float sx = cx + (float) Math.cos(ang) * rad;
            float sy = cy + (0.24f + ((s * 53) % 100) / 100f * 1.58f + 0.04f * (float) Math.sin(timeSec * 2.2f + s)) * scale;
            float sz = cz - 0.22f * scale + (float) Math.sin(ang) * rad * 0.65f;
            float tw = 0.45f + 0.55f * (float) Math.abs(Math.sin(timeSec * (2.6f + (s % 4) * 0.7f) + s * 1.3f));
            float szStar = (0.020f + 0.024f * tw + 0.010f * pulse) * scale;
            float sr = (s % 3 == 0) ? 1.00f : ((s % 3 == 1) ? 0.15f : 1.00f);
            float sg = (s % 3 == 0) ? 0.90f : ((s % 3 == 1) ? 0.96f : 0.36f);
            float sb = (s % 3 == 0) ? 0.42f : ((s % 3 == 1) ? 1.00f : 0.80f);
            emitStar4(eng, sx, sy, sz, szStar, sr, sg, sb, 0.72f + 0.28f * tw);
        }
    }

    public static void emitStar4(ToonEngine3D eng, float x, float y, float z, float r,
                                 float cr, float cg, float cb, float a) {
        float w = r * 0.24f;
        eng.addAuraTri(x, y + r, z, x - w, y, z, x + w, y, z, cr, cg, cb, a);
        eng.addAuraTri(x, y - r, z, x + w, y, z, x - w, y, z, cr, cg, cb, a);
        eng.addAuraTri(x - r, y, z, x, y - w, z, x, y + w, z, cr, cg, cb, a);
        eng.addAuraTri(x + r, y, z, x, y + w, z, x, y - w, z, cr, cg, cb, a);
    }

    // ---- UNIVERSAL CHARACTER SKINNING & EMISSION ----

    public static void emitCharacter(ToonEngine3D eng, int slot, CharacterModel m, DancerMeshBuilder.DanceState st,
                                     float posX, float posY, float posZ, float scale) {
        emitCharacterInternal(eng, slot, m, st, posX, posY, posZ, scale, false, false, 0f, 0f, 0f);
    }

    /** Emits a real randomly-generated modeled club-goer or DJ using our actual stylized dancer parts (LOD skinned!). */
    public static void emitCrowdCharacter(ToonEngine3D eng, int slot, CharacterModel m, DancerMeshBuilder.DanceState st,
                                          float posX, float posY, float posZ, float scale,
                                          boolean holdGlowstick, float glowR, float glowG, float glowB) {
        emitCharacterInternal(eng, slot, m, st, posX, posY, posZ, scale, true, holdGlowstick, glowR, glowG, glowB);
    }

    private static void emitCharacterInternal(ToonEngine3D eng, int slot, CharacterModel m, DancerMeshBuilder.DanceState st,
                                              float posX, float posY, float posZ, float scale, boolean lod,
                                              boolean holdGlowstick, float glowR, float glowG, float glowB) {
        eng.setActiveSlot(slot);
        SkinnedMesh mesh = getMeshFor(m, lod);

        float beat = st.beatPhase;
        float hype = st.victoryMode ? 1.24f : (st.defeatMode ? 0.25f : (0.94f + Math.min(st.combo, 50) / 115f));
        boolean preferPop = (m.base == CharacterModel.BASE_FEMALE);
        boolean preferRobot = (m.base == CharacterModel.BASE_BOT);
        boolean preferMoonwalk = (m.outfitIdx == 41 || m.faceIdx == 34 || m.headgearIdx == 28);
        DanceChoreography.Pose pose = st.seq.evaluate(
                beat, st.lastDt, hype, preferPop, preferRobot, preferMoonwalk, lod, m.allowBreakdance,
                st.lastStepLane, st.stepTimer, st.jumpTimer, st.missTimer,
                st.victoryMode, st.defeatMode);

        float lReach = mesh.thighLen * (float) Math.cos(pose.lHipPitch)
                + mesh.calfLen * (float) Math.cos(pose.lKneeBend - pose.lHipPitch);
        float rReach = mesh.thighLen * (float) Math.cos(pose.rHipPitch)
                + mesh.calfLen * (float) Math.cos(pose.rKneeBend - pose.rHipPitch);
        // Scale knee-bend hipDrop by uprightness so floor (Worm/Sploot/Windmill) & inverted (Headspin/Handstand) moves never sink underground!
        float uprightFactor = Math.max(0f, (float) Math.cos(pose.hipPitch));
        float hipDrop = Math.max(0f, (mesh.thighLen + mesh.calfLen) - Math.max(lReach, rReach)) * uprightFactor;
        // For shorter custom skeletons (Corgi, Gingy, Duck, Bunny, Fox), scale negative floor-drop hipY proportionally!
        float effHipY = pose.hipY;
        if (mesh.hipBaseY < HIP_BASE_Y - 0.02f && effHipY < 0f) {
            effHipY *= (mesh.hipBaseY - 0.18f) / (HIP_BASE_Y - 0.18f);
        }

        float plantComp = Math.max(-0.22f, Math.min(0.22f, -pose.hipX * 0.88f));
        float lLegRoll = pose.lHipRoll - pose.hipRoll * 0.82f + plantComp;
        float rLegRoll = pose.rHipRoll - pose.hipRoll * 0.82f + plantComp;

        st.updateHairFromPose(pose.headYaw + pose.chestYaw + pose.hipYaw * 0.40f + pose.spinY, pose.spinY);

        float shRad = 0.30f * scale * Math.max(0.65f, 1f - Math.max(0f, effHipY) * 0.7f);
        emitFloorShadow(eng, posX + pose.hipX * scale * 0.55f, posY + 0.012f, posZ + pose.hipZ * scale * 0.55f, shRad);

        // 1. Compute 22-Bone World Matrices (with Non-Uniform Cartoon Pancake Squish during SPECIAL_TIMOTHY_SQUISH!)
        int preSpId = st.seq.getActiveSpecialMoveId();
        float preSpPh = st.seq.getActiveSpecialPhase();
        float rootSx = 1f, rootSy = 1f, rootSz = 1f;
        float rootYVal = posY + (effHipY - hipDrop + 0.015f) * scale;
        if (!lod && preSpId == DanceChoreography.SPECIAL_TIMOTHY_SQUISH) {
            if (preSpPh >= 0.24f && preSpPh < 0.34f) {
                float sq = clamp01((preSpPh - 0.24f) / 0.10f);
                rootSy = 1f - 0.91f * sq;
                rootSx = 1f + 0.62f * sq;
                rootSz = 1f + 0.62f * sq;
                rootYVal = posY + 0.015f * scale;
            } else if (preSpPh >= 0.34f && preSpPh < 0.72f) {
                rootSy = 0.09f;
                rootSx = 1.62f;
                rootSz = 1.62f;
                rootYVal = posY + 0.015f * scale;
            } else if (preSpPh >= 0.72f && preSpPh < 0.88f) {
                float rt = clamp01((preSpPh - 0.72f) / 0.16f);
                float ease = rt * rt * (3f - 2f * rt);
                float boing = (float) Math.sin(rt * Math.PI) * 0.20f;
                rootSy = 0.09f + 0.91f * ease + boing;
                rootSx = 1.62f - 0.62f * ease - boing * 0.45f;
                rootSz = 1.62f - 0.62f * ease - boing * 0.45f;
            }
        }
        float[] rootM = tmpM;
        setIdentity(rootM);
        translate(rootM, posX + pose.hipX * scale, rootYVal, posZ + pose.hipZ * scale);
        scaleM(rootM, scale * rootSx, scale * rootSy, scale * rootSz);
        rotateY(rootM, st.yawRad + pose.spinY + pose.hipYaw * 0.42f);

        copyM(worldMat[B_PELVIS], rootM);
        translate(worldMat[B_PELVIS], 0f, mesh.hipBaseY, 0f);
        rotateZ(worldMat[B_PELVIS], pose.hipRoll);
        rotateX(worldMat[B_PELVIS], pose.hipPitch);

        copyM(worldMat[B_SPINE], worldMat[B_PELVIS]);
        translate(worldMat[B_SPINE], 0f, 0.052f, 0f);
        rotateX(worldMat[B_SPINE], pose.chestPitch * 0.45f);
        rotateZ(worldMat[B_SPINE], pose.chestRoll * 0.45f);
        rotateY(worldMat[B_SPINE], pose.chestYaw * 0.45f);

        copyM(worldMat[B_CHEST], worldMat[B_SPINE]);
        translate(worldMat[B_CHEST], 0f, mesh.chestYOff, 0f);
        rotateX(worldMat[B_CHEST], pose.chestPitch * 0.55f);
        rotateZ(worldMat[B_CHEST], pose.chestRoll * 0.55f);
        rotateY(worldMat[B_CHEST], pose.chestYaw * 0.55f);

        copyM(worldMat[B_NECK], worldMat[B_CHEST]);
        translate(worldMat[B_NECK], 0f, mesh.neckYRel - mesh.chestYOff, 0f);
        rotateX(worldMat[B_NECK], pose.headPitch * 0.35f);
        rotateZ(worldMat[B_NECK], pose.headRoll * 0.35f);
        rotateY(worldMat[B_NECK], pose.headYaw * 0.35f);

        copyM(worldMat[B_HEAD], worldMat[B_NECK]);
        translate(worldMat[B_HEAD], 0f, mesh.neckLen, 0.004f);
        rotateX(worldMat[B_HEAD], pose.headPitch * 0.65f);
        rotateZ(worldMat[B_HEAD], pose.headRoll * 0.65f);
        rotateY(worldMat[B_HEAD], pose.headYaw * 0.65f);

        float flare = st.spinFlare * 0.34f + st.hairLift * 0.38f;
        copyM(worldMat[B_HAIR_L], worldMat[B_HEAD]);
        translate(worldMat[B_HAIR_L], -0.095f, 0.085f, 0f);
        rotateZ(worldMat[B_HAIR_L], -flare - st.hairLagX * 0.55f);
        rotateX(worldMat[B_HAIR_L], st.hairLagZ * 0.85f);

        copyM(worldMat[B_HAIR_R], worldMat[B_HEAD]);
        translate(worldMat[B_HAIR_R], 0.095f, 0.085f, 0f);
        rotateZ(worldMat[B_HAIR_R], flare - st.hairLagX * 0.55f);
        rotateX(worldMat[B_HAIR_R], st.hairLagZ * 0.85f);

        copyM(worldMat[B_HAIR_B], worldMat[B_HEAD]);
        translate(worldMat[B_HAIR_B], 0f, 0.075f, -0.075f);
        rotateX(worldMat[B_HAIR_B], -flare * 0.95f - st.hairLift * 0.25f);
        rotateZ(worldMat[B_HAIR_B], -st.hairLagX * 0.60f);

        // Dynamic wagging Mascot Tail & Fluttering Wings/Cape bones!
        float tailWag = (float) Math.sin(beat * Math.PI) * 0.34f - st.hairLagX * 0.8f;
        copyM(worldMat[B_TAIL], worldMat[B_PELVIS]);
        translate(worldMat[B_TAIL], 0f, -0.04f, -0.14f);
        rotateY(worldMat[B_TAIL], tailWag);
        rotateX(worldMat[B_TAIL], 0.14f * (float) Math.abs(Math.sin(beat * Math.PI)) + flare * 0.3f);

        copyM(worldMat[B_WINGS], worldMat[B_CHEST]);
        translate(worldMat[B_WINGS], 0f, 0.14f, -0.12f);
        rotateX(worldMat[B_WINGS], -0.12f * (float) Math.sin(beat * Math.PI * 2f) - flare * 0.25f);

        // Legs
        copyM(worldMat[B_L_THIGH], worldMat[B_PELVIS]);
        translate(worldMat[B_L_THIGH], -mesh.hipSpan, -mesh.hipJointDrop, 0f);
        rotateZ(worldMat[B_L_THIGH], lLegRoll);
        rotateX(worldMat[B_L_THIGH], -pose.lHipPitch);

        copyM(worldMat[B_L_SHIN], worldMat[B_L_THIGH]);
        translate(worldMat[B_L_SHIN], 0f, -mesh.thighLen, 0f);
        rotateX(worldMat[B_L_SHIN], pose.lKneeBend);

        copyM(worldMat[B_L_FOOT], worldMat[B_L_SHIN]);
        translate(worldMat[B_L_FOOT], 0f, -mesh.calfLen, 0f);
        rotateX(worldMat[B_L_FOOT], (pose.lHipPitch - pose.lKneeBend) * 0.85f + pose.lFootLift * 0.65f);

        copyM(worldMat[B_R_THIGH], worldMat[B_PELVIS]);
        translate(worldMat[B_R_THIGH], mesh.hipSpan, -mesh.hipJointDrop, 0f);
        rotateZ(worldMat[B_R_THIGH], rLegRoll);
        rotateX(worldMat[B_R_THIGH], -pose.rHipPitch);

        copyM(worldMat[B_R_SHIN], worldMat[B_R_THIGH]);
        translate(worldMat[B_R_SHIN], 0f, -mesh.thighLen, 0f);
        rotateX(worldMat[B_R_SHIN], pose.rKneeBend);

        copyM(worldMat[B_R_FOOT], worldMat[B_R_SHIN]);
        translate(worldMat[B_R_FOOT], 0f, -mesh.calfLen, 0f);
        rotateX(worldMat[B_R_FOOT], (pose.rHipPitch - pose.rKneeBend) * 0.85f + pose.rFootLift * 0.65f);

        // Arms
        copyM(worldMat[B_L_UARM], worldMat[B_CHEST]);
        translate(worldMat[B_L_UARM], -mesh.shX, mesh.shYRel - mesh.chestYOff, 0f);
        rotateZ(worldMat[B_L_UARM], pose.lShRoll);
        rotateX(worldMat[B_L_UARM], pose.lShPitch);
        rotateY(worldMat[B_L_UARM], pose.lShTwist);

        copyM(worldMat[B_L_FARM], worldMat[B_L_UARM]);
        translate(worldMat[B_L_FARM], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_L_FARM], -Math.max(0f, Math.min(2.35f, pose.lElbFlex)));

        copyM(worldMat[B_L_HAND], worldMat[B_L_FARM]);
        translate(worldMat[B_L_HAND], 0f, -mesh.farmLen, 0f);
        rotateX(worldMat[B_L_HAND], pose.lWristPitch);
        rotateZ(worldMat[B_L_HAND], pose.lWristRoll);

        copyM(worldMat[B_R_UARM], worldMat[B_CHEST]);
        translate(worldMat[B_R_UARM], mesh.shX, mesh.shYRel - mesh.chestYOff, 0f);
        rotateZ(worldMat[B_R_UARM], pose.rShRoll);
        rotateX(worldMat[B_R_UARM], pose.rShPitch);
        rotateY(worldMat[B_R_UARM], pose.rShTwist);

        copyM(worldMat[B_R_FARM], worldMat[B_R_UARM]);
        translate(worldMat[B_R_FARM], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_R_FARM], -Math.max(0f, Math.min(2.35f, pose.rElbFlex)));

        copyM(worldMat[B_R_HAND], worldMat[B_R_FARM]);
        translate(worldMat[B_R_HAND], 0f, -mesh.farmLen, 0f);
        rotateX(worldMat[B_R_HAND], pose.rWristPitch);
        rotateZ(worldMat[B_R_HAND], pose.rWristRoll);

        // Dedicated Lower-Torso Secondary Bug Arms (always rooted cleanly lower on chest; animated independently below upper arms!)
        float shX2 = mesh.shX - 0.012f;
        float shY2Rel = (mesh.shYRel - 0.155f) - mesh.chestYOff;
        float lRoll2  = Math.max(-0.98f, Math.min(-0.22f, pose.lShRoll * 0.45f - 0.32f));
        float rRoll2  = Math.max( 0.22f, Math.min( 0.98f, pose.rShRoll * 0.45f + 0.32f));
        float lPitch2 = Math.max(-0.78f, Math.min( 0.58f, pose.lShPitch * 0.38f + 0.12f));
        float rPitch2 = Math.max(-0.78f, Math.min( 0.58f, pose.rShPitch * 0.38f + 0.12f));
        float lElb2   = Math.max( 0.42f, Math.min( 1.75f, pose.lElbFlex * 0.68f + 0.28f));
        float rElb2   = Math.max( 0.42f, Math.min( 1.75f, pose.rElbFlex * 0.68f + 0.28f));

        copyM(worldMat[B_L_UARM2], worldMat[B_CHEST]);
        translate(worldMat[B_L_UARM2], -shX2, shY2Rel, 0.022f);
        rotateZ(worldMat[B_L_UARM2], lRoll2);
        rotateX(worldMat[B_L_UARM2], lPitch2);
        rotateY(worldMat[B_L_UARM2], pose.lShTwist * 0.55f);

        copyM(worldMat[B_L_FARM2], worldMat[B_L_UARM2]);
        translate(worldMat[B_L_FARM2], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_L_FARM2], -lElb2);

        copyM(worldMat[B_L_HAND2], worldMat[B_L_FARM2]);
        translate(worldMat[B_L_HAND2], 0f, -mesh.farmLen, 0f);
        rotateX(worldMat[B_L_HAND2], pose.lWristPitch * 0.6f);
        rotateZ(worldMat[B_L_HAND2], pose.lWristRoll * 0.6f);

        copyM(worldMat[B_R_UARM2], worldMat[B_CHEST]);
        translate(worldMat[B_R_UARM2], shX2, shY2Rel, 0.022f);
        rotateZ(worldMat[B_R_UARM2], rRoll2);
        rotateX(worldMat[B_R_UARM2], rPitch2);
        rotateY(worldMat[B_R_UARM2], pose.rShTwist * 0.55f);

        copyM(worldMat[B_R_FARM2], worldMat[B_R_UARM2]);
        translate(worldMat[B_R_FARM2], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_R_FARM2], -rElb2);

        copyM(worldMat[B_R_HAND2], worldMat[B_R_FARM2]);
        translate(worldMat[B_R_HAND2], 0f, -mesh.farmLen, 0f);
        rotateX(worldMat[B_R_HAND2], pose.rWristPitch * 0.6f);
        rotateZ(worldMat[B_R_HAND2], pose.rWristRoll * 0.6f);

        // 2. Skinning Matrices
        for (int b = 0; b < BONE_COUNT; b++) {
            float[] wm = worldMat[b];
            float[] sm = skinMat[b];
            System.arraycopy(wm, 0, sm, 0, 16);
            float rx = -mesh.restPos[b][0], ry = -mesh.restPos[b][1], rz = -mesh.restPos[b][2];
            sm[3]  += wm[0] * rx + wm[1] * ry + wm[2] * rz;
            sm[7]  += wm[4] * rx + wm[5] * ry + wm[6] * rz;
            sm[11] += wm[8] * rx + wm[9] * ry + wm[10] * rz;
        }

        // 3. 2-Bone LBS Skinning
        int vc = mesh.vCount;
        for (int i = 0; i < vc; i++) {
            float vx = mesh.px[i], vy = mesh.py[i], vz = mesh.pz[i];
            float vnx = mesh.nx[i], vny = mesh.ny[i], vnz = mesh.nz[i];
            float[] m0 = skinMat[mesh.b0[i] & 0xFF];
            float wt0 = mesh.w0[i], wt1 = mesh.w1[i];

            float x = (m0[0] * vx + m0[1] * vy + m0[2] * vz + m0[3]) * wt0;
            float y = (m0[4] * vx + m0[5] * vy + m0[6] * vz + m0[7]) * wt0;
            float z = (m0[8] * vx + m0[9] * vy + m0[10] * vz + m0[11]) * wt0;
            float nx = (m0[0] * vnx + m0[1] * vny + m0[2] * vnz) * wt0;
            float ny = (m0[4] * vnx + m0[5] * vny + m0[6] * vnz) * wt0;
            float nz = (m0[8] * vnx + m0[9] * vny + m0[10] * vnz) * wt0;

            if (wt1 > 0.001f) {
                float[] m1 = skinMat[mesh.b1[i] & 0xFF];
                x += (m1[0] * vx + m1[1] * vy + m1[2] * vz + m1[3]) * wt1;
                y += (m1[4] * vx + m1[5] * vy + m1[6] * vz + m1[7]) * wt1;
                z += (m1[8] * vx + m1[9] * vy + m1[10] * vz + m1[11]) * wt1;
                nx += (m1[0] * vnx + m1[1] * vny + m1[2] * vnz) * wt1;
                ny += (m1[4] * vnx + m1[5] * vny + m1[6] * vnz) * wt1;
                nz += (m1[8] * vnx + m1[9] * vny + m1[10] * vnz) * wt1;
            }
            mesh.spx[i] = x; mesh.spy[i] = y; mesh.spz[i] = z;
            float nLen = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (nLen > 1e-6f) { mesh.snx[i] = nx / nLen; mesh.sny[i] = ny / nLen; mesh.snz[i] = nz / nLen; }
            else { mesh.snx[i] = 0f; mesh.sny[i] = 1f; mesh.snz[i] = 0f; }
        }

        // 4. Emit to Hardware GLES20 (Hidden cleanly when Ninja vanishes inside Smoke Bomb OR Alien beams up into UFO!)
        int spId = st.seq.getActiveSpecialMoveId();
        float spPh = st.seq.getActiveSpecialPhase();
        boolean vanished = (!lod && ((spId == DanceChoreography.SPECIAL_NINJA_SMOKE && spPh >= 0.28f && spPh <= 0.64f)
                || (spId == DanceChoreography.SPECIAL_ALIEN_BEAM && spPh >= 0.26f && spPh <= 0.64f)));
        if (!vanished) {
            int ic = mesh.iCount;
            for (int i = 0; i < ic; i += 3) {
                int a = mesh.idx[i], b = mesh.idx[i + 1], c = mesh.idx[i + 2];
                eng.addTri(
                        mesh.spx[a], mesh.spy[a], mesh.spz[a], mesh.snx[a], mesh.sny[a], mesh.snz[a], mesh.u[a], mesh.v[a],
                        mesh.spx[b], mesh.spy[b], mesh.spz[b], mesh.snx[b], mesh.sny[b], mesh.snz[b], mesh.u[b], mesh.v[b],
                        mesh.spx[c], mesh.spy[c], mesh.spz[c], mesh.snx[c], mesh.sny[c], mesh.snz[c], mesh.u[c], mesh.v[c],
                        mesh.outScale[a], mesh.spec[a]);
            }
        }

        // Cyber Bot's Live Animated Changing Retro CRT TV Monitor Screen Face (Happy ^ ^, Heart Eyes, Wink, Starry Hype, Beat Equalizer & Dizzy!)
        if (!lod && m.base == CharacterModel.BASE_BOT && !vanished) {
            emitBotTvFace3D(eng, worldMat[B_HEAD], st.beatPhase, st.missTimer, st.victoryMode, scale);
        }
        // Snowman's Dynamic 3D Orange Carrot Nose (hidden cleanly while plucked & eaten during SPECIAL_SNOWMAN_CARROT 0.16..0.72!)
        if ((m.faceIdx == 29 || m.outfitIdx == 36) && !vanished) {
            boolean noseRemoved = (!lod && spId == DanceChoreography.SPECIAL_SNOWMAN_CARROT && spPh >= 0.16f && spPh < 0.72f);
            if (!noseRemoved) {
                emitSnowmanFaceCarrot3D(eng, worldMat[B_HEAD], scale);
            }
        }
        // Gingy's 3D Raised Pastel-Pink & Emerald-Green Gumdrop Buttons + Dynamic Scalloped Bite Mark during SPECIAL_GINGY_BITE!
        if ((m.faceIdx == 31 || m.outfitIdx == 38) && !vanished) {
            boolean showBite = (!lod && spId == DanceChoreography.SPECIAL_GINGY_BITE && spPh >= 0.40f && spPh < 0.86f);
            emitGingyOverlays3D(eng, worldMat[B_CHEST], worldMat[B_HEAD], showBite, scale);
        }

        // Bubs' Exclusive Special Move Prop: Adorable 3D Orange-Tabby Kitten held & twirled right between his hands!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_KITTEN_TWIRL) {
            emitTwirledKitten3D(eng, worldMat[B_L_HAND], worldMat[B_R_HAND], worldMat[B_HEAD], worldMat[B_CHEST], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Santa's Exclusive Special Move Prop: 3D Wrapped Christmas Presents Fountain & Glowing Snowflakes!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_SANTA_GIFTS) {
            emitSantaGiftToss3D(eng, posX, posY, posZ, worldMat[B_L_HAND], worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Karate Guy's Exclusive Special Move Prop: Shattering 3D Wooden Karate Boards & Golden Chi Shockwave Rings!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_KARATE_STRIKE) {
            emitKarateStrike3D(eng, posX, posY, posZ, worldMat[B_R_FOOT], worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Knight's Exclusive Special Move Prop: Sculpted 3D Excalibur Broadsword in Right Hand + Glowing Energy Slash Arcs!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_KNIGHT_SWORD) {
            emitKnightSword3D(eng, posX, posY, posZ, worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Future SciFi Girl's Exclusive Special Move Prop: Hand-Held & Orbiting 3D Neon Identity Light Discs + Laser Grid Arcs!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_LIGHT_DISC) {
            emitSciFiLightDisc3D(eng, posX, posY, posZ, worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Sheet Ghost's Exclusive Special Move Prop: Spooky Orbiting Spectral Ghost Wisps & Ectoplasm Rings!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_GHOST_FLOAT) {
            emitGhostSpook3D(eng, posX, posY, posZ, st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Mummy's Exclusive Special Move Prop: Unraveling 3D Linen Bandage Spirals & Glowing Pharaoh Curse Rings!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_MUMMY_STOMP) {
            emitMummyCurse3D(eng, posX, posY, posZ, st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Werewolf's Exclusive Special Move Prop: Giant Luminous 3D Full Moon & Blazing Triple Claw Slash Arcs!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_WEREWOLF_HOWL) {
            emitWerewolfMoon3D(eng, posX, posY, posZ, st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Swole Guy's Exclusive Special Move Prop: Comic Flex-Glint Starbursts & Orbiting Chrome Dumbbells ("LIGHTWEIGHT!!")
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_SWOLE_FLEX) {
            emitSwoleFlex3D(eng, posX, posY, posZ, worldMat[B_L_UARM], worldMat[B_R_UARM], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Duder's Exclusive Special Move Props: 3D White Russian Glass + Rolling Bowling Ball + Flying Bowling Pins + Glowing Persian Rug!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_DUDE_ABIDES) {
            emitDudeAbides3D(eng, posX, posY, posZ, worldMat[B_L_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Dan's Exclusive Special Move Prop: Blazing 100 MPH Flaming Baseball Fastball + Fiery Comet Trail!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_DAN_FASTBALL) {
            emitDanFastball3D(eng, posX, posY, posZ, worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Wizard's Exclusive Special Move Prop: Gnarled Wooden Wizard Staff + Crackling Branching 3D Magic Lightning Bolts!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_WIZARD_LIGHTNING) {
            emitWizardLightning3D(eng, posX, posY, posZ, worldMat[B_L_HAND], worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Sasquatch's Exclusive Special Move Prop: Earth-Shattering Ground-Pound Shockwaves, Flying Rocks & Primal Sonic Roar Rings!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_SASQUATCH_ROAR) {
            emitSasquatchRoar3D(eng, posX, posY, posZ, st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Ninja's Exclusive Special Move Prop: Billowing 3D Smoke-Bomb Cloud (Vanish & Reappear!) + Spinning Silver Shurikens!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_NINJA_SMOKE) {
            emitNinjaSmoke3D(eng, posX, posY, posZ, st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Alien's Exclusive Special Move Prop: Hovering 3D UFO Flying Saucer + Glowing Tractor Beam + Transporter Dematerialization Particles!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_ALIEN_BEAM) {
            emitAlienBeam3D(eng, posX, posY, posZ, st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Football Player's Exclusive Special Move Prop: Spiraling 3D Football + Full 3D Crowd Member Sprinting Out & Tackling Him!!
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_FOOTBALL_TACKLE) {
            emitFootballTackle3D(eng, posX, posY, posZ, worldMat[B_R_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Skateboarder's Exclusive Special Move Prop: 3D Maple Vert Skateboard (Indy Grab + 900° Kickflip Air!)
        if (!lod && st.seq.getActiveSpecialMoveId() == DanceChoreography.SPECIAL_SKATER_900) {
            emitSkater9003D(eng, posX, posY, posZ, worldMat[B_L_FOOT], worldMat[B_R_FOOT], worldMat[B_L_HAND], st.beatPhase, st.seq.getActiveSpecialPhase(), scale);
        }
        // Universal Character-Appropriate Crowd Interaction Specials (Spin-Kick Duel, Ollie Over Fan, Levitation Zap, Hype Chest-Bump, Crowd Dance-Off!)
        if (!lod && spId >= DanceChoreography.SPECIAL_CROWD_SPINKICK && spId <= DanceChoreography.SPECIAL_CROWD_DANCEOFF) {
            emitCrowdInteraction3D(eng, spId, posX, posY, posZ, worldMat[B_L_FOOT], worldMat[B_R_FOOT], worldMat[B_L_HAND], worldMat[B_R_HAND], st.beatPhase, spPh, scale);
        }
        // Hotdog Man's Exclusive Special Move Prop: Obvious 3D Red Ketchup & Yellow Mustard Squeeze Bottles Held Overhead Dousing Himself!!
        if (!lod && spId == DanceChoreography.SPECIAL_HOTDOG_SQUIRT) {
            emitHotdogSquirt3D(eng, posX, posY, posZ, worldMat[B_HEAD], worldMat[B_L_HAND], worldMat[B_R_HAND], st.beatPhase, spPh, scale);
        }
        // Snowman's Exclusive Special Move Prop: Plucks & Chomps His Carrot Nose -> Real Crowd Fan Runs Up & Sticks a New Carrot On Him!!
        if (!lod && spId == DanceChoreography.SPECIAL_SNOWMAN_CARROT) {
            emitSnowmanCarrotSpecial3D(eng, posX, posY, posZ, worldMat[B_HEAD], worldMat[B_R_HAND], st.beatPhase, spPh, scale);
        }
        // Corgi's Exclusive Special Move Props: Giant Roasted 3D Turkey Leg Feast, Adorable Sploot Hearts & Crowd Belly-Rub Vignette!!
        if (!lod && spId == DanceChoreography.SPECIAL_CORGI_TURKEY) {
            emitCorgiTurkeyLeg3D(eng, posX, posY, posZ, worldMat[B_HEAD], worldMat[B_L_HAND], worldMat[B_R_HAND], st.beatPhase, spPh, scale * 0.85f);
        }
        if (!lod && spId == DanceChoreography.SPECIAL_CORGI_SPLOOT) {
            emitCorgiSplootFx3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale * 0.85f);
        }
        if (!lod && spId == DanceChoreography.SPECIAL_CORGI_BELLYRUB) {
            emitCorgiBellyRub3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale);
        }
        // Gingy's Exclusive Special Move Props: Giant 3D Milk Glass Cannonball Dunk + Real Crowd Member Cookie Bite!
        if (!lod && spId == DanceChoreography.SPECIAL_GINGY_MILK) {
            emitGingyMilkDunk3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale);
        }
        if (!lod && spId == DanceChoreography.SPECIAL_GINGY_BITE) {
            emitGingyBite3D(eng, posX, posY, posZ, worldMat[B_CHEST], worldMat[B_HEAD], st.beatPhase, spPh, scale);
        }
        // Timothy's Exclusive Special Move Props: Gigantic Descending 3D Foot Squish + Crowd Member Bug-Spray Blast!
        if (!lod && spId == DanceChoreography.SPECIAL_TIMOTHY_SQUISH) {
            emitTimothySquish3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale);
        }
        if (!lod && spId == DanceChoreography.SPECIAL_TIMOTHY_SPRAY) {
            emitTimothySpray3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale);
        }
        // Farmer's Exclusive Special Move Props: Water-Shooting Lawn Sprinkler Dance + Blooming Ring of 3D Sunflowers!!
        if (!lod && spId == DanceChoreography.SPECIAL_FARMER_SPRINKLER) {
            emitFarmerSprinkler3D(eng, posX, posY, posZ, worldMat[B_L_UARM], worldMat[B_L_HAND], worldMat[B_R_UARM], worldMat[B_R_HAND], st.beatPhase, spPh, scale);
        }
        // Astronaut's Exclusive Special Move Props: 3D Space Shuttle Liftoff & Orbit + Low-Gravity Crowd Zero-G Float!!
        if (!lod && spId == DanceChoreography.SPECIAL_ASTRO_SHUTTLE) {
            emitAstroShuttle3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale);
        }
        if (!lod && spId == DanceChoreography.SPECIAL_ASTRO_ZEROG) {
            emitAstroZeroG3D(eng, posX, posY, posZ, st.beatPhase, spPh, scale);
        }

        // Optional glowing club glowstick held directly in the moving right hand bone!
        if (holdGlowstick) {
            float[] hm = worldMat[B_R_HAND];
            float hx = hm[3], hy = hm[7], hz = hm[11];
            // Tip extends along local hand forward/up axis
            float tx = hx + hm[2] * 0.24f - hm[1] * 0.14f;
            float ty = hy + hm[6] * 0.24f - hm[5] * 0.14f;
            float tz = hz + hm[10] * 0.24f - hm[9] * 0.14f;
            float w = 0.024f * scale;
            eng.addAuraQuad(hx - w, hy, hz, hx + w, hy, hz, tx + w, ty, tz, tx - w, ty, tz, glowR, glowG, glowB, 0.92f);
            eng.addAuraQuad(hx, hy - w, hz, hx, hy + w, hz, tx, ty + w, tz, tx, ty - w, tz, glowR, glowG, glowB, 0.92f);
        }
    }

    private static void emitFloorShadow(ToonEngine3D eng, float cx, float y, float cz, float rad) {
        int segs = 16;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            eng.addFxTri(cx, y, cz,
                    cx + (float) Math.cos(a0) * rad, y, cz + (float) Math.sin(a0) * rad * 0.85f,
                    cx + (float) Math.cos(a1) * rad, y, cz + (float) Math.sin(a1) * rad * 0.85f,
                    0.03f, 0.02f, 0.08f, 0.58f);
        }
    }

    /** Emits an adorable, unmistakably cat-like cel-shaded 3D Orange-Tabby Kitten cradled & twirled right between Bubs' hands! */
    private static void emitTwirledKitten3D(ToonEngine3D eng, float[] lHand, float[] rHand,
                                            float[] headMat, float[] chestMat,
                                            float beat, float spPhase, float scale) {
        float lx = lHand[3], ly = lHand[7], lz = lHand[11];
        float rx = rHand[3], ry = rHand[7], rz = rHand[11];
        float cx = (lx + rx) * 0.5f;
        float cy = (ly + ry) * 0.5f + 0.068f * scale;
        float cz = (lz + rz) * 0.5f;

        // Keep the kitten locked facing straight toward Bubs' face/chest as Bubs twirls him around!
        float toCharX = headMat[3] - cx;
        float toCharZ = headMat[11] - cz;
        float horizDist = (float) Math.sqrt(toCharX * toCharX + toCharZ * toCharZ);
        float yaw;
        if (horizDist > 0.04f) {
            yaw = (float) Math.atan2(toCharX, toCharZ);
        } else {
            // Fallback if held directly overhead: face opposite chest's forward (+Z) axis
            yaw = (float) Math.atan2(-chestMat[2], -chestMat[10]);
        }
        float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw);
        float s = 1.24f * scale;
        float pawKick = (float) Math.sin(beat * Math.PI * 4.0) * 0.036f * s;
        float tailWag = (float) Math.sin(beat * Math.PI * 3.0) * 0.060f * s;

        // Helper: transform kitten-local (x,y,z) into world space
        // Local +Z = nose/forward, Local +X = right, Local +Y = up

        // Rich orange-marmalade tabby coat palette!
        float oR = 0.96f, oG = 0.54f, oB = 0.16f; // Warm marmalade orange fur
        float dR = 0.72f, dG = 0.30f, dB = 0.08f; // Crisp dark-amber tabby stripes
        float cR = 1.00f, cG = 0.95f, cB = 0.86f; // Fluffy cream bib, whisker pads & paw socks
        float pR = 1.00f, pG = 0.48f, pB = 0.64f; // Rosy pink nose, inner ears & toe beans

        // 1. Sleek Feline Body (slender waist, rounded haunches, fluffy cream chest bib & 3 crisp tabby saddle stripes!)
        emitSceneEllipsoid(eng, cx, cy, cz, 0.078f * s, 0.074f * s, 0.158f * s, cosY, sinY, oR, oG, oB);
        // Sculpted feline shoulders & rear haunches
        emitSceneEllipsoid(eng, cx + sinY * (0.075f * s), cy + 0.014f * s, cz + cosY * (0.075f * s),
                0.072f * s, 0.070f * s, 0.068f * s, cosY, sinY, oR, oG, oB);
        emitSceneEllipsoid(eng, cx - sinY * (0.095f * s), cy + 0.010f * s, cz - cosY * (0.095f * s),
                0.078f * s, 0.074f * s, 0.078f * s, cosY, sinY, oR, oG, oB);
        // Fluffy cream chest bib & belly
        emitSceneEllipsoid(eng, cx + sinY * (0.092f * s), cy - 0.012f * s, cz + cosY * (0.092f * s),
                0.056f * s, 0.058f * s, 0.052f * s, cosY, sinY, cR, cG, cB);
        emitSceneEllipsoid(eng, cx, cy - 0.032f * s, cz, 0.058f * s, 0.048f * s, 0.112f * s, cosY, sinY, cR, cG, cB);
        // 3 distinct dark-amber tabby stripes curving across the cat's back
        for (int st = -1; st <= 1; st++) {
            float szOff = st * 0.058f * s;
            emitSceneEllipsoid(eng, cx + sinY * szOff, cy + 0.048f * s, cz + cosY * szOff,
                    0.070f * s, 0.034f * s, 0.018f * s, cosY, sinY, dR, dG, dB);
        }

        // Cute Red Cat Collar + Shiny Gold Jingle Bell at the neck!
        float neckX = cx + sinY * (0.125f * s), neckY = cy + 0.052f * s, neckZ = cz + cosY * (0.125f * s);
        emitSceneEllipsoid(eng, neckX, neckY, neckZ, 0.068f * s, 0.022f * s, 0.068f * s, cosY, sinY, 0.92f, 0.14f, 0.22f);
        emitSceneEllipsoid(eng, neckX + sinY * (0.066f * s), neckY - 0.022f * s, neckZ + cosY * (0.066f * s),
                0.022f * s, 0.022f * s, 0.022f * s, cosY, sinY, 1.00f, 0.84f, 0.16f);

        // 2. Classic Expressive Feline Head (slightly wider cheekbones, fluffy cheek tufts & tabby forehead "M"!)
        float hx = cx + sinY * (0.158f * s);
        float hy = cy + 0.118f * s;
        float hz = cz + cosY * (0.158f * s);
        emitSceneEllipsoid(eng, hx, hy, hz, 0.108f * s, 0.088f * s, 0.094f * s, cosY, sinY, oR, oG, oB);
        // Tabby forehead stripes
        for (int m = -1; m <= 1; m++) {
            float mx = hx + cosY * (m * 0.024f * s) + sinY * (0.062f * s);
            float mz = hz - sinY * (m * 0.024f * s) + cosY * (0.062f * s);
            emitSceneEllipsoid(eng, mx, hy + 0.056f * s, mz, 0.009f * s, 0.026f * s, 0.014f * s, cosY, sinY, dR, dG, dB);
        }

        // Twin plump ":3" cream cat whisker pads + crisp pink cat nose + tiny smiling pink mouth!
        for (int side = -1; side <= 1; side += 2) {
            float wx = hx + cosY * (side * 0.024f * s) + sinY * (0.088f * s);
            float wy = hy - 0.022f * s;
            float wz = hz - sinY * (side * 0.024f * s) + cosY * (0.088f * s);
            emitSceneEllipsoid(eng, wx, wy, wz, 0.026f * s, 0.021f * s, 0.024f * s, cosY, sinY, cR, cG, cB);

            // Fluffy lateral feline cheek fur tufts!
            float cfx = hx + cosY * (side * 0.098f * s) + sinY * (0.015f * s);
            float cfz = hz - sinY * (side * 0.098f * s) + cosY * (0.015f * s);
            emitSceneTaperedSeg(eng,
                    hx + cosY * (side * 0.072f * s), hy - 0.018f * s, hz - sinY * (side * 0.072f * s),
                    cfx + cosY * (side * 0.028f * s), hy - 0.028f * s, cfz - sinY * (side * 0.028f * s),
                    0.024f * s, 0.005f * s, 6, oR, oG, oB);

            // 3 Crisp Outward-Fanning 3D Cat Whiskers per cheek!
            for (int w = -1; w <= 1; w++) {
                float wBaseX = hx + cosY * (side * 0.044f * s) + sinY * (0.092f * s);
                float wBaseY = hy - 0.020f * s + w * 0.009f * s;
                float wBaseZ = hz - sinY * (side * 0.044f * s) + cosY * (0.092f * s);
                float wTipX  = hx + cosY * (side * 0.145f * s) + sinY * ((0.088f - Math.abs(w) * 0.012f) * s);
                float wTipY  = hy - 0.018f * s + w * 0.032f * s;
                float wTipZ  = hz - sinY * (side * 0.145f * s) + cosY * ((0.088f - Math.abs(w) * 0.012f) * s);
                emitSceneTaperedSeg(eng, wBaseX, wBaseY, wBaseZ, wTipX, wTipY, wTipZ,
                        0.0042f * s, 0.0016f * s, 4, 0.98f, 0.98f, 1.00f);
            }
        }
        // Little pink inverted-triangle nose + tiny cream chin!
        emitSceneEllipsoid(eng, hx + sinY * (0.106f * s), hy - 0.008f * s, hz + cosY * (0.106f * s),
                0.017f * s, 0.012f * s, 0.013f * s, cosY, sinY, pR, pG, pB);
        emitSceneEllipsoid(eng, hx + sinY * (0.084f * s), hy - 0.042f * s, hz + cosY * (0.084f * s),
                0.020f * s, 0.014f * s, 0.018f * s, cosY, sinY, cR, cG, cB);

        // 3. Bright Emerald Cat Eyes (vertical cat-slit pupils + glossy catchlights) & Sharp Pointed Triangular 3D Cat Ears!
        for (int side = -1; side <= 1; side += 2) {
            float ex = hx + cosY * (side * 0.044f * s) + sinY * (0.084f * s);
            float ey = hy + 0.018f * s;
            float ez = hz - sinY * (side * 0.044f * s) + cosY * (0.084f * s);
            // Bright luminous emerald-green cat iris
            emitSceneEllipsoid(eng, ex, ey, ez, 0.025f * s, 0.026f * s, 0.015f * s, cosY, sinY, 0.14f, 0.88f, 0.36f);
            // Distinct vertical feline slit pupil!
            emitSceneEllipsoid(eng, ex + sinY * (0.011f * s), ey, ez + cosY * (0.011f * s),
                    0.008f * s, 0.020f * s, 0.009f * s, cosY, sinY, 0.04f, 0.04f, 0.08f);
            // Glossy white anime catchlight sparkle
            emitSceneEllipsoid(eng, ex - cosY * (0.007f * s) + sinY * (0.014f * s), ey + 0.008f * s,
                    ez + sinY * (0.007f * s) + cosY * (0.014f * s),
                    0.006f * s, 0.006f * s, 0.005f * s, cosY, sinY, 1.0f, 1.0f, 1.0f);

            // TRUE SHARP POINTED TRIANGULAR 3D CAT EARS flaring outward (~24 deg) with recessed rosy-pink inner ear!
            float eBx = hx + cosY * (side * 0.058f * s) - sinY * (0.006f * s);
            float eBy = hy + 0.056f * s;
            float eBz = hz - sinY * (side * 0.058f * s) - cosY * (0.006f * s);
            float eTx = hx + cosY * (side * 0.104f * s) + sinY * (0.014f * s);
            float eTy = hy + 0.168f * s;
            float eTz = hz - sinY * (side * 0.104f * s) + cosY * (0.014f * s);
            emitSceneTaperedSeg(eng, eBx, eBy, eBz, eTx, eTy, eTz, 0.044f * s, 0.005f * s, 6, oR, oG, oB);
            // Recessed pink triangular inner ear facing cleanly forward!
            emitSceneTaperedSeg(eng,
                    eBx + sinY * (0.020f * s), eBy + 0.010f * s, eBz + cosY * (0.020f * s),
                    eTx + sinY * (0.012f * s) - cosY * (side * 0.006f * s), eTy - 0.018f * s,
                    eTz + cosY * (0.012f * s) + sinY * (side * 0.006f * s),
                    0.024f * s, 0.004f * s, 5, pR, pG, pB);

            // 4 Articulated Feline Legs (orange upper legs -> cute white-socked paddling cat paws!)
            float fShX = cx + cosY * (side * 0.056f * s) + sinY * (0.088f * s);
            float fShY = cy - 0.022f * s;
            float fShZ = cz - sinY * (side * 0.056f * s) + cosY * (0.088f * s);
            float fPwX = cx + cosY * (side * 0.064f * s) + sinY * (0.115f * s);
            float fPwY = cy - 0.118f * s + side * pawKick;
            float fPwZ = cz - sinY * (side * 0.064f * s) + cosY * (0.115f * s);
            emitSceneTaperedSeg(eng, fShX, fShY, fShZ, fPwX, fPwY + 0.018f * s, fPwZ,
                    0.026f * s, 0.018f * s, 6, oR, oG, oB);
            emitSceneEllipsoid(eng, fPwX, fPwY, fPwZ, 0.025f * s, 0.020f * s, 0.028f * s, cosY, sinY, cR, cG, cB);

            float bHpX = cx + cosY * (side * 0.060f * s) - sinY * (0.092f * s);
            float bHpY = cy - 0.018f * s;
            float bHpZ = cz - sinY * (side * 0.060f * s) - cosY * (0.092f * s);
            float bPwX = cx + cosY * (side * 0.068f * s) - sinY * (0.104f * s);
            float bPwY = cy - 0.122f * s - side * pawKick;
            float bPwZ = cz - sinY * (side * 0.068f * s) - cosY * (0.104f * s);
            emitSceneTaperedSeg(eng, bHpX, bHpY, bHpZ, bPwX, bPwY + 0.018f * s, bPwZ,
                    0.028f * s, 0.018f * s, 6, oR, oG, oB);
            emitSceneEllipsoid(eng, bPwX, bPwY, bPwZ, 0.026f * s, 0.020f * s, 0.030f * s, cosY, sinY, cR, cG, cB);
        }

        // 4. Sleek Sinuous Question-Mark (?) Cat Tail arcing up from rump with tabby rings & cream tip!
        int tailSegs = 7;
        float prevTx = cx - sinY * (0.145f * s);
        float prevTy = cy + 0.025f * s;
        float prevTz = cz - cosY * (0.145f * s);
        for (int t = 1; t <= tailSegs; t++) {
            float f = t / (float) tailSegs;
            // Classic happy cat "?" curve: sweeps back, rises tall, then hooks gracefully forward at the tip!
            float backOff = 0.145f + (float) Math.sin(f * Math.PI * 0.85f) * 0.115f - (f * f * 0.045f);
            float upOff   = 0.025f + f * 0.235f - (f > 0.78f ? (f - 0.78f) * 0.06f : 0f);
            float swayX   = tailWag * f * f;
            float tx = cx - sinY * (backOff * s) + cosY * swayX;
            float ty = cy + upOff * s;
            float tz = cz - cosY * (backOff * s) - sinY * swayX;
            float r0 = (0.024f - (t - 1) * 0.0014f) * s;
            float r1 = (0.024f - t * 0.0014f) * s;
            boolean creamTip = (t == tailSegs);
            boolean stripeRing = (t == 3 || t == 5);
            float tr = creamTip ? cR : (stripeRing ? dR : oR);
            float tg = creamTip ? cG : (stripeRing ? dG : oG);
            float tb = creamTip ? cB : (stripeRing ? dB : oB);
            emitSceneTaperedSeg(eng, prevTx, prevTy, prevTz, tx, ty, tz, r0, r1, 6, tr, tg, tb);
            prevTx = tx; prevTy = ty; prevTz = tz;
        }
        emitSceneEllipsoid(eng, prevTx, prevTy, prevTz, 0.016f * s, 0.016f * s, 0.016f * s, cosY, sinY, cR, cG, cB);

        // 5. Sparkly Pink Hearts & Gold Comic Stars swirling around the twirled kitty!
        for (int i = 0; i < 6; i++) {
            float a = beat * 2.8f + i * (float) (Math.PI * 2.0 / 6.0);
            float sx = cx + (float) Math.cos(a) * 0.30f * s;
            float sy = cy + 0.10f * s + (float) Math.sin(a * 1.5f) * 0.14f * s;
            float sz = cz + (float) Math.sin(a) * 0.30f * s;
            boolean pink = (i % 2 == 0);
            emitStar4(eng, sx, sy, sz, 0.036f * s,
                    pink ? 1.00f : 1.00f, pink ? 0.34f : 0.90f, pink ? 0.72f : 0.30f, 0.92f);
        }
    }

    /** Emits Santa's Exclusive Special Move Props: 3D Wrapped Christmas Presents Fountain + Snowflakes! */
    private static void emitSantaGiftToss3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                            float[] lHand, float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. 6 Spinning 3D Wrapped Christmas Gift Boxes arcing skyward around Santa!
        float[][] boxCols = {
                {0.92f, 0.14f, 0.22f}, {0.10f, 0.72f, 0.34f}, {0.14f, 0.48f, 0.96f},
                {0.96f, 0.76f, 0.14f}, {0.86f, 0.18f, 0.68f}, {0.92f, 0.14f, 0.22f}
        };
        float[][] ribCols = {
                {1.00f, 0.86f, 0.24f}, {0.96f, 0.18f, 0.26f}, {0.95f, 0.97f, 1.00f},
                {0.94f, 0.16f, 0.24f}, {1.00f, 0.92f, 0.36f}, {0.98f, 0.98f, 1.00f}
        };
        for (int i = 0; i < 6; i++) {
            float ph = (spPhase * 1.55f + i * 0.166f) % 1f;
            float ang = i * 1.0472f + beat * 1.15f;
            float rad = (0.34f + ph * 0.66f) * s;
            float gx = posX + (float) Math.cos(ang) * rad;
            float gy = posY + (0.95f + (float) Math.sin(ph * Math.PI) * 1.05f) * s;
            float gz = posZ + (float) Math.sin(ang) * rad * 0.82f;
            float spin = beat * 2.6f + i * 1.1f;
            float hs = (0.095f + 0.020f * (i % 2)) * s * (float) Math.sin(Math.min(1f, ph * 3.5f) * Math.PI * 0.5f);
            emitGiftBox3D(eng, gx, gy, gz, hs, spin,
                    boxCols[i][0], boxCols[i][1], boxCols[i][2],
                    ribCols[i][0], ribCols[i][1], ribCols[i][2]);
        }

        // 2. Glowing Winter Snowflakes & Golden Sleigh-Bell Sparkles swirling around Santa!
        for (int i = 0; i < 16; i++) {
            float a = beat * 1.8f + i * 0.785f;
            float rad = (0.42f + (i % 4) * 0.22f) * s;
            float fx = posX + (float) Math.cos(a) * rad;
            float fy = posY + (0.40f + ((i * 37 + (int) (beat * 18)) % 100) / 100f * 1.65f) * s;
            float fz = posZ + (float) Math.sin(a) * rad * 0.8f;
            boolean gold = (i % 3 == 0);
            emitStar4(eng, fx, fy, fz, (gold ? 0.044f : 0.036f) * s,
                    gold ? 1.00f : 0.88f, gold ? 0.88f : 0.96f, gold ? 0.30f : 1.00f, 0.92f);
        }
    }

    private static void emitGiftBox3D(ToonEngine3D eng, float cx, float cy, float cz, float hs, float yaw,
                                      float br, float bg, float bb, float rr, float rg, float rb) {
        if (hs < 0.01f) return;
        float c = (float) Math.cos(yaw), s = (float) Math.sin(yaw);
        // Helper rotated 3D box corners
        float[][] p = new float[8][3];
        int k = 0;
        for (int sy = -1; sy <= 1; sy += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                for (int sx = -1; sx <= 1; sx += 2) {
                    float lx = sx * hs, ly = sy * hs, lz = sz * hs;
                    p[k][0] = cx + lx * c + lz * s;
                    p[k][1] = cy + ly;
                    p[k][2] = cz - lx * s + lz * c;
                    k++;
                }
            }
        }
        // 6 faces of the wrapped gift cube
        int[][] faces = {
                {4, 0, 1, 5}, {7, 3, 2, 6}, {6, 2, 0, 4},
                {5, 1, 3, 7}, {6, 4, 5, 7}, {0, 2, 3, 1}
        };
        for (int[] f : faces) {
            eng.addSceneQuadFlat(p[f[0]][0], p[f[0]][1], p[f[0]][2], p[f[1]][0], p[f[1]][1], p[f[1]][2],
                    p[f[2]][0], p[f[2]][1], p[f[2]][2], p[f[3]][0], p[f[3]][1], p[f[3]][2], br, bg, bb, 1.0f);
        }
        // Crisp contrasting 3D ribbon wrap bands around all 4 sides + top cross so every box reads unmistakably as a Gift Present!
        float rwSide = hs * 0.22f, eps = hs * 1.03f;
        // Front & Back vertical ribbon strips
        emitGiftBandQuad(eng, cx, cy, cz, c, s, -rwSide, -hs, eps, rwSide, hs, eps, rr, rg, rb);
        emitGiftBandQuad(eng, cx, cy, cz, c, s, rwSide, -hs, -eps, -rwSide, hs, -eps, rr, rg, rb);
        // Left & Right vertical ribbon strips
        emitGiftBandQuad(eng, cx, cy, cz, c, s, eps, -hs, -rwSide, eps, hs, rwSide, rr, rg, rb);
        emitGiftBandQuad(eng, cx, cy, cz, c, s, -eps, -hs, rwSide, -eps, hs, -rwSide, rr, rg, rb);
        // Glowing ribbon bow on top of the present!
        float bowH = hs * 1.32f;
        float rw = hs * 0.36f;
        eng.addSceneQuadFlat(cx - rw * c, cy + bowH, cz + rw * s, cx - rw * c, cy + hs * 1.02f, cz + rw * s,
                cx + rw * c, cy + hs * 1.02f, cz - rw * s, cx + rw * c, cy + bowH, cz - rw * s, rr, rg, rb, 0.95f);
        eng.addSceneQuadFlat(cx - rw * s, cy + bowH, cz - rw * c, cx - rw * s, cy + hs * 1.02f, cz - rw * c,
                cx + rw * s, cy + hs * 1.02f, cz + rw * c, cx + rw * s, cy + bowH, cz + rw * c, rr, rg, rb, 0.95f);
    }

    private static void emitGiftBandQuad(ToonEngine3D eng, float cx, float cy, float cz, float c, float s,
                                         float x0, float y0, float z0, float x1, float y1, float z1,
                                         float r, float g, float b) {
        float wx0 = cx + x0 * c + z0 * s, wz0 = cz - x0 * s + z0 * c;
        float wx1 = cx + x1 * c + z1 * s, wz1 = cz - x1 * s + z1 * c;
        eng.addSceneQuadFlat(wx0, cy + y0, wz0, wx1, cy + y0, wz1, wx1, cy + y1, wz1, wx0, cy + y1, wz0, r, g, b, 1.0f);
    }

    /** Emits Karate Guy's Exclusive Special Move Props: 3D Shattering Pine Karate Boards + Blazing Golden Chi Rings! */
    private static void emitKarateStrike3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                           float[] rFoot, float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        // Impact center tracks right foot during flying tornado kick, or front chest height during chops!
        boolean kickPhase = (spPhase >= 0.28f && spPhase < 0.72f);
        float ix = kickPhase ? rFoot[3] : (posX + 0.12f * s);
        float iy = kickPhase ? Math.max(posY + 0.85f * s, rFoot[7]) : (posY + 1.25f * s);
        float iz = kickPhase ? (rFoot[11] + 0.18f * s) : (posZ + 0.42f * s);

        // 1. 4 Flying Split Wooden Karate Board Halves tumbling dramatically outward!
        float burst = (spPhase * 2.2f) % 1.0f;
        for (int i = 0; i < 4; i++) {
            float dir = (i % 2 == 0) ? -1f : 1f;
            float tier = (i < 2) ? 1f : 0.65f;
            float spread = (0.08f + burst * 0.68f * tier) * s;
            float bx = ix + dir * spread;
            float by = iy + (0.20f * (float) Math.sin(burst * Math.PI) + (i < 2 ? 0.14f : -0.14f)) * s;
            float bz = iz + (0.06f + burst * 0.24f) * s;
            float rot = dir * (0.35f + burst * 5.2f) + i * 0.6f;
            float cr = (float) Math.cos(rot), sr = (float) Math.sin(rot);
            float hw = 0.14f * s, hh = 0.085f * s;
            // Warm cedar/pine karate board half (front & back face)
            float x0 = bx - hw * cr - hh * sr, y0 = by - hw * sr + hh * cr;
            float x1 = bx + hw * cr - hh * sr, y1 = by + hw * sr + hh * cr;
            float x2 = bx + hw * cr + hh * sr, y2 = by + hw * sr - hh * cr;
            float x3 = bx - hw * cr + hh * sr, y3 = by - hw * sr - hh * cr;
            eng.addSceneQuadFlat(x0, y0, bz, x1, y1, bz, x2, y2, bz, x3, y3, bz, 0.86f, 0.66f, 0.36f, 1.0f);
            eng.addSceneQuadFlat(x3, y3, bz - 0.015f, x2, y2, bz - 0.015f, x1, y1, bz - 0.015f, x0, y0, bz - 0.015f, 0.70f, 0.50f, 0.24f, 1.0f);
        }

        // 2. Blazing Golden-Orange Martial Arts Chi Shockwave Ring + Comic Impact Starburst!
        int segs = 20;
        float ringR = (0.20f + burst * 0.72f) * s;
        float ringW = 0.045f * s;
        float alpha = (1f - burst * 0.72f) * 0.88f;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            eng.addAuraQuad(
                    ix + c0 * ringR, iy + s0 * ringR, iz,
                    ix + c0 * (ringR + ringW), iy + s0 * (ringR + ringW), iz,
                    ix + c1 * (ringR + ringW), iy + s1 * (ringR + ringW), iz,
                    ix + c1 * ringR, iy + s1 * ringR, iz,
                    1.00f, 0.68f, 0.14f, alpha);
        }
        for (int k = 0; k < 10; k++) {
            float a = beat * 3.5f + k * 0.628f;
            float r = (0.25f + (k % 3) * 0.18f) * s;
            emitStar4(eng, ix + (float) Math.cos(a) * r, iy + (float) Math.sin(a) * r, iz + 0.05f,
                    0.048f * s, 1.00f, k % 2 == 0 ? 0.85f : 0.42f, 0.12f, 0.94f);
        }
    }

    /** Emits Knight's Exclusive Special Move Prop: Sculpted 3D Excalibur Broadsword in Right Hand + Sweeping Energy Slash Arcs! */
    private static void emitKnightSword3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                          float[] rHand, float beat, float spPhase, float scale) {
        // Right-hand bone transform: local axes in world space!
        // Hand local -Y points down fingers; local +Z points forward from knuckles (blade extends forward-up along +Z - 0.35*Y!)
        float hx = rHand[3], hy = rHand[7], hz = rHand[11];
        float axX = rHand[0], axY = rHand[4], axZ = rHand[8];   // Side (crossguard width)
        float ayX = rHand[1], ayY = rHand[5], ayZ = rHand[9];   // Hand up/down
        float azX = rHand[2], azY = rHand[6], azZ = rHand[10];  // Hand forward

        // Blade axis = normalized (az * 0.85 - ay * 0.52) so sword extends crisply outward from the gripped fist!
        float bx = azX * 0.85f - ayX * 0.52f;
        float by = azY * 0.85f - ayY * 0.52f;
        float bz = azZ * 0.85f - ayZ * 0.52f;
        float bLen = (float) Math.sqrt(bx * bx + by * by + bz * bz);
        if (bLen > 1e-5f) { bx /= bLen; by /= bLen; bz /= bLen; } else { by = 1f; }

        // Orthogonal blade thickness normal = ax x b
        float nx = axY * bz - axZ * by, ny = axZ * bx - axX * bz, nz = axX * by - axY * bx;
        float nLen = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (nLen > 1e-5f) { nx /= nLen; ny /= nLen; nz /= nLen; } else { nz = 1f; }

        // Orthogonal side axis = b x n
        float sx = by * nz - bz * ny, sy = bz * nx - bx * nz, sz = bx * ny - by * nx;
        float s = scale;

        // 1. Leather Grip + Golden Pommel behind hand
        float pomX = hx - bx * 0.14f * s, pomY = hy - by * 0.14f * s, pomZ = hz - bz * 0.14f * s;
        float grdX = hx + bx * 0.08f * s, grdY = hy + by * 0.08f * s, grdZ = hz + bz * 0.08f * s;
        emitOrientedBar(eng, pomX, pomY, pomZ, grdX, grdY, grdZ, sx, sy, sz, nx, ny, nz, 0.018f * s, 0.018f * s, 0.28f, 0.16f, 0.10f);
        emitOrientedBar(eng, pomX - bx * 0.04f * s, pomY - by * 0.04f * s, pomZ - bz * 0.04f * s,
                pomX, pomY, pomZ, sx, sy, sz, nx, ny, nz, 0.030f * s, 0.030f * s, 1.00f, 0.80f, 0.20f);

        // 2. Sleek Winged Golden Crossguard!
        float cgW = 0.155f * s;
        emitOrientedBar(eng,
                grdX - sx * cgW, grdY - sy * cgW, grdZ - sz * cgW,
                grdX + sx * cgW, grdY + sy * cgW, grdZ + sz * cgW,
                bx, by, bz, nx, ny, nz, 0.020f * s, 0.020f * s, 1.00f, 0.82f, 0.22f);

        // 3. Sleek Long Double-Edged Gleaming Silver-Steel Broadsword Blade + Sharp Tip!
        float midX = grdX + bx * 0.72f * s, midY = grdY + by * 0.72f * s, midZ = grdZ + bz * 0.72f * s;
        float tipX = grdX + bx * 0.96f * s, tipY = grdY + by * 0.96f * s, tipZ = grdZ + bz * 0.96f * s;
        emitOrientedBar(eng, grdX, grdY, grdZ, midX, midY, midZ, sx, sy, sz, nx, ny, nz, 0.040f * s, 0.012f * s, 0.88f, 0.94f, 1.00f);
        // Tapered pointed sword tip (4 faces converging to tip!)
        float w = 0.040f * s, th = 0.012f * s;
        float mLx = midX - sx * w, mLy = midY - sy * w, mLz = midZ - sz * w;
        float mRx = midX + sx * w, mRy = midY + sy * w, mRz = midZ + sz * w;
        float mFx = midX + nx * th, mFy = midY + ny * th, mFz = midZ + nz * th;
        float mBx = midX - nx * th, mBy = midY - ny * th, mBz = midZ - nz * th;
        eng.addSceneTri(mLx, mLy, mLz, nx, ny, nz, mFx, mFy, mFz, nx, ny, nz, tipX, tipY, tipZ, bx, by, bz, 0.94f, 0.97f, 1.00f, 1.0f);
        eng.addSceneTri(mFx, mFy, mFz, nx, ny, nz, mRx, mRy, mRz, nx, ny, nz, tipX, tipY, tipZ, bx, by, bz, 0.78f, 0.86f, 0.96f, 1.0f);
        eng.addSceneTri(mRx, mRy, mRz, -nx, -ny, -nz, mBx, mBy, mBz, -nx, -ny, -nz, tipX, tipY, tipZ, bx, by, bz, 0.94f, 0.97f, 1.00f, 1.0f);
        eng.addSceneTri(mBx, mBy, mBz, -nx, -ny, -nz, mLx, mLy, mLz, -nx, -ny, -nz, tipX, tipY, tipZ, bx, by, bz, 0.78f, 0.86f, 0.96f, 1.0f);

        // 4. Sweeping Luminous Cyan-White & Gold 3D Excalibur Slash Arc Ribbons around the Knight!
        int segs = 22;
        float arcBaseAng = beat * 3.8f + spPhase * 12f;
        float slashY = posY + (spPhase > 0.76f ? 1.85f : 1.18f) * s;
        float innerR = (spPhase > 0.76f ? 0.35f : 0.72f) * s;
        float outerR = (spPhase > 0.76f ? 0.62f : 1.32f) * s;
        for (int i = 0; i < segs; i++) {
            float t0 = i / (float) segs, t1 = (i + 1) / (float) segs;
            float a0 = arcBaseAng - t0 * 3.4f, a1 = arcBaseAng - t1 * 3.4f;
            float dy0 = (float) Math.sin(a0) * 0.24f * s, dy1 = (float) Math.sin(a1) * 0.24f * s;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float al = (1f - t0) * 0.88f;
            eng.addAuraQuad(
                    posX + c0 * innerR, slashY + dy0, posZ + s0 * innerR,
                    posX + c0 * outerR, slashY + dy0 + 0.04f * s, posZ + s0 * outerR,
                    posX + c1 * outerR, slashY + dy1 + 0.04f * s, posZ + s1 * outerR,
                    posX + c1 * innerR, slashY + dy1, posZ + s1 * innerR,
                    0.20f + 0.80f * (1f - t0), 0.92f, 1.00f, al);
        }
        // Gleaming Excalibur tip starburst!
        emitStar4(eng, tipX, tipY, tipZ, 0.11f * s, 1.00f, 0.94f, 0.50f, 0.95f);
        emitStar4(eng, tipX, tipY, tipZ, 0.06f * s, 0.20f, 0.96f, 1.00f, 0.98f);
    }

    /** Emits Future SciFi Girl's Exclusive Special Move Prop: Hand-Wielded & Orbiting 3D Neon Identity Light Discs + Laser Grid Trails! */
    private static void emitSciFiLightDisc3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                             float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Blazing 3D Neon Identity Disc held right in her right hand!
        float hx = rHand[3] + rHand[2] * 0.14f * s;
        float hy = rHand[7] + rHand[6] * 0.14f * s;
        float hz = rHand[11] + rHand[10] * 0.14f * s;
        emitGlowingIdentityRing3D(eng, hx, hy, hz, 0.185f * s, 0.042f * s, beat * 6.0f, 0.35f, 0.10f, 0.94f, 1.00f);

        // 2. Two Orbiting 3D Neon Identity Light Discs carving glowing Tron light-ribbon rings around her!
        for (int d = 0; d < 2; d++) {
            float orbitA = beat * 3.4f + d * (float) Math.PI + spPhase * 8f;
            float rad = (0.72f + 0.18f * (float) Math.sin(spPhase * Math.PI)) * s;
            float dx = posX + (float) Math.cos(orbitA) * rad;
            float dy = posY + (1.05f + (d == 0 ? 0.22f : -0.18f) * (float) Math.sin(orbitA * 1.2f)) * s;
            float dz = posZ + (float) Math.sin(orbitA) * rad;
            emitGlowingIdentityRing3D(eng, dx, dy, dz, 0.175f * s, 0.038f * s, orbitA * 2.5f, (d == 0 ? 0.25f : -0.25f), 0.12f, 0.96f, 1.00f);

            // Sweeping glowing cyan laser trail behind each orbiting disc!
            int segs = 14;
            for (int i = 0; i < segs; i++) {
                float t0 = i / (float) segs, t1 = (i + 1) / (float) segs;
                float a0 = orbitA - t0 * 1.9f, a1 = orbitA - t1 * 1.9f;
                float y0 = posY + (1.05f + (d == 0 ? 0.22f : -0.18f) * (float) Math.sin(a0 * 1.2f)) * s;
                float y1 = posY + (1.05f + (d == 0 ? 0.22f : -0.18f) * (float) Math.sin(a1 * 1.2f)) * s;
                float w = (0.042f * (1f - t0)) * s;
                eng.addAuraQuad(
                        posX + (float) Math.cos(a0) * rad, y0 - w, posZ + (float) Math.sin(a0) * rad,
                        posX + (float) Math.cos(a0) * rad, y0 + w, posZ + (float) Math.sin(a0) * rad,
                        posX + (float) Math.cos(a1) * rad, y1 + w, posZ + (float) Math.sin(a1) * rad,
                        posX + (float) Math.cos(a1) * rad, y1 - w, posZ + (float) Math.sin(a1) * rad,
                        0.15f, 0.94f, 1.00f, (1f - t0) * 0.85f);
            }
        }
    }

    private static void emitGlowingIdentityRing3D(ToonEngine3D eng, float cx, float cy, float cz,
                                                  float outerR, float thickness, float spin, float tiltX,
                                                  float r, float g, float b) {
        int segs = 20;
        float innerR = outerR - thickness;
        float midR = outerR - thickness * 0.45f;
        float ct = (float) Math.cos(tiltX), st = (float) Math.sin(tiltX);
        for (int i = 0; i < segs; i++) {
            float a0 = spin + (float) (i * Math.PI * 2.0 / segs);
            float a1 = spin + (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            // Dark obsidian inner ring chassis
            eng.addSceneQuadFlat(
                    cx + c0 * innerR, cy + s0 * innerR * st, cz + s0 * innerR * ct,
                    cx + c0 * midR,   cy + s0 * midR * st,   cz + s0 * midR * ct,
                    cx + c1 * midR,   cy + s1 * midR * st,   cz + s1 * midR * ct,
                    cx + c1 * innerR, cy + s1 * innerR * st, cz + s1 * innerR * ct,
                    0.06f, 0.09f, 0.14f, 1.0f);
            // Blazing glowing ice-white/cyan outer blade ring!
            eng.addAuraQuad(
                    cx + c0 * midR,   cy + s0 * midR * st,   cz + s0 * midR * ct,
                    cx + c0 * outerR, cy + s0 * outerR * st, cz + s0 * outerR * ct,
                    cx + c1 * outerR, cy + s1 * outerR * st, cz + s1 * outerR * ct,
                    cx + c1 * midR,   cy + s1 * midR * st,   cz + s1 * midR * ct,
                    r, g, b, 0.96f);
        }
    }

    /** Emits Sheet Ghost's Exclusive Special Move Props: Spooky Floating Spectral Wisps & Rising Ectoplasm Rings! */
    private static void emitGhostSpook3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                         float beat, float spPhase, float scale) {
        float s = scale;
        // 5 Orbiting Mini Glowing Spectral Ectoplasm Ghost Wisps!
        for (int i = 0; i < 5; i++) {
            float a = beat * 2.1f + i * 1.2566f;
            float rad = (0.58f + 0.16f * (float) Math.sin(beat * 1.5f + i)) * s;
            float wx = posX + (float) Math.cos(a) * rad;
            float wy = posY + (0.88f + 0.42f * (float) Math.sin(beat * 2.4f + i * 1.4f)) * s;
            float wz = posZ + (float) Math.sin(a) * rad;
            emitSceneEllipsoid(eng, wx, wy, wz, 0.068f * s, 0.095f * s, 0.068f * s, 1f, 0f, 0.72f, 0.98f, 1.00f);
            emitStar4(eng, wx, wy + 0.02f * s, wz + 0.07f * s, 0.045f * s, 0.45f, 0.95f, 1.00f, 0.92f);
        }
        // Rising eerie violet-cyan spectral rings!
        for (int r = 0; r < 2; r++) {
            float ph = (spPhase * 1.8f + r * 0.5f) % 1f;
            float ry = posY + (0.25f + ph * 1.65f) * s;
            float rad = (0.42f + ph * 0.45f) * s;
            float al = (1f - ph) * 0.75f;
            int segs = 18;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                eng.addAuraQuad(
                        posX + (float) Math.cos(a0) * rad, ry, posZ + (float) Math.sin(a0) * rad,
                        posX + (float) Math.cos(a0) * (rad + 0.05f * s), ry + 0.03f * s, posZ + (float) Math.sin(a0) * (rad + 0.05f * s),
                        posX + (float) Math.cos(a1) * (rad + 0.05f * s), ry + 0.03f * s, posZ + (float) Math.sin(a1) * (rad + 0.05f * s),
                        posX + (float) Math.cos(a1) * rad, ry, posZ + (float) Math.sin(a1) * rad,
                        r == 0 ? 0.35f : 0.75f, r == 0 ? 1.00f : 0.30f, 1.00f, al);
            }
        }
    }

    /** Emits Mummy's Exclusive Special Move Props: Unraveling 3D Linen Bandage Spirals & Emerald Pharaoh Curse Sparks! */
    private static void emitMummyCurse3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                         float beat, float spPhase, float scale) {
        float s = scale;
        // 2 Wide Unraveling Linen Bandage Spirals whipping outward around the Mummy!
        for (int rib = 0; rib < 2; rib++) {
            int segs = 28;
            float px = 0, py = 0, pz = 0;
            for (int i = 0; i <= segs; i++) {
                float t = i / (float) segs;
                float a = t * 9.5f + beat * 2.8f + rib * 3.1415f;
                float rad = (0.34f + t * 0.62f) * s;
                float x = posX + (float) Math.cos(a) * rad;
                float y = posY + (0.28f + t * 1.48f + 0.08f * (float) Math.sin(t * 10f)) * s;
                float z = posZ + (float) Math.sin(a) * rad;
                float w = 0.038f * s;
                if (i > 0) {
                    eng.addSceneQuadFlat(px, py - w, pz, x, y - w, z, x, y + w, z, px, py + w, pz, 0.88f, 0.82f, 0.66f, 1.0f);
                }
                px = x; py = y; pz = z;
            }
        }
        // Glowing emerald-gold ancient Egyptian Pharaoh curse stars!
        for (int k = 0; k < 12; k++) {
            float a = beat * 2.2f + k * 0.5236f;
            float rad = (0.48f + (k % 3) * 0.22f) * s;
            emitStar4(eng, posX + (float) Math.cos(a) * rad, posY + (0.45f + (k % 5) * 0.28f) * s,
                    posZ + (float) Math.sin(a) * rad, 0.048f * s,
                    k % 2 == 0 ? 0.25f : 1.00f, k % 2 == 0 ? 0.96f : 0.85f, k % 2 == 0 ? 0.45f : 0.22f, 0.92f);
        }
    }

    /** Emits Werewolf's Exclusive Special Move Props: Giant Glowing 3D Full Moon + Triple Crimson-Cyan Beast Claw Slash Marks! */
    private static void emitWerewolfMoon3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                           float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Giant Luminous 3D Full Moon rising right behind the howling Werewolf!
        float moonScale = Math.min(1f, spPhase * 3.0f);
        float moonY = posY + (1.35f + 0.35f * moonScale) * s;
        float moonR = 0.46f * moonScale * s;
        if (moonR > 0.05f) {
            emitSceneEllipsoid(eng, posX, moonY, posZ - 0.65f * s, moonR, moonR, 0.08f * s, 1f, 0f, 0.96f, 0.94f, 0.82f);
            // Soft silver lunar halo ring!
            int segs = 20;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                eng.addAuraQuad(
                        posX + (float) Math.cos(a0) * moonR, moonY + (float) Math.sin(a0) * moonR, posZ - 0.68f * s,
                        posX + (float) Math.cos(a0) * (moonR * 1.24f), moonY + (float) Math.sin(a0) * (moonR * 1.24f), posZ - 0.68f * s,
                        posX + (float) Math.cos(a1) * (moonR * 1.24f), moonY + (float) Math.sin(a1) * (moonR * 1.24f), posZ - 0.68f * s,
                        posX + (float) Math.cos(a1) * moonR, moonY + (float) Math.sin(a1) * moonR, posZ - 0.68f * s,
                        0.72f, 0.88f, 1.00f, 0.55f);
            }
        }
        // 2. Three Blazing Parallel Beast Claw Slash Arcs ripping through the foreground!
        if (spPhase < 0.62f) {
            float slashP = (spPhase * 2.5f) % 1f;
            float al = (float) Math.sin(slashP * Math.PI) * 0.92f;
            for (int cl = -1; cl <= 1; cl++) {
                float ox = cl * 0.14f * s;
                float oy = cl * 0.09f * s;
                float x0 = posX - 0.52f * s + ox, y0 = posY + 1.48f * s + oy;
                float x1 = posX + 0.52f * s + ox, y1 = posY + 0.72f * s + oy;
                float z = posZ + 0.42f * s;
                eng.addAuraQuad(x0, y0 - 0.028f * s, z, x1, y1 - 0.012f * s, z,
                        x1, y1 + 0.012f * s, z, x0, y0 + 0.028f * s, z, 1.00f, 0.22f, 0.36f, al);
            }
        }
    }

    /** Emits Swole Guy's Exclusive Special Move Props: Comic Flex-Glints on Biceps + Orbiting Heavy Chrome Dumbbells ("YEAH BUDDY!!") */
    private static void emitSwoleFlex3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                        float[] lArm, float[] rArm, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Giant Flashing Comic Golden "FLEX GLINT" Starbursts popping right off his massive biceps & chest!
        float pulse = 0.65f + 0.55f * (float) Math.abs(Math.sin(beat * Math.PI * 2.0));
        emitStar4(eng, lArm[3] - 0.10f * s, lArm[7] + 0.04f * s, lArm[11] + 0.14f * s, 0.12f * pulse * s, 1.00f, 0.90f, 0.28f, 0.96f);
        emitStar4(eng, rArm[3] + 0.10f * s, rArm[7] + 0.04f * s, rArm[11] + 0.14f * s, 0.12f * pulse * s, 1.00f, 0.90f, 0.28f, 0.96f);
        emitStar4(eng, posX, posY + 1.38f * s, posZ + 0.24f * s, 0.09f * pulse * s, 1.00f, 0.98f, 0.80f, 0.92f);

        // 2. Two Orbiting Spinning 3D Heavy Championship Chrome Dumbbells ("LIGHTWEIGHT BABY!!")
        for (int d = 0; d < 2; d++) {
            float a = beat * 2.4f + d * (float) Math.PI;
            float rad = 0.72f * s;
            float dx = posX + (float) Math.cos(a) * rad;
            float dy = posY + (1.12f + 0.22f * (float) Math.sin(beat * 2.0f + d * 2f)) * s;
            float dz = posZ + (float) Math.sin(a) * rad;
            float spin = beat * 3.5f + d;
            float cs = (float) Math.cos(spin), sn = (float) Math.sin(spin);
            float bx = cs * 0.14f * s, bz = sn * 0.14f * s;
            // Chrome bar + heavy dark-iron weight plates on both ends!
            emitOrientedBar(eng, dx - bx, dy, dz - bz, dx + bx, dy, dz + bz, 0f, 1f, 0f, -sn, 0f, cs, 0.016f * s, 0.016f * s, 0.85f, 0.90f, 0.96f);
            emitSceneEllipsoid(eng, dx - bx, dy, dz - bz, 0.072f * s, 0.078f * s, 0.048f * s, cs, sn, 0.16f, 0.18f, 0.24f);
            emitSceneEllipsoid(eng, dx + bx, dy, dz + bz, 0.072f * s, 0.078f * s, 0.048f * s, cs, sn, 0.16f, 0.18f, 0.24f);
        }
    }

    /** Emits Duder's Duder Meme Props: 3D White Russian in Left Hand + Bowling Ball Strike & Pins + Glowing Persian Rug! */
    private static void emitDudeAbides3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                         float[] lHand, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. "CAREFUL, MAN, THERE'S A BEVERAGE HERE!" — 3D White Russian Rocks Glass held upright in his left hand!
        float gx = lHand[3], gy = lHand[7] + 0.04f * s, gz = lHand[11] + 0.04f * s;
        // Creamy Kahlua-and-cream swirl + clear icy rim!
        emitSceneEllipsoid(eng, gx, gy, gz, 0.052f * s, 0.064f * s, 0.052f * s, 1f, 0f, 0.86f, 0.78f, 0.66f);
        emitSceneEllipsoid(eng, gx, gy + 0.036f * s, gz, 0.050f * s, 0.022f * s, 0.050f * s, 1f, 0f, 0.96f, 0.94f, 0.90f);
        emitSceneEllipsoid(eng, gx, gy - 0.030f * s, gz, 0.048f * s, 0.028f * s, 0.048f * s, 1f, 0f, 0.38f, 0.22f, 0.12f);

        // 2. "THAT RUG REALLY TIED THE ROOM TOGETHER!" — Ornate Glowing Crimson-and-Gold Persian Rug on the dance floor!
        float rugW = 0.86f * s, rugD = 0.62f * s, ry = posY + 0.018f;
        eng.addSceneQuadFlat(posX - rugW, ry, posZ - rugD, posX - rugW, ry, posZ + rugD,
                posX + rugW, ry, posZ + rugD, posX + rugW, ry, posZ - rugD, 0.68f, 0.14f, 0.18f, 1.0f);
        // Gold ornate inner Persian rug border & turquoise center medallion!
        float iw = rugW * 0.82f, id = rugD * 0.78f;
        eng.addSceneQuadFlat(posX - iw, ry + 0.004f, posZ - id, posX - iw, ry + 0.004f, posZ + id,
                posX + iw, ry + 0.004f, posZ + id, posX + iw, ry + 0.004f, posZ - id, 0.88f, 0.72f, 0.30f, 1.0f);
        float mw = rugW * 0.56f, md = rugD * 0.52f;
        eng.addSceneQuadFlat(posX - mw, ry + 0.008f, posZ - md, posX - mw, ry + 0.008f, posZ + md,
                posX + mw, ry + 0.008f, posZ + md, posX + mw, ry + 0.008f, posZ - md, 0.16f, 0.38f, 0.48f, 1.0f);

        // 3. "STRIKE!! MARK IT ZERO!" — Rolling 3D Glossy Black Bowling Ball + Scattering 3D White/Red Bowling Pins!
        if (spPhase >= 0.30f) {
            float rollT = Math.min(1f, (spPhase - 0.30f) / 0.45f);
            float bx = posX + (0.28f + rollT * 0.65f) * s;
            float bz = posZ + (0.15f + rollT * 0.52f) * s;
            emitSceneEllipsoid(eng, bx, posY + 0.12f * s, bz, 0.12f * s, 0.12f * s, 0.12f * s, 1f, 0f, 0.10f, 0.12f, 0.18f);
            // 4 Classic White Bowling Pins with red neck stripes flying outward on impact!
            float scatter = Math.max(0f, (rollT - 0.35f) / 0.65f);
            for (int p = 0; p < 4; p++) {
                float dir = (p % 2 == 0) ? 1f : -1f;
                float px = posX + (0.62f + dir * scatter * (0.35f + p * 0.09f)) * s;
                float py = posY + (0.16f + (float) Math.sin(scatter * Math.PI) * (0.48f + p * 0.08f)) * s;
                float pz = posZ + (0.45f + (p - 1.5f) * 0.16f) * s;
                emitSceneEllipsoid(eng, px, py, pz, 0.045f * s, 0.135f * s, 0.045f * s, 1f, 0f, 0.98f, 0.97f, 0.94f);
                emitSceneEllipsoid(eng, px, py + 0.075f * s, pz, 0.032f * s, 0.022f * s, 0.032f * s, 1f, 0f, 0.90f, 0.14f, 0.18f);
            }
            if (scatter > 0.05f && scatter < 0.85f) {
                emitStar4(eng, posX + 0.65f * s, posY + 0.35f * s, posZ + 0.45f * s, 0.14f * s, 1.00f, 0.92f, 0.25f, 0.95f);
            }
        }
    }

    /** Emits Dan's Exclusive Special Move Prop: 100 MPH Blazing Flaming Baseball Fastball + Fire Comet Trail! */
    private static void emitDanFastball3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                          float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        float bx, by, bz;
        if (spPhase < 0.42f) {
            // Cocked in pitching hand during wind-up!
            bx = rHand[3]; by = rHand[7]; bz = rHand[11];
        } else {
            // Blazing 100 MPH Fastball streaking forward with fiery orange-gold comet rings!
            float fly = Math.min(1f, (spPhase - 0.42f) / 0.35f);
            bx = posX + (0.20f + fly * 0.45f) * s;
            by = posY + (1.32f - fly * 0.10f) * s;
            bz = posZ + (0.28f + fly * 0.95f) * s;
            // Blazing fiery comet tail & speed rings behind the fastball!
            for (int t = 1; t <= 4; t++) {
                float back = t * 0.14f * s;
                emitStar4(eng, bx - fly * back * 0.3f, by, bz - back, (0.09f - t * 0.014f) * s,
                        1.00f, 0.45f + t * 0.10f, 0.10f, 0.92f - t * 0.15f);
            }
        }
        // Crisp 3D White Baseball + Red Stitch Band!
        emitSceneEllipsoid(eng, bx, by, bz, 0.072f * s, 0.072f * s, 0.072f * s, 1f, 0f, 0.98f, 0.97f, 0.94f);
        emitSceneEllipsoid(eng, bx, by, bz, 0.075f * s, 0.018f * s, 0.075f * s, 1f, 0f, 0.92f, 0.14f, 0.18f);
        emitStar4(eng, bx, by, bz + 0.08f * s, 0.08f * s, 1.00f, 0.85f, 0.20f, 0.95f);
    }

    /** Emits Wizard's Exclusive Special Move Props: 3D Gnarled Wooden Staff in Right Hand + Jagged Crackling Magic Lightning Bolts from Left Hand! */
    private static void emitWizardLightning3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                              float[] lHand, float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Tall Gnarled Wooden Wizard Staff held in Right Hand
        float rx = rHand[3], ry = rHand[7], rz = rHand[11];
        float botY = Math.max(posY + 0.02f, ry - 0.98f * s);
        float topY = ry + 0.78f * s;
        emitOrientedBar(eng, rx, botY, rz, rx, topY, rz, 1f, 0f, 0f, 0f, 0f, 1f, 0.024f * s, 0.024f * s, 0.44f, 0.30f, 0.18f);
        // Glowing arcane crystal tip crown on top of the staff!
        emitSceneEllipsoid(eng, rx, topY + 0.04f * s, rz, 0.045f * s, 0.062f * s, 0.045f * s, 1f, 0f, 0.55f, 0.92f, 1.00f);
        emitStar4(eng, rx, topY + 0.05f * s, rz + 0.06f * s, 0.11f * s, 0.75f, 0.96f, 1.00f, 0.96f);

        // 2. Blazing Electric Blue-White Magic Lightning Orb hovering right above his outstretched Left Palm!
        float lx = lHand[3], ly = lHand[7] + 0.08f * s, lz = lHand[11] + 0.04f * s;
        float orbPulse = 0.85f + 0.35f * (float) Math.abs(Math.sin(beat * Math.PI * 4.0));
        emitStar4(eng, lx, ly, lz, 0.14f * orbPulse * s, 0.45f, 0.88f, 1.00f, 0.96f);
        emitStar4(eng, lx, ly, lz + 0.02f, 0.08f * orbPulse * s, 1.00f, 1.00f, 1.00f, 0.98f);

        // 3. Jagged Branching 3D Magic Lightning Bolts crackling wildly from his Left Palm & Staff Tip!!
        int bolts = (spPhase > 0.25f) ? 4 : 2;
        for (int b = 0; b < bolts; b++) {
            float sx = (b < 2) ? lx : rx;
            float sy = (b < 2) ? ly : (topY + 0.05f * s);
            float sz = (b < 2) ? lz : rz;
            float baseAng = b * 1.55f + (float) Math.floor(beat * 6f) * 1.1f;
            float dirX = (b == 0) ? -0.45f : ((b == 1) ? 0.25f : (float) Math.cos(baseAng) * 0.65f);
            float dirY = (b < 2) ? 0.68f : 0.35f;
            float dirZ = (b < 2) ? 0.25f : (float) Math.sin(baseAng) * 0.45f;
            float px = sx, py = sy, pz = sz;
            int segs = 7;
            for (int k = 1; k <= segs; k++) {
                float t = k / (float) segs;
                // Deterministic crisp lightning zigzag jitter updated rapidly on the beat!
                float seed = (float) Math.sin(k * 13.7f + b * 5.3f + Math.floor(beat * 12f) * 2.9f);
                float seed2 = (float) Math.cos(k * 9.1f + b * 7.7f + Math.floor(beat * 12f) * 3.1f);
                float nx = sx + (dirX * t + seed * 0.16f) * s;
                float ny = sy + (dirY * t + seed2 * 0.11f) * s;
                float nz = sz + (dirZ * t + seed * 0.10f) * s;
                float w = (0.032f - t * 0.018f) * s;
                // Outer electric cyan-blue halo + blinding white core!
                eng.addAuraQuad(px - w, py, pz, px + w, py, pz, nx + w, ny, nz, nx - w, ny, nz, 0.25f, 0.78f, 1.00f, 0.90f);
                float cw = w * 0.48f;
                eng.addAuraQuad(px - cw, py, pz + 0.01f, px + cw, py, pz + 0.01f, nx + cw, ny, nz + 0.01f, nx - cw, ny, nz + 0.01f, 0.95f, 0.98f, 1.00f, 0.98f);
                px = nx; py = ny; pz = nz;
            }
        }

        // 4. Rotating Glowing Arcane Rune Ring on the stage floor around the Wizard!
        float ringR = 0.78f * s;
        float ryFloor = posY + 0.025f;
        int rSegs = 24;
        for (int i = 0; i < rSegs; i++) {
            float a0 = beat * 0.8f + (float) (i * Math.PI * 2.0 / rSegs);
            float a1 = beat * 0.8f + (float) ((i + 1) * Math.PI * 2.0 / rSegs);
            eng.addAuraQuad(
                    posX + (float) Math.cos(a0) * ringR, ryFloor, posZ + (float) Math.sin(a0) * ringR,
                    posX + (float) Math.cos(a0) * (ringR + 0.045f * s), ryFloor, posZ + (float) Math.sin(a0) * (ringR + 0.045f * s),
                    posX + (float) Math.cos(a1) * (ringR + 0.045f * s), ryFloor, posZ + (float) Math.sin(a1) * (ringR + 0.045f * s),
                    posX + (float) Math.cos(a1) * ringR, ryFloor, posZ + (float) Math.sin(a1) * ringR,
                    0.35f, 0.86f, 1.00f, 0.82f);
        }
    }

    /** Emits Sasquatch's Exclusive Special Move Props: Earth-Cracking Ground-Pound Shockwaves, Flying Boulders & Sonic Roar Rings! */
    private static void emitSasquatchRoar3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                            float beat, float spPhase, float scale) {
        float s = scale;
        if (spPhase < 0.52f) {
            // Gorilla Ground-Pound Earth Shockwave Rings + Flying Rock Debris bursting off the dance floor!
            float pulse = (spPhase * 4.0f) % 1.0f;
            float ringR = (0.30f + pulse * 0.95f) * s;
            int segs = 20;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                eng.addAuraQuad(
                        posX + (float) Math.cos(a0) * ringR, posY + 0.03f, posZ + (float) Math.sin(a0) * ringR,
                        posX + (float) Math.cos(a0) * (ringR + 0.09f * s), posY + 0.05f, posZ + (float) Math.sin(a0) * (ringR + 0.09f * s),
                        posX + (float) Math.cos(a1) * (ringR + 0.09f * s), posY + 0.05f, posZ + (float) Math.sin(a1) * (ringR + 0.09f * s),
                        posX + (float) Math.cos(a1) * ringR, posY + 0.03f, posZ + (float) Math.sin(a1) * ringR,
                        0.95f, 0.58f, 0.16f, (1f - pulse) * 0.90f);
            }
            for (int r = 0; r < 6; r++) {
                float a = r * 1.0472f + 0.3f;
                float dist = (0.32f + pulse * 0.65f) * s;
                float ry = posY + (0.08f + (float) Math.sin(pulse * Math.PI) * (0.42f + (r % 2) * 0.18f)) * s;
                emitSceneEllipsoid(eng, posX + (float) Math.cos(a) * dist, ry, posZ + (float) Math.sin(a) * dist,
                        0.068f * s, 0.052f * s, 0.062f * s, 1f, 0f, 0.48f, 0.36f, 0.26f);
            }
        } else {
            // Thunderous Primal Bigfoot Roar expanding sonic wave rings from his mouth!
            for (int w = 0; w < 3; w++) {
                float ph = ((spPhase - 0.52f) * 3.0f + w * 0.333f) % 1.0f;
                float rad = (0.22f + ph * 0.88f) * s;
                float cy = posY + (1.58f + ph * 0.35f) * s;
                int segs = 18;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    eng.addAuraQuad(
                            posX + (float) Math.cos(a0) * rad, cy + (float) Math.sin(a0) * rad, posZ + 0.25f * s,
                            posX + (float) Math.cos(a0) * (rad + 0.05f * s), cy + (float) Math.sin(a0) * (rad + 0.05f * s), posZ + 0.25f * s,
                            posX + (float) Math.cos(a1) * (rad + 0.05f * s), cy + (float) Math.sin(a1) * (rad + 0.05f * s), posZ + 0.25f * s,
                            posX + (float) Math.cos(a1) * rad, cy + (float) Math.sin(a1) * rad, posZ + 0.25f * s,
                            1.00f, 0.78f, 0.22f, (1f - ph) * 0.85f);
                }
            }
        }
    }

    /** Emits Ninja's Exclusive Special Move Props: Billowing 3D Smoke-Bomb Cloud (Vanish & Reappear!) + Spinning Silver Shurikens! */
    private static void emitNinjaSmoke3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                         float beat, float spPhase, float scale) {
        float s = scale;
        // Smoke Burst 1 (Vanish: 0.22..0.52) & Smoke Burst 2 (Reappear: 0.60..0.88)!
        float puffEnv = 0f;
        if (spPhase >= 0.22f && spPhase <= 0.56f) {
            puffEnv = (float) Math.sin(((spPhase - 0.22f) / 0.34f) * Math.PI);
        } else if (spPhase >= 0.60f && spPhase <= 0.88f) {
            puffEnv = (float) Math.sin(((spPhase - 0.60f) / 0.28f) * Math.PI);
        }
        if (puffEnv > 0.05f) {
            // 11 Billowing Cartoon-Shinobi White/Silver Smoke Cloud Puffs!
            float[][] puffs = {
                    { 0.00f, 0.95f,  0.10f, 0.34f}, {-0.30f, 0.78f,  0.14f, 0.26f},
                    { 0.30f, 0.82f,  0.12f, 0.26f}, {-0.22f, 1.32f,  0.08f, 0.24f},
                    { 0.24f, 1.28f,  0.08f, 0.24f}, { 0.00f, 1.52f,  0.04f, 0.25f},
                    {-0.36f, 0.38f,  0.16f, 0.24f}, { 0.36f, 0.42f,  0.14f, 0.24f},
                    { 0.00f, 0.44f,  0.22f, 0.28f}, {-0.14f, 1.05f, -0.18f, 0.26f},
                    { 0.16f, 0.98f, -0.18f, 0.26f}
            };
            float spread = 0.75f + 0.55f * (1f - puffEnv);
            for (int i = 0; i < puffs.length; i++) {
                float[] pf = puffs[i];
                float r = pf[3] * (0.45f + 0.65f * puffEnv) * s;
                float shade = (i % 2 == 0) ? 0.92f : 0.78f;
                emitSceneEllipsoid(eng, posX + pf[0] * spread * s, posY + pf[1] * s, posZ + pf[2] * spread * s,
                        r, r * 0.92f, r, 1f, 0f, shade, shade, shade + 0.04f);
            }
        }
        // Spinning Gleaming Silver 4-Point Ninja Shuriken Stars zipping around the smoke cloud!
        if (spPhase >= 0.25f && spPhase <= 0.85f) {
            for (int k = 0; k < 4; k++) {
                float a = beat * 5.2f + k * 1.5708f;
                float rad = 0.68f * s;
                emitStar4(eng, posX + (float) Math.cos(a) * rad, posY + (0.65f + k * 0.28f) * s,
                        posZ + (float) Math.sin(a) * rad, 0.095f * s, 0.88f, 0.94f, 1.00f, 0.96f);
            }
        }
    }

    /** Emits Alien's Exclusive Special Move Props: Hovering 3D UFO Saucer + Shimmering Tractor Beam Cone + Rising/Descending Transporter Rings! */
    private static void emitAlienBeam3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                        float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Gleaming Metallic 3D UFO Flying Saucer descending & hovering right overhead!
        float enter = Math.min(1f, spPhase / 0.14f);
        float exit = (spPhase > 0.86f) ? (1f - (spPhase - 0.86f) / 0.14f) : 1f;
        float ufoVis = Math.max(0f, Math.min(enter, exit));
        float ufoY = posY + (2.35f + 0.55f * (1f - ufoVis) + 0.06f * (float) Math.sin(beat * 4.0f)) * s;
        float ufoX = posX + 0.08f * (float) Math.sin(beat * 2.2f) * s;
        if (ufoVis > 0.05f) {
            // Silver saucer disc + glowing emerald-cyan glass cockpit dome + blinking neon rim lights!
            emitSceneEllipsoid(eng, ufoX, ufoY, posZ, 0.62f * s, 0.12f * s, 0.62f * s, 1f, 0f, 0.66f, 0.74f, 0.82f);
            emitSceneEllipsoid(eng, ufoX, ufoY + 0.10f * s, posZ, 0.28f * s, 0.16f * s, 0.28f * s, 1f, 0f, 0.28f, 0.96f, 0.78f);
            for (int k = 0; k < 8; k++) {
                float a = beat * 3.8f + k * 0.7854f;
                float lx = ufoX + (float) Math.cos(a) * 0.54f * s;
                float lz = posZ + (float) Math.sin(a) * 0.54f * s;
                emitStar4(eng, lx, ufoY, lz, 0.065f * s, k % 2 == 0 ? 0.25f : 0.18f, 1.00f, k % 2 == 0 ? 0.55f : 0.96f, 0.96f);
            }
        }
        // 2. Shimmering Translucent Emerald-Cyan Tractor Beam Cone firing from saucer down to floor!
        if (spPhase >= 0.06f && spPhase <= 0.88f) {
            float beamAl = 0.28f + 0.12f * (float) Math.sin(beat * 10.0f);
            int segs = 12;
            float rTop = 0.22f * s, rBot = 0.56f * s;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
                float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
                eng.addAuraQuad(
                        posX + c0 * rBot, posY + 0.04f * s, posZ + s0 * rBot,
                        posX + c1 * rBot, posY + 0.04f * s, posZ + s1 * rBot,
                        ufoX + c1 * rTop, ufoY - 0.08f * s, posZ + s1 * rTop,
                        ufoX + c0 * rTop, ufoY - 0.08f * s, posZ + s0 * rTop,
                        0.22f, 1.00f, 0.68f, beamAl);
            }
            // Rising & descending glowing Transporter Rings + shimmering dematerialization sparks!
            for (int r = 0; r < 3; r++) {
                float dir = (spPhase < 0.50f) ? 1f : -1f;
                float rf = (((spPhase * 4.5f * dir) + r * 0.33f) % 1f + 1f) % 1f;
                float ry = posY + (0.12f + rf * 2.05f) * s;
                float rad = (0.46f - rf * 0.18f) * s;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    eng.addAuraQuad(
                            posX + (float) Math.cos(a0) * rad, ry - 0.025f * s, posZ + (float) Math.sin(a0) * rad,
                            posX + (float) Math.cos(a1) * rad, ry - 0.025f * s, posZ + (float) Math.sin(a1) * rad,
                            posX + (float) Math.cos(a1) * rad, ry + 0.025f * s, posZ + (float) Math.sin(a1) * rad,
                            posX + (float) Math.cos(a0) * rad, ry + 0.025f * s, posZ + (float) Math.sin(a0) * rad,
                            0.55f, 1.00f, 0.90f, 0.78f);
                }
            }
            // Sparkling green-cyan transporter particles swirling inside the beam!
            for (int k = 0; k < 14; k++) {
                float a = beat * 4.2f + k * 0.71f;
                float py = posY + (((k * 0.19f + spPhase * 2.4f) % 1f) * 2.1f) * s;
                float pr = (0.12f + (k % 3) * 0.13f) * s;
                emitStar4(eng, posX + (float) Math.cos(a) * pr, py, posZ + (float) Math.sin(a) * pr,
                        0.055f * s, 0.45f, 1.00f, 0.85f, 0.92f);
            }
        }
    }

    /** Emits Football Player's Exclusive Special Move Props: Spiraling 3D Football + Full 3D Animated Crowd Member Sprinting Out & Tackling Him!! */
    private static void emitFootballTackle3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                             float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. 3D Brown Leather Football with Crisp White Laces (spirals in -> caught in right hand -> pops slightly on tackle!)
        float bx, by, bz;
        if (spPhase < 0.16f) {
            float ft = spPhase / 0.16f;
            float hx = rHand[3], hy = rHand[7], hz = rHand[11];
            bx = (posX + 1.95f * s) * (1f - ft) + hx * ft;
            by = (posY + 2.25f * s) * (1f - ft) + hy * ft + (float) Math.sin(ft * Math.PI) * 0.35f * s;
            bz = (posZ + 0.35f * s) * (1f - ft) + hz * ft;
        } else if (spPhase < 0.44f) {
            bx = rHand[3]; by = rHand[7] + 0.04f * s; bz = rHand[11] + 0.06f * s;
        } else if (spPhase < 0.76f) {
            // Pops onto the turf right beside him during the tackle!
            float bt = (spPhase - 0.44f) / 0.32f;
            float hop = (float) Math.abs(Math.sin(bt * Math.PI * 2.5f)) * (1f - bt) * 0.28f;
            bx = posX + (0.62f + bt * 0.18f) * s;
            by = posY + (0.10f + hop) * s;
            bz = posZ + 0.22f * s;
        } else {
            bx = -999f; by = -999f; bz = -999f; // Tossed aside as he dusts himself off & dances!
        }
        if (bx > -100f) {
            float spin = beat * 8.0f;
            float cs = (float) Math.cos(spin), sn = (float) Math.sin(spin);
            emitSceneEllipsoid(eng, bx, by, bz, 0.155f * s, 0.092f * s, 0.092f * s, cs, sn, 0.56f, 0.27f, 0.12f);
            // Crisp white football laces stripe on top!
            emitSceneEllipsoid(eng, bx, by + 0.080f * s, bz + 0.025f * s, 0.065f * s, 0.018f * s, 0.022f * s, cs, sn, 0.98f, 0.98f, 0.98f);
        }

        // 2. REAL MODELED 3D CROWD MEMBER SPRINTING OUT OF THE CLUB CROWD & TACKLING HIM!! (spPhase 0.14 .. 0.80)
        if (spPhase >= 0.14f && spPhase <= 0.80f) {
            emitRealCrowdActorForSpecial(eng, DanceChoreography.SPECIAL_FOOTBALL_TACKLE, posX, posY, posZ, beat, spPhase, scale);
        }

        // 3. COMIC IMPACT STARBURSTS ("WHAM!!") right at tackle collision (spPhase 0.36 .. 0.48)!
        if (spPhase >= 0.36f && spPhase <= 0.48f) {
            float imp = (float) Math.sin((spPhase - 0.36f) / 0.12f * Math.PI);
            for (int k = 0; k < 8; k++) {
                float a = k * 0.7854f + beat * 3f;
                float r = (0.28f + imp * 0.38f) * s;
                emitStar4(eng, posX + (float) Math.cos(a) * r, posY + (0.85f + (float) Math.sin(a) * r * 0.8f) * s,
                        posZ + 0.26f * s, (0.09f + 0.05f * imp) * s, 1.00f, k % 2 == 0 ? 0.88f : 0.30f, 0.15f, 0.96f);
            }
        }
        // 4. Cute little dust-cloud puffs popping off his shoulder pads as he dusts himself off (spPhase 0.76 .. 0.94)!
        if (spPhase >= 0.76f && spPhase <= 0.94f) {
            float dp = (spPhase - 0.76f) / 0.18f;
            float side = (dp < 0.5f) ? -1f : 1f;
            float local = (dp % 0.5f) * 2f;
            emitStar4(eng, posX + side * (0.28f + local * 0.24f) * s, posY + (1.38f + local * 0.14f) * s,
                    posZ + 0.18f * s, 0.07f * (1f - local * 0.5f) * s, 0.92f, 0.94f, 0.98f, 0.82f);
        }
    }

    /** Renders a detailed 3D Vert Skateboard (maple deck with kicked nose & tail, dark grip top, vibrant graphic underside, silver trucks & 4 neon wheels) with full 3D yaw, ollie pitch & kickflip roll! */
    private static void emitSkateboard3D(ToonEngine3D eng, float cx, float cy, float cz,
                                         float yaw, float roll, float scale) {
        emitSkateboard3D(eng, cx, cy, cz, yaw, 0f, roll, scale);
    }

    private static void emitSkateboard3D(ToonEngine3D eng, float cx, float cy, float cz,
                                         float yaw, float pitch, float roll, float scale) {
        float s = scale;
        float cyaw = (float) Math.cos(yaw), syaw = (float) Math.sin(yaw);
        float cp = (float) Math.cos(pitch), sp = (float) Math.sin(pitch);
        float cr = (float) Math.cos(roll), sr = (float) Math.sin(roll);
        // Orthonormal skateboard frame: F = nose->tail length axis, U = deck normal, R = deck width axis
        float fx = cyaw * cp, fy = sp, fz = syaw * cp;
        float ux0 = -cyaw * sp, uy0 = cp, uz0 = -syaw * sp;
        float rx0 = -syaw, ry0 = 0f, rz0 = cyaw;
        // Apply kickflip roll around F axis!
        float ux = ux0 * cr + rx0 * sr, uy = uy0 * cr + ry0 * sr, uz = uz0 * cr + rz0 * sr;
        float rx = rx0 * cr - ux0 * sr, ry = ry0 * cr - uy0 * sr, rz = rz0 * cr - uz0 * sr;

        // 1. Main maple deck plank (grip-tape top + hot cyan/magenta graphic underside!)
        float halfL = 0.28f * s, halfW = 0.125f * s, halfT = 0.014f * s;
        emitOrientedBar(eng,
                cx - fx * halfL + ux * (halfT * 0.55f), cy - fy * halfL + uy * (halfT * 0.55f), cz - fz * halfL + uz * (halfT * 0.55f),
                cx + fx * halfL + ux * (halfT * 0.55f), cy + fy * halfL + uy * (halfT * 0.55f), cz + fz * halfL + uz * (halfT * 0.55f),
                rx, ry, rz, ux, uy, uz, halfW, halfT, 0.11f, 0.13f, 0.18f); // Dark grip tape top
        emitOrientedBar(eng,
                cx - fx * (halfL * 0.96f) - ux * (halfT * 0.65f), cy - fy * (halfL * 0.96f) - uy * (halfT * 0.65f), cz - fz * (halfL * 0.96f) - uz * (halfT * 0.65f),
                cx + fx * (halfL * 0.96f) - ux * (halfT * 0.65f), cy + fy * (halfL * 0.96f) - uy * (halfT * 0.65f), cz + fz * (halfL * 0.96f) - uz * (halfT * 0.65f),
                rx, ry, rz, ux, uy, uz, halfW * 0.96f, halfT * 0.85f, 0.06f, 0.88f, 0.98f); // Electric cyan graphic deck bottom
        // Bold neon magenta center racing stripe on underside!
        emitOrientedBar(eng,
                cx - fx * (halfL * 0.88f) - ux * (halfT * 1.12f), cy - fy * (halfL * 0.88f) - uy * (halfT * 1.12f), cz - fz * (halfL * 0.88f) - uz * (halfT * 1.12f),
                cx + fx * (halfL * 0.88f) - ux * (halfT * 1.12f), cy + fy * (halfL * 0.88f) - uy * (halfT * 1.12f), cz + fz * (halfL * 0.88f) - uz * (halfT * 1.12f),
                rx, ry, rz, ux, uy, uz, halfW * 0.38f, halfT * 0.45f, 1.00f, 0.22f, 0.66f);

        // 2. Kicked-up Nose & Tail tips (unmistakable skateboard silhouette!)
        for (int end = -1; end <= 1; end += 2) {
            float bx = cx + end * fx * halfL, by = cy + end * fy * halfL, bz = cz + end * fz * halfL;
            float tipX = bx + end * fx * (0.145f * s) + ux * (0.042f * s);
            float tipY = by + end * fy * (0.145f * s) + uy * (0.042f * s);
            float tipZ = bz + end * fz * (0.145f * s) + uz * (0.042f * s);
            emitOrientedBar(eng, bx, by, bz, tipX, tipY, tipZ,
                    rx, ry, rz, ux, uy, uz, halfW * 0.82f, halfT * 0.95f, 0.14f, 0.16f, 0.22f);
            emitOrientedBar(eng,
                    bx - ux * (halfT * 0.7f), by - uy * (halfT * 0.7f), bz - uz * (halfT * 0.7f),
                    tipX - ux * (halfT * 0.7f), tipY - uy * (halfT * 0.7f), tipZ - uz * (halfT * 0.7f),
                    rx, ry, rz, ux, uy, uz, halfW * 0.78f, halfT * 0.70f, 1.00f, 0.82f, 0.18f); // Bright gold nose/tail kick underside
        }

        // 3. Twin Silver Metallic Trucks & 4 Chunky Urethane Wheels!
        for (int end = -1; end <= 1; end += 2) {
            float tx = cx + end * fx * (0.205f * s) - ux * (0.052f * s);
            float ty = cy + end * fy * (0.205f * s) - uy * (0.052f * s);
            float tz = cz + end * fz * (0.205f * s) - uz * (0.052f * s);
            // Axle crossbar
            emitOrientedBar(eng,
                    tx - rx * (0.115f * s), ty - ry * (0.115f * s), tz - rz * (0.115f * s),
                    tx + rx * (0.115f * s), ty + ry * (0.115f * s), tz + rz * (0.115f * s),
                    fx, fy, fz, ux, uy, uz, 0.018f * s, 0.018f * s, 0.80f, 0.84f, 0.90f);
            // 2 bright orange/cream wheels per truck!
            for (int side = -1; side <= 1; side += 2) {
                float wx = tx + rx * (side * 0.112f * s);
                float wy = ty + ry * (side * 0.112f * s);
                float wz = tz + rz * (side * 0.112f * s);
                emitSceneEllipsoid(eng, wx, wy, wz, 0.042f * s, 0.042f * s, 0.042f * s, cyaw, syaw, 1.00f, 0.62f, 0.14f);
            }
        }
    }

    /** Emits Skateboarder's 900-Degree Vert Indy Grab & Kickflip Air 3D Skateboard + Wind-Trail Sparks! */
    private static void emitSkater9003D(ToonEngine3D eng, float posX, float posY, float posZ,
                                        float[] lFoot, float[] rFoot, float[] lHand,
                                        float beat, float spPhase, float scale) {
        float s = scale;
        float bx = (lFoot[3] + rFoot[3]) * 0.5f;
        float by = Math.min(lFoot[7], rFoot[7]) - 0.04f * s;
        float bz = (lFoot[11] + rFoot[11]) * 0.5f;
        float yaw = (spPhase >= 0.18f && spPhase <= 0.78f) ? ((spPhase - 0.18f) / 0.60f * (float) Math.PI * 5.0f) : 0.35f;
        float roll = (spPhase >= 0.18f && spPhase <= 0.78f) ? 0.55f : 0f;
        emitSkateboard3D(eng, bx, by, bz, yaw, roll, s);
        if (spPhase >= 0.18f && spPhase <= 0.78f) {
            for (int k = 0; k < 6; k++) {
                float a = beat * 6.5f + k * 1.047f;
                float rad = 0.58f * s;
                emitStar4(eng, posX + (float) Math.cos(a) * rad, by + (0.12f + (k % 3) * 0.24f) * s,
                        posZ + (float) Math.sin(a) * rad, 0.075f * s, 0.15f, 0.95f, 1.00f, 0.90f);
            }
        }
    }

    private static final DanceChoreography.Pose CROWD_POSE_TMP = new DanceChoreography.Pose();
    private static final DanceChoreography.Pose CROWD_POSE_CUR = new DanceChoreography.Pose();
    private static int crowdSmoothSpId = -1;
    private static float crowdSmoothLastPhase = 99f;
    private static boolean crowdSmoothInit = false;
    private static float crowdCurTx, crowdCurTy, crowdCurTz, crowdCurYaw;

    /**
     * Renders a REAL 22-bone skinned, cel-shaded, textured 3D Crowd Member from NightclubSceneBuilder!
     * During live songs, this exact crowd member literally leaves their spot in the club crowd, sprints onto the stage,
     * performs the character-matched interaction stunt, and runs RIGHT BACK to their spot in the crowd!
     */
    private static void emitRealCrowdActorForSpecial(ToonEngine3D eng, int spId, float posX, float posY, float posZ,
                                                     float beat, float spPhase, float scale) {
        NightclubSceneBuilder.ensureAtlasesBuilt(eng);
        int crowdIdx = (NightclubSceneBuilder.activeCrowdInteractorIdx >= 0)
                ? NightclubSceneBuilder.activeCrowdInteractorIdx
                : (Math.abs(spId * 3 + 1) % 6);
        CharacterModel cm = NightclubSceneBuilder.getInteractorModel(crowdIdx);
        int cSlot = NightclubSceneBuilder.getInteractorSlot(crowdIdx);
        float cScale = NightclubSceneBuilder.getInteractorScale(crowdIdx) * scale;
        boolean fromRealCrowd = NightclubSceneBuilder.crowdStageActive && (NightclubSceneBuilder.activeCrowdInteractorIdx >= 0);

        float homeX = fromRealCrowd ? NightclubSceneBuilder.getInteractorHomeX(crowdIdx) : (posX - 1.95f * scale);
        float homeZ = fromRealCrowd ? NightclubSceneBuilder.getInteractorHomeZ(crowdIdx) : (posZ - 0.10f * scale);

        DanceChoreography.Pose p = CROWD_POSE_TMP;
        p.reset();
        float tx = homeX, ty = posY, tz = homeZ, yaw = 0f;
        // Smooth athletic stride frequency (avoids frantic rapid leg jitter!)
        float runCyc = (float) Math.sin(spPhase * 22.0f);
        float s = scale;

        if (spId == DanceChoreography.SPECIAL_FOOTBALL_TACKLE) {
            if (spPhase < 0.36f) {
                float t = Math.max(0f, (spPhase - 0.14f) / 0.22f);
                tx = homeX * (1f - t) + (posX - 0.24f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.08f * s) * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX - 0.24f * s) - homeX, (posZ + 0.08f * s) - homeZ);
                applySprintPose(p, runCyc);
                if (t > 0.72f) {
                    float d = (t - 0.72f) / 0.28f;
                    p.hipPitch = 1.15f * d; p.hipY = 0.22f * d;
                    p.lShPitch = -2.2f * d; p.rShPitch = -2.2f * d; p.lElbFlex = 0.25f; p.rElbFlex = 0.25f;
                }
            } else if (spPhase < 0.52f) {
                // Full horizontal flying spear tackle through our Football Player!
                float t = (spPhase - 0.36f) / 0.16f;
                tx = posX + (-0.24f + t * 0.92f) * s;
                tz = posZ + 0.12f * s;
                ty = posY + (0.28f * (1f - t)) * s;
                yaw = 1.48f;
                p.hipY = -0.35f * t;
                p.hipPitch = 1.42f;
                p.lHipPitch = -0.25f; p.rHipPitch = -0.25f; p.lKneeBend = 0.35f; p.rKneeBend = 0.35f;
                p.lShPitch = -2.35f; p.rShPitch = -2.35f; p.lElbFlex = 0.22f; p.rElbFlex = 0.22f;
            } else {
                // Scrambles up & sprints right back to their crowd spot!
                float t = Math.min(1f, (spPhase - 0.52f) / 0.28f);
                float sx0 = posX + 0.68f * s, sz0 = posZ + 0.12f * s;
                tx = sx0 * (1f - t) + homeX * t;
                tz = sz0 * (1f - t) + homeZ * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - sx0, homeZ - sz0);
                applySprintPose(p, runCyc);
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_SPINKICK) {
            if (spPhase < 0.26f) {
                float t = spPhase / 0.26f;
                tx = homeX * (1f - t) + (posX - 0.38f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.08f * s) * t;
                yaw = (float) Math.atan2((posX - 0.38f * s) - homeX, (posZ + 0.08f * s) - homeZ);
                if (t > 0.62f) {
                    float kt = (t - 0.62f) / 0.38f;
                    float air = (float) Math.sin(kt * Math.PI);
                    ty = posY + 0.48f * air * s;
                    p.spinY = kt * 6.283f;
                    p.rHipRoll = 0.72f * air; p.rHipPitch = 1.38f * air; p.rKneeBend = 0.08f;
                    p.lHipPitch = 0.48f * air; p.lKneeBend = 1.22f * air;
                    p.lShRoll = -1.02f; p.rShRoll = 1.02f;
                } else {
                    ty = posY + 0.07f * Math.abs(runCyc) * s;
                    applySprintPose(p, runCyc);
                }
            } else if (spPhase < 0.70f) {
                // Bounces back into cocky kung-fu guard & beckons hero ("bring it!") while hero kips up!
                float t = Math.min(1f, (spPhase - 0.26f) / 0.14f);
                float taunt = (float) Math.sin((spPhase - 0.26f) * 12.0f);
                tx = posX + (-0.38f - 0.56f * t) * s;
                tz = posZ + 0.08f * s;
                yaw = 1.42f;
                p.hipY = 0.07f * Math.abs(taunt) - 0.05f;
                p.lHipRoll = -0.32f; p.rHipRoll = 0.32f; p.lKneeBend = 0.54f; p.rKneeBend = 0.54f;
                p.lShRoll = -0.45f; p.rShRoll = 0.45f;
                p.lShPitch = -1.35f + 0.20f * taunt; p.rShPitch = -1.35f - 0.20f * taunt;
                p.lElbFlex = 1.55f; p.rElbFlex = 1.45f;
            } else {
                // Counter spin-kicked tumbling cleanly through the air back toward their spot in the crowd!
                float t = (spPhase - 0.70f) / 0.30f;
                float sx0 = posX - 0.94f * s, sz0 = posZ + 0.08f * s;
                tx = sx0 * (1f - t) + homeX * t;
                tz = sz0 * (1f - t) + homeZ * t;
                ty = posY + 0.88f * (float) Math.sin(t * Math.PI) * s;
                p.hipPitch = -t * 6.283f;
                p.spinY = t * 3.1416f;
                p.lShRoll = -1.35f; p.rShRoll = 1.35f; p.lKneeBend = 1.05f; p.rKneeBend = 1.05f;
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_OLLIE) {
            if (spPhase < 0.22f) {
                // Sprints eagerly out from the crowd to dead-center stage!
                float t = spPhase / 0.22f;
                tx = homeX * (1f - t) + (posX + 0.02f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.06f * s) * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX + 0.02f * s) - homeX, (posZ + 0.06f * s) - homeZ);
                applySprintPose(p, runCyc);
            } else if (spPhase < 0.66f) {
                // Drops into a super-low turtle/frog crouch right in center stage so Skater rockets cleanly OVER them!
                float ct = (spPhase - 0.22f) / 0.44f;
                float drop = Math.min(1f, ct * 4.5f);
                boolean peekingUp = (ct > 0.38f);
                tx = posX + 0.02f * s; tz = posZ + 0.06f * s; yaw = 0.25f;
                p.hipY = -0.56f * drop;
                p.chestPitch = (peekingUp ? 0.92f : 1.12f) * drop;
                // Covers head in comic brace at takeoff, then peeks UP in awe as Skater flies overhead!
                p.headPitch = peekingUp ? -0.45f : (0.55f * drop);
                p.lHipRoll = -0.32f; p.rHipRoll = 0.32f;
                p.lHipPitch = 1.48f * drop; p.rHipPitch = 1.48f * drop;
                p.lKneeBend = 2.05f * drop; p.rKneeBend = 2.05f * drop;
                p.lShRoll = -0.25f; p.rShRoll = 0.25f;
                p.lShPitch = -1.65f * drop; p.rShPitch = -1.65f * drop;
                p.lElbFlex = 1.85f * drop; p.rElbFlex = 1.85f * drop;
            } else if (spPhase < 0.75f) {
                // Springs up cheering wildly as the skater stomps the landing!
                float ut = (spPhase - 0.66f) / 0.09f;
                tx = posX + (0.02f + 0.06f * ut) * s; tz = posZ + 0.06f * s;
                ty = posY + 0.16f * (float) Math.sin(ut * Math.PI) * s;
                yaw = 0.25f + 0.90f * ut;
                p.hipY = -0.56f * (1f - ut);
                p.lShRoll = -0.85f * ut; p.rShRoll = 0.85f * ut;
                p.lShPitch = -2.15f * ut; p.rShPitch = -2.15f * ut;
            } else if (spPhase < 0.89f) {
                // LEAPS UP FOR AN ALIGNED MID-AIR HIGH-FIVE WITH THE SKATER!!
                float ht = (spPhase - 0.75f) / 0.14f;
                float jmp = (float) Math.sin(ht * Math.PI);
                tx = posX + 0.06f * s; tz = posZ + 0.06f * s;
                ty = posY + 0.36f * jmp * s;
                yaw = 1.15f; // Facing right straight toward skater!
                p.lKneeBend = 0.52f * jmp; p.rKneeBend = 0.52f * jmp;
                p.rShRoll = 0.68f * jmp; p.rShPitch = -2.42f * jmp; p.rElbFlex = 0.18f;
                p.lShRoll = -0.78f * jmp; p.lShPitch = -1.65f * jmp; p.lElbFlex = 0.32f;
            } else {
                // Sprints hyped right back into the crowd!
                float t = (spPhase - 0.89f) / 0.11f;
                tx = (posX + 0.06f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.06f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX + 0.06f * s), homeZ - (posZ + 0.06f * s));
                applySprintPose(p, runCyc);
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_ZAP_FLOAT) {
            if (spPhase < 0.22f) {
                // Curious fan runs onstage up near hero!
                float t = spPhase / 0.22f;
                tx = homeX * (1f - t) + (posX - 0.88f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.06f * s) * t;
                ty = posY + 0.07f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX - 0.88f * s) - homeX, (posZ + 0.06f * s) - homeZ);
                applySprintPose(p, runCyc);
            } else if (spPhase < 0.74f) {
                // YANKED SKYWARD & ORBITS IN A SMOOTH ZERO-G ARC OVERHEAD swimming & tumbling comically in mid-air!!
                float t = (spPhase - 0.22f) / 0.52f;
                float lift = (float) Math.sin(Math.min(1f, t * 1.15f) * Math.PI * 0.5f);
                if (t > 0.85f) lift *= (1f - (t - 0.85f) / 0.15f * 0.25f);
                float orbitX = -0.96f + 0.34f * (float) Math.sin(t * Math.PI * 2.0f);
                float orbitY = 0.96f * lift + 0.12f * (float) Math.sin(t * Math.PI * 2.0f) * lift;
                tx = posX + orbitX * s;
                tz = posZ + (0.06f + 0.16f * (float) Math.cos(t * Math.PI * 2.0f)) * s;
                ty = posY + orbitY * s;
                p.spinY = t * 6.283f;
                p.hipRoll = 0.58f * (float) Math.sin(t * 5.0f);
                p.hipPitch = 0.42f * (float) Math.cos(t * 4.5f);
                p.lShRoll = -1.32f; p.rShRoll = 1.32f;
                p.lShPitch = -1.70f + 0.48f * (float) Math.sin(t * 9.5f);
                p.rShPitch = -1.70f - 0.48f * (float) Math.sin(t * 9.5f);
                p.lHipPitch = 0.56f * (float) Math.sin(t * 9.0f); p.rHipPitch = -0.56f * (float) Math.sin(t * 9.0f);
                p.lKneeBend = 0.92f; p.rKneeBend = 0.92f;
            } else if (spPhase < 0.86f) {
                // BEAM CUT! Plummets down with a comic bouncy butt-splat & dizzy head-rub!
                float dt = (spPhase - 0.74f) / 0.12f;
                tx = posX - 0.88f * s; tz = posZ + 0.06f * s; yaw = 0.35f;
                if (dt < 0.45f) {
                    float fall = dt / 0.45f;
                    ty = posY + 0.92f * (1f - fall * fall) * s;
                    p.hipPitch = -0.85f * fall;
                    p.lShRoll = -1.35f; p.rShRoll = 1.35f; p.lShPitch = -2.2f; p.rShPitch = -2.2f;
                } else {
                    float bncT = (dt - 0.45f) / 0.55f;
                    float bnc = (float) Math.sin(bncT * Math.PI);
                    ty = posY + 0.16f * bnc * s;
                    p.hipY = -0.45f * (1f - bncT * 0.6f);
                    p.hipPitch = -0.38f * (1f - bncT);
                    p.headRoll = 0.32f * (float) Math.sin(bncT * 7.5f);
                    p.rShPitch = -1.95f; p.rElbFlex = 1.75f; // Rubbing dizzy head!
                }
            } else {
                // Wobbles & jogs back to the crowd!
                float t = (spPhase - 0.86f) / 0.14f;
                tx = (posX - 0.88f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.06f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.07f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 0.88f * s), homeZ - (posZ + 0.06f * s));
                p.hipRoll = 0.14f * (float) Math.sin(t * 7.5f);
                applySprintPose(p, runCyc);
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_CHESTBUMP) {
            if (spPhase < 0.28f) {
                // Charges in full-speed from left & LEAPS chest-first right at hero!
                float t = spPhase / 0.28f;
                tx = homeX * (1f - t) + (posX - 0.34f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.06f * s) * t;
                float jump = (t > 0.55f) ? (float) Math.sin((t - 0.55f) / 0.45f * Math.PI * 0.65f) : 0f;
                ty = posY + ((t > 0.55f) ? (0.40f * jump) : (0.08f * Math.abs(runCyc))) * s;
                yaw = (t > 0.45f) ? 1.45f : (float) Math.atan2((posX - 0.34f * s) - homeX, (posZ + 0.06f * s) - homeZ);
                if (t > 0.55f) {
                    p.chestPitch = -0.32f * jump;
                    p.lShRoll = -1.28f; p.rShRoll = 1.28f;
                    p.lShPitch = 0.42f * jump; p.rShPitch = 0.42f * jump;
                    p.lKneeBend = 0.55f * jump; p.rKneeBend = 0.55f * jump;
                } else {
                    applySprintPose(p, runCyc);
                }
            } else if (spPhase < 0.66f) {
                // BOING!! Rockets comically backwards doing a full 360° mid-air tumble-flip before landing!
                float t = (spPhase - 0.28f) / 0.38f;
                float bArc = (float) Math.sin(t * Math.PI);
                tx = posX + (-0.34f - t * 1.04f) * s;
                tz = posZ + 0.06f * s;
                ty = posY + 0.62f * bArc * s;
                yaw = 1.45f;
                p.hipPitch = -t * 6.283f; // Hilarious full backward somersault recoil!
                p.lShRoll = -1.32f; p.rShRoll = 1.32f;
                p.lKneeBend = 1.05f * bArc; p.rKneeBend = 1.05f * bArc;
            } else if (spPhase < 0.82f) {
                // Pops straight up throwing hyped double fist-pumps!!
                float ft = (spPhase - 0.66f) / 0.16f;
                float pump = (float) Math.abs(Math.sin(ft * Math.PI * 2.0f));
                tx = posX - 1.38f * s; tz = posZ + 0.06f * s;
                ty = posY + 0.16f * pump * s;
                yaw = 0.95f;
                p.lShRoll = -0.72f; p.rShRoll = 0.72f;
                p.lShPitch = -1.85f - 0.55f * pump; p.rShPitch = -1.85f - 0.55f * pump;
                p.lElbFlex = 0.62f * (1f - pump) + 0.18f; p.rElbFlex = 0.62f * (1f - pump) + 0.18f;
            } else {
                float t = (spPhase - 0.82f) / 0.18f;
                tx = (posX - 1.38f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.06f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 1.38f * s), homeZ - (posZ + 0.06f * s));
                applySprintPose(p, runCyc);
            }
        } else if (spId == DanceChoreography.SPECIAL_CORGI_BELLYRUB) {
            // Real modeled crowd fan sprints onstage, drops to a happy crouch right beside belly-up Corgi, and vigorously RUBS HIS BELLY with both hands!
            if (spPhase < 0.14f) return;
            float standScale = s;
            if (spPhase < 0.30f) {
                float t = (spPhase - 0.14f) / 0.16f;
                tx = homeX * (1f - t) + (posX - 0.54f * standScale) * t;
                tz = homeZ * (1f - t) + (posZ + 0.18f * standScale) * t;
                ty = posY + 0.07f * Math.abs(runCyc) * standScale;
                yaw = (float) Math.atan2((posX - 0.54f * standScale) - homeX, (posZ + 0.18f * standScale) - homeZ);
                applySprintPose(p, runCyc);
            } else if (spPhase < 0.78f) {
                float rt = (spPhase - 0.30f) / 0.48f;
                float rub = (float) Math.sin(rt * Math.PI * 10.0);
                tx = posX - 0.54f * standScale;
                tz = posZ + 0.16f * standScale;
                ty = posY;
                yaw = 1.65f; // Facing right toward Corgi's fluffy belly!
                // Deep happy crouch leaning gently over Corgi, both hands rapidly scrubbing his belly!
                p.hipY = -0.36f;
                p.chestPitch = 0.72f;
                p.headPitch = 0.42f;
                p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                p.lHipPitch = 1.18f; p.rHipPitch = 1.18f;
                p.lKneeBend = 1.72f; p.rKneeBend = 1.72f;
                p.lShRoll = -0.18f + 0.22f * rub; p.rShRoll = 0.18f + 0.22f * rub;
                p.lShPitch = -0.82f + 0.22f * rub; p.rShPitch = -0.82f - 0.22f * rub;
                p.lElbFlex = 0.65f + 0.25f * rub; p.rElbFlex = 0.65f - 0.25f * rub;
            } else {
                float t = (spPhase - 0.78f) / 0.22f;
                tx = (posX - 0.54f * standScale) * (1f - t) + homeX * t;
                tz = (posZ + 0.16f * standScale) * (1f - t) + homeZ * t;
                ty = posY + 0.07f * Math.abs(runCyc) * standScale;
                yaw = (float) Math.atan2(homeX - (posX - 0.54f * standScale), homeZ - (posZ + 0.16f * standScale));
                applySprintPose(p, runCyc);
            }
            cScale = standScale * 0.90f;
        } else if (spId == DanceChoreography.SPECIAL_GINGY_BITE) {
            // Real modeled crowd fan sprints onstage straight up to Gingy, leans down to CHOMP a bite out of his cookie shoulder (0.38..0.52), then sprints away laughing!
            if (spPhase < 0.10f) return;
            if (spPhase < 0.36f) {
                float t = (spPhase - 0.10f) / 0.26f;
                tx = homeX * (1f - t) + (posX - 0.44f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.16f * s) * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX - 0.44f * s) - homeX, (posZ + 0.16f * s) - homeZ);
                applySprintPose(p, runCyc);
            } else if (spPhase < 0.54f) {
                float bt = (spPhase - 0.36f) / 0.18f;
                float chomp = (float) Math.sin(bt * Math.PI);
                tx = posX - (0.44f - 0.18f * chomp) * s;
                tz = posZ + (0.16f - 0.06f * chomp) * s;
                ty = posY;
                yaw = 1.72f; // Leaning right in toward Gingy's cookie shoulder!
                p.hipY = -0.22f * chomp;
                p.chestPitch = 0.62f * chomp;
                p.headPitch = 0.48f * chomp;
                p.lHipPitch = 0.52f * chomp; p.rHipPitch = 0.52f * chomp;
                p.lKneeBend = 0.92f * chomp; p.rKneeBend = 0.92f * chomp;
                // Both hands grabbing Gingy's cookie sides for the comic chomp!
                p.lShRoll = -0.20f; p.rShRoll = 0.20f;
                p.lShPitch = -1.25f * chomp; p.rShPitch = -1.25f * chomp;
                p.lElbFlex = 0.72f; p.rElbFlex = 0.72f;
            } else {
                // Cheeky getaway sprint back to the crowd!
                float t = (spPhase - 0.54f) / 0.46f;
                tx = (posX - 0.44f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.16f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.09f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 0.44f * s), homeZ - (posZ + 0.16f * s));
                applySprintPose(p, runCyc * 1.25f);
            }
        } else if (spId == DanceChoreography.SPECIAL_SNOWMAN_CARROT) {
            // Real modeled crowd fan sprints onstage holding a GIANT leafy orange carrot clearly visible to the camera,
            // stops cleanly to Snowman's left (3/4 open to camera), sticks the fresh carrot onto Snowman's face at 0.72, then sprints back!
            if (spPhase < 0.40f) return;
            if (spPhase < 0.64f) {
                float t = (spPhase - 0.40f) / 0.24f;
                tx = homeX * (1f - t) + (posX - 0.62f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.02f * s) * t;
                ty = posY + 0.07f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX - 0.62f * s) - homeX, (posZ + 0.02f * s) - homeZ);
                applySprintPose(p, runCyc);
                // Hold the giant leafy carrot proudly out in front while running!
                p.rShPitch = -1.75f; p.rShRoll = 0.28f; p.rElbFlex = 0.35f;
            } else if (spPhase < 0.80f) {
                float jt = (spPhase - 0.64f) / 0.16f;
                float lunge = (float) Math.sin(jt * Math.PI);
                tx = posX - (0.62f - 0.16f * lunge) * s;
                tz = posZ + 0.04f * s;
                ty = posY + 0.06f * lunge * s;
                yaw = 1.32f; // 3/4 open toward camera & Snowman so fan's body NEVER hides the carrot!
                p.chestPitch = 0.16f * lunge;
                p.rShPitch = -1.88f; p.rShRoll = 0.24f; p.rElbFlex = 0.18f;
                p.lShPitch = -0.65f; p.lShRoll = -0.55f; p.lElbFlex = 0.85f;
            } else {
                float t = (spPhase - 0.80f) / 0.20f;
                tx = (posX - 0.62f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.04f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.07f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 0.62f * s), homeZ - (posZ + 0.04f * s));
                applySprintPose(p, runCyc);
            }
        } else if (spId == DanceChoreography.SPECIAL_TIMOTHY_SPRAY) {
            // Real modeled crowd fan sprints onstage holding a GIANT 3D Aerosol Bug-Spray Can, aims straight at Timothy & blasts a billowing toxic-green mist cloud (0.26..0.68), then runs back!
            if (spPhase < 0.08f) return;
            if (spPhase < 0.26f) {
                float t = (spPhase - 0.08f) / 0.18f;
                tx = homeX * (1f - t) + (posX - 0.72f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.08f * s) * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX - 0.72f * s) - homeX, (posZ + 0.08f * s) - homeZ);
                applySprintPose(p, runCyc);
                p.rShPitch = -1.65f; p.rShRoll = 0.25f; p.rElbFlex = 0.35f;
            } else if (spPhase < 0.70f) {
                float stT = (spPhase - 0.26f) / 0.44f;
                float sweep = (float) Math.sin(stT * Math.PI * 6.0);
                tx = posX - 0.72f * s;
                tz = posZ + 0.08f * s;
                ty = posY;
                yaw = 1.48f; // Aiming straight across stage right at Timothy!
                p.chestPitch = 0.18f;
                p.lHipRoll = -0.22f; p.rHipRoll = 0.22f;
                p.lKneeBend = 0.32f; p.rKneeBend = 0.32f;
                // Right arm outstretched holding & sweeping the giant aerosol bug spray can!
                p.rShPitch = -1.58f + 0.16f * sweep;
                p.rShRoll = 0.16f + 0.22f * sweep;
                p.rElbFlex = 0.22f;
                // Left hand plugging nose/shielding from fumes!
                p.lShPitch = -1.45f; p.lShRoll = -0.25f; p.lElbFlex = 1.65f;
            } else {
                float t = Math.min(1f, (spPhase - 0.70f) / 0.30f);
                tx = (posX - 0.72f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.08f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 0.72f * s), homeZ - (posZ + 0.08f * s));
                applySprintPose(p, runCyc);
            }
        } else if (spId == DanceChoreography.SPECIAL_ASTRO_ZEROG) {
            // Real modeled crowd fan sprints onstage right beside Astronaut -> Astronaut activates LOW-GRAVITY -> fan floats high in hilarious slow-mo Zero-G tumble & mid-air paddles -> softly bounces down & jogs back!
            if (spPhase < 0.06f) return;
            if (spPhase < 0.22f) {
                float t = (spPhase - 0.06f) / 0.16f;
                tx = homeX * (1f - t) + (posX - 0.76f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.06f * s) * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2((posX - 0.76f * s) - homeX, (posZ + 0.06f * s) - homeZ);
                applySprintPose(p, runCyc);
            } else if (spPhase < 0.84f) {
                float f = (spPhase - 0.22f) / 0.62f;
                float lift = (float) Math.sin(f * Math.PI);
                float paddle = (float) Math.sin(f * Math.PI * 6.0);
                tx = posX - 0.76f * s + 0.16f * (float) Math.sin(f * Math.PI * 2.0) * s;
                tz = posZ + 0.06f * s + 0.10f * (float) Math.cos(f * Math.PI * 2.0) * s;
                ty = posY + (0.62f * lift + 0.07f * paddle) * s;
                yaw = 0.55f + 0.45f * (float) Math.sin(f * Math.PI * 2.0);
                // Hilarious slow-motion Zero-G tumble (tilting sideways & upside-down in mid-air!)
                p.hipRoll = (float) Math.sin(f * Math.PI) * 1.45f * (float) Math.sin(f * Math.PI * 1.5f);
                p.hipPitch = 0.48f * (float) Math.sin(f * Math.PI * 2.0);
                p.lHipPitch = 0.45f + 0.45f * paddle; p.rHipPitch = 0.45f - 0.45f * paddle;
                p.lKneeBend = 0.65f + 0.35f * paddle; p.rKneeBend = 0.65f - 0.35f * paddle;
                p.lShRoll = -1.25f; p.rShRoll = 1.25f;
                p.lShPitch = -1.75f + 0.42f * paddle; p.rShPitch = -1.75f - 0.42f * paddle;
                p.lElbFlex = 0.45f; p.rElbFlex = 0.45f;
            } else {
                float t = Math.min(1f, (spPhase - 0.84f) / 0.16f);
                tx = (posX - 0.76f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.06f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.09f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 0.76f * s), homeZ - (posZ + 0.06f * s));
                applySprintPose(p, runCyc);
            }
        } else {
            // SPECIAL_CROWD_DANCEOFF: Call-and-Response Battle! Challenge point -> Fan busts wild 360° solo & freeze -> Mind-blown reaction to Hero's counter-solo -> Synced groove -> Aligned Mid-Air High-Five!!
            float bnc = (float) Math.abs(Math.sin(beat * Math.PI * 2f));
            if (spPhase < 0.16f) {
                float t = spPhase / 0.16f;
                tx = homeX * (1f - t) + (posX - 0.78f * s) * t;
                tz = homeZ * (1f - t) + (posZ + 0.05f * s) * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (t > 0.72f) ? 0.68f : (float) Math.atan2((posX - 0.78f * s) - homeX, (posZ + 0.05f * s) - homeZ);
                if (t > 0.72f) { p.rShPitch = -1.55f; p.rElbFlex = 0.18f; p.lShRoll = -0.55f; }
                else applySprintPose(p, runCyc);
            } else if (spPhase < 0.38f) {
                // FAN'S SOLO FLEX! Wild spinning hop + funky low knee-drop freeze!
                float ft = (spPhase - 0.16f) / 0.22f;
                tx = posX - 0.78f * s; tz = posZ + 0.05f * s; yaw = 0.18f;
                if (ft < 0.62f) {
                    float sp = ft / 0.62f;
                    float air = (float) Math.sin(sp * Math.PI);
                    ty = posY + 0.36f * air * s;
                    p.spinY = sp * 6.283f;
                    p.lHipPitch = 1.05f * air; p.rKneeBend = 1.15f * air;
                    p.lShRoll = -1.25f; p.rShRoll = 1.25f;
                    p.lShPitch = -1.75f; p.rShPitch = -1.75f;
                } else {
                    float dt = (ft - 0.62f) / 0.38f;
                    p.hipY = -0.32f * Math.min(1f, dt * 2.5f);
                    p.hipRoll = 0.26f;
                    p.lHipRoll = -0.38f; p.rHipRoll = 0.38f;
                    p.lKneeBend = 1.35f; p.rKneeBend = 1.15f;
                    p.rShRoll = 1.15f; p.rShPitch = -2.10f; p.lShRoll = -0.95f;
                }
            } else if (spPhase < 0.62f) {
                // MIND-BLOWN REACTION watching Hero's counter-solo ("WHOA!!") + hyping the crowd!
                float rt = (spPhase - 0.38f) / 0.24f;
                float hop = (float) Math.abs(Math.sin(rt * Math.PI * 2.0f));
                tx = posX - 0.84f * s; tz = posZ + 0.05f * s; yaw = 0.72f;
                ty = posY + 0.16f * hop * s;
                p.chestPitch = -0.22f;
                p.lShRoll = -0.62f; p.rShRoll = 0.62f;
                p.lShPitch = -2.18f; p.rShPitch = -2.18f;
                p.lElbFlex = 1.45f * (1f - hop * 0.5f); p.rElbFlex = 1.45f * (1f - hop * 0.5f);
            } else if (spPhase < 0.76f) {
                // SYNCED DUO GROOVE side-by-side!
                float gt = (spPhase - 0.62f) / 0.14f;
                float sway = (float) Math.sin(gt * Math.PI * 2.0f);
                tx = posX + (-0.84f + 0.30f * gt + 0.10f * sway) * s;
                tz = posZ + 0.05f * s; yaw = 0.25f;
                ty = posY + 0.10f * bnc * s;
                p.hipRoll = -0.28f * sway;
                p.lShRoll = -0.92f; p.rShRoll = 0.92f;
                p.lShPitch = -1.45f + 0.55f * sway; p.rShPitch = -1.45f - 0.55f * sway;
                p.lElbFlex = 0.55f; p.rElbFlex = 0.55f;
            } else if (spPhase < 0.90f) {
                // TRUE ALIGNED JUMPING HIGH-FIVE WITH HERO!!
                float ht = (spPhase - 0.76f) / 0.14f;
                float jmp = (float) Math.sin(ht * Math.PI);
                tx = posX - 0.54f * s; tz = posZ + 0.05f * s;
                ty = posY + 0.38f * jmp * s;
                yaw = 0.78f; // Facing right toward hero!
                p.lKneeBend = 0.52f * jmp; p.rKneeBend = 0.52f * jmp;
                p.rShRoll = 0.68f * jmp; p.rShPitch = -2.42f * jmp; p.rElbFlex = 0.18f;
                p.lShRoll = -0.72f * jmp; p.lShPitch = -1.65f * jmp; p.lElbFlex = 0.35f;
            } else {
                float t = (spPhase - 0.90f) / 0.10f;
                tx = (posX - 0.54f * s) * (1f - t) + homeX * t;
                tz = (posZ + 0.05f * s) * (1f - t) + homeZ * t;
                ty = posY + 0.08f * Math.abs(runCyc) * s;
                yaw = (float) Math.atan2(homeX - (posX - 0.54f * s), homeZ - (posZ + 0.05f * s));
                applySprintPose(p, runCyc);
            }
        }

        // Smooth temporal damping on the Crowd Actor's pose, position & facing yaw so phase transitions NEVER snap or jitter!
        boolean newSpecial = (!crowdSmoothInit || spId != crowdSmoothSpId || spPhase < crowdSmoothLastPhase - 0.12f);
        crowdSmoothSpId = spId;
        crowdSmoothLastPhase = spPhase;
        if (newSpecial) {
            CROWD_POSE_CUR.copyFrom(p);
            crowdCurTx = tx; crowdCurTy = ty; crowdCurTz = tz; crowdCurYaw = yaw;
            crowdSmoothInit = true;
        } else {
            float dtSmooth = 0.022f; // Smooth ~60fps exponential follow-through
            // Wrap hipPitch across 2*PI so 360° flips land cleanly without backward unwind!
            while (p.hipPitch - CROWD_POSE_CUR.hipPitch > (float) Math.PI) CROWD_POSE_CUR.hipPitch += (float) (Math.PI * 2.0);
            while (p.hipPitch - CROWD_POSE_CUR.hipPitch < -(float) Math.PI) CROWD_POSE_CUR.hipPitch -= (float) (Math.PI * 2.0);
            CROWD_POSE_CUR.smoothToward(p, dtSmooth);
            float kPos = 1f - (float) Math.exp(-dtSmooth * 18.0f);
            float kYaw = 1f - (float) Math.exp(-dtSmooth * 14.0f);
            crowdCurTx += (tx - crowdCurTx) * kPos;
            crowdCurTy += (ty - crowdCurTy) * kPos;
            crowdCurTz += (tz - crowdCurTz) * kPos;
            float dYaw = yaw - crowdCurYaw;
            while (dYaw > (float) Math.PI) dYaw -= (float) (Math.PI * 2.0);
            while (dYaw < -(float) Math.PI) dYaw += (float) (Math.PI * 2.0);
            crowdCurYaw += dYaw * kYaw;
        }

        emitSkinnedCharacterWithPose(eng, cSlot, cm, CROWD_POSE_CUR, crowdCurTx, crowdCurTy, crowdCurTz, crowdCurYaw, cScale, beat);
    }

    private static void applySprintPose(DanceChoreography.Pose p, float runCyc) {
        p.chestPitch = 0.28f;
        p.lHipPitch = 0.78f * runCyc + 0.18f;
        p.rHipPitch = -0.78f * runCyc + 0.18f;
        p.lKneeBend = Math.max(0.15f, -0.85f * runCyc + 0.65f);
        p.rKneeBend = Math.max(0.15f,  0.85f * runCyc + 0.65f);
        p.lShPitch = -0.85f * runCyc - 0.35f;
        p.rShPitch =  0.85f * runCyc - 0.35f;
        p.lElbFlex = 1.35f; p.rElbFlex = 1.35f;
    }

    /** Skins & emits a real LOD CharacterModel using a custom Pose directly into ToonEngine3D! */
    private static void emitSkinnedCharacterWithPose(ToonEngine3D eng, int slot, CharacterModel cm,
                                                     DanceChoreography.Pose pose,
                                                     float posX, float posY, float posZ, float yawRad,
                                                     float scale, float beat) {
        eng.setActiveSlot(slot);
        SkinnedMesh mesh = getMeshFor(cm, true);
        emitFloorShadow(eng, posX, 0.012f, posZ, 0.26f * scale);

        float[] rootM = tmpM;
        setIdentity(rootM);
        translate(rootM, posX + pose.hipX * scale, posY + (pose.hipY + 0.015f) * scale, posZ + pose.hipZ * scale);
        scaleM(rootM, scale, scale, scale);
        rotateY(rootM, yawRad + pose.spinY);

        copyM(worldMat[B_PELVIS], rootM);
        translate(worldMat[B_PELVIS], 0f, mesh.hipBaseY, 0f);
        rotateZ(worldMat[B_PELVIS], pose.hipRoll);
        rotateX(worldMat[B_PELVIS], pose.hipPitch);

        copyM(worldMat[B_SPINE], worldMat[B_PELVIS]);
        translate(worldMat[B_SPINE], 0f, 0.052f, 0f);
        rotateX(worldMat[B_SPINE], pose.chestPitch * 0.45f);
        rotateZ(worldMat[B_SPINE], pose.chestRoll * 0.45f);

        copyM(worldMat[B_CHEST], worldMat[B_SPINE]);
        translate(worldMat[B_CHEST], 0f, mesh.chestYOff, 0f);
        rotateX(worldMat[B_CHEST], pose.chestPitch * 0.55f);
        rotateZ(worldMat[B_CHEST], pose.chestRoll * 0.55f);

        copyM(worldMat[B_NECK], worldMat[B_CHEST]);
        translate(worldMat[B_NECK], 0f, mesh.neckYRel - mesh.chestYOff, 0f);
        rotateX(worldMat[B_NECK], pose.headPitch * 0.35f);

        copyM(worldMat[B_HEAD], worldMat[B_NECK]);
        translate(worldMat[B_HEAD], 0f, mesh.neckLen, 0.004f);
        rotateX(worldMat[B_HEAD], pose.headPitch * 0.65f);
        rotateZ(worldMat[B_HEAD], pose.headRoll * 0.65f);

        copyM(worldMat[B_HAIR_L], worldMat[B_HEAD]); translate(worldMat[B_HAIR_L], -0.095f, 0.085f, 0f);
        copyM(worldMat[B_HAIR_R], worldMat[B_HEAD]); translate(worldMat[B_HAIR_R],  0.095f, 0.085f, 0f);
        copyM(worldMat[B_HAIR_B], worldMat[B_HEAD]); translate(worldMat[B_HAIR_B],  0f, 0.075f, -0.075f);
        copyM(worldMat[B_TAIL], worldMat[B_PELVIS]); translate(worldMat[B_TAIL], 0f, -0.04f, -0.14f);
        copyM(worldMat[B_WINGS], worldMat[B_CHEST]); translate(worldMat[B_WINGS], 0f, 0.14f, -0.12f);

        copyM(worldMat[B_L_THIGH], worldMat[B_PELVIS]); translate(worldMat[B_L_THIGH], -mesh.hipSpan, -mesh.hipJointDrop, 0f);
        rotateZ(worldMat[B_L_THIGH], pose.lHipRoll); rotateX(worldMat[B_L_THIGH], -pose.lHipPitch);
        copyM(worldMat[B_L_SHIN], worldMat[B_L_THIGH]); translate(worldMat[B_L_SHIN], 0f, -mesh.thighLen, 0f);
        rotateX(worldMat[B_L_SHIN], pose.lKneeBend);
        copyM(worldMat[B_L_FOOT], worldMat[B_L_SHIN]); translate(worldMat[B_L_FOOT], 0f, -mesh.calfLen, 0f);
        rotateX(worldMat[B_L_FOOT], (pose.lHipPitch - pose.lKneeBend) * 0.85f);

        copyM(worldMat[B_R_THIGH], worldMat[B_PELVIS]); translate(worldMat[B_R_THIGH], mesh.hipSpan, -mesh.hipJointDrop, 0f);
        rotateZ(worldMat[B_R_THIGH], pose.rHipRoll); rotateX(worldMat[B_R_THIGH], -pose.rHipPitch);
        copyM(worldMat[B_R_SHIN], worldMat[B_R_THIGH]); translate(worldMat[B_R_SHIN], 0f, -mesh.thighLen, 0f);
        rotateX(worldMat[B_R_SHIN], pose.rKneeBend);
        copyM(worldMat[B_R_FOOT], worldMat[B_R_SHIN]); translate(worldMat[B_R_FOOT], 0f, -mesh.calfLen, 0f);
        rotateX(worldMat[B_R_FOOT], (pose.rHipPitch - pose.rKneeBend) * 0.85f);

        copyM(worldMat[B_L_UARM], worldMat[B_CHEST]); translate(worldMat[B_L_UARM], -mesh.shX, mesh.shYRel - mesh.chestYOff, 0f);
        rotateZ(worldMat[B_L_UARM], pose.lShRoll); rotateX(worldMat[B_L_UARM], pose.lShPitch);
        copyM(worldMat[B_L_FARM], worldMat[B_L_UARM]); translate(worldMat[B_L_FARM], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_L_FARM], -Math.max(0f, Math.min(2.35f, pose.lElbFlex)));
        copyM(worldMat[B_L_HAND], worldMat[B_L_FARM]); translate(worldMat[B_L_HAND], 0f, -mesh.farmLen, 0f);

        copyM(worldMat[B_R_UARM], worldMat[B_CHEST]); translate(worldMat[B_R_UARM], mesh.shX, mesh.shYRel - mesh.chestYOff, 0f);
        rotateZ(worldMat[B_R_UARM], pose.rShRoll); rotateX(worldMat[B_R_UARM], pose.rShPitch);
        copyM(worldMat[B_R_FARM], worldMat[B_R_UARM]); translate(worldMat[B_R_FARM], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_R_FARM], -Math.max(0f, Math.min(2.35f, pose.rElbFlex)));
        copyM(worldMat[B_R_HAND], worldMat[B_R_FARM]); translate(worldMat[B_R_HAND], 0f, -mesh.farmLen, 0f);

        float cShX2 = mesh.shX - 0.012f;
        float cShY2 = (mesh.shYRel - 0.155f) - mesh.chestYOff;
        copyM(worldMat[B_L_UARM2], worldMat[B_CHEST]); translate(worldMat[B_L_UARM2], -cShX2, cShY2, 0.022f);
        rotateZ(worldMat[B_L_UARM2], Math.max(-0.98f, Math.min(-0.22f, pose.lShRoll * 0.45f - 0.32f)));
        rotateX(worldMat[B_L_UARM2], Math.max(-0.78f, Math.min(0.58f, pose.lShPitch * 0.38f + 0.12f)));
        copyM(worldMat[B_L_FARM2], worldMat[B_L_UARM2]); translate(worldMat[B_L_FARM2], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_L_FARM2], -Math.max(0.42f, Math.min(1.75f, pose.lElbFlex * 0.68f + 0.28f)));
        copyM(worldMat[B_L_HAND2], worldMat[B_L_FARM2]); translate(worldMat[B_L_HAND2], 0f, -mesh.farmLen, 0f);

        copyM(worldMat[B_R_UARM2], worldMat[B_CHEST]); translate(worldMat[B_R_UARM2], cShX2, cShY2, 0.022f);
        rotateZ(worldMat[B_R_UARM2], Math.max(0.22f, Math.min(0.98f, pose.rShRoll * 0.45f + 0.32f)));
        rotateX(worldMat[B_R_UARM2], Math.max(-0.78f, Math.min(0.58f, pose.rShPitch * 0.38f + 0.12f)));
        copyM(worldMat[B_R_FARM2], worldMat[B_R_UARM2]); translate(worldMat[B_R_FARM2], 0f, -mesh.uarmLen, 0f);
        rotateX(worldMat[B_R_FARM2], -Math.max(0.42f, Math.min(1.75f, pose.rElbFlex * 0.68f + 0.28f)));
        copyM(worldMat[B_R_HAND2], worldMat[B_R_FARM2]); translate(worldMat[B_R_HAND2], 0f, -mesh.farmLen, 0f);

        for (int b = 0; b < worldMat.length; b++) {
            float[] wm = worldMat[b], sm = skinMat[b];
            float rx = mesh.restPos[b][0], ry = mesh.restPos[b][1], rz = mesh.restPos[b][2];
            sm[0] = wm[0]; sm[1] = wm[1]; sm[2]  = wm[2];  sm[3]  = wm[3]  - (wm[0]*rx + wm[1]*ry + wm[2]*rz);
            sm[4] = wm[4]; sm[5] = wm[5]; sm[6]  = wm[6];  sm[7]  = wm[7]  - (wm[4]*rx + wm[5]*ry + wm[6]*rz);
            sm[8] = wm[8]; sm[9] = wm[9]; sm[10] = wm[10]; sm[11] = wm[11] - (wm[8]*rx + wm[9]*ry + wm[10]*rz);
            sm[12] = 0f; sm[13] = 0f; sm[14] = 0f; sm[15] = 1f;
        }
        int vc = mesh.vCount;
        for (int i = 0; i < vc; i++) {
            float vx = mesh.px[i], vy = mesh.py[i], vz = mesh.pz[i];
            float vnx = mesh.nx[i], vny = mesh.ny[i], vnz = mesh.nz[i];
            float[] m0 = skinMat[mesh.b0[i] & 0xFF];
            float wt0 = mesh.w0[i], wt1 = mesh.w1[i];
            float x = (m0[0]*vx + m0[1]*vy + m0[2]*vz + m0[3]) * wt0;
            float y = (m0[4]*vx + m0[5]*vy + m0[6]*vz + m0[7]) * wt0;
            float z = (m0[8]*vx + m0[9]*vy + m0[10]*vz + m0[11]) * wt0;
            float nx = (m0[0]*vnx + m0[1]*vny + m0[2]*vnz) * wt0;
            float ny = (m0[4]*vnx + m0[5]*vny + m0[6]*vnz) * wt0;
            float nz = (m0[8]*vnx + m0[9]*vny + m0[10]*vnz) * wt0;
            if (wt1 > 0.001f) {
                float[] m1 = skinMat[mesh.b1[i] & 0xFF];
                x += (m1[0]*vx + m1[1]*vy + m1[2]*vz + m1[3]) * wt1;
                y += (m1[4]*vx + m1[5]*vy + m1[6]*vz + m1[7]) * wt1;
                z += (m1[8]*vx + m1[9]*vy + m1[10]*vz + m1[11]) * wt1;
                nx += (m1[0]*vnx + m1[1]*vny + m1[2]*vnz) * wt1;
                ny += (m1[4]*vnx + m1[5]*vny + m1[6]*vnz) * wt1;
                nz += (m1[8]*vnx + m1[9]*vny + m1[10]*vnz) * wt1;
            }
            mesh.spx[i] = x; mesh.spy[i] = y; mesh.spz[i] = z;
            float nLen = (float) Math.sqrt(nx*nx + ny*ny + nz*nz);
            if (nLen > 1e-6f) { mesh.snx[i] = nx/nLen; mesh.sny[i] = ny/nLen; mesh.snz[i] = nz/nLen; }
            else { mesh.snx[i] = 0f; mesh.sny[i] = 1f; mesh.snz[i] = 0f; }
        }
        int ic = mesh.iCount;
        for (int i = 0; i < ic; i += 3) {
            int a = mesh.idx[i], b = mesh.idx[i + 1], c = mesh.idx[i + 2];
            eng.addTri(
                    mesh.spx[a], mesh.spy[a], mesh.spz[a], mesh.snx[a], mesh.sny[a], mesh.snz[a], mesh.u[a], mesh.v[a],
                    mesh.spx[b], mesh.spy[b], mesh.spz[b], mesh.snx[b], mesh.sny[b], mesh.snz[b], mesh.u[b], mesh.v[b],
                    mesh.spx[c], mesh.spy[c], mesh.spz[c], mesh.snx[c], mesh.sny[c], mesh.snz[c], mesh.u[c], mesh.v[c],
                    mesh.outScale[a], mesh.spec[a]);
        }
    }

    /** Emits ALL 5 Universal Character-Appropriate 3D Crowd Interaction Vignettes using REAL Modeled Crowd Dancers! */
    private static void emitCrowdInteraction3D(ToonEngine3D eng, int spId, float posX, float posY, float posZ,
                                               float[] lFoot, float[] rFoot, float[] lHand, float[] rHand,
                                               float beat, float spPhase, float scale) {
        float s = scale;
        // CRITICAL: Snapshot ALL hero bone coordinates BEFORE emitRealCrowdActorForSpecial overwrites worldMat!
        float lfx = lFoot[3], lfy = lFoot[7], lfz = lFoot[11];
        float rfx = rFoot[3], rfy = rFoot[7], rfz = rFoot[11];
        float lhx = lHand[3], lhy = lHand[7], lhz = lHand[11];
        float rhx = rHand[3], rhy = rHand[7], rhz = rHand[11];

        // 1. Emit the REAL 22-bone skinned modeled Crowd Dancer running onstage from the club crowd!
        emitRealCrowdActorForSpecial(eng, spId, posX, posY, posZ, beat, spPhase, scale);

        // 2. Emit upgraded 3D props, shockwaves, beams & comic impact VFX alongside the real crowd dancer!
        if (spId == DanceChoreography.SPECIAL_CROWD_SPINKICK) {
            // Glowing golden-orange crescent kick-arc trails + comic impact rings on BOTH flying spin-kicks!
            if (spPhase >= 0.18f && spPhase <= 0.34f) {
                float kt = (spPhase - 0.18f) / 0.16f;
                emitFloorShockRing(eng, posX - 0.15f * s, posY + 0.98f * s, posZ + 0.24f * s, (0.14f + kt * 0.56f) * s, 0.045f * s, true, 1.00f, 0.72f, 0.16f, (1f - kt * 0.75f) * 0.90f);
                for (int k = 0; k < 7; k++) {
                    float a = k * 0.897f + beat * 4.5f;
                    emitStar4(eng, posX - 0.10f * s + (float) Math.cos(a) * (0.20f + kt * 0.36f) * s, posY + (0.98f + (float) Math.sin(a) * (0.20f + kt * 0.32f)) * s,
                            posZ + 0.26f * s, 0.095f * s, 1.00f, 0.86f, 0.18f, 0.96f);
                }
            }
            if (spPhase >= 0.30f && spPhase <= 0.44f) {
                // Floor impact dust ring as hero hits the mat!
                float dt = (spPhase - 0.30f) / 0.14f;
                emitFloorShockRing(eng, posX + 0.34f * s, posY + 0.04f * s, posZ, (0.22f + dt * 0.55f) * s, 0.06f * s, false, 0.92f, 0.94f, 1.00f, (1f - dt) * 0.65f);
            }
            if (spPhase >= 0.66f && spPhase <= 0.84f) {
                float kt = (spPhase - 0.66f) / 0.18f;
                emitFloorShockRing(eng, posX - 0.32f * s, posY + 1.06f * s, posZ + 0.26f * s, (0.16f + kt * 0.72f) * s, 0.055f * s, true, 0.15f, 0.94f, 1.00f, (1f - kt * 0.75f) * 0.94f);
                for (int k = 0; k < 8; k++) {
                    float a = k * 0.785f + beat * 5.2f;
                    emitStar4(eng, posX - 0.30f * s + (float) Math.cos(a) * (0.22f + kt * 0.45f) * s, posY + (1.06f + (float) Math.sin(a) * (0.22f + kt * 0.40f)) * s,
                            posZ + 0.28f * s, 0.105f * s, 1.00f, (k % 2 == 0) ? 0.90f : 0.34f, (k % 2 == 0) ? 0.20f : 0.92f, 0.96f);
                }
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_OLLIE) {
            // LOCKED DIRECTLY TO HERO'S SAVED FEET (NOT the crouching crowd fan!)
            float bx = (lfx + rfx) * 0.5f;
            float by = Math.min(lfy, rfy) - 0.048f * s;
            float bz = (lfz + rfz) * 0.5f;
            if (spPhase < 0.78f) {
                float bYaw, bPitch = 0f, bRoll = 0f;
                if (spPhase < 0.24f) {
                    bYaw = 0f; // Board aligned left-to-right along runway heading toward crouching fan!
                    by = Math.max(posY + 0.068f * s, by);
                } else if (spPhase < 0.66f) {
                    float jt = (spPhase - 0.24f) / 0.42f;
                    float spinT = Math.min(1f, Math.max(0f, (jt - 0.10f) / 0.78f));
                    float spinEase = spinT * spinT * (3f - 2f * spinT);
                    bYaw = spinEase * 6.283f;
                    // Smooth natural nose-up ollie pop early, leveling cleanly in flight!
                    bPitch = (float) Math.sin(jt * Math.PI) * 0.30f * (1f - jt * 0.45f);
                    // Silky smoothstep 360° mid-air kickflip barrel-roll catching flat right under her boots!
                    float flipT = Math.min(1f, Math.max(0f, (jt - 0.16f) / 0.66f));
                    float flipEase = flipT * flipT * (3f - 2f * flipT);
                    bRoll = flipEase * 6.283f;
                } else {
                    bYaw = 0f;
                    by = Math.max(posY + 0.068f * s, by);
                }
                emitSkateboard3D(eng, bx, by, bz, bYaw, bPitch, bRoll, s * 1.12f);
            }
            // 1. Pop launch shockwave & sparks on the left takeoff spot!
            if (spPhase >= 0.22f && spPhase <= 0.36f) {
                float pt = (spPhase - 0.22f) / 0.14f;
                emitFloorShockRing(eng, posX - 0.86f * s, posY + 0.04f * s, posZ, (0.14f + pt * 0.54f) * s, 0.055f * s, false, 0.12f, 0.96f, 1.00f, (1f - pt) * 0.88f);
                for (int k = 0; k < 6; k++) {
                    float a = k * 1.047f + pt * 3.0f;
                    emitStar4(eng, posX - 0.86f * s + (float) Math.cos(a) * (0.14f + pt * 0.34f) * s, posY + (0.12f + pt * 0.36f) * s,
                            posZ + 0.12f * s, 0.075f * s, 1.00f, 0.88f, 0.22f, (1f - pt) * 0.95f);
                }
            }
            // 2. Glowing neon cyan/magenta speed-arc ribbon & sparkle trail sweeping behind the airborne skateboard!
            if (spPhase >= 0.26f && spPhase <= 0.68f) {
                float jt = (spPhase - 0.26f) / 0.42f;
                int trailSegs = 9;
                for (int i = 0; i < trailSegs; i++) {
                    float t0 = Math.max(0f, jt - (i + 1) * 0.045f);
                    float t1 = Math.max(0f, jt - i * 0.045f);
                    if (t1 <= 0.001f) continue;
                    float x0 = posX + (-0.88f + 1.72f * t0) * s;
                    float y0 = posY + (0.24f + 1.08f * (float) Math.sin(t0 * Math.PI)) * s;
                    float x1 = posX + (-0.88f + 1.72f * t1) * s;
                    float y1 = posY + (0.24f + 1.08f * (float) Math.sin(t1 * Math.PI)) * s;
                    float fade = (1f - i / (float) trailSegs);
                    float hw = (0.045f * fade + 0.012f) * s;
                    eng.addAuraQuad(x0, y0 - hw, posZ + 0.04f, x0, y0 + hw, posZ + 0.04f,
                            x1, y1 + hw, posZ + 0.04f, x1, y1 - hw, posZ + 0.04f,
                            (i % 2 == 0) ? 0.10f : 1.00f, (i % 2 == 0) ? 0.96f : 0.28f, (i % 2 == 0) ? 1.00f : 0.74f, 0.72f * fade);
                    if (i % 2 == 0) {
                        emitStar4(eng, x1, y1 + 0.06f * (i % 3 - 1) * s, posZ + 0.14f * s, 0.070f * fade * s,
                                1.00f, 0.94f, 0.30f, 0.92f * fade);
                    }
                }
            }
            // 3. Stomped landing shockwave ring on the right landing spot!
            if (spPhase >= 0.65f && spPhase <= 0.78f) {
                float lt = (spPhase - 0.65f) / 0.13f;
                emitFloorShockRing(eng, posX + 0.80f * s, posY + 0.04f * s, posZ, (0.16f + lt * 0.62f) * s, 0.06f * s, false, 1.00f, 0.82f, 0.18f, (1f - lt) * 0.90f);
            }
            // 4. Golden High-Five starburst right between skater's & fan's slapping palms!
            if (spPhase >= 0.77f && spPhase <= 0.90f) {
                float ht = (spPhase - 0.77f) / 0.13f;
                float hx = posX + 0.20f * s, hy = posY + 1.62f * s;
                emitFloorShockRing(eng, hx, hy, posZ + 0.22f * s, (0.10f + ht * 0.44f) * s, 0.04f * s, true, 1.00f, 0.88f, 0.20f, (1f - ht) * 0.92f);
                for (int k = 0; k < 6; k++) {
                    float a = k * 1.047f + beat * 4f;
                    emitStar4(eng, hx + (float) Math.cos(a) * (0.12f + ht * 0.28f) * s, hy + (float) Math.sin(a) * (0.12f + ht * 0.28f) * s,
                            posZ + 0.24f * s, 0.088f * s, 1.00f, 0.92f, 0.26f, (1f - ht * 0.6f) * 0.96f);
                }
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_ZAP_FLOAT) {
            // 1. Glowing psychic energy orbs right on BOTH of hero's saved hands!
            if (spPhase >= 0.10f && spPhase <= 0.76f) {
                float pulse = 0.85f + 0.25f * (float) Math.abs(Math.sin(beat * Math.PI * 4.0));
                emitStar4(eng, lhx, lhy, lhz + 0.04f, 0.13f * pulse * s, 0.68f, 0.32f, 1.00f, 0.95f);
                emitStar4(eng, rhx, rhy, rhz + 0.04f, 0.13f * pulse * s, 0.22f, 0.94f, 1.00f, 0.95f);
            }
            // 2. Crackling telekinetic energy beams connecting hero's hands -> orbiting fan + expanding halo rings!
            if (spPhase >= 0.22f && spPhase <= 0.74f) {
                float t = (spPhase - 0.22f) / 0.52f;
                float lift = (float) Math.sin(Math.min(1f, t * 1.15f) * Math.PI * 0.5f);
                if (t > 0.85f) lift *= (1f - (t - 0.85f) / 0.15f * 0.25f);
                float fx = posX + (-0.96f + 0.34f * (float) Math.sin(t * Math.PI * 2.0f)) * s;
                float fy = posY + (0.96f * lift + 0.12f * (float) Math.sin(t * Math.PI * 2.0f) * lift + 0.68f) * s;
                float fz = posZ + (0.06f + 0.16f * (float) Math.cos(t * Math.PI * 2.0f)) * s;
                // Two crackling zigzag telekinetic tether beams from left & right hands to floating fan!
                for (int b = 0; b < 2; b++) {
                    float sx = (b == 0) ? lhx : rhx, sy = (b == 0) ? lhy : rhy, sz = (b == 0) ? lhz : rhz;
                    float px = sx, py = sy, pz = sz;
                    int segs = 6;
                    for (int k = 1; k <= segs; k++) {
                        float u = k / (float) segs;
                        float jit = (k < segs) ? 0.11f * (float) Math.sin(k * 9.3f + b * 4.7f + Math.floor(beat * 14f) * 3.1f) * s : 0f;
                        float nx = sx + (fx - sx) * u + jit * 0.6f;
                        float ny = sy + (fy - sy) * u + jit;
                        float nz = sz + (fz - sz) * u;
                        float w = 0.028f * s;
                        eng.addAuraQuad(px, py - w, pz, px, py + w, pz, nx, ny + w, nz, nx, ny - w, nz,
                                (b == 0) ? 0.68f : 0.20f, (b == 0) ? 0.30f : 0.92f, 1.00f, 0.88f);
                        px = nx; py = ny; pz = nz;
                    }
                }
                // 3 shimmering horizontal levitation halo rings around/under the orbiting fan!
                for (int r = 0; r < 3; r++) {
                    float rp = ((beat * 0.85f + r * 0.333f) % 1f);
                    emitFloorShockRing(eng, fx, fy - 0.55f * s + rp * 0.95f * s, fz, (0.36f + 0.18f * (float) Math.sin(rp * Math.PI)) * s, 0.032f * s,
                            false, (r % 2 == 0) ? 0.72f : 0.22f, (r % 2 == 0) ? 0.32f : 0.94f, 1.00f, (1f - Math.abs(rp - 0.5f) * 1.8f) * 0.86f);
                }
                for (int k = 0; k < 6; k++) {
                    float a = beat * 5.5f + k * 1.047f;
                    emitStar4(eng, fx + (float) Math.cos(a) * 0.44f * s, fy + (float) Math.sin(a) * 0.28f * s,
                            fz + 0.12f * s, 0.085f * s, (k % 2 == 0) ? 0.75f : 0.25f, (k % 2 == 0) ? 0.35f : 0.95f, 1.00f, 0.94f);
                }
            }
            // 3. Comic floor splat dust ring & circling dizzy yellow stars around fan's head after drop!
            if (spPhase >= 0.78f && spPhase <= 0.92f) {
                float dt = (spPhase - 0.78f) / 0.14f;
                emitFloorShockRing(eng, posX - 0.88f * s, posY + 0.04f * s, posZ + 0.06f * s, (0.18f + dt * 0.52f) * s, 0.055f * s, false, 0.92f, 0.94f, 1.00f, (1f - dt) * 0.72f);
                for (int k = 0; k < 4; k++) {
                    float a = beat * 8.0f + k * 1.57f;
                    emitStar4(eng, posX - 0.88f * s + (float) Math.cos(a) * 0.26f * s, posY + 1.12f * s + (float) Math.sin(a) * 0.08f * s,
                            posZ + 0.18f * s, 0.072f * s, 1.00f, 0.92f, 0.18f, 0.95f);
                }
            }
        } else if (spId == DanceChoreography.SPECIAL_CROWD_CHESTBUMP) {
            // HUGE Comic Chest-to-Chest Shockwave Ring + Golden Starburst Explosion!
            if (spPhase >= 0.26f && spPhase <= 0.48f) {
                float ct = (spPhase - 0.26f) / 0.22f;
                float cx = posX - 0.18f * s, cy = posY + 1.34f * s;
                emitFloorShockRing(eng, cx, cy, posZ + 0.24f * s, (0.12f + ct * 0.88f) * s, 0.065f * s, true, 1.00f, 0.88f, 0.18f, (1f - ct * 0.80f) * 0.95f);
                emitFloorShockRing(eng, cx, cy, posZ + 0.22f * s, (0.06f + ct * 0.58f) * s, 0.042f * s, true, 0.12f, 0.95f, 1.00f, (1f - ct * 0.80f) * 0.90f);
                for (int k = 0; k < 10; k++) {
                    float a = k * 0.628f + beat * 3.5f;
                    float rad = (0.16f + ct * 0.58f) * s;
                    emitStar4(eng, cx + (float) Math.cos(a) * rad, cy + (float) Math.sin(a) * rad,
                            posZ + 0.28f * s, (0.11f - ct * 0.04f) * s, 1.00f, (k % 2 == 0) ? 0.92f : 0.32f, (k % 2 == 0) ? 0.20f : 0.76f, (1f - ct * 0.65f) * 0.96f);
                }
            }
        } else {
            // SPECIAL_CROWD_DANCEOFF: Battle Floor Spotlights (Cyan under Fan solo -> Magenta under Hero solo) + Aligned High-Five Starburst!!
            if (spPhase >= 0.16f && spPhase <= 0.38f) {
                emitFloorShockRing(eng, posX - 0.78f * s, posY + 0.03f * s, posZ + 0.05f * s, 0.62f * s, 0.065f * s, false, 0.08f, 0.96f, 1.00f, 0.86f);
            } else if (spPhase >= 0.38f && spPhase <= 0.62f) {
                emitFloorShockRing(eng, posX + 0.08f * s, posY + 0.03f * s, posZ, 0.66f * s, 0.065f * s, false, 1.00f, 0.24f, 0.72f, 0.88f);
            }
            if (spPhase >= 0.77f && spPhase <= 0.90f) {
                float ht = (spPhase - 0.77f) / 0.13f;
                float hx = posX - 0.32f * s, hy = posY + 1.62f * s;
                emitFloorShockRing(eng, hx, hy, posZ + 0.22f * s, (0.10f + ht * 0.48f) * s, 0.045f * s, true, 1.00f, 0.34f, 0.78f, (1f - ht) * 0.94f);
                for (int k = 0; k < 8; k++) {
                    float a = k * 0.785f + beat * 4.0f;
                    emitStar4(eng, hx + (float) Math.cos(a) * (0.14f + ht * 0.34f) * s, hy + (float) Math.sin(a) * (0.14f + ht * 0.30f) * s,
                            posZ + 0.24f * s, 0.092f * s, (k % 2 == 0) ? 1.00f : 0.12f, (k % 2 == 0) ? 0.38f : 0.95f, (k % 2 == 0) ? 0.78f : 1.00f, (1f - ht * 0.6f) * 0.96f);
                }
            }
        }
    }

    /** Emits a crisp glowing 3D aura shockwave/spotlight ring (either vertical camera-facing or horizontal floor-hugging). */
    private static void emitFloorShockRing(ToonEngine3D eng, float cx, float cy, float cz,
                                           float radius, float width, boolean vertical,
                                           float r, float g, float b, float a) {
        if (a <= 0.01f) return;
        int segs = 20;
        float r0 = Math.max(0.01f, radius - width * 0.5f);
        float r1 = radius + width * 0.5f;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            if (vertical) {
                eng.addAuraQuad(
                        cx + c0 * r0, cy + s0 * r0, cz,
                        cx + c0 * r1, cy + s0 * r1, cz,
                        cx + c1 * r1, cy + s1 * r1, cz,
                        cx + c1 * r0, cy + s1 * r0, cz, r, g, b, a);
            } else {
                eng.addAuraQuad(
                        cx + c0 * r0, cy, cz + s0 * r0,
                        cx + c0 * r1, cy, cz + s0 * r1,
                        cx + c1 * r1, cy, cz + s1 * r1,
                        cx + c1 * r0, cy, cz + s1 * r0, r, g, b, a);
            }
        }
    }

    /** Emits Hotdog Man's Exclusive Special: Giant Unmistakable 3D Red Ketchup & Yellow Mustard Squeeze Bottles Overhead Dousing Himself!! */
    private static void emitHotdogSquirt3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                           float[] headM, float[] lHand, float[] rHand,
                                           float beat, float spPhase, float scale) {
        float s = scale;
        boolean squirting = (spPhase >= 0.16f && spPhase <= 0.86f);
        // Bottle center positions right in Left Hand (Ketchup) & Right Hand (Mustard), elevated cleanly over the tall hot dog!
        float pump = squirting ? (float) Math.sin((spPhase - 0.16f) * 44f) : 0f;
        float lx = lHand[3], ly = lHand[7], lz = lHand[11];
        float rx = rHand[3], ry = rHand[7], rz = rHand[11];
        if (squirting) {
            // Position BOTH giant bottles clearly inside the viewport flanking his hot dog dome, tilted inward upside-down aiming straight at him!
            lx = posX - 0.44f * s;
            rx = posX + 0.44f * s;
            ly = posY + 1.88f * s + 0.045f * pump * s;
            ry = posY + 1.88f * s - 0.045f * pump * s;
            lz = posZ + 0.22f * s;
            rz = posZ + 0.22f * s;
        }
        // Aim axis: pointing UP during reveal/victory, pointing DOWN-INWARD at 45 deg straight onto Hotdog Man during condiment shower!
        float kDx = squirting ? 0.62f : -0.10f, kDy = squirting ? -0.78f : 0.99f, kDz = squirting ? -0.06f : 0.10f;
        float mDx = squirting ? -0.62f : 0.10f, mDy = squirting ? -0.78f : 0.99f, mDz = squirting ? -0.06f : 0.10f;
        // 1. Giant Unmistakable 3D RED KETCHUP Squeeze Bottle (Left Hand)
        float[] kTip = emitCondimentBottle3D(eng, lx, ly, lz, kDx, kDy, kDz, s, true);
        // 2. Giant Unmistakable 3D YELLOW MUSTARD Squeeze Bottle (Right Hand)
        float[] mTip = emitCondimentBottle3D(eng, rx, ry, rz, mDx, mDy, mDz, s, false);

        if (!squirting) return;

        // 3. MASSIVE CONDIMENT SHOWER: Thick Continuous Curved Red Ketchup & Golden Mustard Streams pouring straight down onto Hotdog Man!!
        float targetY = posY + 1.56f * s;
        float targetX = posX;
        float targetZ = posZ + 0.14f * s;
        for (int b = 0; b < 2; b++) {
            boolean isKetchup = (b == 0);
            float sx = isKetchup ? kTip[0] : mTip[0];
            float sy = isKetchup ? kTip[1] : mTip[1];
            float sz = isKetchup ? kTip[2] : mTip[2];
            float cr = isKetchup ? 0.92f : 0.99f;
            float cg = isKetchup ? 0.08f : 0.82f;
            float cb = isKetchup ? 0.10f : 0.06f;

            // Thick primary curved liquid jet pouring from bottle nozzle onto head/shoulders/torso!
            int segs = 12;
            float px = sx, py = sy, pz = sz;
            for (int i = 1; i <= segs; i++) {
                float f = i / (float) segs;
                float wig = (float) Math.sin(f * 14f - beat * 24f + b * 2.1f) * 0.045f * s;
                float nx = sx + (targetX - sx) * f * 0.92f + wig;
                float ny = sy + (targetY - 0.55f * s - sy) * (f * f);
                float nz = sz + (targetZ - sz) * f + 0.04f * (float) Math.sin(f * Math.PI) * s;
                float rad = (0.022f + 0.012f * (float) Math.sin(f * 10f - beat * 22f)) * s;
                emitSceneEllipsoid(eng, (px + nx) * 0.5f, (py + ny) * 0.5f, (pz + nz) * 0.5f,
                        rad, rad * 1.45f, rad, 1f, 0f, cr, cg, cb);
                px = nx; py = ny; pz = nz;
            }
        }

        // 4. 36+ Thick Splattering & Dripping Red Ketchup & Yellow Mustard Globs covering his whole body & splashing outward!!
        float showerT = (spPhase - 0.16f) / 0.70f;
        for (int i = 0; i < 36; i++) {
            boolean isKetchup = (i % 2 == 0);
            float cr = isKetchup ? 0.90f : 0.99f;
            float cg = isKetchup ? 0.07f : 0.80f;
            float cb = isKetchup ? 0.09f : 0.05f;
            float cyc = (showerT * 2.4f + i * 0.137f) % 1.0f;
            float ang = i * 2.3999f + beat * 0.9f;
            float rad = (i < 18) ? ((0.18f + 0.11f * (i % 3) * 0.35f) * s) : ((0.24f + cyc * 0.42f) * s);
            float gx = posX + (float) Math.cos(ang) * rad;
            float gz = posZ + 0.12f * s + (float) Math.sin(ang) * rad * 0.75f;
            float gy;
            if (i < 18) {
                // Thick gooey drips sliding down his hot dog top, face sides, and bun!
                gy = posY + (2.02f - cyc * 1.38f) * s;
            } else {
                // Energetic comic splashes bouncing outward off his shoulders & head!
                gy = posY + (1.72f + (float) Math.sin(cyc * Math.PI) * 0.48f - cyc * 0.95f) * s;
            }
            float globR = (0.026f + (i % 3) * 0.011f) * s;
            emitSceneEllipsoid(eng, gx, gy, gz, globR, globR * (i < 18 ? 1.55f : 1.05f), globR, 1f, 0f, cr, cg, cb);
        }
    }

    /** Emits a giant, unmistakably recognizable 3D Red Ketchup or Yellow Mustard Squeeze Bottle with white label & tapered nozzle! Returns tip [x,y,z]. */
    private static float[] emitCondimentBottle3D(ToonEngine3D eng, float cx, float cy, float cz,
                                                 float dx, float dy, float dz, float scale, boolean isKetchup) {
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len > 1e-5f) { dx /= len; dy /= len; dz /= len; } else { dy = -1f; }
        // Build orthonormal basis (u, v) perpendicular to bottle axis d
        float rx = (Math.abs(dx) < 0.8f) ? 1f : 0f, ry = (Math.abs(dx) < 0.8f) ? 0f : 1f, rz = 0f;
        float ux = dy * rz - dz * ry, uy = dz * rx - dx * rz, uz = dx * ry - dy * rx;
        float uLen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= uLen; uy /= uLen; uz /= uLen;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;

        float s = scale;
        float bR = isKetchup ? 0.90f : 0.98f;
        float bG = isKetchup ? 0.08f : 0.80f;
        float bB = isKetchup ? 0.10f : 0.05f;
        float bodyR = 0.074f * s;
        // 1. Main cylindrical squeeze bottle body (back -0.15 to shoulder +0.11)
        emitOrientedCylinder3D(eng,
                cx - dx * 0.15f * s, cy - dy * 0.15f * s, cz - dz * 0.15f * s,
                cx + dx * 0.11f * s, cy + dy * 0.11f * s, cz + dz * 0.11f * s,
                ux, uy, uz, vx, vy, vz, bodyR, bodyR, bR, bG, bB);
        // 2. Bold Crisp WHITE Front/Wrap Label Band right around the middle so it screams "KETCHUP / MUSTARD" bottle!!
        emitOrientedCylinder3D(eng,
                cx - dx * 0.055f * s, cy - dy * 0.055f * s, cz - dz * 0.055f * s,
                cx + dx * 0.035f * s, cy + dy * 0.035f * s, cz + dz * 0.035f * s,
                ux, uy, uz, vx, vy, vz, bodyR * 1.045f, bodyR * 1.045f, 0.98f, 0.98f, 0.99f);
        // Contrasting iconic emblem stripe inside the white label (Tomato Red band for Ketchup / Classic Navy-Blue band for Mustard!)
        emitOrientedCylinder3D(eng,
                cx - dx * 0.022f * s, cy - dy * 0.022f * s, cz - dz * 0.022f * s,
                cx + dx * 0.008f * s, cy + dy * 0.008f * s, cz + dz * 0.008f * s,
                ux, uy, uz, vx, vy, vz, bodyR * 1.075f, bodyR * 1.075f,
                isKetchup ? 0.88f : 0.10f, isKetchup ? 0.08f : 0.22f, isKetchup ? 0.10f : 0.62f);
        // 3. Screw-Cap Collar Ring
        emitOrientedCylinder3D(eng,
                cx + dx * 0.095f * s, cy + dy * 0.095f * s, cz + dz * 0.095f * s,
                cx + dx * 0.125f * s, cy + dy * 0.125f * s, cz + dz * 0.125f * s,
                ux, uy, uz, vx, vy, vz, bodyR * 0.72f, bodyR * 0.66f,
                isKetchup ? 0.98f : 0.95f, isKetchup ? 0.98f : 0.72f, isKetchup ? 0.98f : 0.04f);
        // 4. Long Classic Pointed Diner Squeeze-Bottle Nozzle Cone!
        float tx = cx + dx * 0.225f * s, ty = cy + dy * 0.225f * s, tz = cz + dz * 0.225f * s;
        emitOrientedCylinder3D(eng,
                cx + dx * 0.122f * s, cy + dy * 0.122f * s, cz + dz * 0.122f * s,
                tx, ty, tz,
                ux, uy, uz, vx, vy, vz, bodyR * 0.56f, 0.011f * s, bR, bG, bB);
        return new float[]{tx, ty, tz};
    }

    /** Emits a smooth 10-sided 3D tapered cylinder/cone along an arbitrary world axis (used for bottles & carrots!). */
    private static void emitOrientedCylinder3D(ToonEngine3D eng,
                                               float ax, float ay, float az, float bx, float by, float bz,
                                               float ux, float uy, float uz, float vx, float vy, float vz,
                                               float rA, float rB, float cr, float cg, float cb) {
        int segs = 10;
        for (int i = 0; i < segs; i++) {
            float t0 = (float) (i * Math.PI * 2.0 / segs);
            float t1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0);
            float c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
            float nx0 = ux * c0 + vx * s0, ny0 = uy * c0 + vy * s0, nz0 = uz * c0 + vz * s0;
            float nx1 = ux * c1 + vx * s1, ny1 = uy * c1 + vy * s1, nz1 = uz * c1 + vz * s1;
            float a0x = ax + nx0 * rA, a0y = ay + ny0 * rA, a0z = az + nz0 * rA;
            float a1x = ax + nx1 * rA, a1y = ay + ny1 * rA, a1z = az + nz1 * rA;
            float b0x = bx + nx0 * rB, b0y = by + ny0 * rB, b0z = bz + nz0 * rB;
            float b1x = bx + nx1 * rB, b1y = by + ny1 * rB, b1z = bz + nz1 * rB;
            eng.addSceneTri(a0x, a0y, a0z, nx0, ny0, nz0, a1x, a1y, a1z, nx1, ny1, nz1, b1x, b1y, b1z, nx1, ny1, nz1, cr, cg, cb, 1.0f);
            eng.addSceneTri(a0x, a0y, a0z, nx0, ny0, nz0, b1x, b1y, b1z, nx1, ny1, nz1, b0x, b0y, b0z, nx0, ny0, nz0, cr, cg, cb, 1.0f);
            // End cap at base A
            eng.addSceneTri(ax, ay, az, -nx0, -ny0, -nz0, a1x, a1y, a1z, -nx1, -ny1, -nz1, a0x, a0y, a0z, -nx0, -ny0, -nz0, cr * 0.85f, cg * 0.85f, cb * 0.85f, 1.0f);
        }
    }

    /** Emits Snowman's Sculpted 3D Bright-Orange Pointed Carrot Nose directly attached to his head bone! */
    private static void emitSnowmanFaceCarrot3D(ToonEngine3D eng, float[] headM, float scale) {
        // Local nose socket on Snowman's headball: (0, +0.072, +0.136), jutting forward + slightly downward!
        float lx = 0f, ly = 0.072f, lz = 0.136f;
        float bx = headM[0] * lx + headM[1] * ly + headM[2] * lz + headM[3];
        float by = headM[4] * lx + headM[5] * ly + headM[6] * lz + headM[7];
        float bz = headM[8] * lx + headM[9] * ly + headM[10] * lz + headM[11];
        float dx = headM[2] - headM[1] * 0.18f;
        float dy = headM[6] - headM[5] * 0.18f;
        float dz = headM[10] - headM[9] * 0.18f;
        emit3DCarrot(eng, bx, by, bz, dx, dy, dz, 0.155f * scale, 0.028f * scale);
    }

    /** Emits a crisp 3D tapered bright-orange Carrot with optional bright green leafy carrot stalks so it's unmistakable from across the room! */
    private static void emit3DCarrot(ToonEngine3D eng, float bx, float by, float bz,
                                     float dx, float dy, float dz, float length, float baseRad) {
        emit3DCarrot(eng, bx, by, bz, dx, dy, dz, length, baseRad, false);
    }

    private static void emit3DCarrot(ToonEngine3D eng, float bx, float by, float bz,
                                     float dx, float dy, float dz, float length, float baseRad, boolean withLeaves) {
        if (length < 0.015f) return;
        float dLen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dLen > 1e-5f) { dx /= dLen; dy /= dLen; dz /= dLen; } else { dz = 1f; }
        float rx = (Math.abs(dx) < 0.8f) ? 1f : 0f, ry = (Math.abs(dx) < 0.8f) ? 0f : 1f, rz = 0f;
        float ux = dy * rz - dz * ry, uy = dz * rx - dx * rz, uz = dx * ry - dy * rx;
        float uLen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        ux /= uLen; uy /= uLen; uz /= uLen;
        float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux;

        // 2-segment crisp tapered orange carrot cone with dark-orange root base & bright orange tip!
        float mx = bx + dx * length * 0.52f, my = by + dy * length * 0.52f, mz = bz + dz * length * 0.52f;
        float tx = bx + dx * length,         ty = by + dy * length,         tz = bz + dz * length;
        emitOrientedCylinder3D(eng, bx, by, bz, mx, my, mz, ux, uy, uz, vx, vy, vz, baseRad, baseRad * 0.58f, 0.96f, 0.40f, 0.04f);
        emitOrientedCylinder3D(eng, mx, my, mz, tx, ty, tz, ux, uy, uz, vx, vy, vz, baseRad * 0.58f, 0.005f, 1.00f, 0.52f, 0.08f);
        if (withLeaves) {
            // 3 vibrant emerald-green leafy carrot fronds sprouting out of the base!
            float leafLen = length * 0.42f;
            float[][] offsets = {{0f, 0f}, {0.42f, 0.25f}, {-0.42f, -0.25f}};
            for (float[] o : offsets) {
                float lx = bx - dx * leafLen + (ux * o[0] + vx * o[1]) * leafLen;
                float ly = by - dy * leafLen + (uy * o[0] + vy * o[1]) * leafLen;
                float lz = bz - dz * leafLen + (uz * o[0] + vz * o[1]) * leafLen;
                emitOrientedCylinder3D(eng, bx, by, bz, lx, ly, lz, ux, uy, uz, vx, vy, vz,
                        baseRad * 0.36f, baseRad * 0.62f, 0.14f, 0.78f, 0.22f);
            }
        }
    }

    /** Emits Snowman's Exclusive Special: Plucks & Eats His Carrot Nose (with Orange Crumbs!) -> Real Crowd Fan Sprints Up & Sticks a New Carrot On Him!! */
    private static void emitSnowmanCarrotSpecial3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                                   float[] headM, float[] rHand, float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Snowman's plucked chunky carrot in his right twig-hand shrinking with 3 big comical chomps + orange carrot crumbs!
        if (spPhase >= 0.16f && spPhase < 0.44f) {
            float ct = (spPhase - 0.16f) / 0.28f;
            float remain = Math.max(0.14f, 1.0f - ct * 0.88f);
            float hx = rHand[3], hy = rHand[7], hz = rHand[11];
            emit3DCarrot(eng, hx, hy, hz, rHand[2] + 0.3f, rHand[6] + 0.5f, rHand[10] + 0.4f,
                    0.26f * remain * s, 0.044f * s, true);
            // Bright orange carrot crumbs flying cheerfully from Snowman's mouth as he chomps!
            float mouthX = headM[3] + headM[2] * 0.15f;
            float mouthY = headM[7] + 0.02f * s;
            float mouthZ = headM[11] + headM[10] * 0.15f;
            for (int k = 0; k < 10; k++) {
                float ph = (ct * 3.0f + k * 0.19f) % 1.0f;
                float a = k * 1.88f + beat * 3.0f;
                float cx = mouthX + (float) Math.cos(a) * (0.06f + ph * 0.28f) * s;
                float cy = mouthY + (0.14f * (float) Math.sin(ph * Math.PI) - ph * 0.22f) * s;
                float cz = mouthZ + (0.04f + ph * 0.18f) * s;
                emitSceneEllipsoid(eng, cx, cy, cz, 0.016f * s, 0.014f * s, 0.016f * s, 1f, 0f, 1.00f, 0.48f, 0.06f);
            }
        }

        // 2. Real Modeled 3D Crowd Fan sprints onstage (0.42..0.98) carrying a fresh GIANT 3D Carrot and jams it onto Snowman's face at 0.72!
        if (spPhase >= 0.42f) {
            // Save Snowman's head nose position before emitRealCrowdActorForSpecial overwrites worldMat!
            float noseX = headM[3] + headM[2] * 0.16f;
            float noseY = headM[7] + 0.07f * s;
            float noseZ = headM[11] + headM[10] * 0.16f;

            emitRealCrowdActorForSpecial(eng, DanceChoreography.SPECIAL_SNOWMAN_CARROT, posX, posY, posZ, beat, spPhase, scale);

            // While crowd fan is running up & jamming the carrot (0.40..0.72), draw a GIANT unmistakable leafy 3D Carrot in their outstretched right hand!
            if (spPhase < 0.72f) {
                float[] fanHand = worldMat[B_R_HAND];
                float fx = fanHand[3], fy = fanHand[7], fz = fanHand[11] + 0.08f * s;
                float dx = noseX - fx, dy = noseY - fy, dz = noseZ - fz;
                emit3DCarrot(eng, fx, fy, fz, dx, dy, dz, 0.42f * s, 0.072f * s, true);
            }
            // Comic starburst POP when the fresh carrot sticks onto Snowman's face!
            if (spPhase >= 0.68f && spPhase <= 0.82f) {
                for (int k = 0; k < 7; k++) {
                    float a = k * 0.897f + beat * 4f;
                    emitStar4(eng, noseX + (float) Math.cos(a) * 0.28f * s, noseY + (float) Math.sin(a) * 0.26f * s,
                            noseZ + 0.12f * s, 0.072f * s,
                            (k % 2 == 0) ? 1.00f : 0.45f, (k % 2 == 0) ? 0.56f : 0.90f, (k % 2 == 0) ? 0.10f : 1.00f, 0.96f);
                }
            }
        }
    }

    /** Emits Corgi's Exclusive Special: Giant Juicy Roasted 3D Turkey Drumstick held in both paws & chomped down bite-by-bite!! */
    private static void emitCorgiTurkeyLeg3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                             float[] headM, float[] lHand, float[] rHand,
                                             float beat, float spPhase, float scale) {
        float s = scale;
        float cx = (lHand[3] + rHand[3]) * 0.5f;
        float cy = (lHand[7] + rHand[7]) * 0.5f + 0.04f * s;
        float cz = (lHand[11] + rHand[11]) * 0.5f + 0.06f * s;
        // As Corgi chomps (0.16..0.80), the giant turkey meat shrinks dramatically down to the bare white drumstick bone!
        float meatFrac = (spPhase < 0.18f) ? 1.0f : (spPhase < 0.80f ? Math.max(0.14f, 1.0f - ((spPhase - 0.18f) / 0.62f) * 0.88f) : 0.12f);
        float yaw = (float) Math.atan2(rHand[3] - lHand[3], rHand[11] - lHand[11]);
        float dx = (float) Math.sin(yaw), dz = (float) Math.cos(yaw);
        float rx = -dz, rz = dx;

        // 1. White Drumstick Bone Handle + Twin Knuckle Bulbs on right end
        emitOrientedCylinder3D(eng,
                cx - dx * 0.16f * s, cy, cz - dz * 0.16f * s,
                cx + dx * 0.22f * s, cy + 0.02f * s, cz + dz * 0.22f * s,
                rx, 0f, rz, 0f, 1f, 0f, 0.022f * s, 0.020f * s, 0.96f, 0.94f, 0.88f);
        emitSceneEllipsoid(eng, cx + dx * 0.23f * s, cy + 0.042f * s, cz + dz * 0.23f * s,
                0.032f * s, 0.028f * s, 0.028f * s, 1f, 0f, 0.97f, 0.95f, 0.90f);
        emitSceneEllipsoid(eng, cx + dx * 0.23f * s, cy - 0.008f * s, cz + dz * 0.23f * s,
                0.032f * s, 0.028f * s, 0.028f * s, 1f, 0f, 0.97f, 0.95f, 0.90f);

        // 2. Plump Crispy Golden-Brown Roasted Turkey Leg Meat (BIG & juicy, shrinks as Corgi eats!)
        if (meatFrac > 0.14f) {
            float mx = cx - dx * 0.06f * s;
            float mz = cz - dz * 0.06f * s;
            emitSceneEllipsoid(eng, mx, cy + 0.02f * s, mz,
                    0.165f * meatFrac * s, 0.115f * meatFrac * s, 0.120f * meatFrac * s,
                    dz, dx, 0.68f, 0.32f, 0.10f);
            // Glossy honey-glazed roasted highlight dome on top of drumstick
            emitSceneEllipsoid(eng, mx, cy + 0.052f * meatFrac * s, mz,
                    0.125f * meatFrac * s, 0.072f * meatFrac * s, 0.088f * meatFrac * s,
                    dz, dx, 0.86f, 0.48f, 0.15f);
        }

        // 3. Flying savory crumbs & happy pink doggy hearts while Corgi feasts!
        if (spPhase >= 0.18f && spPhase <= 0.82f) {
            float ct = (spPhase - 0.18f) / 0.64f;
            for (int k = 0; k < 8; k++) {
                float ph = (ct * 3.5f + k * 0.21f) % 1.0f;
                float a = k * 1.57f + beat * 3.2f;
                emitSceneEllipsoid(eng, cx + (float) Math.cos(a) * (0.06f + ph * 0.26f) * s,
                        cy + (0.14f * (float) Math.sin(ph * Math.PI) - ph * 0.18f) * s,
                        cz + (0.04f + ph * 0.16f) * s,
                        0.015f * s, 0.013f * s, 0.015f * s, 1f, 0f, 0.78f, 0.42f, 0.14f);
            }
            for (int h = 0; h < 5; h++) {
                float a = beat * 2.5f + h * 1.256f;
                emitStar4(eng, posX + (float) Math.cos(a) * 0.38f * s, posY + (1.45f + 0.25f * (float) Math.sin(a)) * s,
                        posZ + 0.18f * s, 0.055f * s, 1.00f, 0.36f, 0.72f, 0.94f);
            }
        }
    }

    /** Emits adorable floating pink hearts & golden sparkles around Corgi's iconic tummy-flat Sploot! */
    private static void emitCorgiSplootFx3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                            float beat, float spPhase, float scale) {
        float s = scale;
        for (int i = 0; i < 8; i++) {
            float ph = (spPhase * 2.2f + i * 0.14f) % 1.0f;
            float a = i * 0.95f + beat * 2.2f;
            float r = (0.34f + (i % 3) * 0.16f) * s;
            boolean pink = (i % 2 == 0);
            emitStar4(eng, posX + (float) Math.cos(a) * r, posY + (0.35f + ph * 1.15f) * s,
                    posZ + (float) Math.sin(a) * r * 0.75f, (pink ? 0.062f : 0.048f) * s,
                    1.00f, pink ? 0.34f : 0.88f, pink ? 0.74f : 0.26f, 0.94f);
        }
    }

    /** Emits Corgi's Crowd Special: Real modeled crowd fan sprints onstage & gives belly-up Corgi joyful belly rubs!! */
    private static void emitCorgiBellyRub3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                            float beat, float spPhase, float scale) {
        emitRealCrowdActorForSpecial(eng, DanceChoreography.SPECIAL_CORGI_BELLYRUB, posX, posY, posZ, beat, spPhase, scale);
        if (spPhase >= 0.28f && spPhase <= 0.82f) {
            float s = scale;
            for (int k = 0; k < 8; k++) {
                float ph = ((spPhase - 0.28f) * 3.0f + k * 0.17f) % 1.0f;
                float a = k * 1.15f + beat * 3.4f;
                boolean pink = (k % 2 == 0);
                emitStar4(eng, posX + (float) Math.cos(a) * 0.36f * s, posY + (0.32f + ph * 1.05f) * s,
                        posZ + 0.18f * s + (float) Math.sin(a) * 0.22f * s, 0.064f * s,
                        1.00f, pink ? 0.32f : 0.90f, pink ? 0.72f : 0.24f, 0.96f);
            }
        }
    }

    /** Emits Gingy's 3D Raised Pastel-Pink & Emerald-Green Gumdrop Buttons + Dynamic Bite-Mark Chunk during SPECIAL_GINGY_BITE! */
    private static void emitGingyOverlays3D(ToonEngine3D eng, float[] chestM, float[] headM, boolean showBite, float scale) {
        float s = scale;
        // 1. Top Pastel-Pink Glossy 3D Gumdrop Button on Chest
        float px = chestM[0] * 0f + chestM[1] * 0.115f + chestM[2] * 0.088f + chestM[3];
        float py = chestM[4] * 0f + chestM[5] * 0.115f + chestM[6] * 0.088f + chestM[7];
        float pz = chestM[8] * 0f + chestM[9] * 0.115f + chestM[10] * 0.088f + chestM[11];
        emitSceneEllipsoid(eng, px, py, pz, 0.044f * s, 0.044f * s, 0.032f * s, 1f, 0f, 0.98f, 0.72f, 0.78f);
        emitSceneEllipsoid(eng, px - 0.011f * s, py + 0.012f * s, pz + 0.020f * s,
                0.013f * s, 0.011f * s, 0.010f * s, 1f, 0f, 1.00f, 0.94f, 0.96f);

        // 2. Bottom Emerald-Green Glossy 3D Gumdrop Button on Chest
        float gx = chestM[0] * 0f + chestM[1] * (-0.015f) + chestM[2] * 0.088f + chestM[3];
        float gy = chestM[4] * 0f + chestM[5] * (-0.015f) + chestM[6] * 0.088f + chestM[7];
        float gz = chestM[8] * 0f + chestM[9] * (-0.015f) + chestM[10] * 0.088f + chestM[11];
        emitSceneEllipsoid(eng, gx, gy, gz, 0.045f * s, 0.045f * s, 0.032f * s, 1f, 0f, 0.14f, 0.72f, 0.34f);
        emitSceneEllipsoid(eng, gx - 0.011f * s, gy + 0.012f * s, gz + 0.020f * s,
                0.013f * s, 0.011f * s, 0.010f * s, 1f, 0f, 0.76f, 0.98f, 0.82f);

        // 3. Dynamic Scalloped Bite Mark on Gingy's Left Head/Shoulder Edge right after the crowd fan chomps him!
        if (showBite) {
            float bx = headM[0] * (-0.155f) + headM[1] * 0.095f + headM[2] * 0.032f + headM[3];
            float by = headM[4] * (-0.155f) + headM[5] * 0.095f + headM[6] * 0.032f + headM[7];
            float bz = headM[8] * (-0.155f) + headM[9] * 0.095f + headM[10] * 0.032f + headM[11];
            // Dark recessed bite shadow + jagged exposed light-tan biscuit crumb scallops!
            emitSceneEllipsoid(eng, bx, by, bz, 0.056f * s, 0.068f * s, 0.072f * s, 1f, 0f, 0.12f, 0.05f, 0.04f);
            for (int t = -1; t <= 1; t++) {
                float cx = bx + 0.036f * s;
                float cy = by + t * 0.034f * s;
                emitSceneEllipsoid(eng, cx, cy, bz + 0.024f * s, 0.024f * s, 0.020f * s, 0.026f * s,
                        1f, 0f, 0.86f, 0.64f, 0.38f);
            }
        }
    }

    /** Emits Gingy's Solo Special: Giant 3D Crystal Glass of Cold Milk IN FRONT of Gingy + Dramatic 3D Milk Splash Fountain when he dives in!! */
    private static void emitGingyMilkDunk3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                            float beat, float spPhase, float scale) {
        float s = scale;
        float pop = (spPhase < 0.14f) ? (spPhase / 0.14f)
                : (spPhase > 0.86f ? Math.max(0f, (1f - spPhase) / 0.14f) : 1f);
        float gs = s * (0.20f + 0.80f * pop);
        float gx = posX, gy = posY + 0.01f * s, gz = posZ + 0.56f * s;
        float rBot = 0.30f * gs, rTop = 0.38f * gs, hGlass = 0.88f * gs;
        float hMilk = 0.68f * gs;
        int segs = 16;

        // 1. Thick Crystal Glass Base Disc
        emitSceneEllipsoid(eng, gx, gy + 0.045f * gs, gz, rBot * 1.02f, 0.050f * gs, rBot * 1.02f,
                1f, 0f, 0.74f, 0.90f, 0.98f);

        // 2. Creamy Pure-White 3D Milk Column inside the glass + frothy white surface disc!
        float slosh = (spPhase >= 0.40f && spPhase <= 0.76f) ? (float) Math.sin(beat * Math.PI * 6f) * 0.055f * gs : 0f;
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float rMB = rBot * 0.90f, rMT = (rBot + (rTop - rBot) * 0.78f) * 0.90f;
            float y0 = gy + 0.06f * gs;
            float y1 = gy + hMilk + slosh * (c0 * 0.5f + 0.5f);
            float y1b = gy + hMilk + slosh * (c1 * 0.5f + 0.5f);
            // Translucent-styled outer glass wall (icy pale blue-white specular strips on front/sides)
            eng.addAuraQuad(
                    gx + c0 * rBot, gy + 0.04f * gs, gz + s0 * rBot,
                    gx + c1 * rBot, gy + 0.04f * gs, gz + s1 * rBot,
                    gx + c1 * rTop, gy + hGlass,     gz + s1 * rTop,
                    gx + c0 * rTop, gy + hGlass,     gz + s0 * rTop,
                    0.76f, 0.92f, 1.00f, 0.34f);
            // Creamy pure white milk interior wall
            eng.addAuraQuad(
                    gx + c0 * rMB, y0,  gz + s0 * rMB,
                    gx + c1 * rMB, y0,  gz + s1 * rMB,
                    gx + c1 * rMT, y1b, gz + s1 * rMT,
                    gx + c0 * rMT, y1,  gz + s0 * rMT,
                    0.98f, 0.98f, 0.96f, 0.92f);
            // Crisp glossy glass rim ring at top
            eng.addAuraQuad(
                    gx + c0 * rTop, gy + hGlass - 0.025f * gs, gz + s0 * rTop,
                    gx + c1 * rTop, gy + hGlass - 0.025f * gs, gz + s1 * rTop,
                    gx + c1 * rTop, gy + hGlass + 0.020f * gs, gz + s1 * rTop,
                    gx + c0 * rTop, gy + hGlass + 0.020f * gs, gz + s0 * rTop,
                    0.92f, 0.98f, 1.00f, 0.85f);
        }
        // Creamy foamy milk surface top
        emitSceneEllipsoid(eng, gx, gy + hMilk, gz, rTop * 0.84f, 0.045f * gs, rTop * 0.84f,
                1f, 0f, 1.00f, 1.00f, 0.98f);

        // 3. MASSIVE 3D White Milk-Splash Fountain & Flying Milk Droplets when Gingy cannonballs in (0.40..0.86)!
        if (spPhase >= 0.40f && spPhase <= 0.86f) {
            float st = (spPhase - 0.40f) / 0.46f;
            for (int k = 0; k < 24; k++) {
                float ph = (st * 2.2f + (k % 8) * 0.14f) % 1.0f;
                float a = k * 0.785f + beat * 1.4f;
                float rad = (0.28f + ph * 0.62f) * s;
                float dy = (0.72f + (float) Math.sin(ph * Math.PI) * 0.78f - ph * 0.25f) * s;
                float dsz = (0.042f - 0.016f * ph) * s;
                emitSceneEllipsoid(eng, gx + (float) Math.cos(a) * rad, gy + dy, gz + (float) Math.sin(a) * rad,
                        dsz, dsz * 1.25f, dsz, 1f, 0f, 0.99f, 0.99f, 1.00f);
            }
            // Sparkling cookie-and-milk splash stars!
            for (int j = 0; j < 6; j++) {
                float a = beat * 3.0f + j * 1.047f;
                emitStar4(eng, gx + (float) Math.cos(a) * 0.56f * s, gy + (1.05f + 0.25f * (float) Math.sin(a)) * s,
                        gz + 0.22f * s, 0.068f * s, 0.94f, 0.98f, 1.00f, 0.95f);
            }
        }
    }

    /** Emits Gingy's Crowd Special: Real modeled crowd fan sprints onstage & takes a CHOMP out of Gingy -> crumbs fly -> sparkly heal! */
    private static void emitGingyBite3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                        float[] chestM, float[] headM, float beat, float spPhase, float scale) {
        float s = scale;
        // Save Gingy's bite world position BEFORE emitRealCrowdActorForSpecial overwrites worldMat!
        float bx = headM[0] * (-0.15f) + headM[1] * 0.08f + headM[3];
        float by = headM[4] * (-0.15f) + headM[5] * 0.08f + headM[7];
        float bz = headM[8] * (-0.15f) + headM[9] * 0.08f + headM[11];

        // 1. Real modeled 3D crowd member sprints onstage, leans in to CHOMP Gingy (0.36..0.54), then flees!
        emitRealCrowdActorForSpecial(eng, DanceChoreography.SPECIAL_GINGY_BITE, posX, posY, posZ, beat, spPhase, scale);

        // 2. Explosive 3D Gingerbread Cookie Crumbs & White Icing Bits bursting from the CHOMP (0.38..0.76)!
        if (spPhase >= 0.38f && spPhase <= 0.76f) {
            float ct = (spPhase - 0.38f) / 0.38f;
            for (int k = 0; k < 20; k++) {
                float ph = Math.min(1f, ct * 1.45f + (k % 5) * 0.08f);
                float a = k * 0.94f + 0.4f;
                float rad = (0.06f + ph * 0.58f) * s;
                float cy = by + (0.28f * (float) Math.sin(ph * Math.PI) - ph * 0.42f) * s;
                boolean icingBit = (k % 4 == 0);
                float sz = (icingBit ? 0.022f : 0.028f) * s * (1f - 0.35f * ph);
                emitSceneEllipsoid(eng, bx + (float) Math.cos(a) * rad, cy, bz + (float) Math.sin(a) * rad,
                        sz, sz * 0.85f, sz, 1f, 0f,
                        icingBit ? 0.98f : 0.64f, icingBit ? 0.96f : 0.36f, icingBit ? 0.94f : 0.16f);
            }
            // Comic yellow/orange shock starbursts right at bite impact!
            if (spPhase <= 0.56f) {
                for (int j = 0; j < 6; j++) {
                    float a = j * 1.047f + beat * 5f;
                    emitStar4(eng, bx + (float) Math.cos(a) * 0.28f * s, by + (float) Math.sin(a) * 0.26f * s,
                            bz + 0.16f * s, 0.075f * s, 1.00f, (j % 2 == 0) ? 0.84f : 0.36f, 0.12f, 0.98f);
                }
            }
        }

        // 3. Magical Frosting-Regeneration Sparkle Burst when Gingy shakes off the bite & heals back whole (0.83..0.99)!
        if (spPhase >= 0.83f) {
            float ht = (spPhase - 0.83f) / 0.17f;
            for (int k = 0; k < 8; k++) {
                float a = k * 0.785f + ht * 5.0f;
                boolean pink = (k % 2 == 0);
                emitStar4(eng, posX + (float) Math.cos(a) * 0.38f * s, posY + (0.75f + 0.45f * ht) * s,
                        posZ + (float) Math.sin(a) * 0.26f * s + 0.12f * s, 0.072f * s,
                        1.00f, pink ? 0.64f : 0.96f, pink ? 0.78f : 0.98f, 0.96f * (1f - ht * 0.6f));
            }
        }
    }

    /** Emits Timothy's Solo Special: GIGANTIC 5-Toed Bare Cartoon 3D Foot (BIGGER than Timothy!) descending from above, squishing him paper-flat, lifting back up + dizzy stars!! */
    private static void emitTimothySquish3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                            float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Ominous expanding dark overhead foot shadow on the dance floor (0.00 .. 0.72)
        if (spPhase < 0.72f) {
            float shGrow = (spPhase < 0.30f) ? clamp01(spPhase / 0.30f)
                    : (spPhase < 0.52f ? 1.0f : Math.max(0f, 1f - (spPhase - 0.52f) / 0.20f));
            emitFloorShadow(eng, posX, posY + 0.016f, posZ + 0.06f * s, (0.35f + 0.62f * shGrow) * s);
        }

        // 2. GIGANTIC 3D BARE CARTOON FOOT & ANKLE (bigger than Timothy!) slamming straight down & lifting back up!
        if (spPhase >= 0.12f && spPhase <= 0.72f) {
            float footY;
            float grindYaw = 0f;
            if (spPhase < 0.30f) {
                float t = (spPhase - 0.12f) / 0.18f;
                float ease = t * t * t; // Heavy accelerating stomp slam!
                footY = posY + (2.95f * (1f - ease) + 0.16f * ease) * s;
            } else if (spPhase < 0.52f) {
                float gt = (spPhase - 0.30f) / 0.22f;
                footY = posY + 0.16f * s;
                grindYaw = (float) Math.sin(gt * Math.PI * 3.0) * 0.16f; // Comedic squash twist!
            } else {
                float lt = (spPhase - 0.52f) / 0.20f;
                float ease = lt * lt;
                footY = posY + (0.16f + 2.95f * ease) * s;
            }
            float cs = (float) Math.cos(grindYaw), sn = (float) Math.sin(grindYaw);
            // Warm peach-tan cartoon skin palette + lighter toenails!
            float skR = 0.94f, skG = 0.74f, skB = 0.58f;
            float shR = 0.84f, shG = 0.62f, shB = 0.46f;
            float nlR = 0.99f, nlG = 0.92f, nlB = 0.86f;

            // Thick Giant Bare Shin / Ankle Column rising straight out of the top of the viewport!
            float heelX = posX - sn * 0.22f * s;
            float heelZ = posZ - cs * 0.22f * s;
            emitOrientedCylinder3D(eng,
                    heelX, footY + 0.26f * s, heelZ,
                    heelX, footY + 2.45f * s, heelZ,
                    cs, 0f, -sn, sn, 0f, cs, 0.23f * s, 0.27f * s, skR, skG, skB);
            // Giant Ankle Cuff / Rolled Jeans Hem way up the colossal shin!
            emitOrientedCylinder3D(eng,
                    heelX, footY + 1.48f * s, heelZ,
                    heelX, footY + 2.55f * s, heelZ,
                    cs, 0f, -sn, sn, 0f, cs, 0.33f * s, 0.35f * s, 0.18f, 0.32f, 0.56f);

            // Massive Rounded Cartoon Heel & Arch Instep!
            emitSceneEllipsoid(eng, heelX, footY + 0.18f * s, heelZ, 0.24f * s, 0.20f * s, 0.26f * s, cs, sn, shR, shG, shB);
            // Colossal Broad Foot Sole & Midfoot (spanning ~1.05m front-to-back, ~0.62m wide!)
            emitSceneEllipsoid(eng, posX + sn * 0.10f * s, footY + 0.13f * s, posZ + cs * 0.10f * s,
                    0.31f * s, 0.15f * s, 0.46f * s, cs, sn, skR, skG, skB);
            // High arched foot bridge/instep sloping down toward the toes!
            emitSceneEllipsoid(eng, posX - sn * 0.04f * s, footY + 0.26f * s, posZ - cs * 0.04f * s,
                    0.25f * s, 0.17f * s, 0.34f * s, cs, sn, skR, skG, skB);

            // FIVE DISTINCT GIANT SCULPTED CARTOON TOES (Big Toe on inner-left + 4 graduated toes across the front!)
            float[] toeX = {-0.20f, -0.07f,  0.04f,  0.14f,  0.23f};
            float[] toeZ = { 0.54f,  0.55f,  0.52f,  0.47f,  0.40f};
            float[] toeR = { 0.082f, 0.064f, 0.058f, 0.052f, 0.046f};
            for (int t = 0; t < 5; t++) {
                float lx = toeX[t] * s, lz = toeZ[t] * s, tr = toeR[t] * s;
                float wx = posX + lx * cs + lz * sn;
                float wz = posZ - lx * sn + lz * cs;
                emitSceneEllipsoid(eng, wx, footY + tr * 0.95f, wz, tr * 0.92f, tr * 0.88f, tr * 1.25f, cs, sn, skR, skG, skB);
                // Cute glossy toenail cap on top of each giant toe!
                emitSceneEllipsoid(eng, wx + sn * tr * 0.35f, footY + tr * 1.62f, wz + cs * tr * 0.35f,
                        tr * 0.58f, tr * 0.24f, tr * 0.62f, cs, sn, nlR, nlG, nlB);
            }
        }

        // 3. Comic Impact Shockwave Ring & Starbursts right at STOMP IMPACT (0.28 .. 0.42)!
        if (spPhase >= 0.28f && spPhase <= 0.44f) {
            float imp = (spPhase - 0.28f) / 0.16f;
            float ringR = (0.38f + imp * 0.88f) * s;
            int segs = 20;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs), a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                eng.addAuraQuad(
                        posX + (float) Math.cos(a0) * ringR, posY + 0.04f, posZ + (float) Math.sin(a0) * ringR,
                        posX + (float) Math.cos(a0) * (ringR + 0.10f * s), posY + 0.07f, posZ + (float) Math.sin(a0) * (ringR + 0.10f * s),
                        posX + (float) Math.cos(a1) * (ringR + 0.10f * s), posY + 0.07f, posZ + (float) Math.sin(a1) * (ringR + 0.10f * s),
                        posX + (float) Math.cos(a1) * ringR, posY + 0.04f, posZ + (float) Math.sin(a1) * ringR,
                        1.00f, 0.86f, 0.22f, (1f - imp) * 0.92f);
            }
            for (int k = 0; k < 8; k++) {
                float a = k * 0.785f + beat * 3f;
                float r = (0.48f + imp * 0.46f) * s;
                emitStar4(eng, posX + (float) Math.cos(a) * r, posY + (0.18f + (float) Math.sin(imp * Math.PI) * 0.35f) * s,
                        posZ + (float) Math.sin(a) * r, 0.095f * s, 1.00f, k % 2 == 0 ? 0.90f : 0.42f, 0.14f, 0.96f * (1f - imp * 0.5f));
            }
        }

        // 4. Cartoon Spinning Golden Dizzy Stars hovering right above paper-flat Timothy until he BOINGs back up (0.54 .. 0.84)!
        if (spPhase >= 0.54f && spPhase <= 0.84f) {
            float dt = (spPhase - 0.54f) / 0.30f;
            float starY = (spPhase < 0.72f) ? (posY + 0.36f * s) : (posY + (0.36f + (spPhase - 0.72f) / 0.12f * 1.15f) * s);
            for (int k = 0; k < 5; k++) {
                float a = dt * 11.0f + k * 1.2566f;
                emitStar4(eng, posX + (float) Math.cos(a) * 0.36f * s, starY + (float) Math.sin(a * 2f) * 0.05f * s,
                        posZ + (float) Math.sin(a) * 0.28f * s, 0.072f * s, 1.00f, 0.90f, 0.18f, 0.96f * (1f - dt * 0.45f));
            }
        }
    }

    /** Emits Timothy's Crowd Special: Real modeled crowd fan sprints onstage blasting a GIANT 3D Aerosol Bug-Spray Can + Billowing Toxic-Green Mist Cloud!! */
    private static void emitTimothySpray3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                           float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Real modeled 3D crowd member runs onstage, aims giant bug spray can at Timothy (0.26..0.68), then sprints back!
        emitRealCrowdActorForSpecial(eng, DanceChoreography.SPECIAL_TIMOTHY_SPRAY, posX, posY, posZ, beat, spPhase, scale);

        // 2. Giant Unmistakable 3D Red-and-Yellow Aerosol BUG SPRAY CAN held in the crowd fan's right hand (0.08 .. 0.85)!
        if (spPhase >= 0.08f && spPhase <= 0.85f) {
            float[] fh = worldMat[B_R_HAND];
            float cx = fh[3] + 0.04f * s, cy = fh[7] + 0.04f * s, cz = fh[11] + 0.04f * s;
            // Upright glossy red aerosol can cylinder
            emitOrientedCylinder3D(eng, cx, cy - 0.12f * s, cz, cx, cy + 0.18f * s, cz,
                    1f, 0f, 0f, 0f, 0f, 1f, 0.068f * s, 0.068f * s, 0.92f, 0.12f, 0.14f);
            // Bold bright-yellow hazard label wrap band around the middle!
            emitOrientedCylinder3D(eng, cx, cy - 0.04f * s, cz, cx, cy + 0.10f * s, cz,
                    1f, 0f, 0f, 0f, 0f, 1f, 0.072f * s, 0.072f * s, 1.00f, 0.84f, 0.10f);
            // Dark danger stripe inside the yellow label!
            emitOrientedCylinder3D(eng, cx, cy + 0.01f * s, cz, cx, cy + 0.05f * s, cz,
                    1f, 0f, 0f, 0f, 0f, 1f, 0.074f * s, 0.074f * s, 0.12f, 0.12f, 0.16f);
            // Brushed metallic shoulder dome + crisp white aerosol spray button cap!
            emitSceneEllipsoid(eng, cx, cy + 0.19f * s, cz, 0.066f * s, 0.036f * s, 0.066f * s, 1f, 0f, 0.82f, 0.86f, 0.90f);
            emitOrientedCylinder3D(eng, cx, cy + 0.21f * s, cz, cx, cy + 0.27f * s, cz,
                    1f, 0f, 0f, 0f, 0f, 1f, 0.030f * s, 0.028f * s, 0.98f, 0.98f, 1.00f);

            // 3. MASSIVE BILLOWING TOXIC-GREEN & WHITE AEROSOL BUG-SPRAY MIST CLOUD blasting from nozzle onto Timothy (0.26 .. 0.72)!
            if (spPhase >= 0.26f && spPhase <= 0.74f) {
                float nozX = cx + 0.04f * s, nozY = cy + 0.24f * s, nozZ = cz;
                float sprayT = (spPhase - 0.26f) / 0.48f;
                // Continuous high-pressure spray cone stream from can nozzle straight to Timothy!
                for (int i = 0; i < 10; i++) {
                    float f = ((sprayT * 4.5f + i * 0.10f) % 1.0f);
                    float px = nozX + (posX + 0.18f * s - nozX) * f;
                    float py = nozY + (posY + 0.92f * s - nozY) * f + (float) Math.sin(i * 2.1f + beat * 8f) * 0.06f * f * s;
                    float pz = nozZ + (posZ + 0.08f * s - nozZ) * f + (float) Math.cos(i * 1.7f) * 0.05f * f * s;
                    float r = (0.028f + f * 0.14f) * s;
                    boolean lime = (i % 2 == 0);
                    emitSceneEllipsoid(eng, px, py, pz, r, r * 0.88f, r, 1f, 0f,
                            lime ? 0.56f : 0.88f, lime ? 0.96f : 0.99f, lime ? 0.24f : 0.84f);
                }
                // Billowing 20-puff toxic neon-green & white fume cloud enveloping coughing Timothy!
                for (int k = 0; k < 20; k++) {
                    float ph = (sprayT * 2.2f + k * 0.137f) % 1.0f;
                    float a = k * 2.3999f + beat * 1.6f;
                    float rad = (0.14f + ph * 0.48f) * s;
                    float mx = posX + 0.14f * s + (float) Math.cos(a) * rad;
                    float my = posY + (0.45f + (k % 5) * 0.22f + ph * 0.36f) * s;
                    float mz = posZ + 0.16f * s + (float) Math.sin(a) * rad * 0.72f;
                    float pr = (0.075f + 0.085f * (float) Math.sin(ph * Math.PI)) * s;
                    boolean green = (k % 3 != 0);
                    emitSceneEllipsoid(eng, mx, my, mz, pr, pr * 0.85f, pr, 1f, 0f,
                            green ? 0.42f : 0.84f, green ? 0.94f : 0.98f, green ? 0.22f : 0.78f);
                }
            }
        }
    }

    /** Emits Farmer's Exclusive Special: Sparkling Pressurized 3D Water Jets shooting straight out of his Sprinkler Hand + 10 Lush Blooming 3D Sunflowers sprouting all around him!! */
    private static void emitFarmerSprinkler3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                              float[] lArm, float[] lHand, float[] rArm, float[] rHand,
                                              float beat, float spPhase, float scale) {
        float s = scale;
        // 1. REAL SHOOTING WATER JETS & GLISTENING DROPLETS firing rhythmically straight out of his outstretched Sprinkler Hand (0.03 .. 0.88)!
        if (spPhase >= 0.03f && spPhase <= 0.88f) {
            boolean rightActive = (spPhase < 0.46f);
            float[] shM = rightActive ? rArm : lArm;
            float[] hdM = rightActive ? rHand : lHand;
            float hx = hdM[3], hy = hdM[7], hz = hdM[11];
            // Aim water jet straight outward along his outstretched arm axis (shoulder -> hand)!
            float dx = hx - shM[3], dy = hy - shM[7] + 0.14f * s, dz = hz - shM[11];
            float dLen = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dLen > 1e-4f) { dx /= dLen; dy /= dLen; dz /= dLen; } else { dx = rightActive ? 1f : -1f; dy = 0.25f; dz = 0.2f; }

            // Rhythmic pressurized lawn-sprinkler water burst (14 streaming glistening droplets + parabolic water arc!)
            for (int i = 0; i < 16; i++) {
                float f = ((spPhase * 9.5f + i * 0.0625f) % 1.0f);
                float dist = (0.06f + f * 1.38f) * s;
                float grav = -0.95f * f * f * s;
                float spread = (float) Math.sin(i * 2.3f + beat * 8f) * 0.075f * f * s;
                float wx = hx + dx * dist + spread;
                float wy = Math.max(posY + 0.04f, hy + dy * dist + grav);
                float wz = hz + dz * dist + (float) Math.cos(i * 1.9f) * 0.065f * f * s;
                float r = (0.022f + 0.026f * (float) Math.sin(f * Math.PI)) * s;
                boolean bright = (i % 3 == 0);
                emitSceneEllipsoid(eng, wx, wy, wz, r * 1.35f, r * 0.85f, r, 1f, 0f,
                        bright ? 0.86f : 0.24f, bright ? 0.99f : 0.86f, 1.00f);
            }
            // Sparkling cyan mist & floor splash sparkles around the water spray!
            for (int k = 0; k < 6; k++) {
                float f = ((spPhase * 7.0f + k * 0.166f) % 1.0f);
                float sx = hx + dx * (0.28f + f * 1.05f) * s;
                float sy = Math.max(posY + 0.08f, hy + dy * (0.28f + f * 1.05f) * s - 0.72f * f * f * s);
                float sz = hz + dz * (0.28f + f * 1.05f) * s;
                emitStar4(eng, sx, sy, sz, 0.048f * s, 0.65f, 0.96f, 1.00f, 0.92f);
            }
        }

        // 2. TEN LUSH 3D SUNFLOWERS SPROUTING & BLOOMING IN A FULL GARDEN RING ALL AROUND FARMER!!
        int count = 10;
        for (int i = 0; i < count; i++) {
            float ang = (float) (i * Math.PI * 2.0 / count) + 0.22f;
            float rad = ((i % 2 == 0) ? 0.76f : 0.96f) * s;
            float fx = posX + (float) Math.cos(ang) * rad;
            float fz = posZ + (float) Math.sin(ang) * rad * 0.86f;
            // Flowers on the right sprout first as Farmer waters right, then left flowers bloom as he switches sides!
            float startP = (Math.cos(ang) >= 0f) ? (0.08f + (i % 4) * 0.05f) : (0.38f + (i % 4) * 0.05f);
            float grow = clamp01((spPhase - startP) / 0.26f);
            if (grow <= 0.02f) continue;
            // Smooth elastic plant pop-up!
            float ease = grow * grow * (3f - 2f * grow);
            float maxH = (0.58f + (i % 3) * 0.16f) * s;
            float curH = maxH * ease;
            float sway = (float) Math.sin(beat * Math.PI * 1.5f + i * 0.9f) * 0.055f * ease * s;

            // Lush vibrant emerald-green sunflower stalk rising from the stage floor!
            float topX = fx + sway, topY = posY + curH, topZ = fz + sway * 0.4f;
            emitOrientedCylinder3D(eng, fx, posY + 0.01f, fz, topX, topY, topZ,
                    1f, 0f, 0f, 0f, 0f, 1f, 0.022f * s, 0.017f * s, 0.16f, 0.68f, 0.20f);

            // Twin bright-green leaves sprouting symmetrically halfway up the stalk!
            if (ease > 0.35f) {
                float lf = clamp01((ease - 0.35f) / 0.45f);
                float ly = posY + curH * 0.52f;
                float lx = fx + sway * 0.5f;
                emitSceneEllipsoid(eng, lx - 0.085f * lf * s, ly, fz, 0.082f * lf * s, 0.022f * lf * s, 0.042f * lf * s,
                        0.92f, 0.38f, 0.18f, 0.74f, 0.22f);
                emitSceneEllipsoid(eng, lx + 0.085f * lf * s, ly + 0.03f * s, fz, 0.082f * lf * s, 0.022f * lf * s, 0.042f * lf * s,
                        0.92f, -0.38f, 0.22f, 0.80f, 0.26f);
            }

            // Blooming Radiant Golden-Yellow 3D Sunflower Head (8 golden petals + plump dark-chocolate brown seed center!)
            if (ease > 0.45f) {
                float bl = clamp01((ease - 0.45f) / 0.55f);
                float headR = 0.088f * bl * s;
                // Rich dark brown sunflower seed disc facing slightly toward the viewer!
                emitSceneEllipsoid(eng, topX, topY + 0.02f * s, topZ + 0.02f * s,
                        headR * 0.92f, headR * 0.92f, headR * 0.52f, 1f, 0f, 0.32f, 0.18f, 0.08f);
                // 8 radiant bright golden-yellow sunflower petals fanning out around the seed center!
                for (int pt = 0; pt < 8; pt++) {
                    float pa = pt * 0.7854f + beat * 0.35f;
                    float px = topX + (float) Math.cos(pa) * headR * 1.28f;
                    float py = topY + 0.02f * s + (float) Math.sin(pa) * headR * 1.28f;
                    emitSceneEllipsoid(eng, px, py, topZ + 0.005f * s,
                            headR * 0.56f, headR * 0.56f, headR * 0.24f, 1f, 0f,
                            1.00f, (pt % 2 == 0) ? 0.84f : 0.74f, 0.08f);
                }
            }
        }
    }

    /** Emits Cyber Bot's LIVE Animated Changing CRT TV Screen Face (cycles Happy, Heart Eyes, Wink, Starry, Equalizer & Dizzy)! */
    private static void emitBotTvFace3D(ToonEngine3D eng, float[] hMat, float beat, float missTimer, boolean victory, float scale) {
        // Project local CRT screen coordinates (lx, ly, lz=0.160f) cleanly into world space via worldMat[B_HEAD]!
        float cyOff = 0.095f;
        float screenZ = 0.162f;
        int expr;
        if (missTimer > 0.12f) expr = 5; // Dizzy X X on miss!
        else if (victory) expr = 3;      // Starry Hype ★ ★ on victory!
        else expr = Math.abs((int) Math.floor(beat / 4.0f)) % 5; // Changes expression every 4 beats!

        float pulse = (float) Math.abs(Math.sin(beat * Math.PI));

        if (expr == 0) {
            // 0: SUPER HAPPY ^ ^ ARC EYES + BIG JOYFUL D-SMILE!
            for (int side = -1; side <= 1; side += 2) {
                float ex = side * 0.056f, ey = cyOff + 0.020f;
                emitTvScreenSeg(eng, hMat, ex - 0.026f, ey - 0.010f, ex, ey + 0.018f, screenZ, 0.0085f, 0.15f, 0.96f, 1.00f);
                emitTvScreenSeg(eng, hMat, ex, ey + 0.018f, ex + 0.026f, ey - 0.010f, screenZ, 0.0085f, 0.15f, 0.96f, 1.00f);
            }
            // Big glowing mint-cyan happy smile curve!
            emitTvScreenSeg(eng, hMat, -0.052f, cyOff - 0.028f, -0.022f, cyOff - 0.052f, screenZ, 0.009f, 0.20f, 1.00f, 0.72f);
            emitTvScreenSeg(eng, hMat, -0.022f, cyOff - 0.052f,  0.022f, cyOff - 0.052f, screenZ, 0.009f, 0.20f, 1.00f, 0.72f);
            emitTvScreenSeg(eng, hMat,  0.022f, cyOff - 0.052f,  0.052f, cyOff - 0.028f, screenZ, 0.009f, 0.20f, 1.00f, 0.72f);
        } else if (expr == 1) {
            // 1: CUTE HOT-PINK HEART EYES ♥ ♥ + CHEERFUL SMILE!
            for (int side = -1; side <= 1; side += 2) {
                float ex = side * 0.056f, ey = cyOff + 0.018f;
                float r = 0.024f + 0.006f * pulse;
                emitTvScreenQuad(eng, hMat, ex - r, ey, ex + r, ey + r * 0.8f, screenZ, 1.00f, 0.24f, 0.68f);
                emitTvScreenQuad(eng, hMat, ex - r * 0.65f, ey - r * 0.85f, ex + r * 0.65f, ey + 0.002f, screenZ, 1.00f, 0.24f, 0.68f);
            }
            emitTvScreenSeg(eng, hMat, -0.045f, cyOff - 0.032f, 0f, cyOff - 0.052f, screenZ, 0.0085f, 1.00f, 0.55f, 0.82f);
            emitTvScreenSeg(eng, hMat, 0f, cyOff - 0.052f, 0.045f, cyOff - 0.032f, screenZ, 0.0085f, 1.00f, 0.55f, 0.82f);
        } else if (expr == 2) {
            // 2: PLAYFUL WINK ;D (Left bright cyan square eye + Right crisp wink + wide grin!)
            emitTvScreenQuad(eng, hMat, -0.076f, cyOff - 0.002f, -0.036f, cyOff + 0.042f, screenZ, 0.15f, 0.96f, 1.00f);
            emitTvScreenQuad(eng, hMat, -0.068f, cyOff + 0.020f, -0.054f, cyOff + 0.034f, screenZ + 0.002f, 1.00f, 1.00f, 1.00f);
            emitTvScreenSeg(eng, hMat, 0.032f, cyOff + 0.024f, 0.078f, cyOff + 0.014f, screenZ, 0.009f, 0.15f, 0.96f, 1.00f);
            emitTvScreenSeg(eng, hMat, 0.032f, cyOff + 0.002f, 0.078f, cyOff + 0.014f, screenZ, 0.009f, 0.15f, 0.96f, 1.00f);
            emitTvScreenQuad(eng, hMat, -0.044f, cyOff - 0.056f, 0.044f, cyOff - 0.026f, screenZ, 0.25f, 1.00f, 0.72f);
        } else if (expr == 3) {
            // 3: STARRY HYPE ★ ★ GOLDEN STAR EYES + EXCITED :D!
            for (int side = -1; side <= 1; side += 2) {
                float ex = side * 0.056f, ey = cyOff + 0.020f;
                float r = 0.028f + 0.007f * pulse;
                emitTvScreenSeg(eng, hMat, ex - r, ey, ex + r, ey, screenZ, 0.0085f, 1.00f, 0.88f, 0.20f);
                emitTvScreenSeg(eng, hMat, ex, ey - r, ex, ey + r, screenZ, 0.0085f, 1.00f, 0.88f, 0.20f);
            }
            emitTvScreenQuad(eng, hMat, -0.036f, cyOff - 0.058f, 0.036f, cyOff - 0.024f, screenZ, 1.00f, 0.88f, 0.25f);
        } else if (expr == 4) {
            // 4: COOL CYBER EQUALIZER EYES + BOUNCING 5-BAR BEAT EQUALIZER MOUTH!
            emitTvScreenQuad(eng, hMat, -0.082f, cyOff + 0.010f, -0.026f, cyOff + 0.036f, screenZ, 0.05f, 0.96f, 1.00f);
            emitTvScreenQuad(eng, hMat,  0.026f, cyOff + 0.010f,  0.082f, cyOff + 0.036f, screenZ, 0.05f, 0.96f, 1.00f);
            for (int i = -2; i <= 2; i++) {
                float bh = 0.014f + 0.028f * (float) Math.abs(Math.sin(beat * Math.PI * 2.0 + i * 0.9));
                float bx = i * 0.026f;
                emitTvScreenQuad(eng, hMat, bx - 0.009f, cyOff - 0.056f, bx + 0.009f, cyOff - 0.056f + bh, screenZ, 0.20f, 1.00f, 0.65f);
            }
        } else {
            // 5: DIZZY X X ON MISS!
            for (int side = -1; side <= 1; side += 2) {
                float ex = side * 0.056f, ey = cyOff + 0.020f;
                emitTvScreenSeg(eng, hMat, ex - 0.024f, ey - 0.022f, ex + 0.024f, ey + 0.022f, screenZ, 0.008f, 1.00f, 0.28f, 0.42f);
                emitTvScreenSeg(eng, hMat, ex - 0.024f, ey + 0.022f, ex + 0.024f, ey - 0.022f, screenZ, 0.008f, 1.00f, 0.28f, 0.42f);
            }
            emitTvScreenSeg(eng, hMat, -0.042f, cyOff - 0.044f, 0.042f, cyOff - 0.044f, screenZ, 0.008f, 1.00f, 0.35f, 0.45f);
        }
    }

    private static void emitTvScreenQuad(ToonEngine3D eng, float[] m, float x0, float y0, float x1, float y1, float z,
                                         float r, float g, float b) {
        float wx0 = m[0]*x0 + m[1]*y0 + m[2]*z + m[3], wy0 = m[4]*x0 + m[5]*y0 + m[6]*z + m[7], wz0 = m[8]*x0 + m[9]*y0 + m[10]*z + m[11];
        float wx1 = m[0]*x1 + m[1]*y0 + m[2]*z + m[3], wy1 = m[4]*x1 + m[5]*y0 + m[6]*z + m[7], wz1 = m[8]*x1 + m[9]*y0 + m[10]*z + m[11];
        float wx2 = m[0]*x1 + m[1]*y1 + m[2]*z + m[3], wy2 = m[4]*x1 + m[5]*y1 + m[6]*z + m[7], wz2 = m[8]*x1 + m[9]*y1 + m[10]*z + m[11];
        float wx3 = m[0]*x0 + m[1]*y1 + m[2]*z + m[3], wy3 = m[4]*x0 + m[5]*y1 + m[6]*z + m[7], wz3 = m[8]*x0 + m[9]*y1 + m[10]*z + m[11];
        eng.addAuraQuad(wx0, wy0, wz0, wx1, wy1, wz1, wx2, wy2, wz2, wx3, wy3, wz3, r, g, b, 0.98f);
    }

    private static void emitTvScreenSeg(ToonEngine3D eng, float[] m, float ax, float ay, float bx, float by, float z, float hw,
                                        float r, float g, float b) {
        float dx = bx - ax, dy = by - ay;
        float len = (float) Math.hypot(dx, dy);
        if (len < 1e-5f) return;
        float nx = -dy / len * hw, ny = dx / len * hw;
        float x0 = ax - nx, y0 = ay - ny, x1 = ax + nx, y1 = ay + ny;
        float x2 = bx + nx, y2 = by + ny, x3 = bx - nx, y3 = by - ny;
        float wx0 = m[0]*x0 + m[1]*y0 + m[2]*z + m[3], wy0 = m[4]*x0 + m[5]*y0 + m[6]*z + m[7], wz0 = m[8]*x0 + m[9]*y0 + m[10]*z + m[11];
        float wx1 = m[0]*x1 + m[1]*y1 + m[2]*z + m[3], wy1 = m[4]*x1 + m[5]*y1 + m[6]*z + m[7], wz1 = m[8]*x1 + m[9]*y1 + m[10]*z + m[11];
        float wx2 = m[0]*x2 + m[1]*y2 + m[2]*z + m[3], wy2 = m[4]*x2 + m[5]*y2 + m[6]*z + m[7], wz2 = m[8]*x2 + m[9]*y2 + m[10]*z + m[11];
        float wx3 = m[0]*x3 + m[1]*y3 + m[2]*z + m[3], wy3 = m[4]*x3 + m[5]*y3 + m[6]*z + m[7], wz3 = m[8]*x3 + m[9]*y3 + m[10]*z + m[11];
        eng.addAuraQuad(wx0, wy0, wz0, wx1, wy1, wz1, wx2, wy2, wz2, wx3, wy3, wz3, r, g, b, 0.98f);
    }

    private static void emitOrientedBar(ToonEngine3D eng,
                                        float ax, float ay, float az, float bx, float by, float bz,
                                        float sx, float sy, float sz, float nx, float ny, float nz,
                                        float hw, float ht, float r, float g, float b) {
        float a0x = ax - sx * hw - nx * ht, a0y = ay - sy * hw - ny * ht, a0z = az - sz * hw - nz * ht;
        float a1x = ax + sx * hw - nx * ht, a1y = ay + sy * hw - ny * ht, a1z = az + sz * hw - nz * ht;
        float a2x = ax + sx * hw + nx * ht, a2y = ay + sy * hw + ny * ht, a2z = az + sz * hw + nz * ht;
        float a3x = ax - sx * hw + nx * ht, a3y = ay - sy * hw + ny * ht, a3z = az - sz * hw + nz * ht;

        float b0x = bx - sx * hw - nx * ht, b0y = by - sy * hw - ny * ht, b0z = bz - sz * hw - nz * ht;
        float b1x = bx + sx * hw - nx * ht, b1y = by + sy * hw - ny * ht, b1z = bz + sz * hw - nz * ht;
        float b2x = bx + sx * hw + nx * ht, b2y = by + sy * hw + ny * ht, b2z = bz + sz * hw + nz * ht;
        float b3x = bx - sx * hw + nx * ht, b3y = by - sy * hw + ny * ht, b3z = bz - sz * hw + nz * ht;

        eng.addSceneQuadFlat(a0x, a0y, a0z, a1x, a1y, a1z, b1x, b1y, b1z, b0x, b0y, b0z, r * 0.85f, g * 0.85f, b * 0.85f, 1.0f);
        eng.addSceneQuadFlat(a1x, a1y, a1z, a2x, a2y, a2z, b2x, b2y, b2z, b1x, b1y, b1z, r, g, b, 1.0f);
        eng.addSceneQuadFlat(a2x, a2y, a2z, a3x, a3y, a3z, b3x, b3y, b3z, b2x, b2y, b2z, r, g, b, 1.0f);
        eng.addSceneQuadFlat(a3x, a3y, a3z, a0x, a0y, a0z, b0x, b0y, b0z, b3x, b3y, b3z, r * 0.88f, g * 0.88f, b * 0.88f, 1.0f);
    }

    /** Emits a crisp miniature 3D Space Shuttle Orbiter (with optional orange External Tank, twin white SRBs & fiery rocket exhaust plume!) */
    private static void emitSpaceShuttleModel3D(ToonEngine3D eng, float sx, float sy, float sz,
                                                float dirX, float dirY, float dirZ, float s,
                                                boolean withBoosters, float flameStrength, float beat) {
        // Build orthonormal shuttle basis: F = forward nose axis, U = dorsal tail axis, R = wing span axis
        float fLen = (float) Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
        if (fLen < 1e-4f) { dirX = 0f; dirY = 1f; dirZ = 0f; fLen = 1f; }
        float fx = dirX / fLen, fy = dirY / fLen, fz = dirZ / fLen;
        // Reference up vector not parallel to F
        float refX = (Math.abs(fy) > 0.85f) ? 0f : 0f;
        float refY = (Math.abs(fy) > 0.85f) ? 0f : 1f;
        float refZ = (Math.abs(fy) > 0.85f) ? 1f : 0f;
        // R = normalize(F x ref)
        float rx = fy * refZ - fz * refY;
        float ry = fz * refX - fx * refZ;
        float rz = fx * refY - fy * refX;
        float rLen = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
        if (rLen < 1e-4f) { rx = 1f; ry = 0f; rz = 0f; rLen = 1f; }
        rx /= rLen; ry /= rLen; rz /= rLen;
        // U = R x F
        float ux = ry * fz - rz * fy;
        float uy = rz * fx - rx * fz;
        float uz = rx * fy - ry * fx;

        // 1. White Orbiter Cylindrical Fuselage + Tapered Nose + Black Thermal Nosecap!
        float tailX = sx - fx * (0.20f * s), tailY = sy - fy * (0.20f * s), tailZ = sz - fz * (0.20f * s);
        float noseMidX = sx + fx * (0.14f * s), noseMidY = sy + fy * (0.14f * s), noseMidZ = sz + fz * (0.14f * s);
        float noseTipX = sx + fx * (0.26f * s), noseTipY = sy + fy * (0.26f * s), noseTipZ = sz + fz * (0.26f * s);
        emitSceneTaperedSeg(eng, tailX, tailY, tailZ, noseMidX, noseMidY, noseMidZ, 0.056f * s, 0.052f * s, 8, 0.96f, 0.97f, 0.99f);
        emitSceneTaperedSeg(eng, noseMidX, noseMidY, noseMidZ, noseTipX, noseTipY, noseTipZ, 0.052f * s, 0.016f * s, 8, 0.94f, 0.95f, 0.98f);
        // Black heat-shield nosecone tip + dark cockpit windshield windows!
        emitSceneTaperedSeg(eng, sx + fx * (0.23f * s), sy + fy * (0.23f * s), sz + fz * (0.23f * s),
                sx + fx * (0.275f * s), sy + fy * (0.275f * s), sz + fz * (0.275f * s), 0.022f * s, 0.005f * s, 7, 0.12f, 0.14f, 0.18f);
        // Cockpit windshield band
        float ckX = sx + fx * (0.145f * s) + ux * (0.042f * s);
        float ckY = sy + fy * (0.145f * s) + uy * (0.042f * s);
        float ckZ = sz + fz * (0.145f * s) + uz * (0.042f * s);
        emitSceneTaperedSeg(eng, ckX - rx * (0.026f * s), ckY - ry * (0.026f * s), ckZ - rz * (0.026f * s),
                ckX + rx * (0.026f * s), ckY + ry * (0.026f * s), ckZ + rz * (0.026f * s), 0.014f * s, 0.014f * s, 6, 0.08f, 0.10f, 0.16f);

        // 2. Iconic Swept Delta Wings (white top + dark black thermal leading edge!)
        for (int side = -1; side <= 1; side += 2) {
            float wr0x = sx + fx * (0.04f * s) + rx * (side * 0.042f * s) - ux * (0.016f * s);
            float wr0y = sy + fy * (0.04f * s) + ry * (side * 0.042f * s) - uy * (0.016f * s);
            float wr0z = sz + fz * (0.04f * s) + rz * (side * 0.042f * s) - uz * (0.016f * s);
            float wr1x = sx - fx * (0.19f * s) + rx * (side * 0.042f * s) - ux * (0.016f * s);
            float wr1y = sy - fy * (0.19f * s) + ry * (side * 0.042f * s) - uy * (0.016f * s);
            float wr1z = sz - fz * (0.19f * s) + rz * (side * 0.042f * s) - uz * (0.016f * s);
            float wTipX = sx - fx * (0.17f * s) + rx * (side * 0.22f * s) - ux * (0.018f * s);
            float wTipY = sy - fy * (0.17f * s) + ry * (side * 0.22f * s) - uy * (0.018f * s);
            float wTipZ = sz - fz * (0.17f * s) + rz * (side * 0.22f * s) - uz * (0.018f * s);
            // Upper white delta wing triangle & lower black thermal belly triangle!
            eng.addSceneTri(wr0x, wr0y, wr0z, ux, uy, uz, wr1x, wr1y, wr1z, ux, uy, uz, wTipX, wTipY, wTipZ, ux, uy, uz, 0.95f, 0.96f, 0.99f, 1.0f);
            eng.addSceneTri(wr0x, wr0y, wr0z, -ux, -uy, -uz, wTipX, wTipY, wTipZ, -ux, -uy, -uz, wr1x, wr1y, wr1z, -ux, -uy, -uz, 0.14f, 0.15f, 0.20f, 1.0f);
            // Crisp dark leading edge trim tube
            emitSceneTaperedSeg(eng, wr0x, wr0y, wr0z, wTipX, wTipY, wTipZ, 0.012f * s, 0.008f * s, 5, 0.14f, 0.16f, 0.22f);
        }

        // 3. Tall Swept Vertical Tail Fin (double-sided!)
        float tf0x = sx - fx * (0.09f * s) + ux * (0.045f * s);
        float tf0y = sy - fy * (0.09f * s) + uy * (0.045f * s);
        float tf0z = sz - fz * (0.09f * s) + uz * (0.045f * s);
        float tf1x = sx - fx * (0.20f * s) + ux * (0.045f * s);
        float tf1y = sy - fy * (0.20f * s) + uy * (0.045f * s);
        float tf1z = sz - fz * (0.20f * s) + uz * (0.045f * s);
        float tfTopX = sx - fx * (0.22f * s) + ux * (0.185f * s);
        float tfTopY = sy - fy * (0.22f * s) + uy * (0.185f * s);
        float tfTopZ = sz - fz * (0.22f * s) + uz * (0.185f * s);
        eng.addSceneTri(tf0x, tf0y, tf0z, rx, ry, rz, tf1x, tf1y, tf1z, rx, ry, rz, tfTopX, tfTopY, tfTopZ, rx, ry, rz, 0.96f, 0.97f, 0.99f, 1.0f);
        eng.addSceneTri(tf0x, tf0y, tf0z, -rx, -ry, -rz, tfTopX, tfTopY, tfTopZ, -rx, -ry, -rz, tf1x, tf1y, tf1z, -rx, -ry, -rz, 0.92f, 0.94f, 0.98f, 1.0f);

        // 4. Optional Iconic Rust-Orange External Fuel Tank + Twin White Solid Rocket Boosters during Liftoff!
        if (withBoosters) {
            float etOff = -0.092f * s;
            float et0x = sx - fx * (0.21f * s) + ux * etOff, et0y = sy - fy * (0.21f * s) + uy * etOff, et0z = sz - fz * (0.21f * s) + uz * etOff;
            float et1x = sx + fx * (0.24f * s) + ux * etOff, et1y = sy + fy * (0.24f * s) + uy * etOff, et1z = sz + fz * (0.24f * s) + uz * etOff;
            float etTipX = sx + fx * (0.33f * s) + ux * etOff, etTipY = sy + fy * (0.33f * s) + uy * etOff, etTipZ = sz + fz * (0.33f * s) + uz * etOff;
            emitSceneTaperedSeg(eng, et0x, et0y, et0z, et1x, et1y, et1z, 0.052f * s, 0.052f * s, 8, 0.88f, 0.36f, 0.12f);
            emitSceneTaperedSeg(eng, et1x, et1y, et1z, etTipX, etTipY, etTipZ, 0.052f * s, 0.008f * s, 8, 0.86f, 0.34f, 0.10f);
            for (int side = -1; side <= 1; side += 2) {
                float bx = ux * etOff + rx * (side * 0.082f * s);
                float by = uy * etOff + ry * (side * 0.082f * s);
                float bz = uz * etOff + rz * (side * 0.082f * s);
                emitSceneTaperedSeg(eng, sx - fx * (0.24f * s) + bx, sy - fy * (0.24f * s) + by, sz - fz * (0.24f * s) + bz,
                        sx + fx * (0.22f * s) + bx, sy + fy * (0.22f * s) + by, sz + fz * (0.22f * s) + bz,
                        0.025f * s, 0.023f * s, 7, 0.95f, 0.96f, 0.98f);
                emitSceneTaperedSeg(eng, sx + fx * (0.22f * s) + bx, sy + fy * (0.22f * s) + by, sz + fz * (0.22f * s) + bz,
                        sx + fx * (0.28f * s) + bx, sy + fy * (0.28f * s) + by, sz + fz * (0.28f * s) + bz,
                        0.023f * s, 0.004f * s, 6, 0.85f, 0.20f, 0.16f); // Red SRB nose tips!
            }
        }

        // 5. Blazing Fiery Orange/Yellow/White Rocket Exhaust Plume!
        if (flameStrength > 0.05f) {
            float flick = 0.82f + 0.36f * (float) Math.abs(Math.sin(beat * 26.0f));
            float fLenOut = (0.34f * flameStrength * flick) * s;
            float e0x = sx - fx * (0.21f * s), e0y = sy - fy * (0.21f * s), e0z = sz - fz * (0.21f * s);
            float e1x = e0x - fx * fLenOut, e1y = e0y - fy * fLenOut, e1z = e0z - fz * fLenOut;
            // Bright white-yellow inner core + fiery orange outer cone!
            emitSceneTaperedSeg(eng, e0x, e0y, e0z, e0x - fx * (fLenOut * 0.62f), e0y - fy * (fLenOut * 0.62f), e0z - fz * (fLenOut * 0.62f),
                    0.044f * s, 0.008f * s, 7, 1.00f, 0.95f, 0.55f);
            emitSceneTaperedSeg(eng, e0x, e0y, e0z, e1x, e1y, e1z,
                    0.064f * s * flameStrength, 0.006f * s, 8, 1.00f, 0.44f, 0.08f);
            // Glowing stardust sparks trailing behind the rocket engines
            for (int k = 0; k < 5; k++) {
                float kf = (k + 0.5f) / 5f;
                float jx = (float) Math.sin(beat * 18f + k * 2.1f) * 0.05f * s;
                float jz = (float) Math.cos(beat * 15f + k * 1.7f) * 0.05f * s;
                emitStar4(eng, e0x - fx * (fLenOut * (0.4f + kf * 1.2f)) + jx,
                        e0y - fy * (fLenOut * (0.4f + kf * 1.2f)),
                        e0z - fz * (fLenOut * (0.4f + kf * 1.2f)) + jz,
                        0.036f * s * (1f - kf * 0.5f), 1.0f, 0.72f, 0.22f, 0.90f);
            }
        }
    }

    /** Astronaut Solo Special: Low-Gravity Anti-Gravity Glow + 3D Space Shuttle Liftoff, Overhead Orbit Loop & Rocket Blastoff!! */
    private static void emitAstroShuttle3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                           float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Pulsing Cyan/White Low-Gravity Anti-Gravity Ring glowing on the stage floor under Astronaut!
        float ringA = (float) Math.sin(Math.min(1f, spPhase * 1.15f) * Math.PI);
        for (int r = 0; r < 2; r++) {
            float rad = (0.58f + r * 0.26f + 0.05f * (float) Math.sin(beat * 6f + r)) * s;
            int segs = 22;
            for (int i = 0; i < segs; i++) {
                float a0 = (float) (i * Math.PI * 2.0 / segs);
                float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                float rIn = rad - 0.032f * s;
                eng.addAuraQuad(
                        posX + (float) Math.cos(a0) * rIn, posY + 0.025f, posZ + (float) Math.sin(a0) * rIn,
                        posX + (float) Math.cos(a0) * rad, posY + 0.025f, posZ + (float) Math.sin(a0) * rad,
                        posX + (float) Math.cos(a1) * rad, posY + 0.025f, posZ + (float) Math.sin(a1) * rad,
                        posX + (float) Math.cos(a1) * rIn, posY + 0.025f, posZ + (float) Math.sin(a1) * rIn,
                        0.32f, 0.92f, 1.00f, 0.65f * ringA);
            }
        }
        // Rising floating zero-G stardust motes!
        for (int i = 0; i < 10; i++) {
            float ang = i * 0.628f + beat * 1.1f;
            float my = ((beat * 0.45f + i * 0.19f) % 1.0f) * 2.1f * s;
            float mr = (0.42f + (i % 3) * 0.24f) * s;
            emitStar4(eng, posX + (float) Math.cos(ang) * mr, posY + my, posZ + (float) Math.sin(ang) * mr,
                    0.028f * s, 0.55f, 0.95f, 1.0f, 0.85f * ringA);
        }

        // 2. Sculpted 3D Space Shuttle Trajectory:
        //   0.00..0.34: Vertical Liftoff right beside Astronaut with orange External Tank, twin SRBs & billowing white launchpad smoke!
        //   0.34..0.84: Sleek Orbiter loops gracefully 360° in orbit right around & over the floating Astronaut!
        //   0.84..1.00: Blasts skyward into deep space!
        float sx, sy, sz, dx, dy, dz;
        boolean withBoosters;
        float flame;
        if (spPhase < 0.34f) {
            float lt = spPhase / 0.34f;
            float lift = lt * lt; // Authentic accelerating rocket liftoff!
            sx = posX + 0.72f * s;
            sy = posY + (0.28f + lift * 1.65f) * s;
            sz = posZ + 0.12f * s;
            dx = -0.15f * lt; dy = 1.0f; dz = 0f;
            withBoosters = true;
            flame = 0.65f + 0.75f * lt;
            // Billowing white rocket launchpad exhaust smoke clouds at the base!
            int puffs = 10;
            for (int k = 0; k < puffs; k++) {
                float pa = k * (float) (Math.PI * 2.0 / puffs) + lt * 1.5f;
                float pr = (0.14f + lt * 0.42f + (k % 3) * 0.08f) * s;
                float py = posY + (0.08f + (k % 2) * 0.10f + lt * 0.14f) * s;
                float puffR = (0.11f + lt * 0.08f) * (1f - lt * 0.35f) * s;
                emitSceneEllipsoid(eng, posX + 0.72f * s + (float) Math.cos(pa) * pr, py, posZ + 0.12f * s + (float) Math.sin(pa) * pr,
                        puffR, puffR * 0.72f, puffR, 1f, 0f, 0.92f, 0.94f, 0.97f);
            }
        } else if (spPhase < 0.84f) {
            float ot = (spPhase - 0.34f) / 0.50f;
            float ang = ot * (float) (Math.PI * 2.0);
            float rad = 0.86f * s;
            sx = posX + (float) Math.cos(ang) * rad;
            sy = posY + (1.78f + 0.28f * (float) Math.sin(ang * 2f)) * s;
            sz = posZ + (float) Math.sin(ang) * rad;
            // Tangent velocity direction around orbit
            dx = -(float) Math.sin(ang);
            dy = 0.22f * (float) Math.cos(ang * 2f);
            dz = (float) Math.cos(ang);
            withBoosters = false;
            flame = 0.85f;
        } else {
            float et = (spPhase - 0.84f) / 0.16f;
            sx = posX + (0.86f - et * 0.40f) * s;
            sy = posY + (1.78f + et * 2.25f) * s;
            sz = posZ - et * 0.65f * s;
            dx = -0.18f; dy = 1.0f; dz = -0.25f;
            withBoosters = false;
            flame = 1.30f;
        }
        emitSpaceShuttleModel3D(eng, sx, sy, sz, dx, dy, dz, s * 1.15f, withBoosters, flame, beat);
    }

    /** Astronaut Crowd Special: Expanding Cyan Anti-Gravity Field + Weightless Floating Real Crowd Fan + Orbiting Mini Space Shuttle!! */
    private static void emitAstroZeroG3D(ToonEngine3D eng, float posX, float posY, float posZ,
                                         float beat, float spPhase, float scale) {
        float s = scale;
        // 1. Real Modeled Club Crowd Member floating in hilarious weightless Zero-G right beside Astronaut!
        emitRealCrowdActorForSpecial(eng, DanceChoreography.SPECIAL_ASTRO_ZEROG, posX, posY, posZ, beat, spPhase, s);

        // 2. Pulsing Cyan/Electric-Blue Low-Gravity Anti-Gravity Field Rings across the dance floor!
        if (spPhase >= 0.14f && spPhase <= 0.88f) {
            float f = (spPhase - 0.14f) / 0.74f;
            float alpha = (float) Math.sin(f * Math.PI);
            float midX = posX - 0.36f * s;
            for (int ring = 0; ring < 3; ring++) {
                float prog = ((beat * 0.65f + ring * 0.33f) % 1.0f);
                float rad = (0.45f + prog * 1.15f) * s;
                float ry = posY + 0.03f + prog * 1.45f * s;
                int segs = 22;
                for (int i = 0; i < segs; i++) {
                    float a0 = (float) (i * Math.PI * 2.0 / segs);
                    float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
                    float rIn = rad - 0.028f * s;
                    eng.addAuraQuad(
                            midX + (float) Math.cos(a0) * rIn, ry, posZ + (float) Math.sin(a0) * rIn,
                            midX + (float) Math.cos(a0) * rad, ry, posZ + (float) Math.sin(a0) * rad,
                            midX + (float) Math.cos(a1) * rad, ry, posZ + (float) Math.sin(a1) * rad,
                            midX + (float) Math.cos(a1) * rIn, ry, posZ + (float) Math.sin(a1) * rIn,
                            0.25f, 0.90f, 1.00f, 0.55f * alpha * (1f - prog * 0.6f));
                }
            }
            // Cute orbiting miniature 3D Space Shuttle circling both floating dancers in Zero-G!
            float ang = f * (float) (Math.PI * 3.0);
            float orad = 1.08f * s;
            float sx = midX + (float) Math.cos(ang) * orad;
            float sy = posY + (1.35f + 0.32f * (float) Math.sin(ang * 1.5f)) * s;
            float sz = posZ + (float) Math.sin(ang) * orad;
            emitSpaceShuttleModel3D(eng, sx, sy, sz, -(float) Math.sin(ang), 0.18f * (float) Math.cos(ang * 1.5f), (float) Math.cos(ang),
                    s * 0.88f, false, 0.72f, beat);
        }
    }

    /** Emits a smooth 3D tapered cylinder/cone segment between (x0,y0,z0) and (x1,y1,z1) for pointed ears, whiskers, legs & sinuous tails! */
    private static void emitSceneTaperedSeg(ToonEngine3D eng,
                                            float x0, float y0, float z0,
                                            float x1, float y1, float z1,
                                            float r0, float r1, int sides,
                                            float r, float g, float b) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1e-5f) return;
        float ax = dx / len, ay = dy / len, az = dz / len;
        // Build orthonormal basis (u, v) perpendicular to segment axis
        float refX = (Math.abs(ay) < 0.9f) ? 0f : 1f;
        float refY = (Math.abs(ay) < 0.9f) ? 1f : 0f;
        float refZ = 0f;
        float ux = ay * refZ - az * refY;
        float uy = az * refX - ax * refZ;
        float uz = ax * refY - ay * refX;
        float uLen = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (uLen < 1e-5f) return;
        ux /= uLen; uy /= uLen; uz /= uLen;
        float vx = ay * uz - az * uy;
        float vy = az * ux - ax * uz;
        float vz = ax * uy - ay * ux;

        for (int i = 0; i < sides; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / sides);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / sides);
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float nx0 = ux * c0 + vx * s0, ny0 = uy * c0 + vy * s0, nz0 = uz * c0 + vz * s0;
            float nx1 = ux * c1 + vx * s1, ny1 = uy * c1 + vy * s1, nz1 = uz * c1 + vz * s1;
            float p00x = x0 + nx0 * r0, p00y = y0 + ny0 * r0, p00z = z0 + nz0 * r0;
            float p01x = x0 + nx1 * r0, p01y = y0 + ny1 * r0, p01z = z0 + nz1 * r0;
            float p10x = x1 + nx0 * r1, p10y = y1 + ny0 * r1, p10z = z1 + nz0 * r1;
            float p11x = x1 + nx1 * r1, p11y = y1 + ny1 * r1, p11z = z1 + nz1 * r1;
            eng.addSceneTri(p00x, p00y, p00z, nx0, ny0, nz0,
                    p01x, p01y, p01z, nx1, ny1, nz1,
                    p11x, p11y, p11z, nx1, ny1, nz1, r, g, b, 1.0f);
            eng.addSceneTri(p00x, p00y, p00z, nx0, ny0, nz0,
                    p11x, p11y, p11z, nx1, ny1, nz1,
                    p10x, p10y, p10z, nx0, ny0, nz0, r, g, b, 1.0f);
        }
    }

    private static void emitSceneEllipsoid(ToonEngine3D eng, float cx, float cy, float cz,
                                           float rx, float ry, float rz, float cosY, float sinY,
                                           float r, float g, float b) {
        int lon = 8, lat = 5;
        for (int i = 0; i < lat; i++) {
            float p0 = (float) (i * Math.PI / lat), p1 = (float) ((i + 1) * Math.PI / lat);
            float sp0 = (float) Math.sin(p0), cp0 = (float) Math.cos(p0);
            float sp1 = (float) Math.sin(p1), cp1 = (float) Math.cos(p1);
            for (int j = 0; j < lon; j++) {
                float t0 = (float) (j * Math.PI * 2.0 / lon), t1 = (float) ((j + 1) * Math.PI * 2.0 / lon);
                float st0 = (float) Math.sin(t0), ct0 = (float) Math.cos(t0);
                float st1 = (float) Math.sin(t1), ct1 = (float) Math.cos(t1);
                // Local ellipsoid points rotated by (cosY, sinY) around Y
                float lx00 = rx * sp0 * st0, ly00 = ry * cp0, lz00 = rz * sp0 * ct0;
                float lx10 = rx * sp0 * st1, ly10 = ry * cp0, lz10 = rz * sp0 * ct1;
                float lx11 = rx * sp1 * st1, ly11 = ry * cp1, lz11 = rz * sp1 * ct1;
                float lx01 = rx * sp1 * st0, ly01 = ry * cp1, lz01 = rz * sp1 * ct0;
                float x00 = cx + lx00 * cosY + lz00 * sinY, z00 = cz - lx00 * sinY + lz00 * cosY;
                float x10 = cx + lx10 * cosY + lz10 * sinY, z10 = cz - lx10 * sinY + lz10 * cosY;
                float x11 = cx + lx11 * cosY + lz11 * sinY, z11 = cz - lx11 * sinY + lz11 * cosY;
                float x01 = cx + lx01 * cosY + lz01 * sinY, z01 = cz - lx01 * sinY + lz01 * cosY;
                float nx00 = sp0 * st0 * cosY + sp0 * ct0 * sinY, nz00 = -sp0 * st0 * sinY + sp0 * ct0 * cosY;
                float nx10 = sp0 * st1 * cosY + sp0 * ct1 * sinY, nz10 = -sp0 * st1 * sinY + sp0 * ct1 * cosY;
                float nx11 = sp1 * st1 * cosY + sp1 * ct1 * sinY, nz11 = -sp1 * st1 * sinY + sp1 * ct1 * cosY;
                float nx01 = sp1 * st0 * cosY + sp1 * ct0 * sinY, nz01 = -sp1 * st0 * sinY + sp1 * ct0 * cosY;
                if (i > 0) {
                    eng.addSceneTri(x00, cy + ly00, z00, nx00, cp0, nz00,
                            x11, cy + ly11, z11, nx11, cp1, nz11,
                            x10, cy + ly10, z10, nx10, cp0, nz10, r, g, b, 1.0f);
                }
                if (i < lat - 1) {
                    eng.addSceneTri(x00, cy + ly00, z00, nx00, cp0, nz00,
                            x01, cy + ly01, z01, nx01, cp1, nz01,
                            x11, cy + ly11, z11, nx11, cp1, nz11, r, g, b, 1.0f);
                }
            }
        }
    }

    // =========================================================================
    //  UNIVERSAL MESH BUILDER FOR ALL 9 BASES & ALL CUSTOMIZATION PIECES
    // =========================================================================

    private static SkinnedMesh buildMeshFor(CharacterModel cm, boolean lod) {
        lodBuild = lod;
        try {
            boolean femaleProp = cm.isFemaleProportions();
            boolean isCorgiMesh = (cm.faceIdx == 30 || cm.outfitIdx == 37);
            boolean isGingyMesh = (cm.faceIdx == 31 || cm.outfitIdx == 38);
            boolean isTimothyMesh = (cm.faceIdx == 32 || cm.outfitIdx == 39);
            boolean isWerewolfMesh = (cm.faceIdx == 18 || cm.outfitIdx == 24);
            boolean isDuckMesh  = (cm.base == CharacterModel.BASE_DUCK && !isWerewolfMesh);
            boolean isBunnyMesh = (cm.base == CharacterModel.BASE_BUNNY && !isWerewolfMesh);
            boolean isFoxMesh   = (cm.base == CharacterModel.BASE_FOX && !isCorgiMesh && !isWerewolfMesh);
            SkinnedMesh m = new SkinnedMesh(femaleProp, isCorgiMesh, isGingyMesh, isTimothyMesh, isDuckMesh, isBunnyMesh, isFoxMesh, isWerewolfMesh);

            buildTorsoPelvisNeck(m, cm, femaleProp);
            if (!m.isDuck && !m.isBunny && !m.isTimothy && (cm.bottomsIdx == 1 || cm.bottomsIdx == 7)) buildSkirt(m, cm.bottomsIdx == 7);
            if (!m.isDuck && cm.outfitIdx == 18) buildSantaCoatHem(m);
            if (!m.isDuck && (cm.outfitIdx == 19 || cm.outfitIdx == 31)) buildKarateBlackBelt(m);
            if (!m.isDuck && cm.outfitIdx == 20) buildKnightArmorDetails(m);
            if (!m.isDuck && cm.outfitIdx == 22) buildGhostSheetCloak(m);
            if (!m.isDuck && cm.outfitIdx == 25) buildSwoleMuscles(m);
            if (!m.isDuck && cm.outfitIdx == 26) buildDudeBathrobe(m);
            if (!m.isDuck && cm.outfitIdx == 29) buildWizardRobeSkirt(m);
            if (!m.isDuck && cm.outfitIdx == 33) buildFootballShoulderPads(m);
            if (!m.isDuck && cm.outfitIdx == 35) buildHotdogCostume(m);
            if (!m.isDuck && cm.outfitIdx == 36) buildSnowmanBody(m);
            if (!m.isDuck && cm.outfitIdx == 41) buildAstronautSuitDetails(m);
            if (cm.outfitIdx == 37 || cm.faceIdx == 30) buildCorgiDetails(m);
            if (m.isWerewolf) buildWerewolfBeastDetails(m);
            buildLeg(m, cm, -1f, B_L_THIGH, B_L_SHIN, B_L_FOOT, femaleProp);
            buildLeg(m, cm,  1f, B_R_THIGH, B_R_SHIN, B_R_FOOT, femaleProp);
            buildArmAndHand(m, cm, -1f, B_L_UARM, B_L_FARM, B_L_HAND, femaleProp, 0f, 0f);
            buildArmAndHand(m, cm,  1f, B_R_UARM, B_R_FARM, B_R_HAND, femaleProp, 0f, 0f);
            if (m.isTimothy) {
                // Timothy's matching second pair of sculpted segmented insect arms rigged to dedicated lower-torso bones (B_*_UARM2..HAND2)!
                buildArmAndHand(m, cm, -1f, B_L_UARM2, B_L_FARM2, B_L_HAND2, femaleProp, 0f, 0f);
                buildArmAndHand(m, cm,  1f, B_R_UARM2, B_R_FARM2, B_R_HAND2, femaleProp, 0f, 0f);
            }
            buildHeadAndSpecies(m, cm, femaleProp);
            buildHairStyle(m, cm);
            buildHeadgear(m, cm);
            buildBackFlair(m, cm);
            buildSpeciesTail(m, cm);

            m.computeSmoothNormals();
            return m;
        } finally {
            lodBuild = false;
        }
    }

    private static void buildTorsoPelvisNeck(SkinnedMesh m, CharacterModel cm, boolean femaleProp) {
        if (m.isCorgi) {
            // Authentic Upright Standing Pembroke Welsh Corgi Long Cylindrical Bread-Loaf Torso (NO skinny human waist, NO bell/diaper bulge!)
            float[] ys = {
                    0.260f, 0.310f, 0.370f, 0.435f, 0.505f,
                    0.575f, 0.645f, 0.715f, 0.785f, 0.850f,
                    0.905f, 0.945f, 0.980f, 1.010f, 1.035f,
                    1.060f, 1.085f, 1.115f, 1.145f
            };
            float[] cz = {
                    -0.014f, -0.012f, -0.008f, -0.004f,  0.000f,
                     0.004f,  0.008f,  0.014f,  0.020f,  0.024f,
                     0.022f,  0.018f,  0.014f,  0.010f,  0.008f,
                     0.006f,  0.006f,  0.006f,  0.006f
            };
            float[] rx = {
                    0.185f, 0.214f, 0.224f, 0.226f, 0.224f,
                    0.222f, 0.220f, 0.218f, 0.216f, 0.212f,
                    0.204f, 0.194f, 0.182f, 0.168f, 0.156f,
                    0.146f, 0.138f, 0.132f, 0.126f
            };
            float[] rFront = {
                    0.155f, 0.182f, 0.196f, 0.202f, 0.202f,
                    0.200f, 0.202f, 0.208f, 0.214f, 0.214f,
                    0.206f, 0.194f, 0.178f, 0.164f, 0.152f,
                    0.142f, 0.134f, 0.128f, 0.122f
            };
            float[] rBack = {
                    0.168f, 0.196f, 0.208f, 0.208f, 0.204f,
                    0.198f, 0.194f, 0.190f, 0.186f, 0.182f,
                    0.176f, 0.168f, 0.160f, 0.150f, 0.142f,
                    0.134f, 0.128f, 0.124f, 0.118f
            };
            float[] vs = {
                    0.494f, 0.468f, 0.440f, 0.412f, 0.384f,
                    0.354f, 0.320f, 0.285f, 0.250f, 0.218f,
                    0.192f, 0.168f, 0.122f, 0.094f, 0.072f,
                    0.056f, 0.040f, 0.022f, 0.008f
            };
            int sides = lodBuild ? 10 : 26;
            int step = lodBuild ? 2 : 1;
            int rings = (ys.length - 1) / step + 1;
            int[][] grid = new int[rings][sides + 1];
            for (int ri = 0; ri < rings; ri++) {
                int r = Math.min(ys.length - 1, ri * step);
                float y = ys[r];
                int bA, bB; float wA, wB;
                if (y <= 0.48f)      { bA = B_PELVIS; bB = B_SPINE; float t = clamp01((y - 0.36f) / 0.12f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else if (y <= 0.72f) { bA = B_SPINE;  bB = B_CHEST; float t = clamp01((y - 0.48f) / 0.24f); wA = 1f - t; wB = t; }
                else if (y <= 0.98f) { bA = B_CHEST;  bB = B_NECK;  float t = clamp01((y - 0.88f) / 0.10f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else                 { bA = B_NECK;   bB = B_HEAD;  float t = clamp01((y - 0.98f) / 0.14f); wA = 1f - t; wB = t; }
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                    float rz = (cs >= 0f) ? rFront[r] : rBack[r];
                    grid[ri][s] = m.addVert(rx[r] * sn, y, cz[r] + rz * cs, 0.505f + frac * 0.490f, vs[r], 0.65f, 0.14f, bA, wA, bB, wB);
                }
                m.addSeamPair(grid[ri][0], grid[ri][sides]);
            }
            for (int r = 0; r < rings - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(grid[r][s], grid[r][s + 1], grid[r + 1][s + 1]);
                    m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r + 1][s]);
                }
            }
            int cBot = m.addVert(0f, ys[0] - 0.015f, cz[0], 0.75f, 0.494f, 0.60f, 0.14f, B_PELVIS, 1f, B_PELVIS, 0f);
            for (int s = 0; s < sides; s++) m.addTri(cBot, grid[0][s + 1], grid[0][s]);
            return;
        }
        if (m.isGingy) {
            // Authentic Chunky Thick-Baked 3D Gingerbread Cookie Torso (smooth flat-ish cookie front/back + beveled rounded biscuit edges!)
            float[] ys = {
                    0.465f, 0.515f, 0.575f, 0.640f, 0.705f,
                    0.770f, 0.835f, 0.900f, 0.955f, 0.995f,
                    1.030f, 1.060f, 1.090f, 1.120f
            };
            float[] rx = {
                    0.186f, 0.198f, 0.200f, 0.198f, 0.196f,
                    0.198f, 0.202f, 0.206f, 0.200f, 0.182f,
                    0.155f, 0.132f, 0.118f, 0.110f
            };
            float[] rz = {
                    0.072f, 0.082f, 0.084f, 0.084f, 0.084f,
                    0.084f, 0.084f, 0.082f, 0.080f, 0.078f,
                    0.074f, 0.070f, 0.068f, 0.065f
            };
            float[] vs = {
                    0.492f, 0.456f, 0.418f, 0.378f, 0.338f,
                    0.296f, 0.252f, 0.208f, 0.168f, 0.132f,
                    0.098f, 0.066f, 0.036f, 0.010f
            };
            int sides = lodBuild ? 10 : 24;
            int step = lodBuild ? 2 : 1;
            int rings = (ys.length - 1) / step + 1;
            int[][] grid = new int[rings][sides + 1];
            for (int ri = 0; ri < rings; ri++) {
                int r = Math.min(ys.length - 1, ri * step);
                float y = ys[r];
                int bA, bB; float wA, wB;
                if (y <= 0.62f)      { bA = B_PELVIS; bB = B_SPINE; float t = clamp01((y - 0.50f) / 0.12f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else if (y <= 0.84f) { bA = B_SPINE;  bB = B_CHEST; float t = clamp01((y - 0.62f) / 0.22f); wA = 1f - t; wB = t; }
                else if (y <= 1.02f) { bA = B_CHEST;  bB = B_NECK;  float t = clamp01((y - 0.90f) / 0.12f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else                 { bA = B_NECK;   bB = B_HEAD;  float t = clamp01((y - 1.02f) / 0.10f); wA = 1f - t; wB = t; }
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                    // Soft superellipse cookie slab: broad smooth baked front/back with chunky rounded biscuit sides!
                    float sx = Math.signum(sn) * (float) Math.pow(Math.abs(sn), 0.78);
                    float sz = Math.signum(cs) * (float) Math.pow(Math.abs(cs), 0.62);
                    grid[ri][s] = m.addVert(rx[r] * sx, y, rz[r] * sz, 0.505f + frac * 0.490f, vs[r], 0.78f, 0.16f, bA, wA, bB, wB);
                }
                m.addSeamPair(grid[ri][0], grid[ri][sides]);
            }
            for (int r = 0; r < rings - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(grid[r][s], grid[r][s + 1], grid[r + 1][s + 1]);
                    m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r + 1][s]);
                }
            }
            int cBot = m.addVert(0f, ys[0] - 0.015f, 0f, 0.75f, 0.492f, 0.68f, 0.16f, B_PELVIS, 1f, B_PELVIS, 0f);
            for (int s = 0; s < sides; s++) m.addTri(cBot, grid[0][s + 1], grid[0][s]);
            return;
        }
        if (m.isTimothy) {
            // Timothy Termite: Glossy Segmented Cartoon Insect Thorax (pinched bug waist + rounded chitin chest carapace + slim insect neck!)
            float[] ys = {
                    0.470f, 0.525f, 0.585f, 0.650f, 0.715f,
                    0.785f, 0.855f, 0.920f, 0.975f, 1.020f,
                    1.055f, 1.090f, 1.125f, 1.155f
            };
            float[] rx = {
                    0.150f, 0.165f, 0.152f, 0.128f, 0.145f,
                    0.175f, 0.188f, 0.182f, 0.160f, 0.126f,
                    0.095f, 0.078f, 0.070f, 0.068f
            };
            float[] rz = {
                    0.145f, 0.158f, 0.144f, 0.118f, 0.136f,
                    0.162f, 0.170f, 0.164f, 0.146f, 0.116f,
                    0.088f, 0.074f, 0.068f, 0.066f
            };
            float[] vs = {
                    0.492f, 0.456f, 0.418f, 0.378f, 0.338f,
                    0.296f, 0.252f, 0.208f, 0.168f, 0.132f,
                    0.098f, 0.066f, 0.036f, 0.010f
            };
            int sides = lodBuild ? 10 : 24;
            int step = lodBuild ? 2 : 1;
            int rings = (ys.length - 1) / step + 1;
            int[][] grid = new int[rings][sides + 1];
            for (int ri = 0; ri < rings; ri++) {
                int r = Math.min(ys.length - 1, ri * step);
                float y = ys[r];
                int bA, bB; float wA, wB;
                if (y <= 0.63f)      { bA = B_PELVIS; bB = B_SPINE; float t = clamp01((y - 0.51f) / 0.12f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else if (y <= 0.85f) { bA = B_SPINE;  bB = B_CHEST; float t = clamp01((y - 0.63f) / 0.22f); wA = 1f - t; wB = t; }
                else if (y <= 1.04f) { bA = B_CHEST;  bB = B_NECK;  float t = clamp01((y - 0.92f) / 0.12f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else                 { bA = B_NECK;   bB = B_HEAD;  float t = clamp01((y - 1.04f) / 0.10f); wA = 1f - t; wB = t; }
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                    grid[ri][s] = m.addVert(rx[r] * sn, y, rz[r] * cs, 0.505f + frac * 0.490f, vs[r], 0.58f, 0.45f, bA, wA, bB, wB);
                }
                m.addSeamPair(grid[ri][0], grid[ri][sides]);
            }
            for (int r = 0; r < rings - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(grid[r][s], grid[r][s + 1], grid[r + 1][s + 1]);
                    m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r + 1][s]);
                }
            }
            int cBot = m.addVert(0f, ys[0] - 0.015f, 0f, 0.75f, 0.492f, 0.50f, 0.35f, B_PELVIS, 1f, B_PELVIS, 0f);
            for (int s = 0; s < sides; s++) m.addTri(cBot, grid[0][s + 1], grid[0][s]);
            return;
        }
        if (m.isDuck) {
            // Reworked Stylized Cartoon Duck: Plump pear-shaped feathered duck belly & rump tapering up to plump duck chest & neck!
            float[] ys = {
                    0.355f, 0.410f, 0.470f, 0.535f, 0.605f,
                    0.675f, 0.745f, 0.815f, 0.875f, 0.925f,
                    0.965f, 1.005f, 1.045f, 1.085f
            };
            float[] cz = {
                    -0.025f, -0.028f, -0.024f, -0.016f, -0.008f,
                     0.000f,  0.006f,  0.010f,  0.012f,  0.010f,
                     0.008f,  0.006f,  0.006f,  0.006f
            };
            float[] rx = {
                    0.205f, 0.246f, 0.258f, 0.252f, 0.240f,
                    0.226f, 0.214f, 0.204f, 0.188f, 0.160f,
                    0.128f, 0.105f, 0.092f, 0.088f
            };
            float[] rFront = {
                    0.180f, 0.220f, 0.242f, 0.244f, 0.236f,
                    0.224f, 0.214f, 0.202f, 0.182f, 0.154f,
                    0.122f, 0.100f, 0.088f, 0.084f
            };
            float[] rBack = {
                    0.218f, 0.264f, 0.280f, 0.268f, 0.248f,
                    0.228f, 0.210f, 0.194f, 0.176f, 0.148f,
                    0.118f, 0.098f, 0.086f, 0.082f
            };
            float[] vs = {
                    0.494f, 0.456f, 0.418f, 0.378f, 0.336f,
                    0.294f, 0.252f, 0.212f, 0.172f, 0.132f,
                    0.096f, 0.062f, 0.032f, 0.008f
            };
            int sides = lodBuild ? 10 : 24;
            int step = lodBuild ? 2 : 1;
            int rings = (ys.length - 1) / step + 1;
            int[][] grid = new int[rings][sides + 1];
            for (int ri = 0; ri < rings; ri++) {
                int r = Math.min(ys.length - 1, ri * step);
                float y = ys[r];
                int bA, bB; float wA, wB;
                if (y <= 0.56f)      { bA = B_PELVIS; bB = B_SPINE; float t = clamp01((y - 0.44f) / 0.12f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else if (y <= 0.80f) { bA = B_SPINE;  bB = B_CHEST; float t = clamp01((y - 0.56f) / 0.24f); wA = 1f - t; wB = t; }
                else if (y <= 0.96f) { bA = B_CHEST;  bB = B_NECK;  float t = clamp01((y - 0.86f) / 0.10f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else                 { bA = B_NECK;   bB = B_HEAD;  float t = clamp01((y - 0.96f) / 0.12f); wA = 1f - t; wB = t; }
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                    float rz = (cs >= 0f) ? rFront[r] : rBack[r];
                    grid[ri][s] = m.addVert(rx[r] * sn, y, cz[r] + rz * cs, 0.505f + frac * 0.490f, vs[r], 0.72f, 0.18f, bA, wA, bB, wB);
                }
                m.addSeamPair(grid[ri][0], grid[ri][sides]);
            }
            for (int r = 0; r < rings - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(grid[r][s], grid[r][s + 1], grid[r + 1][s + 1]);
                    m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r + 1][s]);
                }
            }
            int cBot = m.addVert(0f, ys[0] - 0.02f, cz[0], 0.75f, 0.494f, 0.65f, 0.16f, B_PELVIS, 1f, B_PELVIS, 0f);
            for (int s = 0; s < sides; s++) m.addTri(cBot, grid[0][s + 1], grid[0][s]);
            return;
        }
        if (m.isBunny || m.isFox) {
            // Reworked Stylized Plush Rabbit (pear-hipped bunny body) & Sleek Cartoon Fox torso scaled smoothly to their custom skeletons!
            float pY = m.restPos[B_PELVIS][1];
            float hY = m.restPos[B_HEAD][1];
            float yMin = pY - 0.105f, yMax = hY - 0.012f;
            int nR = 14;
            float[] rxB = {0.170f, 0.208f, 0.216f, 0.198f, 0.172f, 0.156f, 0.162f, 0.172f, 0.176f, 0.160f, 0.125f, 0.095f, 0.082f, 0.076f};
            float[] rxF = {0.156f, 0.176f, 0.178f, 0.166f, 0.156f, 0.160f, 0.176f, 0.190f, 0.192f, 0.174f, 0.132f, 0.098f, 0.084f, 0.078f};
            float[] rzB = {0.155f, 0.196f, 0.205f, 0.186f, 0.160f, 0.148f, 0.156f, 0.164f, 0.162f, 0.144f, 0.114f, 0.088f, 0.078f, 0.074f};
            float[] rzF = {0.138f, 0.158f, 0.162f, 0.150f, 0.140f, 0.146f, 0.160f, 0.168f, 0.164f, 0.146f, 0.116f, 0.090f, 0.080f, 0.074f};
            float[] rx = m.isBunny ? rxB : rxF;
            float[] rz = m.isBunny ? rzB : rzF;
            int sides = lodBuild ? 10 : 24;
            int step = lodBuild ? 2 : 1;
            int rings = (nR - 1) / step + 1;
            int[][] grid = new int[rings][sides + 1];
            for (int ri = 0; ri < rings; ri++) {
                int r = Math.min(nR - 1, ri * step);
                float f = r / (float) (nR - 1);
                float y = yMin + (yMax - yMin) * f;
                float vVal = 0.494f - f * 0.486f;
                int bA, bB; float wA, wB;
                if (f <= 0.24f)      { bA = B_PELVIS; bB = B_SPINE; float t = clamp01(f / 0.24f); wA = 1f - t * 0.45f; wB = t * 0.45f; }
                else if (f <= 0.62f) { bA = B_SPINE;  bB = B_CHEST; float t = clamp01((f - 0.24f) / 0.38f); wA = 1f - t; wB = t; }
                else if (f <= 0.84f) { bA = B_CHEST;  bB = B_NECK;  float t = clamp01((f - 0.62f) / 0.22f); wA = 1f - t * 0.55f; wB = t * 0.55f; }
                else                 { bA = B_NECK;   bB = B_HEAD;  float t = clamp01((f - 0.84f) / 0.16f); wA = 1f - t; wB = t; }
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                    grid[ri][s] = m.addVert(rx[r] * sn, y, rz[r] * cs, 0.505f + frac * 0.490f, vVal, 0.70f, 0.16f, bA, wA, bB, wB);
                }
                m.addSeamPair(grid[ri][0], grid[ri][sides]);
            }
            for (int r = 0; r < rings - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(grid[r][s], grid[r][s + 1], grid[r + 1][s + 1]);
                    m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r + 1][s]);
                }
            }
            int cBot = m.addVert(0f, yMin - 0.015f, 0f, 0.75f, 0.494f, 0.62f, 0.14f, B_PELVIS, 1f, B_PELVIS, 0f);
            for (int s = 0; s < sides; s++) m.addTri(cBot, grid[0][s + 1], grid[0][s]);
            return;
        }
        boolean sturdy = (cm.base == CharacterModel.BASE_BEAR || cm.base == CharacterModel.BASE_FROG
                || cm.base == CharacterModel.BASE_DUCK || cm.outfitIdx == 17 || cm.outfitIdx == 28 || cm.outfitIdx == 30);
        float[] ys = {
                0.855f, 0.892f, 0.935f, 0.985f, 1.035f,
                1.088f, 1.148f, 1.202f, 1.258f, 1.312f,
                1.352f, 1.385f, 1.425f, 1.456f, 1.480f,
                1.505f, 1.535f, 1.575f, 1.620f
        };
        float[] cz = {
                -0.006f, -0.008f, -0.006f, -0.002f, 0.000f,
                 0.002f,  0.006f,  0.012f,  0.022f, 0.028f,
                 0.022f,  0.014f,  0.006f,  0.002f, 0.000f,
                 0.000f,  0.002f,  0.004f,  0.004f
        };
        float[] rx, rFront, rBack;
        if (femaleProp) {
            rx = new float[]{
                    0.158f, 0.186f, 0.204f, 0.194f, 0.158f,
                    0.132f, 0.122f, 0.138f, 0.162f, 0.178f,
                    0.178f, 0.176f, 0.188f, 0.184f, 0.140f,
                    0.088f, 0.056f, 0.050f, 0.048f
            };
            rFront = new float[]{
                    0.110f, 0.128f, 0.136f, 0.126f, 0.104f,
                    0.090f, 0.086f, 0.102f, 0.138f, 0.168f,
                    0.160f, 0.134f, 0.110f, 0.090f, 0.072f,
                    0.060f, 0.053f, 0.050f, 0.048f
            };
            rBack = new float[]{
                    0.124f, 0.152f, 0.168f, 0.152f, 0.116f,
                    0.096f, 0.090f, 0.100f, 0.114f, 0.122f,
                    0.120f, 0.114f, 0.104f, 0.092f, 0.078f,
                    0.064f, 0.056f, 0.052f, 0.050f
            };
        } else {
            boolean swole = (cm.outfitIdx == 25);
            boolean bigfoot = (cm.outfitIdx == 30);
            boolean alien = (cm.outfitIdx == 32);
            boolean football = (cm.outfitIdx == 33);
            boolean corgi = (cm.outfitIdx == 37 || cm.faceIdx == 30);
            float belly = (cm.outfitIdx == 18) ? 1.32f : (corgi ? 1.18f : (swole ? 0.92f : (alien ? 0.80f : (bigfoot ? 1.28f : (sturdy ? 1.16f : 1.0f)))));
            float latW = swole ? 1.46f : (corgi ? 1.12f : (alien ? 0.92f : (football ? 1.28f : (bigfoot ? 1.36f : 1.0f))));
            float pecD = swole ? 1.44f : (corgi ? 1.18f : (alien ? 0.84f : (football ? 1.24f : (bigfoot ? 1.30f : 1.0f))));
            float hipB = corgi ? 1.16f : (bigfoot ? 1.24f : (football ? 1.18f : (alien ? 0.84f : 1.0f)));
            float trapB = bigfoot ? 1.42f : (corgi ? 1.18f : (swole ? 1.28f : (football ? 1.24f : (alien ? 0.92f : 1.0f))));
            float neckB = bigfoot ? 1.62f : (corgi ? 1.85f : (swole ? 1.22f : (alien ? 0.82f : 1.0f)));
            rx = new float[]{
                    0.164f * hipB, 0.178f * hipB, 0.184f * hipB, 0.178f * hipB, 0.166f * belly,
                    0.162f * belly, 0.166f * belly, 0.182f * (swole ? 1.24f : (bigfoot ? 1.26f : 1f)), 0.202f * latW, 0.214f * latW,
                    0.216f * latW, 0.216f * latW, 0.214f * latW, 0.206f * trapB, 0.168f * trapB,
                    0.108f * (bigfoot ? 1.65f : (swole ? 1.28f : 1f)), 0.072f * neckB, 0.064f * neckB, 0.060f * neckB
            };
            rFront = new float[]{
                    0.112f * hipB, 0.122f * hipB, 0.126f * hipB, 0.122f * hipB, 0.114f * belly,
                    0.116f * belly, 0.124f * belly, 0.134f * pecD, 0.146f * pecD, 0.150f * pecD,
                    0.144f * pecD, 0.132f * (swole ? 1.22f : (bigfoot ? 1.24f : 1f)), 0.116f * (swole ? 1.18f : (bigfoot ? 1.26f : 1f)), 0.098f * (bigfoot ? 1.32f : 1f), 0.082f * (bigfoot ? 1.40f : 1f),
                    0.068f * (bigfoot ? 1.45f : 1f), 0.062f * (bigfoot ? 1.48f : 1f), 0.058f * (bigfoot ? 1.48f : 1f), 0.056f * (bigfoot ? 1.45f : 1f)
            };
            rBack = new float[]{
                    0.118f * hipB, 0.128f * hipB, 0.132f * hipB, 0.126f * hipB, 0.118f * belly,
                    0.116f * belly, 0.120f * belly, 0.128f * (swole ? 1.18f : (bigfoot ? 1.24f : 1f)), 0.136f * (swole ? 1.28f : (bigfoot ? 1.32f : 1f)), 0.140f * (swole ? 1.32f : (bigfoot ? 1.36f : 1f)),
                    0.136f * (swole ? 1.28f : (bigfoot ? 1.36f : 1f)), 0.128f * (swole ? 1.22f : (bigfoot ? 1.36f : 1f)), 0.116f * (bigfoot ? 1.40f : 1f), 0.102f * (bigfoot ? 1.46f : 1f), 0.086f * (bigfoot ? 1.52f : 1f),
                    0.072f * (bigfoot ? 1.58f : 1f), 0.064f * (bigfoot ? 1.58f : 1f), 0.060f * (bigfoot ? 1.55f : 1f), 0.058f * (bigfoot ? 1.50f : 1f)
            };
        }
        float[] vs = {
                0.494f, 0.468f, 0.440f, 0.412f, 0.384f,
                0.354f, 0.320f, 0.285f, 0.250f, 0.218f,
                0.192f, 0.168f, 0.122f, 0.094f, 0.072f,
                0.056f, 0.040f, 0.022f, 0.008f
        };

        int sides = lodBuild ? 10 : 26;
        int step = lodBuild ? 2 : 1;
        int rings = (ys.length - 1) / step + 1;
        int[][] grid = new int[rings][sides + 1];

        for (int ri = 0; ri < rings; ri++) {
            int r = Math.min(ys.length - 1, ri * step);
            float y = ys[r];
            int bA, bB; float wA, wB;
            if (y <= 1.02f) {
                bA = B_PELVIS; bB = B_SPINE;
                float t = clamp01((y - 0.96f) / 0.06f);
                wA = 1f - t * 0.35f; wB = t * 0.35f;
            } else if (y <= 1.19f) {
                bA = B_SPINE; bB = B_CHEST;
                float t = clamp01((y - 1.04f) / 0.15f);
                wA = 1f - t; wB = t;
            } else if (y <= 1.49f) {
                bA = B_CHEST; bB = B_NECK;
                float t = clamp01((y - 1.43f) / 0.06f);
                wA = 1f - t * 0.30f; wB = t * 0.30f;
            } else if (y <= 1.56f) {
                bA = B_CHEST; bB = B_NECK;
                float t = clamp01((y - 1.49f) / 0.07f);
                wA = (1f - t) * 0.70f; wB = 1f - wA;
            } else {
                bA = B_NECK; bB = B_HEAD;
                float t = clamp01((y - 1.56f) / 0.06f);
                wA = 1f - t; wB = t;
            }

            float specVal = (cm.base == CharacterModel.BASE_BOT || cm.outfitIdx == 7 || cm.outfitIdx == 12)
                    ? 0.58f : ((vs[r] >= 0.17f) ? 0.26f : 0.14f);

            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                float rz = (cs >= 0f) ? rFront[r] : rBack[r];
                float x = rx[r] * sn;
                float z = cz[r] + rz * cs;

                if (femaleProp && cs > 0.15f && y >= 1.24f && y <= 1.38f) {
                    float bustEnv = (float) Math.sin(clamp01((y - 1.24f) / 0.14f) * Math.PI);
                    float sideLobe = (float) Math.sin(Math.min(1f, Math.abs(sn) * 1.45f) * Math.PI);
                    z += 0.015f * bustEnv * sideLobe * cs;
                }
                if (femaleProp && cs < -0.35f && y >= 1.00f && y <= 1.24f) {
                    float waistEnv = (float) Math.sin(clamp01((y - 1.00f) / 0.24f) * Math.PI);
                    z += 0.014f * waistEnv * (-cs - 0.35f);
                }

                float uVal = 0.505f + frac * 0.490f;
                grid[ri][s] = m.addVert(x, y, z, uVal, vs[r], 0.95f, specVal, bA, wA, bB, wB);
            }
            m.addSeamPair(grid[ri][0], grid[ri][sides]);
        }

        for (int r = 0; r < rings - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(grid[r][s], grid[r][s + 1], grid[r + 1][s + 1]);
                m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r + 1][s]);
            }
        }
        int cBot = m.addVert(0f, ys[0] - 0.018f, cz[0], 0.75f, 0.494f, 0.85f, 0.20f, B_PELVIS, 1f, B_PELVIS, 0f);
        for (int s = 0; s < sides; s++) {
            m.addTri(cBot, grid[0][s + 1], grid[0][s]);
        }
    }

    /** Sculpted pleated mini-skirt / Starlight Pleated Skirt! */
    private static void buildSkirt(SkinnedMesh m, boolean pleatedStarlight) {
        float[] ys = {0.725f, 0.825f, 0.925f, 1.020f};
        float[] rx = {0.295f, 0.252f, 0.214f, 0.168f};
        float[] rz = {0.245f, 0.200f, 0.162f, 0.118f};
        int sides = lodBuild ? 10 : 24;
        int[][] g = new int[ys.length][sides + 1];
        for (int r = 0; r < ys.length; r++) {
            float t = 1f - r / (float) (ys.length - 1);
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float pleat = pleatedStarlight ? (1f + 0.07f * t * (float) Math.sin(th * 12f)) : 1f;
                float x = rx[r] * pleat * (float) Math.sin(th);
                float z = rz[r] * pleat * (float) Math.cos(th);
                float uVal = pleatedStarlight ? (0.89f + frac * 0.09f) : (0.52f + frac * 0.46f);
                float vVal = pleatedStarlight ? (0.90f + t * 0.08f) : (0.30f + t * 0.18f);
                g[r][s] = m.addVert(x, ys[r], z, uVal, vVal, 0.90f, 0.35f, B_PELVIS, 1f, B_PELVIS, 0f);
            }
            m.addSeamPair(g[r][0], g[r][sides]);
        }
        for (int r = 0; r < ys.length - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
            }
        }
    }

    /** Flared crimson velvet Santa Coat lower skirt with thick plush snow-white furry hem (seamless below belt!). */
    private static void buildSantaCoatHem(SkinnedMesh m) {
        float[] ys = {0.720f, 0.785f, 0.870f, 0.965f, 1.042f};
        float[] rx = {0.298f, 0.286f, 0.258f, 0.228f, 0.206f};
        float[] rz = {0.246f, 0.236f, 0.212f, 0.184f, 0.158f};
        // Bottom two rings sample plush snow-white fur hem (v=0.455..0.485), upper rings sample crimson coat (v=0.34..0.40)!
        float[] vs = {0.482f, 0.455f, 0.400f, 0.370f, 0.345f};
        int sides = lodBuild ? 10 : 22;
        int[][] g = new int[ys.length][sides + 1];
        for (int r = 0; r < ys.length; r++) {
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float x = rx[r] * (float) Math.sin(th);
                float z = 0.008f + rz[r] * (float) Math.cos(th);
                g[r][s] = m.addVert(x, ys[r], z, 0.52f + frac * 0.46f, vs[r], 0.90f, 0.18f, B_PELVIS, 1f, B_PELVIS, 0f);
            }
            m.addSeamPair(g[r][0], g[r][sides]);
        }
        for (int r = 0; r < ys.length - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
            }
        }
    }

    /** Heavy 3D Black Karate Belt Knot + Two Dangling Black Belt Tails hugging waist flush 360 degrees! */
    private static void buildKarateBlackBelt(SkinnedMesh m) {
        // Elliptical flush belt band hugging waist (rx=0.172, rz=0.130 — zero gap in back!)
        int segs = lodBuild ? 12 : 22;
        float[] bx = new float[segs + 1], by = new float[segs + 1], bz = new float[segs + 1], br = new float[segs + 1];
        for (int i = 0; i <= segs; i++) {
            double a = i * Math.PI * 2.0 / segs;
            bx[i] = (float) Math.sin(a) * 0.168f;
            by[i] = 1.066f;
            bz[i] = 0.004f + (float) Math.cos(a) * 0.124f;
            br[i] = 0.022f;
        }
        emitSolidTube(m, bx, by, bz, br, 0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.22f, B_PELVIS);
        buildEllipsoidSkinned(m, 0f, 1.064f, 0.136f, 0.040f, 0.034f, 0.032f,
                10, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.60f, 0.25f, B_PELVIS, 1f, B_PELVIS, 0f);
        // Left & right dangling black belt tails hanging diagonally down the front!
        emitSolidTube(m,
                new float[]{-0.012f, -0.056f, -0.105f, -0.142f},
                new float[]{1.052f, 0.960f, 0.858f, 0.772f},
                new float[]{0.142f, 0.152f, 0.150f, 0.142f},
                new float[]{0.020f, 0.022f, 0.022f, 0.020f},
                0.77f, 0.91f, 0.86f, 0.98f, 0.65f, 0.22f, B_PELVIS);
        emitSolidTube(m,
                new float[]{0.012f, 0.036f, 0.052f, 0.060f},
                new float[]{1.052f, 0.955f, 0.848f, 0.752f},
                new float[]{0.142f, 0.154f, 0.156f, 0.150f},
                new float[]{0.020f, 0.022f, 0.022f, 0.020f},
                0.77f, 0.91f, 0.86f, 0.98f, 0.65f, 0.22f, B_PELVIS);
    }

    /** Sculpted 3D Shining Plate Armor Shoulder Pauldrons & Flared Waist Tassets for the Knight! */
    private static void buildKnightArmorDetails(SkinnedMesh m) {
        float shY = m.restPos[B_L_UARM][1];
        for (int side = -1; side <= 1; side += 2) {
            int armBone = (side < 0) ? B_L_UARM : B_R_UARM;
            float sx = side * (m.shX + 0.022f);
            // Layered curved steel shoulder pauldron dome!
            buildEllipsoidSkinned(m, sx, shY + 0.028f, 0f, 0.095f, 0.072f, 0.092f,
                    12, 8, 0.90f, 0.885f, 0.98f, 0.930f, 0.85f, 0.90f, armBone, 0.72f, B_CHEST, 0.28f);
            // Lower articulated pauldron plate rim
            buildEllipsoidSkinned(m, sx + side * 0.014f, shY - 0.036f, 0f, 0.078f, 0.044f, 0.078f,
                    10, 6, 0.90f, 0.885f, 0.98f, 0.930f, 0.80f, 0.85f, armBone, 1f, armBone, 0f);
            // Golden trim accent band on pauldron crest
            buildEllipsoidSkinned(m, sx, shY + 0.078f, 0f, 0.068f, 0.022f, 0.022f,
                    10, 6, 0.90f, 0.955f, 0.98f, 0.990f, 0.65f, 0.95f, armBone, 0.65f, B_CHEST, 0.35f);
        }
        // Flared armored waist skirt / tassets around upper hips!
        buildTaperedCylinderSkinned(m, 0f, 0.835f, 0f, 1.030f,
                0.228f, 0.192f, lodBuild ? 10 : 18, 0.52f, 0.36f, 0.96f, 0.49f, 0.88f, 0.75f, B_PELVIS);
    }

    /** Seamless Full-Body Draped White Bedsheet Ghost Cloak flowing continuously OVER the head down to scalloped hem. */
    private static void buildGhostSheetCloak(SkinnedMesh m) {
        float hCy = m.restPos[B_HEAD][1] + 0.095f;
        // Single unbroken draped cloth mesh from scalloped knee hem -> waist -> shoulders -> cheeks -> rounded head dome!
        float[] ys = {0.42f, 0.64f, 0.88f, 1.12f, 1.36f, 1.54f, hCy - 0.03f, hCy + 0.04f, hCy + 0.105f, hCy + 0.140f};
        float[] rx = {0.38f, 0.34f, 0.30f, 0.27f, 0.25f, 0.22f, 0.160f,      0.138f,      0.112f,       0.052f};
        float[] rz = {0.34f, 0.30f, 0.26f, 0.23f, 0.21f, 0.18f, 0.148f,      0.136f,      0.110f,       0.050f};
        int sides = lodBuild ? 12 : 28;
        int[][] g = new int[ys.length][sides + 1];
        for (int r = 0; r < ys.length; r++) {
            float t = 1f - r / (float) (ys.length - 1); // 1 at bottom hem, 0 at top of head
            float rippleEnv = Math.max(0f, (t - 0.22f) / 0.78f); // Smooth over brow/crown, rippling folds cascade down from cheeks!
            int b0, b1; float w1;
            if (r <= 2)      { b0 = B_PELVIS; b1 = B_SPINE; w1 = 0.25f; }
            else if (r <= 4) { b0 = B_SPINE;  b1 = B_CHEST; w1 = 0.55f; }
            else if (r == 5) { b0 = B_CHEST;  b1 = B_HEAD;  w1 = 0.45f; }
            else             { b0 = B_HEAD;   b1 = B_HEAD;  w1 = 0.00f; }

            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float wave = 1f + 0.10f * rippleEnv * (float) Math.sin(th * 8f);
                float hemDip = (r == 0) ? (0.046f * (float) Math.sin(th * 8f)) : 0f;
                float x = rx[r] * wave * (float) Math.sin(th);
                float z = 0.006f + rz[r] * wave * (float) Math.cos(th);
                g[r][s] = m.addVert(x, ys[r] + hemDip, z, 0.52f + frac * 0.46f, 0.04f + t * 0.44f, 0.78f, 0.14f, b0, 1f - w1, b1, w1);
            }
            m.addSeamPair(g[r][0], g[r][sides]);
        }
        for (int r = 0; r < ys.length - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
            }
        }
        // Smooth rounded cloth cap right on top of the head!
        int topCap = m.addVert(0f, hCy + 0.150f, 0.006f, 0.75f, 0.04f, 0.70f, 0.14f, B_HEAD, 1f, B_HEAD, 0f);
        int topRow = ys.length - 1;
        for (int s = 0; s < sides; s++) {
            m.addTri(g[topRow][s], g[topRow][s + 1], topCap);
        }
    }

    /** Hulking Feral Lycan Beast Anatomy for Reworked Werewolf: Broad hunched shaggy wolf shoulders, thick chest ruff & beast traps! */
    private static void buildWerewolfBeastDetails(SkinnedMesh m) {
        float shY = m.restPos[B_L_UARM][1];
        float chestY = m.restPos[B_CHEST][1];
        float neckY = m.restPos[B_NECK][1];
        // Hunched shaggy upper-back wolf hump & thick beast ruff framing his snarling neck!
        buildEllipsoidSkinned(m, 0f, shY + 0.045f, -0.055f, 0.215f, 0.135f, 0.150f,
                12, 8, 0.08f, 0.54f, 0.44f, 0.72f, 0.68f, 0.18f, B_CHEST, 0.85f, B_NECK, 0.15f);
        buildEllipsoidSkinned(m, 0f, neckY - 0.010f, 0.032f, 0.162f, 0.095f, 0.138f,
                12, 8, 0.08f, 0.54f, 0.44f, 0.72f, 0.62f, 0.18f, B_CHEST, 0.70f, B_NECK, 0.30f);
        for (int side = -1; side <= 1; side += 2) {
            int uArm = (side < 0) ? B_L_UARM : B_R_UARM;
            // Broad shaggy beast deltoids bursting out of ripped flannel sleeves!
            buildEllipsoidSkinned(m, side * (m.shX + 0.018f), shY + 0.018f, 0.005f, 0.106f, 0.098f, 0.105f,
                    10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.65f, 0.18f, uArm, 0.65f, B_CHEST, 0.35f);
            // Sweeping jagged shaggy fur ruff spikes flaring around shoulders!
            if (!lodBuild) {
                emitHairLockTube(m,
                        new float[]{side * 0.14f, side * 0.22f, side * 0.27f},
                        new float[]{chestY + 0.25f, chestY + 0.22f, chestY + 0.14f},
                        new float[]{-0.04f, -0.07f, -0.09f},
                        new float[]{0.045f, 0.032f, 0.008f},
                        0.70f, 0.08f, 0.44f, 0.54f, 0.72f, B_CHEST);
            }
        }
    }

    /** Comically MASSIVE Sculpted 3D Bodybuilder Anatomy for Swole Guy (2003 Pro Bodybuilder Delts, Biceps, Traps & Pecs!!). */
    private static void buildSwoleMuscles(SkinnedMesh m) {
        float shY = m.restPos[B_L_UARM][1];
        float elbY = m.restPos[B_L_FARM][1];
        float chestY = m.restPos[B_CHEST][1];
        for (int side = -1; side <= 1; side += 2) {
            int uArm = (side < 0) ? B_L_UARM : B_R_UARM;
            int fArm = (side < 0) ? B_L_FARM : B_R_FARM;
            float sx = side * (m.shX + 0.045f);
            // GIANT BOWLING-BALL DELTOIDS (sampling oiled bronze arm skin UV!)
            buildEllipsoidSkinned(m, sx, shY + 0.025f, 0.005f, 0.112f, 0.105f, 0.108f,
                    12, 8, 0.78f, 0.56f, 0.96f, 0.84f, 0.58f, 0.42f, uArm, 0.70f, B_CHEST, 0.30f);
            // GINORMOUS BALLOON BICEPS + TRICEPS!
            buildEllipsoidSkinned(m, side * (m.shX + 0.025f), shY - 0.125f, 0.024f, 0.088f, 0.108f, 0.092f,
                    12, 8, 0.78f, 0.56f, 0.96f, 0.84f, 0.58f, 0.42f, uArm, 1f, uArm, 0f);
            // THICK POPEYE-SIZED FOREARMS!
            buildEllipsoidSkinned(m, side * (m.shX + 0.010f), elbY - 0.092f, 0.010f, 0.068f, 0.096f, 0.068f,
                    10, 6, 0.78f, 0.56f, 0.96f, 0.84f, 0.55f, 0.38f, fArm, 1f, fArm, 0f);
            // MASSIVE TRAPEZIUS MOUNTAINS flanking his neck!
            buildEllipsoidSkinned(m, side * 0.112f, shY + 0.088f, -0.015f, 0.092f, 0.068f, 0.072f,
                    10, 6, 0.78f, 0.56f, 0.96f, 0.84f, 0.52f, 0.38f, B_CHEST, 0.82f, B_NECK, 0.18f);
            // HIGH, BROAD, SQUARED-OFF ATHLETIC PEC SHELVES (seated right up below collarbones, zero low sag!)
            buildEllipsoidSkinned(m, side * 0.106f, shY - 0.048f, 0.118f, 0.116f, 0.058f, 0.064f,
                    12, 8, 0.78f, 0.56f, 0.96f, 0.84f, 0.24f, 0.46f, B_CHEST, 1f, B_CHEST, 0f);
            // FLARED COBRA-WING LATS sweeping out wide behind his upper ribs
            buildEllipsoidSkinned(m, side * 0.218f, chestY + 0.165f, -0.022f, 0.092f, 0.128f, 0.072f,
                    10, 6, 0.78f, 0.56f, 0.96f, 0.84f, 0.45f, 0.36f, B_CHEST, 0.85f, B_SPINE, 0.15f);
        }
    }

    /** Clean Plush Open Knee-Length Terrycloth Bathrobe Skirt for Duder (zero black noodle tubes!). */
    private static void buildDudeBathrobe(SkinnedMesh m) {
        // Open draped knee-length terrycloth robe skirt with soft outward normals & zero black-edge tubes!
        float[] ys = {0.48f, 0.68f, 0.88f, 1.04f};
        float[] rx = {0.28f, 0.24f, 0.21f, 0.185f};
        float[] rz = {0.23f, 0.20f, 0.17f, 0.145f};
        int segs = lodBuild ? 10 : 18;
        int[][] g = new int[ys.length][segs + 1];
        for (int r = 0; r < ys.length; r++) {
            float t = 1f - r / (float) (ys.length - 1);
            for (int s = 0; s <= segs; s++) {
                float frac = s / (float) segs;
                // Sweep cleanly from +34 deg around the back to +326 deg
                float th = (float) Math.toRadians(34.0 + frac * 292.0);
                float x = rx[r] * (float) Math.sin(th);
                float z = rz[r] * (float) Math.cos(th);
                g[r][s] = m.addVert(x, ys[r], z, 0.54f + frac * 0.12f, 0.14f + t * 0.26f, 0.35f, 0.14f, B_PELVIS, 1f, B_PELVIS, 0f);
            }
        }
        for (int r = 0; r < ys.length - 1; r++) {
            for (int s = 0; s < segs; s++) {
                m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
            }
        }
    }

    // Crisp sculpted 3D Football Shoulder Pads under crimson jersey (clean solid red UV — ZERO distorted shoulder numbers!)
    private static void buildFootballShoulderPads(SkinnedMesh m) {
        float shY = m.restPos[B_L_UARM][1];
        for (int side = -1; side <= 1; side += 2) {
            int armBone = (side < 0) ? B_L_UARM : B_R_UARM;
            float sx = side * (m.shX + 0.036f);
            buildEllipsoidSkinned(m, sx, shY + 0.038f, 0.004f, 0.112f, 0.068f, 0.116f,
                    12, 8, 0.52f, 0.16f, 0.60f, 0.34f, 0.68f, 0.24f, armBone, 0.45f, B_CHEST, 0.55f);
            buildEllipsoidSkinned(m, side * 0.130f, shY + 0.068f, -0.004f, 0.092f, 0.052f, 0.106f,
                    10, 6, 0.52f, 0.16f, 0.60f, 0.34f, 0.58f, 0.22f, B_CHEST, 0.85f, armBone, 0.15f);
        }
    }

    /** Inflatable Glossy Red Hotdog Sausage Costume with Open Oval Face Window, Pinched Casing Knots, Mustard Front & Plump Toasted Bun Halves! */
    private static void buildHotdogCostume(SkinnedMesh m) {
        // 1. Tall Plump Inflatable Red Frankfurter Sausage extending from mid-thigh (0.50m) all the way ABOVE the head (2.02m)!
        //    Includes a clean open oval face window around head height (y=1.56..1.84, |theta| < 48 deg) so the guy's face & shades peek right out!
        float[] ys = {
                0.50f, 0.58f, 0.72f, 0.88f, 1.06f, 1.24f, 1.40f,
                1.54f, 1.62f, 1.72f, 1.82f, 1.90f, 1.97f, 2.02f
        };
        float[] rx = {
                0.085f, 0.165f, 0.215f, 0.232f, 0.236f, 0.236f, 0.232f,
                0.222f, 0.212f, 0.205f, 0.195f, 0.172f, 0.125f, 0.052f
        };
        float[] rz = {
                0.080f, 0.155f, 0.202f, 0.218f, 0.222f, 0.222f, 0.218f,
                0.208f, 0.198f, 0.192f, 0.184f, 0.164f, 0.118f, 0.048f
        };
        int sides = lodBuild ? 12 : 24;
        int[][] g = new int[ys.length][sides + 1];
        for (int r = 0; r < ys.length; r++) {
            float y = ys[r];
            float t = 1f - r / (float) (ys.length - 1);
            int b0, b1; float w1;
            if (y <= 1.02f)      { b0 = B_PELVIS; b1 = B_SPINE; w1 = 0.20f; }
            else if (y <= 1.26f) { b0 = B_SPINE;  b1 = B_CHEST; w1 = 0.55f; }
            else if (y <= 1.54f) { b0 = B_CHEST;  b1 = B_NECK;  w1 = 0.25f; }
            else                 { b0 = B_CHEST;  b1 = B_HEAD;  w1 = 0.65f; }

            float vVal = 0.06f + t * 0.42f;
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float x = rx[r] * (float) Math.sin(th);
                float z = 0.015f + rz[r] * (float) Math.cos(th);
                float uVal;
                if (Math.abs(th) <= Math.PI * 0.52) {
                    uVal = 0.750f + (float) (th / (Math.PI * 0.52)) * 0.112f;
                } else {
                    uVal = 0.645f + 0.025f * (float) Math.abs(Math.sin(th));
                }
                g[r][s] = m.addVert(x, y, z, uVal, vVal, 0.78f, 0.62f, b0, 1f - w1, b1, w1);
            }
            m.addSeamPair(g[r][0], g[r][sides]);
        }
        // Emit triangles, cleanly skipping the oval front face window so his bearded smiling face + shades shine out!
        for (int r = 0; r < ys.length - 1; r++) {
            float yMid = (ys[r] + ys[r + 1]) * 0.5f;
            for (int s = 0; s < sides; s++) {
                float fracMid = (s + 0.5f) / (float) sides;
                float thMid = (fracMid - 0.5f) * (float) (Math.PI * 2.0);
                float dy = (yMid - 1.71f) / 0.132f;
                float dth = thMid / 0.68f;
                if (dy * dy + dth * dth < 1.0f) continue;
                m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
            }
        }
        int topCap = m.addVert(0f, 2.04f, 0.015f, 0.655f, 0.06f, 0.75f, 0.62f, B_HEAD, 0.75f, B_CHEST, 0.25f);
        int botCap = m.addVert(0f, 0.48f, 0.015f, 0.655f, 0.46f, 0.75f, 0.52f, B_PELVIS, 1f, B_PELVIS, 0f);
        int topRow = ys.length - 1;
        for (int s = 0; s < sides; s++) {
            m.addTri(g[topRow][s], g[topRow][s + 1], topCap);
            m.addTri(botCap, g[0][s + 1], g[0][s]);
        }
        // Iconic pinched glossy red sausage casing knots at top & bottom!
        buildTaperedCylinderSkinned(m, 0f, 2.01f, 0.015f, 2.12f, 0.028f, 0.068f, 10, 0.64f, 0.08f, 0.68f, 0.16f, 0.65f, 0.60f, B_HEAD);
        buildTaperedCylinderSkinned(m, 0f, 0.40f, 0.015f, 0.50f, 0.064f, 0.026f, 10, 0.64f, 0.36f, 0.68f, 0.46f, 0.65f, 0.50f, B_PELVIS);

        // 2. Two Plump Toasted-Tan Inflatable Hotdog Bun Halves hugging the Left & Right sides of the frankfurter!
        buildEllipsoidSkinned(m, -0.228f, 1.15f, 0.006f, 0.128f, 0.515f, 0.236f,
                14, 10, 0.510f, 0.06f, 0.612f, 0.46f, 0.78f, 0.24f, B_SPINE, 0.55f, B_CHEST, 0.45f);
        buildEllipsoidSkinned(m,  0.228f, 1.15f, 0.006f, 0.128f, 0.515f, 0.236f,
                14, 10, 0.884f, 0.06f, 0.990f, 0.46f, 0.78f, 0.24f, B_SPINE, 0.55f, B_CHEST, 0.45f);
        // Snug matte-dark interior hood backing behind his head so the face cutout never shows see-through gaps!
        buildEllipsoidSkinned(m, 0f, 1.70f, -0.025f, 0.172f, 0.155f, 0.145f,
                12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.35f, 0.14f, B_HEAD, 0.75f, B_CHEST, 0.25f);
    }

    /** Traditional 3-Stacked-Snowball Snowman Body (Big Round Bottom Snowball + Plump Middle Snowball + 3 Sculpted 3D Black Coal Buttons!). */
    private static void buildSnowmanBody(SkinnedMesh m) {
        // 1. Big Plump Round Bottom Snowball seated low & wide (leaves sturdy snowy legs peeking underneath so he can still dance & kick!)
        buildEllipsoidSkinned(m, 0f, 0.76f, 0.004f, 0.348f, 0.312f, 0.325f,
                18, 12, 0.52f, 0.34f, 0.98f, 0.48f, 0.85f, 0.18f, B_PELVIS, 0.90f, B_SPINE, 0.10f);
        // 2. Plump Round Middle Snowball forming his traditional snowman torso!
        buildEllipsoidSkinned(m, 0f, 1.24f, 0.008f, 0.268f, 0.242f, 0.250f,
                18, 12, 0.52f, 0.06f, 0.98f, 0.34f, 0.85f, 0.18f, B_CHEST, 0.75f, B_SPINE, 0.25f);
        // 3. Three Crisp Evenly-Spaced Chunky 3D Matte-Black Coal Lump Buttons pressed right into the front of the middle snowball!
        float[] by = {1.355f, 1.250f, 1.145f};
        float[] bz = {0.228f, 0.254f, 0.232f};
        for (int i = 0; i < 3; i++) {
            buildEllipsoidSkinned(m, 0f, by[i], bz[i], 0.036f, 0.033f, 0.026f,
                    10, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.50f, 0.35f, B_CHEST, 0.85f, B_SPINE, 0.15f);
        }
    }

    /** Cute Fluffy Corgi Details: Plush White Chest Fur Puff, Wet Black Dog Nose & Antique-Brass Denim Overall Buttons aligned to Corgi's Real Stubby Skeleton! */
    private static void buildCorgiDetails(SkinnedMesh m) {
        float hCy = m.restPos[B_HEAD][1] + 0.095f;
        float hCz = m.restPos[B_HEAD][2] + 0.006f;
        float shY = m.restPos[B_L_UARM][1];

        // 1. Plush Fluffy Snowy-White Corgi Chest Fur Puff right above his denim overall bib
        buildEllipsoidSkinned(m, 0f, shY + 0.045f, hCz + 0.125f, 0.168f, 0.105f, 0.108f,
                14, 8, 0.12f, 0.765f, 0.42f, 0.825f, 0.14f, 0.08f, B_CHEST, 0.55f, B_NECK, 0.45f);

        // 2. Sculpted 3D Glossy Black Wet Dog Nose perched snugly on the tip of his canine muzzle!
        buildEllipsoidSkinned(m, 0f, hCy - 0.014f, hCz + 0.280f, 0.044f, 0.030f, 0.026f,
                12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.16f, 0.96f, B_HEAD, 1f, B_HEAD, 0f);

        // 3. Two 3D Antique-Brass Denim Overall Buttons on the front overall bib straps!
        for (int side = -1; side <= 1; side += 2) {
            buildEllipsoidSkinned(m, side * 0.096f, shY - 0.085f, 0.214f, 0.020f, 0.020f, 0.012f,
                    10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.40f, 0.85f, B_CHEST, 1f, B_CHEST, 0f);
        }
    }

    /** Majestic Floor-Length Flowing Arcane Wizard Robe Skirt with pleated folds. */
    private static void buildWizardRobeSkirt(SkinnedMesh m) {
        float[] ys = {0.10f, 0.38f, 0.66f, 0.90f, 1.06f};
        float[] rx = {0.36f, 0.31f, 0.27f, 0.22f, 0.185f};
        float[] rz = {0.32f, 0.27f, 0.23f, 0.19f, 0.155f};
        int sides = lodBuild ? 10 : 24;
        int[][] g = new int[ys.length][sides + 1];
        for (int r = 0; r < ys.length; r++) {
            float t = 1f - r / (float) (ys.length - 1);
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float pleat = 1f + 0.08f * t * (float) Math.sin(th * 8f);
                float x = rx[r] * pleat * (float) Math.sin(th);
                float z = rz[r] * pleat * (float) Math.cos(th);
                g[r][s] = m.addVert(x, ys[r], z, 0.52f + frac * 0.46f, 0.34f + t * 0.15f, 0.65f, 0.14f, B_PELVIS, 1f, B_PELVIS, 0f);
            }
            m.addSeamPair(g[r][0], g[r][sides]);
        }
        for (int r = 0; r < ys.length - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
            }
        }
    }

    private static void buildLeg(SkinnedMesh m, CharacterModel cm, float sideSign, int bThigh, int bShin, int bFoot, boolean femaleProp) {
        float hipX = sideSign * m.hipSpan;
        float hipJY = m.restPos[bThigh][1];
        float kneeY = m.restPos[bShin][1];
        float ankleY = m.restPos[bFoot][1];
        boolean flares = (cm.bottomsIdx == 5);
        float wScale = (m.isWerewolf) ? 1.38f
                : ((m.isTimothy) ? 0.78f
                : ((m.isDuck) ? 1.05f
                : ((m.isBunny) ? 1.12f
                : ((m.isFox) ? 1.02f
                : ((cm.outfitIdx == 41 || cm.bottomsIdx == 30) ? 1.24f
                : ((cm.outfitIdx == 38) ? 1.24f
                : ((cm.outfitIdx == 37) ? 1.18f
                : ((cm.outfitIdx == 36) ? 1.38f
                : ((cm.outfitIdx == 25) ? 1.40f : ((cm.outfitIdx == 30) ? 1.28f : ((cm.outfitIdx == 32) ? 0.84f : ((cm.outfitIdx == 33) ? 1.22f : (femaleProp ? 1.0f : 1.08f)))))))))))));

        float[] ys;
        if (m.isCorgi || m.isGingy || m.isTimothy || m.isDuck || m.isBunny || m.isFox) {
            // Smoothly distribute all 20 leg rings across custom animal leg length!
            ys = new float[20];
            float yTop = hipJY + 0.022f, yBot = ankleY - 0.004f;
            for (int k = 0; k < 20; k++) {
                float f = k / 19f;
                ys[k] = yTop + (yBot - yTop) * f;
            }
        } else {
            ys = new float[]{
                    hipJY + 0.030f, hipJY - 0.010f, hipJY - 0.052f, hipJY - 0.068f,
                    hipJY - 0.105f, hipJY - 0.155f, hipJY - 0.195f, hipJY - 0.212f,
                    hipJY - 0.265f, hipJY - 0.325f, hipJY - 0.380f, kneeY + 0.015f,
                    kneeY - 0.015f, kneeY - 0.055f, kneeY - 0.115f, kneeY - 0.180f,
                    kneeY - 0.255f, kneeY - 0.335f, ankleY + 0.025f, ankleY - 0.005f
            };
        }
        float[] rx = {
                0.098f, 0.094f, 0.088f, 0.084f,
                0.079f, 0.073f, 0.068f, 0.068f,
                0.064f, 0.059f, 0.054f, 0.052f,
                0.050f, 0.055f, 0.062f, 0.060f,
                0.051f, 0.042f, 0.039f, 0.042f
        };
        float[] rz = {
                0.102f, 0.098f, 0.091f, 0.086f,
                0.082f, 0.076f, 0.070f, 0.070f,
                0.066f, 0.061f, 0.056f, 0.054f,
                0.052f, 0.058f, 0.068f, 0.066f,
                0.054f, 0.044f, 0.041f, 0.045f
        };
        float[] czOff = {
                0.000f, 0.002f, 0.003f, 0.003f,
                0.004f, 0.004f, 0.003f, 0.003f,
                0.002f, 0.002f, 0.003f, 0.004f,
                0.002f, -0.004f, -0.010f, -0.008f,
                -0.004f, 0.000f, 0.002f, 0.004f
        };
        float[] vs = {
                0.510f, 0.542f, 0.570f, 0.578f,
                0.614f, 0.654f, 0.694f, 0.706f,
                0.738f, 0.768f, 0.794f, 0.812f,
                0.826f, 0.844f, 0.868f, 0.892f,
                0.914f, 0.934f, 0.952f, 0.970f
        };

        int sides = lodBuild ? 7 : 16;
        int step = lodBuild ? 2 : 1;
        int rings = (ys.length - 1) / step + 1;
        int[][] grid = new int[rings][sides + 1];

        for (int ri = 0; ri < rings; ri++) {
            int r = Math.min(ys.length - 1, ri * step);
            float y = ys[r];
            float fl = (flares && r >= 14) ? (1f + (r - 13) * 0.22f) : 1f;
            int bA, bB; float wA, wB;
            if (y > hipJY - 0.05f) {
                float t = clamp01((y - (hipJY - 0.05f)) / 0.09f);
                bA = bThigh; bB = B_PELVIS; wA = 1f - t * 0.65f; wB = t * 0.65f;
            } else if (y > kneeY + 0.055f) {
                bA = bThigh; bB = bShin; wA = 1f; wB = 0f;
            } else if (y >= kneeY - 0.055f) {
                float t = clamp01(((kneeY + 0.055f) - y) / 0.110f);
                bA = bThigh; bB = bShin; wA = 1f - t; wB = t;
            } else if (y > ankleY + 0.035f) {
                bA = bShin; bB = bFoot; wA = 1f; wB = 0f;
            } else {
                float t = clamp01(((ankleY + 0.035f) - y) / 0.045f);
                bA = bShin; bB = bFoot; wA = 1f - t * 0.75f; wB = t * 0.75f;
            }
            float specVal = (vs[r] >= 0.945f) ? 0.55f : ((vs[r] >= 0.70f) ? 0.22f : 0.16f);
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float duckTaper = (m.isDuck && r >= 8) ? 0.68f : 1.0f; // Plump feathered duck drumstick thigh -> slim orange duck shin!
                float rxUse = m.isGingy ? (0.084f - 0.014f * (r / 19f)) : (rx[r] * wScale * fl * duckTaper);
                float rzUse = m.isGingy ? (0.058f - 0.008f * (r / 19f)) : (rz[r] * wScale * fl * duckTaper);
                float x = hipX + rxUse * (float) Math.sin(theta);
                float z = (m.isGingy ? 0f : czOff[r]) + rzUse * (float) Math.cos(theta);
                grid[ri][s] = m.addVert(x, y, z, 0.506f + frac * 0.238f, vs[r], 0.90f, specVal, bA, wA, bB, wB);
            }
            m.addSeamPair(grid[ri][0], grid[ri][sides]);
        }

        for (int r = 0; r < rings - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r][s + 1]);
                m.addTri(grid[r][s], grid[r + 1][s], grid[r + 1][s + 1]);
            }
        }

        // Footwear geometry (Stage Boots, Chunky Sneakers/Hover Kicks, Platform Boots, Roller Skates, Santa Cuffed Boots, Cyber Wedge Boots!)
        boolean isHeel = (cm.shoesIdx == 0 || cm.shoesIdx == 1 || cm.shoesIdx == 7 || cm.shoesIdx == 13);
        boolean isSkate = (cm.shoesIdx == 4 || cm.shoesIdx == 9);
        boolean isPlatform = (cm.shoesIdx == 6 || cm.shoesIdx == 8);
        float footScale = (cm.shoesIdx == 16) ? 1.38f : ((cm.shoesIdx == 25) ? 1.16f : 1.0f); // Iconic GIANT BIGFOOT FEET & Chunky Lunar Boots!
        if (cm.shoesIdx == 10 || cm.shoesIdx == 24) {
            // Iconic folded leather boot cuff around lower shin (Santa boots & Farmer tall brown rubber farm boots!)
            buildTaperedCylinderSkinned(m, hipX, ankleY + 0.095f, 0f, ankleY + 0.215f,
                    0.068f, 0.082f, lodBuild ? 7 : 14, 0.52f, 0.86f, 0.73f, 0.92f, 0.55f, 0.28f, bShin);
        }
        if (cm.bottomsIdx == 23) {
            // Skateboarder: Chunky scuffed matte-black protective vert KNEE PADS
            buildEllipsoidSkinned(m, hipX, kneeY - 0.010f, 0.032f, 0.072f, 0.078f, 0.068f,
                    12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.60f, 0.28f, bShin, 0.62f, bThigh, 0.38f);
        }
        if (cm.shoesIdx == 22) {
            // Gingy Stubby Rounded Gingerbread Cookie Feet (chunky flat-ish cookie base, no sneaker!)
            buildEllipsoidSkinned(m, hipX, ankleY - 0.018f, 0.012f, 0.072f, 0.044f, 0.062f,
                    12, 8, 0.52f, 0.955f, 0.73f, 0.994f, 0.80f, 0.16f, bFoot, 1f, bFoot, 0f);
        } else if (m.isTimothy || cm.shoesIdx == 23) {
            // Timothy Termite: Cute Glossy Dark-Amber 2-Prong Cartoon Bug Feet (clean low outScale so ZERO black artifacts!)
            buildEllipsoidSkinned(m, hipX, ankleY - 0.026f, 0.056f, 0.044f, 0.028f, 0.095f,
                    12, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.24f, 0.45f, bFoot, 1f, bFoot, 0f);
            if (!lodBuild) {
                for (int t = -1; t <= 1; t += 2) {
                    buildEllipsoidSkinned(m, hipX + t * 0.024f, ankleY - 0.032f, 0.132f,
                            0.018f, 0.018f, 0.036f, 8, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.20f, 0.48f, bFoot, 1f, bFoot, 0f);
                }
            }
        } else if (m.isDuck) {
            // Reworked Disco Duck: CLEAN Bright Tangerine-Orange Webbed Duck Feet (plump low-outline geometry = ZERO black blobs!)
            buildEllipsoidSkinned(m, hipX, ankleY - 0.034f, 0.072f, 0.104f, 0.030f, 0.112f,
                    14, 8, 0.08f, 0.80f, 0.44f, 0.96f, 0.18f, 0.28f, bFoot, 1f, bFoot, 0f);
            float[] toeX = {-0.068f, 0f, 0.068f};
            float[] toeZ = { 0.142f, 0.162f, 0.142f};
            for (int t = 0; t < 3; t++) {
                buildEllipsoidSkinned(m, hipX + toeX[t], ankleY - 0.036f, toeZ[t],
                        0.026f, 0.024f, 0.056f, 10, 6, 0.08f, 0.80f, 0.44f, 0.96f, 0.16f, 0.30f, bFoot, 1f, bFoot, 0f);
            }
        } else if (m.isBunny) {
            // Reworked Pop Bunny: Iconic OVERSIZED LONG PLUSH BUNNY THUMPER HIND FEET with 3 plump rabbit toes!
            buildEllipsoidSkinned(m, hipX, ankleY - 0.034f, 0.092f, 0.068f, 0.042f, 0.165f,
                    14, 8, 0.08f, 0.80f, 0.44f, 0.96f, 0.76f, 0.16f, bFoot, 1f, bFoot, 0f);
            if (!lodBuild) {
                for (int t = -1; t <= 1; t++) {
                    buildEllipsoidSkinned(m, hipX + t * 0.032f, ankleY - 0.042f, 0.232f - Math.abs(t) * 0.016f,
                            0.024f, 0.024f, 0.034f, 8, 6, 0.08f, 0.80f, 0.44f, 0.96f, 0.58f, 0.16f, bFoot, 1f, bFoot, 0f);
                }
            }
        } else if (m.isFox) {
            // Reworked DJ Fox: Sleek charcoal-black canine fox hind-paws with 3 cute rounded fox toes!
            buildEllipsoidSkinned(m, hipX, ankleY - 0.030f, 0.064f, 0.054f, 0.038f, 0.118f,
                    12, 8, 0.52f, 0.955f, 0.73f, 0.994f, 0.76f, 0.22f, bFoot, 1f, bFoot, 0f);
            if (!lodBuild) {
                for (int t = -1; t <= 1; t++) {
                    buildEllipsoidSkinned(m, hipX + t * 0.026f, ankleY - 0.042f, 0.166f - Math.abs(t) * 0.014f,
                            0.018f, 0.018f, 0.026f, 8, 6, 0.52f, 0.955f, 0.73f, 0.994f, 0.58f, 0.22f, bFoot, 1f, bFoot, 0f);
                }
            }
        } else if (m.isWerewolf) {
            // Reworked Werewolf: Massive shaggy bare wolf hind-paws with 3 prominent curved ivory-white razor claws!
            buildEllipsoidSkinned(m, hipX, ankleY - 0.034f, 0.082f, 0.076f, 0.050f, 0.145f,
                    14, 8, 0.08f, 0.54f, 0.44f, 0.72f, 0.82f, 0.18f, bFoot, 1f, bFoot, 0f);
            if (!lodBuild) {
                for (int t = -1; t <= 1; t++) {
                    float tx = hipX + t * 0.036f;
                    float tz = 0.205f - Math.abs(t) * 0.014f;
                    buildEllipsoidSkinned(m, tx, ankleY - 0.044f, tz, 0.022f, 0.022f, 0.032f,
                            8, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.58f, 0.18f, bFoot, 1f, bFoot, 0f);
                    // Curved razor ivory wolf claw sticking cleanly out of each toe!
                    emitSolidTube(m,
                            new float[]{tx, tx, tx},
                            new float[]{ankleY - 0.042f, ankleY - 0.036f, ankleY - 0.056f},
                            new float[]{tz + 0.020f, tz + 0.054f, tz + 0.078f},
                            new float[]{0.011f, 0.008f, 0.002f},
                            0.08f, 0.80f, 0.44f, 0.96f, 0.48f, 0.65f, bFoot);
                }
            }
        } else {
            buildEllipsoidSkinned(m, hipX, ankleY - 0.030f, 0.066f * footScale, (isHeel ? 0.048f : 0.056f) * footScale,
                    (isHeel ? 0.036f : 0.044f) * (cm.shoesIdx == 16 ? 1.15f : 1f), 0.118f * footScale,
                    14, 8, 0.52f, 0.955f, 0.73f, 0.994f, 0.85f, 0.62f, bFoot, 1f, bFoot, 0f);
            if (isHeel) {
                buildTaperedCylinderSkinned(m, hipX, ankleY - 0.080f, -0.015f, ankleY - 0.020f,
                        0.016f, 0.022f, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.65f, 0.45f, bFoot);
                buildEllipsoidSkinned(m, hipX, ankleY - 0.068f, 0.088f, 0.044f, 0.014f, 0.072f,
                        10, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.65f, 0.35f, bFoot, 1f, bFoot, 0f);
            } else if (isSkate) {
                // 4 glowing retro/galaxy skate wheels!
                float[][] wh = {{-0.044f, 0.105f}, {0.044f, 0.105f}, {-0.044f, -0.008f}, {0.044f, -0.008f}};
                for (float[] w : wh) {
                    buildEllipsoidSkinned(m, hipX + w[0], ankleY - 0.072f, w[1], 0.020f, 0.024f, 0.024f,
                            8, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.55f, 0.70f, bFoot, 1f, bFoot, 0f);
                }
            } else if (cm.shoesIdx == 11 || cm.shoesIdx == 16 || cm.shoesIdx == 21) {
                // Barefoot Dojo / Giant Bigfoot Feet / Fluffy Corgi Dog Paws (no sneaker sole!)
                if (cm.shoesIdx == 21 && !lodBuild) {
                    // Cute rounded sculpted Corgi hind-paw toes!
                    for (int t = -1; t <= 1; t++) {
                        buildEllipsoidSkinned(m, hipX + t * 0.026f, ankleY - 0.044f, 0.162f - Math.abs(t) * 0.012f,
                                0.018f, 0.018f, 0.024f, 8, 6, 0.52f, 0.955f, 0.73f, 0.994f, 0.55f, 0.18f, bFoot, 1f, bFoot, 0f);
                    }
                }
            } else if (cm.shoesIdx == 15) {
                // Duder's Brown Jelly / Slide Sandals (thin dark sole + crossed sandal strap!)
                buildEllipsoidSkinned(m, hipX, ankleY - 0.062f, 0.066f, 0.056f, 0.012f, 0.122f,
                        10, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.60f, 0.30f, bFoot, 1f, bFoot, 0f);
                buildEllipsoidSkinned(m, hipX, ankleY - 0.022f, 0.072f, 0.056f, 0.024f, 0.036f,
                        10, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.30f, bFoot, 1f, bFoot, 0f);
            } else if (cm.shoesIdx == 24) {
                // Farmer Sturdy Chestnut-Brown Rubber Farm Boots with Chunky Warm-Tan Sole (matching reference!)
                buildEllipsoidSkinned(m, hipX, ankleY - 0.064f, 0.066f, 0.060f, 0.022f, 0.126f,
                        12, 6, 0.90f, 0.885f, 0.98f, 0.935f, 0.42f, 0.26f, bFoot, 1f, bFoot, 0f);
            } else {
                // Chunky sneakers / Neon Hover Kicks / Holo Platform Boots / Steel Sabatons sole
                float soleU = isPlatform ? 0.90f : 0.77f;
                buildEllipsoidSkinned(m, hipX, ankleY - 0.064f, 0.064f, 0.056f, isPlatform ? 0.026f : 0.018f, 0.122f,
                        12, 6, soleU, 0.91f, soleU + 0.08f, 0.98f, 0.70f, 0.55f, bFoot, 1f, bFoot, 0f);
            }
        }
    }

    private static void buildArmAndHand(SkinnedMesh m, CharacterModel cm, float sideSign, int bUarm, int bFarm, int bHand, boolean femaleProp, float yOff, float zOff) {
        float sx = m.restPos[bUarm][0];
        float shY = m.restPos[bUarm][1];
        float elbY = m.restPos[bFarm][1];
        float wriY = m.restPos[bHand][1];
        float zBase = m.restPos[bUarm][2] + zOff;
        float aScale = (m.isWerewolf) ? 1.48f
                : ((m.isTimothy) ? 0.82f
                : ((m.isDuck) ? 1.35f
                : ((m.isBunny) ? 1.16f
                : ((m.isFox) ? 1.10f
                : ((cm.outfitIdx == 41) ? 1.38f
                : ((cm.outfitIdx == 38) ? 1.50f
                : ((cm.outfitIdx == 37) ? 1.32f
                : ((cm.outfitIdx == 36) ? 0.46f
                : ((cm.outfitIdx == 25) ? 1.62f : ((cm.outfitIdx == 30) ? 1.48f : ((cm.outfitIdx == 32) ? 0.82f : ((cm.outfitIdx == 33) ? 1.38f : (femaleProp ? 1.0f : 1.24f)))))))))))));

        float[] ys;
        if (m.isCorgi || m.isGingy || m.isTimothy || m.isDuck || m.isBunny || m.isFox) {
            // Smoothly distribute all 15 arm/wing rings across custom animal limb length!
            ys = new float[15];
            float yTop = shY + 0.018f, yBot = wriY - 0.048f;
            for (int k = 0; k < 15; k++) {
                float f = k / 14f;
                ys[k] = yTop + (yBot - yTop) * f;
            }
        } else {
            ys = new float[]{
                    shY + 0.026f, shY + 0.004f, shY - 0.028f, shY - 0.078f,
                    shY - 0.145f, shY - 0.210f, elbY + 0.018f, elbY - 0.018f,
                    elbY - 0.068f, elbY - 0.128f, elbY - 0.185f, wriY + 0.008f,
                    wriY - 0.022f, wriY - 0.052f, wriY - 0.074f
            };
        }
        float[] rx = {
                0.040f, 0.046f, 0.043f, 0.039f,
                0.036f, 0.033f, 0.031f, 0.031f,
                0.033f, 0.030f, 0.025f, 0.021f,
                0.026f, 0.028f, 0.020f
        };
        float[] rz = {
                0.040f, 0.046f, 0.044f, 0.040f,
                0.037f, 0.033f, 0.031f, 0.031f,
                0.032f, 0.028f, 0.023f, 0.018f,
                0.014f, 0.012f, 0.009f
        };

        int sides = lodBuild ? 6 : 14;
        int step = lodBuild ? 2 : 1;
        int rings = (ys.length - 1) / step + 1;
        int[][] grid = new int[rings][sides + 1];

        for (int ri = 0; ri < rings; ri++) {
            int r = Math.min(ys.length - 1, ri * step);
            float y = ys[r];
            float vVal = 0.512f + (r / (float) (ys.length - 1)) * 0.345f;
            float sc = (r >= 12) ? (femaleProp ? 1.0f : 1.12f) : aScale;
            int bA, bB; float wA, wB;
            if (y > shY - 0.015f) {
                float t = clamp01((y - (shY - 0.015f)) / 0.045f);
                bA = bUarm; bB = B_CHEST; wA = 1f - t * 0.62f; wB = t * 0.62f;
            } else if (y > elbY + 0.038f) {
                bA = bUarm; bB = bFarm; wA = 1f; wB = 0f;
            } else if (y >= elbY - 0.038f) {
                float t = clamp01(((elbY + 0.038f) - y) / 0.076f);
                bA = bUarm; bB = bFarm; wA = 1f - t; wB = t;
            } else if (y > wriY + 0.020f) {
                bA = bFarm; bB = bHand; wA = 1f; wB = 0f;
            } else if (y >= wriY - 0.012f) {
                float t = clamp01(((wriY + 0.020f) - y) / 0.032f);
                bA = bFarm; bB = bHand; wA = 1f - t; wB = t;
            } else {
                bA = bHand; bB = bHand; wA = 1f; wB = 0f;
            }

            float xOff = (r == 0) ? (-sideSign * 0.018f) : ((r == 1) ? (-sideSign * 0.006f) : 0f);
            float oScale = (r == 0) ? 0.0f : ((r >= 11) ? 0.52f : 0.80f);

            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float rxA, rzA, zOffA = 0f;
                if (m.isGingy) {
                    rxA = 0.068f - 0.010f * (r / 14f);
                    rzA = 0.046f - 0.006f * (r / 14f);
                } else if (m.isDuck) {
                    // REAL FLAT BROAD FEATHERED DUCK WING BLADE (slim thickness in X, wide feathered airfoil sweeping back in Z!)
                    float rf = r / 14f;
                    float bell = (float) Math.sin(Math.min(1f, rf * 1.08f) * Math.PI * 0.82f + 0.25f);
                    rxA = 0.028f + 0.016f * (1f - rf);
                    rzA = 0.056f + 0.062f * bell;
                    zOffA = -0.024f * bell;
                } else {
                    rxA = rx[r] * sc;
                    rzA = rz[r] * sc;
                }
                float x = sx + xOff + rxA * (float) Math.sin(theta);
                float z = zBase + zOffA + rzA * (float) Math.cos(theta);
                grid[ri][s] = m.addVert(x, y + yOff, z, 0.760f + frac * 0.230f, vVal, oScale, 0.14f, bA, wA, bB, wB);
            }
            m.addSeamPair(grid[ri][0], grid[ri][sides]);
        }

        int cTop = m.addVert(sx - sideSign * 0.020f, shY + 0.036f + yOff, zBase, 0.87f, 0.512f, 0.0f, 0.12f, B_CHEST, 0.75f, bUarm, 0.25f);
        for (int s = 0; s < sides; s++) m.addTri(cTop, grid[0][s], grid[0][s + 1]);
        for (int r = 0; r < rings - 1; r++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(grid[r][s], grid[r + 1][s + 1], grid[r][s + 1]);
                m.addTri(grid[r][s], grid[r + 1][s], grid[r + 1][s + 1]);
            }
        }
        int cPalmEnd = m.addVert(sx, wriY - 0.082f + yOff, 0.002f + zBase, 0.87f, 0.85f, 0.45f, 0.14f, bHand, 1f, bHand, 0f);
        for (int s = 0; s < sides; s++) m.addTri(cPalmEnd, grid[rings - 1][s + 1], grid[rings - 1][s]);

        if (cm.outfitIdx == 18) {
            // Plush puffy snow-white Santa fur cuffs around both wrists!
            buildEllipsoidSkinned(m, sx, wriY + 0.042f, 0f, 0.064f, 0.056f, 0.064f,
                    12, 8, 0.04f, 0.56f, 0.44f, 0.92f, 0.80f, 0.16f, bFarm, 1f, bFarm, 0f);
        } else if (cm.outfitIdx == 34) {
            // Skateboarder: Chunky matte-black protective vert ELBOW PADS
            buildEllipsoidSkinned(m, sx, elbY - 0.005f, -0.012f, 0.052f, 0.056f, 0.056f,
                    10, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.28f, bFarm, 0.60f, bUarm, 0.40f);
        }
        if (!lodBuild) {
            if (cm.outfitIdx == 36) {
                // Snowman Gnarled Dark Wooden Twig-Claw Fingers sprouting from stick hands (menacing branch claws!)
                float[][] claws = {
                        {-0.030f, 0.022f, 0.055f}, {-0.010f, 0.018f, 0.072f},
                        { 0.014f, 0.012f, 0.068f}, { 0.032f, -0.002f, 0.050f}
                };
                for (float[] cl : claws) {
                    emitSolidTube(m,
                            new float[]{sx + cl[0] * 0.4f * sideSign, sx + cl[0] * 0.9f * sideSign, sx + cl[0] * 1.15f * sideSign},
                            new float[]{wriY - 0.048f, wriY - 0.048f - cl[2] * 0.62f, wriY - 0.048f - cl[2]},
                            new float[]{cl[1] * 0.4f, cl[1] + 0.018f, cl[1] + 0.032f},
                            new float[]{0.0095f, 0.0072f, 0.0038f},
                            0.78f, 0.56f, 0.96f, 0.84f, 0.48f, 0.16f, bHand);
                }
            } else if (m.isDuck) {
                // Reworked Disco Duck: 5 Clean Layered Sculpted 3D Golden Primary Wingtip Feathers (low outScale = zero black lines!)
                for (int f = 0; f < 5; f++) {
                    float ff = f / 4f; // 0 = front leading feather, 1 = rear trailing feather
                    float fLen = 0.095f + 0.035f * (1f - Math.abs(ff - 0.35f));
                    float fz = 0.048f - ff * 0.135f;
                    float fy = wriY - 0.025f - fLen * 0.45f + ff * 0.048f;
                    buildEllipsoidSkinned(m, sx + sideSign * 0.006f, fy, fz,
                            0.018f, fLen * 0.62f, 0.026f, 10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.20f, 0.18f, bHand, 0.80f, bFarm, 0.20f);
                }
            } else if (m.isTimothy) {
                // Timothy Termite: Cute Glossy 2-Prong Cartoon Bug Hands (clean low outScale!)
                buildEllipsoidSkinned(m, sx, wriY - 0.052f + yOff, 0.004f + zBase, 0.032f, 0.034f, 0.030f,
                        10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.24f, 0.45f, bHand, 1f, bHand, 0f);
                for (int t = -1; t <= 1; t += 2) {
                    buildEllipsoidSkinned(m, sx + t * 0.018f, wriY - 0.084f + yOff, 0.010f + zBase,
                            0.013f, 0.024f, 0.015f, 8, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.20f, 0.48f, bHand, 1f, bHand, 0f);
                }
            } else if (m.isBunny || m.isFox) {
                // Reworked Pop Bunny (creamy-white rabbit paw) & DJ Fox (charcoal-black canine paw): Plump 3-toed animal paws (NO human fingers!)
                float pawU0 = m.isBunny ? 0.08f : 0.77f, pawV0 = m.isBunny ? 0.80f : 0.79f;
                float pawU1 = m.isBunny ? 0.44f : 0.98f, pawV1 = m.isBunny ? 0.96f : 0.86f;
                buildEllipsoidSkinned(m, sx, wriY - 0.052f, 0.006f, 0.044f, 0.044f, 0.038f,
                        10, 8, pawU0, pawV0, pawU1, pawV1, 0.55f, 0.16f, bHand, 1f, bHand, 0f);
                for (int t = -1; t <= 1; t++) {
                    buildEllipsoidSkinned(m, sx + t * 0.021f, wriY - 0.086f, 0.016f - Math.abs(t) * 0.005f,
                            0.015f, 0.018f, 0.018f, 8, 6, pawU0, pawV0, pawU1, pawV1, 0.45f, 0.16f, bHand, 1f, bHand, 0f);
                }
            } else if (m.isWerewolf) {
                // Reworked Werewolf: Heavy Furry Lycan Beast Paws with 4 Curved Razor Ivory-White 3D Wolf Claws!
                buildEllipsoidSkinned(m, sx, wriY - 0.056f, 0.008f, 0.058f, 0.054f, 0.050f,
                        10, 8, 0.08f, 0.54f, 0.44f, 0.72f, 0.62f, 0.18f, bHand, 1f, bHand, 0f);
                for (int c = 0; c < 4; c++) {
                    float cx = sx + (c - 1.5f) * 0.024f * sideSign;
                    float cz = 0.022f - Math.abs(c - 1.5f) * 0.008f;
                    emitSolidTube(m,
                            new float[]{cx, cx, cx},
                            new float[]{wriY - 0.075f, wriY - 0.118f, wriY - 0.152f},
                            new float[]{cz, cz + 0.026f, cz + 0.042f},
                            new float[]{0.011f, 0.0075f, 0.002f},
                            0.08f, 0.80f, 0.44f, 0.96f, 0.48f, 0.65f, bHand);
                }
            } else if (cm.outfitIdx == 38) {
                // Gingy Rounded Mitten/Paddle Cookie Hands (smooth baked biscuit end, NO human fingers!)
                buildEllipsoidSkinned(m, sx, wriY - 0.050f, 0.0f, 0.060f, 0.062f, 0.044f,
                        12, 8, 0.77f, 0.79f, 0.98f, 0.86f, 0.56f, 0.16f, bHand, 1f, bHand, 0f);
            } else if (cm.outfitIdx == 37) {
                // Adorable Fluffy Rounded Corgi Front Dog Paws with 3 plump little paw toes (NO human fingers!)
                buildEllipsoidSkinned(m, sx, wriY - 0.056f, 0.008f, 0.046f, 0.044f, 0.042f,
                        10, 8, 0.77f, 0.79f, 0.98f, 0.86f, 0.52f, 0.14f, bHand, 1f, bHand, 0f);
                for (int t = -1; t <= 1; t++) {
                    buildEllipsoidSkinned(m, sx + t * 0.022f, wriY - 0.088f, 0.020f - Math.abs(t) * 0.006f,
                            0.015f, 0.017f, 0.018f, 8, 6, 0.77f, 0.79f, 0.98f, 0.86f, 0.42f, 0.14f, bHand, 1f, bHand, 0f);
                }
            } else {
                buildEllipsoidSkinned(m, sx - sideSign * 0.022f, wriY - 0.044f, 0.015f, 0.0085f, 0.022f, 0.0085f,
                        8, 6, 0.77f, 0.79f, 0.98f, 0.86f, 0.35f, 0.14f, bHand, 1f, bHand, 0f);
                float[] fxOff = {-0.015f, -0.005f, 0.005f, 0.014f};
                float[] fLen  = {0.029f, 0.033f, 0.030f, 0.023f};
                float[] fzOff = {0.006f, 0.004f, 0.002f, -0.001f};
                for (int f = 0; f < 4; f++) {
                    buildEllipsoidSkinned(m, sx + fxOff[f] * sideSign, wriY - 0.072f - fLen[f] * 0.46f, fzOff[f],
                            0.0058f, fLen[f], 0.0056f, 8, 6, 0.77f, 0.79f, 0.98f, 0.86f, 0.32f, 0.14f, bHand, 1f, bHand, 0f);
                }
            }
        }
    }

    /** 4. Sculpted Stylized Head + Species Anatomy (Fox/Cat/Bunny/Bear/Frog/Bot/Duck)! */
    private static void buildHeadAndSpecies(SkinnedMesh m, CharacterModel cm, boolean femaleProp) {
        float hCy = m.restPos[B_HEAD][1] + 0.095f;
        float hCz = m.restPos[B_HEAD][2] + 0.006f;

        boolean isMascot = !cm.isHuman();
        boolean isBot = (cm.base == CharacterModel.BASE_BOT);
        boolean isBigfoot = (cm.faceIdx == 23 || cm.outfitIdx == 30);
        boolean isAlien = (cm.faceIdx == 25 || cm.outfitIdx == 32);
        boolean isSnowman = (cm.faceIdx == 29 || cm.outfitIdx == 36);
        boolean isCorgi = (cm.faceIdx == 30 || cm.outfitIdx == 37);
        boolean isGingy = (cm.faceIdx == 31 || cm.outfitIdx == 38);
        boolean isTimothy = m.isTimothy;
        boolean isDuck = m.isDuck;
        boolean isBunny = m.isBunny;
        boolean isFox = m.isFox;
        boolean isWerewolf = m.isWerewolf;
        boolean isBubsFace = (cm.faceIdx == 11);
        // Sculpted stylized heads for every character (plush expressive larger heads for Corgi, Gingy, Timothy, Duck, Bunny, Fox & Werewolf!)
        float rxBase = isBot ? 0.182f : (isGingy ? 0.192f : (isCorgi ? 0.168f : (isTimothy ? 0.164f : (isWerewolf ? 0.162f : (isFox || isBunny ? 0.160f : (isDuck ? 0.148f : (isSnowman ? 0.148f : (isAlien ? 0.138f : (isBigfoot ? 0.130f : (isMascot ? 0.126f : (isBubsFace ? 0.125f : (femaleProp ? 0.114f : 0.118f))))))))))));
        float ryBase = isBot ? 0.146f : (isGingy ? 0.184f : (isCorgi ? 0.156f : (isTimothy ? 0.146f : (isWerewolf ? 0.154f : (isFox || isBunny ? 0.148f : (isDuck ? 0.144f : (isSnowman ? 0.142f : (isAlien ? 0.160f : (isBigfoot ? 0.150f : (isMascot ? 0.124f : (femaleProp ? 0.123f : 0.128f)))))))))));
        float rzBase = isBot ? 0.156f : (isGingy ? 0.086f : (isCorgi ? 0.162f : (isTimothy ? 0.158f : (isWerewolf ? 0.160f : (isFox || isBunny ? 0.154f : (isDuck ? 0.144f : (isSnowman ? 0.144f : (isAlien ? 0.146f : (isBigfoot ? 0.126f : (isMascot ? 0.124f : (isBubsFace ? 0.120f : 0.115f)))))))))));
        if (isSnowman) hCy -= 0.015f; // Seat Snowman's snowball head snugly atop his middle snowball!
        if (isGingy) hCy += 0.016f;   // Seat Gingy's big round cookie head cleanly atop his gingerbread shoulders!
        if (isWerewolf) hCy -= 0.012f; // Seat Werewolf's fierce head deeper into his hunched beast shoulders!
        if (isBigfoot) hCy -= 0.018f; // Seat Sasquatch's head lower & deeper into his massive gorilla traps!
        if (isAlien) hCy += 0.014f;   // Slightly elongated graceful extraterrestrial head!

        int latSteps = lodBuild ? 9 : 22, lonSteps = lodBuild ? 12 : 30;
        int[][] grid = new int[latSteps + 1][lonSteps + 1];

        for (int i = 0; i <= latSteps; i++) {
            float lat = i / (float) latSteps;
            float phi = lat * (float) Math.PI;
            float sinP = (float) Math.sin(phi), cosP = (float) Math.cos(phi);
            float jawTaper;
            if (isBot || isSnowman || isGingy) {
                jawTaper = 1.0f;
            } else if (isAlien) {
                // Iconic Bulbous Alien Cranium (wide high dome above eyes, sharp V-taper down to narrow pointy alien chin — exact reference style!)
                float domeExpand = (lat < 0.45f) ? (1.16f - 0.16f * (lat / 0.45f)) : 1.0f;
                float pointyChin = (lat > 0.50f) ? (1.0f - 0.62f * (float) Math.pow((lat - 0.50f) / 0.50f, 1.35)) : 1.0f;
                jawTaper = domeExpand * pointyChin;
            } else if (isDuck) {
                // Clean Charming Cartoon Duck Head Silhouette: Smooth rounded dome + soft gentle cheek fullness!
                float cheekFlare = (lat >= 0.48f && lat < 0.88f) ? (1.0f + 0.12f * (float) Math.sin(((lat - 0.48f) / 0.40f) * Math.PI)) : 0.96f;
                jawTaper = cheekFlare;
            } else if (isTimothy) {
                // Stylized Cartoon Termite Head Capsule: Broad smooth glossy insect head tapering softly toward cheeky mandibles!
                jawTaper = (lat > 0.56f) ? (1.0f - 0.24f * (float) Math.pow((lat - 0.56f) / 0.44f, 1.35)) : 1.0f;
            } else if (isBigfoot) {
                // Iconic conical ape sagittal crest at top (tapers smoothly above brow!) + wide heavy gorilla jaw below!
                float crestTaper = (lat < 0.36f) ? (0.76f + 0.24f * (lat / 0.36f)) : 1.0f;
                float wideJaw = (lat > 0.62f) ? (1.06f - 0.14f * ((lat - 0.62f) / 0.38f)) : 1.0f;
                jawTaper = crestTaper * wideJaw;
            } else {
                jawTaper = (isMascot || !femaleProp)
                        ? (lat > 0.62f ? (1f - 0.28f * (float) Math.pow((lat - 0.62f) / 0.38f, 1.4)) : 1f)
                        : (lat > 0.58f ? (1f - 0.42f * (float) Math.pow((lat - 0.58f) / 0.42f, 1.50)) : 1f);
            }
            float vVal = 0.006f + lat * 0.486f;

            for (int j = 0; j <= lonSteps; j++) {
                float frac = j / (float) lonSteps;
                float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                float x, y, z;
                if (isBot) {
                    // Bulky Chunky Retro CRT Television / Computer Monitor Box (rounded superellipse box!)
                    float sx = Math.signum(sinP * sn) * (float) Math.pow(Math.abs(sinP * sn), 0.34);
                    float sy = Math.signum(cosP) * (float) Math.pow(Math.abs(cosP), 0.34);
                    float sz = Math.signum(sinP * cs) * (float) Math.pow(Math.abs(sinP * cs), 0.34);
                    x = rxBase * sx;
                    y = hCy + ryBase * sy;
                    z = hCz + rzBase * sz;
                } else {
                    x = rxBase * jawTaper * sinP * sn;
                    y = hCy + ryBase * cosP;
                    z = hCz + rzBase * sinP * cs;
                }

                if (cs < 0f && lat > 0.15f && lat < 0.72f) z += (isAlien ? 0.036f : 0.012f) * cs * sinP;
                if (cs > 0.2f && !isBot) {
                    if (isSnowman) {
                        // Sculpted Mean Furrowed V-Brow Ridge overhanging deep recessed angry coal eye sockets!
                        float vBrowLat = 0.42f - 0.07f * Math.min(1f, Math.abs(theta) / 0.55f);
                        float browRidge = gauss(lat, vBrowLat, 0.048f) * gauss(theta, 0f, 0.62f);
                        z += 0.022f * browRidge;
                        float eyePit = gauss(lat, 0.49f, 0.045f) * gauss(Math.abs(theta), 0.34f, 0.19f);
                        z -= 0.015f * eyePit;
                    } else if (isAlien) {
                        // Subtle sculpted bulbous alien brow + curved almond eye bulges + sharp narrow cheekbones!
                        float dome = gauss(lat, 0.26f, 0.14f) * gauss(theta, 0f, 0.85f);
                        z += 0.018f * dome;
                        float eyeLobe = gauss(lat, 0.52f, 0.085f) * gauss(Math.abs(theta), 0.45f, 0.22f);
                        z += 0.012f * eyeLobe;
                        float noseRidge = gauss(lat, 0.62f, 0.055f) * gauss(theta, 0f, 0.10f);
                        z += 0.008f * noseRidge;
                    } else if (isBigfoot) {
                        // Authentic Sculpted Ape / Gorilla Cranium:
                        // 1. Heavy overhanging brow ridge shelf
                        float brow = gauss(lat, 0.39f, 0.055f) * gauss(theta, 0f, 0.58f);
                        z += 0.032f * brow;
                        // 2. Deeply recessed ape eye sockets underneath brow
                        float sockets = gauss(lat, 0.49f, 0.048f) * gauss(Math.abs(theta), 0.36f, 0.22f);
                        z -= 0.016f * sockets;
                        // 3. Broad protruding prognathous gorilla muzzle, flat nose & heavy ape jaw!
                        float muzzle = gauss(lat, 0.67f, 0.13f) * gauss(theta, 0f, 0.52f);
                        z += 0.036f * muzzle;
                        float apeNose = gauss(lat, 0.59f, 0.045f) * gauss(theta, 0f, 0.20f);
                        z += 0.016f * apeNose;
                        float apeCheek = gauss(lat, 0.58f, 0.11f) * gauss(Math.abs(theta), 0.65f, 0.28f);
                        x += Math.signum(sn) * 0.018f * apeCheek;
                    } else if (isCorgi) {
                        // Authentic Expressive Corgi Dog Snout + Extra Fluffy Soft Plush Cheeks!
                        float snout = gauss(lat, 0.58f, 0.125f) * gauss(theta, 0f, 0.38f);
                        z += 0.135f * snout;
                        y -= 0.008f * snout;
                        float bridge = gauss(lat, 0.48f, 0.07f) * gauss(theta, 0f, 0.22f);
                        z += 0.034f * bridge;
                        // Extra soft plush fluffy corgi cheek volume flowing seamlessly into his fluffy white neck!
                        float jowl = gauss(lat, 0.70f, 0.16f) * gauss(Math.abs(theta), 0.74f, 0.38f);
                        x += Math.signum(sn) * 0.056f * jowl;
                        z += 0.016f * jowl;
                    } else if (isWerewolf) {
                        // Reworked Werewolf: Blocky Powerful Wolf Snout + Heavy Overhanging Brow + Fierce Cheek Ruffs + Strong Lower Jaw!
                        float brow = gauss(lat, 0.36f, 0.055f) * gauss(theta, 0f, 0.58f);
                        z += 0.036f * brow;
                        float eyePit = gauss(lat, 0.45f, 0.048f) * gauss(Math.abs(theta), 0.34f, 0.19f);
                        z -= 0.016f * eyePit;
                        // Squared-off muscular upper wolf muzzle bridge (broad & fierce, NOT a pointy cone!)
                        float snout = gauss(lat, 0.57f, 0.115f) * gauss(theta, 0f, 0.42f);
                        z += 0.145f * snout;
                        y -= 0.008f * snout;
                        float bridge = gauss(lat, 0.46f, 0.075f) * gauss(theta, 0f, 0.28f);
                        z += 0.048f * bridge;
                        // Heavy projecting lower wolf jaw!
                        float lowJaw = gauss(lat, 0.74f, 0.095f) * gauss(theta, 0f, 0.36f);
                        z += 0.105f * lowJaw;
                        float ruff = gauss(lat, 0.66f, 0.16f) * gauss(Math.abs(theta), 0.78f, 0.38f);
                        x += Math.signum(sn) * 0.056f * ruff;
                    } else if (isFox) {
                        // Reworked DJ Fox: Sleek Long Tapered 3D Red-Fox Snout + Fluffy Sideways Fox Cheek Tufts!
                        float snout = gauss(lat, 0.59f, 0.115f) * gauss(theta, 0f, 0.30f);
                        z += 0.150f * snout;
                        y -= 0.008f * snout;
                        float bridge = gauss(lat, 0.48f, 0.07f) * gauss(theta, 0f, 0.20f);
                        z += 0.036f * bridge;
                        float cheekRuff = gauss(lat, 0.68f, 0.14f) * gauss(Math.abs(theta), 0.76f, 0.34f);
                        x += Math.signum(sn) * 0.052f * cheekRuff;
                    } else if (isBunny) {
                        // Reworked Pop Bunny: Adorable Protruding Plush Rabbit Muzzle + Big Soft Chubby Bunny Cheek Puffs!
                        float muzzle = gauss(lat, 0.61f, 0.11f) * gauss(theta, 0f, 0.34f);
                        z += 0.088f * muzzle;
                        float cheeks = gauss(lat, 0.66f, 0.14f) * gauss(Math.abs(theta), 0.66f, 0.34f);
                        x += Math.signum(sn) * 0.044f * cheeks;
                        z += 0.022f * cheeks;
                    } else if (isDuck) {
                        // Clean Charming Cartoon Duck Head Sculpting: Soft plump lower cheeks + smooth bill-root bridge!
                        float cheeks = gauss(lat, 0.66f, 0.14f) * gauss(Math.abs(theta), 0.66f, 0.34f);
                        x += Math.signum(sn) * 0.026f * cheeks;
                        z += 0.016f * cheeks;
                        float billRoot = gauss(lat, 0.64f, 0.12f) * gauss(theta, 0f, 0.44f);
                        z += 0.032f * billRoot;
                    } else if (isTimothy) {
                        // Smooth glossy termite forehead dome + subtle insect cheek ridges!
                        float dome = gauss(lat, 0.28f, 0.16f) * gauss(theta, 0f, 0.85f);
                        z += 0.014f * dome;
                        float cheeks = gauss(lat, 0.62f, 0.14f) * gauss(Math.abs(theta), 0.68f, 0.34f);
                        x += Math.signum(sn) * 0.016f * cheeks;
                    } else if (cm.base == CharacterModel.BASE_BEAR) {
                        float snout = gauss(lat, 0.65f, 0.11f) * gauss(theta, 0f, 0.32f);
                        z += 0.040f * snout;
                        y -= 0.006f * snout;
                    } else if (cm.base == CharacterModel.BASE_CAT) {
                        float muzzle = gauss(lat, 0.64f, 0.10f) * gauss(theta, 0f, 0.30f);
                        z += 0.024f * muzzle;
                        float cheek = gauss(lat, 0.62f, 0.10f) * gauss(Math.abs(theta), 0.72f, 0.25f);
                        x += Math.signum(sn) * 0.016f * cheek;
                    } else if (isGingy) {
                        // Perfectly smooth slightly-domed baked gingerbread cookie face (no protruding human nose or chin!)
                        z += 0.004f * (float) Math.cos(theta);
                    } else if (cm.isHuman()) {
                        float eyeBand = gauss(lat, 0.50f, 0.095f) * gauss(Math.abs(theta), 0.44f, 0.24f);
                        z -= 0.005f * eyeBand;
                        float cheek = gauss(lat, 0.60f, 0.095f) * gauss(Math.abs(theta), 0.56f, 0.26f);
                        z += 0.008f * cheek; x += Math.signum(sn) * 0.005f * cheek;
                        float noseTip = gauss(lat, 0.615f, 0.032f) * gauss(theta, 0f, 0.105f);
                        float noseBridge = gauss(lat, 0.540f, 0.045f) * gauss(theta, 0f, 0.085f);
                        z += 0.013f * noseTip + 0.004f * noseBridge;
                        float uLip = gauss(lat, 0.700f, 0.025f) * gauss(theta, 0f, 0.22f);
                        float lLip = gauss(lat, 0.738f, 0.028f) * gauss(theta, 0f, 0.20f);
                        z += 0.007f * uLip + 0.008f * lLip;
                        float chin = gauss(lat, 0.865f, 0.055f) * gauss(theta, 0f, 0.26f);
                        z += (isBubsFace ? 0.014f : 0.008f) * chin; y -= 0.004f * chin;
                        if (isBubsFace) {
                            // Slightly fuller round lower cheeks & expressive pouty chin!
                            float jowl = gauss(lat, 0.72f, 0.12f) * gauss(Math.abs(theta), 0.65f, 0.34f);
                            x += Math.signum(sn) * 0.011f * jowl;
                            z += 0.006f * jowl;
                        }
                    }
                }

                float t = theta / (float) Math.PI;
                float f = 1.48f * t - 0.48f * t * t * t;
                float uVal = 0.250f + 0.244f * f;
                float specVal = isBot ? 0.72f : ((cs > 0.5f && lat > 0.44f && lat < 0.80f) ? 0.22f : 0.12f);
                grid[i][j] = m.addVert(x, y, z, uVal, vVal, 0.78f, specVal, B_HEAD, 1f, B_HEAD, 0f);
            }
            m.addSeamPair(grid[i][0], grid[i][lonSteps]);
        }
        for (int i = 0; i < latSteps; i++) {
            for (int j = 0; j < lonSteps; j++) {
                if (i > 0) m.addTri(grid[i][j], grid[i + 1][j + 1], grid[i][j + 1]);
                if (i < latSteps - 1) m.addTri(grid[i][j], grid[i + 1][j], grid[i + 1][j + 1]);
            }
        }

        // Species-specific 3D head anatomy!
        if (cm.isHuman() && !isBigfoot && !isAlien && !isSnowman && !isGingy && !isTimothy && cm.headgearIdx != 23 && cm.headgearIdx != 24 && cm.headgearIdx != 25) {
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * (rxBase - 0.006f), hCy - 0.014f, hCz - 0.012f,
                        0.016f, 0.028f, 0.020f, 10, 6, 0.78f, 0.80f, 0.96f, 0.86f, 0.58f, 0.12f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (isTimothy) {
            // Timothy Termite: 2 Curved Glossy Dark-Mahogany 3D Termite Mandibles + 2 Long Bouncy Beaded Termite Antennae (skinned to B_HAIR_L/R)!
            for (int side = -1; side <= 1; side += 2) {
                // Curved termite pincer mandible curving forward & gently inward at both corners of his grin!
                emitSolidTube(m,
                        new float[]{side * 0.072f, side * 0.096f, side * 0.074f, side * 0.032f},
                        new float[]{hCy - 0.064f, hCy - 0.072f, hCy - 0.078f, hCy - 0.080f},
                        new float[]{hCz + 0.132f, hCz + 0.192f, hCz + 0.238f, hCz + 0.260f},
                        new float[]{0.026f, 0.022f, 0.016f, 0.007f},
                        0.08f, 0.54f, 0.44f, 0.72f, 0.22f, 0.62f, B_HEAD);
                // Bouncy Beaded Termite Antennae curving playfully up & forward (6 glossy bead segments -> skinned to B_HAIR_L/R!)
                int hBone = (side < 0) ? B_HAIR_L : B_HAIR_R;
                float[] ax = {side * 0.056f, side * 0.088f, side * 0.124f, side * 0.162f, side * 0.194f, side * 0.214f};
                float[] ay = {hCy + 0.134f, hCy + 0.192f, hCy + 0.252f, hCy + 0.304f, hCy + 0.336f, hCy + 0.344f};
                float[] az = {hCz + 0.058f, hCz + 0.084f, hCz + 0.114f, hCz + 0.146f, hCz + 0.172f, hCz + 0.196f};
                for (int b = 0; b < ax.length; b++) {
                    float wH = clamp01(b / 5f);
                    float br = (b == ax.length - 1) ? 0.022f : (0.017f - b * 0.0012f);
                    buildEllipsoidSkinned(m, ax[b], ay[b], az[b], br, br * 1.15f, br,
                            8, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.22f, 0.65f, B_HEAD, 1f - wH * 0.72f, hBone, wH * 0.72f);
                }
            }
        } else if (isCorgi) {
            // Authentic Upright Pembroke Welsh Corgi Ears: WIDE plush base seated flush on head + gently curved outer contour + SOFTLY ROUNDED DOG-EAR TIP (exact match to real corgi photos!)
            for (int side = -1; side <= 1; side += 2) {
                int latE = lodBuild ? 7 : 14, lonE = lodBuild ? 8 : 14;
                float tiltRad = -side * 0.36f; // Cheerful upright corgi ear angle (~20 deg)
                float cT = (float) Math.cos(tiltRad), sT = (float) Math.sin(tiltRad);
                float baseX = side * 0.098f, baseY = hCy + 0.068f, baseZ = hCz - 0.012f;
                int[][] eg = new int[latE + 1][lonE + 1];
                for (int i = 0; i <= latE; i++) {
                    float f = i / (float) latE; // 0 = wide plush base in skull, 1 = soft rounded corgi ear tip!
                    float yLoc = f * 0.255f;
                    // Smooth parabola/super-ellipse profile: wide at base, gently tapering, SOFTLY ROUNDED at the tip (NO sharp anime spike, NO mousy pinch!)
                    float wProf = (float) Math.pow(Math.max(0f, 1.0f - (float) Math.pow(f, 1.85)), 0.55);
                    float earW = 0.098f * wProf;
                    float earT = 0.038f * (1f - f * 0.50f) * Math.max(0.22f, wProf);
                    for (int j = 0; j <= lonE; j++) {
                        float jf = j / (float) lonE;
                        float th = (jf - 0.5f) * (float) (Math.PI * 2.0);
                        float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
                        float lx = earW * sn;
                        float lz = earT * cs - 0.018f * (1f - Math.abs(sn)) * Math.max(0f, cs);
                        float wx = baseX + lx * cT - yLoc * sT;
                        float wy = baseY + lx * sT + yLoc * cT;
                        float wz = baseZ + lz;
                        boolean innerEar = (cs > 0.18f && Math.abs(sn) < 0.72f && f > 0.08f && f < 0.84f);
                        float uVal = innerEar ? (0.14f + jf * 0.22f) : (0.12f + jf * 0.28f);
                        float vVal = innerEar ? (0.82f + f * 0.12f) : (0.56f + f * 0.14f);
                        eg[i][j] = m.addVert(wx, wy, wz, uVal, vVal, 0.20f, 0.10f, B_HEAD, 1f, B_HEAD, 0f);
                    }
                    m.addSeamPair(eg[i][0], eg[i][lonE]);
                }
                for (int i = 0; i < latE; i++) {
                    for (int j = 0; j < lonE; j++) {
                        m.addTri(eg[i][j], eg[i][j + 1], eg[i + 1][j + 1]);
                        m.addTri(eg[i][j], eg[i + 1][j + 1], eg[i + 1][j]);
                    }
                }
            }
        } else if (isWerewolf) {
            // Reworked Werewolf: Broad Sculpted Swept-Back Concave Wolf Ears + Shaggy Cheek Fur Spikes + Distinct Lower Jaw + 3D Wolf Nose + 4 Ivory Fangs!
            for (int side = -1; side <= 1; side += 2) {
                int latE = lodBuild ? 7 : 13, lonE = lodBuild ? 8 : 13;
                float tiltRad = -side * 0.44f;
                float cT = (float) Math.cos(tiltRad), sT = (float) Math.sin(tiltRad);
                float baseX = side * 0.096f, baseY = hCy + 0.088f, baseZ = hCz - 0.018f;
                int[][] eg = new int[latE + 1][lonE + 1];
                for (int i = 0; i <= latE; i++) {
                    float f = i / (float) latE;
                    float yLoc = f * 0.255f;
                    float earW = 0.078f * (1f - f * 0.86f);
                    float earT = 0.034f * (1f - f * 0.72f);
                    for (int j = 0; j <= lonE; j++) {
                        float jf = j / (float) lonE;
                        float th = (jf - 0.5f) * (float) (Math.PI * 2.0);
                        float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
                        float lx = earW * sn;
                        float lz = earT * cs - 0.016f * (1f - Math.abs(sn)) * Math.max(0f, cs) - 0.085f * f;
                        float wx = baseX + lx * cT - yLoc * sT;
                        float wy = baseY + lx * sT + yLoc * cT;
                        float wz = baseZ + lz;
                        eg[i][j] = m.addVert(wx, wy, wz, 0.12f + jf * 0.28f, 0.56f + f * 0.14f, 0.28f, 0.14f, B_HEAD, 1f, B_HEAD, 0f);
                    }
                    m.addSeamPair(eg[i][0], eg[i][lonE]);
                }
                for (int i = 0; i < latE; i++) {
                    for (int j = 0; j < lonE; j++) {
                        m.addTri(eg[i][j], eg[i][j + 1], eg[i + 1][j + 1]);
                        m.addTri(eg[i][j], eg[i + 1][j + 1], eg[i + 1][j]);
                    }
                }
                // Wild jagged sideways wolf cheek-ruff spikes (breaks up any round head look!)
                if (!lodBuild) {
                    for (int t = 0; t < 2; t++) {
                        float y0 = hCy - 0.025f - t * 0.042f;
                        emitHairLockTube(m,
                                new float[]{side * 0.148f, side * 0.215f, side * 0.258f},
                                new float[]{y0, y0 - 0.022f, y0 - 0.048f},
                                new float[]{hCz + 0.015f, hCz - 0.018f, hCz - 0.052f},
                                new float[]{0.038f, 0.024f, 0.006f},
                                0.55f, 0.08f, 0.44f, 0.54f, 0.72f, B_HEAD);
                    }
                }
                // Gleaming Upper & Lower 3D Ivory Wolf Fangs poking cleanly from his snarling muzzle!
                emitSolidTube(m,
                        new float[]{side * 0.046f, side * 0.042f},
                        new float[]{hCy - 0.044f, hCy - 0.090f},
                        new float[]{hCz + 0.258f, hCz + 0.264f},
                        new float[]{0.012f, 0.003f},
                        0.08f, 0.80f, 0.44f, 0.96f, 0.45f, 0.78f, B_HEAD);
                emitSolidTube(m,
                        new float[]{side * 0.034f, side * 0.032f},
                        new float[]{hCy - 0.088f, hCy - 0.056f},
                        new float[]{hCz + 0.244f, hCz + 0.250f},
                        new float[]{0.010f, 0.0025f},
                        0.08f, 0.80f, 0.44f, 0.96f, 0.45f, 0.78f, B_HEAD);
            }
            // Sculpted 3D wet obsidian wolf nose right on blocky muzzle tip!
            buildEllipsoidSkinned(m, 0f, hCy - 0.018f, hCz + 0.296f, 0.038f, 0.028f, 0.028f,
                    12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.45f, 0.88f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (isFox) {
            // Reworked DJ Fox: Huge Sculpted Two-Tone Pointed Fox Ears + Spiky Sideways Cheek-Fur Ruffs + 3D Black Fox Nose + Head Fur Tuft!
            for (int side = -1; side <= 1; side += 2) {
                int latE = lodBuild ? 7 : 14, lonE = lodBuild ? 8 : 14;
                float tiltRad = -side * 0.40f;
                float cT = (float) Math.cos(tiltRad), sT = (float) Math.sin(tiltRad);
                float baseX = side * 0.095f, baseY = hCy + 0.072f, baseZ = hCz - 0.014f;
                int[][] eg = new int[latE + 1][lonE + 1];
                for (int i = 0; i <= latE; i++) {
                    float f = i / (float) latE;
                    float yLoc = f * 0.275f;
                    float earW = 0.086f * (1f - f * 0.88f);
                    float earT = 0.036f * (1f - f * 0.75f);
                    for (int j = 0; j <= lonE; j++) {
                        float jf = j / (float) lonE;
                        float th = (jf - 0.5f) * (float) (Math.PI * 2.0);
                        float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
                        float lx = earW * sn;
                        float lz = earT * cs - 0.015f * (1f - Math.abs(sn)) * Math.max(0f, cs);
                        float wx = baseX + lx * cT - yLoc * sT;
                        float wy = baseY + lx * sT + yLoc * cT;
                        float wz = baseZ + lz;
                        boolean innerEar = (cs > 0.16f && Math.abs(sn) < 0.70f && f > 0.08f && f < 0.80f);
                        boolean darkTip = (f >= 0.80f);
                        float uVal = darkTip ? 0.81f : (innerEar ? (0.14f + jf * 0.22f) : (0.12f + jf * 0.28f));
                        float vVal = darkTip ? 0.94f : (innerEar ? (0.82f + f * 0.12f) : (0.56f + f * 0.14f));
                        eg[i][j] = m.addVert(wx, wy, wz, uVal, vVal, 0.26f, 0.12f, B_HEAD, 1f, B_HEAD, 0f);
                    }
                    m.addSeamPair(eg[i][0], eg[i][lonE]);
                }
                for (int i = 0; i < latE; i++) {
                    for (int j = 0; j < lonE; j++) {
                        m.addTri(eg[i][j], eg[i][j + 1], eg[i + 1][j + 1]);
                        m.addTri(eg[i][j], eg[i + 1][j + 1], eg[i + 1][j]);
                    }
                }
                // Spiky stylized sideways fox cheek-fur tufts!
                if (!lodBuild) {
                    emitHairLockTube(m,
                            new float[]{side * 0.142f, side * 0.205f, side * 0.242f},
                            new float[]{hCy - 0.032f, hCy - 0.048f, hCy - 0.068f},
                            new float[]{hCz + 0.012f, hCz - 0.008f, hCz - 0.028f},
                            new float[]{0.036f, 0.024f, 0.006f},
                            0.55f, 0.08f, 0.44f, 0.82f, 0.94f, B_HEAD);
                }
            }
            // Cool tousled orange fox head-tuft + glossy black wet fox nose on snout tip!
            emitHairLockTube(m, new float[]{0f, 0.014f, 0.030f}, new float[]{hCy + 0.132f, hCy + 0.195f, hCy + 0.225f},
                    new float[]{hCz + 0.025f, hCz + 0.068f, hCz + 0.092f}, new float[]{0.038f, 0.024f, 0.006f},
                    0.55f, 0.08f, 0.44f, 0.54f, 0.70f, B_HEAD);
            buildEllipsoidSkinned(m, 0f, hCy - 0.026f, hCz + 0.296f, 0.028f, 0.022f, 0.022f,
                    12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.45f, 0.88f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (cm.base == CharacterModel.BASE_CAT) {
            for (int side = -1; side <= 1; side += 2) {
                emitPointedEar(m, side * 0.072f, hCy + 0.095f, hCz - 0.005f, side * 0.036f, 0.112f, 0.044f, 0.78f, 0.80f, 0.96f, 0.86f, B_HEAD);
            }
        } else if (isBunny) {
            // Reworked Pop Bunny: Tall Wide Leaf-Shaped Two-Tone Plush Rabbit Ears (cute gentle tip flop on right ear!) + 3D Pink Bunny Nose + Fluffy Forelock!
            for (int side = -1; side <= 1; side += 2) {
                int hBone = (side < 0) ? B_HAIR_L : B_HAIR_R;
                int latE = lodBuild ? 8 : 16, lonE = lodBuild ? 8 : 14;
                float baseX = side * 0.066f, baseY = hCy + 0.120f, baseZ = hCz - 0.012f;
                int[][] eg = new int[latE + 1][lonE + 1];
                for (int i = 0; i <= latE; i++) {
                    float f = i / (float) latE;
                    float yLoc = f * 0.395f;
                    float flop = (side > 0 && f > 0.62f) ? ((f - 0.62f) / 0.38f) : 0f;
                    float cx = baseX + side * (0.048f * f + 0.055f * flop * flop);
                    float cy = baseY + yLoc - 0.095f * flop * flop;
                    float cz = baseZ - 0.024f * f + 0.088f * flop * flop;
                    float wProf = (float) Math.sin(Math.min(1f, f * 0.92f + 0.08f) * Math.PI);
                    float earW = 0.024f + 0.048f * wProf;
                    float earT = 0.016f + 0.018f * (1f - f * 0.55f);
                    float wHair = clamp01(f * 1.15f);
                    for (int j = 0; j <= lonE; j++) {
                        float jf = j / (float) lonE;
                        float th = (jf - 0.5f) * (float) (Math.PI * 2.0);
                        float cs = (float) Math.cos(th), sn = (float) Math.sin(th);
                        float wx = cx + earW * sn;
                        float wz = cz + earT * cs;
                        boolean innerEar = (cs > 0.12f && Math.abs(sn) < 0.72f && f > 0.10f && f < 0.88f);
                        float uVal = innerEar ? (0.14f + jf * 0.22f) : (0.12f + jf * 0.28f);
                        float vVal = innerEar ? (0.82f + f * 0.12f) : (0.56f + f * 0.14f);
                        eg[i][j] = m.addVert(wx, cy, wz, uVal, vVal, 0.24f, 0.12f, B_HEAD, 1f - wHair * 0.65f, hBone, wHair * 0.65f);
                    }
                    m.addSeamPair(eg[i][0], eg[i][lonE]);
                }
                for (int i = 0; i < latE; i++) {
                    for (int j = 0; j < lonE; j++) {
                        m.addTri(eg[i][j], eg[i][j + 1], eg[i + 1][j + 1]);
                        m.addTri(eg[i][j], eg[i + 1][j + 1], eg[i + 1][j]);
                    }
                }
            }
            // Cute 3D pink button bunny nose + fluffy forehead tuft!
            buildEllipsoidSkinned(m, 0f, hCy - 0.024f, hCz + 0.236f, 0.024f, 0.018f, 0.018f,
                    10, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.45f, 0.55f, B_HEAD, 1f, B_HEAD, 0f);
            buildEllipsoidSkinned(m, 0f, hCy + 0.142f, hCz + 0.056f, 0.044f, 0.032f, 0.036f,
                    10, 6, 0.08f, 0.80f, 0.44f, 0.96f, 0.45f, 0.16f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (cm.base == CharacterModel.BASE_BEAR) {
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.098f, hCy + 0.105f, hCz - 0.006f,
                        0.044f, 0.044f, 0.026f, 12, 8, 0.78f, 0.80f, 0.96f, 0.86f, 0.85f, 0.14f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (cm.base == CharacterModel.BASE_FROG) {
            // Iconic oversized expressive top-mounted Frog eyes!
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.068f, hCy + 0.115f, hCz + 0.045f,
                        0.046f, 0.046f, 0.044f, 12, 8, 0.78f, 0.80f, 0.96f, 0.86f, 0.80f, 0.25f, B_HEAD, 1f, B_HEAD, 0f);
                buildEllipsoidSkinned(m, side * 0.068f, hCy + 0.118f, hCz + 0.082f,
                        0.024f, 0.026f, 0.014f, 10, 6, 0.78f, 0.91f, 0.85f, 0.97f, 0.40f, 0.85f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (isDuck) {
            // Reworked Disco Duck: Clean Glossy 2-Part Cartoon Duck Bill + Cute Clean 3-Feather Golden Crown Tuft (ZERO black blobs!)
            buildSculptedDuckBill(m, hCy, hCz);
            // Cute 3-feather bouncy golden duck crown tuft (smooth low-outline ellipsoids -> crisp bright yellow, zero black smudges!)
            buildEllipsoidSkinned(m, 0f, hCy + 0.174f, hCz - 0.024f,
                    0.026f, 0.068f, 0.044f, 10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.22f, 0.18f, B_HEAD, 1f, B_HEAD, 0f);
            buildEllipsoidSkinned(m, -0.026f, hCy + 0.160f, hCz - 0.018f,
                    0.022f, 0.052f, 0.036f, 10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.20f, 0.18f, B_HEAD, 1f, B_HEAD, 0f);
            buildEllipsoidSkinned(m,  0.026f, hCy + 0.160f, hCz - 0.018f,
                    0.022f, 0.052f, 0.036f, 10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.20f, 0.18f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (cm.base == CharacterModel.BASE_BOT) {
            // Chunky Retro CRT Monitor Rear Cathode Housing + Side Dial Knobs + Twin Rabbit-Ear TV Antennas!
            buildEllipsoidSkinned(m, 0f, hCy, hCz - 0.155f,
                    0.125f, 0.105f, 0.088f, 12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.72f, 0.65f, B_HEAD, 1f, B_HEAD, 0f);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.188f, hCy - 0.01f, hCz + 0.01f,
                        0.024f, 0.046f, 0.046f, 10, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.70f, 0.85f, B_HEAD, 1f, B_HEAD, 0f);
                // Twin slanted TV Rabbit-Ear Antennas with glowing tips!
                emitSolidTube(m, new float[]{side * 0.045f, side * 0.125f}, new float[]{hCy + 0.145f, hCy + 0.285f},
                        new float[]{hCz - 0.01f, hCz - 0.03f}, new float[]{0.008f, 0.005f},
                        0.90f, 0.91f, 0.98f, 0.98f, 0.55f, 0.85f, B_HEAD);
                buildEllipsoidSkinned(m, side * 0.128f, hCy + 0.292f, hCz - 0.03f, 0.018f, 0.018f, 0.018f,
                        8, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.55f, 0.95f, B_HEAD, 1f, B_HEAD, 0f);
            }
        }
    }

    /** Clean Glossy 2-Part Cartoon Duck Bill: Smooth broad rounded orange upper bill + plump lower bill with low outline (ZERO black clipping!). */
    private static void buildSculptedDuckBill(SkinnedMesh m, float hCy, float hCz) {
        // 1. Broad glossy rounded orange upper duck bill (thick enough + low outScale=0.20 so backfaces NEVER bleed black!)
        buildEllipsoidSkinned(m, 0f, hCy - 0.026f, hCz + 0.182f,
                0.104f, 0.030f, 0.112f, 16, 10, 0.10f, 0.80f, 0.42f, 0.94f, 0.20f, 0.38f, B_HEAD, 1f, B_HEAD, 0f);
        // Smooth bill bridge blending upper bill naturally up into face between eyes
        buildEllipsoidSkinned(m, 0f, hCy - 0.008f, hCz + 0.132f,
                0.066f, 0.028f, 0.058f, 12, 8, 0.10f, 0.80f, 0.42f, 0.94f, 0.16f, 0.35f, B_HEAD, 1f, B_HEAD, 0f);
        // 2. Plump rounded orange lower duck bill tucked cleanly underneath (creates natural smiling beak contour with ZERO black blobs!)
        buildEllipsoidSkinned(m, 0f, hCy - 0.058f, hCz + 0.168f,
                0.084f, 0.022f, 0.094f, 14, 8, 0.10f, 0.86f, 0.42f, 0.98f, 0.18f, 0.30f, B_HEAD, 1f, B_HEAD, 0f);
    }

    /** 5. ALL 17 VOLUMETRIC 3D HAIRSTYLES (including Paris Pop's approved Flipped Bob & 6 new Cosmic styles!). */
    private static void buildHairStyle(SkinnedMesh m, CharacterModel cm) {
        if (cm.hairIdx == 9 || m.isDuck || m.isBunny || m.isFox || m.isTimothy) return; // Clean / Natural (reworked animals & Timothy have custom crests/antennae!)
        if (!cm.isHuman() && cm.hairIdx == 0) return; // Mascots don't get human bob unless explicitly chosen!

        float hCy = m.restPos[B_HEAD][1] + 0.095f;
        float hCz = m.restPos[B_HEAD][2] + 0.006f;
        int style = cm.hairIdx;

        // Style 25 (Bigfoot Shaggy Fur — Clean closed 360° gorilla neck/trap fur collar below jaw — ZERO bowling-ball shoulders or floppy side edges!)
        if (style == 25) {
            float shY = m.restPos[B_L_UARM][1];
            float[] ys = {shY - 0.025f, shY + 0.045f, hCy - 0.125f, hCy - 0.088f};
            float[] rx = {0.235f,       0.196f,       0.148f,       0.126f};
            float[] rz = {0.168f,       0.148f,       0.128f,       0.114f};
            int sides = lodBuild ? 10 : 20;
            int[][] g = new int[ys.length][sides + 1];
            for (int r = 0; r < ys.length; r++) {
                float t = r / (float) (ys.length - 1);
                int b0 = (r <= 1) ? B_CHEST : B_NECK;
                int b1 = (r <= 1) ? B_NECK : B_HEAD;
                float w1 = (r == 0) ? 0.15f : (r == 1 ? 0.50f : (r == 2 ? 0.55f : 0.85f));
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float shag = 1f + 0.04f * (float) Math.sin(th * 8f + r);
                    float x = rx[r] * shag * (float) Math.sin(th);
                    float z = hCz - 0.008f + rz[r] * shag * (float) Math.cos(th);
                    g[r][s] = m.addVert(x, ys[r], z, 0.55f + frac * 0.40f, 0.08f + (1f - t) * 0.34f, 0.32f, 0.06f, b0, 1f - w1, b1, w1);
                }
                m.addSeamPair(g[r][0], g[r][sides]);
            }
            for (int r = 0; r < ys.length - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                    m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
                }
            }
            return;
        }
        // Style 24 (Wizard Long Beard & Flowing Silver Hair — Gandalf-style pointed beard & long shoulder-cascading silver hair!)
        if (style == 24) {
            // Long flowing silver-white wizard hair streaming down both sides & back beneath his wide hat!
            int locks = lodBuild ? 6 : 10;
            for (int k = 0; k < locks; k++) {
                float frac = k / (float) (locks - 1);
                float az = (float) Math.toRadians(-118.0 + frac * 236.0);
                float sn = (float) Math.sin(az), cs = (float) Math.cos(az);
                int hb = (az < -0.5f) ? B_HAIR_L : ((az > 0.5f) ? B_HAIR_R : B_HAIR_B);
                emitHairLockTube(m,
                        new float[]{sn * 0.10f, sn * 0.138f, sn * 0.158f, sn * 0.148f},
                        new float[]{hCy + 0.085f, hCy - 0.035f, hCy - 0.185f, hCy - 0.340f},
                        new float[]{hCz - 0.01f - cs * 0.10f, hCz - 0.015f - cs * 0.138f, hCz - 0.02f - cs * 0.145f, hCz - 0.01f - cs * 0.125f},
                        new float[]{0.038f, 0.044f, 0.038f, 0.014f},
                        0.60f, 0.04f, 0.44f, 0.52f, 0.96f, hb);
            }
            // Iconic LONG TAPERED SILVER-WHITE WIZARD BEARD cascading down his chest
            emitHairLockTube(m,
                    new float[]{0f, 0f, 0f, 0f, 0f},
                    new float[]{hCy - 0.055f, hCy - 0.145f, hCy - 0.265f, hCy - 0.395f, hCy - 0.495f},
                    new float[]{hCz + 0.115f, hCz + 0.138f, hCz + 0.155f, hCz + 0.152f, hCz + 0.138f},
                    new float[]{0.095f, 0.092f, 0.072f, 0.042f, 0.010f},
                    0.55f, 0.04f, 0.44f, 0.52f, 0.96f, B_HEAD);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.068f, hCy - 0.088f, hCz + 0.092f,
                        0.056f, 0.058f, 0.054f, 10, 6, 0.04f, 0.54f, 0.46f, 0.96f, 0.55f, 0.16f, B_HEAD, 1f, B_HEAD, 0f);
            }
            return;
        }
        // Style 23 (Curly Mullet — Dan's tight curly crown + glorious curly mullet in the back!)
        if (style == 23) {
            buildHairCrownCap(m, hCy, hCz);
            // Tight blended curly top crown & temple curls (business in the front!)
            float[][] topCurls = {
                    { 0.00f,  0.148f,  0.036f, 0.088f, 0.056f, 0.076f},
                    {-0.072f, 0.135f,  0.028f, 0.072f, 0.052f, 0.068f},
                    { 0.072f, 0.135f,  0.028f, 0.072f, 0.052f, 0.068f},
                    {-0.118f, 0.072f,  0.006f, 0.044f, 0.056f, 0.054f},
                    { 0.118f, 0.072f,  0.006f, 0.044f, 0.056f, 0.054f},
                    { 0.00f,  0.112f, -0.072f, 0.118f, 0.078f, 0.082f},
                    // Glorious curly mullet tail cascading down the back of his neck & shoulders (party in the back!!)
                    { 0.00f,  0.015f, -0.118f, 0.114f, 0.076f, 0.068f},
                    {-0.082f, -0.068f, -0.112f, 0.068f, 0.072f, 0.060f},
                    { 0.082f, -0.068f, -0.112f, 0.068f, 0.072f, 0.060f},
                    { 0.00f,  -0.115f, -0.120f, 0.098f, 0.076f, 0.062f}
            };
            for (int k = 0; k < topCurls.length; k++) {
                float[] c = topCurls[k];
                int hb = (k >= 6) ? B_HAIR_B : B_HEAD;
                buildEllipsoidSkinned(m, c[0], hCy + c[1], hCz + c[2], c[3], c[4], c[5],
                        10, 7, 0.04f, 0.54f, 0.46f, 0.96f, 0.42f, 0.30f, B_HEAD, k >= 6 ? 0.45f : 1f, hb, k >= 6 ? 0.55f : 0f);
            }
            return;
        }
        // Style 22 (Shaggy Dude Hair — natural wavy shoulder-length surfer hair hugging temples + 3D sculpted goatee tuft!)
        if (style == 22) {
            buildHairCrownCap(m, hCy, hCz);
            // Soft cohesive wavy surfer hair curtain draping organically around temples, jaw & shoulders (no stiff cardboard sticks!)
            int locks = lodBuild ? 8 : 14;
            for (int k = 0; k < locks; k++) {
                float frac = k / (float) (locks - 1);
                float az = (float) Math.toRadians(-112.0 + frac * 224.0);
                float sn = (float) Math.sin(az), cs = (float) Math.cos(az);
                int hb = (az < -0.5f) ? B_HAIR_L : ((az > 0.5f) ? B_HAIR_R : B_HAIR_B);
                float[] wx = new float[6], wy = new float[6], wz = new float[6], wr = new float[6];
                for (int p = 0; p < 6; p++) {
                    float t = p / 5f;
                    float wave = 0.018f * (float) Math.sin(t * 5.2f + k * 0.9f);
                    float r = 0.095f + (0.044f + 0.018f * t) * (float) Math.sin(Math.min(1f, t * 2.0f) * Math.PI * 0.5) + wave;
                    wx[p] = sn * r;
                    wy[p] = hCy + 0.132f - t * 0.305f;
                    wz[p] = hCz - 0.012f - cs * r;
                    wr[p] = (p == 5) ? 0.012f : (0.042f - t * 0.014f);
                }
                emitHairLockTube(m, wx, wy, wz, wr, 0.58f, 0.04f, 0.44f, 0.52f, 0.96f, hb);
            }
            // Casual parted surfer bangs sweeping softly off his forehead above his sunglasses!
            for (int side = -1; side <= 1; side += 2) {
                emitHairLockTube(m,
                        new float[]{side * 0.015f, side * 0.072f, side * 0.118f, side * 0.130f},
                        new float[]{hCy + 0.132f, hCy + 0.112f, hCy + 0.068f, hCy + 0.012f},
                        new float[]{hCz + 0.065f, hCz + 0.094f, hCz + 0.078f, hCz + 0.048f},
                        new float[]{0.026f, 0.032f, 0.028f, 0.012f},
                        0.52f, 0.04f, 0.44f, 0.52f, 0.94f, B_HEAD);
            }
            // Sculpted 3D shaggy goatee chin puff matching Jeff Bridges' iconic silhouette!
            buildEllipsoidSkinned(m, 0f, hCy - 0.112f, hCz + 0.094f,
                    0.056f, 0.044f, 0.042f, 10, 6, 0.04f, 0.54f, 0.46f, 0.92f, 0.45f, 0.18f, B_HEAD, 1f, B_HEAD, 0f);
            return;
        }
        // Style 21 (Wild Wolf Mane — Werewolf's shaggy spiked silver-charcoal beast mane around head & nape!)
        if (style == 21) {
            for (int k = 0; k < 9; k++) {
                float a = (float) Math.toRadians(-120.0 + k * 30.0);
                float sn = (float) Math.sin(a), cs = (float) Math.cos(a);
                int hb = (sn < -0.4f) ? B_HAIR_L : ((sn > 0.4f) ? B_HAIR_R : B_HAIR_B);
                emitHairLockTube(m,
                        new float[]{sn * 0.08f, sn * 0.155f, sn * 0.195f},
                        new float[]{hCy + 0.105f, hCy + 0.055f, hCy - 0.055f},
                        new float[]{hCz - cs * 0.08f, hCz - 0.02f - cs * 0.155f, hCz - 0.04f - cs * 0.185f},
                        new float[]{0.044f, 0.036f, 0.008f},
                        0.68f, 0.04f, 0.45f, 0.52f, 0.96f, hb);
            }
            return;
        }
        // Style 20 (Neo Micro-Bob — Future SciFi Girl's razor-sharp jet-black asymmetrical chin-length bob + choppy micro-bangs!)
        if (style == 20) {
            buildHairCrownCap(m, hCy, hCz);
            // Sleek inward-hugging angular bob volume wrapping cleanly around jaw & cheeks
            int locks = lodBuild ? 7 : 12;
            for (int k = 0; k < locks; k++) {
                float frac = k / (float) (locks - 1);
                float az = (float) Math.toRadians(-112.0 + frac * 224.0);
                float sn = (float) Math.sin(az), cs = (float) Math.cos(az);
                int hb = (az < -0.55f) ? B_HAIR_L : ((az > 0.55f) ? B_HAIR_R : B_HAIR_B);
                float sideDrop = (Math.abs(sn) > 0.72f) ? 0.235f : 0.205f;
                float rTop = 0.128f, rMid = 0.144f, rTip = 0.112f; // Curves sleekly INWARD at the chin tips!
                emitHairLockTube(m,
                        new float[]{sn * 0.06f, sn * rTop, sn * rMid, sn * rTip},
                        new float[]{hCy + 0.138f, hCy + 0.072f, hCy - sideDrop * 0.52f, hCy - sideDrop},
                        new float[]{hCz - 0.008f - cs * 0.06f, hCz - 0.008f - cs * rTop, hCz - 0.008f - cs * rMid, hCz + 0.006f - cs * rTip},
                        new float[]{0.036f, 0.044f, 0.038f, 0.012f},
                        0.52f, 0.04f, 0.44f, 0.52f, 0.96f, hb);
            }
            // Crisp sculpted straight choppy micro-bangs fringe across upper forehead!
            for (int b = -2; b <= 2; b++) {
                float bx = b * 0.038f;
                float bz = hCz + 0.118f - Math.abs(b) * 0.012f;
                emitHairLockTube(m,
                        new float[]{bx * 0.65f, bx * 0.95f, bx * 1.05f},
                        new float[]{hCy + 0.135f, hCy + 0.095f, hCy + 0.048f - (b % 2 == 0 ? 0.006f : 0f)},
                        new float[]{hCz + 0.055f, bz, bz + 0.006f},
                        new float[]{0.026f, 0.026f, 0.010f},
                        0.42f, 0.04f, 0.44f, 0.52f, 0.90f, B_HEAD);
            }
            return;
        }
        // Style 19 (Wild Curly Mop — Karate Guy's iconic tousled fluffy brown curly mop sticking out wildly on top & sides!)
        if (style == 19) {
            buildHairCrownCap(m, hCy, hCz);
            // Soft blended shaggy curls (outScale=0.40 avoids dark grape-bubble outlines between curls!)
            float[][] curls = {
                    { 0.00f,  0.155f,  0.038f, 0.088f, 0.062f, 0.078f},
                    {-0.082f, 0.142f,  0.038f, 0.078f, 0.058f, 0.070f},
                    { 0.082f, 0.145f,  0.034f, 0.080f, 0.058f, 0.072f},
                    {-0.132f, 0.098f,  0.014f, 0.068f, 0.062f, 0.066f},
                    { 0.132f, 0.100f,  0.014f, 0.068f, 0.062f, 0.066f},
                    {-0.144f, 0.038f, -0.006f, 0.056f, 0.058f, 0.060f},
                    { 0.144f, 0.038f, -0.006f, 0.056f, 0.058f, 0.060f},
                    { 0.00f,  0.135f, -0.068f, 0.118f, 0.082f, 0.088f},
                    { 0.00f,  0.048f, -0.102f, 0.122f, 0.082f, 0.066f}
            };
            for (int k = 0; k < curls.length; k++) {
                float[] c = curls[k];
                int hb = (c[0] < -0.08f) ? B_HAIR_L : ((c[0] > 0.08f) ? B_HAIR_R : B_HEAD);
                buildEllipsoidSkinned(m, c[0], hCy + c[1], hCz + c[2], c[3], c[4], c[5],
                        10, 7, 0.04f, 0.54f, 0.46f, 0.96f, 0.42f, 0.30f, B_HEAD, 0.78f, hb, 0.22f);
            }
            return;
        }
        // Style 18 (Santa Curly Beard & Fluffy White Hair — sculpted 3D beard + curly mustache + snowy side curls!)
        if (style == 18) {
            // Fluffy curly side/back snow-white hair peeking out cleanly beneath the Santa Hat
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.128f, hCy + 0.015f, hCz - 0.018f,
                        0.044f, 0.072f, 0.058f, 10, 8, 0.04f, 0.54f, 0.46f, 0.96f, 0.85f, 0.18f, B_HEAD, 1f, B_HEAD, 0f);
            }
            buildEllipsoidSkinned(m, 0f, hCy + 0.010f, hCz - 0.115f,
                    0.125f, 0.088f, 0.052f, 12, 8, 0.04f, 0.54f, 0.46f, 0.96f, 0.85f, 0.18f, B_HEAD, 1f, B_HEAD, 0f);

            // Big lush sculpted 3D curly Santa beard cascading from jaw & chin down over upper chest!
            buildEllipsoidSkinned(m, 0f, hCy - 0.115f, hCz + 0.095f,
                    0.122f, 0.092f, 0.084f, 14, 10, 0.04f, 0.54f, 0.46f, 0.96f, 0.88f, 0.18f, B_HEAD, 0.78f, B_CHEST, 0.22f);
            buildEllipsoidSkinned(m, 0f, hCy - 0.205f, hCz + 0.118f,
                    0.105f, 0.096f, 0.076f, 12, 8, 0.04f, 0.54f, 0.46f, 0.96f, 0.88f, 0.18f, B_HEAD, 0.45f, B_CHEST, 0.55f);
            for (int side = -1; side <= 1; side += 2) {
                // Fluffy beard cheek puffs & curved 3D handlebar mustache!
                buildEllipsoidSkinned(m, side * 0.086f, hCy - 0.088f, hCz + 0.080f,
                        0.068f, 0.068f, 0.062f, 10, 8, 0.04f, 0.54f, 0.46f, 0.96f, 0.82f, 0.18f, B_HEAD, 0.90f, B_CHEST, 0.10f);
                buildEllipsoidSkinned(m, side * 0.052f, hCy - 0.048f, hCz + 0.128f,
                        0.054f, 0.026f, 0.028f, 10, 6, 0.04f, 0.54f, 0.46f, 0.96f, 0.60f, 0.20f, B_HEAD, 1f, B_HEAD, 0f);
            }
            return;
        }
        // Style 17 (Side-Part Combover — smooth swept sandy-blonde hair hugging temples cleanly!)
        if (style == 17) {
            buildHairCrownCap(m, hCy, hCz);
            // Smooth swept left-to-right side-parted combover volume hugging the upper crown
            for (int k = 0; k < 5; k++) {
                float dz = 0.062f - k * 0.036f;
                emitHairLockTube(m,
                        new float[]{-0.088f, -0.025f, 0.042f, 0.096f, 0.118f},
                        new float[]{hCy + 0.105f, hCy + 0.138f, hCy + 0.136f, hCy + 0.106f, hCy + 0.052f},
                        new float[]{hCz + dz, hCz + dz + 0.004f, hCz + dz + 0.002f, hCz + dz - 0.010f, hCz + dz - 0.024f},
                        new float[]{0.024f, 0.030f, 0.030f, 0.026f, 0.018f},
                        0.58f, 0.04f, 0.45f, 0.52f, 0.96f, B_HEAD);
            }
            // Neat sideburns & side hair flush against temples above both ears (no sticking out!)
            for (int side = -1; side <= 1; side += 2) {
                emitHairLockTube(m,
                        new float[]{side * 0.110f, side * 0.125f, side * 0.124f, side * 0.114f},
                        new float[]{hCy + 0.082f, hCy + 0.040f, hCy + 0.002f, hCy - 0.038f},
                        new float[]{hCz + 0.014f, hCz + 0.004f, hCz - 0.010f, hCz - 0.022f},
                        new float[]{0.024f, 0.026f, 0.022f, 0.012f},
                        0.55f, 0.04f, 0.45f, 0.52f, 0.96f, B_HEAD);
            }
            for (int k = -2; k <= 2; k++) {
                float bx = k * 0.046f;
                emitHairLockTube(m,
                        new float[]{bx, bx * 1.04f, bx * 1.04f},
                        new float[]{hCy + 0.072f, hCy - 0.010f, hCy - 0.088f},
                        new float[]{hCz - 0.112f, hCz - 0.118f, hCz - 0.104f},
                        new float[]{0.034f, 0.032f, 0.018f},
                        0.60f, 0.04f, 0.45f, 0.52f, 0.96f, B_HEAD);
            }
            return;
        }
        // Style 0 (Flipped Pop Bob) or 12 (Starlight Wave Bob): iconic cohesive bob volume!
        if (style == 0 || style == 12) {
            buildFlippedBobVolume(m, hCy, hCz, style == 12 ? 0.225f : 0.186f);
            return;
        }
        // Style 1 (Long Wavy Cascade), 4 (Glam Side Waves), 10 (Long Straight + Bangs), 16 (Cyber Neon Curtain)
        if (style == 1 || style == 4 || style == 10 || style == 16) {
            buildHairCrownCap(m, hCy, hCz);
            int locks = lodBuild ? 6 : 10;
            for (int k = 0; k < locks; k++) {
                float frac = k / (float) (locks - 1);
                float az = (float) Math.toRadians(-118.0 + frac * 236.0);
                float sn = (float) Math.sin(az), cs = (float) Math.cos(az);
                int hb = (az < -0.5f) ? B_HAIR_L : ((az > 0.5f) ? B_HAIR_R : B_HAIR_B);
                float wave = (style == 1 || style == 4) ? 0.032f : 0.008f;
                float[] wx = new float[7], wy = new float[7], wz = new float[7], wr = new float[7];
                for (int p = 0; p < 7; p++) {
                    float t = p / 6f;
                    float r = 0.048f + (0.110f + 0.035f * t + wave * (float) Math.sin(t * 7f + k)) * (float) Math.sin(Math.min(1f, t * 2.2f) * Math.PI * 0.5);
                    wx[p] = sn * r;
                    wy[p] = hCy + 0.132f - t * 0.56f;
                    wz[p] = hCz - 0.014f - cs * r;
                    wr[p] = (p == 6) ? 0.008f : (0.044f - t * 0.016f);
                }
                emitHairLockTube(m, wx, wy, wz, wr, 0.58f, 0.04f, 0.44f, 0.52f, 0.98f, hb);
            }
            return;
        }
        // Style 2 (Sleek High Pony)
        if (style == 2) {
            buildHairCrownCap(m, hCy, hCz);
            for (int k = -1; k <= 1; k++) {
                emitHairLockTube(m,
                        new float[]{k * 0.015f, k * 0.042f, k * 0.068f, k * 0.082f, k * 0.072f, k * 0.050f},
                        new float[]{hCy + 0.138f, hCy + 0.165f, hCy + 0.075f, hCy - 0.065f, hCy - 0.220f, hCy - 0.340f},
                        new float[]{hCz - 0.095f, hCz - 0.175f, hCz - 0.225f, hCz - 0.220f, hCz - 0.200f, hCz - 0.180f},
                        new float[]{0.032f, 0.048f, 0.052f, 0.046f, 0.034f, 0.010f},
                        0.68f, 0.04f, 0.45f, 0.52f, 0.98f, B_HAIR_B);
            }
            return;
        }
        // Style 5 (Twin Space Buns) or 15 (Galaxy Space Puffs)
        if (style == 5 || style == 15) {
            buildHairCrownCap(m, hCy, hCz);
            float br = (style == 15) ? 0.088f : 0.066f;
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.128f, hCy + 0.125f, hCz - 0.025f,
                        br, br, br, 12, 8, 0.04f, 0.54f, 0.46f, 0.96f, 1.05f, 0.65f, B_HEAD, 1f, B_HEAD, 0f);
            }
            return;
        }
        // Style 11 (Cosmic Twin Tails) or 13 (Holo Braids)
        if (style == 11 || style == 13) {
            buildHairCrownCap(m, hCy, hCz);
            for (int side = -1; side <= 1; side += 2) {
                int hb = (side < 0) ? B_HAIR_L : B_HAIR_R;
                emitHairLockTube(m,
                        new float[]{side * 0.110f, side * 0.195f, side * 0.245f, side * 0.268f, side * 0.258f, side * 0.280f},
                        new float[]{hCy + 0.095f, hCy + 0.115f, hCy + 0.010f, hCy - 0.135f, hCy - 0.295f, hCy - 0.430f},
                        new float[]{hCz - 0.025f, hCz - 0.055f, hCz - 0.065f, hCz - 0.050f, hCz - 0.030f, hCz - 0.010f},
                        new float[]{0.032f, 0.048f, 0.052f, 0.046f, 0.036f, 0.010f},
                        0.72f, 0.04f, 0.44f, 0.52f, 0.98f, hb);
            }
            return;
        }
        // Style 6 (Voluminous Curls)
        if (style == 6) {
            for (int k = 0; k < 10; k++) {
                double a = k * Math.PI * 2.0 / 10.0;
                float cx = (float) Math.sin(a) * 0.115f;
                float cz = hCz - 0.015f - (float) Math.cos(a) * 0.108f;
                float cy = hCy + 0.065f + (k % 2) * 0.042f;
                if (cz > hCz + 0.065f) cy += 0.065f;
                buildEllipsoidSkinned(m, cx, cy, cz, 0.068f, 0.072f, 0.068f, 10, 8, 0.04f, 0.54f, 0.46f, 0.96f, 1.0f, 0.55f, B_HEAD, 1f, B_HEAD, 0f);
            }
            return;
        }
        // Style 3 (Spiky Arcade), 7 (Pompadour), 8 (Cyber Mohawk), 14 (Phoenix Flame Spikes)
        buildHairCrownCap(m, hCy, hCz);
        int spikes = (style == 8) ? 5 : 7;
        for (int k = 0; k < spikes; k++) {
            float t = (k / (float) Math.max(1, spikes - 1)) - 0.5f;
            float sx = (style == 8) ? 0f : (t * 0.145f);
            float sz = (style == 8) ? (hCz + 0.07f - k * 0.045f) : (hCz + 0.03f - Math.abs(t) * 0.09f);
            float hBoost = (style == 14) ? 0.145f : ((style == 7) ? 0.105f : 0.115f);
            emitHairLockTube(m,
                    new float[]{sx, sx * 1.35f, sx * 1.65f},
                    new float[]{hCy + 0.118f, hCy + 0.118f + hBoost * 0.6f, hCy + 0.118f + hBoost},
                    new float[]{sz, sz + (style == 7 ? 0.055f : -0.015f), sz + (style == 7 ? 0.075f : -0.045f)},
                    new float[]{0.042f, 0.028f, 0.005f},
                    0.75f, 0.04f, 0.46f, 0.52f, 0.98f, B_HEAD);
        }
    }

    private static void buildHairCrownCap(SkinnedMesh m, float hCy, float hCz) {
        int latS = lodBuild ? 5 : 10, lonS = lodBuild ? 10 : 22;
        int[][] g = new int[latS + 1][lonS + 1];
        for (int i = 0; i <= latS; i++) {
            float t = i / (float) latS;
            float phi = t * (float) (Math.PI * 0.56);
            for (int j = 0; j <= lonS; j++) {
                float frac = j / (float) lonS;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float sn = (float) Math.sin(th), cs = (float) Math.cos(th);
                float frontLift = (cs > 0f) ? (1f - 0.48f * cs * cs * t) : 1.0f;
                float p = phi * frontLift;
                float x = 0.132f * (float) Math.sin(p) * sn;
                float y = hCy + 0.010f + 0.140f * (float) Math.cos(p);
                float z = hCz - 0.006f + 0.136f * (float) Math.sin(p) * cs;
                g[i][j] = m.addVert(x, y, z, 0.02f + frac * 0.46f, 0.52f + t * 0.28f, 1.02f, 0.50f, B_HEAD, 1f, B_HEAD, 0f);
            }
            m.addSeamPair(g[i][0], g[i][lonS]);
        }
        for (int i = 0; i < latS; i++) {
            for (int j = 0; j < lonS; j++) {
                if (i > 0) m.addTri(g[i][j], g[i + 1][j + 1], g[i][j + 1]);
                m.addTri(g[i][j], g[i + 1][j], g[i + 1][j + 1]);
            }
        }
    }

    private static void buildFlippedBobVolume(SkinnedMesh m, float hCy, float hCz, float bobDrop) {
        int latS = lodBuild ? 7 : 18, lonS = lodBuild ? 12 : 28;
        int[][] bob = new int[latS + 1][lonS + 1];
        for (int i = 0; i <= latS; i++) {
            float t = i / (float) latS;
            for (int j = 0; j <= lonS; j++) {
                float frac = j / (float) lonS;
                float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float sn = (float) Math.sin(theta), cs = (float) Math.cos(theta);
                float fRaw = clamp01((cs - 0.18f) / 0.78f);
                float faceOpen = fRaw * fRaw * (3f - 2f * fRaw);

                float topY = hCy + 0.146f;
                float midY = (hCy + 0.024f) * (1f - faceOpen) + (hCy + 0.112f) * faceOpen;
                float botY = (hCy - bobDrop) * (1f - faceOpen) + (hCy + 0.090f) * faceOpen;
                float y, radScale;
                if (t < 0.36f) {
                    float dt = t / 0.36f;
                    float ang = dt * (float) (Math.PI * 0.50);
                    y = midY + (topY - midY) * (float) Math.cos(ang);
                    radScale = (float) Math.sin(ang);
                } else {
                    float dt = (t - 0.36f) / 0.64f;
                    y = midY + (botY - midY) * dt;
                    float sideBack = 1f - faceOpen;
                    float flipOut = (dt > 0.50f) ? (float) Math.pow((dt - 0.50f) / 0.50f, 1.75) * 0.44f * sideBack : 0f;
                    float scallop = 0.035f * (float) Math.sin(theta * 6f) * dt * sideBack;
                    float browTuck = 1f - 0.18f * faceOpen * dt;
                    radScale = (1.0f + 0.06f * (float) Math.sin(dt * Math.PI) * sideBack + flipOut + scallop) * browTuck;
                }
                float x = 0.138f * radScale * sn;
                float z = hCz - 0.008f + (cs < 0f ? 0.146f : 0.128f) * radScale * cs;
                int hBone = (sn < -0.35f) ? B_HAIR_L : ((sn > 0.35f) ? B_HAIR_R : B_HAIR_B);
                float wHair = clamp01((t - 0.42f) / 0.50f);
                wHair = wHair * wHair * (1f - faceOpen);
                bob[i][j] = m.addVert(x, y, z, 0.015f + frac * 0.470f, 0.515f + t * 0.470f, 1.02f, 0.48f, B_HEAD, 1f - wHair, hBone, wHair);
            }
            m.addSeamPair(bob[i][0], bob[i][lonS]);
        }
        for (int i = 0; i < latS; i++) {
            for (int j = 0; j < lonS; j++) {
                if (i > 0) m.addTri(bob[i][j], bob[i + 1][j + 1], bob[i][j + 1]);
                m.addTri(bob[i][j], bob[i + 1][j], bob[i + 1][j + 1]);
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            int hairBone = (side < 0) ? B_HAIR_L : B_HAIR_R;
            emitHairLockTube(m,
                    new float[]{side * 0.012f, side * 0.068f, side * 0.118f, side * 0.136f, side * 0.142f, side * 0.172f, side * 0.204f},
                    new float[]{hCy + 0.138f, hCy + 0.116f, hCy + 0.064f, hCy - 0.010f, hCy - 0.095f, hCy - 0.152f, hCy - 0.162f},
                    new float[]{hCz + 0.056f, hCz + 0.088f, hCz + 0.074f, hCz + 0.056f, hCz + 0.040f, hCz + 0.036f, hCz + 0.050f},
                    new float[]{0.022f, 0.034f, 0.036f, 0.034f, 0.030f, 0.020f, 0.006f},
                    0.50f, 0.05f, 0.25f, 0.52f, 0.98f, hairBone);
            emitHairLockTube(m,
                    new float[]{side * 0.032f, side * 0.104f, side * 0.144f, side * 0.154f, side * 0.158f, side * 0.194f, side * 0.228f},
                    new float[]{hCy + 0.132f, hCy + 0.102f, hCy + 0.038f, hCy - 0.038f, hCy - 0.116f, hCy - 0.172f, hCy - 0.174f},
                    new float[]{hCz + 0.018f, hCz + 0.038f, hCz + 0.022f, hCz + 0.002f, hCz - 0.012f, hCz - 0.008f, hCz + 0.014f},
                    new float[]{0.030f, 0.044f, 0.046f, 0.044f, 0.040f, 0.028f, 0.007f},
                    0.56f, 0.14f, 0.38f, 0.52f, 0.98f, hairBone);
        }
    }

    /** 6. ALL 16 3D HEADGEAR PIECES (Headset Mic, DJ Headphones, Neon Cat Ears, Star Tiara, Holo Visor, Halo+Wings!). */
    private static void buildHeadgear(SkinnedMesh m, CharacterModel cm) {
        float hCy = m.restPos[B_HEAD][1] + 0.095f;
        float hCz = m.restPos[B_HEAD][2] + 0.006f;
        int hg = cm.headgearIdx;
        if (hg == 2) return; // None

        if (hg == 0) {
            // Iconic Cheek Headset Mic
            emitSolidTube(m,
                    new float[]{0.114f, 0.112f, 0.092f, 0.056f},
                    new float[]{hCy - 0.012f, hCy - 0.048f, hCy - 0.072f, hCy - 0.076f},
                    new float[]{hCz - 0.008f, hCz + 0.040f, hCz + 0.088f, hCz + 0.114f},
                    new float[]{0.0055f, 0.0045f, 0.0040f, 0.0045f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.45f, 0.35f, B_HEAD);
            buildEllipsoidSkinned(m, 0.048f, hCy - 0.076f, hCz + 0.118f,
                    0.012f, 0.009f, 0.012f, 8, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.50f, 0.25f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (hg == 1) {
            // Crystal Jewelry Choker + Earrings
            emitRingTube(m, 0f, m.restPos[B_NECK][1] + 0.042f, 0.004f, 0.062f, 0.008f, 0.90f, 0.91f, 0.98f, 0.98f, B_NECK);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.118f, hCy - 0.036f, hCz - 0.008f,
                        0.012f, 0.022f, 0.012f, 8, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.45f, 0.90f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (hg == 3) {
            // DJ Headphones!
            emitSolidTube(m,
                    new float[]{-0.132f * (m.isFox ? 1.24f : 1f), -0.105f * (m.isFox ? 1.24f : 1f), 0f, 0.105f * (m.isFox ? 1.24f : 1f), 0.132f * (m.isFox ? 1.24f : 1f)},
                    new float[]{hCy + 0.01f, hCy + (m.isFox ? 0.155f : 0.135f), hCy + (m.isFox ? 0.188f : 0.168f), hCy + (m.isFox ? 0.155f : 0.135f), hCy + 0.01f},
                    new float[]{hCz - (m.isFox ? 0.026f : 0f), hCz - (m.isFox ? 0.026f : 0f), hCz - (m.isFox ? 0.026f : 0f), hCz - (m.isFox ? 0.026f : 0f), hCz - (m.isFox ? 0.026f : 0f)},
                    new float[]{0.014f, 0.015f, 0.016f, 0.015f, 0.014f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.65f, 0.65f, B_HEAD);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * (m.isFox ? 0.168f : 0.136f), hCy - 0.005f, hCz - (m.isFox ? 0.026f : 0f), 0.030f, 0.052f, 0.052f,
                        10, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.70f, 0.80f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (hg == 4 || hg == 12 || hg == 13) {
            if (m.isDuck && hg == 4) return; // Keep Disco Duck's expressive cartoon duck eyes & forehead clean (no black forehead bar!)
            // Concert Shades / Holo Visor / Laser DJ Shades
            float uS = (hg == 4) ? 0.77f : 0.90f;
            float shZ = m.isDuck ? (hCz + 0.132f) : (hCz + 0.114f);
            float shY = hCy + 0.006f;
            float shW = m.isDuck ? 0.102f : 0.105f;
            buildEllipsoidSkinned(m, 0f, shY, shZ,
                    shW, hg == 12 ? 0.036f : 0.026f, 0.026f, 12, 8, uS, 0.91f, uS + 0.08f, 0.98f, 0.65f, 0.95f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (hg == 5 || hg == 11) {
            // Arcade Crown / Cosmic Star Tiara!
            emitRingTube(m, 0f, hCy + 0.128f, hCz, 0.088f, 0.012f, 0.90f, 0.91f, 0.98f, 0.98f, B_HEAD);
            int pts = (hg == 11) ? 3 : 5;
            for (int k = 0; k < pts; k++) {
                float a = (float) Math.toRadians(-50 + k * (100f / Math.max(1, pts - 1)));
                float px = (float) Math.sin(a) * 0.088f;
                float pz = hCz + (float) Math.cos(a) * 0.088f;
                emitPointedEar(m, px, hCy + 0.132f, pz, 0f, (k == pts / 2) ? 0.082f : 0.056f, 0.022f, 0.90f, 0.91f, 0.98f, 0.98f, B_HEAD);
            }
        } else if (hg == 6 || hg == 7) {
            // Bucket Hat / Backwards Cap!
            buildTaperedCylinderSkinned(m, 0f, hCy + 0.088f, hCz, hCy + 0.175f, 0.128f, 0.105f, 14, 0.52f, 0.25f, 0.95f, 0.45f, 0.85f, 0.30f, B_HEAD);
            if (hg == 6) {
                buildTaperedCylinderSkinned(m, 0f, hCy + 0.068f, hCz, hCy + 0.095f, 0.175f, 0.126f, 16, 0.52f, 0.25f, 0.95f, 0.45f, 0.85f, 0.30f, B_HEAD);
            } else {
                buildEllipsoidSkinned(m, 0f, hCy + 0.092f, hCz - 0.128f, 0.095f, 0.014f, 0.075f, 10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.70f, 0.35f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (hg == 8 || hg == 14) {
            // Velvet Ribbon / Sakura Hairpins!
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.076f, hCy + 0.138f, hCz + 0.045f,
                        0.044f, 0.026f, 0.022f, 10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.65f, 0.55f, B_HEAD, 1f, B_HEAD, 0f);
            }
        } else if (hg == 9 || hg == 15) {
            // Halo Ring / Angel Halo + Mini Head Wings!
            emitRingTube(m, 0f, hCy + 0.205f, hCz - 0.005f, 0.098f, 0.011f, 0.90f, 0.91f, 0.98f, 0.98f, B_HEAD);
            if (hg == 15) {
                for (int side = -1; side <= 1; side += 2) {
                    buildEllipsoidSkinned(m, side * 0.155f, hCy + 0.085f, hCz - 0.020f,
                            0.068f, 0.028f, 0.012f, 10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.60f, 0.90f, B_HEAD, 1f, B_HEAD, 0f);
                }
            }
        } else if (hg == 28) {
            // Apollo A7L Pressurized White EVA Space Helmet Shell (chunky rounded white helmet + upper brow sunshield + thick sealed white/silver neck collar ring — open across the front visor so the reflective gold-obsidian horizon visor shines cleanly!)
            // 1. Thick Pressurized Neck Disconnect Collar Ring sealing helmet cleanly to spacesuit shoulders
            buildTaperedCylinderSkinned(m, 0f, hCy - 0.145f, hCz - 0.004f, hCy - 0.088f,
                    0.156f, 0.146f, lodBuild ? 10 : 18, 0.905f, 0.885f, 0.975f, 0.935f, 0.50f, 0.35f, B_HEAD);
            emitRingTube(m, 0f, hCy - 0.118f, hCz - 0.004f, 0.148f, 0.018f, 0.905f, 0.955f, 0.975f, 0.992f, B_HEAD);
            // 2. Sculpted White EVA Outer Helmet Shell (wraps top, back, and side cheeks cleanly around head while leaving wide panoramic front visor open!)
            int latS = lodBuild ? 8 : 16, lonS = lodBuild ? 12 : 24;
            int[][] g = new int[latS + 1][lonS + 1];
            for (int i = 0; i <= latS; i++) {
                float lat = i / (float) latS;
                float phi = lat * (float) (Math.PI * 0.88);
                float sp = (float) Math.sin(phi), cp = (float) Math.cos(phi);
                for (int j = 0; j <= lonS; j++) {
                    float frac = j / (float) lonS;
                    float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                    float sn = (float) Math.sin(th), cs = (float) Math.cos(th);
                    // Pull front visor window cleanly inward & flush so painted panoramic visor shows completely unobstructed!
                    boolean inVisorWindow = (cs > 0.36f && lat > 0.24f && lat < 0.80f);
                    float rShell = inVisorWindow ? 0.120f : 0.166f;
                    float zShift = inVisorWindow ? -0.012f : 0.004f;
                    g[i][j] = m.addVert(rShell * sp * sn, hCy + 0.014f + 0.168f * cp, hCz - 0.008f + zShift + rShell * sp * cs,
                            0.905f + frac * 0.070f, 0.885f + lat * 0.050f, inVisorWindow ? 0.0f : 0.52f, 0.32f, B_HEAD, 1f, B_HEAD, 0f);
                }
                m.addSeamPair(g[i][0], g[i][lonS]);
            }
            for (int i = 0; i < latS; i++) {
                for (int j = 0; j < lonS; j++) {
                    if (i > 0) m.addTri(g[i][j], g[i + 1][j + 1], g[i][j + 1]);
                    if (i < latS - 1) m.addTri(g[i][j], g[i + 1][j], g[i + 1][j + 1]);
                }
            }
            // 3. Raised Outer Visor Sunshield Hood Rim framing the top & sides of the bubble visor!
            emitSolidTube(m,
                    new float[]{-0.132f, -0.118f, -0.068f, 0f, 0.068f, 0.118f, 0.132f},
                    new float[]{hCy - 0.025f, hCy + 0.072f, hCy + 0.132f, hCy + 0.148f, hCy + 0.132f, hCy + 0.072f, hCy - 0.025f},
                    new float[]{hCz + 0.082f, hCz + 0.104f, hCz + 0.118f, hCz + 0.124f, hCz + 0.118f, hCz + 0.104f, hCz + 0.082f},
                    new float[]{0.018f, 0.020f, 0.021f, 0.022f, 0.021f, 0.020f, 0.018f},
                    0.905f, 0.885f, 0.975f, 0.935f, 0.16f, 0.34f, B_HEAD);
        } else if (hg == 27) {
            // Iconic Woven Wide-Brimmed Straw Farmer Hat seated snugly & naturally down over his forehead/hairline!
            float hatY = hCy + 0.050f;
            float hatZ = hCz - 0.008f;
            // 1. Sculpted wavy-upturned wide straw brim wrapping snugly around head (natural gentle brow shade in front + upturned sides!)
            int sides = lodBuild ? 12 : 24;
            int[] inTop = new int[sides + 1], outRim = new int[sides + 1], inBot = new int[sides + 1];
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
                float sn = (float) Math.sin(th), cs = (float) Math.cos(th);
                float sideCurl = 0.036f * (sn * sn); // Classic upturned sides + gentle front brow dip!
                float frontDip = -0.010f * cs;       // Natural slight forward tilt over forehead
                float rOut = 0.276f + 0.016f * (sn * sn);
                float rIn  = 0.140f;
                float uVal = 0.905f + frac * 0.070f;
                inTop[s]  = m.addVert(rIn * sn,  hatY + 0.014f + frontDip * 0.4f,  hatZ + rIn * cs,  uVal, 0.892f, 0.26f, 0.16f, B_HEAD, 1f, B_HEAD, 0f);
                outRim[s] = m.addVert(rOut * sn, hatY + sideCurl - 0.014f + frontDip, hatZ + rOut * cs, uVal, 0.928f, 0.28f, 0.16f, B_HEAD, 1f, B_HEAD, 0f);
                inBot[s]  = m.addVert(rIn * sn,  hatY - 0.010f + frontDip * 0.4f,  hatZ + rIn * cs,  uVal, 0.910f, 0.22f, 0.14f, B_HEAD, 1f, B_HEAD, 0f);
            }
            m.addSeamPair(inTop[0], inTop[sides]);
            m.addSeamPair(outRim[0], outRim[sides]);
            m.addSeamPair(inBot[0], inBot[sides]);
            for (int s = 0; s < sides; s++) {
                // Upper brim surface
                m.addTri(inTop[s], outRim[s + 1], outRim[s]);
                m.addTri(inTop[s], inTop[s + 1], outRim[s + 1]);
                // Lower brim underside
                m.addTri(outRim[s], outRim[s + 1], inBot[s + 1]);
                m.addTri(outRim[s], inBot[s + 1], inBot[s]);
            }
            // 2. Crisp Forest-Green Hatband hugging cleanly around base of crown (wider than skull so hat wraps around head!)
            buildTaperedCylinderSkinned(m, 0f, hatY + 0.008f, hatZ, hatY + 0.056f,
                    0.152f, 0.146f, lodBuild ? 10 : 18, 0.905f, 0.955f, 0.975f, 0.992f, 0.26f, 0.18f, B_HEAD);
            // 3. Rounded Woven Golden-Straw Hat Crown Dome sitting naturally above hatband!
            buildEllipsoidSkinned(m, 0f, hatY + 0.064f, hatZ, 0.145f, 0.098f, 0.148f,
                    16, 10, 0.905f, 0.885f, 0.975f, 0.935f, 0.28f, 0.16f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (hg == 26) {
            // Iconic Snowman Icy-Blue Top Hat with Curved Brim, Deep Navy Hatband & Slightly Flared Tall Crown!
            float hatBaseY = hCy + 0.088f;
            // 1. Curved icy-blue circular brim (top half of dual swatch v=0.885..0.935)
            buildTaperedCylinderSkinned(m, 0f, hatBaseY - 0.008f, hCz - 0.004f, hatBaseY + 0.018f,
                    0.222f, 0.142f, lodBuild ? 10 : 20, 0.90f, 0.885f, 0.98f, 0.935f, 0.74f, 0.24f, B_HEAD);
            buildEllipsoidSkinned(m, 0f, hatBaseY + 0.002f, hCz - 0.004f, 0.222f, 0.016f, 0.222f,
                    16, 6, 0.90f, 0.885f, 0.98f, 0.935f, 0.74f, 0.24f, B_HEAD, 1f, B_HEAD, 0f);
            // 2. Deep Navy Hatband around base of crown (bottom half of dual swatch v=0.955..0.992)
            buildTaperedCylinderSkinned(m, 0f, hatBaseY + 0.014f, hCz - 0.004f, hatBaseY + 0.072f,
                    0.138f, 0.136f, lodBuild ? 10 : 18, 0.90f, 0.955f, 0.98f, 0.992f, 0.68f, 0.30f, B_HEAD);
            // 3. Tall Slightly Flared Icy-Blue Top Hat Crown + Rounded Top Cap!
            buildTaperedCylinderSkinned(m, 0f, hatBaseY + 0.068f, hCz - 0.004f, hatBaseY + 0.242f,
                    0.134f, 0.158f, lodBuild ? 10 : 18, 0.90f, 0.885f, 0.98f, 0.935f, 0.74f, 0.26f, B_HEAD);
            buildEllipsoidSkinned(m, 0f, hatBaseY + 0.240f, hCz - 0.004f, 0.156f, 0.022f, 0.156f,
                    14, 6, 0.90f, 0.885f, 0.98f, 0.935f, 0.72f, 0.26f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (hg == 25) {
            // Iconic Matte-Black Vert Skate Bowl Helmet
            buildEllipsoidSkinned(m, 0f, hCy + 0.066f, hCz - 0.008f, 0.136f, 0.098f, 0.142f,
                    16, 10, 0.90f, 0.91f, 0.98f, 0.98f, 0.65f, 0.42f, B_HEAD, 1f, B_HEAD, 0f);
            buildEllipsoidSkinned(m, 0f, hCy - 0.002f, hCz - 0.062f, 0.138f, 0.088f, 0.088f,
                    14, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.65f, 0.42f, B_HEAD, 1f, B_HEAD, 0f);
        } else if (hg == 24) {
            // Iconic 3D Gridiron Metallic Pewter Football Helmet + Dark Tinted Visor + Black Tubular 3D Facemask Cage
            buildEllipsoidSkinned(m, 0f, hCy + 0.048f, hCz - 0.008f, 0.138f, 0.114f, 0.142f,
                    16, 10, 0.90f, 0.91f, 0.98f, 0.98f, 0.74f, 0.92f, B_HEAD, 1f, B_HEAD, 0f);
            buildEllipsoidSkinned(m, 0f, hCy - 0.022f, hCz - 0.064f, 0.140f, 0.112f, 0.090f,
                    14, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.74f, 0.92f, B_HEAD, 1f, B_HEAD, 0f);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.116f, hCy - 0.028f, hCz + 0.016f, 0.028f, 0.078f, 0.076f,
                        10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.65f, 0.90f, B_HEAD, 1f, B_HEAD, 0f);
            }
            // Subtle dark glossy eye visor tucked right inside helmet brow!
            buildEllipsoidSkinned(m, 0f, hCy + 0.004f, hCz + 0.114f, 0.096f, 0.026f, 0.024f,
                    12, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.35f, 0.95f, B_HEAD, 1f, B_HEAD, 0f);
            // 2. Sculpted 3D Black-Steel Tubular Football FACEMASK CAGE (3 curved horizontal crossbars + 3 vertical bars!)
            float[] barY = {hCy - 0.012f, hCy - 0.050f, hCy - 0.088f};
            for (int b = 0; b < barY.length; b++) {
                float zf = hCz + 0.152f - b * 0.008f;
                emitSolidTube(m,
                        new float[]{-0.122f, -0.074f, 0f, 0.074f, 0.122f},
                        new float[]{barY[b] + 0.012f, barY[b], barY[b] - 0.005f, barY[b], barY[b] + 0.012f},
                        new float[]{hCz + 0.048f, zf - 0.020f, zf, zf - 0.020f, hCz + 0.048f},
                        new float[]{0.0072f, 0.0075f, 0.0078f, 0.0075f, 0.0072f},
                        0.77f, 0.91f, 0.86f, 0.98f, 0.45f, 0.88f, B_HEAD);
            }
            float[] vx = {-0.054f, 0f, 0.054f};
            for (int v = 0; v < vx.length; v++) {
                float vz = hCz + (v == 1 ? 0.152f : 0.136f);
                emitSolidTube(m,
                        new float[]{vx[v], vx[v], vx[v]},
                        new float[]{hCy - 0.010f, hCy - 0.050f, hCy - 0.090f},
                        new float[]{vz, vz, vz - 0.014f},
                        new float[]{0.0070f, 0.0072f, 0.0070f},
                        0.77f, 0.91f, 0.86f, 0.98f, 0.45f, 0.88f, B_HEAD);
            }
        } else if (hg == 23) {
            // Seamless Matte-Black Shinobi Ninja Hood & Draped Neck Cowl flowing continuously into his black kimono
            // 1. Sleek fitted matte-black hood dome wrapping cleanly over crown & back (no ear flaps!)
            buildEllipsoidSkinned(m, 0f, hCy + 0.048f, hCz - 0.012f, 0.126f, 0.104f, 0.128f,
                    16, 10, 0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.16f, B_HEAD, 1f, B_HEAD, 0f);
            // 2. Single continuous draped cloth hood & neck cowl flowing from cheeks/temples DOWN over the neck & flaring right onto the kimono shoulders!
            float shY = m.restPos[B_L_UARM][1];
            float[] ys = {shY - 0.015f, shY + 0.038f, hCy - 0.132f, hCy - 0.072f, hCy + 0.010f, hCy + 0.075f};
            float[] rx = {0.205f,       0.146f,       0.108f,       0.124f,       0.128f,       0.122f};
            float[] rz = {0.142f,       0.118f,       0.105f,       0.124f,       0.128f,       0.122f};
            int sides = lodBuild ? 10 : 22;
            int[][] g = new int[ys.length][sides + 1];
            for (int r = 0; r < ys.length; r++) {
                float t = r / (float) (ys.length - 1);
                int b0, b1; float w1;
                if (r == 0)      { b0 = B_CHEST; b1 = B_NECK;  w1 = 0.20f; }
                else if (r == 1) { b0 = B_CHEST; b1 = B_NECK;  w1 = 0.65f; }
                else if (r == 2) { b0 = B_NECK;  b1 = B_HEAD;  w1 = 0.50f; }
                else             { b0 = B_HEAD;  b1 = B_HEAD;  w1 = 0.00f; }
                // Lower 3 rings wrap FULL 360 deg around the neck/collarbone; upper 3 rings open across front face eye-slit!
                float startDeg = (r <= 2) ? -180.0f : 44.0f;
                float spanDeg  = (r <= 2) ?  360.0f : 272.0f;
                for (int s = 0; s <= sides; s++) {
                    float frac = s / (float) sides;
                    float th = (float) Math.toRadians(startDeg + frac * spanDeg);
                    float fold = 1f + ((r == 1 || r == 2) ? 0.04f * (float) Math.sin(th * 6f) : 0f);
                    float x = rx[r] * fold * (float) Math.sin(th);
                    float z = hCz - 0.004f + rz[r] * fold * (float) Math.cos(th);
                    g[r][s] = m.addVert(x, ys[r], z, 0.78f + frac * 0.07f, 0.915f + (1f - t) * 0.06f, 0.52f, 0.16f, b0, 1f - w1, b1, w1);
                }
                if (r <= 2) m.addSeamPair(g[r][0], g[r][sides]);
            }
            // Connect full 360 neck/shoulder cowl rings (r=0..2)
            for (int r = 0; r < 2; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                    m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
                }
            }
            // Connect open hood drape framing sides & back of head (r=3..5) down smoothly into neck cowl!
            for (int r = 3; r < ys.length - 1; r++) {
                for (int s = 0; s < sides; s++) {
                    m.addTri(g[r][s], g[r][s + 1], g[r + 1][s + 1]);
                    m.addTri(g[r][s], g[r + 1][s + 1], g[r + 1][s]);
                }
            }
            // Seamless neck-to-hood bridge ring along the back/sides (r=2.5 -> r=3)
            int[] bridge = new int[sides + 1];
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float th = (float) Math.toRadians(44.0 + frac * 272.0);
                bridge[s] = m.addVert(0.112f * (float) Math.sin(th), hCy - 0.128f, hCz - 0.004f + 0.110f * (float) Math.cos(th),
                        0.78f + frac * 0.07f, 0.945f, 0.48f, 0.16f, B_NECK, 0.5f, B_HEAD, 0.5f);
            }
            for (int s = 0; s < sides; s++) {
                m.addTri(bridge[s], bridge[s + 1], g[3][s + 1]);
                m.addTri(bridge[s], g[3][s + 1], g[3][s]);
            }
        } else if (hg == 22) {
            // Iconic Towering Wide-Brimmed Pointed Wizard Hat
            // Wide sloped circular brim
            buildTaperedCylinderSkinned(m, 0f, hCy + 0.078f, hCz, hCy + 0.125f,
                    0.285f, 0.132f, lodBuild ? 10 : 20, 0.90f, 0.91f, 0.98f, 0.98f, 0.72f, 0.18f, B_HEAD);
            // Tall curved pointed wizard cone rising majestically to a slight crooked tip!
            emitHairLockTube(m,
                    new float[]{0f, 0.008f, 0.022f, 0.048f, 0.078f},
                    new float[]{hCy + 0.112f, hCy + 0.225f, hCy + 0.345f, hCy + 0.445f, hCy + 0.510f},
                    new float[]{hCz, hCz - 0.012f, hCz - 0.032f, hCz - 0.062f, hCz - 0.092f},
                    new float[]{0.128f, 0.096f, 0.064f, 0.032f, 0.006f},
                    0.98f, 0.90f, 0.98f, 0.91f, 0.98f, B_HAIR_B);
        } else if (hg == 21) {
            // Classic White U.S. Navy Dixie Cup Sailor Hat (upturned cylindrical brim + domed crown!)
            buildEllipsoidSkinned(m, 0f, hCy + 0.145f, hCz - 0.005f, 0.118f, 0.056f, 0.122f,
                    14, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.80f, 0.22f, B_HEAD, 1f, B_HEAD, 0f);
            buildTaperedCylinderSkinned(m, 0f, hCy + 0.105f, hCz - 0.005f, hCy + 0.188f,
                    0.126f, 0.144f, lodBuild ? 8 : 16, 0.90f, 0.91f, 0.98f, 0.98f, 0.82f, 0.22f, B_HEAD);
        } else if (hg == 20) {
            // Iconic Matte-Black Oval Retro Sunglasses perched cleanly ON TOP of the draped Sheet Ghost (or Duder)!
            float gz = hCz + (cm.outfitIdx == 22 ? 0.146f : 0.125f);
            float gy = hCy + 0.010f;
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.052f, gy, gz, 0.042f, 0.029f, 0.016f,
                        12, 8, 0.77f, 0.91f, 0.86f, 0.98f, 0.45f, 0.90f, B_HEAD, 1f, B_HEAD, 0f);
                emitSolidTube(m,
                        new float[]{side * 0.090f, side * (cm.outfitIdx == 22 ? 0.144f : 0.124f), side * (cm.outfitIdx == 22 ? 0.138f : 0.118f)},
                        new float[]{gy + 0.006f, gy + 0.006f, gy - 0.015f},
                        new float[]{gz - 0.006f, hCz - 0.005f, hCz - 0.035f},
                        new float[]{0.0065f, 0.0055f, 0.0050f},
                        0.77f, 0.91f, 0.86f, 0.98f, 0.35f, 0.75f, B_HEAD);
            }
            emitSolidTube(m, new float[]{-0.015f, 0f, 0.015f}, new float[]{gy + 0.008f, gy + 0.012f, gy + 0.008f},
                    new float[]{gz + 0.005f, gz + 0.008f, gz + 0.005f}, new float[]{0.008f, 0.008f, 0.008f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.35f, 0.85f, B_HEAD);
        } else if (hg == 18) {
            // Iconic Oversized Double-Bridge Aviator Nerd Glasses (Karate Guy — matches reference style!)
            float gz = hCz + 0.122f;
            float gy = hCy + 0.004f;
            float rx = 0.052f, ry = 0.042f;
            float tubeR = 0.0065f;
            for (int side = -1; side <= 1; side += 2) {
                float gx = side * 0.057f;
                int segs = lodBuild ? 10 : 18;
                float[] lx = new float[segs + 1], ly = new float[segs + 1], lz = new float[segs + 1], lr = new float[segs + 1];
                for (int i = 0; i <= segs; i++) {
                    double a = i * Math.PI * 2.0 / segs;
                    float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    // Classic oversized aviator trapezoid-teardrop rim!
                    float sx = Math.signum(ca) * (float) Math.pow(Math.abs(ca), 0.78);
                    float sy = Math.signum(sa) * (float) Math.pow(Math.abs(sa), 0.78);
                    float botDroop = (sy < 0f) ? (1.08f + 0.08f * side * sx) : 0.92f;
                    lx[i] = gx + sx * rx;
                    ly[i] = gy + sy * ry * botDroop;
                    lz[i] = gz - Math.abs(sx) * 0.010f;
                    lr[i] = tubeR;
                }
                emitSolidTube(m, lx, ly, lz, lr, 0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.92f, B_HEAD);
                // Thin side temple arm
                emitSolidTube(m,
                        new float[]{gx + side * rx, side * 0.125f, side * 0.122f},
                        new float[]{gy + 0.016f, gy + 0.012f, gy - 0.016f},
                        new float[]{gz - 0.010f, hCz - 0.006f, hCz - 0.032f},
                        new float[]{0.0052f, 0.0046f, 0.0042f},
                        0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.80f, B_HEAD);
            }
            // Iconic Aviator DOUBLE BRIDGE (upper brow-bar + nose bridge!)
            emitSolidTube(m,
                    new float[]{-0.032f, 0f, 0.032f},
                    new float[]{gy + 0.035f, gy + 0.037f, gy + 0.035f},
                    new float[]{gz + 0.002f, gz + 0.004f, gz + 0.002f},
                    new float[]{0.0055f, 0.0058f, 0.0055f},
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.92f, B_HEAD);
            emitSolidTube(m,
                    new float[]{-0.014f, 0f, 0.014f},
                    new float[]{gy + 0.014f, gy + 0.018f, gy + 0.014f},
                    new float[]{gz + 0.003f, gz + 0.005f, gz + 0.003f},
                    new float[]{0.0058f, 0.0060f, 0.0058f},
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.92f, B_HEAD);
        } else if (hg == 19) {
            // Iconic 3D Medieval Knight Helmet: gleaming silver-steel crown + open visor frame + golden crest + sweeping crimson plume!
            // 1. Gleaming silver-steel helmet crown dome seated cleanly above the visor brow so glowing visor eyes shine clearly!
            buildEllipsoidSkinned(m, 0f, hCy + 0.088f, hCz - 0.012f,
                    0.130f, 0.082f, 0.132f, 16, 8, 0.90f, 0.885f, 0.98f, 0.930f, 0.85f, 0.95f, B_HEAD, 1f, B_HEAD, 0f);
            // Armored rear & side helmet plates framing the face without covering the glowing front visor!
            buildEllipsoidSkinned(m, 0f, hCy - 0.012f, hCz - 0.072f,
                    0.134f, 0.118f, 0.078f, 14, 8, 0.90f, 0.885f, 0.98f, 0.930f, 0.82f, 0.92f, B_HEAD, 1f, B_HEAD, 0f);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.118f, hCy - 0.018f, hCz + 0.008f,
                        0.032f, 0.104f, 0.078f, 10, 8, 0.90f, 0.885f, 0.98f, 0.930f, 0.78f, 0.92f, B_HEAD, 1f, B_HEAD, 0f);
            }
            // 2. Angular protruding Knight Visor Brow Ridge framing the glowing eyes!
            emitSolidTube(m,
                    new float[]{-0.124f, -0.072f, 0f, 0.072f, 0.124f},
                    new float[]{hCy + 0.034f, hCy + 0.048f, hCy + 0.038f, hCy + 0.048f, hCy + 0.034f},
                    new float[]{hCz + 0.035f, hCz + 0.122f, hCz + 0.146f, hCz + 0.122f, hCz + 0.035f},
                    new float[]{0.018f, 0.020f, 0.022f, 0.020f, 0.018f},
                    0.90f, 0.885f, 0.98f, 0.930f, 0.72f, 0.95f, B_HEAD);
            // 3. Royal Golden Helmet Crest Fin running front-to-back along the crown!
            emitSolidTube(m,
                    new float[]{0f, 0f, 0f, 0f},
                    new float[]{hCy + 0.126f, hCy + 0.194f, hCy + 0.186f, hCy + 0.115f},
                    new float[]{hCz + 0.095f, hCz + 0.025f, hCz - 0.065f, hCz - 0.128f},
                    new float[]{0.018f, 0.026f, 0.024f, 0.016f},
                    0.90f, 0.955f, 0.98f, 0.992f, 0.72f, 0.95f, B_HEAD);
            // 4. Dramatic Sweeping Royal Crimson 3D Feather Plume streaming dynamically off the helm!
            emitHairLockTube(m,
                    new float[]{0f, 0f, 0f, 0f, 0f, 0f},
                    new float[]{hCy + 0.195f, hCy + 0.285f, hCy + 0.288f, hCy + 0.215f, hCy + 0.105f, hCy - 0.015f},
                    new float[]{hCz + 0.005f, hCz - 0.055f, hCz - 0.145f, hCz - 0.228f, hCz - 0.268f, hCz - 0.258f},
                    new float[]{0.034f, 0.062f, 0.068f, 0.058f, 0.040f, 0.012f},
                    0.55f, 0.90f, 0.98f, 0.945f, 0.978f, B_HAIR_B);
        } else if (hg == 17) {
            // Iconic 3D Santa Hat: plush snow-white furry brim + curved crimson velvet cap + bouncy white pom-pom!
            emitRingTube(m, 0f, hCy + 0.088f, hCz, 0.132f, 0.044f, 0.04f, 0.54f, 0.46f, 0.96f, B_HEAD);
            // Tapered crimson velvet Santa cap curving up and drooping stylishly to the right!
            emitHairLockTube(m,
                    new float[]{0f, 0.022f, 0.075f, 0.145f, 0.195f, 0.212f},
                    new float[]{hCy + 0.105f, hCy + 0.205f, hCy + 0.268f, hCy + 0.228f, hCy + 0.145f, hCy + 0.082f},
                    new float[]{hCz - 0.005f, hCz - 0.015f, hCz - 0.032f, hCz - 0.046f, hCz - 0.042f, hCz - 0.032f},
                    new float[]{0.122f, 0.102f, 0.074f, 0.048f, 0.028f, 0.014f},
                    0.96f, 0.90f, 0.98f, 0.91f, 0.98f, B_HAIR_R);
            // Fluffy bouncy snow-white pom-pom at the tip of the Santa Hat!
            buildEllipsoidSkinned(m, 0.218f, hCy + 0.068f, hCz - 0.030f,
                    0.056f, 0.056f, 0.056f, 12, 8, 0.04f, 0.54f, 0.46f, 0.96f, 0.82f, 0.16f, B_HEAD, 0.35f, B_HAIR_R, 0.65f);
        } else if (hg == 16) {
            // Iconic Thick Retro Coke-Bottle Glasses (warm translucent amber rounded-square rims + bridge + ear temples!)
            float gz = hCz + 0.124f;
            float gy = hCy + 0.005f;
            float rx = 0.048f, ry = 0.039f;
            float tubeR = 0.0095f;
            for (int side = -1; side <= 1; side += 2) {
                float gx = side * 0.056f;
                int segs = lodBuild ? 10 : 18;
                float[] lx = new float[segs + 1], ly = new float[segs + 1], lz = new float[segs + 1], lr = new float[segs + 1];
                for (int i = 0; i <= segs; i++) {
                    double a = i * Math.PI * 2.0 / segs;
                    float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                    // Rounded-square superellipse matching Bubs' classic thick amber frames!
                    float sx = Math.signum(ca) * (float) Math.pow(Math.abs(ca), 0.72);
                    float sy = Math.signum(sa) * (float) Math.pow(Math.abs(sa), 0.72);
                    lx[i] = gx + sx * rx;
                    ly[i] = gy + sy * ry;
                    lz[i] = gz - Math.abs(sx) * 0.011f;
                    lr[i] = tubeR;
                }
                emitSolidTube(m, lx, ly, lz, lr, 0.90f, 0.91f, 0.98f, 0.98f, 0.26f, 0.90f, B_HEAD);
                // Side temple arm wrapping cleanly back over the ear
                emitSolidTube(m,
                        new float[]{gx + side * rx, side * 0.125f, side * 0.122f},
                        new float[]{gy + 0.010f, gy + 0.008f, gy - 0.018f},
                        new float[]{gz - 0.011f, hCz - 0.008f, hCz - 0.032f},
                        new float[]{0.0070f, 0.0058f, 0.0050f},
                        0.90f, 0.91f, 0.98f, 0.98f, 0.24f, 0.75f, B_HEAD);
            }
            // Nose bridge connecting left & right rims
            emitSolidTube(m,
                    new float[]{-0.014f, 0f, 0.014f},
                    new float[]{gy + 0.012f, gy + 0.016f, gy + 0.012f},
                    new float[]{gz + 0.003f, gz + 0.006f, gz + 0.003f},
                    new float[]{0.0080f, 0.0085f, 0.0080f},
                    0.90f, 0.91f, 0.98f, 0.98f, 0.24f, 0.90f, B_HEAD);
        } else if (hg == 10) {
            // Neon Cat Ears headband (Unlockable!)
            emitSolidTube(m,
                    new float[]{-0.118f, -0.075f, 0f, 0.075f, 0.118f},
                    new float[]{hCy + 0.06f, hCy + 0.138f, hCy + 0.152f, hCy + 0.138f, hCy + 0.06f},
                    new float[]{hCz, hCz + 0.01f, hCz + 0.015f, hCz + 0.01f, hCz},
                    new float[]{0.009f, 0.010f, 0.010f, 0.010f, 0.009f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.60f, B_HEAD);
            for (int side = -1; side <= 1; side += 2) {
                emitPointedEar(m, side * 0.072f, hCy + 0.128f, hCz + 0.010f, side * 0.024f, 0.095f, 0.036f, 0.90f, 0.91f, 0.98f, 0.98f, B_HEAD);
            }
        }
    }

    /** 7. ALL 14 3D BACK FLAIR PIECES (Wings, Capes, Jetpack, Boombox, Holo Guitar, Planet Rings!). */
    private static void buildBackFlair(SkinnedMesh m, CharacterModel cm) {
        int bf = cm.backIdx;
        if (bf == 1 || bf == 2) return; // None / Stage Mic Only
        float wy = m.restPos[B_WINGS][1];
        float wz = m.restPos[B_WINGS][2];

        if (bf == 0) {
            // Glamorous Faux-Fur Wrap around upper shoulders!
            emitSolidTube(m,
                    new float[]{-0.22f, -0.15f, 0f, 0.15f, 0.22f},
                    new float[]{wy + 0.02f, wy + 0.09f, wy + 0.11f, wy + 0.09f, wy + 0.02f},
                    new float[]{0.02f, -0.12f, -0.15f, -0.12f, 0.02f},
                    new float[]{0.048f, 0.062f, 0.066f, 0.062f, 0.048f},
                    0.04f, 0.54f, 0.46f, 0.94f, 0.85f, 0.30f, B_CHEST);
        } else if (bf == 3 || bf == 8 || bf == 9) {
            // Crystal Wings (#3), Cosmic Ribbon Wings (#8), Neon Butterfly Wings (#9)!
            float span = (bf == 9) ? 0.44f : 0.40f;
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * (span * 0.58f), wy + 0.12f, wz - 0.06f,
                        span * 0.52f, 0.16f, 0.018f, 12, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.72f, 0.95f, B_WINGS, 1f, B_WINGS, 0f);
                buildEllipsoidSkinned(m, side * (span * 0.46f), wy - 0.10f, wz - 0.05f,
                        span * 0.38f, 0.13f, 0.016f, 10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.70f, 0.90f, B_WINGS, 1f, B_WINGS, 0f);
            }
        } else if (bf == 4 || bf == 12) {
            // Twin Jet Pack (#4) / Cyber Thrusters (#12)!
            for (int side = -1; side <= 1; side += 2) {
                buildTaperedCylinderSkinned(m, side * 0.088f, wy - 0.18f, wz - 0.04f, wy + 0.12f,
                        0.055f, 0.044f, 10, 0.90f, 0.91f, 0.98f, 0.98f, 0.75f, 0.85f, B_CHEST);
            }
        } else if (bf == 5 || bf == 10) {
            // Hero Cape (#5) / Starlight Cape (#10)!
            float u0 = (bf == 10) ? 0.90f : 0.52f, u1 = (bf == 10) ? 0.98f : 0.96f;
            float v0 = (bf == 10) ? 0.91f : 0.24f, v1 = (bf == 10) ? 0.98f : 0.48f;
            int rows = 6, cols = 6;
            int[][] g = new int[rows][cols];
            for (int r = 0; r < rows; r++) {
                float t = r / (float) (rows - 1);
                float hw = 0.16f + t * 0.22f;
                float cy = wy + 0.14f - t * 0.86f;
                float cz = wz - 0.01f - t * 0.18f;
                for (int c = 0; c < cols; c++) {
                    float f = c / (float) (cols - 1);
                    float cx = (f - 0.5f) * 2f * hw;
                    g[r][c] = m.addVert(cx, cy, cz, u0 + f * (u1 - u0), v0 + t * (v1 - v0), 0.75f, 0.40f, B_CHEST, 1f - t * 0.6f, B_WINGS, t * 0.6f);
                }
            }
            for (int r = 0; r < rows - 1; r++) {
                for (int c = 0; c < cols - 1; c++) {
                    m.addTri(g[r][c], g[r + 1][c + 1], g[r][c + 1]);
                    m.addTri(g[r][c], g[r + 1][c], g[r + 1][c + 1]);
                    // Double-sided cape so it looks rich from all 360 camera fly-by angles!
                    m.addTri(g[r][c], g[r][c + 1], g[r + 1][c + 1]);
                    m.addTri(g[r][c], g[r + 1][c + 1], g[r + 1][c]);
                }
            }
        } else if (bf == 6) {
            // HIGH-FIDELITY SCULPTED STYLIZED MINI BACKPACK (#6): Rounded streetwear pack + top grab loop + zippered front pouch + side pockets + contoured shoulder straps & buckles!
            float pcY = wy - 0.035f;
            float pcZ = wz - 0.082f;
            // 1. Main Pack Body (vibrant outfit-colored rounded streetwear pack with sculpted upper dome!)
            buildSkinnedBox(m, 0f, pcY - 0.015f, pcZ, 0.125f, 0.132f, 0.064f,
                    0.56f, 0.24f, 0.72f, 0.42f, 0.58f, 0.26f, B_CHEST);
            buildEllipsoidSkinned(m, 0f, pcY + 0.105f, pcZ, 0.124f, 0.056f, 0.064f,
                    12, 8, 0.56f, 0.24f, 0.72f, 0.42f, 0.52f, 0.28f, B_CHEST, 1f, B_CHEST, 0f);
            // Dark reinforced scuff-guard bottom panel
            buildSkinnedBox(m, 0f, pcY - 0.132f, pcZ, 0.128f, 0.026f, 0.068f,
                    0.77f, 0.91f, 0.86f, 0.98f, 0.48f, 0.35f, B_CHEST);
            // 2. Protruding Lower Front Zippered Utility Pocket + Crisp Metallic Zipper Track & Pull Tab!
            buildSkinnedBox(m, 0f, pcY - 0.052f, pcZ - 0.068f, 0.098f, 0.066f, 0.028f,
                    0.56f, 0.24f, 0.72f, 0.42f, 0.48f, 0.28f, B_CHEST);
            // Top gold/neon pocket zipper strip + dangling zipper pull tab
            buildSkinnedBox(m, 0f, pcY + 0.008f, pcZ - 0.096f, 0.088f, 0.008f, 0.007f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.88f, B_CHEST);
            buildSkinnedBox(m, 0.048f, pcY - 0.012f, pcZ - 0.102f, 0.011f, 0.018f, 0.006f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.20f, 0.92f, B_CHEST);
            // Main upper compartment zipper arch + neon logo patch badge on upper flap
            buildSkinnedBox(m, 0f, pcY + 0.088f, pcZ - 0.064f, 0.108f, 0.009f, 0.008f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.85f, B_CHEST);
            buildSkinnedBox(m, 0f, pcY + 0.044f, pcZ - 0.068f, 0.036f, 0.022f, 0.008f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.24f, 0.85f, B_CHEST);
            // 3. Curved Top Grab Handle Loop!
            emitSolidTube(m,
                    new float[]{-0.052f, -0.042f, 0f, 0.042f, 0.052f},
                    new float[]{pcY + 0.145f, pcY + 0.195f, pcY + 0.212f, pcY + 0.195f, pcY + 0.145f},
                    new float[]{pcZ + 0.008f, pcZ + 0.004f, pcZ, pcZ + 0.004f, pcZ + 0.008f},
                    new float[]{0.014f, 0.015f, 0.016f, 0.015f, 0.014f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.35f, 0.35f, B_CHEST);
            // 4. Twin Side Mesh Pockets + Contoured Padded Shoulder Straps wrapping over shoulders!
            for (int side = -1; side <= 1; side += 2) {
                buildSkinnedBox(m, side * 0.132f, pcY - 0.062f, pcZ, 0.018f, 0.058f, 0.046f,
                        0.77f, 0.91f, 0.86f, 0.98f, 0.35f, 0.28f, B_CHEST);
                // Elastic top trim band on side pocket
                buildSkinnedBox(m, side * 0.136f, pcY - 0.008f, pcZ, 0.018f, 0.009f, 0.048f,
                        0.90f, 0.91f, 0.98f, 0.98f, 0.20f, 0.75f, B_CHEST);
                // Contoured shoulder strap looping cleanly from top of pack over shoulders & back to lower sides!
                emitSolidTube(m,
                        new float[]{side * 0.082f, side * 0.118f, side * 0.134f, side * 0.142f, side * 0.116f},
                        new float[]{pcY + 0.128f, pcY + 0.165f, pcY + 0.045f, pcY - 0.088f, pcY - 0.118f},
                        new float[]{pcZ + 0.052f, 0.045f, 0.086f, 0.010f, pcZ + 0.045f},
                        new float[]{0.018f, 0.020f, 0.019f, 0.016f, 0.015f},
                        0.77f, 0.91f, 0.86f, 0.98f, 0.34f, 0.28f, B_CHEST);
                // Shiny metallic chest strap buckle accent
                buildSkinnedBox(m, side * 0.136f, pcY + 0.022f, 0.092f, 0.016f, 0.018f, 0.010f,
                        0.90f, 0.91f, 0.98f, 0.98f, 0.20f, 0.90f, B_CHEST);
            }
        } else if (bf == 7) {
            // HIGH-FIDELITY RETRO 80s BOOMBOX (#7): Crisp chamfered rectangular chassis + chrome outer trim + twin 3D woofers with neon rings & center domes + cassette deck + tuner dial + top controls + rigid carrying handle + telescoping antenna!
            float bxY = wy - 0.015f;
            float bxZ = wz - 0.082f;
            // 1. Crisp Rectangular Boombox Chassis (sleek charcoal metallic body + bright chrome/neon accent bezel!)
            buildSkinnedBox(m, 0f, bxY, bxZ, 0.235f, 0.112f, 0.062f,
                    0.77f, 0.91f, 0.86f, 0.98f, 0.60f, 0.55f, B_CHEST);
            // Bright accent front/rear perimeter frame bars (top & bottom chrome strips!)
            buildSkinnedBox(m, 0f, bxY + 0.104f, bxZ - 0.058f, 0.238f, 0.014f, 0.010f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.92f, B_CHEST);
            buildSkinnedBox(m, 0f, bxY - 0.104f, bxZ - 0.058f, 0.238f, 0.014f, 0.010f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.92f, B_CHEST);
            // Colored side end-caps matching dancer's outfit vibe!
            for (int side = -1; side <= 1; side += 2) {
                buildSkinnedBox(m, side * 0.236f, bxY, bxZ, 0.012f, 0.108f, 0.058f,
                        0.56f, 0.24f, 0.72f, 0.42f, 0.35f, 0.40f, B_CHEST);
            }
            // 2. Twin Iconic Circular 3D Woofer Speakers facing cleanly outward (-Z rear face!)
            for (int side = -1; side <= 1; side += 2) {
                float sx = side * 0.138f;
                float sy = bxY - 0.008f;
                float sz = bxZ - 0.066f;
                // Outer glowing chrome/neon speaker ring (circular torus built via emitSolidTube!)
                int segs = lodBuild ? 8 : 14;
                float[] rx = new float[segs + 1], ry = new float[segs + 1], rz = new float[segs + 1], rr = new float[segs + 1];
                for (int i = 0; i <= segs; i++) {
                    double a = i * Math.PI * 2.0 / segs;
                    rx[i] = sx + (float) Math.cos(a) * 0.068f;
                    ry[i] = sy + (float) Math.sin(a) * 0.068f;
                    rz[i] = sz;
                    rr[i] = 0.011f;
                }
                emitSolidTube(m, rx, ry, rz, rr, 0.90f, 0.91f, 0.98f, 0.98f, 0.24f, 0.95f, B_CHEST);
                // Deep dark speaker cone dish
                buildEllipsoidSkinned(m, sx, sy, sz + 0.004f, 0.058f, 0.058f, 0.014f,
                        12, 6, 0.77f, 0.91f, 0.86f, 0.98f, 0.25f, 0.30f, B_CHEST, 1f, B_CHEST, 0f);
                // Shiny raised metallic center woofer dust-cap dome!
                buildEllipsoidSkinned(m, sx, sy, sz - 0.008f, 0.023f, 0.023f, 0.016f,
                        10, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.98f, B_CHEST, 1f, B_CHEST, 0f);
                // Small upper tweeter dome near top corners
                buildEllipsoidSkinned(m, sx + side * 0.052f, bxY + 0.068f, sz, 0.016f, 0.016f, 0.009f,
                        8, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.18f, 0.92f, B_CHEST, 1f, B_CHEST, 0f);
            }
            // 3. Center Illuminated Radio Tuner Bar + Cassette Tape Deck Door + Dual Tape Reels!
            buildSkinnedBox(m, 0f, bxY + 0.062f, bxZ - 0.066f, 0.064f, 0.018f, 0.008f,
                    0.90f, 0.91f, 0.98f, 0.98f, 0.20f, 0.95f, B_CHEST);
            // Cassette bay frame + dark window + twin shiny tape spools
            buildSkinnedBox(m, 0f, bxY - 0.018f, bxZ - 0.065f, 0.054f, 0.044f, 0.009f,
                    0.56f, 0.24f, 0.72f, 0.42f, 0.26f, 0.45f, B_CHEST);
            buildSkinnedBox(m, 0f, bxY - 0.018f, bxZ - 0.072f, 0.040f, 0.024f, 0.006f,
                    0.77f, 0.91f, 0.86f, 0.98f, 0.18f, 0.40f, B_CHEST);
            for (int side = -1; side <= 1; side += 2) {
                buildEllipsoidSkinned(m, side * 0.019f, bxY - 0.018f, bxZ - 0.076f, 0.010f, 0.010f, 0.006f,
                        8, 4, 0.90f, 0.91f, 0.98f, 0.98f, 0.16f, 0.95f, B_CHEST, 1f, B_CHEST, 0f);
            }
            // Row of 5 classic top cassette transport keys + twin rotary dials on top deck!
            for (int k = -2; k <= 2; k++) {
                buildSkinnedBox(m, k * 0.022f, bxY + 0.120f, bxZ - 0.010f, 0.008f, 0.010f, 0.016f,
                        0.90f, 0.91f, 0.98f, 0.98f, 0.18f, 0.90f, B_CHEST);
            }
            for (int side = -1; side <= 1; side += 2) {
                buildTaperedCylinderSkinned(m, side * 0.118f, bxY + 0.110f, bxZ - 0.012f, bxY + 0.132f,
                        0.016f, 0.015f, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.20f, 0.92f, B_CHEST);
            }
            // 4. Classic Raised Rigid Chrome U-Bracket Carrying Handle across the top!
            emitSolidTube(m,
                    new float[]{-0.175f, -0.175f, 0f, 0.175f, 0.175f},
                    new float[]{bxY + 0.108f, bxY + 0.186f, bxY + 0.190f, bxY + 0.186f, bxY + 0.108f},
                    new float[]{bxZ, bxZ, bxZ, bxZ, bxZ},
                    new float[]{0.014f, 0.015f, 0.017f, 0.015f, 0.014f},
                    0.90f, 0.91f, 0.98f, 0.98f, 0.34f, 0.92f, B_CHEST);
            // 5. Jaunty Diagonal Telescoping Chrome Radio Antenna with shiny ball tip!
            emitSolidTube(m,
                    new float[]{0.195f, 0.265f, 0.335f},
                    new float[]{bxY + 0.108f, bxY + 0.265f, bxY + 0.420f},
                    new float[]{bxZ + 0.018f, bxZ + 0.008f, bxZ - 0.002f},
                    new float[]{0.0075f, 0.0055f, 0.0038f},
                    0.90f, 0.91f, 0.98f, 0.98f, 0.22f, 0.96f, B_CHEST);
            buildEllipsoidSkinned(m, 0.335f, bxY + 0.424f, bxZ - 0.002f, 0.012f, 0.012f, 0.012f,
                    8, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.20f, 0.98f, B_CHEST, 1f, B_CHEST, 0f);
            // 6. Diagonal Cross-Body Carry Strap holding the boombox snugly on the dancer's back!
            emitSolidTube(m,
                    new float[]{-0.215f, -0.145f, 0.020f, 0.155f, 0.215f},
                    new float[]{bxY + 0.088f, bxY + 0.168f, bxY + 0.010f, bxY - 0.110f, bxY - 0.080f},
                    new float[]{bxZ + 0.048f, 0.040f, 0.102f, 0.032f, bxZ + 0.048f},
                    new float[]{0.015f, 0.016f, 0.016f, 0.015f, 0.014f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.30f, 0.30f, B_CHEST);
        } else if (bf == 11) {
            // Holo Guitar slung stylishly diagonally across back!
            buildEllipsoidSkinned(m, -0.10f, wy - 0.12f, wz - 0.06f, 0.14f, 0.16f, 0.032f,
                    12, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.75f, 0.90f, B_CHEST, 1f, B_CHEST, 0f);
            emitSolidTube(m, new float[]{-0.06f, 0.18f}, new float[]{wy - 0.04f, wy + 0.36f},
                    new float[]{wz - 0.06f, wz - 0.06f}, new float[]{0.024f, 0.020f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.65f, 0.70f, B_CHEST);
        } else if (bf == 13) {
            // Orbiting Planet Rings (Ultimate 110-Trophy Cosmic Flair!)
            emitRingTube(m, 0f, wy + 0.04f, wz - 0.04f, 0.44f, 0.014f, 0.90f, 0.91f, 0.98f, 0.98f, B_WINGS);
            buildEllipsoidSkinned(m, 0.44f, wy + 0.04f, wz - 0.04f, 0.048f, 0.048f, 0.048f,
                    10, 8, 0.90f, 0.91f, 0.98f, 0.98f, 0.70f, 0.95f, B_WINGS, 1f, B_WINGS, 0f);
        } else if (bf == 14) {
            // Iconic 3D Glowing Neon Light Disc mounted sleekly vertically on upper back (Future SciFi Girl!)
            int segs = lodBuild ? 12 : 22;
            float[] rxOuter = new float[segs + 1], ryOuter = new float[segs + 1], rzOuter = new float[segs + 1], rrOuter = new float[segs + 1];
            float[] rxInner = new float[segs + 1], ryInner = new float[segs + 1], rzInner = new float[segs + 1], rrInner = new float[segs + 1];
            float cyDisc = wy + 0.02f, czDisc = wz - 0.025f;
            for (int i = 0; i <= segs; i++) {
                double a = i * Math.PI * 2.0 / segs;
                float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                rxOuter[i] = ca * 0.165f; ryOuter[i] = cyDisc + sa * 0.165f; rzOuter[i] = czDisc; rrOuter[i] = 0.016f;
                rxInner[i] = ca * 0.125f; ryInner[i] = cyDisc + sa * 0.125f; rzInner[i] = czDisc + 0.005f; rrInner[i] = 0.018f;
            }
            emitSolidTube(m, rxInner, ryInner, rzInner, rrInner, 0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.75f, B_CHEST);
            emitSolidTube(m, rxOuter, ryOuter, rzOuter, rrOuter, 0.90f, 0.91f, 0.98f, 0.98f, 0.55f, 0.98f, B_CHEST);
        } else if (bf == 15) {
            // Trailing loose fluttering 3D Mummy Linen Bandage Ribbons streaming off back & shoulders!
            for (int side = -1; side <= 1; side += 2) {
                emitHairLockTube(m,
                        new float[]{side * 0.14f, side * 0.22f, side * 0.26f, side * 0.20f, side * 0.28f},
                        new float[]{wy + 0.10f, wy - 0.08f, wy - 0.28f, wy - 0.48f, wy - 0.66f},
                        new float[]{wz, wz - 0.08f, wz - 0.14f, wz - 0.10f, wz - 0.18f},
                        new float[]{0.026f, 0.028f, 0.026f, 0.022f, 0.014f},
                        0.28f, 0.90f, 0.98f, 0.91f, 0.98f, B_WINGS);
            }
        } else if (bf == 16) {
            // Sleek Black-Sheathed 3D Shinobi Katana slung diagonally across the Ninja's back!
            emitSolidTube(m, new float[]{-0.18f, 0.20f}, new float[]{wy - 0.28f, wy + 0.34f},
                    new float[]{wz - 0.05f, wz - 0.05f}, new float[]{0.022f, 0.020f},
                    0.77f, 0.91f, 0.86f, 0.98f, 0.55f, 0.55f, B_CHEST);
            buildEllipsoidSkinned(m, 0.16f, wy + 0.26f, wz - 0.05f, 0.044f, 0.018f, 0.044f,
                    8, 6, 0.90f, 0.91f, 0.98f, 0.98f, 0.50f, 0.85f, B_CHEST, 1f, B_CHEST, 0f);
        } else if (bf == 17) {
            // Chunky White PLSS Life-Support Backpack (tall white pressurized pack, upper OPS oxygen dome pack, side ribbed pouches, metallic control strip & twin whip antennas)
            float pxY = wy + 0.025f;
            float pxZ = wz - 0.105f;
            // 1. Main Tall Rectangular White Pressurized PLSS Core Pack
            buildSkinnedBox(m, 0f, pxY - 0.025f, pxZ, 0.158f, 0.215f, 0.095f,
                    0.905f, 0.885f, 0.975f, 0.935f, 0.52f, 0.28f, B_CHEST);
            // 2. Upper Horizontal Oxygen Purge System (OPS) Pack sitting cleanly atop PLSS!
            buildSkinnedBox(m, 0f, pxY + 0.220f, pxZ + 0.008f, 0.148f, 0.055f, 0.082f,
                    0.905f, 0.885f, 0.975f, 0.935f, 0.44f, 0.30f, B_CHEST);
            // 3. Metallic Anodized Silver Trim Bands & Rear Valve Panel!
            buildSkinnedBox(m, 0f, pxY + 0.168f, pxZ, 0.164f, 0.016f, 0.100f,
                    0.905f, 0.955f, 0.975f, 0.992f, 0.26f, 0.65f, B_CHEST);
            buildSkinnedBox(m, 0f, pxY - 0.140f, pxZ - 0.098f, 0.112f, 0.048f, 0.018f,
                    0.905f, 0.955f, 0.975f, 0.992f, 0.24f, 0.60f, B_CHEST);
            // 4. Sculpted Side Thermal Blanket Pouches + Twin Sleek Radio Whip Antennas!
            for (int side = -1; side <= 1; side += 2) {
                buildSkinnedBox(m, side * 0.165f, pxY - 0.010f, pxZ, 0.022f, 0.155f, 0.068f,
                        0.905f, 0.885f, 0.975f, 0.935f, 0.36f, 0.26f, B_CHEST);
            }
            // Sleek comms whip antenna rising cleanly from upper-right corner of OPS pack!
            emitSolidTube(m,
                    new float[]{0.115f, 0.128f, 0.142f},
                    new float[]{pxY + 0.265f, pxY + 0.395f, pxY + 0.510f},
                    new float[]{pxZ, pxZ - 0.012f, pxZ - 0.024f},
                    new float[]{0.007f, 0.005f, 0.003f},
                    0.905f, 0.955f, 0.975f, 0.992f, 0.20f, 0.88f, B_CHEST);
        }
    }

    /** Apollo A7L 3D Pressurized EVA Chest RCU Control Box, Puffy Shoulder Caps & Corrugated White Oxygen Hoses looping cleanly to PLSS! */
    private static void buildAstronautSuitDetails(SkinnedMesh m) {
        float cy = m.restPos[B_CHEST][1];
        // 1. Sculpted 3D White Chest RCU (Remote Control Unit) Box + Dark Central Toggle Switch Bank!
        buildSkinnedBox(m, 0f, cy + 0.122f, 0.146f, 0.072f, 0.056f, 0.036f,
                0.905f, 0.885f, 0.975f, 0.935f, 0.42f, 0.32f, B_CHEST);
        buildSkinnedBox(m, 0f, cy + 0.124f, 0.184f, 0.018f, 0.042f, 0.010f,
                0.77f, 0.91f, 0.86f, 0.98f, 0.22f, 0.68f, B_CHEST);
        // 2. Sculpted Puffy White Pressurized Shoulder Caps & Thigh Utility Pocket!
        for (int side = -1; side <= 1; side += 2) {
            buildEllipsoidSkinned(m, side * (m.shX + 0.010f), m.restPos[B_L_UARM][1] + 0.006f, 0f,
                    0.078f, 0.068f, 0.078f, 10, 6, 0.905f, 0.885f, 0.975f, 0.935f, 0.42f, 0.24f, B_CHEST, 0.65f, (side < 0 ? B_L_UARM : B_R_UARM), 0.35f);
            // Twin Corrugated White Oxygen Hoses curving naturally from front chest ports around waist back into PLSS pack!
            emitSolidTube(m,
                    new float[]{side * 0.055f, side * 0.145f, side * 0.195f, side * 0.172f, side * 0.115f},
                    new float[]{cy + 0.015f, cy - 0.020f, cy - 0.042f, cy - 0.025f, cy + 0.010f},
                    new float[]{0.148f, 0.128f, 0.018f, -0.105f, -0.175f},
                    new float[]{0.018f, 0.021f, 0.021f, 0.020f, 0.018f},
                    0.905f, 0.885f, 0.975f, 0.935f, 0.32f, 0.26f, B_CHEST);
            emitSolidTube(m,
                    new float[]{side * 0.062f, side * 0.148f, side * 0.192f, side * 0.168f, side * 0.110f},
                    new float[]{cy - 0.078f, cy - 0.115f, cy - 0.118f, cy - 0.095f, cy - 0.065f},
                    new float[]{0.142f, 0.118f, 0.010f, -0.108f, -0.175f},
                    new float[]{0.017f, 0.020f, 0.020f, 0.019f, 0.017f},
                    0.905f, 0.885f, 0.975f, 0.935f, 0.32f, 0.26f, B_CHEST);
        }
        // Left thigh utility cargo pocket (matching reference!)
        buildSkinnedBox(m, m.hipSpan + 0.032f, m.restPos[B_R_THIGH][1] - 0.215f, 0.078f, 0.044f, 0.074f, 0.024f,
                0.905f, 0.885f, 0.975f, 0.935f, 0.34f, 0.22f, B_R_THIGH);
    }

    /** 8. Dynamic Wagging 3D Mascot Tails (Fox, Cat, Bunny, Bear, Duck)! */
    private static void buildSpeciesTail(SkinnedMesh m, CharacterModel cm) {
        float ty = m.restPos[B_TAIL][1];
        float tz = m.restPos[B_TAIL][2];
        if (cm.outfitIdx == 37 || cm.faceIdx == 30) {
            // Adorable Fluffy Stubby Pembroke Corgi Bob-Tail Nub (NOT a long fox tail!)
            buildEllipsoidSkinned(m, 0f, ty + 0.022f, tz - 0.036f, 0.062f, 0.058f, 0.068f,
                    12, 8, 0.08f, 0.54f, 0.44f, 0.72f, 0.65f, 0.14f, B_TAIL, 1f, B_TAIL, 0f);
            buildEllipsoidSkinned(m, 0f, ty + 0.014f, tz - 0.072f, 0.044f, 0.042f, 0.040f,
                    10, 6, 0.08f, 0.78f, 0.44f, 0.90f, 0.55f, 0.12f, B_TAIL, 1f, B_TAIL, 0f);
        } else if (m.isWerewolf) {
            // Reworked Werewolf: Thick wild ragged charcoal bushy wolf tail whipping dynamically behind him!
            emitHairLockTube(m,
                    new float[]{0f, 0.02f, 0.05f, 0.04f, 0.01f, 0f},
                    new float[]{ty, ty - 0.08f, ty - 0.14f, ty - 0.10f, ty + 0.02f, ty + 0.12f},
                    new float[]{tz, tz - 0.14f, tz - 0.30f, tz - 0.44f, tz - 0.52f, tz - 0.56f},
                    new float[]{0.068f, 0.102f, 0.118f, 0.102f, 0.065f, 0.016f},
                    0.95f, 0.08f, 0.44f, 0.54f, 0.72f, B_TAIL);
        } else if (m.isFox) {
            // Reworked DJ Fox: ENORMOUS Sweeping S-Curved Plush Red-Orange Fox Tail with Fluffy Snowy-White Tail Tip!
            emitHairLockTube(m,
                    new float[]{0f, 0.02f, 0.04f, 0.04f, 0.02f},
                    new float[]{ty, ty - 0.06f, ty - 0.08f, ty + 0.02f, ty + 0.14f},
                    new float[]{tz, tz - 0.13f, tz - 0.28f, tz - 0.40f, tz - 0.46f},
                    new float[]{0.058f, 0.105f, 0.128f, 0.122f, 0.095f},
                    0.95f, 0.08f, 0.44f, 0.54f, 0.72f, B_TAIL);
            // Big fluffy snowy-white fox tail tip!
            emitHairLockTube(m,
                    new float[]{0.02f, 0.01f, 0f},
                    new float[]{ty + 0.12f, ty + 0.24f, ty + 0.34f},
                    new float[]{tz - 0.45f, tz - 0.50f, tz - 0.52f},
                    new float[]{0.096f, 0.068f, 0.014f},
                    0.95f, 0.08f, 0.44f, 0.80f, 0.96f, B_TAIL);
        } else if (m.isBunny) {
            // Reworked Pop Bunny: Big Fluffy Multi-Puff Snowy-White Cotton-Ball Bunny Tail!
            buildEllipsoidSkinned(m, 0f, ty + 0.02f, tz - 0.065f, 0.096f, 0.092f, 0.098f,
                    12, 8, 0.08f, 0.80f, 0.44f, 0.96f, 0.80f, 0.14f, B_TAIL, 1f, B_TAIL, 0f);
            if (!lodBuild) {
                float[][] pf = {{-0.052f, 0.04f, -0.02f}, {0.052f, 0.04f, -0.02f}, {0f, -0.03f, -0.04f}, {0f, 0.06f, -0.03f}};
                for (float[] o : pf) {
                    buildEllipsoidSkinned(m, o[0], ty + 0.02f + o[1], tz - 0.065f + o[2], 0.058f, 0.056f, 0.058f,
                            8, 6, 0.08f, 0.80f, 0.44f, 0.96f, 0.65f, 0.14f, B_TAIL, 1f, B_TAIL, 0f);
                }
            }
        } else if (m.isDuck) {
            // Reworked Disco Duck: Cheerful Clean Upturned Golden Duck Tail Feathers (low outScale = crisp yellow!)
            buildEllipsoidSkinned(m, 0f, ty + 0.065f, tz - 0.115f,
                    0.068f, 0.056f, 0.118f, 10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.24f, 0.18f, B_TAIL, 1f, B_TAIL, 0f);
            buildEllipsoidSkinned(m, 0f, ty + 0.108f, tz - 0.175f,
                    0.044f, 0.038f, 0.072f, 10, 6, 0.08f, 0.54f, 0.44f, 0.72f, 0.22f, 0.18f, B_TAIL, 1f, B_TAIL, 0f);
        } else if (m.isTimothy) {
            // Timothy Termite: Ant/Termite-Style Downward-Angled Glossy Amber Chitin Gaster Abdomen (color-matched to torso, plump teardrop profile — NOT a tail!)
            float[] segY = {ty - 0.008f, ty - 0.058f, ty - 0.125f, ty - 0.195f, ty - 0.252f};
            float[] segZ = {tz - 0.025f, tz - 0.102f, tz - 0.192f, tz - 0.272f, tz - 0.326f};
            float[] segR = {0.072f,      0.132f,      0.156f,      0.130f,      0.072f};
            for (int k = 0; k < segY.length; k++) {
                float vStart = 0.76f + (k % 2) * 0.07f;
                buildEllipsoidSkinned(m, 0f, segY[k], segZ[k],
                        segR[k], segR[k] * 0.92f, segR[k] * 0.88f,
                        12, 8, 0.08f, vStart, 0.44f, vStart + 0.14f, 0.24f, 0.45f, B_TAIL, 1f, B_TAIL, 0f);
            }
        } else if (cm.base == CharacterModel.BASE_CAT) {
            // Sleek sinuous Cat tail!
            emitHairLockTube(m,
                    new float[]{0f, 0.02f, 0.06f, 0.09f, 0.06f, 0.02f},
                    new float[]{ty, ty - 0.05f, ty - 0.04f, ty + 0.06f, ty + 0.18f, ty + 0.28f},
                    new float[]{tz, tz - 0.11f, tz - 0.22f, tz - 0.30f, tz - 0.34f, tz - 0.31f},
                    new float[]{0.026f, 0.028f, 0.026f, 0.024f, 0.022f, 0.012f},
                    1.0f, 0.78f, 0.96f, 0.80f, 0.86f, B_TAIL);
        } else if (cm.base == CharacterModel.BASE_BEAR) {
            buildEllipsoidSkinned(m, 0f, ty + 0.01f, tz - 0.04f, 0.058f, 0.058f, 0.064f,
                    10, 8, 0.78f, 0.80f, 0.96f, 0.86f, 0.85f, 0.18f, B_TAIL, 1f, B_TAIL, 0f);
        }
    }

    // ---- GEOMETRY PRIMITIVE HELPERS ----

    private static void emitPointedEar(SkinnedMesh m, float bx, float by, float bz, float tiltX, float h, float rBase,
                                       float u0, float v0, float u1, float v1, int bone) {
        emitHairLockTube(m,
                new float[]{bx, bx + tiltX * 0.55f, bx + tiltX},
                new float[]{by, by + h * 0.55f, by + h},
                new float[]{bz, bz, bz - 0.008f},
                new float[]{rBase, rBase * 0.62f, 0.006f},
                0.55f, u0, u1, v0, v1, bone);
    }

    private static void emitRingTube(SkinnedMesh m, float cx, float cy, float cz, float majorR, float minorR,
                                     float u0, float v0, float u1, float v1, int bone) {
        int segs = lodBuild ? 10 : 20, sides = lodBuild ? 4 : 6;
        int[][] g = new int[segs + 1][sides + 1];
        for (int i = 0; i <= segs; i++) {
            float f = i / (float) segs;
            float a = f * (float) (Math.PI * 2.0);
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            float rx = cx + ca * majorR, rz = cz + sa * majorR;
            for (int s = 0; s <= sides; s++) {
                float sf = s / (float) sides;
                float b = sf * (float) (Math.PI * 2.0);
                float cb = (float) Math.cos(b), sb = (float) Math.sin(b);
                g[i][s] = m.addVert(rx + ca * cb * minorR, cy + sb * minorR, rz + sa * cb * minorR,
                        u0 + f * (u1 - u0), v0 + sf * (v1 - v0), 0.65f, 0.90f, bone, 1f, bone, 0f);
            }
        }
        for (int i = 0; i < segs; i++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(g[i][s], g[i][s + 1], g[i + 1][s + 1]);
                m.addTri(g[i][s], g[i + 1][s + 1], g[i + 1][s]);
            }
        }
    }

    private static void emitHairLockTube(SkinnedMesh m, float[] cx, float[] cy, float[] cz,
                                         float[] rad, float flatRatio, float u0, float u1, float v0, float v1, int hairBone) {
        int segs = cx.length, sides = lodBuild ? 5 : 8;
        int[][] grid = new int[segs][sides + 1];
        for (int i = 0; i < segs; i++) {
            float t = i / (float) (segs - 1);
            int i0 = Math.max(0, i - 1), i1 = Math.min(segs - 1, i + 1);
            float tx = cx[i1] - cx[i0], ty = cy[i1] - cy[i0], tz = cz[i1] - cz[i0];
            float tLen = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            if (tLen > 1e-5f) { tx /= tLen; ty /= tLen; tz /= tLen; } else { ty = -1f; }

            float ox = cx[i], oy = 0f, oz = cz[i];
            float oLen = (float) Math.sqrt(ox * ox + oz * oz);
            if (oLen > 1e-4f) { ox /= oLen; oz /= oLen; } else { oz = -1f; }

            float bx = ty * oz - tz * oy, by = tz * ox - tx * oz, bz = tx * oy - ty * ox;
            float bLen = (float) Math.sqrt(bx * bx + by * by + bz * bz);
            if (bLen > 1e-5f) { bx /= bLen; by /= bLen; bz /= bLen; } else { bx = 1f; by = 0f; bz = 0f; }
            float nx = by * tz - bz * ty, ny = bz * tx - bx * tz, nz = bx * ty - by * tx;

            int rootBone = (hairBone == B_TAIL) ? B_PELVIS : B_HEAD;
            float wDyn = clamp01((t - 0.16f) / 0.64f);
            wDyn = wDyn * wDyn;
            if (hairBone == B_HEAD) wDyn = 0f;
            float vVal = v0 + t * (v1 - v0);
            float rW = rad[i], rD = rad[i] * flatRatio;

            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float ang = frac * (float) (Math.PI * 2.0);
                float ca = (float) Math.cos(ang), sa = (float) Math.sin(ang);
                grid[i][s] = m.addVert(
                        cx[i] + bx * (ca * rW) + nx * (sa * rD),
                        cy[i] + by * (ca * rW) + ny * (sa * rD),
                        cz[i] + bz * (ca * rW) + nz * (sa * rD),
                        u0 + frac * (u1 - u0), vVal, 1.02f, 0.72f, rootBone, 1f - wDyn, hairBone, wDyn);
            }
            m.addSeamPair(grid[i][0], grid[i][sides]);
        }
        // Since B = T x O and N = B x T, B x N = -T, so reverse winding ensures OUTWARD CCW normals on ALL hair locks, ears & tails!
        for (int i = 0; i < segs - 1; i++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(grid[i][s], grid[i + 1][s + 1], grid[i][s + 1]);
                m.addTri(grid[i][s], grid[i + 1][s], grid[i + 1][s + 1]);
            }
        }
    }

    /** Emits a crisp 6-face flat-shaded skinned 3D box with clean outward normals for backpacks, boomboxes & props! */
    private static void buildSkinnedBox(SkinnedMesh m, float cx, float cy, float cz,
                                        float hx, float hy, float hz,
                                        float u0, float v0, float u1, float v1,
                                        float oScale, float specVal, int bone) {
        float x0 = cx - hx, x1 = cx + hx;
        float y0 = cy - hy, y1 = cy + hy;
        float z0 = cz - hz, z1 = cz + hz;
        // Each face has its own 4 verts so flat box edges stay razor-crisp in cel shading!
        float[][][] faces = {
                // +Z front (CCW looking from +Z)
                {{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}},
                // -Z back (CCW looking from -Z)
                {{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}},
                // +X right (CCW looking from +X)
                {{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}},
                // -X left (CCW looking from -X)
                {{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}},
                // +Y top (CCW looking from +Y)
                {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}},
                // -Y bottom (CCW looking from -Y)
                {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}}
        };
        for (float[][] f : faces) {
            int a = m.addVert(f[0][0], f[0][1], f[0][2], u0, v0, oScale, specVal, bone, 1f, bone, 0f);
            int b = m.addVert(f[1][0], f[1][1], f[1][2], u0, v1, oScale, specVal, bone, 1f, bone, 0f);
            int c = m.addVert(f[2][0], f[2][1], f[2][2], u1, v1, oScale, specVal, bone, 1f, bone, 0f);
            int d = m.addVert(f[3][0], f[3][1], f[3][2], u1, v0, oScale, specVal, bone, 1f, bone, 0f);
            m.addTri(a, b, c);
            m.addTri(a, c, d);
        }
    }

    private static void buildEllipsoidSkinned(SkinnedMesh m, float cx, float cy, float cz,
                                              float rx, float ry, float rz, int lonS, int latS,
                                              float u0, float v0, float u1, float v1,
                                              float oScale, float specVal, int b0, float w0, int b1, float w1) {
        if (lodBuild) {
            lonS = Math.max(5, lonS / 2);
            latS = Math.max(4, latS / 2);
        }
        int[][] g = new int[latS + 1][lonS + 1];
        for (int i = 0; i <= latS; i++) {
            float lat = i / (float) latS;
            float phi = lat * (float) Math.PI;
            float sinP = (float) Math.sin(phi), cosP = (float) Math.cos(phi);
            float vv = v0 + lat * (v1 - v0);
            for (int j = 0; j <= lonS; j++) {
                float frac = j / (float) lonS;
                float theta = (frac - 0.5f) * (float) (Math.PI * 2.0);
                g[i][j] = m.addVert(
                        cx + rx * sinP * (float) Math.sin(theta),
                        cy + ry * cosP,
                        cz + rz * sinP * (float) Math.cos(theta),
                        u0 + frac * (u1 - u0), vv, oScale, specVal, b0, w0, b1, w1);
            }
            m.addSeamPair(g[i][0], g[i][lonS]);
        }
        for (int i = 0; i < latS; i++) {
            for (int j = 0; j < lonS; j++) {
                if (i > 0) m.addTri(g[i][j], g[i + 1][j + 1], g[i][j + 1]);
                if (i < latS - 1) m.addTri(g[i][j], g[i + 1][j], g[i + 1][j + 1]);
            }
        }
    }

    private static void buildTaperedCylinderSkinned(SkinnedMesh m, float cx, float yBot, float cz, float yTop,
                                                    float rBot, float rTop, int sides,
                                                    float u0, float v0, float u1, float v1,
                                                    float oScale, float specVal, int bone) {
        int[] bot = new int[sides + 1], top = new int[sides + 1];
        for (int s = 0; s <= sides; s++) {
            float frac = s / (float) sides;
            float th = (frac - 0.5f) * (float) (Math.PI * 2.0);
            float sn = (float) Math.sin(th), cs = (float) Math.cos(th);
            float uu = u0 + frac * (u1 - u0);
            bot[s] = m.addVert(cx + rBot * sn, yBot, cz + rBot * cs, uu, v1, oScale, specVal, bone, 1f, bone, 0f);
            top[s] = m.addVert(cx + rTop * sn, yTop, cz + rTop * cs, uu, v0, oScale, specVal, bone, 1f, bone, 0f);
        }
        for (int s = 0; s < sides; s++) {
            m.addTri(bot[s], bot[s + 1], top[s + 1]);
            m.addTri(bot[s], top[s + 1], top[s]);
        }
    }

    private static void emitSolidTube(SkinnedMesh m, float[] cx, float[] cy, float[] cz, float[] rad,
                                      float u0, float v0, float u1, float v1,
                                      float oScale, float specVal, int bone) {
        int segs = cx.length, sides = lodBuild ? 4 : 6;
        int[][] g = new int[segs][sides + 1];
        for (int i = 0; i < segs; i++) {
            int i0 = Math.max(0, i - 1), i1 = Math.min(segs - 1, i + 1);
            float tx = cx[i1] - cx[i0], ty = cy[i1] - cy[i0], tz = cz[i1] - cz[i0];
            float tl = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
            if (tl > 1e-5f) { tx /= tl; ty /= tl; tz /= tl; } else { tz = 1f; }
            float ux = 0f, uy = 1f, uz = 0f;
            if (Math.abs(ty) > 0.9f) { ux = 1f; uy = 0f; }
            float bx = ty * uz - tz * uy, by = tz * ux - tx * uz, bz = tx * uy - ty * ux;
            float bl = (float) Math.sqrt(bx * bx + by * by + bz * bz);
            bx /= bl; by /= bl; bz /= bl;
            float nx = by * tz - bz * ty, ny = bz * tx - bx * tz, nz = bx * ty - by * tx;
            float vv = v0 + (i / (float) Math.max(1, segs - 1)) * (v1 - v0);
            for (int s = 0; s <= sides; s++) {
                float frac = s / (float) sides;
                float ang = frac * (float) (Math.PI * 2.0);
                float ca = (float) Math.cos(ang), sa = (float) Math.sin(ang);
                g[i][s] = m.addVert(
                        cx[i] + (bx * ca + nx * sa) * rad[i],
                        cy[i] + (by * ca + ny * sa) * rad[i],
                        cz[i] + (bz * ca + nz * sa) * rad[i],
                        u0 + frac * (u1 - u0), vv, oScale, specVal, bone, 1f, bone, 0f);
            }
        }
        for (int i = 0; i < segs - 1; i++) {
            for (int s = 0; s < sides; s++) {
                m.addTri(g[i][s], g[i][s + 1], g[i + 1][s + 1]);
                m.addTri(g[i][s], g[i + 1][s + 1], g[i + 1][s]);
            }
        }
    }

    // ---- MATRIX OPS ----

    private static void setIdentity(float[] m) {
        for (int i = 0; i < 16; i++) m[i] = 0f;
        m[0] = m[5] = m[10] = m[15] = 1f;
    }

    private static void copyM(float[] dst, float[] src) { System.arraycopy(src, 0, dst, 0, 16); }

    private static void translate(float[] m, float x, float y, float z) {
        m[3]  += m[0] * x + m[1] * y + m[2] * z;
        m[7]  += m[4] * x + m[5] * y + m[6] * z;
        m[11] += m[8] * x + m[9] * y + m[10] * z;
    }

    private static void scaleM(float[] m, float sx, float sy, float sz) {
        m[0] *= sx; m[4] *= sx; m[8]  *= sx;
        m[1] *= sy; m[5] *= sy; m[9]  *= sy;
        m[2] *= sz; m[6] *= sz; m[10] *= sz;
    }

    private static void rotateX(float[] m, float rad) {
        if (Math.abs(rad) < 1e-5f) return;
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        for (int r = 0; r < 12; r += 4) {
            float m1 = m[r + 1], m2 = m[r + 2];
            m[r + 1] = m1 * c + m2 * s;
            m[r + 2] = -m1 * s + m2 * c;
        }
    }

    private static void rotateY(float[] m, float rad) {
        if (Math.abs(rad) < 1e-5f) return;
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        for (int r = 0; r < 12; r += 4) {
            float m0 = m[r], m2 = m[r + 2];
            m[r]     = m0 * c - m2 * s;
            m[r + 2] = m0 * s + m2 * c;
        }
    }

    private static void rotateZ(float[] m, float rad) {
        if (Math.abs(rad) < 1e-5f) return;
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        for (int r = 0; r < 12; r += 4) {
            float m0 = m[r], m1 = m[r + 1];
            m[r]     = m0 * c + m1 * s;
            m[r + 1] = -m0 * s + m1 * c;
        }
    }

    private static float gauss(float x, float center, float sigma) {
        float d = (x - center) / sigma;
        return (float) Math.exp(-0.5 * d * d);
    }

    private static float clamp01(float v) { return v < 0f ? 0f : (v > 1f ? 1f : v); }
}
