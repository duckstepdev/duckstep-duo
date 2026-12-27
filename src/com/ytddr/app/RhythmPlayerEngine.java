package com.ytddr.app;

/**
 * Per-player real-time 4-panel rhythm evaluation engine (supports simultaneous 2-player local play!).
 *
 * Implements classic arcade timing judgments (Marvelous..Miss), freeze/hold tracking,
 * 1,000,000-point arcade scoring, combo & life gauge, and full Grade Evaluation:
 *   F  < 50%
 *   D  50%..64.9%
 *   C  65%..75.9%
 *   B  76%..82.9%
 *   B+ 83%..87.9%
 *   A  88%..91.9%
 *   A+ 92%..94.9%
 *   A++ 95%..97.9%
 *   S  98.0%+ (and no misses / ultra-clean!)
 */
public final class RhythmPlayerEngine {

    public static final int JUDGE_NONE      = 0;
    public static final int JUDGE_MARVELOUS = 1;
    public static final int JUDGE_PERFECT   = 2;
    public static final int JUDGE_GREAT     = 3;
    public static final int JUDGE_GOOD      = 4;
    public static final int JUDGE_BOO       = 5;
    public static final int JUDGE_MISS      = 6;

    public static final String[] JUDGE_LABELS = {
            "", "MARVELOUS!!", "PERFECT!", "GREAT", "GOOD", "BOO", "MISS"
    };

    public static final int[] JUDGE_COLORS = {
            0x00000000, 0xFFFDE047, 0xFF22D3EE, 0xFF4ADE80, 0xFF60A5FA, 0xFFC084FC, 0xFFF43F5E
    };

    // Generous arcade-fun windows tuned for USB pads + TV latency
    public static final float WIN_MARVELOUS = 0.032f;
    public static final float WIN_PERFECT   = 0.062f;
    public static final float WIN_GREAT     = 0.108f;
    public static final float WIN_GOOD      = 0.148f;
    public static final float WIN_BOO       = 0.188f;

    public static final int NOTE_PENDING = 0;
    public static final int NOTE_HIT     = 1;
    public static final int NOTE_HOLDING = 2;
    public static final int NOTE_MISSED  = 3;

    public final int playerIdx;
    public StepChart chart;
    public int[] noteStates = new int[0];
    public float[] holdProgress = new float[0];
    public final boolean[] laneHeld = new boolean[4];
    public final float[] receptorFlash = new float[4];
    public final int[] receptorFlashColor = new int[4];
    /** Successful-hit burst effect per lane (1 -> 0 over ~0.35s) + judge that triggered it. */
    public final float[] hitBurst = new float[4];
    public final int[] hitBurstJudge = new int[4];
    /** Pulses to 1 whenever the combo increases (drives the combo counter pop). */
    public float comboPop = 0f;
    /** Rolling timing error accumulator for live Sync / Latency Calibration (in seconds). */
    private float timingErrSumSec = 0f;
    public int timingSampleCount = 0;

    public float getAvgTimingMs() {
        return timingSampleCount > 0 ? (timingErrSumSec / timingSampleCount) * 1000f : 0f;
    }

    public void resetTimingSamples() {
        timingErrSumSec = 0f;
        timingSampleCount = 0;
    }

    // Live Stats
    public int score = 0;
    public int combo = 0;
    public int maxCombo = 0;
    public float life = 0.55f; // 0..1
    public boolean failed = false;
    public boolean isNewHighScore = false;

    public int countMarvelous = 0;
    public int countPerfect = 0;
    public int countGreat = 0;
    public int countGood = 0;
    public int countBoo = 0;
    public int countMiss = 0;
    public int countHoldOk = 0;
    public int countHoldNg = 0;

    // Last judgment popup
    public int lastJudge = JUDGE_NONE;
    public float judgeTimer = 0f;
    public String timingHint = ""; // "EARLY" / "LATE"
    public float holdBannerTimer = 0f;
    public boolean holdBannerOk = true;

    // 3D Dancer animation state
    public final DancerMeshBuilder.DanceState danceState = new DancerMeshBuilder.DanceState();

    public interface FeedbackHook {
        void onStepHit(int playerIdx, int judge, int combo);
        void onStepMiss(int playerIdx);
    }

    public RhythmPlayerEngine(int playerIdx) {
        this.playerIdx = playerIdx;
    }

    public void loadChart(StepChart chart) {
        this.chart = chart;
        int n = (chart != null) ? chart.notes.size() : 0;
        this.noteStates = new int[n];
        this.holdProgress = new float[n];
        for (int i = 0; i < 4; i++) {
            laneHeld[i] = false;
            receptorFlash[i] = 0f;
            receptorFlashColor[i] = 0xFFFFFFFF;
            hitBurst[i] = 0f;
            hitBurstJudge[i] = JUDGE_NONE;
        }
        comboPop = 0f;
        resetTimingSamples();
        score = 0;
        combo = 0;
        maxCombo = 0;
        life = 0.55f;
        failed = false;
        isNewHighScore = false;
        countMarvelous = countPerfect = countGreat = countGood = countBoo = countMiss = 0;
        countHoldOk = countHoldNg = 0;
        lastJudge = JUDGE_NONE;
        judgeTimer = 0f;
        timingHint = "";
        holdBannerTimer = 0f;
        danceState.combo = 0;
        danceState.victoryMode = false;
        danceState.defeatMode = false;
        danceState.stepTimer = 0f;
        danceState.jumpTimer = 0f;
        danceState.missTimer = 0f;
    }

    public void onLaneDown(int lane, float songTimeSec, FeedbackHook hook) {
        if (lane < 0 || lane > 3) return;
        laneHeld[lane] = true;
        receptorFlash[lane] = 1.0f;
        receptorFlashColor[lane] = LTekPadRenderer.laneColor(lane);

        if (chart == null || chart.notes.isEmpty()) return;

        // Find the closest unhit note on this lane within the BOO window
        int bestIdx = -1;
        float bestAbs = WIN_BOO + 0.001f;
        float bestDiff = 0f;

        int n = chart.notes.size();
        for (int i = 0; i < n; i++) {
            if (noteStates[i] != NOTE_PENDING) continue;
            StepChart.Note note = chart.notes.get(i);
            if (note.lane != lane) continue;
            float diff = songTimeSec - note.timeSec; // negative = early, positive = late
            if (diff < -WIN_BOO) break; // Sorted chronologically: no earlier notes left
            float abs = Math.abs(diff);
            if (abs < bestAbs) {
                bestAbs = abs;
                bestDiff = diff;
                bestIdx = i;
            }
        }

        if (bestIdx < 0) return;

        StepChart.Note hitNote = chart.notes.get(bestIdx);
        int judge;
        if (bestAbs <= WIN_MARVELOUS)      judge = JUDGE_MARVELOUS;
        else if (bestAbs <= WIN_PERFECT)   judge = JUDGE_PERFECT;
        else if (bestAbs <= WIN_GREAT)     judge = JUDGE_GREAT;
        else if (bestAbs <= WIN_GOOD)      judge = JUDGE_GOOD;
        else                               judge = JUDGE_BOO;

        if (hitNote.holdSec > 0.05f && judge <= JUDGE_GOOD) {
            noteStates[bestIdx] = NOTE_HOLDING;
        } else {
            noteStates[bestIdx] = NOTE_HIT;
        }

        applyJudgment(judge, bestDiff, hitNote.lane, hitNote.isJump, hook);
    }

    public void onLaneUp(int lane) {
        if (lane >= 0 && lane <= 3) laneHeld[lane] = false;
    }

    public void update(float dt, float songTimeSec, float bpm, boolean allowFail, FeedbackHook hook) {
        danceState.update(dt, bpm);
        if (judgeTimer > 0f) judgeTimer = Math.max(0f, judgeTimer - dt * 1.9f);
        if (holdBannerTimer > 0f) holdBannerTimer = Math.max(0f, holdBannerTimer - dt * 1.8f);
        for (int i = 0; i < 4; i++) {
            if (receptorFlash[i] > 0f) receptorFlash[i] = Math.max(0f, receptorFlash[i] - dt * 4.5f);
            if (hitBurst[i] > 0f) hitBurst[i] = Math.max(0f, hitBurst[i] - dt * 2.9f);
        }
        if (comboPop > 0f) comboPop = Math.max(0f, comboPop - dt * 5.0f);

        if (chart == null || chart.notes.isEmpty()) return;

        int n = chart.notes.size();
        for (int i = 0; i < n; i++) {
            int st = noteStates[i];
            if (st == NOTE_HIT || st == NOTE_MISSED) continue;
            StepChart.Note note = chart.notes.get(i);

            if (st == NOTE_PENDING) {
                if (songTimeSec - note.timeSec > WIN_BOO) {
                    noteStates[i] = NOTE_MISSED;
                    applyMiss(allowFail, hook);
                } else if (note.timeSec > songTimeSec + WIN_BOO + 0.1f) {
                    break;
                }
            } else if (st == NOTE_HOLDING) {
                float endT = note.timeSec + note.holdSec;
                holdProgress[i] = Math.max(0f, Math.min(1f, (songTimeSec - note.timeSec) / Math.max(0.05f, note.holdSec)));
                if (songTimeSec >= endT - 0.08f) {
                    // Hold completed!
                    noteStates[i] = NOTE_HIT;
                    holdProgress[i] = 1f;
                    countHoldOk++;
                    score += 3500;
                    life = Math.min(1f, life + 0.03f);
                    holdBannerOk = true;
                    holdBannerTimer = 1.0f;
                    receptorFlash[note.lane] = 1.0f;
                    receptorFlashColor[note.lane] = 0xFF4ADE80;
                    hitBurst[note.lane] = 1.0f;
                    hitBurstJudge[note.lane] = JUDGE_PERFECT;
                } else if (!laneHeld[note.lane] && songTimeSec > note.timeSec + 0.14f) {
                    // Released too early
                    noteStates[i] = NOTE_MISSED;
                    countHoldNg++;
                    holdBannerOk = false;
                    holdBannerTimer = 1.0f;
                }
            }
        }
    }

    private void applyJudgment(int judge, float diffSec, int lane, boolean isJump, FeedbackHook hook) {
        lastJudge = judge;
        judgeTimer = 1.0f;
        if (judge <= JUDGE_GOOD) {
            timingErrSumSec += diffSec;
            timingSampleCount++;
        }
        timingHint = (judge == JUDGE_MARVELOUS || Math.abs(diffSec) < 0.025f) ? ""
                : (diffSec < 0 ? "EARLY" : "LATE");
        receptorFlash[lane] = 1.0f;
        receptorFlashColor[lane] = JUDGE_COLORS[judge];

        int totalNotes = Math.max(1, chart.notes.size());
        float perNoteMax = 1_000_000f / totalNotes;

        switch (judge) {
            case JUDGE_MARVELOUS:
                countMarvelous++;
                combo++;
                score += Math.round(perNoteMax * 1.00f);
                life = Math.min(1f, life + 0.028f);
                break;
            case JUDGE_PERFECT:
                countPerfect++;
                combo++;
                score += Math.round(perNoteMax * 0.94f);
                life = Math.min(1f, life + 0.020f);
                break;
            case JUDGE_GREAT:
                countGreat++;
                combo++;
                score += Math.round(perNoteMax * 0.72f);
                life = Math.min(1f, life + 0.010f);
                break;
            case JUDGE_GOOD:
                countGood++;
                // Keep combo on lower difficulties (1..4) for friendly beginner feel!
                if (chart.difficulty <= 4) combo++;
                else combo = 0;
                score += Math.round(perNoteMax * 0.42f);
                break;
            case JUDGE_BOO:
                countBoo++;
                combo = 0;
                score += Math.round(perNoteMax * 0.12f);
                life = Math.max(0f, life - 0.045f);
                break;
        }
        if (combo > maxCombo) maxCombo = combo;

        if (judge <= JUDGE_GOOD) {
            hitBurst[lane] = 1.0f;
            hitBurstJudge[lane] = judge;
            if (combo > 0) comboPop = 1.0f;
            danceState.triggerStep(lane, isJump, combo);
            if (hook != null) hook.onStepHit(playerIdx, judge, combo);
        } else {
            danceState.triggerMiss();
            if (hook != null) hook.onStepMiss(playerIdx);
        }
    }

    private void applyMiss(boolean allowFail, FeedbackHook hook) {
        countMiss++;
        combo = 0;
        lastJudge = JUDGE_MISS;
        judgeTimer = 1.0f;
        timingHint = "";
        life = Math.max(0f, life - 0.075f);
        if (allowFail && life <= 0.001f) {
            failed = true;
        }
        danceState.triggerMiss();
        if (hook != null) hook.onStepMiss(playerIdx);
    }

    public int getEvaluatedCount() {
        return countMarvelous + countPerfect + countGreat + countGood + countBoo + countMiss;
    }

    public float getAccuracyPct() {
        int total = (chart != null && !chart.notes.isEmpty()) ? chart.notes.size() : Math.max(1, getEvaluatedCount());
        float weighted = countMarvelous * 1.00f
                + countPerfect * 0.95f
                + countGreat * 0.72f
                + countGood * 0.42f
                + countBoo * 0.12f;
        return Math.max(0f, Math.min(100f, (weighted / total) * 100f));
    }

    /** Full Grade Scale: F, D, C, B, B+, A, A+, A++, S */
    public String computeGrade() {
        if (failed) return "F";
        float acc = getAccuracyPct();
        if (acc >= 98.0f && countMiss == 0) return "S";
        if (acc >= 95.0f) return "A++";
        if (acc >= 92.0f) return "A+";
        if (acc >= 88.0f) return "A";
        if (acc >= 83.0f) return "B+";
        if (acc >= 76.0f) return "B";
        if (acc >= 65.0f) return "C";
        if (acc >= 50.0f) return "D";
        return "F";
    }

    /** Numeric grade rank 0 (F) through 8 (S) for escalating results crowd reactions & 2P comparisons. */
    public static int gradeRank(String grade) {
        if ("S".equals(grade))   return 8;
        if ("A++".equals(grade)) return 7;
        if ("A+".equals(grade))  return 6;
        if ("A".equals(grade))   return 5;
        if ("B+".equals(grade))  return 4;
        if ("B".equals(grade))   return 3;
        if ("C".equals(grade))   return 2;
        if ("D".equals(grade))   return 1;
        return 0; // F
    }

    public static int gradeColor(String grade) {
        if ("S".equals(grade))   return 0xFFFDE047; // Radiant Gold
        if ("A++".equals(grade)) return 0xFF22D3EE; // Electric Cyan
        if ("A+".equals(grade))  return 0xFF38BDF8;
        if ("A".equals(grade))   return 0xFF4ADE80;
        if ("B+".equals(grade))  return 0xFFA3E635;
        if ("B".equals(grade))   return 0xFFFACC15;
        if ("C".equals(grade))   return 0xFFFB923C;
        if ("D".equals(grade))   return 0xFFF87171;
        return 0xFFE11D48; // F
    }

    public boolean isFullCombo() {
        return chart != null && !chart.notes.isEmpty() && countMiss == 0 && countBoo == 0
                && getEvaluatedCount() >= chart.notes.size();
    }
}
