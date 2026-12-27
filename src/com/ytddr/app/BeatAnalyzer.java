package com.ytddr.app;

import android.media.MediaCodec;
import android.media.MediaExtractor;
import android.media.MediaFormat;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * Real on-device DSP Audio Beat, BPM, Energy & Onset Analyzer.
 *
 * 1. Decodes local audio (.m4a, .mp4, .mp3, .webm, .ogg via Android MediaExtractor+MediaCodec,
 *    or fast-path direct PCM for .wav) into a mono float buffer at ~22050 Hz.
 * 2. Computes overlapping 1024-sample Hann-windowed Radix-2 FFT frames (hop 256 = ~11.6ms).
 * 3. Extracts multi-band weighted spectral flux (Kick/Bass, Snare/Mid, Hi-Hat/High) with
 *    adaptive moving-median thresholding.
 * 4. Estimates tempo (BPM) via comb-weighted autocorrelation over 72..188 BPM.
 * 5. Locks exact beat phase offset & computes per-beat energy envelope + sub-beat onsets!
 */
public final class BeatAnalyzer {

    public interface ProgressListener {
        void onProgress(String status, float fraction);
    }

    public static final class AnalysisResult {
        public float bpm = 128f;
        public float beatOffsetSec = 0f;
        public float durationSec = 60f;
        public float[] beatTimes = new float[0];
        public float[] beatEnergy = new float[0];      // 0..1 normalized energy per beat
        public float[] onsetTimes = new float[0];      // Detected crisp rhythmic onset timestamps
        public float[] onsetStrengths = new float[0];  // 0..1 normalized onset strength
    }

    private static final int TARGET_SR = 22050;
    private static final int FFT_SIZE = 1024;
    private static final int HOP_SIZE = 256;

    public static AnalysisResult analyzeFile(File audioFile, ProgressListener listener) throws Exception {
        if (listener != null) listener.onProgress("Decoding audio waveform...", 0.58f);
        DecodedAudio decoded = decodeToMono22k(audioFile, listener);
        if (decoded.samples.length < FFT_SIZE * 4) {
            throw new RuntimeException("Decoded audio is too short to analyze.");
        }

        if (listener != null) listener.onProgress("Running FFT spectral onset analysis...", 0.74f);
        float sr = decoded.sampleRate;
        float[] pcm = decoded.samples;
        int numFrames = Math.max(1, (pcm.length - FFT_SIZE) / HOP_SIZE);
        float hopSec = HOP_SIZE / sr;

        // Precompute Hann window
        float[] hann = new float[FFT_SIZE];
        for (int i = 0; i < FFT_SIZE; i++) {
            hann[i] = 0.5f * (1f - (float) Math.cos(2.0 * Math.PI * i / (FFT_SIZE - 1)));
        }

        float[] re = new float[FFT_SIZE];
        float[] im = new float[FFT_SIZE];
        int halfFft = FFT_SIZE / 2;
        float[] prevMag = new float[halfFft];
        float[] flux = new float[numFrames];
        float[] frameRms = new float[numFrames];

        // Frequency bin cutoffs for multi-band perceptual weighting
        int bin40 = Math.max(1, (int) (40f * FFT_SIZE / sr));
        int bin180 = Math.max(bin40 + 1, (int) (180f * FFT_SIZE / sr));
        int bin2200 = Math.min(halfFft - 1, (int) (2200f * FFT_SIZE / sr));
        int bin7500 = Math.min(halfFft - 1, (int) (7500f * FFT_SIZE / sr));

        for (int f = 0; f < numFrames; f++) {
            int offset = f * HOP_SIZE;
            double rmsAcc = 0.0;
            for (int i = 0; i < FFT_SIZE; i++) {
                float s = pcm[offset + i];
                rmsAcc += s * s;
                re[i] = s * hann[i];
                im[i] = 0f;
            }
            frameRms[f] = (float) Math.sqrt(rmsAcc / FFT_SIZE);

            fftInPlace(re, im);

            float bassFlux = 0f, midFlux = 0f, highFlux = 0f;
            for (int b = bin40; b < bin7500; b++) {
                // Log-compressed magnitude makes drum & vocal transients pop cleanly!
                float mag = (float) Math.log1p(10.0 * Math.sqrt(re[b] * re[b] + im[b] * im[b]));
                float diff = mag - prevMag[b];
                prevMag[b] = mag;
                if (diff > 0f) {
                    if (b < bin180) bassFlux += diff;
                    else if (b < bin2200) midFlux += diff;
                    else highFlux += diff;
                }
            }
            flux[f] = bassFlux * 2.1f + midFlux * 1.15f + highFlux * 0.45f;
        }

        // Adaptive local mean subtraction to isolate crisp rhythmic peaks
        float[] odf = new float[numFrames];
        int win = 16; // ~185ms neighborhood
        float maxOdf = 1e-6f;
        for (int f = 0; f < numFrames; f++) {
            int a = Math.max(0, f - win);
            int b = Math.min(numFrames - 1, f + win);
            float sum = 0f;
            for (int k = a; k <= b; k++) sum += flux[k];
            float localMean = sum / (b - a + 1);
            float v = Math.max(0f, flux[f] - localMean * 1.08f);
            odf[f] = v;
            if (v > maxOdf) maxOdf = v;
        }
        for (int f = 0; f < numFrames; f++) odf[f] /= maxOdf;

        if (listener != null) listener.onProgress("Detecting BPM and locking beat grid...", 0.85f);

        // Tempo estimation via autocorrelation across 72..188 BPM
        int minLag = Math.max(10, Math.round((60f / 188f) / hopSec));
        int maxLag = Math.min(numFrames / 3, Math.round((60f / 72f) / hopSec));
        int bestLag = Math.round((60f / 128f) / hopSec);
        double bestScore = -1.0;

        // Analyze up to the first 90 seconds of ODF for snappy tempo estimation
        int acLen = Math.min(numFrames, (int) (90f / hopSec));
        double[] ac = new double[maxLag + 2];
        for (int lag = minLag; lag <= maxLag; lag++) {
            double s = 0.0;
            int lim = acLen - lag;
            for (int i = 0; i < lim; i++) {
                s += odf[i] * odf[i + lag];
            }
            ac[lag] = s / Math.max(1, lim);
        }

        for (int lag = minLag; lag <= maxLag; lag++) {
            float bpmCand = 60f / (lag * hopSec);
            // Include harmonic reinforcement at 2x lag (2-beat bar) and 0.5x lag (8th note)
            double score = ac[lag];
            if (lag * 2 <= maxLag) score += 0.45 * ac[lag * 2];
            if (lag / 2 >= minLag) score += 0.25 * ac[lag / 2];

            // Gentle dance-music prior favoring 96..164 BPM (avoids half-time 64 or double-time 256)
            double logDist = Math.log(bpmCand / 128.0);
            double prior = Math.exp(-0.5 * (logDist / 0.36) * (logDist / 0.36));
            score *= (0.60 + 0.40 * prior);

            if (score > bestScore) {
                bestScore = score;
                bestLag = lag;
            }
        }

        // Parabolic refinement around bestLag for sub-frame BPM accuracy
        float refinedLag = bestLag;
        if (bestLag > minLag && bestLag < maxLag) {
            double y0 = ac[bestLag - 1], y1 = ac[bestLag], y2 = ac[bestLag + 1];
            double denom = (y0 - 2.0 * y1 + y2);
            if (Math.abs(denom) > 1e-9) {
                float delta = (float) (0.5 * (y0 - y2) / denom);
                refinedLag = bestLag + Math.max(-0.5f, Math.min(0.5f, delta));
            }
        }
        float bpm = 60f / (refinedLag * hopSec);
        // Snap near-integer BPMs (common in produced pop/EDM/game music) within ±0.35 BPM
        float roundedBpm = Math.round(bpm);
        if (Math.abs(bpm - roundedBpm) < 0.35f) bpm = roundedBpm;
        bpm = Math.max(72f, Math.min(188f, bpm));

        // Phase lock: scan candidate phase offsets across one beat period to align kicks cleanly!
        float beatPeriodSec = 60f / bpm;
        int phaseSteps = 48;
        float bestOffset = 0f;
        double bestPhaseScore = -1.0;
        float scanDur = Math.min(decoded.durationSec, 95f);

        for (int p = 0; p < phaseSteps; p++) {
            float off = (p / (float) phaseSteps) * beatPeriodSec;
            double score = 0.0;
            for (float t = off; t < scanDur; t += beatPeriodSec) {
                int idx = Math.round(t / hopSec);
                if (idx >= 1 && idx < numFrames - 1) {
                    // Peak energy in a ±1 frame tolerance window
                    score += Math.max(odf[idx], Math.max(odf[idx - 1], odf[idx + 1]));
                }
            }
            if (score > bestPhaseScore) {
                bestPhaseScore = score;
                bestOffset = off;
            }
        }

        // Build full beat grid & per-beat normalized energy curve
        List<Float> beats = new ArrayList<>();
        List<Float> energies = new ArrayList<>();
        float maxEnergy = 1e-5f;
        for (float t = bestOffset; t < decoded.durationSec - 0.25f; t += beatPeriodSec) {
            beats.add(t);
            int idx = Math.min(numFrames - 1, Math.max(0, Math.round(t / hopSec)));
            int halfB = Math.max(1, Math.round((beatPeriodSec * 0.45f) / hopSec));
            int a = Math.max(0, idx - halfB);
            int b = Math.min(numFrames - 1, idx + halfB);
            float eSum = 0f;
            for (int k = a; k <= b; k++) eSum += frameRms[k];
            float avgE = eSum / (b - a + 1);
            energies.add(avgE);
            if (avgE > maxEnergy) maxEnergy = avgE;
        }

        // Pick crisp peak onsets from ODF (minimum 75ms separation)
        List<Float> onTimes = new ArrayList<>();
        List<Float> onStr = new ArrayList<>();
        int minPeakGap = Math.max(3, Math.round(0.075f / hopSec));
        int lastPeak = -minPeakGap;
        for (int f = 2; f < numFrames - 2; f++) {
            float v = odf[f];
            if (v > 0.14f && v >= odf[f - 1] && v >= odf[f + 1] && (f - lastPeak) >= minPeakGap) {
                onTimes.add(f * hopSec);
                onStr.add(v);
                lastPeak = f;
            }
        }

        AnalysisResult res = new AnalysisResult();
        res.bpm = bpm;
        res.beatOffsetSec = bestOffset;
        res.durationSec = decoded.durationSec;
        res.beatTimes = new float[beats.size()];
        res.beatEnergy = new float[energies.size()];
        for (int i = 0; i < beats.size(); i++) {
            res.beatTimes[i] = beats.get(i);
            res.beatEnergy[i] = Math.min(1f, energies.get(i) / maxEnergy);
        }
        res.onsetTimes = new float[onTimes.size()];
        res.onsetStrengths = new float[onStr.size()];
        for (int i = 0; i < onTimes.size(); i++) {
            res.onsetTimes[i] = onTimes.get(i);
            res.onsetStrengths[i] = onStr.get(i);
        }
        return res;
    }

    private static final class DecodedAudio {
        float[] samples;
        int sampleRate;
        float durationSec;
    }

    private static DecodedAudio decodeToMono22k(File file, ProgressListener listener) throws Exception {
        if (file.getName().toLowerCase().endsWith(".wav")) {
            try {
                return decodeWavFast(file);
            } catch (Throwable ignored) {
                // Fall back to Android MediaExtractor/MediaCodec for compressed/exotic WAV variants!
            }
        }
        MediaExtractor extractor = new MediaExtractor();
        MediaCodec codec = null;
        try {
            extractor.setDataSource(file.getAbsolutePath());
            int audioTrack = -1;
            MediaFormat format = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat f = extractor.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    audioTrack = i;
                    format = f;
                    break;
                }
            }
            if (audioTrack < 0 || format == null) {
                throw new RuntimeException("No audio track found in media file.");
            }
            extractor.selectTrack(audioTrack);
            String mime = format.getString(MediaFormat.KEY_MIME);
            int srcSr = format.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? format.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            int channels = format.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;
            int pcmEnc = format.containsKey(MediaFormat.KEY_PCM_ENCODING) ? format.getInteger(MediaFormat.KEY_PCM_ENCODING) : android.media.AudioFormat.ENCODING_PCM_16BIT;
            long durUs = format.containsKey(MediaFormat.KEY_DURATION) ? format.getLong(MediaFormat.KEY_DURATION) : 180_000_000L;

            // Dynamically grow buffer up to 10 minutes so fragmented MP4/M4A/HLS files with
            // missing or short KEY_DURATION headers ALWAYS decode the 100% FULL song to EOS!
            float estSec = Math.min(600f, Math.max(30f, durUs / 1_000_000f));
            int decimate = Math.max(1, Math.round(srcSr / (float) TARGET_SR));
            int outSr = srcSr / decimate;
            int maxCap = 600 * TARGET_SR;
            int initCap = Math.min(maxCap, Math.max(outSr * 60, (int) (estSec * outSr) + outSr * 4));
            float[] out = new float[initCap];
            int outPos = 0;

            codec = MediaCodec.createDecoderByType(mime);
            codec.configure(format, null, null, 0);
            codec.start();

            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean sawInputEOS = false;
            boolean sawOutputEOS = false;
            int frameCounter = 0;

            while (!sawOutputEOS && outPos < maxCap) {
                if (!sawInputEOS) {
                    int inIdx = codec.dequeueInputBuffer(10_000);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                        int sampleSize = extractor.readSampleData(inBuf, 0);
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            sawInputEOS = true;
                        } else {
                            long pts = extractor.getSampleTime();
                            codec.queueInputBuffer(inIdx, 0, sampleSize, pts, 0);
                            extractor.advance();
                        }
                    }
                }

                int outIdx = codec.dequeueOutputBuffer(info, 10_000);
                if (outIdx >= 0) {
                    ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                    if (outBuf != null && info.size > 0) {
                        outBuf.position(info.offset);
                        outBuf.limit(info.offset + info.size);
                        outBuf.order(ByteOrder.LITTLE_ENDIAN);
                        int chCount = Math.max(1, channels);
                        int bytesPerSample = (pcmEnc == android.media.AudioFormat.ENCODING_PCM_FLOAT) ? 4
                                : (pcmEnc == android.media.AudioFormat.ENCODING_PCM_8BIT ? 1 : 2);
                        int frames = info.size / (bytesPerSample * chCount);
                        for (int f = 0; f < frames && outPos < maxCap; f++) {
                            float mono = 0f;
                            for (int ch = 0; ch < chCount; ch++) {
                                if (bytesPerSample == 4) {
                                    mono += outBuf.getFloat();
                                } else if (bytesPerSample == 1) {
                                    mono += ((outBuf.get() & 0xFF) - 128) / 128f;
                                } else {
                                    mono += outBuf.getShort() / 32768f;
                                }
                            }
                            if ((frameCounter++ % decimate) == 0) {
                                if (outPos >= out.length) {
                                    int nextCap = Math.min(maxCap, out.length + outSr * 60);
                                    if (nextCap <= out.length) break;
                                    out = java.util.Arrays.copyOf(out, nextCap);
                                }
                                out[outPos++] = mono / chCount;
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        sawOutputEOS = true;
                    }
                    if (listener != null && (frameCounter & 0x3FFF) == 0) {
                        float p = Math.min(1f, (outPos / (float) Math.max(1, outSr)) / estSec);
                        listener.onProgress("Decoding PCM audio... " + (int) (p * 100) + "%", 0.58f + 0.14f * p);
                    }
                } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat nf = codec.getOutputFormat();
                    if (nf.containsKey(MediaFormat.KEY_SAMPLE_RATE)) srcSr = nf.getInteger(MediaFormat.KEY_SAMPLE_RATE);
                    if (nf.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) channels = nf.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    if (nf.containsKey(MediaFormat.KEY_PCM_ENCODING)) pcmEnc = nf.getInteger(MediaFormat.KEY_PCM_ENCODING);
                    decimate = Math.max(1, Math.round(srcSr / (float) TARGET_SR));
                    outSr = srcSr / decimate;
                }
            }

            float[] trimmed = new float[outPos];
            System.arraycopy(out, 0, trimmed, 0, outPos);
            DecodedAudio da = new DecodedAudio();
            da.samples = trimmed;
            da.sampleRate = outSr;
            da.durationSec = outPos / (float) Math.max(1, outSr);
            return da;
        } finally {
            if (codec != null) {
                try { codec.stop(); } catch (Throwable ignored) {}
                try { codec.release(); } catch (Throwable ignored) {}
            }
            try { extractor.release(); } catch (Throwable ignored) {}
        }
    }

    private static DecodedAudio decodeWavFast(File file) throws Exception {
        byte[] all = new byte[(int) Math.min(file.length(), 80 * 1024 * 1024)];
        try (FileInputStream fis = new FileInputStream(file)) {
            int off = 0, r;
            while (off < all.length && (r = fis.read(all, off, all.length - off)) != -1) off += r;
        }
        if (all.length < 44 || all[0] != 'R' || all[1] != 'I' || all[2] != 'F' || all[3] != 'F') {
            throw new RuntimeException("Not a RIFF WAV");
        }
        ByteBuffer bb = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
        int audioFmt = 1, channels = 2, sr = 44100, bitsPerSample = 16;
        int dataOff = -1, dataLen = 0;
        int pos = 12;
        while (pos + 8 <= all.length) {
            int chunkId = bb.getInt(pos);
            int chunkSz = bb.getInt(pos + 4);
            if (chunkSz < 0) break;
            int body = pos + 8;
            if (chunkId == 0x20746d66 && body + 16 <= all.length) { // "fmt "
                audioFmt = bb.getShort(body) & 0xFFFF;
                channels = Math.max(1, bb.getShort(body + 2) & 0xFFFF);
                sr = Math.max(8000, bb.getInt(body + 4));
                bitsPerSample = bb.getShort(body + 14) & 0xFFFF;
            } else if (chunkId == 0x61746164) { // "data"
                dataOff = body;
                dataLen = Math.min(chunkSz, all.length - body);
                break;
            }
            pos = body + chunkSz + (chunkSz & 1);
        }
        if (dataOff < 0 || dataLen <= 0 || (audioFmt != 1 && audioFmt != 3)) {
            throw new RuntimeException("Unsupported WAV chunk/format");
        }
        int bytesPerSample = Math.max(1, bitsPerSample / 8);
        int frameBytes = bytesPerSample * channels;
        int decimate = Math.max(1, Math.round(sr / (float) TARGET_SR));
        int outSr = sr / decimate;
        int totalFrames = dataLen / frameBytes;
        int outLen = Math.min(600 * TARGET_SR, totalFrames / decimate + 1);
        float[] samples = new float[outLen];
        int p = 0;
        for (int f = 0; f < totalFrames && p < outLen; f++) {
            int idx = dataOff + f * frameBytes;
            if (idx + frameBytes > all.length) break;
            if (f % decimate == 0) {
                float mono = 0f;
                for (int ch = 0; ch < channels; ch++) {
                    int sOff = idx + ch * bytesPerSample;
                    if (audioFmt == 3 && bytesPerSample == 4) {
                        mono += bb.getFloat(sOff);
                    } else if (bytesPerSample == 3) {
                        int v = (all[sOff] & 0xFF) | ((all[sOff + 1] & 0xFF) << 8) | (all[sOff + 2] << 16);
                        mono += v / 8388608f;
                    } else if (bytesPerSample == 1) {
                        mono += ((all[sOff] & 0xFF) - 128) / 128f;
                    } else {
                        mono += bb.getShort(sOff) / 32768f;
                    }
                }
                samples[p++] = mono / channels;
            }
        }
        float[] trimmed = (p == samples.length) ? samples : java.util.Arrays.copyOf(samples, p);
        DecodedAudio da = new DecodedAudio();
        da.samples = trimmed;
        da.sampleRate = outSr;
        da.durationSec = p / (float) Math.max(1, outSr);
        return da;
    }

    /** Iterative Cooley-Tukey Radix-2 FFT in-place */
    private static void fftInPlace(float[] re, float[] im) {
        int n = re.length;
        int j = 0;
        for (int i = 1; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) {
                float tr = re[i]; re[i] = re[j]; re[j] = tr;
                float ti = im[i]; im[i] = im[j]; im[j] = ti;
            }
        }
        for (int len = 2; len <= n; len <<= 1) {
            double ang = -2.0 * Math.PI / len;
            float wLenR = (float) Math.cos(ang);
            float wLenI = (float) Math.sin(ang);
            int half = len >> 1;
            for (int i = 0; i < n; i += len) {
                float wR = 1f, wI = 0f;
                for (int k = 0; k < half; k++) {
                    int u = i + k, v = u + half;
                    float vr = re[v] * wR - im[v] * wI;
                    float vi = re[v] * wI + im[v] * wR;
                    re[v] = re[u] - vr;
                    im[v] = im[u] - vi;
                    re[u] += vr;
                    im[u] += vi;
                    float nextWR = wR * wLenR - wI * wLenI;
                    wI = wR * wLenI + wI * wLenR;
                    wR = nextWR;
                }
            }
        }
    }
}
