package com.ytddr.app;

import java.util.Collections;
import java.util.Comparator;
import java.util.Random;

/**
 * Musical Phrase-Aware, Foot-Ergonomic 4-Panel Step Chart Generator.
 *
 * Gives EVERY song its own unique, memorable choreography identity synced to the real audio:
 *  1. Song Archetype & Signature Chorus Motif: derives a deterministic song personality
 *     (Bounce Groove, Crossover Flow, Gallop Swing, Stream Runner, Freeze Melody, Club Jack)
 *     plus a signature 8-beat Chorus Hook pattern that returns whenever the chorus hits!
 *  2. 4-Bar Section Segmentation (Intro / Verse / Pre-Chorus Build / Chorus / Break / Outro)
 *     computed from the song's real beat-energy envelope so intros breathe, pre-choruses ramp up
 *     with snare pickups into a crisp chorus-drop JUMP, and choruses burst with iconic patterns!
 *  3. Curated Arcade Footwork Vocabulary: smooth candle/crossover sweeps, gallops,
 *     symmetrical Left<->Right mirror phrases, hold-freezes, and strict L/R foot tracking so
 *     every step feels natural, rhythmic, and genuinely FUN on an L-TEK dance pad!
 */
public final class StepChartGenerator {

    // Song Choreography Archetypes (each song gets a distinct identity based on BPM, dynamics & ID!)
    private static final int STYLE_CROSSOVER_FLOW = 0; // Silky turns, candles & sweeping L-D-R-U arcs
    private static final int STYLE_GALLOP_SWING   = 1; // Bouncy pop gallops & syncopated offbeat hops
    private static final int STYLE_BOUNCE_JUMP    = 2; // Club jumps, freeze downbeats & mirror grooves
    private static final int STYLE_STREAM_RUNNER  = 3; // Flowing 8th/16th arcade streams & clean runs
    private static final int STYLE_FREEZE_MELODY  = 4; // Expressive holds + crisp accented taps

    // Section classifications per 4-beat bar
    private static final int SEC_INTRO  = 0;
    private static final int SEC_VERSE  = 1;
    private static final int SEC_BUILD  = 2;
    private static final int SEC_CHORUS = 3;
    private static final int SEC_OUTRO  = 4;

    // Curated 4-step & 8-step arcade motif templates (lanes 0=L, 1=D, 2=U, 3=R)
    private static final int[][] MOTIF_BANKS = {
            {0, 2, 3, 1, 0, 1, 3, 2}, // Classic clockwise/counter-clockwise box flow
            {0, 1, 2, 3, 2, 1, 0, 2}, // Sweeping candle wave
            {0, 3, 1, 2, 3, 0, 2, 1}, // Wide club bounce
            {1, 0, 2, 3, 1, 3, 2, 0}, // Smooth crossover diamond
            {0, 2, 1, 3, 0, 2, 3, 1}, // Pop idol zig-zag
            {2, 0, 1, 3, 2, 3, 1, 0}, // Up-anchor groove
            {0, 1, 3, 2, 0, 3, 1, 2}, // Gallop stride
            {1, 3, 2, 0, 3, 1, 0, 2}  // Reverse arcade sweep
    };

    private static final int[] MIRROR_LANE = {3, 1, 2, 0}; // Mirror L<->R while preserving D/U!

    public static StepChart generate(BeatAnalyzer.AnalysisResult analysis,
                                     String songId, String title, String artist,
                                     String youtubeUrl, String audioPath,
                                     int difficulty, boolean isBuiltIn) {
        int diff = Math.max(1, Math.min(10, difficulty));
        StepChart chart = new StepChart();
        chart.songId = songId;
        chart.title = title;
        chart.artist = artist;
        chart.youtubeUrl = youtubeUrl != null ? youtubeUrl : "";
        chart.audioPath = audioPath != null ? audioPath : "";
        chart.isBuiltIn = isBuiltIn;
        chart.difficulty = diff;
        chart.bpm = analysis.bpm;
        chart.beatOffsetSec = analysis.beatOffsetSec;
        chart.durationSec = analysis.durationSec;
        chart.beatTimes = analysis.beatTimes;
        chart.beatEnergy = analysis.beatEnergy;

        // Smooth progressive scroll speed curve: calm & super readable for Lv.1-2 beginners,
        // ramping gradually through Light/Standard and blazing fast at Lv.9-10 Challenge!
        final float[] SCROLL_CURVE = {0f, 180f, 212f, 248f, 290f, 340f, 395f, 455f, 520f, 588f, 655f};
        chart.scrollSpeedPxPerSec = SCROLL_CURVE[diff];
        chart.chartVersion = StepChart.CURRENT_CHART_VERSION;

        long songHash = (songId != null ? songId.hashCode() : 17L) * 31L
                + (title != null ? title.hashCode() : 7L);
        Random songRng = new Random(songHash * 7919L + 13L);
        Random rng = new Random(songHash * 31L + diff * 1337L);

        float beatPeriod = 60f / Math.max(60f, analysis.bpm);
        float[] beats = analysis.beatTimes;
        float[] energy = analysis.beatEnergy;
        if (beats == null || beats.length == 0) return chart;

        // 1. Analyze song energy statistics & classify each 4-beat bar into musical sections!
        float avgE = 0.45f;
        float maxE = 0.50f;
        if (energy != null && energy.length > 0) {
            float sum = 0f;
            for (float e : energy) { sum += e; if (e > maxE) maxE = e; }
            avgE = sum / energy.length;
        }

        int numBars = (beats.length + 3) / 4;
        float[] barEnergy = new float[numBars];
        int[] barSection = new int[numBars];
        for (int bar = 0; bar < numBars; bar++) {
            float sum = 0f; int cnt = 0;
            for (int k = 0; k < 4 && (bar * 4 + k) < energy.length; k++) {
                sum += energy[bar * 4 + k]; cnt++;
            }
            barEnergy[bar] = cnt > 0 ? (sum / cnt) : avgE;
        }
        for (int bar = 0; bar < numBars; bar++) {
            if (bar < 2 && barEnergy[bar] < avgE * 1.15f) {
                barSection[bar] = SEC_INTRO;
            } else if (bar >= numBars - 2) {
                barSection[bar] = SEC_OUTRO;
            } else if (barEnergy[bar] >= avgE * 1.08f) {
                barSection[bar] = SEC_CHORUS;
            } else if (bar + 1 < numBars && barEnergy[bar + 1] >= avgE * 1.14f && barEnergy[bar] >= avgE * 0.72f) {
                barSection[bar] = SEC_BUILD; // Rising energy right before chorus drop!
            } else {
                barSection[bar] = SEC_VERSE;
            }
        }

        // 2. Build this song's UNIQUE Choreography Identity (Archetype + Signature Verse & Chorus Motifs!)
        int style = pickSongStyle(analysis.bpm, avgE, maxE, songRng);
        int[] chorusMotif = buildSongMotif(songRng, true);
        int[] verseMotif  = buildSongMotif(songRng, false);
        int[] sigJumpPair = pickSignatureJump(songRng);

        float leadInSec = 1.65f;
        float endCutoffSec = Math.max(leadInSec + 4f, analysis.durationSec - 1.2f);

        // Two-foot physical state tracker (guarantees natural alternating L/R pad choreography!)
        int lastLane = chorusMotif[0];
        boolean nextLeftFoot = (lastLane != 0);
        float holdBusyUntil = -1f;
        float lastNoteTime = -10f;
        int lastPlacedBar = -1;

        // Minimum comfortable time between consecutive steps on Beginner / Light levels
        // (prevents fast 150-180 BPM songs from overwhelming Lv.1-3 players!)
        float minStepGapSec = 0f;
        if (diff == 1)      minStepGapSec = Math.max(1.15f, beatPeriod * 1.85f);
        else if (diff == 2) minStepGapSec = Math.max(0.68f, beatPeriod * 1.35f);
        else if (diff == 3) minStepGapSec = Math.max(0.44f, beatPeriod * 0.92f);
        else if (diff == 4) minStepGapSec = Math.max(0.32f, beatPeriod * 0.65f);

        for (int b = 0; b < beats.length; b++) {
            float t = beats[b];
            if (t < leadInSec || t > endCutoffSec) continue;
            if (t < holdBusyUntil - 0.04f) continue;

            int bar = b / 4;
            int beatInBar = b % 4;           // 0, 1, 2, 3
            int beatInPhrase = b % 8;        // 0..7 (2-bar symmetrical phrase!)
            boolean mirrorPhrase = ((bar / 2) % 2 == 1); // Mirror L<->R on every 2nd 2-bar phrase!
            int sec = (bar < numBars) ? barSection[bar] : SEC_VERSE;
            float e = (b < energy.length) ? energy[b] : avgE;

            boolean isDownbeat = (beatInBar == 0);
            boolean isBackbeat = (beatInBar == 2); // Snare backbeat!
            boolean isChorus = (sec == SEC_CHORUS);
            boolean isBuild  = (sec == SEC_BUILD);
            boolean isQuiet  = (sec == SEC_INTRO || sec == SEC_OUTRO || e < avgE * 0.45f);
            boolean isChorusDrop = isChorus && isDownbeat && (bar > 0 && barSection[bar - 1] != SEC_CHORUS);
            boolean isFinalBeat = (t + beatPeriod * 1.6f >= endCutoffSec);

            // Clean triumphant finish note on the final beat of the song!
            if (isFinalBeat && lastPlacedBar != bar) {
                lastPlacedBar = bar;
                if (diff >= 5) {
                    chart.notes.add(new StepChart.Note(sigJumpPair[0], t, 0f, 4, true));
                    chart.notes.add(new StepChart.Note(sigJumpPair[1], t, 0f, 4, true));
                } else if (diff >= 3) {
                    chart.notes.add(new StepChart.Note(2, t, Math.min(beatPeriod, endCutoffSec - t), 4, false));
                } else {
                    chart.notes.add(new StepChart.Note(2, t, 0f, 4, false));
                }
                break;
            }

            // A. Main-beat placement — gentle beginner ramp on Lv.1-4, full arcade intensity on Lv.5-10!
            boolean placeMain;
            if (diff == 1)      placeMain = isDownbeat || (isBackbeat && isChorus && (bar % 2 == 0));
            else if (diff == 2) placeMain = isDownbeat || (isBackbeat && !isQuiet);
            else if (diff == 3) placeMain = isDownbeat || isBackbeat || ((isChorus || isBuild) && beatInBar == 1);
            else if (diff == 4) placeMain = isDownbeat || isBackbeat || isChorus || isBuild || (!isQuiet && beatInBar == 1);
            else if (diff == 5) placeMain = !isQuiet || isDownbeat || isBackbeat;
            else                placeMain = !isQuiet || isDownbeat || isBackbeat || rng.nextFloat() < 0.72f;

            if (placeMain && (t - lastNoteTime) >= minStepGapSec) {
                // Iconic Chorus Drop JUMP (Lv.4+) or energetic backbeat/chorus JUMP (Lv.5+)!
                boolean wantJump = false;
                if (diff >= 4 && isChorusDrop) {
                    wantJump = true;
                } else if (diff >= 5 && isChorus && isDownbeat && (bar % 2 == 0)) {
                    float jp = (diff == 5) ? 0.24f : (style == STYLE_BOUNCE_JUMP ? 0.56f : 0.34f);
                    wantJump = rng.nextFloat() < jp;
                } else if (diff >= 7 && isChorus && isBackbeat && rng.nextFloat() < 0.16f + (diff - 7) * 0.06f) {
                    wantJump = true;
                }

                if (wantJump) {
                    int[] pair = isChorusDrop ? sigJumpPair : pickJumpPair(rng, mirrorPhrase);
                    chart.notes.add(new StepChart.Note(pair[0], t, 0f, 4, true));
                    chart.notes.add(new StepChart.Note(pair[1], t, 0f, 4, true));
                    lastLane = pair[1];
                    lastNoteTime = t;
                    nextLeftFoot = !nextLeftFoot;
                    // Give clean breathing space right after a jump (except Lv.9-10 boss streams)
                    if (diff <= 8) continue;
                }

                // Pick lane: Lv.1 uses super intuitive beginner alternating steps (mostly L/R + easy D/U),
                // Lv.2+ uses this song's signature motif for genuine musical pattern identity!
                int lane;
                if (diff == 1) {
                    lane = pickBeginnerLane(lastLane, nextLeftFoot, beatInPhrase);
                } else {
                    int motifLane = isChorus ? chorusMotif[beatInPhrase] : verseMotif[beatInPhrase];
                    if (mirrorPhrase) motifLane = MIRROR_LANE[motifLane];
                    lane = refineMotifLane(motifLane, lastLane, nextLeftFoot, style, diff, rng);
                }

                // Expressive Freeze / Hold notes starting at Lv.3 (zero holds on Lv.1-2 so beginners focus on clean stepping!)
                float holdSec = 0f;
                boolean canHold = (diff >= 3 && diff <= 9 && t + beatPeriod * 2.1f < endCutoffSec && !isBuild);
                float holdChance = 0f;
                if (canHold && isDownbeat) {
                    if (sec == SEC_INTRO) holdChance = (diff == 3) ? 0.25f : 0.45f;
                    else if (style == STYLE_FREEZE_MELODY) holdChance = (diff == 3) ? 0.18f : 0.32f;
                    else if (sec == SEC_VERSE) holdChance = (diff == 3) ? 0.10f : 0.20f;
                    else if (isChorus && diff <= 6) holdChance = (diff == 3) ? 0.0f : 0.14f;
                }
                if (rng.nextFloat() < holdChance) {
                    holdSec = beatPeriod * (diff <= 5 ? 1.5f : 1.0f);
                    holdBusyUntil = t + holdSec + beatPeriod * 0.42f;
                }

                chart.notes.add(new StepChart.Note(lane, t, holdSec, 4, false));
                lastLane = lane;
                lastNoteTime = t;
                nextLeftFoot = !nextLeftFoot;
                if (holdSec > 0f) continue;
            }

            // B. Sub-beat 8th notes (t + 0.5 * beatPeriod) — starts gently at Lv.4 (strong chorus accents),
            //    ramps smoothly through Lv.5-8, full boss density at Lv.9-10!
            if (diff >= 4 && t + beatPeriod * 0.55f < endCutoffSec) {
                float halfT = t + beatPeriod * 0.5f;
                if ((halfT - lastNoteTime) >= minStepGapSec) {
                    float onsetHere = findOnsetStrengthNear(analysis, halfT, beatPeriod * 0.16f);

                    boolean buildRoll = isBuild && (beatInBar >= 2) && diff >= 5;
                    boolean styleEighth = isChorus && (
                            (style == STYLE_STREAM_RUNNER && diff >= 6) ||
                            (style == STYLE_CROSSOVER_FLOW && diff >= 6 && (beatInBar == 1 || beatInBar == 3)) ||
                            (diff >= 7));

                    float eighthProb;
                    if (buildRoll)       eighthProb = (diff == 5) ? 0.65f : 0.85f;
                    else if (diff == 4)  eighthProb = (onsetHere > 0.54f && isChorus && beatInBar == 3) ? 0.34f : 0f;
                    else if (diff == 5)  eighthProb = (onsetHere > 0.34f) ? 0.48f : (isChorus && beatInBar == 3 ? 0.28f : 0f);
                    else if (diff == 6)  eighthProb = (onsetHere > 0.22f || styleEighth) ? 0.72f : (isChorus ? 0.36f : 0.12f);
                    else if (diff == 7)  eighthProb = (onsetHere > 0.15f || styleEighth) ? 0.86f : (isChorus ? 0.64f : 0.26f);
                    else if (diff == 8)  eighthProb = isQuiet ? 0.35f : 0.86f;
                    else                 eighthProb = isQuiet ? 0.55f : 0.96f;

                    if (rng.nextFloat() < eighthProb) {
                        int lane = pickFlowStep(lastLane, nextLeftFoot, style, diff >= 6, rng);
                        chart.notes.add(new StepChart.Note(lane, halfT, 0f, 8, false));
                        lastLane = lane;
                        lastNoteTime = halfT;
                        nextLeftFoot = !nextLeftFoot;
                    }
                }
            }

            // C. Tasteful Pop Gallops (Lv.6+) & blistering 16th-note streams on Lv.8..10!
            if (diff >= 6 && (isChorus || isBuild) && t + beatPeriod * 0.85f < endCutoffSec) {
                float q1 = t + beatPeriod * 0.25f;
                float q3 = t + beatPeriod * 0.75f;
                boolean gallopSpot = (style == STYLE_GALLOP_SWING && (beatInBar == 1 || beatInBar == 3) && diff >= 6);
                float onsetQ3 = findOnsetStrengthNear(analysis, q3, beatPeriod * 0.09f);

                if (gallopSpot && diff <= 7 && rng.nextFloat() < 0.40f) {
                    int lane = pickFlowStep(lastLane, nextLeftFoot, style, true, rng);
                    chart.notes.add(new StepChart.Note(lane, q3, 0f, 16, false));
                    lastLane = lane;
                    lastNoteTime = q3;
                    nextLeftFoot = !nextLeftFoot;
                } else if (diff >= 8) {
                    float burstProb = (diff == 8) ? 0.14f : (diff == 9 ? 0.28f : 0.48f);
                    if (rng.nextFloat() < burstProb || findOnsetStrengthNear(analysis, q1, beatPeriod * 0.09f) > 0.52f) {
                        int lane = pickFlowStep(lastLane, nextLeftFoot, style, true, rng);
                        chart.notes.add(new StepChart.Note(lane, q1, 0f, 16, false));
                        lastLane = lane;
                        lastNoteTime = q1;
                        nextLeftFoot = !nextLeftFoot;
                    }
                    if (diff >= 9 && (rng.nextFloat() < burstProb * 0.88f || onsetQ3 > 0.52f)) {
                        int lane = pickFlowStep(lastLane, nextLeftFoot, style, true, rng);
                        chart.notes.add(new StepChart.Note(lane, q3, 0f, 16, false));
                        lastLane = lane;
                        lastNoteTime = q3;
                        nextLeftFoot = !nextLeftFoot;
                    }
                }
            }
        }

        Collections.sort(chart.notes, Comparator.comparingDouble(n -> n.timeSec));
        return chart;
    }

    private static int pickSongStyle(float bpm, float avgE, float maxE, Random songRng) {
        if (bpm >= 152f) return songRng.nextBoolean() ? STYLE_STREAM_RUNNER : STYLE_CROSSOVER_FLOW;
        if (bpm <= 106f) return songRng.nextBoolean() ? STYLE_FREEZE_MELODY : STYLE_BOUNCE_JUMP;
        if (maxE - avgE > 0.35f) return songRng.nextBoolean() ? STYLE_BOUNCE_JUMP : STYLE_GALLOP_SWING;
        return songRng.nextInt(5);
    }

    /** Creates a unique 8-beat danceable motif for this song (with slight deterministic variation). */
    private static int[] buildSongMotif(Random songRng, boolean chorus) {
        int[] base = MOTIF_BANKS[songRng.nextInt(MOTIF_BANKS.length)].clone();
        if (!chorus && songRng.nextBoolean()) {
            for (int i = 0; i < base.length; i++) base[i] = MIRROR_LANE[base[i]];
        }
        // Subtle 1-step signature twist so two songs sharing a bank still feel unique!
        int swapA = songRng.nextInt(4) * 2;
        int swapB = (swapA + 2) % 8;
        int tmp = base[swapA]; base[swapA] = base[swapB]; base[swapB] = tmp;
        return base;
    }

    /** Super intuitive Lv.1 beginner stepping: clean alternating L/R with gentle UP/DOWN phrases! */
    private static int pickBeginnerLane(int lastLane, boolean leftFoot, int beatInPhrase) {
        final int[] pattern = {0, 3, 0, 2, 3, 0, 3, 1};
        int cand = pattern[beatInPhrase % pattern.length];
        if (cand == lastLane) {
            cand = leftFoot ? 0 : 3;
            if (cand == lastLane) cand = (lastLane == 2) ? 1 : 2;
        }
        return cand;
    }

    private static int refineMotifLane(int desired, int lastLane, boolean leftFoot, int style, int diff, Random rng) {
        // Avoid accidental same-lane double-taps unless it's a high-difficulty intentional jack
        if (desired != lastLane) return desired;
        return pickFlowStep(lastLane, leftFoot, style, diff >= 6, rng);
    }

    /** Picks a smooth, physically ergonomic next arrow obeying alternating L/R footwork! */
    private static int pickFlowStep(int lastLane, boolean leftFoot, int style, boolean allowCrossovers, Random rng) {
        // Candle / crossover transition sequences feel SO good on dance pads!
        if (style == STYLE_CROSSOVER_FLOW && allowCrossovers && rng.nextFloat() < 0.55f) {
            int[] nextCW = {2, 0, 3, 1}; // L->U->R->D
            int[] nextCCW = {1, 3, 0, 2}; // L->D->R->U
            return leftFoot ? nextCW[lastLane] : nextCCW[lastLane];
        }
        int[] leftPool  = allowCrossovers ? new int[]{0, 1, 2, 0, 2, 3} : new int[]{0, 0, 1, 2};
        int[] rightPool = allowCrossovers ? new int[]{3, 1, 2, 3, 1, 0} : new int[]{3, 3, 1, 2};
        int[] pool = leftFoot ? leftPool : rightPool;
        for (int tries = 0; tries < 6; tries++) {
            int cand = pool[rng.nextInt(pool.length)];
            if (cand != lastLane) return cand;
        }
        return (lastLane + 1 + rng.nextInt(3)) % 4;
    }

    private static int[] pickSignatureJump(Random songRng) {
        int[][] sigs = {{0, 3}, {1, 2}, {0, 2}, {1, 3}};
        return sigs[songRng.nextInt(sigs.length)];
    }

    private static int[] pickJumpPair(Random rng, boolean mirror) {
        int[][] pairs = {{0, 3}, {1, 2}, {0, 2}, {1, 3}, {0, 1}, {2, 3}};
        int pick = (rng.nextFloat() < 0.40f) ? 0 : rng.nextInt(pairs.length);
        int[] p = pairs[pick];
        return mirror ? new int[]{MIRROR_LANE[p[0]], MIRROR_LANE[p[1]]} : p;
    }

    private static float findOnsetStrengthNear(BeatAnalyzer.AnalysisResult a, float targetSec, float tolSec) {
        if (a.onsetTimes == null || a.onsetTimes.length == 0) return 0f;
        int lo = 0, hi = a.onsetTimes.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a.onsetTimes[mid] < targetSec) lo = mid + 1;
            else hi = mid;
        }
        float best = 0f;
        for (int i = Math.max(0, lo - 2); i <= Math.min(a.onsetTimes.length - 1, lo + 2); i++) {
            if (Math.abs(a.onsetTimes[i] - targetSec) <= tolSec) {
                best = Math.max(best, a.onsetStrengths[i]);
            }
        }
        return best;
    }
}
