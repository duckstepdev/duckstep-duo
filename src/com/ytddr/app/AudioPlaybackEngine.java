package com.ytddr.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.media.audiofx.Equalizer;
import android.view.Surface;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Low-latency arcade SFX synthesizer + clock-smoothed MediaPlayer song playback engine.
 *
 * Uses monotonic System.nanoTime() interpolation locked gently to MediaPlayer.getCurrentPosition()
 * so scrolling rhythm arrows remain silky-smooth at 60fps without OS audio-position staircase jitter!
 */
public final class AudioPlaybackEngine {

    public static final int SFX_TICK      = 0;
    public static final int SFX_CONFIRM   = 1;
    public static final int SFX_STEP      = 2;
    public static final int SFX_MARVELOUS = 3;
    public static final int SFX_MISS      = 4;
    public static final int SFX_FANFARE   = 5;
    private static final int SFX_COUNT    = 6;

    private SoundPool pool;
    private final int[] sfxIds = new int[SFX_COUNT];
    private boolean sfxReady = false;
    private boolean muted = false;
    private float musicVolume = 1.0f;
    private int eqBassDb = 0;
    private int eqTrebleDb = 0;

    private MediaPlayer mp;
    private Equalizer songEq;
    private MediaPlayer videoMp; // Optional muted sidekick MediaPlayer for 3D Club Wall Projector!
    private MediaPlayer menuMp;  // Looping Space Psychedelic Club / custom Menu BGM player!
    private MediaPlayer crowdMp; // One-shot Results Screen grade-scaled crowd reaction player!
    private Equalizer menuEq;
    private String activeMenuKey = "";
    private boolean playing = false;
    private boolean finished = false;
    private boolean hasVideoTrack = false;
    private float smoothSongSec = 0f;
    private long lastUpdateNs = 0L;
    private long lastHwPollNs = 0L;
    private float durationSec = 60f;

    public void init(Context ctx) {
        if (sfxReady) return;
        try {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            pool = new SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attrs).build();
            File dir = new File(ctx.getCacheDir(), "sfx_cache");
            if (!dir.exists()) dir.mkdirs();

            sfxIds[SFX_TICK]      = loadSynthWav(dir, "tick.wav", 680f, 880f, 0.055f, 0.35f, false);
            sfxIds[SFX_CONFIRM]   = loadSynthWav(dir, "confirm.wav", 523f, 1046f, 0.14f, 0.45f, false);
            sfxIds[SFX_STEP]      = loadSynthWav(dir, "step.wav", 240f, 120f, 0.045f, 0.25f, true);
            sfxIds[SFX_MARVELOUS] = loadSynthWav(dir, "marv.wav", 880f, 1320f, 0.075f, 0.30f, false);
            sfxIds[SFX_MISS]      = loadSynthWav(dir, "miss.wav", 180f, 95f, 0.16f, 0.42f, true);
            sfxIds[SFX_FANFARE]   = loadSynthFanfare(dir, "fanfare.wav");
            sfxReady = true;
        } catch (Throwable ignored) {}
    }

    public void playSfx(int id, float vol) {
        if (muted || !sfxReady || pool == null || id < 0 || id >= SFX_COUNT || sfxIds[id] == 0) return;
        pool.play(sfxIds[id], vol, vol, 1, 0, 1f);
    }

    public void setMuted(boolean m) {
        this.muted = m;
        applyVolumes();
    }

    public void setMusicVolume(float vol) {
        this.musicVolume = Math.max(0f, Math.min(1f, vol));
        applyVolumes();
    }

    public void setEq(int bassDb, int trebleDb) {
        this.eqBassDb = Math.max(-10, Math.min(10, bassDb));
        this.eqTrebleDb = Math.max(-10, Math.min(10, trebleDb));
        applyEqTo(songEq);
        applyEqTo(menuEq);
    }

    private void applyVolumes() {
        float songV = muted ? 0f : musicVolume;
        float menuV = muted ? 0f : (musicVolume * 0.48f);
        if (mp != null) {
            try { mp.setVolume(songV, songV); } catch (Throwable ignored) {}
        }
        if (menuMp != null) {
            try { menuMp.setVolume(menuV, menuV); } catch (Throwable ignored) {}
        }
        if (crowdMp != null) {
            float crowdV = muted ? 0f : Math.max(0.22f, musicVolume * 0.72f);
            try { crowdMp.setVolume(crowdV, crowdV); } catch (Throwable ignored) {}
        }
    }

    private Equalizer createEqFor(MediaPlayer player) {
        if (player == null) return null;
        try {
            int sid = player.getAudioSessionId();
            if (sid <= 0) return null;
            Equalizer eq = new Equalizer(0, sid);
            eq.setEnabled(true);
            applyEqTo(eq);
            return eq;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void applyEqTo(Equalizer eq) {
        if (eq == null) return;
        try {
            short bands = eq.getNumberOfBands();
            short[] range = eq.getBandLevelRange();
            if (bands <= 0 || range == null || range.length < 2) return;
            short minMb = range[0], maxMb = range[1];
            for (short b = 0; b < bands; b++) {
                int freqHz = eq.getCenterFreq(b) / 1000;
                float bassW = 0f, trebW = 0f;
                if (freqHz <= 120) {
                    bassW = 1.00f;
                } else if (freqHz <= 350) {
                    bassW = 0.65f;
                } else if (freqHz <= 1400) {
                    bassW = 0.12f; trebW = 0.12f;
                } else if (freqHz <= 5000) {
                    trebW = 0.65f;
                } else {
                    trebW = 1.00f;
                }
                int targetMb = Math.round((eqBassDb * bassW + eqTrebleDb * trebW) * 100f);
                short clamped = (short) Math.max(minMb, Math.min(maxMb, targetMb));
                eq.setBandLevel(b, clamped);
            }
        } catch (Throwable ignored) {}
    }

    private static void releaseEq(Equalizer eq) {
        if (eq == null) return;
        try { eq.setEnabled(false); } catch (Throwable ignored) {}
        try { eq.release(); } catch (Throwable ignored) {}
    }

    /** Starts or keeps playing the looping Menu BGM (either built-in Space Club raw OGG or a local saved audio file!). */
    public void ensureMenuBgm(Context ctx, String filePathOrNull, int fallbackRawResId) {
        String key = (filePathOrNull != null && !filePathOrNull.isEmpty() && new File(filePathOrNull).exists())
                ? ("file:" + filePathOrNull)
                : ("raw:" + fallbackRawResId);
        if (menuMp != null && key.equals(activeMenuKey)) {
            try {
                applyVolumes();
                if (!menuMp.isPlaying()) menuMp.start();
                return;
            } catch (Throwable ignored) {}
        }
        stopMenuBgm();
        try {
            MediaPlayer nm = new MediaPlayer();
            nm.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            if (key.startsWith("file:")) {
                nm.setDataSource(filePathOrNull);
            } else {
                android.content.res.AssetFileDescriptor afd = ctx.getResources().openRawResourceFd(fallbackRawResId);
                if (afd == null) return;
                nm.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close();
            }
            nm.setLooping(true);
            float mv = muted ? 0f : (musicVolume * 0.48f);
            nm.setVolume(mv, mv);
            nm.setOnErrorListener((p, w, e) -> true);
            nm.prepare();
            nm.start();
            menuMp = nm;
            menuEq = createEqFor(nm);
            activeMenuKey = key;
        } catch (Throwable t) {
            // If custom file failed to decode, fall back cleanly to built-in Space Club theme!
            if (key.startsWith("file:") && fallbackRawResId != 0) {
                ensureMenuBgm(ctx, null, fallbackRawResId);
            }
        }
    }

    public void pauseMenuBgm() {
        if (menuMp != null) {
            try { if (menuMp.isPlaying()) menuMp.pause(); } catch (Throwable ignored) {}
        }
    }

    public void stopMenuBgm() {
        activeMenuKey = "";
        releaseEq(menuEq);
        menuEq = null;
        if (menuMp != null) {
            try { menuMp.stop(); } catch (Throwable ignored) {}
            try { menuMp.release(); } catch (Throwable ignored) {}
            menuMp = null;
        }
    }

    /** Plays the grade-scaled results screen crowd reaction (0=F boo .. 8=S standing ovation). */
    public void playCrowdReaction(Context ctx, int gradeRank) {
        stopCrowdReaction();
        if (muted || ctx == null) return;
        int rank = Math.max(0, Math.min(8, gradeRank));
        try {
            int resId = ctx.getResources().getIdentifier("crowd_grade_" + rank, "raw", ctx.getPackageName());
            if (resId == 0) return;
            android.content.res.AssetFileDescriptor afd = ctx.getResources().openRawResourceFd(resId);
            if (afd == null) return;
            MediaPlayer cp = new MediaPlayer();
            cp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            cp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            float cv = Math.max(0.22f, musicVolume * 0.72f);
            cp.setVolume(cv, cv);
            cp.setOnCompletionListener(p -> {
                try { p.release(); } catch (Throwable ignored) {}
                if (crowdMp == p) crowdMp = null;
            });
            cp.setOnErrorListener((p, w, e) -> {
                try { p.release(); } catch (Throwable ignored) {}
                if (crowdMp == p) crowdMp = null;
                return true;
            });
            cp.setOnPreparedListener(p -> {
                if (crowdMp == p && !muted) {
                    try { p.start(); } catch (Throwable ignored) {}
                } else {
                    try { p.release(); } catch (Throwable ignored) {}
                }
            });
            crowdMp = cp;
            cp.prepareAsync();
        } catch (Throwable ignored) {}
    }

    public void stopCrowdReaction() {
        if (crowdMp != null) {
            try { crowdMp.stop(); } catch (Throwable ignored) {}
            try { crowdMp.release(); } catch (Throwable ignored) {}
            crowdMp = null;
        }
    }

    public boolean isMuted() { return muted; }

    public boolean hasVideoTrack() { return hasVideoTrack; }

    public void prepareSong(String audioPath, float fallbackDurationSec) throws Exception {
        prepareSong(audioPath, fallbackDurationSec, null);
    }

    public void prepareSong(String audioPath, float fallbackDurationSec, Surface videoSurface) throws Exception {
        prepareSong(audioPath, null, fallbackDurationSec, videoSurface);
    }

    public void prepareSong(String audioPath, String sidekickVideoPath, float fallbackDurationSec, Surface videoSurface) throws Exception {
        stopCrowdReaction();
        stopSong();
        this.durationSec = Math.max(5f, fallbackDurationSec);
        this.smoothSongSec = 0f;
        this.finished = false;
        this.hasVideoTrack = false;

        mp = new MediaPlayer();
        mp.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
        mp.setDataSource(audioPath);
        boolean useSidekick = (sidekickVideoPath != null && !sidekickVideoPath.isEmpty()
                && new File(sidekickVideoPath).exists());
        if (videoSurface != null && !useSidekick) {
            try { mp.setSurface(videoSurface); } catch (Throwable ignored) {}
        }
        mp.prepare();
        this.hasVideoTrack = (!useSidekick && mp.getVideoWidth() > 0 && mp.getVideoHeight() > 0);
        int durMs = mp.getDuration();
        if (durMs > 1000) {
            float hwDur = durMs / 1000f;
            // Never exceed the actual decoded audio duration computed by BeatAnalyzer!
            this.durationSec = (fallbackDurationSec > 8f) ? Math.min(hwDur, fallbackDurationSec) : hwDur;
        }
        float sv = muted ? 0f : musicVolume;
        mp.setVolume(sv, sv);
        songEq = createEqFor(mp);
        mp.setOnErrorListener((p, what, extra) -> {
            if (smoothSongSec >= durationSec - 4.0f || smoothSongSec > 15f) {
                finished = true;
                playing = false;
            }
            return true;
        });
        mp.setOnCompletionListener(p -> {
            // Whenever MediaPlayer reaches EOF after song started, end cleanly so gameplay NEVER hangs in silence!
            if (playing && (smoothSongSec >= 4.0f || durationSec < 12f)) {
                finished = true;
                playing = false;
            }
        });

        // Optional muted sidekick MediaPlayer for 3D Club Projector (NEVER impacts audio stability!)
        if (useSidekick && videoSurface != null) {
            try {
                videoMp = new MediaPlayer();
                videoMp.setDataSource(sidekickVideoPath);
                videoMp.setSurface(videoSurface);
                videoMp.setVolume(0f, 0f);
                videoMp.setLooping(true);
                videoMp.setOnErrorListener((p, what, extra) -> true);
                videoMp.prepare();
                if (videoMp.getVideoWidth() > 0 && videoMp.getVideoHeight() > 0) {
                    this.hasVideoTrack = true;
                } else {
                    try { videoMp.release(); } catch (Throwable ignored) {}
                    videoMp = null;
                }
            } catch (Throwable ignored) {
                if (videoMp != null) {
                    try { videoMp.release(); } catch (Throwable ignored2) {}
                    videoMp = null;
                }
            }
        }
        playing = false;
        lastUpdateNs = System.nanoTime();
    }

    public void startPreparedSong() {
        startPreparedSong(System.nanoTime());
    }

    public void startPreparedSong(long frameTimeNanos) {
        if (mp != null && !playing && !finished) {
            try {
                // Freshly prepared MediaPlayer is ALREADY pre-buffered at 0ms — do NOT call seekTo(0)
                // which flushes the hardware AAC/MP3 decoder pipeline and causes a start stutter!
                mp.start();
                if (videoMp != null) {
                    try { videoMp.start(); } catch (Throwable ignored) {}
                }
                smoothSongSec = 0f;
                playing = true;
                long now = (frameTimeNanos > 0L) ? frameTimeNanos : System.nanoTime();
                lastUpdateNs = now;
                lastHwPollNs = now; // Wait 150ms before first hw poll so audio HAL spins up cleanly!
            } catch (Throwable ignored) {}
        }
    }

    public void startSong(String audioPath, float fallbackDurationSec) throws Exception {
        prepareSong(audioPath, fallbackDurationSec);
        startPreparedSong();
    }

    public void pauseSong() {
        if (mp != null && playing) {
            try { mp.pause(); } catch (Throwable ignored) {}
            if (videoMp != null) { try { videoMp.pause(); } catch (Throwable ignored) {} }
            playing = false;
        }
    }

    public void resumeSong() {
        if (mp != null && !playing && !finished) {
            try { mp.start(); } catch (Throwable ignored) {}
            if (videoMp != null) { try { videoMp.start(); } catch (Throwable ignored) {} }
            playing = true;
            long now = System.nanoTime();
            lastUpdateNs = now;
            lastHwPollNs = 0L;
        }
    }

    public void stopSong() {
        playing = false;
        releaseEq(songEq);
        songEq = null;
        if (videoMp != null) {
            try { videoMp.stop(); } catch (Throwable ignored) {}
            try { videoMp.release(); } catch (Throwable ignored) {}
            videoMp = null;
        }
        if (mp != null) {
            try { mp.stop(); } catch (Throwable ignored) {}
            try { mp.release(); } catch (Throwable ignored) {}
            mp = null;
        }
    }

    public void releaseAll() {
        stopMenuBgm();
        stopCrowdReaction();
        stopSong();
        if (pool != null) {
            try { pool.release(); } catch (Throwable ignored) {}
            pool = null;
        }
    }

    /** Advance and return VSync-locked, anti-jitter clock-smoothed playback time in seconds. */
    public float updateAndGetSongSec(int audioOffsetMs) {
        return updateAndGetSongSec(audioOffsetMs, System.nanoTime());
    }

    /**
     * Uses Choreographer's exact hardware VSync timestamp (frameTimeNanos) for constant arrow velocity,
     * polling MediaPlayer.getCurrentPosition() only ~6x/sec (eliminating per-frame Binder IPC stalls)
     * with a 12ms deadband & gently clamped PLL drift correction so OS audio-HAL staircases never jitter arrows!
     */
    public float updateAndGetSongSec(int audioOffsetMs, long frameTimeNanos) {
        long now = (frameTimeNanos > 0L) ? frameTimeNanos : System.nanoTime();
        if (playing && mp != null) {
            float dt = (lastUpdateNs > 0L) ? ((now - lastUpdateNs) / 1_000_000_000f) : 0.0166667f;
            if (dt < 0f || dt > 0.1f) dt = 0.0166667f;
            smoothSongSec += dt;

            // Poll MediaPlayer hardware clock every ~150ms instead of every VSync (avoids Binder IPC hiccups!)
            if (lastHwPollNs == 0L || (now - lastHwPollNs) >= 150_000_000L) {
                lastHwPollNs = now;
                try {
                    float hwSec = mp.getCurrentPosition() / 1000f;
                    float err = hwSec - smoothSongSec;
                    if (Math.abs(err) > 0.14f) {
                        smoothSongSec = hwSec; // Snap on large seek / startup lag
                    } else if (Math.abs(err) > 0.012f) {
                        // Gentle deadbanded drift nudge (max +/- 2.5ms per 150ms poll = invisible to the eye!)
                        float step = Math.max(-0.0025f, Math.min(0.0025f, err * 0.18f));
                        smoothSongSec += step;
                    }
                } catch (Throwable ignored) {}
            }
        }
        lastUpdateNs = now;
        return smoothSongSec + (audioOffsetMs / 1000f);
    }

    public float getDurationSec() { return durationSec; }
    public boolean isFinished() { return finished; }
    public boolean isPlaying() { return playing; }

    private int loadSynthWav(File dir, String name, float f0, float f1, float durSec, float amp, boolean square) {
        try {
            File f = new File(dir, name);
            int sr = 22050;
            int n = Math.max(128, (int) (sr * durSec));
            short[] pcm = new short[n];
            double phase = 0;
            for (int i = 0; i < n; i++) {
                float t = i / (float) n;
                float freq = f0 + (f1 - f0) * t;
                phase += 2.0 * Math.PI * freq / sr;
                double w = Math.sin(phase);
                if (square) w = w >= 0 ? 0.8 : -0.8;
                double env = Math.pow(1.0 - t, 1.8);
                pcm[i] = (short) (w * env * amp * 32000.0);
            }
            writeWav(f, pcm, sr);
            return pool.load(f.getAbsolutePath(), 1);
        } catch (Throwable t) {
            return 0;
        }
    }

    private int loadSynthFanfare(File dir, String name) {
        try {
            File f = new File(dir, name);
            int sr = 22050;
            float dur = 0.72f;
            int n = (int) (sr * dur);
            short[] pcm = new short[n];
            float[] notes = {523.25f, 659.25f, 783.99f, 1046.5f};
            for (int i = 0; i < n; i++) {
                float t = i / (float) sr;
                int ni = Math.min(notes.length - 1, (int) (t / 0.14f));
                float nt = t - ni * 0.14f;
                float freq = notes[ni];
                double env = Math.exp(-nt * 5.2);
                double s = 0.65 * Math.sin(2 * Math.PI * freq * t) + 0.35 * Math.sin(4 * Math.PI * freq * t);
                pcm[i] = (short) (s * env * 0.45 * 32000.0);
            }
            writeWav(f, pcm, sr);
            return pool.load(f.getAbsolutePath(), 1);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static void writeWav(File out, short[] pcm, int sr) throws Exception {
        int dataBytes = pcm.length * 2;
        ByteBuffer hdr = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        hdr.put(new byte[]{'R', 'I', 'F', 'F'});
        hdr.putInt(36 + dataBytes);
        hdr.put(new byte[]{'W', 'A', 'V', 'E'});
        hdr.put(new byte[]{'f', 'm', 't', ' '});
        hdr.putInt(16);
        hdr.putShort((short) 1);
        hdr.putShort((short) 1);
        hdr.putInt(sr);
        hdr.putInt(sr * 2);
        hdr.putShort((short) 2);
        hdr.putShort((short) 16);
        hdr.put(new byte[]{'d', 'a', 't', 'a'});
        hdr.putInt(dataBytes);
        byte[] raw = new byte[dataBytes];
        ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(hdr.array());
            fos.write(raw);
        }
    }
}
