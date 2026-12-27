package com.ytddr.app;

import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.Arrays;

/**
 * Hardware-Accelerated UV-Textured + Smooth Gouraud-Lit 3D Character Engine.
 *
 * Renders up to 18,000 smooth-shaded triangles via Android GPU Canvas.drawVertices():
 *  - Supports BOTH solid vertex-colored batches (stage floor, metallic trims, accessories) AND
 *    UV-textured BitmapShader batches (realistic painted Dua Lipa face, silky multi-strand hair,
 *    glitter micro-sequin couture, diamond fishnet stockings, plush mascot fur!) modulated by
 *    per-vertex Blinn-Phong lighting + dual neon concert rim lights!
 */
public final class LowPolyEngine3D {

    private static final int MAX_TRIS = 18000;
    private static final float ATLAS = CharacterTextureAtlas.ATLAS_SIZE;

    // Unsorted projected triangle staging buffers
    private final float[] sx0 = new float[MAX_TRIS], sy0 = new float[MAX_TRIS];
    private final float[] sx1 = new float[MAX_TRIS], sy1 = new float[MAX_TRIS];
    private final float[] sx2 = new float[MAX_TRIS], sy2 = new float[MAX_TRIS];
    private final float[] tu0 = new float[MAX_TRIS], tv0 = new float[MAX_TRIS];
    private final float[] tu1 = new float[MAX_TRIS], tv1 = new float[MAX_TRIS];
    private final float[] tu2 = new float[MAX_TRIS], tv2 = new float[MAX_TRIS];
    private final int[]   sc0 = new int[MAX_TRIS],   sc1 = new int[MAX_TRIS], sc2 = new int[MAX_TRIS];
    private final int[]   texBatchId = new int[MAX_TRIS]; // -1 = untextured solid, >=0 = index into boundShaders
    private final float[] triZ = new float[MAX_TRIS];
    private final int[] sortIdx = new int[MAX_TRIS];
    private final int[] qStack = new int[160];

    // Packed back-to-front GPU drawVertices batch arrays
    private final float[] gpuVerts = new float[MAX_TRIS * 6];
    private final float[] gpuTexs  = new float[MAX_TRIS * 6];
    private final int[]   gpuColors = new int[MAX_TRIS * 3];
    private int triCount = 0;

    // Active BitmapShader slots (e.g. P1 atlas = 0, P2 atlas = 1)
    private final BitmapShader[] boundShaders = new BitmapShader[4];
    private int boundShaderCount = 0;
    private int activeTexSlot = -1;

    // 4x4 row-major matrix stack
    private static final int STACK_MAX = 32;
    private final float[][] stack = new float[STACK_MAX][16];
    private int sp = 0;

    // Camera state
    private float camX = 0f, camY = 1.4f, camZ = 4.5f;
    private final float[] viewMat = new float[16];
    private float vpCx, vpCy, vpScale;

    // Concert Stage Lighting
    private float rimIntensity = 0.40f;
    private int rimColor1 = 0xFF38BDF8;
    private int rimColor2 = 0xFFFF4D8D;

    private static final float KEY_X  = -0.32f, KEY_Y  = 0.56f, KEY_Z  = 0.76f;
    private static final float FILL_X =  0.54f, FILL_Y = 0.22f, FILL_Z = 0.81f;
    private static final float RIM1_X =  0.74f, RIM1_Y = 0.34f, RIM1_Z = -0.58f;
    private static final float RIM2_X = -0.74f, RIM2_Y = 0.28f, RIM2_Z = -0.61f;

    private final Paint pSolid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pTextured = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] ringCos = new float[28];
    private final float[] ringSin = new float[28];

    public LowPolyEngine3D() {
        pSolid.setStyle(Paint.Style.FILL);
        pSolid.setDither(true);
        pTextured.setStyle(Paint.Style.FILL);
        pTextured.setFilterBitmap(true);
        pTextured.setDither(true);
        identity(stack[0]);
    }

    public void beginFrame(RectF viewport, float camX, float camY, float camZ,
                           float lookX, float lookY, float lookZ,
                           float fovScale, float beatPulse, int neonRimColor) {
        this.triCount = 0;
        this.sp = 0;
        this.boundShaderCount = 0;
        this.activeTexSlot = -1;
        identity(stack[0]);
        this.camX = camX; this.camY = camY; this.camZ = camZ;
        this.vpCx = viewport.centerX();
        this.vpCy = viewport.centerY();
        this.vpScale = Math.min(viewport.width(), viewport.height()) * fovScale;
        this.rimIntensity = 0.24f + 0.28f * Math.max(0f, Math.min(1f, beatPulse));
        this.rimColor1 = neonRimColor;
        this.rimColor2 = (neonRimColor == 0xFF22D3EE) ? 0xFFFF5E9A : 0xFF38BDF8;
        buildLookAt(viewMat, camX, camY, camZ, lookX, lookY, lookZ);
    }

    /** Bind a character's 1024x1024 texture atlas for subsequent UV-mapped meshes (pass null to unbind). */
    public void bindTexture(BitmapShader shader) {
        if (shader == null) {
            activeTexSlot = -1;
            return;
        }
        for (int i = 0; i < boundShaderCount; i++) {
            if (boundShaders[i] == shader) {
                activeTexSlot = i;
                return;
            }
        }
        if (boundShaderCount < boundShaders.length) {
            boundShaders[boundShaderCount] = shader;
            activeTexSlot = boundShaderCount++;
        }
    }

    public void push() {
        if (sp + 1 < STACK_MAX) {
            System.arraycopy(stack[sp], 0, stack[sp + 1], 0, 16);
            sp++;
        }
    }

    public void pop() {
        if (sp > 0) sp--;
    }

    public void translate(float x, float y, float z) {
        float[] m = stack[sp];
        m[3]  += m[0] * x + m[1] * y + m[2] * z;
        m[7]  += m[4] * x + m[5] * y + m[6] * z;
        m[11] += m[8] * x + m[9] * y + m[10] * z;
    }

    public void scale(float sx, float sy, float sz) {
        float[] m = stack[sp];
        m[0] *= sx; m[4] *= sx; m[8]  *= sx;
        m[1] *= sy; m[5] *= sy; m[9]  *= sy;
        m[2] *= sz; m[6] *= sz; m[10] *= sz;
    }

    public void rotateY(float rad) {
        if (Math.abs(rad) < 1e-5f) return;
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        float[] r = {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0, 0, 0, 0, 1};
        mulRight(stack[sp], r);
    }

    public void rotateX(float rad) {
        if (Math.abs(rad) < 1e-5f) return;
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        float[] r = {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0, 0, 0, 0, 1};
        mulRight(stack[sp], r);
    }

    public void rotateZ(float rad) {
        if (Math.abs(rad) < 1e-5f) return;
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        float[] r = {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
        mulRight(stack[sp], r);
    }

    // ---- UV-TEXTURED SMOOTH-NORMAL MESH BUILDERS ----

    /**
     * Smooth-shaded UV-mapped multi-ring anatomical loft!
     * Maps ring angle s around [uMin..uMax] with front center (+Z, angle=PI/2) placed cleanly at (uMin+uMax)/2!
     * Maps ring index from top (r=rings-1 -> vMin) down to bottom (r=0 -> vMax) so face/fabric textures orient naturally!
     */
    public void addTexturedLoft(float[] y, float[] cx, float[] cz,
                                float[] rx, float[] rzFront, float[] rzBack,
                                int sides, boolean capBottom, boolean capTop,
                                float uMin, float vMin, float uMax, float vMax,
                                int tintColor, float specPower, float specStrength) {
        int rings = y.length;
        if (rings < 2 || sides < 4) return;
        sides = Math.min(sides, 28);
        precomputeCircle(sides);

        float[][][] pts = new float[rings][sides + 1][3];
        float[][][] nrm = new float[rings][sides + 1][3];
        float[][]   uu  = new float[rings][sides + 1];
        float[][]   vv  = new float[rings][sides + 1];

        // Start seam at back (-Z, angle = -PI/2) so front (+Z) sits squarely at u = 0.5 with ZERO UV seam on the face!
        for (int r = 0; r < rings; r++) {
            float vt = 1f - (r / (float) (rings - 1)); // top ring -> vMin, bottom ring -> vMax
            float vCoord = (vMin + vt * (vMax - vMin)) * ATLAS;
            for (int s = 0; s <= sides; s++) {
                float ut = s / (float) sides; // 0 = back(-Z), 0.25 = left(-X), 0.5 = front(+Z), 0.75 = right(+X), 1.0 = back(-Z)
                double ang = -Math.PI * 0.5 - ut * Math.PI * 2.0; // -PI/2 -> -PI (-X) -> -3PI/2 (+Z) -> -2PI (+X) -> -5PI/2 (-Z)
                float cs = (float) Math.cos(ang);
                float sn = (float) Math.sin(ang);
                float rz = (sn >= 0f) ? rzFront[r] : rzBack[r];
                pts[r][s][0] = cx[r] + cs * rx[r];
                pts[r][s][1] = y[r];
                pts[r][s][2] = cz[r] + sn * rz;
                uu[r][s] = (uMin + ut * (uMax - uMin)) * ATLAS;
                vv[r][s] = vCoord;
            }
        }

        // Smooth analytical normals across seam-free ring
        for (int r = 0; r < rings; r++) {
            int rPrev = Math.max(0, r - 1);
            int rNext = Math.min(rings - 1, r + 1);
            for (int s = 0; s <= sides; s++) {
                int sPrev = (s == 0) ? sides - 1 : s - 1;
                int sNext = (s == sides) ? 1 : s + 1;

                float tyX = pts[rNext][s][0] - pts[rPrev][s][0];
                float tyY = pts[rNext][s][1] - pts[rPrev][s][1];
                float tyZ = pts[rNext][s][2] - pts[rPrev][s][2];

                // Note angle decreases as s increases, so tangent along +s goes clockwise viewed from +Y; ts x ty points outward!
                float tsX = pts[r][sNext][0] - pts[r][sPrev][0];
                float tsY = pts[r][sNext][1] - pts[r][sPrev][1];
                float tsZ = pts[r][sNext][2] - pts[r][sPrev][2];

                float nx = tsY * tyZ - tsZ * tyY;
                float ny = tsZ * tyX - tsX * tyZ;
                float nz = tsX * tyY - tsY * tyX;
                float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (len < 1e-5f) { nx = 0f; ny = 0f; nz = 1f; }
                else { nx /= len; ny /= len; nz /= len; }
                nrm[r][s][0] = nx; nrm[r][s][1] = ny; nrm[r][s][2] = nz;
            }
        }

        for (int r = 0; r < rings - 1; r++) {
            for (int s = 0; s < sides; s++) {
                int ns = s + 1;
                // Outward CCW winding
                addTexturedTri(
                        pts[r][s],      nrm[r][s],      uu[r][s],      vv[r][s],      tintColor,
                        pts[r][ns],     nrm[r][ns],     uu[r][ns],     vv[r][ns],     tintColor,
                        pts[r + 1][ns], nrm[r + 1][ns], uu[r + 1][ns], vv[r + 1][ns], tintColor,
                        specPower, specStrength, false);
                addTexturedTri(
                        pts[r][s],      nrm[r][s],      uu[r][s],      vv[r][s],      tintColor,
                        pts[r + 1][ns], nrm[r + 1][ns], uu[r + 1][ns], vv[r + 1][ns], tintColor,
                        pts[r + 1][s],  nrm[r + 1][s],  uu[r + 1][s],  vv[r + 1][s],  tintColor,
                        specPower, specStrength, false);
            }
        }

        if (capBottom) {
            float[] botC = {cx[0], y[0], cz[0]}, dn = {0f, -1f, 0f};
            float uc = (uMin + uMax) * 0.5f * ATLAS, vc = vMax * ATLAS;
            for (int s = 0; s < sides; s++) {
                addTexturedTri(pts[0][s + 1], nrm[0][s + 1], uu[0][s + 1], vv[0][s + 1], tintColor,
                        pts[0][s], nrm[0][s], uu[0][s], vv[0][s], tintColor,
                        botC, dn, uc, vc, tintColor, specPower, specStrength, false);
            }
        }
        if (capTop) {
            int last = rings - 1;
            float[] topC = {cx[last], y[last], cz[last]}, up = {0f, 1f, 0f};
            float uc = (uMin + uMax) * 0.5f * ATLAS, vc = vMin * ATLAS;
            for (int s = 0; s < sides; s++) {
                addTexturedTri(pts[last][s], nrm[last][s], uu[last][s], vv[last][s], tintColor,
                        pts[last][s + 1], nrm[last][s + 1], uu[last][s + 1], vv[last][s + 1], tintColor,
                        topC, up, uc, vc, tintColor, specPower, specStrength, false);
            }
        }
    }

    /** UV-mapped thin flowing curved hair sheet (looks like silky layered real hair locks, NOT round tubes!) */
    public void addTexturedHairSheet(float[][] nodes, float uMin, float vMin, float uMax, float vMax,
                                     float specStrength) {
        if (nodes.length < 2) return;
        float[] nF = {0f, 0.25f, 0.96f}, nB = {0f, 0.25f, -0.96f};
        float u0 = uMin * ATLAS, u1 = uMax * ATLAS;
        for (int i = 0; i < nodes.length - 1; i++) {
            float[] a = nodes[i], b = nodes[i + 1];
            float va = (vMin + (i / (float) (nodes.length - 1)) * (vMax - vMin)) * ATLAS;
            float vb = (vMin + ((i + 1) / (float) (nodes.length - 1)) * (vMax - vMin)) * ATLAS;

            // Curved ribbon cross-section (front & back faces with subtle thickness so it catches concert light!)
            float[] aL = {a[0] - a[3], a[1], a[2] - a[4]};
            float[] aM = {a[0],        a[1], a[2] + a[4]};
            float[] aR = {a[0] + a[3], a[1], a[2] - a[4]};

            float[] bL = {b[0] - b[3], b[1], b[2] - b[4]};
            float[] bM = {b[0],        b[1], b[2] + b[4]};
            float[] bR = {b[0] + b[3], b[1], b[2] - b[4]};

            float um = (u0 + u1) * 0.5f;
            float[] nL = {-0.55f, 0.20f, 0.80f}, nR = {0.55f, 0.20f, 0.80f};
            // Front-left & front-right curved panels
            addTexturedQuad(bL, nL, u0, vb, bM, nF, um, vb, aM, nF, um, va, aL, nL, u0, va, 0xFFFFFFFF, 34f, specStrength);
            addTexturedQuad(bM, nF, um, vb, bR, nR, u1, vb, aR, nR, u1, va, aM, nF, um, va, 0xFFFFFFFF, 34f, specStrength);
            // Back side so hair looks lush from every angle!
            addTexturedQuad(bR, nB, u1, vb, bL, nB, u0, vb, aL, nB, u0, va, aR, nB, u1, va, 0xFFE0E0E0, 26f, specStrength * 0.7f);
        }
    }

    /** UV-mapped anatomical limb tube along -Y from 0 to -len */
    public void addTexturedLimb(float topRx, float topRz, float midRx, float midRz,
                                float botRx, float botRz, float len, int sides,
                                float uMin, float vMin, float uMax, float vMax,
                                int tintColor, float specPower, float specStrength) {
        float[] y = {-len, -len * 0.66f, -len * 0.33f, 0f};
        float[] c = {0f, 0f, 0f, 0f};
        float[] rx = {botRx, (botRx + midRx) * 0.52f, (midRx + topRx) * 0.50f, topRx};
        float[] rz = {botRz, (botRz + midRz) * 0.52f, (midRz + topRz) * 0.50f, topRz};
        addTexturedLoft(y, c, c, rx, rz, rz, sides, true, true, uMin, vMin, uMax, vMax, tintColor, specPower, specStrength);
    }

    private void addTexturedQuad(float[] p0, float[] n0, float u0, float v0,
                                 float[] p1, float[] n1, float u1, float v1,
                                 float[] p2, float[] n2, float u2, float v2,
                                 float[] p3, float[] n3, float u3, float v3,
                                 int tint, float specP, float specS) {
        addTexturedTri(p0, n0, u0, v0, tint, p1, n1, u1, v1, tint, p2, n2, u2, v2, tint, specP, specS, false);
        addTexturedTri(p0, n0, u0, v0, tint, p2, n2, u2, v2, tint, p3, n3, u3, v3, tint, specP, specS, false);
    }

    // ---- SOLID (UNTEXTURED) SMOOTH-SHADED PRIMITIVES ----

    public void addEllipsoid(float cx, float cy, float cz, float rx, float ry, float rz,
                             int slices, int stacks, int color,
                             float specPower, float specStrength, boolean unlit) {
        int savedTex = activeTexSlot;
        activeTexSlot = -1;
        slices = Math.max(6, Math.min(slices, 20));
        stacks = Math.max(4, Math.min(stacks, 12));
        precomputeCircle(slices);

        float invRx = 1f / Math.max(1e-4f, rx);
        float invRy = 1f / Math.max(1e-4f, ry);
        float invRz = 1f / Math.max(1e-4f, rz);

        float[] top = {cx, cy + ry, cz}, topN = {0f, 1f, 0f};
        float[] bot = {cx, cy - ry, cz}, botN = {0f, -1f, 0f};
        float[][][] ring = new float[stacks - 1][slices][3];
        float[][][] nrm  = new float[stacks - 1][slices][3];

        for (int st = 1; st < stacks; st++) {
            double phi = Math.PI * 0.5 - (st * Math.PI) / stacks;
            float cp = (float) Math.cos(phi), sphi = (float) Math.sin(phi);
            for (int sl = 0; sl < slices; sl++) {
                float dx = rx * cp * ringCos[sl], dy = ry * sphi, dz = rz * cp * ringSin[sl];
                ring[st - 1][sl][0] = cx + dx; ring[st - 1][sl][1] = cy + dy; ring[st - 1][sl][2] = cz + dz;
                float nx = dx * invRx * invRx, ny = dy * invRy * invRy, nz = dz * invRz * invRz;
                float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (nl < 1e-5f) nl = 1f;
                nrm[st - 1][sl][0] = nx / nl; nrm[st - 1][sl][1] = ny / nl; nrm[st - 1][sl][2] = nz / nl;
            }
        }

        for (int sl = 0; sl < slices; sl++) {
            int nsl = (sl + 1) % slices;
            addTexturedTri(ring[0][nsl], nrm[0][nsl], 0, 0, color, ring[0][sl], nrm[0][sl], 0, 0, color, top, topN, 0, 0, color, specPower, specStrength, unlit);
        }
        for (int st = 0; st < stacks - 2; st++) {
            for (int sl = 0; sl < slices; sl++) {
                int nsl = (sl + 1) % slices;
                addTexturedTri(ring[st + 1][nsl], nrm[st + 1][nsl], 0, 0, color, ring[st + 1][sl], nrm[st + 1][sl], 0, 0, color, ring[st][sl], nrm[st][sl], 0, 0, color, specPower, specStrength, unlit);
                addTexturedTri(ring[st + 1][nsl], nrm[st + 1][nsl], 0, 0, color, ring[st][sl], nrm[st][sl], 0, 0, color, ring[st][nsl], nrm[st][nsl], 0, 0, color, specPower, specStrength, unlit);
            }
        }
        int last = stacks - 2;
        for (int sl = 0; sl < slices; sl++) {
            int nsl = (sl + 1) % slices;
            addTexturedTri(ring[last][sl], nrm[last][sl], 0, 0, color, ring[last][nsl], nrm[last][nsl], 0, 0, color, bot, botN, 0, 0, color, specPower, specStrength, unlit);
        }
        activeTexSlot = savedTex;
    }

    public void addSolidLoft(float[] y, float[] cx, float[] cz, float[] rx, float[] rzFront, float[] rzBack,
                             int color, int sides, boolean capBottom, boolean capTop, float specP, float specS) {
        int savedTex = activeTexSlot;
        activeTexSlot = -1;
        addTexturedLoft(y, cx, cz, rx, rzFront, rzBack, sides, capBottom, capTop, 0, 0, 0, 0, color, specP, specS);
        activeTexSlot = savedTex;
    }

    public void addCylinder(float cx, float cy, float cz, float topR, float botR, float h, int sides, int color) {
        float hy = h * 0.5f;
        float[] y = {cy - hy, cy + hy}, xa = {cx, cx}, za = {cz, cz}, r = {botR, topR};
        addSolidLoft(y, xa, za, r, r, r, color, sides, true, true, 32f, 0.45f);
    }

    public void addTaperedBox(float cx, float cy, float cz,
                              float topW, float topD, float botW, float botD, float h,
                              int color, boolean unlit) {
        int savedTex = activeTexSlot;
        activeTexSlot = -1;
        float hy = h * 0.5f;
        float tw = topW * 0.5f, td = topD * 0.5f, bw = botW * 0.5f, bd = botD * 0.5f;
        float[][] v = {
                {cx - bw, cy - hy, cz + bd}, {cx + bw, cy - hy, cz + bd},
                {cx + tw, cy + hy, cz + td}, {cx - tw, cy + hy, cz + td},
                {cx - bw, cy - hy, cz - bd}, {cx + bw, cy - hy, cz - bd},
                {cx + tw, cy + hy, cz - td}, {cx - tw, cy + hy, cz - td}
        };
        float spw = unlit ? 0f : 0.25f;
        addFlatQuad(v[0], v[1], v[2], v[3], color, 20f, spw, unlit);
        addFlatQuad(v[5], v[4], v[7], v[6], color, 20f, spw, unlit);
        addFlatQuad(v[4], v[0], v[3], v[7], color, 20f, spw, unlit);
        addFlatQuad(v[1], v[5], v[6], v[2], color, 20f, spw, unlit);
        addFlatQuad(v[3], v[2], v[6], v[7], color, 20f, spw, unlit);
        addFlatQuad(v[4], v[5], v[1], v[0], color, 20f, spw, unlit);
        activeTexSlot = savedTex;
    }

    public void addBox(float cx, float cy, float cz, float w, float h, float d, int color) {
        addTaperedBox(cx, cy, cz, w, d, w, d, h, color, false);
    }

    public void addFrontDecal(float cx, float cy, float cz, float w, float h, int color) {
        int savedTex = activeTexSlot;
        activeTexSlot = -1;
        float hw = w * 0.5f, hh = h * 0.5f;
        float[] n = {0f, 0f, 1f};
        float[] p0 = {cx - hw, cy - hh, cz}, p1 = {cx + hw, cy - hh, cz};
        float[] p2 = {cx + hw, cy + hh, cz}, p3 = {cx - hw, cy + hh, cz};
        addTexturedTri(p0, n, 0, 0, color, p1, n, 0, 0, color, p2, n, 0, 0, color, 8f, 0f, true);
        addTexturedTri(p0, n, 0, 0, color, p2, n, 0, 0, color, p3, n, 0, 0, color, 8f, 0f, true);
        activeTexSlot = savedTex;
    }

    public void addFloorQuad(float x0, float z0, float x1, float z1, float floorY, int color) {
        int savedTex = activeTexSlot;
        activeTexSlot = -1;
        float[] n = {0f, 1f, 0f};
        float[] p0 = {x0, floorY, z1}, p1 = {x1, floorY, z1}, p2 = {x1, floorY, z0}, p3 = {x0, floorY, z0};
        addTexturedTri(p0, n, 0, 0, color, p1, n, 0, 0, color, p2, n, 0, 0, color, 8f, 0f, true);
        addTexturedTri(p0, n, 0, 0, color, p2, n, 0, 0, color, p3, n, 0, 0, color, 8f, 0f, true);
        activeTexSlot = savedTex;
    }

    private void addFlatQuad(float[] p0, float[] p1, float[] p2, float[] p3, int col, float specP, float specS, boolean unlit) {
        float ux = p1[0] - p0[0], uy = p1[1] - p0[1], uz = p1[2] - p0[2];
        float vx = p2[0] - p0[0], vy = p2[1] - p0[1], vz = p2[2] - p0[2];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (nl < 1e-6f) return;
        float[] n = {nx / nl, ny / nl, nz / nl};
        addTexturedTri(p0, n, 0, 0, col, p1, n, 0, 0, col, p2, n, 0, 0, col, specP, specS, unlit);
        addTexturedTri(p0, n, 0, 0, col, p2, n, 0, 0, col, p3, n, 0, 0, col, specP, specS, unlit);
    }

    public void addTexturedTri(float[] a, float[] na, float u0, float v0, int ca,
                               float[] b, float[] nb, float u1, float v1, int cb,
                               float[] c, float[] nc, float u2, float v2, int cc,
                               float specPower, float specStrength, boolean unlit) {
        if (triCount >= MAX_TRIS) return;
        float[] m = stack[sp];

        float wx0 = m[0]*a[0] + m[1]*a[1] + m[2]*a[2] + m[3];
        float wy0 = m[4]*a[0] + m[5]*a[1] + m[6]*a[2] + m[7];
        float wz0 = m[8]*a[0] + m[9]*a[1] + m[10]*a[2] + m[11];

        float wx1 = m[0]*b[0] + m[1]*b[1] + m[2]*b[2] + m[3];
        float wy1 = m[4]*b[0] + m[5]*b[1] + m[6]*b[2] + m[7];
        float wz1 = m[8]*b[0] + m[9]*b[1] + m[10]*b[2] + m[11];

        float wx2 = m[0]*c[0] + m[1]*c[1] + m[2]*c[2] + m[3];
        float wy2 = m[4]*c[0] + m[5]*c[1] + m[6]*c[2] + m[7];
        float wz2 = m[8]*c[0] + m[9]*c[1] + m[10]*c[2] + m[11];

        float ux = wx1 - wx0, uy = wy1 - wy0, uz = wz1 - wz0;
        float vx = wx2 - wx0, vy = wy2 - wy0, vz = wz2 - wz0;
        float fnx = uy * vz - uz * vy, fny = uz * vx - ux * vz, fnz = ux * vy - uy * vx;

        float cx = (wx0 + wx1 + wx2) * 0.333333f;
        float cy = (wy0 + wy1 + wy2) * 0.333333f;
        float cz = (wz0 + wz1 + wz2) * 0.333333f;
        if (fnx * (camX - cx) + fny * (camY - cy) + fnz * (camZ - cz) <= 0f) return;

        float[] vm = viewMat;
        float vx0 = vm[0]*wx0 + vm[1]*wy0 + vm[2]*wz0 + vm[3];
        float vy0 = vm[4]*wx0 + vm[5]*wy0 + vm[6]*wz0 + vm[7];
        float vz0 = vm[8]*wx0 + vm[9]*wy0 + vm[10]*wz0 + vm[11];

        float vx1 = vm[0]*wx1 + vm[1]*wy1 + vm[2]*wz1 + vm[3];
        float vy1 = vm[4]*wx1 + vm[5]*wy1 + vm[6]*wz1 + vm[7];
        float vz1 = vm[8]*wx1 + vm[9]*wy1 + vm[10]*wz1 + vm[11];

        float vx2 = vm[0]*wx2 + vm[1]*wy2 + vm[2]*wz2 + vm[3];
        float vy2 = vm[4]*wx2 + vm[5]*wy2 + vm[6]*wz2 + vm[7];
        float vz2 = vm[8]*wx2 + vm[9]*wy2 + vm[10]*wz2 + vm[11];

        if (vz0 > -0.22f || vz1 > -0.22f || vz2 > -0.22f) return;

        float inv0 = vpScale / (-vz0);
        float inv1 = vpScale / (-vz1);
        float inv2 = vpScale / (-vz2);

        int idx = triCount++;
        sx0[idx] = vpCx + vx0 * inv0; sy0[idx] = vpCy - vy0 * inv0;
        sx1[idx] = vpCx + vx1 * inv1; sy1[idx] = vpCy - vy1 * inv1;
        sx2[idx] = vpCx + vx2 * inv2; sy2[idx] = vpCy - vy2 * inv2;
        tu0[idx] = u0; tv0[idx] = v0;
        tu1[idx] = u1; tv1[idx] = v1;
        tu2[idx] = u2; tv2[idx] = v2;
        texBatchId[idx] = activeTexSlot;
        triZ[idx] = (vz0 + vz1 + vz2) * 0.333333f;

        if (unlit) {
            sc0[idx] = ca; sc1[idx] = cb; sc2[idx] = cc;
        } else {
            sc0[idx] = shadeVertex(m, na, wx0, wy0, wz0, ca, specPower, specStrength);
            sc1[idx] = shadeVertex(m, nb, wx1, wy1, wz1, cb, specPower, specStrength);
            sc2[idx] = shadeVertex(m, nc, wx2, wy2, wz2, cc, specPower, specStrength);
        }
    }

    private int shadeVertex(float[] m, float[] n, float wx, float wy, float wz,
                            int color, float specPower, float specStrength) {
        float nx = m[0]*n[0] + m[1]*n[1] + m[2]*n[2];
        float ny = m[4]*n[0] + m[5]*n[1] + m[6]*n[2];
        float nz = m[8]*n[0] + m[9]*n[1] + m[10]*n[2];
        float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (nl < 1e-5f) nl = 1f;
        nx /= nl; ny /= nl; nz /= nl;

        float vx = camX - wx, vy = camY - wy, vz = camZ - wz;
        float vl = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (vl < 1e-5f) vl = 1f;
        vx /= vl; vy /= vl; vz /= vl;

        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);

        float ndotl = nx * KEY_X + ny * KEY_Y + nz * KEY_Z;
        float wrapKey = Math.max(0f, (ndotl + 0.48f) / 1.48f);
        float fill = Math.max(0f, nx * FILL_X + ny * FILL_Y + nz * FILL_Z) * 0.25f;
        float hemi = 0.5f + 0.5f * ny;
        // Soft warm subsurface scatter glow across the light-shadow terminator (keeps skin lifelike, never clay-gray!)
        float sss = (float) Math.max(0f, 1f - Math.abs(ndotl - 0.05f) * 2.2f);
        sss *= sss;

        float fresnel = 1f - Math.max(0f, nx * vx + ny * vy + nz * vz);
        float f2 = fresnel * fresnel;
        float rim1 = Math.max(0f, nx * RIM1_X + ny * RIM1_Y + nz * RIM1_Z) * rimIntensity * (0.34f + 0.80f * f2);
        float rim2 = Math.max(0f, nx * RIM2_X + ny * RIM2_Y + nz * RIM2_Z) * (rimIntensity * 0.80f) * (0.34f + 0.80f * f2);

        float spec = 0f;
        if (specStrength > 0.01f && ndotl > -0.15f) {
            float hx = KEY_X + vx, hy = KEY_Y + vy, hz = KEY_Z + vz;
            float hl = (float) Math.sqrt(hx * hx + hy * hy + hz * hz);
            if (hl > 1e-5f) {
                float ndoth = Math.max(0f, (nx * hx + ny * hy + nz * hz) / hl);
                spec = (float) Math.pow(ndoth, specPower) * specStrength;
            }
        }

        float light = 0.30f + 0.58f * wrapKey + fill + 0.14f * hemi;
        int rr = Math.min(255, Math.max(0, (int) (r * (light * 1.03f + sss * 0.09f) + Color.red(rimColor1) * rim1 * 0.44f + Color.red(rimColor2) * rim2 * 0.40f + 255f * spec)));
        int gg = Math.min(255, Math.max(0, (int) (g * (light * 0.99f + sss * 0.03f) + Color.green(rimColor1) * rim1 * 0.44f + Color.green(rimColor2) * rim2 * 0.40f + 246f * spec)));
        int bb = Math.min(255, Math.max(0, (int) (b * (light * 0.97f) + Color.blue(rimColor1) * rim1 * 0.44f + Color.blue(rimColor2) * rim2 * 0.40f + 240f * spec)));
        return Color.argb(255, rr, gg, bb);
    }

    /** Flushes sorted back-to-front runs grouped by texture batch directly to the GPU! */
    public void render(Canvas canvas) {
        if (triCount == 0) return;
        for (int i = 0; i < triCount; i++) sortIdx[i] = i;
        quicksortBackToFront(0, triCount - 1);

        int runStart = 0;
        while (runStart < triCount) {
            int batchTex = texBatchId[sortIdx[runStart]];
            int runEnd = runStart + 1;
            while (runEnd < triCount && texBatchId[sortIdx[runEnd]] == batchTex) {
                runEnd++;
            }

            int vOff = 0, cOff = 0;
            if (batchTex >= 0 && batchTex < boundShaderCount) {
                for (int k = runStart; k < runEnd; k++) {
                    int i = sortIdx[k];
                    gpuVerts[vOff]   = sx0[i]; gpuTexs[vOff]   = tu0[i]; vOff++;
                    gpuVerts[vOff]   = sy0[i]; gpuTexs[vOff]   = tv0[i]; vOff++;
                    gpuVerts[vOff]   = sx1[i]; gpuTexs[vOff]   = tu1[i]; vOff++;
                    gpuVerts[vOff]   = sy1[i]; gpuTexs[vOff]   = tv1[i]; vOff++;
                    gpuVerts[vOff]   = sx2[i]; gpuTexs[vOff]   = tu2[i]; vOff++;
                    gpuVerts[vOff]   = sy2[i]; gpuTexs[vOff]   = tv2[i]; vOff++;
                    gpuColors[cOff++] = sc0[i];
                    gpuColors[cOff++] = sc1[i];
                    gpuColors[cOff++] = sc2[i];
                }
                pTextured.setShader(boundShaders[batchTex]);
                canvas.drawVertices(Canvas.VertexMode.TRIANGLES, vOff, gpuVerts, 0, gpuTexs, 0, gpuColors, 0, null, 0, 0, pTextured);
            } else {
                for (int k = runStart; k < runEnd; k++) {
                    int i = sortIdx[k];
                    gpuVerts[vOff++] = sx0[i]; gpuVerts[vOff++] = sy0[i];
                    gpuVerts[vOff++] = sx1[i]; gpuVerts[vOff++] = sy1[i];
                    gpuVerts[vOff++] = sx2[i]; gpuVerts[vOff++] = sy2[i];
                    gpuColors[cOff++] = sc0[i];
                    gpuColors[cOff++] = sc1[i];
                    gpuColors[cOff++] = sc2[i];
                }
                canvas.drawVertices(Canvas.VertexMode.TRIANGLES, vOff, gpuVerts, 0, null, 0, gpuColors, 0, null, 0, 0, pSolid);
            }
            runStart = runEnd;
        }
    }

    private void quicksortBackToFront(int lo, int hi) {
        int top = 0;
        qStack[top++] = lo;
        qStack[top++] = hi;
        while (top > 0) {
            int h = qStack[--top];
            int l = qStack[--top];
            if (h - l < 12) {
                for (int i = l + 1; i <= h; i++) {
                    int key = sortIdx[i];
                    float kz = triZ[key];
                    int j = i - 1;
                    while (j >= l && triZ[sortIdx[j]] > kz) {
                        sortIdx[j + 1] = sortIdx[j];
                        j--;
                    }
                    sortIdx[j + 1] = key;
                }
                continue;
            }
            int mid = (l + h) >>> 1;
            float pivot = triZ[sortIdx[mid]];
            int i = l, j = h;
            while (i <= j) {
                while (triZ[sortIdx[i]] < pivot) i++;
                while (triZ[sortIdx[j]] > pivot) j--;
                if (i <= j) {
                    int tmp = sortIdx[i]; sortIdx[i] = sortIdx[j]; sortIdx[j] = tmp;
                    i++; j--;
                }
            }
            if (l < j && top + 2 < qStack.length) { qStack[top++] = l; qStack[top++] = j; }
            if (i < h && top + 2 < qStack.length) { qStack[top++] = i; qStack[top++] = h; }
        }
    }

    private void precomputeCircle(int sides) {
        for (int s = 0; s < sides; s++) {
            double ang = (s * 2.0 * Math.PI) / sides;
            ringCos[s] = (float) Math.cos(ang);
            ringSin[s] = (float) Math.sin(ang);
        }
    }

    private static void identity(float[] m) {
        Arrays.fill(m, 0f);
        m[0] = m[5] = m[10] = m[15] = 1f;
    }

    private static void mulRight(float[] dst, float[] r) {
        float[] t = new float[16];
        for (int row = 0; row < 4; row++) {
            int r4 = row * 4;
            for (int col = 0; col < 4; col++) {
                t[r4 + col] = dst[r4] * r[col]
                        + dst[r4 + 1] * r[4 + col]
                        + dst[r4 + 2] * r[8 + col]
                        + dst[r4 + 3] * r[12 + col];
            }
        }
        System.arraycopy(t, 0, dst, 0, 16);
    }

    private static void buildLookAt(float[] out, float ex, float ey, float ez, float cx, float cy, float cz) {
        float fx = cx - ex, fy = cy - ey, fz = cz - ez;
        float fl = (float) Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (fl < 1e-6f) fl = 1f;
        fx /= fl; fy /= fl; fz /= fl;

        float sx = -fz, sy = 0f, sz = fx;
        float sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1e-6f) { sx = 1f; sl = 1f; }
        sx /= sl; sy /= sl; sz /= sl;

        float ux = sy * fz - sz * fy;
        float uy = sz * fx - sx * fz;
        float uz = sx * fy - sy * fx;

        out[0] = sx;  out[1] = sy;  out[2] = sz;  out[3]  = -(sx * ex + sy * ey + sz * ez);
        out[4] = ux;  out[5] = uy;  out[6] = uz;  out[7]  = -(ux * ex + uy * ey + uz * ez);
        out[8] = -fx; out[9] = -fy; out[10] = -fz; out[11] =  (fx * ex + fy * ey + fz * ez);
        out[12] = 0;  out[13] = 0;  out[14] = 0;   out[15] = 1f;
    }

    public static int blend(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return Color.rgb(
                (int) (Color.red(c1) * (1 - t) + Color.red(c2) * t),
                (int) (Color.green(c1) * (1 - t) + Color.green(c2) * t),
                (int) (Color.blue(c1) * (1 - t) + Color.blue(c2) * t));
    }
}
