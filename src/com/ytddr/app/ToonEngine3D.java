package com.ytddr.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.opengl.GLES30;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import android.view.Surface;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Hardware-Accelerated OpenGL ES 2.0 Offscreen Cel-Shaded 3D Engine ("Cosmic Dance / Cel-Comic" Style).
 *
 * Unified 24-bit Z-Buffer Pipeline:
 *  1. 3D Nightclub Environment & 36-Person Live Animated Crowd (cel-shaded colored geometry + club rims!)
 *  2. True 3D Club Projector Wall (`GL_TEXTURE_EXTERNAL_OES` SurfaceTexture fed directly by MediaPlayer
 *     — ZERO YouTube UI chrome, 100% frame-synced, moves in true 3D perspective as camera orbits!)
 *  3. Up to 2 Smooth-Skinned Hero Dancers (inverted-hull comic ink outlines + 2-step cel halftone + neon rims!)
 *  4. Translucent Volumetric Projector Light Cones, Cosmic Ribbons, Glowsticks & 8-Style Particle FX!
 */
public final class ToonEngine3D {

    private static final String TAG = "YTDDR_TOON";

    // Character vertex layout: pos(3) + normal(3) + uv(2) + mat(2) = 10 floats
    private static final int FLOATS_PER_VERT = 10;
    private static final int STRIDE_BYTES = FLOATS_PER_VERT * 4;
    public static final int HERO_SLOTS = 2;
    public static final int CROWD_SLOTS = 19; // [0]=DJ, [1..18]=18 completely unique randomized crowd dancers!
    public static final int MAX_SLOTS = HERO_SLOTS + CROWD_SLOTS;
    private static final int MAX_HERO_VERTS = 42000;
    private static final int MAX_CROWD_VERTS = 36000;

    // Persistent offscreen PBuffer size (created ONCE so EGL context & MediaPlayer Surface NEVER tear down!)
    private static final int PBUF_W = 960;
    private static final int PBUF_H = 640;

    // 3D Nightclub architecture vertex layout: pos(3) + normal(3) + rgba(4) = 10 floats
    private static final int MAX_SCENE_VERTS = 48000;

    // Unlit FX / floor / aura vertex layout: pos(3) + rgba(4) = 7 floats
    private static final int MAX_FX_VERTS = 24000;

    private EGLDisplay eglDisplay = EGL14.EGL_NO_DISPLAY;
    private EGLContext eglContext = EGL14.EGL_NO_CONTEXT;
    private EGLSurface eglSurface = EGL14.EGL_NO_SURFACE;
    private boolean eglReady = false;
    private boolean eglFailed = false;
    private boolean es3Ready = false;

    // Hardware 4x MSAA Offscreen FBO -> single-sample RGBA8 Resolve FBO (100% spec-guaranteed on Adreno/Mali!)
    private int msaaFbo = 0;
    private int msaaColorRb = 0;
    private int msaaDepthRb = 0;
    private int resolveFbo = 0;
    private int resolveColorRb = 0;
    private int msaaSamples = 0;
    private static final int[] MSAA_INVALIDATE = {GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_DEPTH_ATTACHMENT};
    private static final int EGL_OPENGL_ES3_BIT_KHR = 0x0040;
    private static final int GL_TEXTURE_MAX_ANISOTROPY_EXT = 0x84FE;
    private static final int GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT = 0x84FF;

    private int bufW = PBUF_W, bufH = PBUF_H;
    private int renderW = PBUF_W, renderH = PBUF_H;
    private ByteBuffer pixelBuf;
    private Bitmap outBitmap;
    private boolean hasRenderedFrame = false;
    private final Paint blitPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Rect srcRect = new Rect();

    // GL Programs
    private int progCel = 0;
    private int progOutline = 0;
    private int progScene = 0;
    private int progVideo = 0;
    private int progFx = 0;

    private final int[] texIds = new int[MAX_SLOTS];
    private final int[] uploadedTexVersion = new int[MAX_SLOTS];
    private Bitmap[] crowdAtlases;
    private int[] crowdVersions;

    // Hardware SurfaceTexture for zero-UI 3D projected music video!
    private int videoTexId = 0;
    private SurfaceTexture videoSurfaceTex;
    private Surface videoSurface;
    private volatile boolean videoFrameAvailable = false;
    private volatile boolean videoActive = false;
    private final float[] videoTexMat = new float[16];
    private final float[] videoQuadData = new float[6 * 5]; // 2 tris x (pos3 + uv2)
    private boolean hasVideoQuad = false;
    private final FloatBuffer videoQuadBuf;

    // Uniform handles
    private int celMvp, celCam, celRimL, celRimR, celPulse, celDim, celTex;
    private int outMvp, outWidth, outColor;
    private int scMvp, scCam, scPulse;
    private int vidMvp, vidTexMat, vidTex, vidPulse, vidTime;
    private int fxMvp;

    // Staging buffers (slots 0..1 = Heroes, slots 2..11 = Modeled Crowd & DJ Archetypes!)
    private final float[][] slotData = new float[MAX_SLOTS][];
    private final int[] slotCap = new int[MAX_SLOTS];
    private final int[] slotVertCount = new int[MAX_SLOTS];
    private int activeSlot = 0;
    private final FloatBuffer meshBuf;

    private final float[] sceneData = new float[MAX_SCENE_VERTS * 10];
    private int sceneVertCount = 0;
    private final FloatBuffer sceneBuf;

    private final float[] fxData = new float[MAX_FX_VERTS * 7];
    private int fxVertCount = 0;
    private final FloatBuffer fxBuf;

    private final float[] auraData = new float[MAX_FX_VERTS * 7];
    private int auraVertCount = 0;
    private final FloatBuffer auraBuf;

    // Matrices
    private final float[] projMat = new float[16];
    private final float[] viewMat = new float[16];
    private final float[] rollMat = new float[16];
    private final float[] tmpViewMat = new float[16];
    private final float[] vpMat = new float[16];
    private float camX, camY, camZ;
    private float beatPulse;
    private float timeSec;

    // ---- GLSL Shaders ----

    private static final String VS_OUTLINE =
            "uniform mat4 uMVP;\n" +
            "uniform float uOutlineWidth;\n" +
            "attribute vec3 aPos;\n" +
            "attribute vec3 aNrm;\n" +
            "attribute vec2 aMat;\n" +
            "void main() {\n" +
            "  vec3 p = aPos + normalize(aNrm) * (uOutlineWidth * aMat.x);\n" +
            "  gl_Position = uMVP * vec4(p, 1.0);\n" +
            "}\n";

    private static final String FS_OUTLINE =
            "precision mediump float;\n" +
            "uniform vec4 uOutlineColor;\n" +
            "void main() {\n" +
            "  gl_FragColor = uOutlineColor;\n" +
            "}\n";

    private static final String VS_CEL =
            "uniform mat4 uMVP;\n" +
            "attribute vec3 aPos;\n" +
            "attribute vec3 aNrm;\n" +
            "attribute vec2 aUV;\n" +
            "attribute vec2 aMat;\n" +
            "varying vec3 vWorldPos;\n" +
            "varying vec3 vNrm;\n" +
            "varying vec2 vUV;\n" +
            "varying float vSpec;\n" +
            "void main() {\n" +
            "  vWorldPos = aPos;\n" +
            "  vNrm = normalize(aNrm);\n" +
            "  vUV = aUV;\n" +
            "  vSpec = aMat.y;\n" +
            "  gl_Position = uMVP * vec4(aPos, 1.0);\n" +
            "}\n";

    private static final String FS_CEL =
            "precision mediump float;\n" +
            "uniform sampler2D uTex;\n" +
            "uniform vec3 uCamPos;\n" +
            "uniform vec3 uRimL;\n" +
            "uniform vec3 uRimR;\n" +
            "uniform float uPulse;\n" +
            "uniform float uDimFactor;\n" +
            "varying vec3 vWorldPos;\n" +
            "varying vec3 vNrm;\n" +
            "varying vec2 vUV;\n" +
            "varying float vSpec;\n" +
            "void main() {\n" +
            "  vec4 tex = texture2D(uTex, vUV);\n" +
            "  vec3 N = normalize(vNrm);\n" +
            "  vec3 V = normalize(uCamPos - vWorldPos);\n" +
            "  vec3 L = normalize(vec3(0.48, 0.54, 0.69));\n" +
            "  float ndl = dot(N, L);\n" +
            "  float cel1 = smoothstep(0.06, 0.17, ndl);\n" +
            "  float cel2 = smoothstep(0.46, 0.58, ndl);\n" +
            "  vec3 shadowTint = tex.rgb * vec3(0.76, 0.50, 0.62) + vec3(0.05, 0.01, 0.04);\n" +
            "  vec3 midTone = tex.rgb * vec3(0.99, 0.96, 0.97);\n" +
            "  vec3 litTone = tex.rgb * vec3(1.10, 1.07, 1.04) + vec3(0.03, 0.02, 0.02);\n" +
            "  vec2 hc = mod(gl_FragCoord.xy, 7.0) - 3.5;\n" +
            "  float dotMask = smoothstep(2.2, 1.3, length(hc));\n" +
            "  float shadowFactor = (1.0 - cel1);\n" +
            "  vec3 shaded = mix(shadowTint, midTone, cel1);\n" +
            "  shaded = mix(shaded, litTone, cel2 * 0.52);\n" +
            "  shaded -= vec3(0.06, 0.05, 0.01) * dotMask * shadowFactor * 0.65;\n" +
            "  vec3 H = normalize(L + V);\n" +
            "  float ndh = max(0.0, dot(N, H));\n" +
            "  float specBand = smoothstep(0.76, 0.85, pow(ndh, 14.0)) * vSpec;\n" +
            "  shaded += vec3(1.0, 0.96, 0.92) * specBand * 0.62;\n" +
            "  if (uDimFactor > 0.01) {\n" +
            "    shaded = mix(shaded, shaded * vec3(0.55, 0.42, 0.72) + vec3(0.04, 0.01, 0.08), uDimFactor);\n" +
            "  }\n" +
            "  float fres = 1.0 - max(0.0, dot(N, V));\n" +
            "  float rimStep = smoothstep(0.58, 0.75, fres);\n" +
            "  float leftSide = smoothstep(-0.10, 0.48, -N.x);\n" +
            "  float rightSide = smoothstep(-0.10, 0.48, N.x);\n" +
            "  vec3 rimCol = uRimL * leftSide + uRimR * rightSide;\n" +
            "  float rimBoost = 0.72 + 0.30 * uPulse;\n" +
            "  shaded += rimCol * rimStep * rimBoost;\n" +
            "  gl_FragColor = vec4(clamp(shaded, 0.0, 1.0), tex.a);\n" +
            "}\n";

    // Stylized Cel-Shaded Club Environment & Live Crowd Shader (atmospheric depth fog + neon rims!)
    private static final String VS_SCENE =
            "uniform mat4 uMVP;\n" +
            "attribute vec3 aPos;\n" +
            "attribute vec3 aNrm;\n" +
            "attribute vec4 aCol;\n" +
            "varying vec3 vWorldPos;\n" +
            "varying vec3 vNrm;\n" +
            "varying vec4 vCol;\n" +
            "void main() {\n" +
            "  vWorldPos = aPos;\n" +
            "  vNrm = normalize(aNrm);\n" +
            "  vCol = aCol;\n" +
            "  gl_Position = uMVP * vec4(aPos, 1.0);\n" +
            "}\n";

    private static final String FS_SCENE =
            "precision mediump float;\n" +
            "uniform vec3 uCamPos;\n" +
            "uniform float uPulse;\n" +
            "varying vec3 vWorldPos;\n" +
            "varying vec3 vNrm;\n" +
            "varying vec4 vCol;\n" +
            "void main() {\n" +
            "  vec3 N = normalize(vNrm);\n" +
            "  vec3 V = normalize(uCamPos - vWorldPos);\n" +
            "  // Emissive marker: aCol.a > 0.995 means lit club geometry; aCol.a < 0.99 means glowing neon!\n" +
            "  if (vCol.a < 0.99) {\n" +
            "    gl_FragColor = vec4(vCol.rgb, 1.0);\n" +
            "    return;\n" +
            "  }\n" +
            "  vec3 L = normalize(vec3(0.35, 0.68, 0.64));\n" +
            "  float ndl = dot(N, L);\n" +
            "  float cel = smoothstep(0.02, 0.16, ndl);\n" +
            "  vec3 shadow = vCol.rgb * vec3(0.42, 0.30, 0.56) + vec3(0.02, 0.01, 0.05);\n" +
            "  vec3 lit = vCol.rgb * vec3(0.95, 0.92, 1.00);\n" +
            "  vec3 col = mix(shadow, lit, cel);\n" +
            "  // Subtle electric cyan / magenta club rim light on crowd & DJ!\n" +
            "  float fres = pow(1.0 - max(0.0, dot(N, V)), 2.4);\n" +
            "  vec3 rim = mix(vec3(0.05, 0.90, 1.0), vec3(1.0, 0.22, 0.65), step(0.0, vWorldPos.x));\n" +
            "  col += rim * fres * (0.45 + 0.30 * uPulse);\n" +
            "  // Soft moody nightclub atmospheric haze so background crowd & DJ never overpower hero dancers!\n" +
            "  float dist = length(vWorldPos - vec3(0.0, 1.0, 0.0));\n" +
            "  float fog = smoothstep(1.6, 5.8, dist) * 0.46;\n" +
            "  col = mix(col, vec3(0.07, 0.03, 0.14), fog);\n" +
            "  gl_FragColor = vec4(clamp(col, 0.0, 1.0), 1.0);\n" +
            "}\n";

    // Authentic 3D Nightclub Video Projector Shader (SurfaceTexture OES — ZERO YouTube UI, soft projected bloom!)
    private static final String VS_VIDEO =
            "uniform mat4 uMVP;\n" +
            "uniform mat4 uTexMat;\n" +
            "attribute vec3 aPos;\n" +
            "attribute vec2 aUV;\n" +
            "varying vec2 vUV;\n" +
            "varying vec2 vRawUV;\n" +
            "void main() {\n" +
            "  vRawUV = aUV;\n" +
            "  vUV = (uTexMat * vec4(aUV.x, 1.0 - aUV.y, 0.0, 1.0)).xy;\n" +
            "  gl_Position = uMVP * vec4(aPos, 1.0);\n" +
            "}\n";

    private static final String FS_VIDEO =
            "#extension GL_OES_EGL_image_external : require\n" +
            "precision mediump float;\n" +
            "uniform samplerExternalOES uVidTex;\n" +
            "uniform float uPulse;\n" +
            "uniform float uTime;\n" +
            "varying vec2 vUV;\n" +
            "varying vec2 vRawUV;\n" +
            "void main() {\n" +
            "  vec3 c = texture2D(uVidTex, vUV).rgb;\n" +
            "  // Projected-on-club-wall look: lifted darks, subtle cyan/magenta ambient spill, scanlines & soft edge vignette!\n" +
            "  float scan = 0.90 + 0.10 * sin(vRawUV.y * 220.0 + uTime * 6.0);\n" +
            "  vec2 d = (vRawUV - 0.5) * 2.0;\n" +
            "  float vig = clamp(1.0 - dot(d * vec2(0.85, 0.92), d * vec2(0.85, 0.92)) * 0.55, 0.15, 1.0);\n" +
            "  // Soft feathered projector edges so it melts naturally into the club wall\n" +
            "  float edgeX = smoothstep(0.0, 0.06, vRawUV.x) * smoothstep(1.0, 0.94, vRawUV.x);\n" +
            "  float edgeY = smoothstep(0.0, 0.08, vRawUV.y) * smoothstep(1.0, 0.92, vRawUV.y);\n" +
            "  vec3 proj = c * scan * vig * (0.88 + 0.16 * uPulse) + vec3(0.05, 0.02, 0.10);\n" +
            "  gl_FragColor = vec4(clamp(proj, 0.0, 1.0), edgeX * edgeY * 0.92);\n" +
            "}\n";

    private static final String VS_FX =
            "uniform mat4 uMVP;\n" +
            "attribute vec3 aPos;\n" +
            "attribute vec4 aCol;\n" +
            "varying vec4 vCol;\n" +
            "void main() {\n" +
            "  vCol = aCol;\n" +
            "  gl_Position = uMVP * vec4(aPos, 1.0);\n" +
            "}\n";

    private static final String FS_FX =
            "precision mediump float;\n" +
            "varying vec4 vCol;\n" +
            "void main() {\n" +
            "  gl_FragColor = vCol;\n" +
            "}\n";

    public ToonEngine3D() {
        for (int i = 0; i < MAX_SLOTS; i++) {
            int cap = (i < HERO_SLOTS) ? MAX_HERO_VERTS : MAX_CROWD_VERTS;
            slotCap[i] = cap;
            slotData[i] = new float[cap * FLOATS_PER_VERT];
            uploadedTexVersion[i] = -1;
        }
        meshBuf = ByteBuffer.allocateDirect(MAX_HERO_VERTS * FLOATS_PER_VERT * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        sceneBuf = ByteBuffer.allocateDirect(MAX_SCENE_VERTS * 10 * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        fxBuf = ByteBuffer.allocateDirect(MAX_FX_VERTS * 7 * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        auraBuf = ByteBuffer.allocateDirect(MAX_FX_VERTS * 7 * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        videoQuadBuf = ByteBuffer.allocateDirect(6 * 5 * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        Matrix.setIdentityM(videoTexMat, 0);
    }

    public void setCrowdAtlases(Bitmap[] atlases, int[] versions) {
        this.crowdAtlases = atlases;
        this.crowdVersions = versions;
    }

    /** Returns the hardware Surface for MediaPlayer to project zero-UI 3D music video directly onto the club wall! */
    public Surface getVideoSurface() {
        ensureInit(PBUF_W, PBUF_H);
        return videoSurface;
    }

    public void setVideoActive(boolean active) {
        this.videoActive = active;
        if (!active) this.videoFrameAvailable = false;
    }

    public boolean isVideoActive() {
        return videoActive && videoSurfaceTex != null;
    }

    public boolean ensureInit(int reqW, int reqH) {
        if (eglFailed) return false;
        // Dynamically fit target viewport inside our persistent PBuffer WITHOUT ever tearing down EGL/videoSurface!
        float aspect = Math.max(0.45f, reqW / (float) Math.max(1, reqH));
        int rw = Math.min(PBUF_W, Math.max(360, (reqW / 2) * 2));
        int rh = Math.min(PBUF_H, Math.max(240, (Math.round(rw / aspect) / 2) * 2));
        if (rh > PBUF_H) {
            rh = PBUF_H;
            rw = Math.min(PBUF_W, Math.max(320, (Math.round(rh * aspect) / 2) * 2));
        }
        renderW = rw;
        renderH = rh;
        if (eglReady) {
            srcRect.set(0, 0, renderW, renderH);
            return true;
        }
        bufW = PBUF_W;
        bufH = PBUF_H;
        try {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            int[] ver = new int[2];
            if (!EGL14.eglInitialize(eglDisplay, ver, 0, ver, 1)) {
                throw new RuntimeException("eglInitialize failed");
            }
            // Prefer OpenGL ES 3.0 so we can run Hardware 4x MSAA FBO + zero-bandwidth GMEM tile resolve!
            int[] cfgAttribsEs3 = {
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                    EGL14.EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT_KHR,
                    EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_DEPTH_SIZE, 24, EGL14.EGL_NONE
            };
            EGLConfig[] configs = new EGLConfig[1];
            int[] numCfg = new int[1];
            es3Ready = false;
            if (EGL14.eglChooseConfig(eglDisplay, cfgAttribsEs3, 0, configs, 0, 1, numCfg, 0) && numCfg[0] > 0) {
                int[] ctxAttribs3 = {EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE};
                eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs3, 0);
                if (eglContext != null && eglContext != EGL14.EGL_NO_CONTEXT) {
                    es3Ready = true;
                }
            }
            if (!es3Ready) {
                int[] cfgAttribsEs2 = {
                        EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                        EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                        EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8,
                        EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_ALPHA_SIZE, 8,
                        EGL14.EGL_DEPTH_SIZE, 24, EGL14.EGL_NONE
                };
                if (!EGL14.eglChooseConfig(eglDisplay, cfgAttribsEs2, 0, configs, 0, 1, numCfg, 0) || numCfg[0] <= 0) {
                    cfgAttribsEs2[13] = 16;
                    EGL14.eglChooseConfig(eglDisplay, cfgAttribsEs2, 0, configs, 0, 1, numCfg, 0);
                }
                int[] ctxAttribs2 = {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE};
                eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs2, 0);
            }
            int[] surfAttribs = {EGL14.EGL_WIDTH, bufW, EGL14.EGL_HEIGHT, bufH, EGL14.EGL_NONE};
            eglSurface = EGL14.eglCreatePbufferSurface(eglDisplay, configs[0], surfAttribs, 0);

            EGLDisplay prevD = EGL14.eglGetCurrentDisplay();
            EGLSurface prevDr = EGL14.eglGetCurrentSurface(EGL14.EGL_DRAW);
            EGLSurface prevRd = EGL14.eglGetCurrentSurface(EGL14.EGL_READ);
            EGLContext prevC = EGL14.eglGetCurrentContext();

            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                throw new RuntimeException("eglMakeCurrent failed");
            }
            initGlObjects();
            restoreEgl(prevD, prevDr, prevRd, prevC);

            pixelBuf = ByteBuffer.allocateDirect(bufW * bufH * 4).order(ByteOrder.nativeOrder());
            outBitmap = Bitmap.createBitmap(bufW, bufH, Bitmap.Config.ARGB_8888);
            srcRect.set(0, 0, renderW, renderH);
            eglReady = true;
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "ToonEngine3D EGL init failed: " + t.getMessage(), t);
            release();
            eglFailed = true;
            return false;
        }
    }

    private void initGlObjects() {
        progOutline = linkProgram(VS_OUTLINE, FS_OUTLINE);
        outMvp = GLES20.glGetUniformLocation(progOutline, "uMVP");
        outWidth = GLES20.glGetUniformLocation(progOutline, "uOutlineWidth");
        outColor = GLES20.glGetUniformLocation(progOutline, "uOutlineColor");

        progCel = linkProgram(VS_CEL, FS_CEL);
        celMvp = GLES20.glGetUniformLocation(progCel, "uMVP");
        celCam = GLES20.glGetUniformLocation(progCel, "uCamPos");
        celRimL = GLES20.glGetUniformLocation(progCel, "uRimL");
        celRimR = GLES20.glGetUniformLocation(progCel, "uRimR");
        celPulse = GLES20.glGetUniformLocation(progCel, "uPulse");
        celDim = GLES20.glGetUniformLocation(progCel, "uDimFactor");
        celTex = GLES20.glGetUniformLocation(progCel, "uTex");

        progScene = linkProgram(VS_SCENE, FS_SCENE);
        scMvp = GLES20.glGetUniformLocation(progScene, "uMVP");
        scCam = GLES20.glGetUniformLocation(progScene, "uCamPos");
        scPulse = GLES20.glGetUniformLocation(progScene, "uPulse");

        progVideo = linkProgram(VS_VIDEO, FS_VIDEO);
        vidMvp = GLES20.glGetUniformLocation(progVideo, "uMVP");
        vidTexMat = GLES20.glGetUniformLocation(progVideo, "uTexMat");
        vidTex = GLES20.glGetUniformLocation(progVideo, "uVidTex");
        vidPulse = GLES20.glGetUniformLocation(progVideo, "uPulse");
        vidTime = GLES20.glGetUniformLocation(progVideo, "uTime");

        progFx = linkProgram(VS_FX, FS_FX);
        fxMvp = GLES20.glGetUniformLocation(progFx, "uMVP");

        // Optional hardware Anisotropic Filtering (up to 4x) to eliminate angled texture shimmering!
        float aniso = 0f;
        try {
            String exts = GLES20.glGetString(GLES20.GL_EXTENSIONS);
            if (exts != null && exts.contains("GL_EXT_texture_filter_anisotropic")) {
                float[] maxA = new float[1];
                GLES20.glGetFloatv(GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT, maxA, 0);
                aniso = Math.min(4f, maxA[0]);
            }
        } catch (Throwable ignored) {}

        GLES20.glGenTextures(MAX_SLOTS, texIds, 0);
        for (int i = 0; i < MAX_SLOTS; i++) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[i]);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            if (aniso >= 2f) {
                GLES20.glTexParameterf(GLES20.GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, aniso);
            }
            uploadedTexVersion[i] = -1;
        }

        // Hardware 4x MSAA Offscreen FBO (with clean 2x -> 0x fallback)
        if (es3Ready) {
            initMsaaFbo();
        }

        // External OES texture for hardware-decoded 3D club projector video!
        int[] vIds = new int[1];
        GLES20.glGenTextures(1, vIds, 0);
        videoTexId = vIds[0];
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, videoTexId);
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

        videoSurfaceTex = new SurfaceTexture(videoTexId);
        videoSurfaceTex.setOnFrameAvailableListener(st -> videoFrameAvailable = true);
        videoSurface = new Surface(videoSurfaceTex);
    }

    private void initMsaaFbo() {
        try {
            int[] maxSamp = new int[1];
            GLES30.glGetIntegerv(GLES30.GL_MAX_SAMPLES, maxSamp, 0);
            int cap = Math.min(4, maxSamp[0]);
            int[] candidates = (cap >= 4) ? new int[]{4, 2} : (cap >= 2 ? new int[]{2} : new int[0]);

            for (int samples : candidates) {
                int[] fbos = new int[2];
                int[] rbs = new int[3];
                GLES30.glGenFramebuffers(2, fbos, 0);
                GLES30.glGenRenderbuffers(3, rbs, 0);

                // 1. Multisampled render FBO (4x RGBA8 color + 4x DEPTH24)
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbos[0]);

                GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, rbs[0]);
                GLES30.glRenderbufferStorageMultisample(GLES30.GL_RENDERBUFFER, samples, GLES30.GL_RGBA8, bufW, bufH);
                GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_RENDERBUFFER, rbs[0]);

                GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, rbs[1]);
                GLES30.glRenderbufferStorageMultisample(GLES30.GL_RENDERBUFFER, samples, GLES30.GL_DEPTH_COMPONENT24, bufW, bufH);
                GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_DEPTH_ATTACHMENT, GLES30.GL_RENDERBUFFER, rbs[1]);

                int statusMsaa = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER);

                // 2. Single-sample RGBA8 resolve FBO (exact format match for glBlitFramebuffer on all GPUs!)
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbos[1]);
                GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, rbs[2]);
                GLES30.glRenderbufferStorage(GLES30.GL_RENDERBUFFER, GLES30.GL_RGBA8, bufW, bufH);
                GLES30.glFramebufferRenderbuffer(GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_RENDERBUFFER, rbs[2]);
                int statusResolve = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER);

                GLES30.glBindRenderbuffer(GLES30.GL_RENDERBUFFER, 0);
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0);

                if (statusMsaa == GLES30.GL_FRAMEBUFFER_COMPLETE && statusResolve == GLES30.GL_FRAMEBUFFER_COMPLETE) {
                    msaaFbo = fbos[0];
                    msaaColorRb = rbs[0];
                    msaaDepthRb = rbs[1];
                    resolveFbo = fbos[1];
                    resolveColorRb = rbs[2];
                    msaaSamples = samples;
                    Log.i(TAG, "Hardware " + msaaSamples + "x MSAA enabled (" + bufW + "x" + bufH + ")");
                    return;
                } else {
                    GLES30.glDeleteRenderbuffers(3, rbs, 0);
                    GLES30.glDeleteFramebuffers(2, fbos, 0);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "MSAA FBO unavailable, falling back to non-MSAA: " + t.getMessage());
            msaaFbo = 0;
            msaaSamples = 0;
        }
    }

    private static int compileShader(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) {
            String log = GLES20.glGetShaderInfoLog(s);
            GLES20.glDeleteShader(s);
            throw new RuntimeException("Shader error: " + log);
        }
        return s;
    }

    private static int linkProgram(String vs, String fs) {
        int v = compileShader(GLES20.GL_VERTEX_SHADER, vs);
        int f = compileShader(GLES20.GL_FRAGMENT_SHADER, fs);
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, v);
        GLES20.glAttachShader(p, f);
        GLES20.glLinkProgram(p);
        GLES20.glDeleteShader(v);
        GLES20.glDeleteShader(f);
        return p;
    }

    public void beginFrame(RectF viewport, float ex, float ey, float ez,
                           float cx, float cy, float cz, float fovDeg, float pulse) {
        beginFrame(viewport, ex, ey, ez, cx, cy, cz, fovDeg, 0f, pulse);
    }

    public void beginFrame(RectF viewport, float ex, float ey, float ez,
                           float cx, float cy, float cz, float fovDeg, float rollDeg, float pulse) {
        for (int i = 0; i < MAX_SLOTS; i++) slotVertCount[i] = 0;
        activeSlot = 0;
        sceneVertCount = 0;
        fxVertCount = 0;
        auraVertCount = 0;
        hasVideoQuad = false;
        camX = ex; camY = ey; camZ = ez;
        beatPulse = pulse;
        timeSec += 0.016f;

        float aspect = Math.max(0.4f, viewport.width() / Math.max(1f, viewport.height()));
        Matrix.perspectiveM(projMat, 0, fovDeg, aspect, 0.15f, 38f);
        projMat[5] = -projMat[5];

        Matrix.setLookAtM(viewMat, 0, ex, ey, ez, cx, cy, cz, 0f, 1f, 0f);
        if (Math.abs(rollDeg) > 0.01f) {
            Matrix.setRotateM(rollMat, 0, rollDeg, 0f, 0f, 1f);
            Matrix.multiplyMM(tmpViewMat, 0, rollMat, 0, viewMat, 0);
            System.arraycopy(tmpViewMat, 0, viewMat, 0, 16);
        }
        Matrix.multiplyMM(vpMat, 0, projMat, 0, viewMat, 0);
    }

    public void setActiveSlot(int slot) {
        this.activeSlot = Math.max(0, Math.min(MAX_SLOTS - 1, slot));
    }

    /** Sets the 3D world-space quad for the nightclub wall video projector (TL, BL, BR, TR)! */
    public void setVideoProjectorQuad(float x0, float y0, float z0,
                                      float x1, float y1, float z1,
                                      float x2, float y2, float z2,
                                      float x3, float y3, float z3) {
        int o = 0;
        // Tri 1: TL(0,0), BL(0,1), BR(1,1)
        videoQuadData[o++] = x0; videoQuadData[o++] = y0; videoQuadData[o++] = z0; videoQuadData[o++] = 0f; videoQuadData[o++] = 0f;
        videoQuadData[o++] = x1; videoQuadData[o++] = y1; videoQuadData[o++] = z1; videoQuadData[o++] = 0f; videoQuadData[o++] = 1f;
        videoQuadData[o++] = x2; videoQuadData[o++] = y2; videoQuadData[o++] = z2; videoQuadData[o++] = 1f; videoQuadData[o++] = 1f;
        // Tri 2: TL(0,0), BR(1,1), TR(1,0)
        videoQuadData[o++] = x0; videoQuadData[o++] = y0; videoQuadData[o++] = z0; videoQuadData[o++] = 0f; videoQuadData[o++] = 0f;
        videoQuadData[o++] = x2; videoQuadData[o++] = y2; videoQuadData[o++] = z2; videoQuadData[o++] = 1f; videoQuadData[o++] = 1f;
        videoQuadData[o++] = x3; videoQuadData[o++] = y3; videoQuadData[o++] = z3; videoQuadData[o++] = 1f; videoQuadData[o++] = 0f;
        hasVideoQuad = true;
    }

    /** Adds a cel-shaded 3D nightclub scenery / crowd triangle (set alpha < 0.99 for glowing neon!). */
    public void addSceneTri(float x0, float y0, float z0, float nx0, float ny0, float nz0,
                            float x1, float y1, float z1, float nx1, float ny1, float nz1,
                            float x2, float y2, float z2, float nx2, float ny2, float nz2,
                            float r, float g, float b, float a) {
        if (sceneVertCount + 3 > MAX_SCENE_VERTS) return;
        int o = sceneVertCount * 10;
        sceneData[o] = x0; sceneData[o + 1] = y0; sceneData[o + 2] = z0;
        sceneData[o + 3] = nx0; sceneData[o + 4] = ny0; sceneData[o + 5] = nz0;
        sceneData[o + 6] = r; sceneData[o + 7] = g; sceneData[o + 8] = b; sceneData[o + 9] = a;
        o += 10;
        sceneData[o] = x1; sceneData[o + 1] = y1; sceneData[o + 2] = z1;
        sceneData[o + 3] = nx1; sceneData[o + 4] = ny1; sceneData[o + 5] = nz1;
        sceneData[o + 6] = r; sceneData[o + 7] = g; sceneData[o + 8] = b; sceneData[o + 9] = a;
        o += 10;
        sceneData[o] = x2; sceneData[o + 1] = y2; sceneData[o + 2] = z2;
        sceneData[o + 3] = nx2; sceneData[o + 4] = ny2; sceneData[o + 5] = nz2;
        sceneData[o + 6] = r; sceneData[o + 7] = g; sceneData[o + 8] = b; sceneData[o + 9] = a;
        sceneVertCount += 3;
    }

    public void addSceneQuadFlat(float x0, float y0, float z0, float x1, float y1, float z1,
                                 float x2, float y2, float z2, float x3, float y3, float z3,
                                 float r, float g, float b, float a) {
        float e1x = x1 - x0, e1y = y1 - y0, e1z = z1 - z0;
        float e2x = x2 - x0, e2y = y2 - y0, e2z = z2 - z0;
        float nx = e1y * e2z - e1z * e2y;
        float ny = e1z * e2x - e1x * e2z;
        float nz = e1x * e2y - e1y * e2x;
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l > 1e-5f) { nx /= l; ny /= l; nz /= l; } else { ny = 1f; }
        addSceneTri(x0, y0, z0, nx, ny, nz, x1, y1, z1, nx, ny, nz, x2, y2, z2, nx, ny, nz, r, g, b, a);
        addSceneTri(x0, y0, z0, nx, ny, nz, x2, y2, z2, nx, ny, nz, x3, y3, z3, nx, ny, nz, r, g, b, a);
    }

    public void addTri(float x0, float y0, float z0, float nx0, float ny0, float nz0, float u0, float v0,
                       float x1, float y1, float z1, float nx1, float ny1, float nz1, float u1, float v1,
                       float x2, float y2, float z2, float nx2, float ny2, float nz2, float u2, float v2,
                       float outlineScale, float specStrength) {
        int slot = activeSlot;
        int vc = slotVertCount[slot];
        if (vc + 3 > slotCap[slot]) return;
        float[] md = slotData[slot];
        int o = vc * FLOATS_PER_VERT;
        md[o] = x0; md[o + 1] = y0; md[o + 2] = z0;
        md[o + 3] = nx0; md[o + 4] = ny0; md[o + 5] = nz0;
        md[o + 6] = u0; md[o + 7] = v0; md[o + 8] = outlineScale; md[o + 9] = specStrength;
        o += FLOATS_PER_VERT;
        md[o] = x1; md[o + 1] = y1; md[o + 2] = z1;
        md[o + 3] = nx1; md[o + 4] = ny1; md[o + 5] = nz1;
        md[o + 6] = u1; md[o + 7] = v1; md[o + 8] = outlineScale; md[o + 9] = specStrength;
        o += FLOATS_PER_VERT;
        md[o] = x2; md[o + 1] = y2; md[o + 2] = z2;
        md[o + 3] = nx2; md[o + 4] = ny2; md[o + 5] = nz2;
        md[o + 6] = u2; md[o + 7] = v2; md[o + 8] = outlineScale; md[o + 9] = specStrength;
        slotVertCount[slot] = vc + 3;
    }

    public void addFxTri(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2,
                         float r, float g, float b, float a) {
        if (fxVertCount + 3 > MAX_FX_VERTS) return;
        int o = fxVertCount * 7;
        fxData[o] = x0; fxData[o + 1] = y0; fxData[o + 2] = z0; fxData[o + 3] = r; fxData[o + 4] = g; fxData[o + 5] = b; fxData[o + 6] = a;
        o += 7;
        fxData[o] = x1; fxData[o + 1] = y1; fxData[o + 2] = z1; fxData[o + 3] = r; fxData[o + 4] = g; fxData[o + 5] = b; fxData[o + 6] = a;
        o += 7;
        fxData[o] = x2; fxData[o + 1] = y2; fxData[o + 2] = z2; fxData[o + 3] = r; fxData[o + 4] = g; fxData[o + 5] = b; fxData[o + 6] = a;
        fxVertCount += 3;
    }

    public void addFxQuad(float x0, float y0, float z0, float x1, float y1, float z1,
                          float x2, float y2, float z2, float x3, float y3, float z3,
                          float r, float g, float b, float a) {
        addFxTri(x0, y0, z0, x1, y1, z1, x2, y2, z2, r, g, b, a);
        addFxTri(x0, y0, z0, x2, y2, z2, x3, y3, z3, r, g, b, a);
    }

    public void addAuraTri(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2,
                           float r, float g, float b, float a) {
        addAuraTriGrad(x0, y0, z0, r, g, b, a, x1, y1, z1, r, g, b, a, x2, y2, z2, r, g, b, a);
    }

    /** Adds a per-vertex RGBA gradient triangle to the depth-tested translucent pass (ideal for feathered floor fog!). */
    public void addAuraTriGrad(float x0, float y0, float z0, float r0, float g0, float b0, float a0,
                               float x1, float y1, float z1, float r1, float g1, float b1, float a1,
                               float x2, float y2, float z2, float r2, float g2, float b2, float a2) {
        if (auraVertCount + 3 > MAX_FX_VERTS) return;
        int o = auraVertCount * 7;
        auraData[o] = x0; auraData[o + 1] = y0; auraData[o + 2] = z0; auraData[o + 3] = r0; auraData[o + 4] = g0; auraData[o + 5] = b0; auraData[o + 6] = a0;
        o += 7;
        auraData[o] = x1; auraData[o + 1] = y1; auraData[o + 2] = z1; auraData[o + 3] = r1; auraData[o + 4] = g1; auraData[o + 5] = b1; auraData[o + 6] = a1;
        o += 7;
        auraData[o] = x2; auraData[o + 1] = y2; auraData[o + 2] = z2; auraData[o + 3] = r2; auraData[o + 4] = g2; auraData[o + 5] = b2; auraData[o + 6] = a2;
        auraVertCount += 3;
    }

    public void addAuraQuad(float x0, float y0, float z0, float x1, float y1, float z1,
                            float x2, float y2, float z2, float x3, float y3, float z3,
                            float r, float g, float b, float a) {
        addAuraTri(x0, y0, z0, x1, y1, z1, x2, y2, z2, r, g, b, a);
        addAuraTri(x0, y0, z0, x2, y2, z2, x3, y3, z3, r, g, b, a);
    }

    /** Zero-cost (<0.4ms) cached blit of the last rendered 3D stage frame — keeps arrows locked at 60fps VSync! */
    public boolean blitLastFrame(Canvas canvas, RectF dstViewport) {
        if (!eglReady || !hasRenderedFrame || outBitmap == null) return false;
        srcRect.set(0, 0, renderW, renderH);
        canvas.drawBitmap(outBitmap, srcRect, dstViewport, blitPaint);
        return true;
    }

    public void renderToCanvas(Canvas canvas, RectF dstViewport, Bitmap atlas0, int ver0) {
        renderToCanvas(canvas, dstViewport, atlas0, ver0, null, -1);
    }

    public void renderToCanvas(Canvas canvas, RectF dstViewport,
                               Bitmap atlas0, int ver0, Bitmap atlas1, int ver1) {
        if (!ensureInit(Math.round(dstViewport.width()), Math.round(dstViewport.height()))) return;

        EGLDisplay prevD = EGL14.eglGetCurrentDisplay();
        EGLSurface prevDr = EGL14.eglGetCurrentSurface(EGL14.EGL_DRAW);
        EGLSurface prevRd = EGL14.eglGetCurrentSurface(EGL14.EGL_READ);
        EGLContext prevC = EGL14.eglGetCurrentContext();

        if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) return;

        try {
            if (msaaFbo != 0) {
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, msaaFbo);
            } else {
                GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            }
            GLES20.glViewport(0, 0, renderW, renderH);
            GLES20.glClearColor(0f, 0f, 0f, 0f);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glDepthFunc(GLES20.GL_LEQUAL);
            GLES20.glEnable(GLES20.GL_BLEND);
            GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
            GLES20.glFrontFace(GLES20.GL_CW);

            uploadAtlasIfNeeded(0, atlas0, ver0);
            uploadAtlasIfNeeded(1, atlas1, ver1);
            if (crowdAtlases != null && crowdVersions != null) {
                int n = Math.min(CROWD_SLOTS, Math.min(crowdAtlases.length, crowdVersions.length));
                for (int i = 0; i < n; i++) {
                    uploadAtlasIfNeeded(HERO_SLOTS + i, crowdAtlases[i], crowdVersions[i]);
                }
            }

            // Latch latest hardware-decoded video frame into OES texture if MediaPlayer produced one!
            if (videoSurfaceTex != null && videoFrameAvailable) {
                try {
                    videoSurfaceTex.updateTexImage();
                    videoSurfaceTex.getTransformMatrix(videoTexMat);
                    videoFrameAvailable = false;
                } catch (Throwable ignored) {}
            }

            // 1. Opaque Floor / Stage Pedestal
            if (fxVertCount > 0) {
                fxBuf.position(0);
                fxBuf.put(fxData, 0, fxVertCount * 7);
                fxBuf.position(0);
                drawFxBuffer(fxBuf, fxVertCount, true);
            }

            // 2. 3D Nightclub Environment: DJ Booth, Speakers, Neon Bar & VIP Lounge!
            if (sceneVertCount > 0) {
                sceneBuf.position(0);
                sceneBuf.put(sceneData, 0, sceneVertCount * 10);
                sceneBuf.position(0);
                drawSceneBuffer(sceneVertCount);
            }

            // 3. True 3D Projected YouTube Music Video on the Club Back Wall (ZERO UI chrome!)
            if (hasVideoQuad && videoActive && videoTexId != 0) {
                drawVideoProjectorQuad();
            }

            // 4. All Modeled Skinned Characters (Slots 0..1 = Hero Dancers, Slots 2..11 = Randomized Modeled Crowd & DJ!)
            for (int slot = 0; slot < MAX_SLOTS; slot++) {
                int vc = slotVertCount[slot];
                if (vc <= 0) continue;
                meshBuf.position(0);
                meshBuf.put(slotData[slot], 0, vc * FLOATS_PER_VERT);
                meshBuf.position(0);
                drawCharacterSlot(slot, vc);
            }

            // 5. Translucent Volumetric Light Cones, Cosmic Ribbons, Glowsticks & Particle FX!
            if (auraVertCount > 0) {
                auraBuf.position(0);
                auraBuf.put(auraData, 0, auraVertCount * 7);
                auraBuf.position(0);
                drawFxBuffer(auraBuf, auraVertCount, false);
            }

            // Resolve Hardware 4x MSAA FBO into single-sample RGBA8 Resolve FBO & discard MSAA tiles!
            if (msaaFbo != 0 && resolveFbo != 0) {
                GLES30.glBindFramebuffer(GLES30.GL_READ_FRAMEBUFFER, msaaFbo);
                GLES30.glBindFramebuffer(GLES30.GL_DRAW_FRAMEBUFFER, resolveFbo);
                GLES30.glBlitFramebuffer(0, 0, renderW, renderH, 0, 0, renderW, renderH,
                        GLES30.GL_COLOR_BUFFER_BIT, GLES30.GL_NEAREST);
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, msaaFbo);
                GLES30.glInvalidateFramebuffer(GLES30.GL_FRAMEBUFFER, MSAA_INVALIDATE.length, MSAA_INVALIDATE, 0);
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, resolveFbo);
            }

            pixelBuf.position(0);
            // Read only the active renderH rows (stride = bufW) — glReadPixels implicitly syncs without redundant glFinish stall!
            GLES20.glReadPixels(0, 0, bufW, renderH, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixelBuf);
            if (msaaFbo != 0) {
                GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0);
            }
            pixelBuf.position(0);
            outBitmap.copyPixelsFromBuffer(pixelBuf);
            hasRenderedFrame = true;
        } finally {
            restoreEgl(prevD, prevDr, prevRd, prevC);
        }

        srcRect.set(0, 0, renderW, renderH);
        canvas.drawBitmap(outBitmap, srcRect, dstViewport, blitPaint);
    }

    private void drawSceneBuffer(int count) {
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glDepthMask(true);
        GLES20.glUseProgram(progScene);
        GLES20.glUniformMatrix4fv(scMvp, 1, false, vpMat, 0);
        GLES20.glUniform3f(scCam, camX, camY, camZ);
        GLES20.glUniform1f(scPulse, beatPulse);
        int aPos = GLES20.glGetAttribLocation(progScene, "aPos");
        int aNrm = GLES20.glGetAttribLocation(progScene, "aNrm");
        int aCol = GLES20.glGetAttribLocation(progScene, "aCol");
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aNrm);
        GLES20.glEnableVertexAttribArray(aCol);
        sceneBuf.position(0);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 40, sceneBuf);
        sceneBuf.position(3);
        GLES20.glVertexAttribPointer(aNrm, 3, GLES20.GL_FLOAT, false, 40, sceneBuf);
        sceneBuf.position(6);
        GLES20.glVertexAttribPointer(aCol, 4, GLES20.GL_FLOAT, false, 40, sceneBuf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, count);
        GLES20.glDisableVertexAttribArray(aPos);
        GLES20.glDisableVertexAttribArray(aNrm);
        GLES20.glDisableVertexAttribArray(aCol);
    }

    private void drawVideoProjectorQuad() {
        videoQuadBuf.position(0);
        videoQuadBuf.put(videoQuadData, 0, 30);
        videoQuadBuf.position(0);

        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glDepthMask(true);
        GLES20.glUseProgram(progVideo);
        GLES20.glUniformMatrix4fv(vidMvp, 1, false, vpMat, 0);
        GLES20.glUniformMatrix4fv(vidTexMat, 1, false, videoTexMat, 0);
        GLES20.glUniform1f(vidPulse, beatPulse);
        GLES20.glUniform1f(vidTime, timeSec);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, videoTexId);
        GLES20.glUniform1i(vidTex, 0);

        int aPos = GLES20.glGetAttribLocation(progVideo, "aPos");
        int aUV  = GLES20.glGetAttribLocation(progVideo, "aUV");
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aUV);
        videoQuadBuf.position(0);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 20, videoQuadBuf);
        videoQuadBuf.position(3);
        GLES20.glVertexAttribPointer(aUV, 2, GLES20.GL_FLOAT, false, 20, videoQuadBuf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6);
        GLES20.glDisableVertexAttribArray(aPos);
        GLES20.glDisableVertexAttribArray(aUV);
    }

    private void uploadAtlasIfNeeded(int slot, Bitmap bmp, int ver) {
        if (bmp != null && ver != uploadedTexVersion[slot]) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[slot]);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
            GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);
            uploadedTexVersion[slot] = ver;
        }
    }

    private void drawFxBuffer(FloatBuffer buf, int count, boolean depthWrite) {
        GLES20.glDisable(GLES20.GL_CULL_FACE);
        GLES20.glDepthMask(depthWrite);
        GLES20.glUseProgram(progFx);
        GLES20.glUniformMatrix4fv(fxMvp, 1, false, vpMat, 0);
        int aPos = GLES20.glGetAttribLocation(progFx, "aPos");
        int aCol = GLES20.glGetAttribLocation(progFx, "aCol");
        GLES20.glEnableVertexAttribArray(aPos);
        GLES20.glEnableVertexAttribArray(aCol);
        buf.position(0);
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 28, buf);
        buf.position(3);
        GLES20.glVertexAttribPointer(aCol, 4, GLES20.GL_FLOAT, false, 28, buf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, count);
        GLES20.glDisableVertexAttribArray(aPos);
        GLES20.glDisableVertexAttribArray(aCol);
        GLES20.glDepthMask(true);
    }

    private void drawCharacterSlot(int slot, int vc) {
        boolean isCrowd = (slot >= HERO_SLOTS);
        GLES20.glEnable(GLES20.GL_CULL_FACE);
        GLES20.glCullFace(GLES20.GL_FRONT);
        GLES20.glUseProgram(progOutline);
        GLES20.glUniformMatrix4fv(outMvp, 1, false, vpMat, 0);
        GLES20.glUniform1f(outWidth, isCrowd ? 0.0044f : 0.0058f);
        GLES20.glUniform4f(outColor, 0.08f, 0.03f, 0.16f, 1.0f);

        int oPos = GLES20.glGetAttribLocation(progOutline, "aPos");
        int oNrm = GLES20.glGetAttribLocation(progOutline, "aNrm");
        int oMat = GLES20.glGetAttribLocation(progOutline, "aMat");
        GLES20.glEnableVertexAttribArray(oPos);
        GLES20.glEnableVertexAttribArray(oNrm);
        GLES20.glEnableVertexAttribArray(oMat);
        meshBuf.position(0);
        GLES20.glVertexAttribPointer(oPos, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        meshBuf.position(3);
        GLES20.glVertexAttribPointer(oNrm, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        meshBuf.position(8);
        GLES20.glVertexAttribPointer(oMat, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vc);
        GLES20.glDisableVertexAttribArray(oPos);
        GLES20.glDisableVertexAttribArray(oNrm);
        GLES20.glDisableVertexAttribArray(oMat);

        GLES20.glCullFace(GLES20.GL_BACK);
        GLES20.glUseProgram(progCel);
        GLES20.glUniformMatrix4fv(celMvp, 1, false, vpMat, 0);
        GLES20.glUniform3f(celCam, camX, camY, camZ);
        GLES20.glUniform3f(celRimL, 0.05f, 0.94f, 1.00f);
        GLES20.glUniform3f(celRimR, 1.00f, 0.22f, 0.64f);
        GLES20.glUniform1f(celPulse, beatPulse);
        GLES20.glUniform1f(celDim, isCrowd ? 0.40f : 0.0f);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texIds[slot]);
        GLES20.glUniform1i(celTex, 0);

        int cPos = GLES20.glGetAttribLocation(progCel, "aPos");
        int cNrm = GLES20.glGetAttribLocation(progCel, "aNrm");
        int cUV  = GLES20.glGetAttribLocation(progCel, "aUV");
        int cMat = GLES20.glGetAttribLocation(progCel, "aMat");
        GLES20.glEnableVertexAttribArray(cPos);
        GLES20.glEnableVertexAttribArray(cNrm);
        GLES20.glEnableVertexAttribArray(cUV);
        GLES20.glEnableVertexAttribArray(cMat);
        meshBuf.position(0);
        GLES20.glVertexAttribPointer(cPos, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        meshBuf.position(3);
        GLES20.glVertexAttribPointer(cNrm, 3, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        meshBuf.position(6);
        GLES20.glVertexAttribPointer(cUV, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        meshBuf.position(8);
        GLES20.glVertexAttribPointer(cMat, 2, GLES20.GL_FLOAT, false, STRIDE_BYTES, meshBuf);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vc);
        GLES20.glDisableVertexAttribArray(cPos);
        GLES20.glDisableVertexAttribArray(cNrm);
        GLES20.glDisableVertexAttribArray(cUV);
        GLES20.glDisableVertexAttribArray(cMat);
    }

    private void restoreEgl(EGLDisplay d, EGLSurface dr, EGLSurface rd, EGLContext c) {
        if (d != null && d != EGL14.EGL_NO_DISPLAY && c != null && c != EGL14.EGL_NO_CONTEXT) {
            EGL14.eglMakeCurrent(d, dr, rd, c);
        } else {
            EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
        }
    }

    public void release() {
        if (videoSurface != null) { try { videoSurface.release(); } catch (Throwable ignored) {} videoSurface = null; }
        if (videoSurfaceTex != null) { try { videoSurfaceTex.release(); } catch (Throwable ignored) {} videoSurfaceTex = null; }
        videoActive = false;
        videoFrameAvailable = false;
        if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
            if (eglContext != EGL14.EGL_NO_CONTEXT && eglSurface != EGL14.EGL_NO_SURFACE) {
                EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext);
                if (msaaColorRb != 0 || msaaDepthRb != 0 || resolveColorRb != 0) {
                    int[] rbs = {msaaColorRb, msaaDepthRb, resolveColorRb};
                    GLES30.glDeleteRenderbuffers(3, rbs, 0);
                }
                if (msaaFbo != 0 || resolveFbo != 0) {
                    int[] fbos = {msaaFbo, resolveFbo};
                    GLES30.glDeleteFramebuffers(2, fbos, 0);
                }
            }
            msaaFbo = 0; msaaColorRb = 0; msaaDepthRb = 0; resolveFbo = 0; resolveColorRb = 0; msaaSamples = 0;
            EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            if (eglSurface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(eglDisplay, eglSurface);
            if (eglContext != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(eglDisplay, eglContext);
            EGL14.eglTerminate(eglDisplay);
        }
        eglDisplay = EGL14.EGL_NO_DISPLAY;
        eglContext = EGL14.EGL_NO_CONTEXT;
        eglSurface = EGL14.EGL_NO_SURFACE;
        eglReady = false;
        hasRenderedFrame = false;
        for (int i = 0; i < MAX_SLOTS; i++) uploadedTexVersion[i] = -1;
    }
}
