package com.ytddr.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 240+ Arcade Trophy & Unlockable Wardrobe System for DuckStep Duo!
 *
 * Tracks lifetime rhythm stats (songs cleared, steps hit, max combos, Marvelous/Perfect precision,
 * grade mastery across all 10 difficulties, Full Combos, 2P Duo milestones, BPM speed, hold notes,
 * dancer customization & YouTube/Saved tracks) and unlocks 45+ brand-new Cosmic Dance character pieces!
 */
public final class TrophyStore {

    public static final int TIER_BRONZE   = 0;
    public static final int TIER_SILVER   = 1;
    public static final int TIER_GOLD     = 2;
    public static final int TIER_PLATINUM = 3;

    public static final int[] TIER_COLORS = {
            0xFFCD7F32, 0xFFCBD5E1, 0xFFFACC15, 0xFF22D3EE
    };
    public static final String[] TIER_NAMES = {"BRONZE", "SILVER", "GOLD", "COSMIC"};

    public static final class Trophy {
        public final String id;
        public final String category;
        public final String title;
        public final String desc;
        public final int tier;
        public final int targetVal;
        public final String statKey;
        public final String rewardHint; // Optional unlockable piece tied to milestone!

        Trophy(String id, String category, String title, String desc, int tier, String statKey, int targetVal, String rewardHint) {
            this.id = id;
            this.category = category;
            this.title = title;
            this.desc = desc;
            this.tier = tier;
            this.statKey = statKey;
            this.targetVal = targetVal;
            this.rewardHint = rewardHint;
        }
    }

    public static final class UnlockRule {
        public final int slot;
        public final int valueIdx;
        public final int requiredTrophies;
        public final String label;

        UnlockRule(int slot, int valueIdx, int requiredTrophies, String label) {
            this.slot = slot;
            this.valueIdx = valueIdx;
            this.requiredTrophies = requiredTrophies;
            this.label = label;
        }
    }

    private static final String PREFS = "ytddr_trophies_v1";
    private SharedPreferences prefs;

    public final List<Trophy> catalog = new ArrayList<>();
    public final List<UnlockRule> unlockRules = new ArrayList<>();
    private final Set<String> unlockedIds = new HashSet<>();

    public TrophyStore() {
        buildCatalog();
        buildUnlockRules();
    }

    public void attach(Context ctx) {
        prefs = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        unlockedIds.clear();
        Set<String> saved = prefs.getStringSet("unlocked_ids", null);
        if (saved != null) unlockedIds.addAll(saved);
    }

    public int getTotalCount() { return catalog.size(); }
    public int getUnlockedCount() { return unlockedIds.size(); }
    public boolean isUnlocked(String id) { return unlockedIds.contains(id); }

    public int getStat(String key) {
        return prefs == null ? 0 : prefs.getInt("st_" + key, 0);
    }

    private void addStat(SharedPreferences.Editor ed, String key, int delta) {
        if (delta <= 0) return;
        int cur = getStat(key);
        ed.putInt("st_" + key, Math.min(Integer.MAX_VALUE / 2, cur + delta));
    }

    private void maxStat(SharedPreferences.Editor ed, String key, int val) {
        int cur = getStat(key);
        if (val > cur) ed.putInt("st_" + key, val);
    }

    /** Returns how many trophies are required to unlock (slot, valueIdx); 0 means unlocked by default! */
    public int getRequiredTrophies(int slot, int valueIdx) {
        for (int i = 0; i < unlockRules.size(); i++) {
            UnlockRule r = unlockRules.get(i);
            if (r.slot == slot && r.valueIdx == valueIdx) return r.requiredTrophies;
        }
        return 0;
    }

    public boolean isPieceUnlocked(int slot, int valueIdx) {
        return getUnlockedCount() >= getRequiredTrophies(slot, valueIdx);
    }

    public UnlockRule getNextUnlock() {
        int cur = getUnlockedCount();
        UnlockRule best = null;
        for (int i = 0; i < unlockRules.size(); i++) {
            UnlockRule r = unlockRules.get(i);
            if (r.requiredTrophies > cur && (best == null || r.requiredTrophies < best.requiredTrophies)) {
                best = r;
            }
        }
        return best;
    }

    /** Records a customization / studio / mode action and checks for newly earned trophies. */
    public List<Trophy> recordStudioAction(int baseUsed, boolean customized, boolean randomized) {
        List<Trophy> earned = new ArrayList<>();
        if (prefs == null) return earned;
        SharedPreferences.Editor ed = prefs.edit();
        if (customized) addStat(ed, "studio_edits", 1);
        if (randomized) addStat(ed, "studio_randoms", 1);
        if (baseUsed >= 0 && baseUsed < CharacterModel.BASE_NAMES.length) {
            ed.putInt("st_base_" + baseUsed, 1);
            int mask = getStat("bases_mask") | (1 << baseUsed);
            ed.putInt("st_bases_mask", mask);
            ed.putInt("st_bases_tried", Integer.bitCount(mask));
        }
        ed.apply();
        evaluateAll(earned);
        return earned;
    }

    /** Records a completed song run (1P or 2P) and returns all newly unlocked trophies! */
    public List<Trophy> recordSongResult(GameState state) {
        List<Trophy> earned = new ArrayList<>();
        if (prefs == null || state.activeChartP1 == null) return earned;

        SharedPreferences.Editor ed = prefs.edit();
        StepChart c1 = state.activeChartP1;
        int bpm = Math.round(c1.bpm);
        boolean isYT = !state.selectedVideoId.isEmpty();
        boolean isSaved = !state.selectedSavedSongId.isEmpty();

        addStat(ed, "songs_played", 1);
        if (isYT) addStat(ed, "yt_songs", 1);
        if (isSaved) addStat(ed, "saved_songs", 1);
        if (state.twoPlayerMode) addStat(ed, "duo_songs", 1);
        if (state.partyNoFail) addStat(ed, "party_songs", 1);
        else addStat(ed, "arcade_songs", 1);

        int pCount = state.twoPlayerMode ? 2 : 1;
        for (int p = 0; p < pCount; p++) {
            RhythmPlayerEngine e = state.engines[p];
            if (e.chart == null) continue;
            int diff = Math.max(1, Math.min(10, e.chart.difficulty));
            String grade = e.computeGrade();
            boolean passed = !grade.equals("F");
            int hits = e.countMarvelous + e.countPerfect + e.countGreat + e.countGood;

            addStat(ed, "steps_hit", hits);
            addStat(ed, "marvelous_total", e.countMarvelous);
            addStat(ed, "perfect_plus_total", e.countMarvelous + e.countPerfect);
            addStat(ed, "holds_ok", e.countHoldOk);
            addStat(ed, "score_total_k", e.score / 1000);
            maxStat(ed, "max_combo", e.maxCombo);
            maxStat(ed, "best_score", e.score);
            maxStat(ed, "best_acc", Math.round(e.getAccuracyPct()));

            if (passed) {
                addStat(ed, "songs_cleared", 1);
                maxStat(ed, "max_bpm_clear", bpm);
                maxStat(ed, "max_diff_clear", diff);
                addStat(ed, "clear_d" + diff, 1);

                int gRank = gradeRank(grade);
                maxStat(ed, "grade_d" + diff, gRank);
                if (gRank >= 5) addStat(ed, "grade_a_plus_count", 1);
                if (gRank >= 6) addStat(ed, "grade_s_count", 1);

                if (e.isFullCombo()) {
                    addStat(ed, "fc_total", 1);
                    ed.putInt("st_fc_d" + diff, 1);
                }
                if (e.countGreat == 0 && e.countGood == 0 && e.countBoo == 0 && e.countMiss == 0 && hits > 10) {
                    addStat(ed, "all_perfect_total", 1);
                }
            }
            int base = state.characters[p].base;
            ed.putInt("st_base_" + base, 1);
            int mask = getStat("bases_mask") | (1 << base);
            ed.putInt("st_bases_mask", mask);
            ed.putInt("st_bases_tried", Integer.bitCount(mask));
        }

        if (state.twoPlayerMode) {
            int s1 = state.engines[0].score, s2 = state.engines[1].score;
            int combined = (s1 + s2) / 1000;
            maxStat(ed, "duo_combined_k", combined);
            if (Math.abs(s1 - s2) <= 15000 && Math.max(s1, s2) > 100000) {
                addStat(ed, "duo_close_match", 1);
            }
            if (state.engines[0].isFullCombo() && state.engines[1].isFullCombo()) {
                addStat(ed, "duo_double_fc", 1);
            }
        }

        ed.apply();
        evaluateAll(earned);
        return earned;
    }

    private void evaluateAll(List<Trophy> newlyEarned) {
        if (prefs == null) return;
        boolean changed = false;
        for (int i = 0; i < catalog.size(); i++) {
            Trophy t = catalog.get(i);
            if (unlockedIds.contains(t.id)) continue;
            if (getStat(t.statKey) >= t.targetVal) {
                unlockedIds.add(t.id);
                newlyEarned.add(t);
                changed = true;
            }
        }
        if (changed) {
            prefs.edit().putStringSet("unlocked_ids", new HashSet<>(unlockedIds)).apply();
        }
    }

    private static int gradeRank(String g) {
        if ("S+".equals(g)) return 7;
        if ("S".equals(g)) return 6;
        if ("A++".equals(g) || "A+".equals(g)) return 5;
        if ("A".equals(g)) return 4;
        if ("B".equals(g)) return 3;
        if ("C".equals(g)) return 2;
        if ("D".equals(g)) return 1;
        return 0;
    }

    // =========================================================================
    //  BUILD 245+ TROPHY CATALOG
    // =========================================================================

    private void addT(String id, String cat, String title, String desc, int tier, String key, int target) {
        catalog.add(new Trophy(id, cat, title, desc, tier, key, target, ""));
    }

    private void buildCatalog() {
        // 1. STAGE RUNS & CLEARS (24 trophies)
        int[] plays = {1, 2, 3, 5, 10, 15, 25, 40, 60, 80, 100, 150, 200, 300};
        for (int i = 0; i < plays.length; i++) {
            int n = plays[i];
            int tier = n < 5 ? 0 : (n < 25 ? 1 : (n < 100 ? 2 : 3));
            addT("play_" + n, "STAGE", "Stage Regular " + n, "Play " + n + " songs", tier, "songs_played", n);
        }
        int[] clears = {1, 3, 5, 10, 20, 35, 50, 75, 100, 150};
        for (int n : clears) {
            int tier = n < 5 ? 0 : (n < 25 ? 1 : (n < 75 ? 2 : 3));
            addT("clr_" + n, "STAGE", "Club Clear " + n, "Clear " + n + " songs", tier, "songs_cleared", n);
        }

        // 2. TOTAL STEPS HIT (20 trophies)
        int[] steps = {25, 50, 100, 200, 350, 500, 750, 1000, 1500, 2500, 4000, 6000, 10000, 15000, 25000, 40000, 60000, 80000, 100000, 150000};
        for (int n : steps) {
            int tier = n < 500 ? 0 : (n < 4000 ? 1 : (n < 25000 ? 2 : 3));
            addT("step_" + n, "FOOTWORK", "Footwork " + fmtK(n), "Hit " + fmtK(n) + " total arrows", tier, "steps_hit", n);
        }

        // 3. MAX COMBO STREAKS (20 trophies)
        int[] combos = {5, 10, 15, 20, 30, 40, 50, 65, 80, 100, 125, 150, 175, 200, 250, 300, 350, 400, 500, 650};
        for (int n : combos) {
            int tier = n < 30 ? 0 : (n < 100 ? 1 : (n < 250 ? 2 : 3));
            addT("cmb_" + n, "COMBO", "Combo Streak " + n, "Reach a " + n + " note combo", tier, "max_combo", n);
        }

        // 4. PRECISION — MARVELOUS & PERFECT+ (24 trophies)
        int[] marv = {5, 15, 30, 60, 100, 200, 350, 500, 1000, 2000, 3500, 5000, 10000, 20000};
        for (int n : marv) {
            int tier = n < 100 ? 0 : (n < 1000 ? 1 : (n < 5000 ? 2 : 3));
            addT("marv_" + n, "PRECISION", "Marvelous " + fmtK(n), "Hit " + fmtK(n) + " Marvelous steps", tier, "marvelous_total", n);
        }
        int[] perf = {25, 100, 250, 500, 1000, 2500, 5000, 10000, 25000, 50000};
        for (int n : perf) {
            int tier = n < 250 ? 0 : (n < 2500 ? 1 : (n < 10000 ? 2 : 3));
            addT("perf_" + n, "PRECISION", "Laser Timing " + fmtK(n), "Hit " + fmtK(n) + " Perfect+ steps", tier, "perfect_plus_total", n);
        }

        // 5. DIFFICULTY & GRADE MASTERY — LV.1..LV.10 (60 trophies!)
        String[] gNames = {"C", "B", "A", "A+", "S", "S+"};
        int[] gRanks = {2, 3, 4, 5, 6, 7};
        for (int d = 1; d <= 10; d++) {
            for (int gi = 0; gi < gNames.length; gi++) {
                int tier = gi < 2 ? 0 : (gi < 4 ? 1 : (gi == 4 ? 2 : 3));
                addT("gd_" + d + "_" + gNames[gi], "GRADES",
                        "Lv." + d + " Grade " + gNames[gi],
                        "Earn Grade " + gNames[gi] + "+ on Lv." + d,
                        tier, "grade_d" + d, gRanks[gi]);
            }
        }

        // 6. FULL COMBOS & ALL PERFECTS (22 trophies)
        for (int d = 1; d <= 10; d++) {
            addT("fc_d" + d, "FULL COMBO", "Lv." + d + " Full Combo", "Full Combo a Lv." + d + " song",
                    d <= 3 ? 1 : (d <= 7 ? 2 : 3), "fc_d" + d, 1);
        }
        int[] fcs = {1, 2, 3, 5, 10, 15, 25, 40, 60, 100};
        for (int n : fcs) {
            addT("fc_tot_" + n, "FULL COMBO", "Unstoppable x" + n, "Earn " + n + " Full Combos",
                    n < 3 ? 1 : (n < 15 ? 2 : 3), "fc_total", n);
        }
        addT("ap_1", "FULL COMBO", "Pure Perfection", "Clear a song with All Perfect+", 3, "all_perfect_total", 1);
        addT("ap_5", "FULL COMBO", "Cosmic Metronome", "Earn 5 All Perfect+ clears", 3, "all_perfect_total", 5);

        // 7. HIGH SCORES & CUMULATIVE POINTS (22 trophies)
        int[] bestS = {100000, 250000, 400000, 550000, 700000, 800000, 880000, 920000, 950000, 980000, 995000};
        for (int sc : bestS) {
            int tier = sc < 400000 ? 0 : (sc < 800000 ? 1 : (sc < 950000 ? 2 : 3));
            addT("sc_" + sc, "SCORES", "Score " + (sc / 1000) + "K", "Score " + (sc / 1000) + ",000+ in a song", tier, "best_score", sc);
        }
        int[] totK = {500, 1000, 2500, 5000, 10000, 20000, 35000, 50000, 75000, 100000, 200000};
        for (int k : totK) {
            int tier = k < 2500 ? 0 : (k < 20000 ? 1 : (k < 75000 ? 2 : 3));
            addT("totk_" + k, "SCORES", "Club Bank " + fmtM(k), "Accumulate " + fmtM(k) + " total score", tier, "score_total_k", k);
        }

        // 8. 2-PLAYER DUO & SOCIAL (14 trophies)
        int[] duos = {1, 2, 3, 5, 10, 15, 25, 40, 60, 100};
        for (int n : duos) {
            addT("duo_" + n, "DUO", "Dance Partners x" + n, "Play " + n + " 2-Player Duo songs",
                    n < 5 ? 0 : (n < 25 ? 1 : 2), "duo_songs", n);
        }
        addT("duo_close_1", "DUO", "Photo Finish", "Finish a 2P battle within 15,000 pts", 2, "duo_close_match", 1);
        addT("duo_close_5", "DUO", "Rival Legends", "5 close 2P Photo Finishes", 3, "duo_close_match", 5);
        addT("duo_dfc_1", "DUO", "Synced Perfection", "Both P1 & P2 Full Combo together!", 3, "duo_double_fc", 1);
        addT("duo_1500k", "DUO", "Superstar Duo", "Reach 1.5M combined 2P score", 3, "duo_combined_k", 1500);

        // 9. SPEED, HOLDS, YOUTUBE & MODES (21 trophies)
        int[] bpms = {110, 125, 135, 145, 155, 165, 175, 190};
        for (int b : bpms) {
            addT("bpm_" + b, "SPEED", "BPM Rush " + b, "Clear a " + b + "+ BPM track",
                    b < 135 ? 0 : (b < 160 ? 1 : (b < 180 ? 2 : 3)), "max_bpm_clear", b);
        }
        int[] holds = {10, 25, 50, 100, 250, 500, 1000};
        for (int n : holds) {
            addT("hld_" + n, "HOLDS", "Freeze Master " + n, "Nail " + n + " Hold Notes O.K.",
                    n < 50 ? 0 : (n < 250 ? 1 : 2), "holds_ok", n);
        }
        int[] yts = {1, 3, 10, 25, 50};
        for (int n : yts) {
            addT("yt_" + n, "YOUTUBE", "Tube DJ x" + n, "Play " + n + " YouTube tracks",
                    n < 3 ? 0 : (n < 25 ? 1 : 2), "yt_songs", n);
        }
        addT("arc_1", "STAGE", "Arcade Risk", "Clear a song with Arcade Fail ON", 1, "arcade_songs", 1);

        // 10. DANCER STUDIO & COLLECTOR (18 trophies)
        for (int b = 0; b < CharacterModel.BASE_NAMES.length; b++) {
            addT("base_" + b, "DANCERS", "Meet " + CharacterModel.BASE_NAMES[b],
                    "Dance or style with " + CharacterModel.BASE_NAMES[b], 0, "base_" + b, 1);
        }
        addT("all_bases", "DANCERS", "Full Crew", "Try all 9 stylized dancer bases!", 2, "bases_tried", 9);
        int[] edits = {1, 5, 15, 30, 60, 100};
        for (int n : edits) {
            addT("edit_" + n, "DANCERS", "Wardrobe Stylist " + n, "Customize dancers " + n + " times",
                    n < 15 ? 0 : (n < 60 ? 1 : 2), "studio_edits", n);
        }
        addT("rnd_1", "DANCERS", "Wildcard Look", "Use Randomize in Dancer Studio", 0, "studio_randoms", 1);
        addT("rnd_10", "DANCERS", "Chaos Couture", "Randomize dancers 10 times", 1, "studio_randoms", 10);
    }

    /** Maps 45+ brand-new Cosmic Dance character customization pieces to Trophy count milestones! */
    private void buildUnlockRules() {
        // Hairstyles (indices 11..16)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR, 11, 2,   "Cosmic Twin Tails"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR, 12, 6,   "Starlight Wave Bob"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR, 13, 14,  "Holo Braids"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR, 14, 24,  "Phoenix Flame Spikes"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR, 15, 38,  "Galaxy Space Puffs"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR, 16, 58,  "Cyber Neon Curtain"));

        // Outfits (indices 11..16)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT, 11, 3,  "Prism Mesh Top"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT, 12, 8,  "Cosmic Starlight Suit"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT, 13, 18, "Neon Cyber Jacket"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT, 14, 30, "Velvet Idol Kimono"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT, 15, 48, "Royal Gala Gown"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT, 16, 75, "Galaxy Crop Hoodie"));

        // Headgear (indices 10..15)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HEADGEAR, 10, 4,  "Neon Cat Ears"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HEADGEAR, 11, 10, "Cosmic Star Tiara"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HEADGEAR, 12, 20, "Holo Visor"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HEADGEAR, 13, 34, "Laser DJ Shades"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HEADGEAR, 14, 52, "Sakura Hairpins"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HEADGEAR, 15, 85, "Angel Halo + Wings"));

        // Back Flair (indices 8..13)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BACK, 8,  5,   "Cosmic Ribbon Wings"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BACK, 9,  12,  "Neon Butterfly Wings"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BACK, 10, 26,  "Starlight Cape"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BACK, 11, 42,  "Holo Guitar"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BACK, 12, 68,  "Cyber Thrusters"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BACK, 13, 110, "Orbiting Planet Rings"));

        // Expressions (indices 7..10)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_FACE, 7,  7,   "Cosmic Star Eyes"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_FACE, 8,  16,  "Cheeky Tongue Wink"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_FACE, 9,  36,  "Hyper Idol Sparkle"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_FACE, 10, 62,  "Cool Neon Shades"));

        // Bottoms (indices 6..9)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BOTTOMS, 6, 9,  "Cosmic Thigh-Highs"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BOTTOMS, 7, 22, "Starlight Pleated Skirt"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BOTTOMS, 8, 44, "Holo Hotpants"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_BOTTOMS, 9, 80, "Cyber Neon Pants"));

        // Shoes (indices 6..9)
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SHOES, 6, 11,  "Holo Platform Boots"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SHOES, 7, 28,  "Cosmic Star Heels"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SHOES, 8, 55,  "Neon Hover Kicks"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SHOES, 9, 95,  "Galaxy Roller Skates"));

        // Special Cosmic Skin/Fur & Hair/Outfit Palettes
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SKIN, 13, 15,  "Cosmic Violet Skin"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SKIN, 14, 40,  "Nebula Teal Fur"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SKIN, 15, 70,  "Rose Gold Alloy"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_SKIN, 16, 125, "Starlight Pearl"));

        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR_COLOR, 13, 13,  "Cosmic Cyan Hair"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR_COLOR, 14, 32,  "Ultraviolet Pulse Hair"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR_COLOR, 15, 64,  "Solar Gold Hair"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR_COLOR, 16, 100, "Sakura Holo Hair"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_HAIR_COLOR, 17, 150, "Neon Mint Hair"));

        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT_COLOR, 12, 17,  "Nebula Magenta Suit"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT_COLOR, 13, 46,  "Electric Cyan Suit"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT_COLOR, 14, 90,  "Solar Gold Suit"));
        unlockRules.add(new UnlockRule(CharacterModel.SLOT_OUTFIT_COLOR, 15, 140, "Hologram White Suit"));

        // Sort chronologically by trophy threshold so Trophy Hall roadmap shows exact next unlocks!
        java.util.Collections.sort(unlockRules, (a, b) -> Integer.compare(a.requiredTrophies, b.requiredTrophies));
    }

    private static String fmtK(int n) {
        return n >= 1000 ? ((n % 1000 == 0) ? (n / 1000 + "K") : String.format("%.1fK", n / 1000f)) : String.valueOf(n);
    }

    private static String fmtM(int k) {
        return k >= 1000 ? ((k % 1000 == 0) ? (k / 1000 + "M") : String.format("%.1fM", k / 1000f)) : (k + "K");
    }
}
