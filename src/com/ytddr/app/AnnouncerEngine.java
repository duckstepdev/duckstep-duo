package com.ytddr.app;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;

import java.util.Random;

/**
 * Enthusiastic arcade-style rhythm announcer with pre-recorded Male & Female voice banks
 * bundled in res/raw/*.ogg. Supports non-repeating shuffled variations per event category,
 * cooldown pacing so mid-song hype never clutters, and instant voice/mute toggling.
 */
public final class AnnouncerEngine {

    public static final int CAT_START      = 0;
    public static final int CAT_COMBO_MID  = 1;
    public static final int CAT_COMBO_BIG  = 2;
    public static final int CAT_RECOVERY   = 3;
    public static final int CAT_GRADE_S    = 4;
    public static final int CAT_GRADE_GOOD     = 5;
    public static final int CAT_GRADE_LOW      = 6;
    public static final int CAT_COMBO_BREAK    = 7;
    private static final int CAT_COUNT         = 8;

    // 7 Rare Special-Case Announcer Scenarios (40 deadpan Gen-Z lines each x 2 voices = 560 clips!):
    public static final int CAT_PERFECT_STREAK = 8;  // 15+ consecutive MARVELOUS/PERFECT hits!
    public static final int CAT_MISS_STREAK    = 9;  // 5+ consecutive MISSES in a row!
    public static final int CAT_FULL_COMBO     = 10; // Finished song with ZERO misses!
    public static final int CAT_CLUTCH_SAVE    = 11; // Recovered from critical low life (<=28%) back to >=55%!
    public static final int CAT_NEW_RECORD     = 12; // Set a brand-new personal High Score!
    public static final int CAT_HIGH_DIFF_SLAY = 13; // Crushing a big combo on High Difficulty (Lv. 7+)!
    public static final int CAT_FINAL_STRETCH  = 14; // Song almost over (~18s left) - finish strong!
    private static final int SPECIAL_CAT_BASE  = 8;
    private static final int SPECIAL_CAT_COUNT = 7;
    private static final int SPECIAL_LINES     = 40;
    private static final String[] SPECIAL_PREFIXES = {
            "spperf", "spmiss", "spfc", "spclutch", "sprec", "spdiff", "spend"
    };

    private static final int[][] FEMALE_BANK = {
            {
                    R.raw.ann_f_start_0,  R.raw.ann_f_start_1,  R.raw.ann_f_start_2,  R.raw.ann_f_start_3,
                    R.raw.ann_f_start_4,  R.raw.ann_f_start_5,  R.raw.ann_f_start_6,  R.raw.ann_f_start_7,
                    R.raw.ann_f_start_8,  R.raw.ann_f_start_9,  R.raw.ann_f_start_10, R.raw.ann_f_start_11,
                    R.raw.ann_f_start_12, R.raw.ann_f_start_13, R.raw.ann_f_start_14, R.raw.ann_f_start_15,
                    R.raw.ann_f_start_16, R.raw.ann_f_start_17, R.raw.ann_f_start_18,
                    R.raw.ann_f_start_19, R.raw.ann_f_start_20, R.raw.ann_f_start_21, R.raw.ann_f_start_22,
                    R.raw.ann_f_start_23, R.raw.ann_f_start_24, R.raw.ann_f_start_25,
                    R.raw.ann_f_start_26, R.raw.ann_f_start_27, R.raw.ann_f_start_28, R.raw.ann_f_start_29,
                    R.raw.ann_f_start_30, R.raw.ann_f_start_31, R.raw.ann_f_start_32, R.raw.ann_f_start_33,
                    R.raw.ann_f_start_34, R.raw.ann_f_start_35, R.raw.ann_f_start_36, R.raw.ann_f_start_37,
                    R.raw.ann_f_start_38, R.raw.ann_f_start_39, R.raw.ann_f_start_40, R.raw.ann_f_start_41,
                    R.raw.ann_f_start_42, R.raw.ann_f_start_43, R.raw.ann_f_start_44, R.raw.ann_f_start_45,
                    R.raw.ann_f_start_46, R.raw.ann_f_start_47, R.raw.ann_f_start_48, R.raw.ann_f_start_49,
                    R.raw.ann_f_start_50,
                    R.raw.ann_f_start_51, R.raw.ann_f_start_52, R.raw.ann_f_start_53, R.raw.ann_f_start_54,
                    R.raw.ann_f_start_55, R.raw.ann_f_start_56, R.raw.ann_f_start_57, R.raw.ann_f_start_58,
                    R.raw.ann_f_start_59, R.raw.ann_f_start_60, R.raw.ann_f_start_61, R.raw.ann_f_start_62,
                    R.raw.ann_f_start_63, R.raw.ann_f_start_64, R.raw.ann_f_start_65,
                    R.raw.ann_f_start_66, R.raw.ann_f_start_67, R.raw.ann_f_start_68, R.raw.ann_f_start_69,
                    R.raw.ann_f_start_70, R.raw.ann_f_start_71, R.raw.ann_f_start_72, R.raw.ann_f_start_73,
                    R.raw.ann_f_start_74, R.raw.ann_f_start_75, R.raw.ann_f_start_76
            },
            {
                    R.raw.ann_f_cmid_0,  R.raw.ann_f_cmid_1,  R.raw.ann_f_cmid_2,  R.raw.ann_f_cmid_3,  R.raw.ann_f_cmid_4,
                    R.raw.ann_f_cmid_5,  R.raw.ann_f_cmid_6,  R.raw.ann_f_cmid_7,  R.raw.ann_f_cmid_8,  R.raw.ann_f_cmid_9,
                    R.raw.ann_f_cmid_10, R.raw.ann_f_cmid_11, R.raw.ann_f_cmid_12, R.raw.ann_f_cmid_13, R.raw.ann_f_cmid_14,
                    R.raw.ann_f_cmid_15, R.raw.ann_f_cmid_16, R.raw.ann_f_cmid_17,
                    R.raw.ann_f_cmid_18, R.raw.ann_f_cmid_19, R.raw.ann_f_cmid_20, R.raw.ann_f_cmid_21,
                    R.raw.ann_f_cmid_22, R.raw.ann_f_cmid_23, R.raw.ann_f_cmid_24,
                    R.raw.ann_f_cmid_25, R.raw.ann_f_cmid_26, R.raw.ann_f_cmid_27, R.raw.ann_f_cmid_28,
                    R.raw.ann_f_cmid_29, R.raw.ann_f_cmid_30, R.raw.ann_f_cmid_31, R.raw.ann_f_cmid_32,
                    R.raw.ann_f_cmid_33, R.raw.ann_f_cmid_34, R.raw.ann_f_cmid_35, R.raw.ann_f_cmid_36,
                    R.raw.ann_f_cmid_37, R.raw.ann_f_cmid_38, R.raw.ann_f_cmid_39, R.raw.ann_f_cmid_40,
                    R.raw.ann_f_cmid_41, R.raw.ann_f_cmid_42, R.raw.ann_f_cmid_43, R.raw.ann_f_cmid_44,
                    R.raw.ann_f_cmid_45, R.raw.ann_f_cmid_46, R.raw.ann_f_cmid_47, R.raw.ann_f_cmid_48,
                    R.raw.ann_f_cmid_49,
                    R.raw.ann_f_cmid_50, R.raw.ann_f_cmid_51, R.raw.ann_f_cmid_52, R.raw.ann_f_cmid_53,
                    R.raw.ann_f_cmid_54, R.raw.ann_f_cmid_55, R.raw.ann_f_cmid_56, R.raw.ann_f_cmid_57,
                    R.raw.ann_f_cmid_58, R.raw.ann_f_cmid_59, R.raw.ann_f_cmid_60, R.raw.ann_f_cmid_61,
                    R.raw.ann_f_cmid_62, R.raw.ann_f_cmid_63, R.raw.ann_f_cmid_64,
                    R.raw.ann_f_cmid_65, R.raw.ann_f_cmid_66, R.raw.ann_f_cmid_67, R.raw.ann_f_cmid_68,
                    R.raw.ann_f_cmid_69, R.raw.ann_f_cmid_70, R.raw.ann_f_cmid_71, R.raw.ann_f_cmid_72,
                    R.raw.ann_f_cmid_73, R.raw.ann_f_cmid_74, R.raw.ann_f_cmid_75, R.raw.ann_f_cmid_76,
                    R.raw.ann_f_cmid_77,
                    R.raw.ann_f_cmid_78, R.raw.ann_f_cmid_79, R.raw.ann_f_cmid_80, R.raw.ann_f_cmid_81,
                    R.raw.ann_f_cmid_82, R.raw.ann_f_cmid_83, R.raw.ann_f_cmid_84, R.raw.ann_f_cmid_85,
                    R.raw.ann_f_cmid_86, R.raw.ann_f_cmid_87, R.raw.ann_f_cmid_88, R.raw.ann_f_cmid_89,
                    R.raw.ann_f_cmid_90, R.raw.ann_f_cmid_91, R.raw.ann_f_cmid_92, R.raw.ann_f_cmid_93,
                    R.raw.ann_f_cmid_94, R.raw.ann_f_cmid_95, R.raw.ann_f_cmid_96, R.raw.ann_f_cmid_97,
                    R.raw.ann_f_cmid_98
            },
            {
                    R.raw.ann_f_cbig_0,  R.raw.ann_f_cbig_1,  R.raw.ann_f_cbig_2,  R.raw.ann_f_cbig_3,  R.raw.ann_f_cbig_4,
                    R.raw.ann_f_cbig_5,  R.raw.ann_f_cbig_6,  R.raw.ann_f_cbig_7,  R.raw.ann_f_cbig_8,  R.raw.ann_f_cbig_9,
                    R.raw.ann_f_cbig_10, R.raw.ann_f_cbig_11, R.raw.ann_f_cbig_12, R.raw.ann_f_cbig_13, R.raw.ann_f_cbig_14,
                    R.raw.ann_f_cbig_15, R.raw.ann_f_cbig_16, R.raw.ann_f_cbig_17,
                    R.raw.ann_f_cbig_18, R.raw.ann_f_cbig_19, R.raw.ann_f_cbig_20, R.raw.ann_f_cbig_21,
                    R.raw.ann_f_cbig_22, R.raw.ann_f_cbig_23, R.raw.ann_f_cbig_24,
                    R.raw.ann_f_cbig_25, R.raw.ann_f_cbig_26, R.raw.ann_f_cbig_27, R.raw.ann_f_cbig_28,
                    R.raw.ann_f_cbig_29, R.raw.ann_f_cbig_30, R.raw.ann_f_cbig_31, R.raw.ann_f_cbig_32,
                    R.raw.ann_f_cbig_33, R.raw.ann_f_cbig_34, R.raw.ann_f_cbig_35, R.raw.ann_f_cbig_36,
                    R.raw.ann_f_cbig_37, R.raw.ann_f_cbig_38, R.raw.ann_f_cbig_39, R.raw.ann_f_cbig_40,
                    R.raw.ann_f_cbig_41, R.raw.ann_f_cbig_42, R.raw.ann_f_cbig_43, R.raw.ann_f_cbig_44,
                    R.raw.ann_f_cbig_45, R.raw.ann_f_cbig_46, R.raw.ann_f_cbig_47, R.raw.ann_f_cbig_48,
                    R.raw.ann_f_cbig_49,
                    R.raw.ann_f_cbig_50, R.raw.ann_f_cbig_51, R.raw.ann_f_cbig_52, R.raw.ann_f_cbig_53,
                    R.raw.ann_f_cbig_54, R.raw.ann_f_cbig_55, R.raw.ann_f_cbig_56, R.raw.ann_f_cbig_57,
                    R.raw.ann_f_cbig_58, R.raw.ann_f_cbig_59, R.raw.ann_f_cbig_60, R.raw.ann_f_cbig_61,
                    R.raw.ann_f_cbig_62, R.raw.ann_f_cbig_63, R.raw.ann_f_cbig_64, R.raw.ann_f_cbig_65,
                    R.raw.ann_f_cbig_66, R.raw.ann_f_cbig_67, R.raw.ann_f_cbig_68, R.raw.ann_f_cbig_69,
                    R.raw.ann_f_cbig_70, R.raw.ann_f_cbig_71, R.raw.ann_f_cbig_72, R.raw.ann_f_cbig_73,
                    R.raw.ann_f_cbig_74, R.raw.ann_f_cbig_75, R.raw.ann_f_cbig_76, R.raw.ann_f_cbig_77,
                    R.raw.ann_f_cbig_78,
                    R.raw.ann_f_cbig_79, R.raw.ann_f_cbig_80, R.raw.ann_f_cbig_81, R.raw.ann_f_cbig_82,
                    R.raw.ann_f_cbig_83, R.raw.ann_f_cbig_84, R.raw.ann_f_cbig_85, R.raw.ann_f_cbig_86,
                    R.raw.ann_f_cbig_87, R.raw.ann_f_cbig_88, R.raw.ann_f_cbig_89, R.raw.ann_f_cbig_90,
                    R.raw.ann_f_cbig_91, R.raw.ann_f_cbig_92, R.raw.ann_f_cbig_93, R.raw.ann_f_cbig_94,
                    R.raw.ann_f_cbig_95
            },
            {
                    R.raw.ann_f_rec_0,  R.raw.ann_f_rec_1,  R.raw.ann_f_rec_2,  R.raw.ann_f_rec_3,
                    R.raw.ann_f_rec_4,  R.raw.ann_f_rec_5,  R.raw.ann_f_rec_6,  R.raw.ann_f_rec_7,
                    R.raw.ann_f_rec_8,  R.raw.ann_f_rec_9,  R.raw.ann_f_rec_10, R.raw.ann_f_rec_11,
                    R.raw.ann_f_rec_12, R.raw.ann_f_rec_13, R.raw.ann_f_rec_14, R.raw.ann_f_rec_15,
                    R.raw.ann_f_rec_16, R.raw.ann_f_rec_17, R.raw.ann_f_rec_18, R.raw.ann_f_rec_19,
                    R.raw.ann_f_rec_20, R.raw.ann_f_rec_21, R.raw.ann_f_rec_22, R.raw.ann_f_rec_23,
                    R.raw.ann_f_rec_24, R.raw.ann_f_rec_25, R.raw.ann_f_rec_26, R.raw.ann_f_rec_27,
                    R.raw.ann_f_rec_28, R.raw.ann_f_rec_29, R.raw.ann_f_rec_30, R.raw.ann_f_rec_31,
                    R.raw.ann_f_rec_32, R.raw.ann_f_rec_33, R.raw.ann_f_rec_34, R.raw.ann_f_rec_35,
                    R.raw.ann_f_rec_36, R.raw.ann_f_rec_37, R.raw.ann_f_rec_38, R.raw.ann_f_rec_39,
                    R.raw.ann_f_rec_40, R.raw.ann_f_rec_41, R.raw.ann_f_rec_42, R.raw.ann_f_rec_43,
                    R.raw.ann_f_rec_44, R.raw.ann_f_rec_45, R.raw.ann_f_rec_46, R.raw.ann_f_rec_47,
                    R.raw.ann_f_rec_48,
                    R.raw.ann_f_rec_49, R.raw.ann_f_rec_50, R.raw.ann_f_rec_51, R.raw.ann_f_rec_52,
                    R.raw.ann_f_rec_53, R.raw.ann_f_rec_54, R.raw.ann_f_rec_55, R.raw.ann_f_rec_56,
                    R.raw.ann_f_rec_57, R.raw.ann_f_rec_58, R.raw.ann_f_rec_59, R.raw.ann_f_rec_60,
                    R.raw.ann_f_rec_61, R.raw.ann_f_rec_62, R.raw.ann_f_rec_63,
                    R.raw.ann_f_rec_64, R.raw.ann_f_rec_65, R.raw.ann_f_rec_66, R.raw.ann_f_rec_67,
                    R.raw.ann_f_rec_68, R.raw.ann_f_rec_69, R.raw.ann_f_rec_70, R.raw.ann_f_rec_71,
                    R.raw.ann_f_rec_72, R.raw.ann_f_rec_73, R.raw.ann_f_rec_74,
                    R.raw.ann_f_rec_75, R.raw.ann_f_rec_76, R.raw.ann_f_rec_77, R.raw.ann_f_rec_78,
                    R.raw.ann_f_rec_79, R.raw.ann_f_rec_80
            },
            {
                    R.raw.ann_f_gs_0,  R.raw.ann_f_gs_1,  R.raw.ann_f_gs_2,  R.raw.ann_f_gs_3,  R.raw.ann_f_gs_4,
                    R.raw.ann_f_gs_5,  R.raw.ann_f_gs_6,  R.raw.ann_f_gs_7,  R.raw.ann_f_gs_8,  R.raw.ann_f_gs_9,
                    R.raw.ann_f_gs_10, R.raw.ann_f_gs_11, R.raw.ann_f_gs_12, R.raw.ann_f_gs_13, R.raw.ann_f_gs_14,
                    R.raw.ann_f_gs_15, R.raw.ann_f_gs_16, R.raw.ann_f_gs_17,
                    R.raw.ann_f_gs_18, R.raw.ann_f_gs_19, R.raw.ann_f_gs_20, R.raw.ann_f_gs_21,
                    R.raw.ann_f_gs_22, R.raw.ann_f_gs_23, R.raw.ann_f_gs_24,
                    R.raw.ann_f_gs_25, R.raw.ann_f_gs_26, R.raw.ann_f_gs_27, R.raw.ann_f_gs_28,
                    R.raw.ann_f_gs_29, R.raw.ann_f_gs_30, R.raw.ann_f_gs_31, R.raw.ann_f_gs_32,
                    R.raw.ann_f_gs_33, R.raw.ann_f_gs_34, R.raw.ann_f_gs_35, R.raw.ann_f_gs_36,
                    R.raw.ann_f_gs_37, R.raw.ann_f_gs_38, R.raw.ann_f_gs_39, R.raw.ann_f_gs_40,
                    R.raw.ann_f_gs_41, R.raw.ann_f_gs_42, R.raw.ann_f_gs_43, R.raw.ann_f_gs_44,
                    R.raw.ann_f_gs_45, R.raw.ann_f_gs_46, R.raw.ann_f_gs_47, R.raw.ann_f_gs_48,
                    R.raw.ann_f_gs_49,
                    R.raw.ann_f_gs_50, R.raw.ann_f_gs_51, R.raw.ann_f_gs_52, R.raw.ann_f_gs_53,
                    R.raw.ann_f_gs_54, R.raw.ann_f_gs_55, R.raw.ann_f_gs_56, R.raw.ann_f_gs_57,
                    R.raw.ann_f_gs_58, R.raw.ann_f_gs_59, R.raw.ann_f_gs_60, R.raw.ann_f_gs_61,
                    R.raw.ann_f_gs_62, R.raw.ann_f_gs_63, R.raw.ann_f_gs_64,
                    R.raw.ann_f_gs_65, R.raw.ann_f_gs_66, R.raw.ann_f_gs_67, R.raw.ann_f_gs_68,
                    R.raw.ann_f_gs_69, R.raw.ann_f_gs_70, R.raw.ann_f_gs_71, R.raw.ann_f_gs_72,
                    R.raw.ann_f_gs_73, R.raw.ann_f_gs_74, R.raw.ann_f_gs_75, R.raw.ann_f_gs_76,
                    R.raw.ann_f_gs_77,
                    R.raw.ann_f_gs_78, R.raw.ann_f_gs_79, R.raw.ann_f_gs_80, R.raw.ann_f_gs_81
            },
            {
                    R.raw.ann_f_gg_0,  R.raw.ann_f_gg_1,  R.raw.ann_f_gg_2,  R.raw.ann_f_gg_3,
                    R.raw.ann_f_gg_4,  R.raw.ann_f_gg_5,  R.raw.ann_f_gg_6,  R.raw.ann_f_gg_7,
                    R.raw.ann_f_gg_8,  R.raw.ann_f_gg_9,  R.raw.ann_f_gg_10, R.raw.ann_f_gg_11,
                    R.raw.ann_f_gg_12, R.raw.ann_f_gg_13, R.raw.ann_f_gg_14, R.raw.ann_f_gg_15,
                    R.raw.ann_f_gg_16, R.raw.ann_f_gg_17, R.raw.ann_f_gg_18, R.raw.ann_f_gg_19,
                    R.raw.ann_f_gg_20, R.raw.ann_f_gg_21, R.raw.ann_f_gg_22, R.raw.ann_f_gg_23,
                    R.raw.ann_f_gg_24, R.raw.ann_f_gg_25, R.raw.ann_f_gg_26, R.raw.ann_f_gg_27,
                    R.raw.ann_f_gg_28, R.raw.ann_f_gg_29, R.raw.ann_f_gg_30, R.raw.ann_f_gg_31,
                    R.raw.ann_f_gg_32, R.raw.ann_f_gg_33, R.raw.ann_f_gg_34, R.raw.ann_f_gg_35,
                    R.raw.ann_f_gg_36, R.raw.ann_f_gg_37, R.raw.ann_f_gg_38, R.raw.ann_f_gg_39,
                    R.raw.ann_f_gg_40, R.raw.ann_f_gg_41, R.raw.ann_f_gg_42, R.raw.ann_f_gg_43,
                    R.raw.ann_f_gg_44, R.raw.ann_f_gg_45, R.raw.ann_f_gg_46, R.raw.ann_f_gg_47,
                    R.raw.ann_f_gg_48,
                    R.raw.ann_f_gg_49, R.raw.ann_f_gg_50, R.raw.ann_f_gg_51, R.raw.ann_f_gg_52,
                    R.raw.ann_f_gg_53, R.raw.ann_f_gg_54, R.raw.ann_f_gg_55, R.raw.ann_f_gg_56,
                    R.raw.ann_f_gg_57, R.raw.ann_f_gg_58, R.raw.ann_f_gg_59, R.raw.ann_f_gg_60,
                    R.raw.ann_f_gg_61, R.raw.ann_f_gg_62, R.raw.ann_f_gg_63,
                    R.raw.ann_f_gg_64, R.raw.ann_f_gg_65, R.raw.ann_f_gg_66, R.raw.ann_f_gg_67,
                    R.raw.ann_f_gg_68, R.raw.ann_f_gg_69, R.raw.ann_f_gg_70, R.raw.ann_f_gg_71,
                    R.raw.ann_f_gg_72, R.raw.ann_f_gg_73, R.raw.ann_f_gg_74,
                    R.raw.ann_f_gg_75, R.raw.ann_f_gg_76, R.raw.ann_f_gg_77, R.raw.ann_f_gg_78
            },
            {
                    R.raw.ann_f_gl_0,  R.raw.ann_f_gl_1,  R.raw.ann_f_gl_2,  R.raw.ann_f_gl_3,
                    R.raw.ann_f_gl_4,  R.raw.ann_f_gl_5,  R.raw.ann_f_gl_6,  R.raw.ann_f_gl_7,
                    R.raw.ann_f_gl_8,  R.raw.ann_f_gl_9,  R.raw.ann_f_gl_10, R.raw.ann_f_gl_11,
                    R.raw.ann_f_gl_12, R.raw.ann_f_gl_13, R.raw.ann_f_gl_14, R.raw.ann_f_gl_15,
                    R.raw.ann_f_gl_16, R.raw.ann_f_gl_17, R.raw.ann_f_gl_18, R.raw.ann_f_gl_19,
                    R.raw.ann_f_gl_20, R.raw.ann_f_gl_21, R.raw.ann_f_gl_22, R.raw.ann_f_gl_23,
                    R.raw.ann_f_gl_24, R.raw.ann_f_gl_25, R.raw.ann_f_gl_26, R.raw.ann_f_gl_27,
                    R.raw.ann_f_gl_28, R.raw.ann_f_gl_29, R.raw.ann_f_gl_30, R.raw.ann_f_gl_31,
                    R.raw.ann_f_gl_32, R.raw.ann_f_gl_33, R.raw.ann_f_gl_34, R.raw.ann_f_gl_35,
                    R.raw.ann_f_gl_36, R.raw.ann_f_gl_37, R.raw.ann_f_gl_38, R.raw.ann_f_gl_39,
                    R.raw.ann_f_gl_40, R.raw.ann_f_gl_41, R.raw.ann_f_gl_42, R.raw.ann_f_gl_43,
                    R.raw.ann_f_gl_44, R.raw.ann_f_gl_45, R.raw.ann_f_gl_46, R.raw.ann_f_gl_47,
                    R.raw.ann_f_gl_48,
                    R.raw.ann_f_gl_49, R.raw.ann_f_gl_50, R.raw.ann_f_gl_51, R.raw.ann_f_gl_52,
                    R.raw.ann_f_gl_53, R.raw.ann_f_gl_54, R.raw.ann_f_gl_55, R.raw.ann_f_gl_56,
                    R.raw.ann_f_gl_57, R.raw.ann_f_gl_58, R.raw.ann_f_gl_59, R.raw.ann_f_gl_60,
                    R.raw.ann_f_gl_61, R.raw.ann_f_gl_62, R.raw.ann_f_gl_63,
                    R.raw.ann_f_gl_64, R.raw.ann_f_gl_65, R.raw.ann_f_gl_66, R.raw.ann_f_gl_67,
                    R.raw.ann_f_gl_68, R.raw.ann_f_gl_69, R.raw.ann_f_gl_70, R.raw.ann_f_gl_71,
                    R.raw.ann_f_gl_72, R.raw.ann_f_gl_73, R.raw.ann_f_gl_74
            },
            {
                    R.raw.ann_f_brk_0,  R.raw.ann_f_brk_1,  R.raw.ann_f_brk_2,  R.raw.ann_f_brk_3,
                    R.raw.ann_f_brk_4,  R.raw.ann_f_brk_5,  R.raw.ann_f_brk_6,  R.raw.ann_f_brk_7,
                    R.raw.ann_f_brk_8,  R.raw.ann_f_brk_9,  R.raw.ann_f_brk_10, R.raw.ann_f_brk_11,
                    R.raw.ann_f_brk_12, R.raw.ann_f_brk_13, R.raw.ann_f_brk_14, R.raw.ann_f_brk_15,
                    R.raw.ann_f_brk_16, R.raw.ann_f_brk_17, R.raw.ann_f_brk_18,
                    R.raw.ann_f_brk_19, R.raw.ann_f_brk_20, R.raw.ann_f_brk_21, R.raw.ann_f_brk_22,
                    R.raw.ann_f_brk_23, R.raw.ann_f_brk_24, R.raw.ann_f_brk_25,
                    R.raw.ann_f_brk_26, R.raw.ann_f_brk_27, R.raw.ann_f_brk_28, R.raw.ann_f_brk_29,
                    R.raw.ann_f_brk_30, R.raw.ann_f_brk_31, R.raw.ann_f_brk_32, R.raw.ann_f_brk_33,
                    R.raw.ann_f_brk_34, R.raw.ann_f_brk_35, R.raw.ann_f_brk_36, R.raw.ann_f_brk_37,
                    R.raw.ann_f_brk_38, R.raw.ann_f_brk_39, R.raw.ann_f_brk_40, R.raw.ann_f_brk_41,
                    R.raw.ann_f_brk_42, R.raw.ann_f_brk_43, R.raw.ann_f_brk_44, R.raw.ann_f_brk_45,
                    R.raw.ann_f_brk_46, R.raw.ann_f_brk_47, R.raw.ann_f_brk_48, R.raw.ann_f_brk_49,
                    R.raw.ann_f_brk_50,
                    R.raw.ann_f_brk_51, R.raw.ann_f_brk_52, R.raw.ann_f_brk_53, R.raw.ann_f_brk_54,
                    R.raw.ann_f_brk_55, R.raw.ann_f_brk_56, R.raw.ann_f_brk_57, R.raw.ann_f_brk_58,
                    R.raw.ann_f_brk_59, R.raw.ann_f_brk_60, R.raw.ann_f_brk_61, R.raw.ann_f_brk_62,
                    R.raw.ann_f_brk_63, R.raw.ann_f_brk_64, R.raw.ann_f_brk_65,
                    R.raw.ann_f_brk_66, R.raw.ann_f_brk_67, R.raw.ann_f_brk_68, R.raw.ann_f_brk_69,
                    R.raw.ann_f_brk_70, R.raw.ann_f_brk_71, R.raw.ann_f_brk_72, R.raw.ann_f_brk_73,
                    R.raw.ann_f_brk_74, R.raw.ann_f_brk_75, R.raw.ann_f_brk_76, R.raw.ann_f_brk_77,
                    R.raw.ann_f_brk_78
            }
    };

    private static final int[][] MALE_BANK = {
            {
                    R.raw.ann_m_start_0,  R.raw.ann_m_start_1,  R.raw.ann_m_start_2,  R.raw.ann_m_start_3,
                    R.raw.ann_m_start_4,  R.raw.ann_m_start_5,  R.raw.ann_m_start_6,  R.raw.ann_m_start_7,
                    R.raw.ann_m_start_8,  R.raw.ann_m_start_9,  R.raw.ann_m_start_10, R.raw.ann_m_start_11,
                    R.raw.ann_m_start_12, R.raw.ann_m_start_13, R.raw.ann_m_start_14, R.raw.ann_m_start_15,
                    R.raw.ann_m_start_16, R.raw.ann_m_start_17, R.raw.ann_m_start_18,
                    R.raw.ann_m_start_19, R.raw.ann_m_start_20, R.raw.ann_m_start_21, R.raw.ann_m_start_22,
                    R.raw.ann_m_start_23, R.raw.ann_m_start_24, R.raw.ann_m_start_25,
                    R.raw.ann_m_start_26, R.raw.ann_m_start_27, R.raw.ann_m_start_28, R.raw.ann_m_start_29,
                    R.raw.ann_m_start_30, R.raw.ann_m_start_31, R.raw.ann_m_start_32, R.raw.ann_m_start_33,
                    R.raw.ann_m_start_34, R.raw.ann_m_start_35, R.raw.ann_m_start_36, R.raw.ann_m_start_37,
                    R.raw.ann_m_start_38, R.raw.ann_m_start_39, R.raw.ann_m_start_40, R.raw.ann_m_start_41,
                    R.raw.ann_m_start_42, R.raw.ann_m_start_43, R.raw.ann_m_start_44, R.raw.ann_m_start_45,
                    R.raw.ann_m_start_46, R.raw.ann_m_start_47, R.raw.ann_m_start_48, R.raw.ann_m_start_49,
                    R.raw.ann_m_start_50,
                    R.raw.ann_m_start_51, R.raw.ann_m_start_52, R.raw.ann_m_start_53, R.raw.ann_m_start_54,
                    R.raw.ann_m_start_55, R.raw.ann_m_start_56, R.raw.ann_m_start_57, R.raw.ann_m_start_58,
                    R.raw.ann_m_start_59, R.raw.ann_m_start_60, R.raw.ann_m_start_61, R.raw.ann_m_start_62,
                    R.raw.ann_m_start_63, R.raw.ann_m_start_64, R.raw.ann_m_start_65,
                    R.raw.ann_m_start_66, R.raw.ann_m_start_67, R.raw.ann_m_start_68, R.raw.ann_m_start_69,
                    R.raw.ann_m_start_70, R.raw.ann_m_start_71, R.raw.ann_m_start_72, R.raw.ann_m_start_73,
                    R.raw.ann_m_start_74, R.raw.ann_m_start_75, R.raw.ann_m_start_76
            },
            {
                    R.raw.ann_m_cmid_0,  R.raw.ann_m_cmid_1,  R.raw.ann_m_cmid_2,  R.raw.ann_m_cmid_3,  R.raw.ann_m_cmid_4,
                    R.raw.ann_m_cmid_5,  R.raw.ann_m_cmid_6,  R.raw.ann_m_cmid_7,  R.raw.ann_m_cmid_8,  R.raw.ann_m_cmid_9,
                    R.raw.ann_m_cmid_10, R.raw.ann_m_cmid_11, R.raw.ann_m_cmid_12, R.raw.ann_m_cmid_13, R.raw.ann_m_cmid_14,
                    R.raw.ann_m_cmid_15, R.raw.ann_m_cmid_16, R.raw.ann_m_cmid_17,
                    R.raw.ann_m_cmid_18, R.raw.ann_m_cmid_19, R.raw.ann_m_cmid_20, R.raw.ann_m_cmid_21,
                    R.raw.ann_m_cmid_22, R.raw.ann_m_cmid_23, R.raw.ann_m_cmid_24,
                    R.raw.ann_m_cmid_25, R.raw.ann_m_cmid_26, R.raw.ann_m_cmid_27, R.raw.ann_m_cmid_28,
                    R.raw.ann_m_cmid_29, R.raw.ann_m_cmid_30, R.raw.ann_m_cmid_31, R.raw.ann_m_cmid_32,
                    R.raw.ann_m_cmid_33, R.raw.ann_m_cmid_34, R.raw.ann_m_cmid_35, R.raw.ann_m_cmid_36,
                    R.raw.ann_m_cmid_37, R.raw.ann_m_cmid_38, R.raw.ann_m_cmid_39, R.raw.ann_m_cmid_40,
                    R.raw.ann_m_cmid_41, R.raw.ann_m_cmid_42, R.raw.ann_m_cmid_43, R.raw.ann_m_cmid_44,
                    R.raw.ann_m_cmid_45, R.raw.ann_m_cmid_46, R.raw.ann_m_cmid_47, R.raw.ann_m_cmid_48,
                    R.raw.ann_m_cmid_49,
                    R.raw.ann_m_cmid_50, R.raw.ann_m_cmid_51, R.raw.ann_m_cmid_52, R.raw.ann_m_cmid_53,
                    R.raw.ann_m_cmid_54, R.raw.ann_m_cmid_55, R.raw.ann_m_cmid_56, R.raw.ann_m_cmid_57,
                    R.raw.ann_m_cmid_58, R.raw.ann_m_cmid_59, R.raw.ann_m_cmid_60, R.raw.ann_m_cmid_61,
                    R.raw.ann_m_cmid_62, R.raw.ann_m_cmid_63, R.raw.ann_m_cmid_64,
                    R.raw.ann_m_cmid_65, R.raw.ann_m_cmid_66, R.raw.ann_m_cmid_67, R.raw.ann_m_cmid_68,
                    R.raw.ann_m_cmid_69, R.raw.ann_m_cmid_70, R.raw.ann_m_cmid_71, R.raw.ann_m_cmid_72,
                    R.raw.ann_m_cmid_73, R.raw.ann_m_cmid_74, R.raw.ann_m_cmid_75, R.raw.ann_m_cmid_76,
                    R.raw.ann_m_cmid_77,
                    R.raw.ann_m_cmid_78, R.raw.ann_m_cmid_79, R.raw.ann_m_cmid_80, R.raw.ann_m_cmid_81,
                    R.raw.ann_m_cmid_82, R.raw.ann_m_cmid_83, R.raw.ann_m_cmid_84, R.raw.ann_m_cmid_85,
                    R.raw.ann_m_cmid_86, R.raw.ann_m_cmid_87, R.raw.ann_m_cmid_88, R.raw.ann_m_cmid_89,
                    R.raw.ann_m_cmid_90, R.raw.ann_m_cmid_91, R.raw.ann_m_cmid_92, R.raw.ann_m_cmid_93,
                    R.raw.ann_m_cmid_94, R.raw.ann_m_cmid_95, R.raw.ann_m_cmid_96, R.raw.ann_m_cmid_97,
                    R.raw.ann_m_cmid_98
            },
            {
                    R.raw.ann_m_cbig_0,  R.raw.ann_m_cbig_1,  R.raw.ann_m_cbig_2,  R.raw.ann_m_cbig_3,  R.raw.ann_m_cbig_4,
                    R.raw.ann_m_cbig_5,  R.raw.ann_m_cbig_6,  R.raw.ann_m_cbig_7,  R.raw.ann_m_cbig_8,  R.raw.ann_m_cbig_9,
                    R.raw.ann_m_cbig_10, R.raw.ann_m_cbig_11, R.raw.ann_m_cbig_12, R.raw.ann_m_cbig_13, R.raw.ann_m_cbig_14,
                    R.raw.ann_m_cbig_15, R.raw.ann_m_cbig_16, R.raw.ann_m_cbig_17,
                    R.raw.ann_m_cbig_18, R.raw.ann_m_cbig_19, R.raw.ann_m_cbig_20, R.raw.ann_m_cbig_21,
                    R.raw.ann_m_cbig_22, R.raw.ann_m_cbig_23, R.raw.ann_m_cbig_24,
                    R.raw.ann_m_cbig_25, R.raw.ann_m_cbig_26, R.raw.ann_m_cbig_27, R.raw.ann_m_cbig_28,
                    R.raw.ann_m_cbig_29, R.raw.ann_m_cbig_30, R.raw.ann_m_cbig_31, R.raw.ann_m_cbig_32,
                    R.raw.ann_m_cbig_33, R.raw.ann_m_cbig_34, R.raw.ann_m_cbig_35, R.raw.ann_m_cbig_36,
                    R.raw.ann_m_cbig_37, R.raw.ann_m_cbig_38, R.raw.ann_m_cbig_39, R.raw.ann_m_cbig_40,
                    R.raw.ann_m_cbig_41, R.raw.ann_m_cbig_42, R.raw.ann_m_cbig_43, R.raw.ann_m_cbig_44,
                    R.raw.ann_m_cbig_45, R.raw.ann_m_cbig_46, R.raw.ann_m_cbig_47, R.raw.ann_m_cbig_48,
                    R.raw.ann_m_cbig_49,
                    R.raw.ann_m_cbig_50, R.raw.ann_m_cbig_51, R.raw.ann_m_cbig_52, R.raw.ann_m_cbig_53,
                    R.raw.ann_m_cbig_54, R.raw.ann_m_cbig_55, R.raw.ann_m_cbig_56, R.raw.ann_m_cbig_57,
                    R.raw.ann_m_cbig_58, R.raw.ann_m_cbig_59, R.raw.ann_m_cbig_60, R.raw.ann_m_cbig_61,
                    R.raw.ann_m_cbig_62, R.raw.ann_m_cbig_63, R.raw.ann_m_cbig_64, R.raw.ann_m_cbig_65,
                    R.raw.ann_m_cbig_66, R.raw.ann_m_cbig_67, R.raw.ann_m_cbig_68, R.raw.ann_m_cbig_69,
                    R.raw.ann_m_cbig_70, R.raw.ann_m_cbig_71, R.raw.ann_m_cbig_72, R.raw.ann_m_cbig_73,
                    R.raw.ann_m_cbig_74, R.raw.ann_m_cbig_75, R.raw.ann_m_cbig_76, R.raw.ann_m_cbig_77,
                    R.raw.ann_m_cbig_78,
                    R.raw.ann_m_cbig_79, R.raw.ann_m_cbig_80, R.raw.ann_m_cbig_81, R.raw.ann_m_cbig_82,
                    R.raw.ann_m_cbig_83, R.raw.ann_m_cbig_84, R.raw.ann_m_cbig_85, R.raw.ann_m_cbig_86,
                    R.raw.ann_m_cbig_87, R.raw.ann_m_cbig_88, R.raw.ann_m_cbig_89, R.raw.ann_m_cbig_90,
                    R.raw.ann_m_cbig_91, R.raw.ann_m_cbig_92, R.raw.ann_m_cbig_93, R.raw.ann_m_cbig_94,
                    R.raw.ann_m_cbig_95
            },
            {
                    R.raw.ann_m_rec_0,  R.raw.ann_m_rec_1,  R.raw.ann_m_rec_2,  R.raw.ann_m_rec_3,
                    R.raw.ann_m_rec_4,  R.raw.ann_m_rec_5,  R.raw.ann_m_rec_6,  R.raw.ann_m_rec_7,
                    R.raw.ann_m_rec_8,  R.raw.ann_m_rec_9,  R.raw.ann_m_rec_10, R.raw.ann_m_rec_11,
                    R.raw.ann_m_rec_12, R.raw.ann_m_rec_13, R.raw.ann_m_rec_14, R.raw.ann_m_rec_15,
                    R.raw.ann_m_rec_16, R.raw.ann_m_rec_17, R.raw.ann_m_rec_18, R.raw.ann_m_rec_19,
                    R.raw.ann_m_rec_20, R.raw.ann_m_rec_21, R.raw.ann_m_rec_22, R.raw.ann_m_rec_23,
                    R.raw.ann_m_rec_24, R.raw.ann_m_rec_25, R.raw.ann_m_rec_26, R.raw.ann_m_rec_27,
                    R.raw.ann_m_rec_28, R.raw.ann_m_rec_29, R.raw.ann_m_rec_30, R.raw.ann_m_rec_31,
                    R.raw.ann_m_rec_32, R.raw.ann_m_rec_33, R.raw.ann_m_rec_34, R.raw.ann_m_rec_35,
                    R.raw.ann_m_rec_36, R.raw.ann_m_rec_37, R.raw.ann_m_rec_38, R.raw.ann_m_rec_39,
                    R.raw.ann_m_rec_40, R.raw.ann_m_rec_41, R.raw.ann_m_rec_42, R.raw.ann_m_rec_43,
                    R.raw.ann_m_rec_44, R.raw.ann_m_rec_45, R.raw.ann_m_rec_46, R.raw.ann_m_rec_47,
                    R.raw.ann_m_rec_48,
                    R.raw.ann_m_rec_49, R.raw.ann_m_rec_50, R.raw.ann_m_rec_51, R.raw.ann_m_rec_52,
                    R.raw.ann_m_rec_53, R.raw.ann_m_rec_54, R.raw.ann_m_rec_55, R.raw.ann_m_rec_56,
                    R.raw.ann_m_rec_57, R.raw.ann_m_rec_58, R.raw.ann_m_rec_59, R.raw.ann_m_rec_60,
                    R.raw.ann_m_rec_61, R.raw.ann_m_rec_62, R.raw.ann_m_rec_63,
                    R.raw.ann_m_rec_64, R.raw.ann_m_rec_65, R.raw.ann_m_rec_66, R.raw.ann_m_rec_67,
                    R.raw.ann_m_rec_68, R.raw.ann_m_rec_69, R.raw.ann_m_rec_70, R.raw.ann_m_rec_71,
                    R.raw.ann_m_rec_72, R.raw.ann_m_rec_73, R.raw.ann_m_rec_74,
                    R.raw.ann_m_rec_75, R.raw.ann_m_rec_76, R.raw.ann_m_rec_77, R.raw.ann_m_rec_78,
                    R.raw.ann_m_rec_79, R.raw.ann_m_rec_80
            },
            {
                    R.raw.ann_m_gs_0,  R.raw.ann_m_gs_1,  R.raw.ann_m_gs_2,  R.raw.ann_m_gs_3,  R.raw.ann_m_gs_4,
                    R.raw.ann_m_gs_5,  R.raw.ann_m_gs_6,  R.raw.ann_m_gs_7,  R.raw.ann_m_gs_8,  R.raw.ann_m_gs_9,
                    R.raw.ann_m_gs_10, R.raw.ann_m_gs_11, R.raw.ann_m_gs_12, R.raw.ann_m_gs_13, R.raw.ann_m_gs_14,
                    R.raw.ann_m_gs_15, R.raw.ann_m_gs_16, R.raw.ann_m_gs_17,
                    R.raw.ann_m_gs_18, R.raw.ann_m_gs_19, R.raw.ann_m_gs_20, R.raw.ann_m_gs_21,
                    R.raw.ann_m_gs_22, R.raw.ann_m_gs_23, R.raw.ann_m_gs_24,
                    R.raw.ann_m_gs_25, R.raw.ann_m_gs_26, R.raw.ann_m_gs_27, R.raw.ann_m_gs_28,
                    R.raw.ann_m_gs_29, R.raw.ann_m_gs_30, R.raw.ann_m_gs_31, R.raw.ann_m_gs_32,
                    R.raw.ann_m_gs_33, R.raw.ann_m_gs_34, R.raw.ann_m_gs_35, R.raw.ann_m_gs_36,
                    R.raw.ann_m_gs_37, R.raw.ann_m_gs_38, R.raw.ann_m_gs_39, R.raw.ann_m_gs_40,
                    R.raw.ann_m_gs_41, R.raw.ann_m_gs_42, R.raw.ann_m_gs_43, R.raw.ann_m_gs_44,
                    R.raw.ann_m_gs_45, R.raw.ann_m_gs_46, R.raw.ann_m_gs_47, R.raw.ann_m_gs_48,
                    R.raw.ann_m_gs_49,
                    R.raw.ann_m_gs_50, R.raw.ann_m_gs_51, R.raw.ann_m_gs_52, R.raw.ann_m_gs_53,
                    R.raw.ann_m_gs_54, R.raw.ann_m_gs_55, R.raw.ann_m_gs_56, R.raw.ann_m_gs_57,
                    R.raw.ann_m_gs_58, R.raw.ann_m_gs_59, R.raw.ann_m_gs_60, R.raw.ann_m_gs_61,
                    R.raw.ann_m_gs_62, R.raw.ann_m_gs_63, R.raw.ann_m_gs_64,
                    R.raw.ann_m_gs_65, R.raw.ann_m_gs_66, R.raw.ann_m_gs_67, R.raw.ann_m_gs_68,
                    R.raw.ann_m_gs_69, R.raw.ann_m_gs_70, R.raw.ann_m_gs_71, R.raw.ann_m_gs_72,
                    R.raw.ann_m_gs_73, R.raw.ann_m_gs_74, R.raw.ann_m_gs_75, R.raw.ann_m_gs_76,
                    R.raw.ann_m_gs_77,
                    R.raw.ann_m_gs_78, R.raw.ann_m_gs_79, R.raw.ann_m_gs_80, R.raw.ann_m_gs_81
            },
            {
                    R.raw.ann_m_gg_0,  R.raw.ann_m_gg_1,  R.raw.ann_m_gg_2,  R.raw.ann_m_gg_3,
                    R.raw.ann_m_gg_4,  R.raw.ann_m_gg_5,  R.raw.ann_m_gg_6,  R.raw.ann_m_gg_7,
                    R.raw.ann_m_gg_8,  R.raw.ann_m_gg_9,  R.raw.ann_m_gg_10, R.raw.ann_m_gg_11,
                    R.raw.ann_m_gg_12, R.raw.ann_m_gg_13, R.raw.ann_m_gg_14, R.raw.ann_m_gg_15,
                    R.raw.ann_m_gg_16, R.raw.ann_m_gg_17, R.raw.ann_m_gg_18, R.raw.ann_m_gg_19,
                    R.raw.ann_m_gg_20, R.raw.ann_m_gg_21, R.raw.ann_m_gg_22, R.raw.ann_m_gg_23,
                    R.raw.ann_m_gg_24, R.raw.ann_m_gg_25, R.raw.ann_m_gg_26, R.raw.ann_m_gg_27,
                    R.raw.ann_m_gg_28, R.raw.ann_m_gg_29, R.raw.ann_m_gg_30, R.raw.ann_m_gg_31,
                    R.raw.ann_m_gg_32, R.raw.ann_m_gg_33, R.raw.ann_m_gg_34, R.raw.ann_m_gg_35,
                    R.raw.ann_m_gg_36, R.raw.ann_m_gg_37, R.raw.ann_m_gg_38, R.raw.ann_m_gg_39,
                    R.raw.ann_m_gg_40, R.raw.ann_m_gg_41, R.raw.ann_m_gg_42, R.raw.ann_m_gg_43,
                    R.raw.ann_m_gg_44, R.raw.ann_m_gg_45, R.raw.ann_m_gg_46, R.raw.ann_m_gg_47,
                    R.raw.ann_m_gg_48,
                    R.raw.ann_m_gg_49, R.raw.ann_m_gg_50, R.raw.ann_m_gg_51, R.raw.ann_m_gg_52,
                    R.raw.ann_m_gg_53, R.raw.ann_m_gg_54, R.raw.ann_m_gg_55, R.raw.ann_m_gg_56,
                    R.raw.ann_m_gg_57, R.raw.ann_m_gg_58, R.raw.ann_m_gg_59, R.raw.ann_m_gg_60,
                    R.raw.ann_m_gg_61, R.raw.ann_m_gg_62, R.raw.ann_m_gg_63,
                    R.raw.ann_m_gg_64, R.raw.ann_m_gg_65, R.raw.ann_m_gg_66, R.raw.ann_m_gg_67,
                    R.raw.ann_m_gg_68, R.raw.ann_m_gg_69, R.raw.ann_m_gg_70, R.raw.ann_m_gg_71,
                    R.raw.ann_m_gg_72, R.raw.ann_m_gg_73, R.raw.ann_m_gg_74,
                    R.raw.ann_m_gg_75, R.raw.ann_m_gg_76, R.raw.ann_m_gg_77, R.raw.ann_m_gg_78
            },
            {
                    R.raw.ann_m_gl_0,  R.raw.ann_m_gl_1,  R.raw.ann_m_gl_2,  R.raw.ann_m_gl_3,
                    R.raw.ann_m_gl_4,  R.raw.ann_m_gl_5,  R.raw.ann_m_gl_6,  R.raw.ann_m_gl_7,
                    R.raw.ann_m_gl_8,  R.raw.ann_m_gl_9,  R.raw.ann_m_gl_10, R.raw.ann_m_gl_11,
                    R.raw.ann_m_gl_12, R.raw.ann_m_gl_13, R.raw.ann_m_gl_14, R.raw.ann_m_gl_15,
                    R.raw.ann_m_gl_16, R.raw.ann_m_gl_17, R.raw.ann_m_gl_18, R.raw.ann_m_gl_19,
                    R.raw.ann_m_gl_20, R.raw.ann_m_gl_21, R.raw.ann_m_gl_22, R.raw.ann_m_gl_23,
                    R.raw.ann_m_gl_24, R.raw.ann_m_gl_25, R.raw.ann_m_gl_26, R.raw.ann_m_gl_27,
                    R.raw.ann_m_gl_28, R.raw.ann_m_gl_29, R.raw.ann_m_gl_30, R.raw.ann_m_gl_31,
                    R.raw.ann_m_gl_32, R.raw.ann_m_gl_33, R.raw.ann_m_gl_34, R.raw.ann_m_gl_35,
                    R.raw.ann_m_gl_36, R.raw.ann_m_gl_37, R.raw.ann_m_gl_38, R.raw.ann_m_gl_39,
                    R.raw.ann_m_gl_40, R.raw.ann_m_gl_41, R.raw.ann_m_gl_42, R.raw.ann_m_gl_43,
                    R.raw.ann_m_gl_44, R.raw.ann_m_gl_45, R.raw.ann_m_gl_46, R.raw.ann_m_gl_47,
                    R.raw.ann_m_gl_48,
                    R.raw.ann_m_gl_49, R.raw.ann_m_gl_50, R.raw.ann_m_gl_51, R.raw.ann_m_gl_52,
                    R.raw.ann_m_gl_53, R.raw.ann_m_gl_54, R.raw.ann_m_gl_55, R.raw.ann_m_gl_56,
                    R.raw.ann_m_gl_57, R.raw.ann_m_gl_58, R.raw.ann_m_gl_59, R.raw.ann_m_gl_60,
                    R.raw.ann_m_gl_61, R.raw.ann_m_gl_62, R.raw.ann_m_gl_63,
                    R.raw.ann_m_gl_64, R.raw.ann_m_gl_65, R.raw.ann_m_gl_66, R.raw.ann_m_gl_67,
                    R.raw.ann_m_gl_68, R.raw.ann_m_gl_69, R.raw.ann_m_gl_70, R.raw.ann_m_gl_71,
                    R.raw.ann_m_gl_72, R.raw.ann_m_gl_73, R.raw.ann_m_gl_74
            },
            {
                    R.raw.ann_m_brk_0,  R.raw.ann_m_brk_1,  R.raw.ann_m_brk_2,  R.raw.ann_m_brk_3,
                    R.raw.ann_m_brk_4,  R.raw.ann_m_brk_5,  R.raw.ann_m_brk_6,  R.raw.ann_m_brk_7,
                    R.raw.ann_m_brk_8,  R.raw.ann_m_brk_9,  R.raw.ann_m_brk_10, R.raw.ann_m_brk_11,
                    R.raw.ann_m_brk_12, R.raw.ann_m_brk_13, R.raw.ann_m_brk_14, R.raw.ann_m_brk_15,
                    R.raw.ann_m_brk_16, R.raw.ann_m_brk_17, R.raw.ann_m_brk_18,
                    R.raw.ann_m_brk_19, R.raw.ann_m_brk_20, R.raw.ann_m_brk_21, R.raw.ann_m_brk_22,
                    R.raw.ann_m_brk_23, R.raw.ann_m_brk_24, R.raw.ann_m_brk_25,
                    R.raw.ann_m_brk_26, R.raw.ann_m_brk_27, R.raw.ann_m_brk_28, R.raw.ann_m_brk_29,
                    R.raw.ann_m_brk_30, R.raw.ann_m_brk_31, R.raw.ann_m_brk_32, R.raw.ann_m_brk_33,
                    R.raw.ann_m_brk_34, R.raw.ann_m_brk_35, R.raw.ann_m_brk_36, R.raw.ann_m_brk_37,
                    R.raw.ann_m_brk_38, R.raw.ann_m_brk_39, R.raw.ann_m_brk_40, R.raw.ann_m_brk_41,
                    R.raw.ann_m_brk_42, R.raw.ann_m_brk_43, R.raw.ann_m_brk_44, R.raw.ann_m_brk_45,
                    R.raw.ann_m_brk_46, R.raw.ann_m_brk_47, R.raw.ann_m_brk_48, R.raw.ann_m_brk_49,
                    R.raw.ann_m_brk_50,
                    R.raw.ann_m_brk_51, R.raw.ann_m_brk_52, R.raw.ann_m_brk_53, R.raw.ann_m_brk_54,
                    R.raw.ann_m_brk_55, R.raw.ann_m_brk_56, R.raw.ann_m_brk_57, R.raw.ann_m_brk_58,
                    R.raw.ann_m_brk_59, R.raw.ann_m_brk_60, R.raw.ann_m_brk_61, R.raw.ann_m_brk_62,
                    R.raw.ann_m_brk_63, R.raw.ann_m_brk_64, R.raw.ann_m_brk_65,
                    R.raw.ann_m_brk_66, R.raw.ann_m_brk_67, R.raw.ann_m_brk_68, R.raw.ann_m_brk_69,
                    R.raw.ann_m_brk_70, R.raw.ann_m_brk_71, R.raw.ann_m_brk_72, R.raw.ann_m_brk_73,
                    R.raw.ann_m_brk_74, R.raw.ann_m_brk_75, R.raw.ann_m_brk_76, R.raw.ann_m_brk_77,
                    R.raw.ann_m_brk_78
            }
    };

    private static final int CHAR_COUNT = CharacterModel.PRESET_NAMES.length;
    private static final int CHAR_LINES = 40;
    // Quadrupled character-specific pool (40 lines per character -> 4x variety while keeping existing 0..9 filenames intact!):
    private static final int[][] CHAR_MOOD_INDICES = {
            {0, 1, 10, 11, 12, 13, 14, 15},                                               // group 0: START (8 lines)
            {2, 3, 4, 5, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27},                 // group 1: COMBO HYPE / RECOVERY (16 lines)
            {6, 7, 28, 29, 30, 31, 32, 33},                                               // group 2: GOOD / S-RANK RESULTS (8 lines)
            {8, 9, 34, 35, 36, 37, 38, 39}                                                // group 3: COMBO BREAK / LOW GRADE (8 lines)
    };

    private Context appCtx;
    private MediaPlayer player;
    private boolean speaking = false;
    private boolean muted = false;
    private float volume = 0.95f;
    private long lastSpokenMs = 0L;
    private long lastCharSpokenMs = 0L;
    private int generalLinesSinceChar = 3;
    private final int[] lastIdx = new int[CAT_COUNT];
    private final int[][][] charBank = new int[2][CHAR_COUNT][CHAR_LINES];
    private final int[][] lastCharIdx = new int[CHAR_COUNT][4];
    private final int[][][] specialBank = new int[2][SPECIAL_CAT_COUNT][SPECIAL_LINES];
    private final int[] lastSpecialIdx = new int[SPECIAL_CAT_COUNT];
    private final Random rng = new Random();

    public void init(Context ctx) {
        this.appCtx = ctx.getApplicationContext();
        for (int i = 0; i < CAT_COUNT; i++) lastIdx[i] = -1;
        for (int s = 0; s < SPECIAL_CAT_COUNT; s++) lastSpecialIdx[s] = -1;
        for (int c = 0; c < CHAR_COUNT; c++) {
            for (int g = 0; g < 4; g++) lastCharIdx[c][g] = -1;
        }
        String pkg = this.appCtx.getPackageName();
        android.content.res.Resources res = this.appCtx.getResources();
        for (int v = 0; v < 2; v++) {
            String vp = (v == 1) ? "m" : "f";
            for (int c = 0; c < CHAR_COUNT; c++) {
                for (int l = 0; l < CHAR_LINES; l++) {
                    charBank[v][c][l] = res.getIdentifier("ann_" + vp + "_c" + c + "_" + l, "raw", pkg);
                }
            }
            for (int s = 0; s < SPECIAL_CAT_COUNT; s++) {
                String sp = SPECIAL_PREFIXES[s];
                for (int l = 0; l < SPECIAL_LINES; l++) {
                    specialBank[v][s][l] = res.getIdentifier("ann_" + vp + "_" + sp + "_" + l, "raw", pkg);
                }
            }
        }
    }

    public synchronized void setMuted(boolean m) {
        this.muted = m;
        if (m) stop();
    }

    public synchronized void setVolume(float v) {
        this.volume = Math.max(0f, Math.min(1f, v));
        if (player != null) {
            try {
                float gv = muted ? 0f : volume;
                player.setVolume(gv, gv);
            } catch (Throwable ignored) {}
        }
    }

    /**
     * Speaks a random non-repeating voice line from the requested category.
     * @param category CAT_* constant
     * @param enabled  whether announcer is enabled in GameState
     * @param female   true = Female voice, false = Male voice
     * @param priority true = interrupt any current line immediately (Start, Results, Preview);
     *                 false = skip if currently speaking or within 5.5s cooldown (Combo hype)
     */
    public synchronized void speak(int category, boolean enabled, boolean female, boolean priority) {
        speak(category, enabled, female ? GameState.VOICE_FEMALE : GameState.VOICE_MALE, priority, -1);
    }

    /**
     * Speaks a random non-repeating voice line from the requested category & voice bank.
     * @param voiceMode 0 = Female, 1 = Male
     */
    public synchronized void speak(int category, boolean enabled, int voiceMode, boolean priority) {
        speak(category, enabled, voiceMode, priority, -1);
    }

    /**
     * Speaks a random non-repeating line from the requested category & voice bank, blending in
     * character-specific commentary when an active dancer preset (0..28) is provided.
     */
    public synchronized boolean speak(int category, boolean enabled, int voiceMode, boolean priority, int charPresetIdx) {
        if (!enabled || muted || appCtx == null) return false;
        if (category < 0 || category >= SPECIAL_CAT_BASE + SPECIAL_CAT_COUNT) return false;

        long now = System.currentTimeMillis();
        if (!priority) {
            if (speaking) return false;
            if (now - lastSpokenMs < 5500L) return false;
        }

        int vIdx = (voiceMode == GameState.VOICE_MALE) ? 1 : 0;

        // Handle Rare Special-Case Scenario Pools (Perfect Streak, Miss Streak, Full Combo, Clutch Save, New Record, High-Diff Slay, Final Stretch!)
        if (category >= SPECIAL_CAT_BASE) {
            int spIdx = category - SPECIAL_CAT_BASE;
            int[] avail = new int[SPECIAL_LINES];
            int availCount = 0;
            for (int i = 0; i < SPECIAL_LINES; i++) {
                if (specialBank[vIdx][spIdx][i] != 0) avail[availCount++] = i;
            }
            if (availCount > 0) {
                int pos = rng.nextInt(availCount);
                if (availCount > 1 && avail[pos] == lastSpecialIdx[spIdx]) {
                    pos = (pos + 1 + rng.nextInt(availCount - 1)) % availCount;
                }
                int pick = avail[pos];
                lastSpecialIdx[spIdx] = pick;
                lastSpokenMs = now;
                generalLinesSinceChar++;
                playRaw(specialBank[vIdx][spIdx][pick]);
                return true;
            }
            // Fallback cleanly to matching standard category if clips aren't loaded
            if (category == CAT_MISS_STREAK) category = CAT_COMBO_BREAK;
            else if (category == CAT_FULL_COMBO || category == CAT_NEW_RECORD) category = CAT_GRADE_S;
            else if (category == CAT_CLUTCH_SAVE) category = CAT_RECOVERY;
            else if (category == CAT_FINAL_STRETCH) category = CAT_COMBO_MID;
            else category = CAT_COMBO_BIG;
        }

        int[][] bank = (vIdx == 1) ? MALE_BANK : FEMALE_BANK;
        int[] pool = bank[category];
        if (pool == null || pool.length == 0) return false;

        // Mix character-specific lines proportionally into the general pool (~5-10% chance)
        // with a cooldown (at least 3 general lines & 30s between character callouts) so they stay rare & special!
        boolean charEligible = (charPresetIdx >= 0 && charPresetIdx < CHAR_COUNT)
                && generalLinesSinceChar >= 3
                && (now - lastCharSpokenMs >= 30000L);
        if (charEligible) {
            int moodGroup;
            if (category == CAT_START) {
                moodGroup = 0;
            } else if (category == CAT_COMBO_MID || category == CAT_COMBO_BIG || category == CAT_RECOVERY) {
                moodGroup = 1;
            } else if (category == CAT_GRADE_S || category == CAT_GRADE_GOOD) {
                moodGroup = 2;
            } else {
                moodGroup = 3;
            }
            int[] groupSlots = CHAR_MOOD_INDICES[moodGroup];
            // Collect available loaded resource slots for this character & mood group
            int availCount = 0;
            int[] avail = new int[groupSlots.length];
            for (int slotIdx : groupSlots) {
                if (slotIdx < CHAR_LINES && charBank[vIdx][charPresetIdx][slotIdx] != 0) {
                    avail[availCount++] = slotIdx;
                }
            }
            // Keep tasteful ~8-10% mix rate so quadrupling the pool adds 4x variety without spamming!
            float charChance = Math.min(0.10f, 0.085f);
            if (availCount > 0 && rng.nextFloat() < charChance) {
                int pos = rng.nextInt(availCount);
                if (availCount > 1 && avail[pos] == lastCharIdx[charPresetIdx][moodGroup]) {
                    pos = (pos + 1 + rng.nextInt(availCount - 1)) % availCount;
                }
                int pick = avail[pos];
                int resId = charBank[vIdx][charPresetIdx][pick];
                if (resId != 0) {
                    lastCharIdx[charPresetIdx][moodGroup] = pick;
                    lastSpokenMs = now;
                    lastCharSpokenMs = now;
                    generalLinesSinceChar = 0;
                    playRaw(resId);
                    return true;
                }
            }
        }

        int pick = rng.nextInt(pool.length);
        if (pool.length > 1 && pick == lastIdx[category]) {
            pick = (pick + 1 + rng.nextInt(pool.length - 1)) % pool.length;
        }
        lastIdx[category] = pick;
        lastSpokenMs = now;
        generalLinesSinceChar++;

        playRaw(pool[pick]);
        return true;
    }

    private void playRaw(int resId) {
        stop();
        AssetFileDescriptor afd = null;
        try {
            afd = appCtx.getResources().openRawResourceFd(resId);
            if (afd == null) return;
            MediaPlayer mp = new MediaPlayer();
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build());
            mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            afd = null;
            float gv = muted ? 0f : volume;
            mp.setVolume(gv, gv);
            mp.setOnCompletionListener(p -> {
                synchronized (AnnouncerEngine.this) {
                    speaking = false;
                    try { p.release(); } catch (Throwable ignored) {}
                    if (player == p) player = null;
                }
            });
            mp.setOnErrorListener((p, what, extra) -> {
                synchronized (AnnouncerEngine.this) {
                    speaking = false;
                    try { p.release(); } catch (Throwable ignored) {}
                    if (player == p) player = null;
                }
                return true;
            });
            mp.setOnPreparedListener(p -> {
                synchronized (AnnouncerEngine.this) {
                    if (player == p && !muted) {
                        try {
                            p.start();
                        } catch (Throwable ignored) {
                            speaking = false;
                        }
                    } else {
                        try { p.release(); } catch (Throwable ignored) {}
                    }
                }
            });
            player = mp;
            speaking = true;
            // Async prepare guarantees zero UI-thread frame hitch on song load-in OR mid-song combo hype!
            mp.prepareAsync();
        } catch (Throwable ignored) {
            speaking = false;
            if (afd != null) {
                try { afd.close(); } catch (Throwable ignored2) {}
            }
        }
    }

    public synchronized void stop() {
        speaking = false;
        if (player != null) {
            try { player.stop(); } catch (Throwable ignored) {}
            try { player.release(); } catch (Throwable ignored) {}
            player = null;
        }
    }

    public void release() {
        stop();
    }
}
