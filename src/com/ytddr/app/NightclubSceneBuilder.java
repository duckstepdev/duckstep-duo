package com.ytddr.app;

import android.graphics.Bitmap;

import java.util.Random;

/**
 * Full 3D Underground Neon Nightclub Environment & Living Modeled-Character Crowd Builder!
 *
 * Emits all 3D club architecture, live props & REAL randomly generated modeled dancer club-goers
 * straight into ToonEngine3D's shared 24-bit hardware Z-buffer:
 *  - Raised LED DJ Booth with rotating vinyl decks, glowing mixer & REAL modeled Club DJ wearing DJ Headphones!
 *  - Flanking Towering Speaker Stacks with bass-thumping 3D woofer cones!
 *  - Stylish Backlit Neon Club Bar (stage right) with glowing bottles, barstools & pendant lights + VIP booth (left)!
 *  - High Overhead 3D Projector Wall & Volumetric Light Cone Beams (projects real MediaPlayer YouTube MP4 video
 *    in true 3D perspective with ZERO YouTube UI chrome, or beat-synced VJ visuals for audio-only tracks!).
 *  - 18 Dense Living Club-Goers built from our ACTUAL modeled CharacterModel parts (all 9 species bases,
 *    17 hairstyles, 16 headgear, 17 outfits, skirts, boots/skates, accessories & StylizedFaceAtlas cel shading!),
 *    each running an independent DanceChoreography sequencer & phase offset so nobody looks like a repeating clone!
 */
public final class NightclubSceneBuilder {

    private static final int ARCHETYPE_COUNT = ToonEngine3D.CROWD_SLOTS; // 19: [0]=DJ, [1..18]=18 completely unique randomized crowd dancers!
    private static final int CROWD_COUNT = 18; // 18 densely packed club-goers (100% unique — ZERO duplicate clones!)

    private static final class CrowdDancer {
        int archetypeIdx; // 1..18 (maps 1:1 to ToonEngine3D slot = HERO_SLOTS + archetypeIdx)
        float x, z, facingYaw;
        float scale;
        float phaseOff;
        float tempoMult;
        boolean hasGlowstick;
        float glowR, glowG, glowB;
        final DancerMeshBuilder.DanceState danceState = new DancerMeshBuilder.DanceState();
    }

    private static final CharacterModel[] ARCHETYPES = new CharacterModel[ARCHETYPE_COUNT];
    private static final StylizedFaceAtlas[] ATLASES = new StylizedFaceAtlas[ARCHETYPE_COUNT];
    private static final Bitmap[] ATLAS_BITMAPS = new Bitmap[ARCHETYPE_COUNT];
    private static final int[] ATLAS_VERSIONS = new int[ARCHETYPE_COUNT];
    private static final CrowdDancer[] CROWD = new CrowdDancer[CROWD_COUNT];
    private static final DancerMeshBuilder.DanceState DJ_DANCE = new DancerMeshBuilder.DanceState();
    private static boolean atlasesReady = false;
    private static float lastUpdateSec = -1f;
    private static String lastPlayerSig = "";
    private static final Random CROWD_RNG = new Random(System.nanoTime() ^ 0xD4CE7777L);
    // Active front-row crowd member currently onstage performing a live Crowd Interaction Special (-1 = none!)
    public static int activeCrowdInteractorIdx = -1;
    public static boolean crowdStageActive = false;

    private static final int[] HUMAN_SKINS    = {0, 1, 2, 3, 4, 12};
    private static final int[] FEMALE_HAIRS   = {0, 1, 2, 4, 5, 6, 10, 11, 12, 13, 15, 16};
    private static final int[] MALE_HAIRS     = {3, 6, 7, 8, 14, 17};
    private static final int[] FEMALE_OUTFITS = {0, 1, 2, 3, 4, 6, 8, 10, 11, 12, 14, 15, 16};
    private static final int[] MALE_OUTFITS   = {4, 5, 7, 8, 9, 13};
    private static final int[] FEMALE_BOTTOMS = {0, 1, 2, 5, 6, 7, 8};
    private static final int[] MALE_BOTTOMS   = {2, 3, 4, 9};
    private static final int[] FEMALE_SHOES   = {0, 1, 2, 3, 4, 6, 7, 8, 9};
    private static final int[] MALE_SHOES     = {2, 3, 4, 5, 8};
    private static final int[] HUMAN_HEADGEAR = {2, 2, 2, 0, 1, 3, 4, 6, 7, 8, 12, 13};
    private static final int[] HUMAN_BACK     = {1, 1, 1, 0, 5, 6, 7};

    // Rich non-human species pool (each drawn WITHOUT replacement so zero species clones appear in the crowd!)
    private static final int[] NONHUMAN_PRESETS = {
            5,  // Pop Bunny
            6,  // Disco Duck
            4,  // DJ Fox
            7,  // Cyber Bot
            16, // Werewolf
            23, // Alien
            21, // Sasquatch
            28, // Corgi
            29, // Gingy
            27, // Snowman
            30, // Timothy
            14, // Sheet Ghost
            15  // Mummy
    };
    // Distinct alternate feather/fur/chassis palettes so color-customizable crowd animals look fresh & distinct from players!
    private static final int[] DUCK_ALT_SKINS  = {14, 16, 10, 13, 7, 18}; // Mint-Teal, Snowy White, Sky Blue, Lavender, Lime Mallard, Ice Blue
    private static final int[] BUNNY_ALT_SKINS = {16, 13, 10, 12, 14, 18}; // Snowy White, Lavender, Sky Blue, Caramel, Mint, Ice
    private static final int[] FOX_ALT_SKINS   = {18, 13, 9, 14, 10, 16}; // Arctic Ice, Lavender Kitsune, Silver Midnight, Mint, Sky, White
    private static final int[] CLUB_SHADES_HG  = {2, 3, 4, 12, 13}; // Bare, DJ Headphones, Neon Shades, Arcade Visor, Star Shades

    static {
        initArchetypesAndCrowd();
    }

    private static CharacterModel makeRandomHuman(Random rng, boolean isFemale, java.util.Set<String> usedLookKeys,
                                                  CharacterModel p1, CharacterModel p2, int idx) {
        CharacterModel m = new CharacterModel();
        m.name = "Clubber " + idx;
        m.base = isFemale ? CharacterModel.BASE_FEMALE : CharacterModel.BASE_MALE;
        for (int tries = 0; tries < 24; tries++) {
            m.skinIdx = HUMAN_SKINS[rng.nextInt(HUMAN_SKINS.length)];
            m.hairIdx = isFemale ? FEMALE_HAIRS[rng.nextInt(FEMALE_HAIRS.length)] : MALE_HAIRS[rng.nextInt(MALE_HAIRS.length)];
            m.hairColorIdx = rng.nextInt(CharacterModel.ACCENT_COLORS.length);
            m.headgearIdx = HUMAN_HEADGEAR[rng.nextInt(HUMAN_HEADGEAR.length)];
            m.outfitIdx = isFemale ? FEMALE_OUTFITS[rng.nextInt(FEMALE_OUTFITS.length)] : MALE_OUTFITS[rng.nextInt(MALE_OUTFITS.length)];
            m.outfitColorIdx = rng.nextInt(CharacterModel.OUTFIT_COLORS.length);
            m.bottomsIdx = isFemale ? FEMALE_BOTTOMS[rng.nextInt(FEMALE_BOTTOMS.length)] : MALE_BOTTOMS[rng.nextInt(MALE_BOTTOMS.length)];
            m.shoesIdx = isFemale ? FEMALE_SHOES[rng.nextInt(FEMALE_SHOES.length)] : MALE_SHOES[rng.nextInt(MALE_SHOES.length)];
            m.backIdx = HUMAN_BACK[rng.nextInt(HUMAN_BACK.length)];
            m.faceIdx = rng.nextInt(11);
            String key = m.hairIdx + "_" + m.outfitIdx;
            if (usedLookKeys.contains(key)) continue;
            if (looksTooSimilarToPlayer(m, p1) || looksTooSimilarToPlayer(m, p2)) continue;
            usedLookKeys.add(key);
            break;
        }
        return m;
    }

    private static CharacterModel makeCohesiveNonHumanVariant(Random rng, int presetIdx, boolean forceDistinctFromPlayer,
                                                              CharacterModel p1, CharacterModel p2) {
        CharacterModel m = CharacterModel.createPreset(presetIdx);
        m.backIdx = 1; // Keep crowd silhouettes clean!
        // Apply stylish randomized color variants for customizable non-human bases (keeping species 100% cohesive — zero human parts!)
        if (m.base == CharacterModel.BASE_DUCK) {
            boolean playerIsDuck = isSameSpecies(m, p1) || isSameSpecies(m, p2);
            if (playerIsDuck || forceDistinctFromPlayer || rng.nextFloat() < 0.72f) {
                m.skinIdx = DUCK_ALT_SKINS[rng.nextInt(DUCK_ALT_SKINS.length)];
                m.outfitColorIdx = 1 + rng.nextInt(CharacterModel.OUTFIT_COLORS.length - 1);
                m.hairColorIdx = rng.nextInt(CharacterModel.ACCENT_COLORS.length);
                // Distinct club eyewear/headgear (never identical halo if player is Disco Duck!)
                m.headgearIdx = (playerIsDuck || rng.nextBoolean()) ? CLUB_SHADES_HG[1 + rng.nextInt(CLUB_SHADES_HG.length - 1)] : 2;
            }
        } else if (m.base == CharacterModel.BASE_BUNNY) {
            boolean playerIsBunny = isSameSpecies(m, p1) || isSameSpecies(m, p2);
            if (playerIsBunny || forceDistinctFromPlayer || rng.nextFloat() < 0.72f) {
                m.skinIdx = BUNNY_ALT_SKINS[rng.nextInt(BUNNY_ALT_SKINS.length)];
                m.outfitColorIdx = 2 + rng.nextInt(CharacterModel.OUTFIT_COLORS.length - 2);
                m.hairColorIdx = rng.nextInt(CharacterModel.ACCENT_COLORS.length);
                m.headgearIdx = (playerIsBunny || rng.nextBoolean()) ? CLUB_SHADES_HG[rng.nextInt(CLUB_SHADES_HG.length)] : 2;
            }
        } else if (m.base == CharacterModel.BASE_FOX && m.outfitIdx != 37 && m.outfitIdx != 24) {
            boolean playerIsFox = isSameSpecies(m, p1) || isSameSpecies(m, p2);
            if (playerIsFox || forceDistinctFromPlayer || rng.nextFloat() < 0.72f) {
                m.skinIdx = FOX_ALT_SKINS[rng.nextInt(FOX_ALT_SKINS.length)];
                m.outfitColorIdx = (rng.nextInt(CharacterModel.OUTFIT_COLORS.length - 1) + 1) % CharacterModel.OUTFIT_COLORS.length;
                m.hairColorIdx = rng.nextInt(CharacterModel.ACCENT_COLORS.length);
                m.headgearIdx = (playerIsFox) ? 4 : 3; // Neon Shades vs DJ Headphones
            }
        } else if (m.base == CharacterModel.BASE_BOT) {
            boolean playerIsBot = isSameSpecies(m, p1) || isSameSpecies(m, p2);
            int[] botAccents = {1, 2, 5, 7, 10, 13};
            int[] botOutfits = {1, 3, 4, 6, 8, 9};
            m.hairColorIdx = botAccents[rng.nextInt(botAccents.length)];
            m.outfitColorIdx = botOutfits[rng.nextInt(botOutfits.length)];
            if (playerIsBot) {
                // Ensure CRT screen color & armor color differ clearly from player Bot!
                if (p1 != null && p1.base == CharacterModel.BASE_BOT && m.outfitColorIdx == p1.outfitColorIdx) {
                    m.outfitColorIdx = (m.outfitColorIdx + 3) % CharacterModel.OUTFIT_COLORS.length;
                }
                if (p2 != null && p2.base == CharacterModel.BASE_BOT && m.outfitColorIdx == p2.outfitColorIdx) {
                    m.outfitColorIdx = (m.outfitColorIdx + 5) % CharacterModel.OUTFIT_COLORS.length;
                }
            }
        }
        return m;
    }

    private static boolean isSameSpecies(CharacterModel crowdM, CharacterModel playerM) {
        if (crowdM == null || playerM == null) return false;
        int cp = crowdM.resolvePresetIndex();
        int pp = playerM.resolvePresetIndex();
        if (cp >= 0 && cp == pp) return true;
        if (crowdM.base == CharacterModel.BASE_DUCK && playerM.base == CharacterModel.BASE_DUCK) return true;
        if (crowdM.base == CharacterModel.BASE_BUNNY && playerM.base == CharacterModel.BASE_BUNNY) return true;
        if (crowdM.base == CharacterModel.BASE_BOT && playerM.base == CharacterModel.BASE_BOT) return true;
        if (crowdM.base == CharacterModel.BASE_FOX && playerM.base == CharacterModel.BASE_FOX
                && crowdM.outfitIdx != 37 && playerM.outfitIdx != 37
                && crowdM.outfitIdx != 24 && playerM.outfitIdx != 24) return true;
        return false;
    }

    private static boolean isColorCustomizableNonHuman(int presetIdx) {
        return presetIdx == 5 || presetIdx == 6 || presetIdx == 4 || presetIdx == 7;
    }

    private static boolean looksTooSimilarToPlayer(CharacterModel crowdM, CharacterModel playerM) {
        if (crowdM == null || playerM == null) return false;
        if (crowdM.base == playerM.base && crowdM.outfitIdx == playerM.outfitIdx) return true;
        if (crowdM.base == playerM.base && crowdM.hairIdx == playerM.hairIdx && crowdM.hairColorIdx == playerM.hairColorIdx) return true;
        return false;
    }

    private static String playerFingerprint(CharacterModel m) {
        if (m == null) return "none";
        return m.base + ":" + m.resolvePresetIndex() + ":" + m.skinIdx + ":" + m.hairIdx + ":" + m.hairColorIdx
                + ":" + m.outfitIdx + ":" + m.outfitColorIdx + ":" + m.headgearIdx;
    }

    /**
     * Ensures the 18 unique club crowd dancers (and Club DJ) are freshly randomized without human/animal
     * mixing AND visually distinct from both active players (P1 & P2)! Only rebuilds when players change.
     */
    public static void syncWithPlayers(CharacterModel p1, CharacterModel p2) {
        String sig = playerFingerprint(p1) + "|" + playerFingerprint(p2);
        if (sig.equals(lastPlayerSig)) return;
        lastPlayerSig = sig;
        rebuildCrowdRoster(CROWD_RNG, p1, p2);
        atlasesReady = false;
    }

    private static void rebuildCrowdRoster(Random rng, CharacterModel p1, CharacterModel p2) {
        int p1Preset = (p1 != null) ? p1.resolvePresetIndex() : -1;
        int p2Preset = (p2 != null) ? p2.resolvePresetIndex() : -1;

        // Archetype 0 (ToonEngine3D Slot 2): Real Modeled DJ Fox in the DJ Booth (pure cohesive Fox — distinct palette if a player is DJ Fox!)
        CharacterModel dj = CharacterModel.createPreset(CharacterModel.PRESET_FOX);
        dj.name = "Club DJ";
        dj.backIdx = 1;
        if ((p1 != null && isSameSpecies(dj, p1)) || (p2 != null && isSameSpecies(dj, p2))) {
            dj.skinIdx = 18; // Cool Arctic Ice DJ Fox when player is Sunset-Orange DJ Fox!
            dj.outfitColorIdx = 6; // Cyber Cyan jacket
        }
        ARCHETYPES[0] = dj;

        // Shuffle non-human species pool WITHOUT replacement so zero non-human species repeat in the crowd!
        // Fixed-appearance non-human creatures (Corgi, Timothy, Gingy, Snowman, Werewolf, Alien, etc.) that match
        // an active player are excluded so the player never has a twin standing in the crowd; customizable species
        // (Duck, Bunny, Fox, Bot) can appear with guaranteed visually distinct feather/fur/vest/eyewear variants!
        int[] pool = NONHUMAN_PRESETS.clone();
        for (int i = pool.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = pool[i]; pool[i] = pool[j]; pool[j] = tmp;
        }
        int[] chosenNonHumans = new int[6];
        int nhCount = 0;
        for (int pid : pool) {
            if (nhCount >= chosenNonHumans.length) break;
            boolean matchesPlayer = (pid == p1Preset || pid == p2Preset);
            if (matchesPlayer && !isColorCustomizableNonHuman(pid)) continue;
            // Avoid a second Fox if we already have DJ Fox right behind the booth and player is Fox
            if (pid == 4 && matchesPlayer) continue;
            chosenNonHumans[nhCount++] = pid;
        }

        // Pick 6 well-spaced crowd positions for our 6 unique non-human regulars (spread left, mid, right!)
        boolean[] isNonHumanSlot = new boolean[ARCHETYPE_COUNT];
        int[] nhSlots = {2, 5, 8, 11, 14, 17};
        for (int k = 0; k < nhCount; k++) {
            isNonHumanSlot[nhSlots[k]] = true;
        }

        java.util.HashSet<String> usedHumanLooks = new java.util.HashSet<>();
        int nhCursor = 0;
        int humanCounter = 0;
        for (int a = 1; a < ARCHETYPE_COUNT; a++) {
            if (isNonHumanSlot[a] && nhCursor < nhCount) {
                int pid = chosenNonHumans[nhCursor++];
                boolean matchesPlayer = (pid == p1Preset || pid == p2Preset);
                ARCHETYPES[a] = makeCohesiveNonHumanVariant(rng, pid, matchesPlayer, p1, p2);
            } else {
                boolean isFemale = ((humanCounter++ % 2) == 0);
                ARCHETYPES[a] = makeRandomHuman(rng, isFemale, usedHumanLooks, p1, p2, a);
            }
        }
    }

    private static void initArchetypesAndCrowd() {
        Random rng = CROWD_RNG;
        rebuildCrowdRoster(rng, null, null);

        for (int i = 0; i < ARCHETYPE_COUNT; i++) {
            // Crisp 256x256 StylizedFaceAtlas per club character (18 unique crowd textures + 1 DJ!)
            ATLASES[i] = new StylizedFaceAtlas(256);
        }

        // Place 18 COMPLETELY UNIQUE modeled club-goers densely framing the dance floor (ZERO duplicate clones!):
        float[][] coords = {
                // Row 1 (dense front-back arc, parted cleanly at center |x| >= 0.90 so DJ Booth & Projector shine!)
                {-2.55f, -1.62f}, {-1.80f, -1.78f}, {-1.02f, -1.86f},
                { 1.02f, -1.86f}, { 1.80f, -1.78f}, { 2.55f, -1.62f},
                // Row 2 (dense mid-back crowd behind Row 1, staggered in gaps!)
                {-2.82f, -2.36f}, {-2.15f, -2.42f}, {-1.38f, -2.52f}, {-0.52f, -2.58f},
                { 0.52f, -2.58f}, { 1.38f, -2.52f}, { 2.15f, -2.42f}, { 2.82f, -2.36f},
                // Stage Left & Right Flanks (frames dynamic camera orbit & fly-by angles cleanly!)
                {-2.32f, -0.82f}, {-2.68f, -0.05f},
                { 2.32f, -0.82f}, { 2.68f, -0.05f}
        };

        for (int i = 0; i < CROWD_COUNT; i++) {
            CrowdDancer cd = new CrowdDancer();
            // 1:1 unique slot per dancer (1..18) — zero repeated copies anywhere in the crowd!
            cd.archetypeIdx = 1 + i;
            cd.x = coords[i][0] + (rng.nextFloat() - 0.5f) * 0.14f;
            cd.z = coords[i][1] + (rng.nextFloat() - 0.5f) * 0.14f;
            // Face naturally toward the hero dance floor center with slight individual variation
            cd.facingYaw = (float) Math.atan2(-cd.x, -cd.z + 0.55f) + (rng.nextFloat() - 0.5f) * 0.34f;
            cd.scale = 0.86f + rng.nextFloat() * 0.16f;
            cd.phaseOff = rng.nextFloat() * 32.0f; // Wide beat-phase spread so every dancer is in a different phrase/move!
            cd.tempoMult = (rng.nextFloat() < 0.25f) ? 0.5f : 1.0f;
            cd.hasGlowstick = (rng.nextFloat() < 0.38f);
            int gc = rng.nextInt(3);
            cd.glowR = gc == 0 ? 0.08f : 1.00f;
            cd.glowG = gc == 0 ? 0.96f : (gc == 1 ? 0.24f : 0.88f);
            cd.glowB = gc == 0 ? 1.00f : (gc == 1 ? 0.72f : 0.25f);
            cd.danceState.yawRad = cd.facingYaw;
            cd.danceState.combo = 12 + rng.nextInt(32);
            // Warm-step each sequencer with a unique seed offset so everyone starts on a DIFFERENT dance move!
            cd.danceState.beatPhase = cd.phaseOff;
            cd.danceState.lastDt = 0.016f;
            CROWD[i] = cd;
        }
        DJ_DANCE.yawRad = 0f;
        DJ_DANCE.combo = 45;
    }

    public static void ensureAtlasesBuilt(ToonEngine3D eng) {
        if (!atlasesReady) {
            for (int i = 0; i < ARCHETYPE_COUNT; i++) {
                ATLAS_BITMAPS[i] = ATLASES[i].getBitmap(ARCHETYPES[i]);
                ATLAS_VERSIONS[i] = ATLASES[i].getVersion();
            }
            atlasesReady = true;
        }
        eng.setCrowdAtlases(ATLAS_BITMAPS, ATLAS_VERSIONS);
    }

    public static CharacterModel getInteractorModel(int crowdIdx) {
        int idx = ((crowdIdx % CROWD_COUNT) + CROWD_COUNT) % CROWD_COUNT;
        return ARCHETYPES[CROWD[idx].archetypeIdx];
    }

    public static int getInteractorSlot(int crowdIdx) {
        int idx = ((crowdIdx % CROWD_COUNT) + CROWD_COUNT) % CROWD_COUNT;
        return ToonEngine3D.HERO_SLOTS + CROWD[idx].archetypeIdx;
    }

    public static float getInteractorHomeX(int crowdIdx) {
        int idx = ((crowdIdx % CROWD_COUNT) + CROWD_COUNT) % CROWD_COUNT;
        return CROWD[idx].x;
    }

    public static float getInteractorHomeZ(int crowdIdx) {
        int idx = ((crowdIdx % CROWD_COUNT) + CROWD_COUNT) % CROWD_COUNT;
        return CROWD[idx].z;
    }

    public static float getInteractorScale(int crowdIdx) {
        int idx = ((crowdIdx % CROWD_COUNT) + CROWD_COUNT) % CROWD_COUNT;
        return CROWD[idx].scale;
    }

    /** Emits the ENTIRE 3D Nightclub: Floor, DJ Booth + Modeled DJ, Speakers, Neon Bar, 3D Projector Wall & 18 Modeled Club-Goers! */
    public static void emitFullNightclub(ToonEngine3D eng, float timeSec, float beatPhase,
                                         boolean includeCrowdAndBar, boolean showProjectorWall) {
        ensureAtlasesBuilt(eng);
        float dt = (lastUpdateSec < 0f) ? 0.016f : Math.max(0.005f, Math.min(0.05f, timeSec - lastUpdateSec));
        lastUpdateSec = timeSec;
        float pulse = (float) Math.pow(1.0 - (beatPhase - Math.floor(beatPhase)), 2.2);

        // 1. Expansive Dark Reflective Nightclub Floor + Back/Side Club Walls + Laser Beams
        emitClubRoom(eng, timeSec, pulse);

        // 2. Elevated 3D Club Projector Wall + Volumetric Light Cone Beams!
        if (showProjectorWall) {
            emitProjectorWallAndBeams(eng, timeSec, beatPhase, pulse);
        }

        // 3. Raised LED DJ Booth + Spinning Turntables + REAL Modeled Club DJ!
        emitDjBoothAndLiveDj(eng, timeSec, beatPhase, dt, pulse);

        // 4. Towering Bass-Thumping Club Speaker Stacks flanking the DJ!
        emitSpeakerStack(eng, -2.28f, -3.30f, pulse);
        emitSpeakerStack(eng,  2.28f, -3.30f, pulse);

        if (includeCrowdAndBar) {
            // 5. Stylish Backlit Neon Club Bar (Stage Right) + VIP Lounge Pillar (Stage Left)
            emitNeonClubBar(eng, timeSec, pulse);
            emitVipLeftLounge(eng, pulse);

            // 6. 18 REAL Randomly Generated Modeled Club-Goers Dancing Independently!
            emitLivingModeledCrowd(eng, beatPhase, dt);

            // 7. Light Rolling Dry-Ice Floor Fog Layer (soft feathered depth-tested mist hugging ankles & stage floor!)
            emitFloorFog(eng, timeSec, pulse);
        }
    }

    /** Emits a clearly visible, billowing low-lying nightclub dry-ice fog layer rolling across the floor around the dancers' boots & shins! */
    private static void emitFloorFog(ToonEngine3D eng, float timeSec, float pulse) {
        final int segs = 10;

        // 1. Ground-hugging rolling dry-ice mist blanket (30 overlapping feathered wisps across floor y = 0.04..0.20m)
        final int floorWisps = 30;
        for (int i = 0; i < floorWisps; i++) {
            int layer = i % 3;
            float seedA = i * 2.39996f;
            float baseX = ((i * 1.43f) % 7.2f) - 3.6f;
            float baseZ = -2.75f + ((i * 0.77f) % 4.35f);
            float driftSpeed = 0.34f + layer * 0.14f;
            float driftX = baseX + ((timeSec * driftSpeed + i * 0.55f) % 7.6f) - 3.8f;
            if (driftX > 3.8f) driftX -= 7.6f;
            if (driftX < -3.8f) driftX += 7.6f;
            float edgeFade = Math.max(0f, 1f - Math.max(0f, (Math.abs(driftX) - 2.8f) / 1.0f));
            if (edgeFade < 0.02f) continue;

            float swirlZ = baseZ + (float) Math.sin(timeSec * 0.48f + seedA) * 0.30f;
            float y = (0.042f + layer * 0.068f) + (float) Math.sin(timeSec * 0.75f + seedA * 1.7f) * 0.024f;
            float rx = (0.78f + (i % 4) * 0.18f) * (1.0f + layer * 0.10f);
            float rz = (0.62f + ((i + 2) % 4) * 0.14f) * (1.0f + layer * 0.08f);

            // Crisp misty dry-ice white with subtle nightclub cyan & lavender bounce light!
            int tint = i % 3;
            float cr = (tint == 0) ? 0.82f : ((tint == 1) ? 0.74f : 0.88f);
            float cg = (tint == 0) ? 0.91f : ((tint == 1) ? 0.94f : 0.84f);
            float cb = (tint == 0) ? 1.00f : ((tint == 1) ? 1.00f : 1.00f);

            float baseA = (layer == 0 ? 0.30f : (layer == 1 ? 0.24f : 0.18f)) + 0.04f * pulse;
            float centerA = baseA * edgeFade;

            for (int s = 0; s < segs; s++) {
                float a0 = (float) (s * Math.PI * 2.0 / segs) + timeSec * 0.12f * (layer == 1 ? -1f : 1f);
                float a1 = (float) ((s + 1) * Math.PI * 2.0 / segs) + timeSec * 0.12f * (layer == 1 ? -1f : 1f);
                float m0 = 1.0f + 0.22f * (float) Math.sin(a0 * 3f + seedA);
                float m1 = 1.0f + 0.22f * (float) Math.sin(a1 * 3f + seedA);
                float x1 = driftX + (float) Math.cos(a0) * rx * m0;
                float z1 = swirlZ + (float) Math.sin(a0) * rz * m0;
                float x2 = driftX + (float) Math.cos(a1) * rx * m1;
                float z2 = swirlZ + (float) Math.sin(a1) * rz * m1;
                eng.addAuraTriGrad(
                        driftX, y + 0.025f, swirlZ, cr, cg, cb, centerA,
                        x1,     y,          z1,     cr, cg, cb, 0.0f,
                        x2,     y,          z2,     cr, cg, cb, 0.0f);
            }
        }

        // 2. Billowing 3D Ankle/Shin-Height Dry-Ice Cloud Puffs (tilted upward ~52 deg so rolling fog banks read vividly from the front camera!)
        final int puffCount = 24;
        for (int i = 0; i < puffCount; i++) {
            float seedA = i * 1.913f + 0.7f;
            int row = i % 3; // 0 = front apron around heroes, 1 = mid stage, 2 = crowd floor
            float baseX = ((i * 1.61f) % 6.8f) - 3.4f;
            float baseZ = (row == 0) ? (0.45f + (i % 4) * 0.22f)
                    : ((row == 1) ? (-0.75f + (i % 4) * 0.24f) : (-2.05f + (i % 4) * 0.24f));
            float driftSpeed = (row == 1 ? -0.36f : 0.42f);
            float cx = baseX + ((timeSec * driftSpeed + i * 0.85f) % 7.2f);
            while (cx > 3.6f) cx -= 7.2f;
            while (cx < -3.6f) cx += 7.2f;
            float edgeFade = Math.max(0f, 1f - Math.max(0f, (Math.abs(cx) - 2.6f) / 1.0f));
            if (edgeFade < 0.02f) continue;

            float cz = baseZ + (float) Math.sin(timeSec * 0.55f + seedA) * 0.22f;
            float cy = 0.14f + (i % 3) * 0.055f + (float) Math.sin(timeSec * 0.85f + seedA) * 0.035f;
            float rx = 0.56f + (i % 4) * 0.14f;
            float ry = 0.20f + (i % 3) * 0.055f; // Billows gently from floor up to ~0.38m shin height!

            int tint = (i + 1) % 3;
            float cr = (tint == 0) ? 0.86f : ((tint == 1) ? 0.76f : 0.90f);
            float cg = (tint == 0) ? 0.93f : ((tint == 1) ? 0.95f : 0.86f);
            float cb = 1.00f;
            float centerA = (0.24f + (row == 0 ? 0.06f : 0.02f) + 0.04f * pulse) * edgeFade;

            for (int s = 0; s < segs; s++) {
                float a0 = (float) (s * Math.PI * 2.0 / segs) + timeSec * 0.16f;
                float a1 = (float) ((s + 1) * Math.PI * 2.0 / segs) + timeSec * 0.16f;
                float m0 = 1.0f + 0.24f * (float) Math.sin(a0 * 3f + seedA);
                float m1 = 1.0f + 0.24f * (float) Math.sin(a1 * 3f + seedA);
                float ox0 = (float) Math.cos(a0) * rx * m0;
                float oy0 = (float) Math.sin(a0) * ry * m0;
                float ox1 = (float) Math.cos(a1) * rx * m1;
                float oy1 = (float) Math.sin(a1) * ry * m1;
                // Tilt cloud puff ~55 deg so it billows upward AND wraps across floor depth seamlessly!
                float py0 = Math.max(0.015f, cy + oy0 * 0.80f);
                float pz0 = cz - oy0 * 0.55f;
                float py1 = Math.max(0.015f, cy + oy1 * 0.80f);
                float pz1 = cz - oy1 * 0.55f;
                eng.addAuraTriGrad(
                        cx,       cy + 0.02f, cz + 0.02f, cr, cg, cb, centerA,
                        cx + ox0, py0,        pz0,        cr, cg, cb, 0.0f,
                        cx + ox1, py1,        pz1,        cr, cg, cb, 0.0f);
            }
        }
    }

    // ---- 1. NIGHTCLUB ROOM & WALLS ----

    private static void emitClubRoom(ToonEngine3D eng, float timeSec, float pulse) {
        // Expansive dark obsidian club floor extending under crowd, DJ booth & bar
        eng.addFxQuad(-6.5f, -0.008f, -5.2f, -6.5f, -0.008f, 4.2f,
                6.5f, -0.008f, 4.2f, 6.5f, -0.008f, -5.2f,
                0.04f, 0.03f, 0.09f, 0.96f);

        // Back club wall & left/right neon trim columns
        eng.addSceneQuadFlat(-6.5f, 4.8f, -4.65f, -6.5f, 0f, -4.65f, 6.5f, 0f, -4.65f, 6.5f, 4.8f, -4.65f,
                0.08f, 0.05f, 0.16f, 1.0f);

        // Glowing vertical neon light columns lining the back wall!
        float[] cols = {-4.8f, -3.35f, 3.35f, 4.8f};
        for (int i = 0; i < cols.length; i++) {
            float x = cols[i];
            boolean cy = (i % 2 == 0);
            float r = cy ? 0.08f : 1.00f;
            float g = cy ? (0.75f + 0.25f * pulse) : 0.20f;
            float b = cy ? 1.00f : (0.62f + 0.30f * pulse);
            eng.addSceneQuadFlat(x - 0.045f, 4.5f, -4.58f, x - 0.045f, 0f, -4.58f,
                    x + 0.045f, 0f, -4.58f, x + 0.045f, 4.5f, -4.58f, r, g, b, 0.92f);
        }

        // Overhead steel light truss beam spanning across the club!
        addBox(eng, 0f, 4.18f, -3.85f, 4.8f, 0.10f, 0.12f, 0.16f, 0.18f, 0.26f, 1.0f);

        // Sweeping volumetric 3D club laser cones from ceiling truss!
        for (int i = 0; i < 4; i++) {
            float lx = -3.0f + i * 2.0f;
            float sweep = (float) Math.sin(timeSec * (0.75f + i * 0.18f) + i * 1.4f) * 1.35f;
            boolean cyan = (i % 2 == 0);
            float r = cyan ? 0.06f : 1.00f;
            float g = cyan ? 0.92f : 0.22f;
            float b = cyan ? 1.00f : 0.68f;
            float a = 0.08f + 0.07f * pulse;
            eng.addAuraTri(lx, 4.10f, -3.80f,
                    lx + sweep - 0.55f, 0.05f, -1.60f,
                    lx + sweep + 0.55f, 0.05f, -1.60f, r, g, b, a);
        }
    }

    // ---- 2. TRUE 3D CLUB PROJECTOR WALL & VOLUMETRIC PROJECTION CONE ----

    private static void emitProjectorWallAndBeams(ToonEngine3D eng, float timeSec, float beatPhase, float pulse) {
        // Large sleek 16:9 cinema projector screen framed cleanly above the DJ booth inside the camera view!
        float left = -2.35f, right = 2.35f;
        float bot = 2.18f, top = 3.88f;
        float z = -4.42f;

        // Matte obsidian recessed projector frame & subtle ambient neon halo
        addBox(eng, 0f, (bot + top) * 0.5f, z - 0.06f, 2.52f, (top - bot) * 0.5f + 0.06f, 0.05f, 0.06f, 0.05f, 0.12f, 1.0f);
        // Subtle glowing cyan/magenta projector frame strips
        eng.addSceneQuadFlat(left - 0.08f, top + 0.04f, z + 0.01f, left - 0.08f, top, z + 0.01f,
                right + 0.08f, top, z + 0.01f, right + 0.08f, top + 0.04f, z + 0.01f, 0.08f, 0.92f, 1.00f, 0.92f);
        eng.addSceneQuadFlat(left - 0.08f, bot, z + 0.01f, left - 0.08f, bot - 0.04f, z + 0.01f,
                right + 0.08f, bot - 0.04f, z + 0.01f, right + 0.08f, bot, z + 0.01f, 1.00f, 0.24f, 0.68f, 0.92f);

        if (eng.isVideoActive()) {
            // TRUE 3D PROJECTED HARDWARE-DECODED MUSIC VIDEO (ZERO YouTube UI chrome!)
            eng.setVideoProjectorQuad(left, top, z + 0.02f, left, bot, z + 0.02f,
                    right, bot, z + 0.02f, right, top, z + 0.02f);
        } else {
            // Animated Procedural Club VJ Projection (for offline tracks or audio-only streams!)
            eng.addSceneQuadFlat(left, top, z + 0.01f, left, bot, z + 0.01f,
                    right, bot, z + 0.01f, right, top, z + 0.01f, 0.09f, 0.04f, 0.20f, 0.92f);
            int bars = 14;
            float bw = (right - left - 0.24f) / bars;
            for (int i = 0; i < bars; i++) {
                float wv = 0.22f + 0.78f * (float) Math.abs(Math.sin(timeSec * 5.2f + i * 0.65f)) * (0.55f + 0.45f * pulse);
                float bx0 = left + 0.12f + i * bw + 0.03f;
                float bx1 = bx0 + bw - 0.06f;
                float bh = (top - bot - 0.24f) * wv;
                boolean cy = (i % 2 == 0);
                eng.addAuraQuad(bx0, bot + 0.10f + bh, z + 0.04f, bx0, bot + 0.10f, z + 0.04f,
                        bx1, bot + 0.10f, z + 0.04f, bx1, bot + 0.10f + bh, z + 0.04f,
                        cy ? 0.06f : 1.00f, cy ? 0.92f : 0.24f, cy ? 1.00f : 0.68f, 0.55f + 0.25f * pulse);
            }
            float cyM = (bot + top) * 0.5f;
            for (int r = 0; r < 3; r++) {
                float ph = ((beatPhase * 0.25f + r * 0.333f) % 1f);
                float rad = 0.25f + ph * 1.45f;
                float a = (1f - ph) * 0.45f;
                int segs = 16;
                for (int s = 0; s < segs; s++) {
                    float a0 = (float) (s * Math.PI * 2.0 / segs);
                    float a1 = (float) ((s + 1) * Math.PI * 2.0 / segs);
                    float x0 = (float) Math.cos(a0) * rad * 1.4f, y0 = cyM + (float) Math.sin(a0) * rad * 0.6f;
                    float x1 = (float) Math.cos(a1) * rad * 1.4f, y1 = cyM + (float) Math.sin(a1) * rad * 0.6f;
                    eng.addAuraQuad(x0, y0, z + 0.05f, x0, y0 - 0.04f, z + 0.05f,
                            x1, y1 - 0.04f, z + 0.05f, x1, y1, z + 0.05f, 0.08f, 0.95f, 1.00f, a);
                }
            }
        }

        // Authentic Overhead Projector Light-Beam Cones cutting through club haze to the wall!
        float lensX = 0f, lensY = 4.05f, lensZ = -0.55f;
        float beamA = 0.050f + 0.036f * pulse;
        eng.addAuraTri(lensX, lensY, lensZ, left, top, z + 0.02f, left, bot, z + 0.02f, 0.55f, 0.85f, 1.00f, beamA);
        eng.addAuraTri(lensX, lensY, lensZ, right, bot, z + 0.02f, right, top, z + 0.02f, 1.00f, 0.55f, 0.90f, beamA);
        eng.addAuraTri(lensX, lensY, lensZ, left, top, z + 0.02f, right, top, z + 0.02f, 0.78f, 0.75f, 1.00f, beamA * 0.85f);
    }

    // ---- 3. ELEVATED DJ BALCONY BOOTH + SPINNING TURNTABLES + REAL MODELED CLUB DJ ----

    private static void emitDjBoothAndLiveDj(ToonEngine3D eng, float timeSec, float beatPhase, float dt, float pulse) {
        float z = -3.35f;
        float lift = 0.62f; // Elevated DJ balcony so DJ & turntables tower cleanly above the crowd!
        // Elevated stage riser platform with glowing neon front trim
        addBox(eng, 0f, lift * 0.5f, z - 0.14f, 1.65f, lift * 0.5f, 0.82f, 0.10f, 0.08f, 0.20f, 1.0f);
        addBox(eng, 0f, lift, z + 0.68f, 1.65f, 0.03f, 0.03f, 1.00f, 0.24f, 0.68f, 0.92f);
        // Main DJ console desk
        addBox(eng, 0f, lift + 0.52f, z, 1.28f, 0.42f, 0.42f, 0.13f, 0.11f, 0.24f, 1.0f);
        // Glowing neon top countertop trim
        addBox(eng, 0f, lift + 0.96f, z, 1.34f, 0.032f, 0.46f, 0.08f, 0.94f, 1.00f, 0.92f);

        // Front LED Equalizer Screen built right into the DJ desk!
        for (int b = 0; b < 10; b++) {
            float bx = -1.02f + b * 0.225f;
            float lv = 0.25f + 0.75f * (float) Math.abs(Math.sin(beatPhase * 2.2f + b * 0.9f)) * (0.55f + 0.45f * pulse);
            float bh = 0.56f * lv;
            boolean hot = (b % 2 == 0);
            eng.addSceneQuadFlat(bx - 0.07f, lift + 0.18f + bh, z + 0.44f, bx - 0.07f, lift + 0.18f, z + 0.44f,
                    bx + 0.07f, lift + 0.18f, z + 0.44f, bx + 0.07f, lift + 0.18f + bh, z + 0.44f,
                    hot ? 1.00f : 0.08f, hot ? 0.24f : 0.94f, hot ? 0.68f : 1.00f, 0.92f);
        }

        // 2 Spinning Vinyl Turntable Decks + Glowing Strobe Platters!
        for (int side = -1; side <= 1; side += 2) {
            float tx = side * 0.58f;
            addBox(eng, tx, lift + 1.01f, z + 0.02f, 0.26f, 0.035f, 0.22f, 0.18f, 0.18f, 0.28f, 1.0f);
            float spinAng = timeSec * (side < 0 ? 5.0f : -4.2f);
            emitDisc(eng, tx, lift + 1.055f, z + 0.02f, 0.17f, 12, 0.06f, 0.06f, 0.10f, 1.0f);
            float mx = tx + (float) Math.cos(spinAng) * 0.11f;
            float mz = z + 0.02f + (float) Math.sin(spinAng) * 0.11f;
            emitDisc(eng, mx, lift + 1.062f, mz, 0.032f, 6, 0.08f, 0.95f, 1.00f, 0.92f);
        }
        // Center glowing DJ mixer & tilted club laptop!
        addBox(eng, 0f, lift + 1.02f, z + 0.04f, 0.22f, 0.04f, 0.20f, 0.10f, 0.10f, 0.18f, 1.0f);
        eng.addSceneQuadFlat(-0.18f, lift + 1.32f, z - 0.16f, -0.18f, lift + 1.04f, z - 0.08f,
                0.18f, lift + 1.04f, z - 0.08f, 0.18f, lift + 1.32f, z - 0.16f, 0.16f, 0.85f, 1.00f, 0.92f);

        // REAL MODELED 3D CLUB DJ standing behind the spinning decks (Archetype 0 -> Slot 2)!
        DJ_DANCE.beatPhase = beatPhase;
        DJ_DANCE.lastDt = dt;
        DJ_DANCE.yawRad = (float) Math.sin(beatPhase * 0.4f) * 0.18f;
        StylizedDancerBuilder.emitCrowdCharacter(
                eng, ToonEngine3D.HERO_SLOTS, ARCHETYPES[0], DJ_DANCE,
                0f, lift, z - 0.56f, 0.94f, false, 0f, 0f, 0f);
    }

    // ---- 4. BASS-THUMPING SPEAKER STACKS ----

    private static void emitSpeakerStack(ToonEngine3D eng, float cx, float cz, float pulse) {
        addBox(eng, cx, 0.62f, cz, 0.46f, 0.62f, 0.42f, 0.11f, 0.11f, 0.18f, 1.0f);
        addBox(eng, cx, 1.72f, cz, 0.40f, 0.46f, 0.36f, 0.13f, 0.13f, 0.22f, 1.0f);
        float rC = (cx < 0) ? 0.08f : 1.00f;
        float gC = (cx < 0) ? 0.94f : 0.24f;
        float bC = (cx < 0) ? 1.00f : 0.68f;
        addBox(eng, cx - 0.47f, 1.10f, cz + 0.40f, 0.022f, 1.06f, 0.022f, rC, gC, bC, 0.92f);
        addBox(eng, cx + 0.47f, 1.10f, cz + 0.40f, 0.022f, 1.06f, 0.022f, rC, gC, bC, 0.92f);

        float thump = pulse * 0.075f;
        emitFrontCircle(eng, cx, 0.62f, cz + 0.44f + thump, 0.30f + pulse * 0.03f, 12, 0.20f, 0.22f, 0.34f, 1.0f);
        emitFrontCircle(eng, cx, 0.62f, cz + 0.46f + thump, 0.12f, 10, rC, gC, bC, 0.92f);
        emitFrontCircle(eng, cx, 1.72f, cz + 0.38f + thump * 0.8f, 0.24f + pulse * 0.025f, 12, 0.22f, 0.24f, 0.36f, 1.0f);
        emitFrontCircle(eng, cx, 1.72f, cz + 0.40f + thump * 0.8f, 0.09f, 10, 1.00f, 0.88f, 0.30f, 0.92f);
    }

    // ---- 5. STYLISH BACKLIT NEON CLUB BAR (STAGE RIGHT) & VIP LOUNGE (LEFT) ----

    private static void emitNeonClubBar(ToonEngine3D eng, float timeSec, float pulse) {
        float bx = 3.65f;
        addBox(eng, bx, 0.54f, -1.25f, 0.36f, 0.54f, 1.45f, 0.14f, 0.09f, 0.24f, 1.0f);
        addBox(eng, bx, 1.10f, -1.25f, 0.42f, 0.035f, 1.50f, 1.00f, 0.24f, 0.68f, 0.92f);
        addBox(eng, bx - 0.37f, 0.22f, -1.25f, 0.02f, 0.03f, 1.44f, 0.08f, 0.94f, 1.00f, 0.92f);

        addBox(eng, 4.38f, 1.65f, -1.25f, 0.18f, 1.35f, 1.35f, 0.10f, 0.07f, 0.20f, 1.0f);
        addBox(eng, 4.22f, 1.50f, -1.25f, 0.02f, 0.025f, 1.25f, 1.00f, 0.82f, 0.24f, 0.92f);
        addBox(eng, 4.22f, 2.05f, -1.25f, 0.02f, 0.025f, 1.25f, 0.08f, 0.94f, 1.00f, 0.92f);

        for (int i = 0; i < 8; i++) {
            float bz = -2.25f + i * 0.28f;
            float br = (i % 3 == 0) ? 0.08f : 1.00f;
            float bg = (i % 3 == 0) ? 0.94f : ((i % 3 == 1) ? 0.26f : 0.85f);
            float bb = (i % 3 == 0) ? 1.00f : ((i % 3 == 1) ? 0.68f : 0.24f);
            addBox(eng, 4.24f, 1.66f, bz, 0.045f, 0.13f, 0.045f, br, bg, bb, 0.92f);
            addBox(eng, 4.24f, 2.21f, bz + 0.08f, 0.045f, 0.13f, 0.045f, bb, br, bg, 0.92f);
        }

        for (int s = 0; s < 3; s++) {
            float sz = -2.05f + s * 0.82f;
            addBox(eng, bx - 0.68f, 0.36f, sz, 0.04f, 0.36f, 0.04f, 0.45f, 0.48f, 0.60f, 1.0f);
            addBox(eng, bx - 0.68f, 0.74f, sz, 0.18f, 0.05f, 0.18f, 0.88f, 0.18f, 0.54f, 1.0f);
        }
        for (int l = 0; l < 3; l++) {
            float lz = -2.05f + l * 0.82f;
            addBox(eng, bx, 2.75f, lz, 0.10f, 0.12f, 0.10f, 1.00f, 0.88f, 0.45f, 0.92f);
        }
    }

    private static void emitVipLeftLounge(ToonEngine3D eng, float pulse) {
        addBox(eng, -3.95f, 0.42f, -1.25f, 0.45f, 0.42f, 1.35f, 0.24f, 0.10f, 0.38f, 1.0f);
        addBox(eng, -4.32f, 0.92f, -1.25f, 0.12f, 0.52f, 1.35f, 0.32f, 0.12f, 0.48f, 1.0f);
        addBox(eng, -3.50f, 1.45f, -2.55f, 0.14f, 1.45f, 0.14f, 0.08f, 0.88f + 0.12f * pulse, 1.00f, 0.92f);
    }

    // ---- 6. 18 REAL RANDOMLY GENERATED MODELED CLUB-GOERS ----

    private static void emitLivingModeledCrowd(ToonEngine3D eng, float beatPhase, float dt) {
        for (int i = 0; i < CROWD_COUNT; i++) {
            if (i == activeCrowdInteractorIdx) continue; // This crowd member literally ran onstage for the Crowd Special!
            CrowdDancer cd = CROWD[i];
            cd.danceState.beatPhase = beatPhase * cd.tempoMult + cd.phaseOff;
            cd.danceState.lastDt = dt;
            cd.danceState.yawRad = cd.facingYaw;
            StylizedDancerBuilder.emitCrowdCharacter(
                    eng,
                    ToonEngine3D.HERO_SLOTS + cd.archetypeIdx,
                    ARCHETYPES[cd.archetypeIdx],
                    cd.danceState,
                    cd.x, 0f, cd.z, cd.scale,
                    cd.hasGlowstick, cd.glowR, cd.glowG, cd.glowB);
        }
    }

    // ---- FAST 3D ARCHITECTURE HELPERS ----

    private static void addBox(ToonEngine3D eng, float cx, float cy, float cz,
                               float hx, float hy, float hz, float r, float g, float b, float a) {
        float x0 = cx - hx, x1 = cx + hx, y0 = cy - hy, y1 = cy + hy, z0 = cz - hz, z1 = cz + hz;
        eng.addSceneQuadFlat(x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, r, g, b, a);
        eng.addSceneQuadFlat(x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, r, g, b, a);
        eng.addSceneQuadFlat(x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, r, g, b, a);
        eng.addSceneQuadFlat(x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, r, g, b, a);
        eng.addSceneQuadFlat(x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, r, g, b, a);
    }

    private static void emitDisc(ToonEngine3D eng, float cx, float y, float cz, float rad, int segs,
                                 float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            eng.addSceneTri(cx, y, cz, 0, 1, 0,
                    cx + (float) Math.cos(a0) * rad, y, cz + (float) Math.sin(a0) * rad, 0, 1, 0,
                    cx + (float) Math.cos(a1) * rad, y, cz + (float) Math.sin(a1) * rad, 0, 1, 0, r, g, b, a);
        }
    }

    private static void emitFrontCircle(ToonEngine3D eng, float cx, float cy, float z, float rad, int segs,
                                        float r, float g, float b, float a) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (i * Math.PI * 2.0 / segs);
            float a1 = (float) ((i + 1) * Math.PI * 2.0 / segs);
            eng.addSceneTri(cx, cy, z, 0, 0, 1,
                    cx + (float) Math.cos(a0) * rad, cy + (float) Math.sin(a0) * rad, z, 0, 0, 1,
                    cx + (float) Math.cos(a1) * rad, cy + (float) Math.sin(a1) * rad, z, 0, 0, 1, r, g, b, a);
        }
    }
}
