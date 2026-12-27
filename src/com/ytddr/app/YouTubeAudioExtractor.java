package com.ytddr.app;

import android.media.MediaMetadataRetriever;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resilient On-Device YouTube Audio Extractor for Android.
 *
 * Combines 4 extraction paths so both standard AND VEVO/licensed music videos work reliably:
 *  1. Live WebView Authenticated Stream Capture: passively sniffs real Chromium-signed
 *     googlevideo.com audio URLs (including BotGuard PO-token `pot=`, deciphered `n=`, cookies & UA)
 *     from our embedded YouTube browser's WebViewClient.shouldInterceptRequest().
 *  2. InnerTube ANDROID_VR (1.60.19 with fresh visitorData) — tries all audio formats (140, 139, 251, 18).
 *  3. On-demand muted WebView player trigger (waits up to 8s for YouTube's official player in WebView
 *     to fetch an authenticated audio stream or PO-token for the requested videoId).
 *  4. InnerTube IOS (20.10.4 with visitorData + captured PO-token if available) — supports direct MP4,
 *     HLS audio segment assembly, and adaptive `&range=` chunked downloads!
 */
public final class YouTubeAudioExtractor {

    private static final String TAG = "YTDDR_YT";

    public interface ProgressListener {
        void onProgress(String status, float fraction);
    }

    public interface WebViewBridge {
        void requestWebViewLoadAndPlay(String videoId);
        void stopWebViewPlayback();
    }

    public static final class ExtractedTrack {
        public String videoId = "";
        public String title = "YouTube Track";
        public String author = "YouTube";
        public float durationSec = 0f;
        public File audioFile;
        public String youtubeUrl = "";
    }

    public static final class CapturedWebStream {
        public final String videoId;
        public final String cleanUrl;
        public final String ext;
        public final String userAgent;
        public final String cookie;
        public final String origin;
        public final String referer;
        public final String poToken;
        public final long capturedAtMs;

        public CapturedWebStream(String videoId, String cleanUrl, String ext, String userAgent,
                                 String cookie, String origin, String referer, String poToken) {
            this.videoId = videoId;
            this.cleanUrl = cleanUrl;
            this.ext = ext;
            this.userAgent = userAgent;
            this.cookie = cookie;
            this.origin = origin;
            this.referer = referer;
            this.poToken = poToken;
            this.capturedAtMs = System.currentTimeMillis();
        }
    }

    private static final ConcurrentHashMap<String, CapturedWebStream> capturedStreams = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, CapturedWebStream> capturedVideoStreams = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, CapturedWebStream> capturedHlsStreams = new ConcurrentHashMap<>();
    private static volatile String latestPoToken = "";
    private static volatile String latestVisitorData = "";

    private static final Pattern[] ID_PATTERNS = {
            Pattern.compile("(?:v=|/v/|/embed/|/shorts/|youtu\\.be/)([A-Za-z0-9_-]{11})"),
            Pattern.compile("^([A-Za-z0-9_-]{11})$")
    };

    public static String extractVideoId(String input) {
        if (input == null) return null;
        String s = input.trim();
        for (Pattern p : ID_PATTERNS) {
            Matcher m = p.matcher(s);
            if (m.find()) return m.group(1);
        }
        return null;
    }

    /**
     * Called passively by MainActivity's WebViewClient.shouldInterceptRequest() whenever
     * the embedded YouTube browser loads a googlevideo.com/videoplayback resource.
     */
    public static void observeWebViewRequest(String currentVideoId, String rawUrl, String method,
                                             Map<String, String> headers, String cookie) {
        if (rawUrl == null) return;
        String vid = currentVideoId;
        if (vid == null || vid.isEmpty()) return;

        // 1. Capture live authenticated HLS (.m3u8) manifest from iOS-Safari non-MSE WebView (100% FULL SONG!)
        if (rawUrl.contains("manifest.googlevideo.com") || (rawUrl.contains("googlevideo.com") && rawUrl.contains(".m3u8"))) {
            String ua = headerIgnoreCase(headers, "User-Agent");
            if (ua == null || ua.isEmpty()) {
                ua = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1";
            }
            capturedHlsStreams.put(vid, new CapturedWebStream(vid, rawUrl, "ts", ua, cookie,
                    headerIgnoreCase(headers, "Origin"), headerIgnoreCase(headers, "Referer"), null));
            Log.e(TAG, "Captured live WebView HLS manifest for " + vid + "!");
            return;
        }

        if (!rawUrl.contains("googlevideo.com/videoplayback")) return;

        // 2. Log & extract PO-Token if present on ANY videoplayback request (even SABR or video requests!)
        String pot = getQueryParam(rawUrl, "pot");
        if (pot != null && !pot.isEmpty()) {
            latestPoToken = pot;
            Log.e(TAG, "Captured live PO-token (len=" + pot.length() + ") for " + currentVideoId);
        }

        String mime = getQueryParam(rawUrl, "mime");
        String itag = getQueryParam(rawUrl, "itag");
        boolean isSabr = rawUrl.contains("sabr=1");
        Log.e(TAG, "WV videoplayback method=" + method + " itag=" + itag + " mime=" + mime
                + " sabr=" + isSabr + " pot=" + (pot != null && !pot.isEmpty()));

        // Only capture GET non-SABR audio or progressive itag=18 streams for direct full-song download
        if (method != null && !"GET".equalsIgnoreCase(method)) return;
        if (isSabr) return;
        boolean isAudio = (mime != null && mime.toLowerCase().startsWith("audio/"))
                || "140".equals(itag) || "139".equals(itag) || "251".equals(itag)
                || "250".equals(itag) || "249".equals(itag);
        boolean isMuxed18 = "18".equals(itag) || (mime != null && mime.toLowerCase().contains("video/mp4") && rawUrl.contains("itag=18"));
        boolean isVideoMp4 = !isMuxed18 && ((mime != null && mime.toLowerCase().contains("video/mp4"))
                || "160".equals(itag) || "133".equals(itag) || "134".equals(itag));
        if (!isAudio && !isVideoMp4 && !isMuxed18) return;

        String clean = stripRangeParams(rawUrl);
        String ua = headerIgnoreCase(headers, "User-Agent");
        if (ua == null || ua.isEmpty()) {
            ua = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Mobile/15E148 Safari/604.1";
        }
        String origin = headerIgnoreCase(headers, "Origin");
        String referer = headerIgnoreCase(headers, "Referer");

        if (isVideoMp4) {
            CapturedWebStream vCap = new CapturedWebStream(vid, clean, "mp4", ua, cookie, origin, referer, pot);
            capturedVideoStreams.put(vid, vCap);
            return;
        }

        CapturedWebStream existing = capturedStreams.get(vid);
        String ext = isMuxed18 ? "mp4"
                : (((mime != null && mime.contains("webm")) || "251".equals(itag) || "250".equals(itag) || "249".equals(itag))
                ? "webm" : "m4a");
        if (existing != null && "m4a".equals(existing.ext) && !isAudio) return;

        CapturedWebStream cap = new CapturedWebStream(vid, clean, ext, ua, cookie, origin, referer, pot);
        capturedStreams.put(vid, cap);
        Log.e(TAG, "Captured WebView FULL audio URL! vid=" + vid + " itag=" + itag + " ext=" + ext);
    }

    public static CapturedWebStream getCapturedHls(String videoId) {
        if (videoId == null) return null;
        CapturedWebStream s = capturedHlsStreams.get(videoId);
        if (s != null && (System.currentTimeMillis() - s.capturedAtMs) > 25 * 60_000L) {
            capturedHlsStreams.remove(videoId);
            return null;
        }
        return s;
    }

    public static CapturedWebStream getCapturedStream(String videoId) {
        if (videoId == null) return null;
        CapturedWebStream s = capturedStreams.get(videoId);
        if (s != null && (System.currentTimeMillis() - s.capturedAtMs) > 25 * 60_000L) {
            capturedStreams.remove(videoId);
            return null;
        }
        return s;
    }

    public static ExtractedTrack downloadAudio(String urlOrId, File outDir,
                                               WebViewBridge webBridge,
                                               ProgressListener listener) throws Exception {
        String videoId = extractVideoId(urlOrId);
        if (videoId == null) {
            throw new IllegalArgumentException("Please enter or browse to a valid YouTube video URL.");
        }
        if (!outDir.exists()) outDir.mkdirs();

        ExtractedTrack track = new ExtractedTrack();
        track.videoId = videoId;
        track.youtubeUrl = "https://www.youtube.com/watch?v=" + videoId;

        // Check if already cached on disk & verify COMPLETE (not truncated 1MB stub!) playable audio!
        fetchOEmbedMeta(track);
        for (String ext : new String[]{"m4a", "webm", "mp4"}) {
            File cached = new File(outDir, "yt_" + videoId + "." + ext);
            if (cached.exists() && cached.length() > 200_000L) {
                float realDur = probeAudioDurationSec(cached);
                if (realDur >= 30f && isLikelyFullAudioFile(cached, 0L, realDur)) {
                    track.durationSec = realDur;
                    track.audioFile = cached;
                    if (listener != null) listener.onProgress("Using cached audio...", 0.55f);
                    return track;
                } else {
                    Log.e(TAG, "Purging truncated cached audio: " + cached.getName()
                            + " size=" + cached.length() + " headerDur=" + realDur + "s");
                    cached.delete();
                }
            }
        }

        if (listener != null) listener.onProgress("Fetching YouTube track info...", 0.06f);
        String visitorData = ensureVisitorData();

        String lastErr = "No playable audio stream found";

        // ---- STRATEGY 1: Already-captured live WebView authenticated audio stream (100% full song!) ----
        CapturedWebStream cap = getCapturedStream(videoId);
        if (cap != null) {
            if (listener != null) listener.onProgress("Downloading full authenticated YouTube audio...", 0.20f);
            try {
                File out = new File(outDir, "yt_" + videoId + "." + cap.ext);
                downloadWithFallback(cap.cleanUrl, cap.userAgent, cap.cookie, cap.origin, cap.referer, 0, out, listener);
                float d = probeAudioDurationSec(out);
                if (isLikelyFullAudioFile(out, parseClen(cap.cleanUrl), d)) {
                    if (d > 10f) track.durationSec = d;
                    track.audioFile = out;
                    Log.e(TAG, "FULL SONG via Strategy 1 (WebView cache): size=" + out.length() + " dur=" + d + "s");
                    return track;
                }
                Log.e(TAG, "Strategy 1 incomplete (" + out.length() + "B / dur=" + d + "s), retrying...");
                out.delete();
                capturedStreams.remove(videoId);
            } catch (Throwable t) {
                lastErr = t.getMessage();
                Log.w(TAG, "Strategy 1 (cached WebView stream) failed: " + lastErr);
                capturedStreams.remove(videoId);
            }
        }

        // ---- STRATEGY 2: Trigger non-MSE / iOS-Safari Chromium WebView (muted) so YouTube MUST serve non-SABR full progressive MP4 or HLS! ----
        if (webBridge != null) {
            if (listener != null) listener.onProgress("Authenticating full song via YouTube player...", 0.16f);
            try {
                webBridge.requestWebViewLoadAndPlay(videoId);
                long startMs = System.currentTimeMillis();
                long deadline = startMs + 11000L;
                CapturedWebStream hlsCap = null;
                while (System.currentTimeMillis() < deadline) {
                    cap = getCapturedStream(videoId);
                    hlsCap = getCapturedHls(videoId);
                    if (cap != null || hlsCap != null) break;
                    Thread.sleep(200);
                }
                webBridge.stopWebViewPlayback();

                if (cap != null) {
                    if (listener != null) listener.onProgress("Downloading full YouTube audio...", 0.30f);
                    File out = new File(outDir, "yt_" + videoId + "." + cap.ext);
                    downloadWithFallback(cap.cleanUrl, cap.userAgent, cap.cookie, cap.origin, cap.referer, 0, out, listener);
                    float d = probeAudioDurationSec(out);
                    if (isLikelyFullAudioFile(out, parseClen(cap.cleanUrl), d)) {
                        if (d > 10f) track.durationSec = d;
                        track.audioFile = out;
                        Log.e(TAG, "FULL SONG via Strategy 2 (WebView progressive): size=" + out.length() + " dur=" + d + "s");
                        return track;
                    }
                    Log.e(TAG, "Strategy 2 progressive incomplete (" + out.length() + "B / dur=" + d + "s)");
                    out.delete();
                }
                if (hlsCap != null) {
                    if (listener != null) listener.onProgress("Downloading full YouTube HLS audio...", 0.30f);
                    File hlsOut = new File(outDir, "yt_" + videoId + ".ts");
                    if (downloadHlsAudio(hlsCap.cleanUrl, hlsCap.userAgent, hlsOut, listener)) {
                        float d = probeAudioDurationSec(hlsOut);
                        if (d > 10f) track.durationSec = d;
                        track.audioFile = hlsOut;
                        Log.e(TAG, "FULL SONG via Strategy 2 (WebView HLS): size=" + hlsOut.length() + " dur=" + d + "s");
                        return track;
                    }
                }
            } catch (Throwable t) {
                lastErr = t.getMessage();
                Log.w(TAG, "Strategy 2 (WebView trigger) failed: " + lastErr);
                try { webBridge.stopWebViewPlayback(); } catch (Throwable ignored) {}
            }
        }

        String poToken = (latestPoToken != null && !latestPoToken.isEmpty()) ? latestPoToken : null;

        // ---- STRATEGY 3: InnerTube ANDROID_VR 1.65.10 (with captured PO-token if available — requires FULL song!) ----
        String vrUa = "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip";
        try {
            if (listener != null) listener.onProgress("Downloading YouTube VR audio stream...", 0.36f);
            PlayerResponse vrPr = queryInnerTube(videoId, "ANDROID_VR", "1.65.10", 28, 32, vrUa,
                    "Oculus", "Quest 3", "Android", "12L", visitorData, poToken);
            if (vrPr != null) {
                applyMeta(track, vrPr);
                File dl = tryDownloadCandidates(vrPr.candidates, vrUa, null, null, null, poToken, outDir, videoId, vrPr.durationSec, listener);
                if (dl != null) {
                    float d = probeAudioDurationSec(dl);
                    if (d > 10f) track.durationSec = d;
                    track.audioFile = dl;
                    return track;
                }
            }
        } catch (Throwable t) {
            lastErr = t.getMessage();
            Log.w(TAG, "Strategy 3 (ANDROID_VR) failed: " + lastErr);
        }

        // ---- STRATEGY 4: InnerTube IOS 20.10.4 (with PO-token + HLS full-song assembly!) ----
        String iosUa = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)";
        try {
            if (listener != null) listener.onProgress("Trying YouTube iOS audio stream...", 0.44f);
            PlayerResponse iosPr = queryInnerTube(videoId, "IOS", "20.10.4", 5, 0, iosUa,
                    "Apple", "iPhone16,2", "iPhone", "18.3.2.22D82", visitorData, poToken);
            if (iosPr != null) {
                applyMeta(track, iosPr);
                File dl = tryDownloadCandidates(iosPr.candidates, iosUa, null, null, null, poToken, outDir, videoId, iosPr.durationSec, listener);
                if (dl != null) {
                    float d = probeAudioDurationSec(dl);
                    if (d > 10f) track.durationSec = d;
                    track.audioFile = dl;
                    return track;
                }
                if (iosPr.hlsManifestUrl != null && !iosPr.hlsManifestUrl.isEmpty()) {
                    File hlsOut = new File(outDir, "yt_" + videoId + ".ts");
                    if (downloadHlsAudio(iosPr.hlsManifestUrl, iosUa, hlsOut, listener)) {
                        float d = probeAudioDurationSec(hlsOut);
                        if (d > 10f) track.durationSec = d;
                        track.audioFile = hlsOut;
                        return track;
                    }
                }
            }
        } catch (Throwable t) {
            lastErr = t.getMessage();
            Log.w(TAG, "Strategy 4 (IOS) failed: " + lastErr);
        }

        throw new RuntimeException("Could not download full song (" + lastErr
                + "). Tip: Tap Play on the video in the YouTube tab for 2 seconds, then hit Build Step Chart!");
    }

    // ---- Internal Models & Helpers ----

    private static final class StreamCandidate {
        String url;
        String ext;
        int itag;
        int bitrate;
        long contentLength;
    }

    private static final class PlayerResponse {
        String title;
        String author;
        float durationSec;
        String hlsManifestUrl;
        final List<StreamCandidate> candidates = new ArrayList<>();
        final List<StreamCandidate> videoCandidates = new ArrayList<>();
    }

    private static void applyMeta(ExtractedTrack track, PlayerResponse pr) {
        if (pr.title != null && !pr.title.isEmpty()) track.title = pr.title;
        if (pr.author != null && !pr.author.isEmpty()) track.author = pr.author;
        if (pr.durationSec > 1f) track.durationSec = pr.durationSec;
    }

    private static String ensureVisitorData() {
        if (latestVisitorData != null && !latestVisitorData.isEmpty()) return latestVisitorData;
        HttpURLConnection conn = null;
        try {
            URL url = new URL("https://www.youtube.com/youtubei/v1/visitor_id?prettyPrint=false");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(6000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent", "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L) gzip");
            byte[] body = "{\"context\":{\"client\":{\"clientName\":\"ANDROID_VR\",\"clientVersion\":\"1.65.10\"}}}".getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) { os.write(body); }
            if (conn.getResponseCode() == 200) {
                JSONObject o = new JSONObject(readStreamString(conn.getInputStream()));
                JSONObject rc = o.optJSONObject("responseContext");
                if (rc != null) {
                    latestVisitorData = rc.optString("visitorData", "");
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
        return latestVisitorData;
    }

    private static void fetchOEmbedMeta(ExtractedTrack track) {
        HttpURLConnection conn = null;
        try {
            String u = "https://www.youtube.com/oembed?url="
                    + URLEncoder.encode(track.youtubeUrl, "UTF-8") + "&format=json";
            conn = (HttpURLConnection) new URL(u).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() == 200) {
                JSONObject obj = new JSONObject(readStreamString(conn.getInputStream()));
                String t = obj.optString("title", "");
                String a = obj.optString("author_name", "");
                if (!t.isEmpty()) track.title = t;
                if (!a.isEmpty()) track.author = a;
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static PlayerResponse queryInnerTube(String videoId, String clientName, String clientVersion,
                                                 int clientNum, int sdkVer, String userAgent,
                                                 String deviceMake, String deviceModel,
                                                 String osName, String osVersion,
                                                 String visitorData, String poToken) throws Exception {
        JSONObject client = new JSONObject();
        client.put("clientName", clientName);
        client.put("clientVersion", clientVersion);
        client.put("hl", "en");
        client.put("gl", "US");
        if (sdkVer > 0) client.put("androidSdkVersion", sdkVer);
        if (deviceMake != null) client.put("deviceMake", deviceMake);
        if (deviceModel != null) client.put("deviceModel", deviceModel);
        if (osName != null) client.put("osName", osName);
        if (osVersion != null) client.put("osVersion", osVersion);
        if (visitorData != null && !visitorData.isEmpty()) client.put("visitorData", visitorData);

        JSONObject context = new JSONObject();
        context.put("client", client);

        JSONObject body = new JSONObject();
        body.put("videoId", videoId);
        body.put("context", context);
        body.put("contentCheckOk", true);
        body.put("racyCheckOk", true);
        if (poToken != null && !poToken.isEmpty()) {
            JSONObject sid = new JSONObject();
            sid.put("poToken", poToken);
            body.put("serviceIntegrityDimensions", sid);
        }

        URL url = new URL("https://www.youtube.com/youtubei/v1/player?prettyPrint=false");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(10000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("User-Agent", userAgent);
            conn.setRequestProperty("X-YouTube-Client-Name", String.valueOf(clientNum));
            conn.setRequestProperty("X-YouTube-Client-Version", clientVersion);
            if (visitorData != null && !visitorData.isEmpty()) {
                conn.setRequestProperty("X-Goog-Visitor-Id", visitorData);
            }

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (conn.getResponseCode() != 200) return null;

            JSONObject resp = new JSONObject(readStreamString(conn.getInputStream()));
            PlayerResponse pr = new PlayerResponse();
            JSONObject vd = resp.optJSONObject("videoDetails");
            if (vd != null) {
                pr.title = vd.optString("title", "");
                pr.author = vd.optString("author", "");
                pr.durationSec = (float) vd.optDouble("lengthSeconds", 0);
            }

            JSONObject sd = resp.optJSONObject("streamingData");
            if (sd == null) return pr;
            pr.hlsManifestUrl = sd.optString("hlsManifestUrl", "");

            // Priority order: audio streams (140, 139, 251, 250, 249, 18) — video sidekick fetched separately so audio is 100% stable!
            int[] preferredItags = {140, 139, 251, 250, 249, 18};
            JSONArray adaptive = sd.optJSONArray("adaptiveFormats");
            JSONArray muxed = sd.optJSONArray("formats");

            for (int targetItag : preferredItags) {
                addMatchingItag(pr.candidates, adaptive, targetItag);
                addMatchingItag(pr.candidates, muxed, targetItag);
            }
            // Also record lightweight H.264 MP4 video stream (160 = 144p, ~300KB, zero 403 cap!) for 3D club projector sidekick!
            addMatchingItag(pr.videoCandidates, adaptive, 160);
            addMatchingItag(pr.videoCandidates, adaptive, 133);
            addMatchingItag(pr.videoCandidates, adaptive, 134);
            return pr;
        } finally {
            conn.disconnect();
        }
    }

    private static List<StreamCandidate> filterByItag(List<StreamCandidate> all, int targetItag) {
        List<StreamCandidate> res = new ArrayList<>();
        for (StreamCandidate sc : all) {
            if (sc.itag == targetItag) res.add(sc);
        }
        return res;
    }

    /**
     * Best-effort optional sidekick video downloader for our 3D Club Wall Projector!
     * Grabs lightweight H.264 MP4 (itag=160 ~300KB, zero 403 cap, or captured WebView MP4) into yt_<id>_vid.mp4.
     * NEVER throws and NEVER blocks/breaks audio playback — returns null gracefully if unavailable!
     */
    public static File ensureOptionalProjectorVideo(String videoId, File outDir) {
        if (videoId == null || videoId.isEmpty() || outDir == null) return null;
        File vidFile = new File(outDir, "yt_" + videoId + "_vid.mp4");
        if (vidFile.exists() && vidFile.length() > 60_000L && hasVideoTrack(vidFile)) {
            return vidFile;
        }
        try {
            // 1. Prefer captured authenticated WebView video MP4 (higher res 360p!) if we sniffed one
            CapturedWebStream vCap = capturedVideoStreams.get(videoId);
            if (vCap != null && (System.currentTimeMillis() - vCap.capturedAtMs) < 20 * 60_000L) {
                try {
                    downloadWithFallback(vCap.cleanUrl, vCap.userAgent, vCap.cookie, vCap.origin, vCap.referer, 0, vidFile, null);
                    if (vidFile.exists() && vidFile.length() > 60_000L && hasVideoTrack(vidFile)) {
                        Log.e(TAG, "Projector video (WebView) ready: " + vidFile.getName() + " (" + vidFile.length() + "B)");
                        return vidFile;
                    }
                } catch (Throwable ignored) {
                    if (vidFile.exists()) vidFile.delete();
                }
            }
            // 2. Reliable zero-403 fallback: ANDROID_VR 1.65.10 itag=160 (144p H.264 MP4, ~300KB full track!)
            String visitorData = ensureVisitorData();
            String vrUa = "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip";
            PlayerResponse pr = queryInnerTube(videoId, "ANDROID_VR", "1.65.10", 28, 32, vrUa,
                    "Oculus", "Quest 3", "Android", "12L", visitorData, null);
            if (pr != null) {
                for (StreamCandidate sc : pr.videoCandidates) {
                    try {
                        downloadChunkedRange(sc.url, vrUa, null, null, null, sc.contentLength, vidFile, null);
                        if (vidFile.exists() && vidFile.length() > 60_000L && hasVideoTrack(vidFile)) {
                            Log.e(TAG, "Projector video (itag=" + sc.itag + ") ready: " + vidFile.getName() + " (" + vidFile.length() + "B)");
                            return vidFile;
                        }
                    } catch (Throwable ignored) {
                        if (vidFile.exists()) vidFile.delete();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** Returns true if the local media file contains a real decodable video track (e.g. MP4 for 3D projector). */
    public static boolean hasVideoTrack(File f) {
        if (f == null || !f.exists()) return false;
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(f.getAbsolutePath());
            String hv = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO);
            if ("yes".equalsIgnoreCase(hv)) return true;
            String vw = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            if (vw != null && !vw.isEmpty() && Integer.parseInt(vw) > 0) return true;
        } catch (Throwable ignored) {
        } finally {
            try { mmr.release(); } catch (Throwable ignored) {}
        }
        return false;
    }

    private static void addMatchingItag(List<StreamCandidate> list, JSONArray arr, int targetItag) {
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject f = arr.optJSONObject(i);
            if (f == null) continue;
            int itag = f.optInt("itag", -1);
            String u = f.optString("url", "");
            if (itag == targetItag && !u.isEmpty()) {
                StreamCandidate sc = new StreamCandidate();
                sc.url = u;
                sc.itag = itag;
                sc.bitrate = f.optInt("bitrate", 0);
                try { sc.contentLength = Long.parseLong(f.optString("contentLength", "0")); } catch (Throwable ignored) {}
                sc.ext = (itag == 251 || itag == 250 || itag == 249) ? "webm" : (itag == 18 ? "mp4" : "m4a");
                list.add(sc);
                return;
            }
        }
    }

    /** Probes real decoded duration (seconds) of a downloaded audio file via MediaMetadataRetriever. */
    public static float probeAudioDurationSec(File f) {
        if (f == null || !f.exists()) return 0f;
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(f.getAbsolutePath());
            String d = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (d != null && !d.isEmpty()) return Long.parseLong(d) / 1000f;
        } catch (Throwable ignored) {
        } finally {
            try { mmr.release(); } catch (Throwable ignored) {}
        }
        return 0f;
    }

    private static long parseClen(String url) {
        if (url == null) return 0L;
        String s = getQueryParam(url, "clen");
        if (s != null && !s.isEmpty()) {
            try { return Long.parseLong(s); } catch (NumberFormatException ignored) {}
        }
        return 0L;
    }

    /** Rejects YouTube's infamous 1,048,576-byte (64s) truncated stubs so we ALWAYS deliver the 100% full song! */
    private static boolean isLikelyFullAudioFile(File f, long expectedBytes, float headerDurSec) {
        if (f == null || !f.exists()) return false;
        long len = f.length();
        if (len < 120_000L) return false;
        if (expectedBytes > 100_000L && len < (long) (expectedBytes * 0.92)) return false;
        // Guard against exact 1MB (1048576B) unauthenticated range-cap truncation on songs > 75s!
        if (headerDurSec > 75f && len <= 1_060_000L && f.getName().endsWith(".m4a")) return false;
        if (headerDurSec > 85f && len < (long) (headerDurSec * 4800L)) return false;
        return true;
    }

    private static File tryDownloadCandidates(List<StreamCandidate> candidates, String ua,
                                              String cookie, String origin, String referer,
                                              String poToken,
                                              File outDir, String videoId, float expectedDurSec,
                                              ProgressListener listener) {
        for (StreamCandidate sc : candidates) {
            File out = new File(outDir, "yt_" + videoId + "." + sc.ext);
            try {
                String dlUrl = sc.url;
                if (poToken != null && !poToken.isEmpty() && !dlUrl.contains("pot=")) {
                    dlUrl += (dlUrl.contains("?") ? "&" : "?") + "pot=" + URLEncoder.encode(poToken, "UTF-8");
                }
                long clen = Math.max(sc.contentLength, parseClen(dlUrl));
                downloadWithFallback(dlUrl, ua, cookie, origin, referer, clen, out, listener);
                if (out.exists() && out.length() > 120_000L) {
                    float actualDur = probeAudioDurationSec(out);
                    float refDur = Math.max(expectedDurSec, actualDur);
                    if (actualDur >= 20f && isLikelyFullAudioFile(out, clen, refDur)) {
                        Log.e(TAG, "FULL SONG audio itag=" + sc.itag + " file=" + out.getName()
                                + " size=" + out.length() + "/" + clen + " dur=" + actualDur + "s");
                        return out;
                    }
                    Log.e(TAG, "Rejecting truncated candidate itag=" + sc.itag
                            + " size=" + out.length() + "/" + clen + " dur=" + actualDur + "s");
                    out.delete();
                }
            } catch (Throwable t) {
                Log.w(TAG, "Candidate itag=" + sc.itag + " failed: " + t.getMessage());
                if (out.exists()) out.delete();
            }
        }
        return null;
    }

    /**
     * Downloads a googlevideo.com stream, trying direct GET first, then adaptive `&range=start-end`
     * chunked downloading if the server rejects full-file GETs with HTTP 403!
     */
    private static void downloadWithFallback(String streamUrl, String ua, String cookie,
                                             String origin, String referer, long knownLen,
                                             File outFile, ProgressListener listener) throws Exception {
        // Always parse YouTube's exact full byte size from &clen=... so we NEVER accept a truncated song!
        if (knownLen <= 0) {
            String clenStr = getQueryParam(streamUrl, "clen");
            if (clenStr != null && !clenStr.isEmpty()) {
                try { knownLen = Long.parseLong(clenStr); } catch (NumberFormatException ignored) {}
            }
        }
        try {
            downloadDirect(streamUrl, ua, cookie, origin, referer, knownLen, outFile, listener);
            return;
        } catch (Exception directErr) {
            Log.w(TAG, "Direct download failed (" + directErr.getMessage() + "), trying chunked &range= (len=" + knownLen + ")...");
            downloadChunkedRange(streamUrl, ua, cookie, origin, referer, knownLen, outFile, listener);
        }
    }

    private static void downloadDirect(String streamUrl, String ua, String cookie,
                                       String origin, String referer, long knownLen, File outFile,
                                       ProgressListener listener) throws Exception {
        File tmpFile = new File(outFile.getAbsolutePath() + ".part");
        HttpURLConnection conn = openConn(streamUrl, ua, cookie, origin, referer);
        try {
            int code = conn.getResponseCode();
            if (code != 200 && code != 206) {
                throw new RuntimeException("HTTP " + code);
            }
            long total = conn.getContentLengthLong();
            if (total <= 0 && knownLen > 0) total = knownLen;
            long expectedFull = Math.max(total, knownLen);
            long downloaded = 0;
            byte[] buf = new byte[16384];
            try (InputStream in = new BufferedInputStream(conn.getInputStream());
                 FileOutputStream fos = new FileOutputStream(tmpFile)) {
                int r;
                while ((r = in.read(buf)) != -1) {
                    fos.write(buf, 0, r);
                    downloaded += r;
                    reportDownloadProgress(listener, downloaded, expectedFull);
                    if (downloaded > 48 * 1024 * 1024L) break;
                }
            }
            if (downloaded < 24_000) throw new RuntimeException("Stream too small (" + downloaded + "B)");
            if (expectedFull > 100_000L && downloaded < (long) (expectedFull * 0.92)) {
                throw new RuntimeException("Truncated direct stream (" + downloaded + "/" + expectedFull + "B)");
            }
            if (outFile.exists()) outFile.delete();
            if (!tmpFile.renameTo(outFile)) throw new RuntimeException("File finalize failed");
        } finally {
            conn.disconnect();
            if (tmpFile.exists()) tmpFile.delete();
        }
    }

    private static void downloadChunkedRange(String streamUrl, String ua, String cookie,
                                             String origin, String referer, long knownLen,
                                             File outFile, ProgressListener listener) throws Exception {
        File tmpFile = new File(outFile.getAbsolutePath() + ".part");
        long pos = 0;
        // 256KB chunks stay cleanly under YouTube's per-request range throttle!
        long chunk = 256 * 1024L;
        long maxBytes = (knownLen > 0) ? Math.min(knownLen, 48 * 1024 * 1024L) : 40 * 1024 * 1024L;
        int consecutiveErr = 0;

        try (FileOutputStream fos = new FileOutputStream(tmpFile)) {
            while (pos < maxBytes) {
                long end = Math.min(maxBytes - 1, pos + chunk - 1);
                String sep = streamUrl.contains("?") ? "&" : "?";
                String chunkUrl = streamUrl + sep + "range=" + pos + "-" + end;
                HttpURLConnection conn = openConn(chunkUrl, ua, cookie, origin, referer);
                try {
                    int code = conn.getResponseCode();
                    if (code != 200 && code != 206) {
                        if (consecutiveErr < 2) {
                            consecutiveErr++;
                            chunk = Math.max(131072L, chunk / 2);
                            try { Thread.sleep(160L * consecutiveErr); } catch (InterruptedException ignored) {}
                            continue;
                        }
                        // NEVER silently accept a truncated 1MB stub when we know the full song size!
                        if (knownLen > 100_000L && pos < (long) (knownLen * 0.92)) {
                            throw new RuntimeException("Truncated at " + pos + "/" + knownLen + "B (HTTP " + code + ")");
                        }
                        if (pos >= 256_000L && knownLen <= 0L) {
                            break;
                        }
                        throw new RuntimeException("HTTP " + code + " at " + pos + "/" + knownLen);
                    }
                    consecutiveErr = 0;
                    byte[] buf = new byte[16384];
                    long got = 0;
                    try (InputStream in = new BufferedInputStream(conn.getInputStream())) {
                        int r;
                        while ((r = in.read(buf)) != -1) {
                            fos.write(buf, 0, r);
                            got += r;
                        }
                    }
                    if (got <= 0) break;
                    long expected = (end - pos + 1);
                    pos += got;
                    reportDownloadProgress(listener, pos, knownLen);
                    if (got < expected && knownLen <= 0) break; // Reached EOF
                } finally {
                    conn.disconnect();
                }
            }
        } catch (Exception e) {
            if (tmpFile.exists()) tmpFile.delete();
            throw e;
        }

        if (pos < 120_000L) {
            if (tmpFile.exists()) tmpFile.delete();
            throw new RuntimeException("Chunked stream too small (" + pos + "/" + knownLen + "B)");
        }
        if (outFile.exists()) outFile.delete();
        if (!tmpFile.renameTo(outFile)) throw new RuntimeException("Chunked file finalize failed");
    }

    private static boolean downloadHlsAudio(String manifestUrl, String ua, File outFile, ProgressListener listener) {
        try {
            String master = httpGetString(manifestUrl, ua);
            // Find audio media playlist URI
            Matcher m = Pattern.compile("URI=\"(https://[^\"]+)\"").matcher(master);
            String subUrl = null;
            while (m.find()) {
                subUrl = m.group(1);
                if (subUrl.contains("itag/140") || subUrl.contains("itag/234") || subUrl.contains("audio")) break;
            }
            if (subUrl == null) {
                for (String line : master.split("\n")) {
                    if (line.trim().startsWith("https://")) { subUrl = line.trim(); break; }
                }
            }
            if (subUrl == null) return false;

            String playlist = httpGetString(subUrl, ua);
            List<String> segs = new ArrayList<>();
            for (String line : playlist.split("\n")) {
                String t = line.trim();
                if (t.startsWith("https://")) segs.add(t);
            }
            if (segs.isEmpty()) return false;

            File tmp = new File(outFile.getAbsolutePath() + ".part");
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                int maxSegs = Math.min(segs.size(), 360);
                for (int i = 0; i < maxSegs; i++) {
                    HttpURLConnection c = openConn(segs.get(i), ua, null, null, null);
                    try {
                        if (c.getResponseCode() != 200) return false;
                        byte[] buf = new byte[16384];
                        try (InputStream in = new BufferedInputStream(c.getInputStream())) {
                            int r;
                            while ((r = in.read(buf)) != -1) fos.write(buf, 0, r);
                        }
                    } finally {
                        c.disconnect();
                    }
                    if (listener != null) {
                        float f = 0.30f + 0.25f * ((i + 1f) / maxSegs);
                        listener.onProgress("Downloading HLS audio... " + (i + 1) + "/" + maxSegs, f);
                    }
                }
            }
            if (outFile.exists()) outFile.delete();
            return tmp.renameTo(outFile);
        } catch (Throwable t) {
            Log.w(TAG, "HLS audio failed: " + t.getMessage());
            return false;
        }
    }

    private static HttpURLConnection openConn(String urlStr, String ua, String cookie,
                                              String origin, String referer) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setInstanceFollowRedirects(true);
        conn.setConnectTimeout(9000);
        conn.setReadTimeout(15000);
        conn.setRequestProperty("User-Agent", ua != null ? ua : "Mozilla/5.0");
        conn.setRequestProperty("Accept", "*/*");
        conn.setRequestProperty("Accept-Encoding", "identity");
        if (cookie != null && !cookie.isEmpty()) conn.setRequestProperty("Cookie", cookie);
        if (origin != null && !origin.isEmpty()) conn.setRequestProperty("Origin", origin);
        if (referer != null && !referer.isEmpty()) conn.setRequestProperty("Referer", referer);
        return conn;
    }

    private static void reportDownloadProgress(ProgressListener listener, long downloaded, long total) {
        if (listener == null) return;
        float frac = (total > 0) ? (0.30f + 0.25f * Math.min(1f, downloaded / (float) total))
                : (0.30f + 0.22f * Math.min(1f, downloaded / 3_500_000f));
        listener.onProgress("Downloading audio... " + (downloaded / 1024) + " KB", frac);
    }

    private static String httpGetString(String urlStr, String ua) throws Exception {
        HttpURLConnection c = openConn(urlStr, ua, null, null, null);
        try {
            return readStreamString(c.getInputStream());
        } finally {
            c.disconnect();
        }
    }

    private static String stripRangeParams(String rawUrl) {
        int q = rawUrl.indexOf('?');
        if (q < 0) return rawUrl;
        String base = rawUrl.substring(0, q);
        String query = rawUrl.substring(q + 1);
        StringBuilder sb = new StringBuilder(base).append('?');
        boolean first = true;
        for (String pair : query.split("&")) {
            String key = pair.contains("=") ? pair.substring(0, pair.indexOf('=')) : pair;
            if ("range".equals(key) || "rn".equals(key) || "rbuf".equals(key) || "ump".equals(key)) continue;
            if (!first) sb.append('&');
            sb.append(pair);
            first = false;
        }
        return sb.toString();
    }

    private static String getQueryParam(String url, String key) {
        int q = url.indexOf('?');
        if (q < 0) return null;
        for (String pair : url.substring(q + 1).split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(key)) {
                try { return URLDecoder.decode(pair.substring(eq + 1), "UTF-8"); }
                catch (Throwable t) { return pair.substring(eq + 1); }
            }
        }
        return null;
    }

    private static String headerIgnoreCase(Map<String, String> headers, String name) {
        if (headers == null) return null;
        for (Map.Entry<String, String> e : headers.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(name)) return e.getValue();
        }
        return null;
    }

    private static String readStreamString(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int r;
        while ((r = in.read(buf)) != -1) bos.write(buf, 0, r);
        return bos.toString("UTF-8");
    }
}
