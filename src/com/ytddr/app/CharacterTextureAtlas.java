package com.ytddr.app;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.util.Random;

/**
 * High-Resolution Procedural 1024x1024 UV Texture Atlas Generator for 3D Characters.
 *
 * Replaces plastic/balloon primitive features with genuine PS2/arcade textured surfaces:
 *  - Quadrant TL (0..512,   0..512):   Detailed cylindrical-mapped Face (real almond eyes, iris detail,
 *                                      feathered brows, delicate nose, realistic lips & painted hairline!)
 *  - Quadrant TR (512..1024, 0..512):  Stage Couture Fabric (fine glittering micro-sequins, brushed gold,
 *                                      velvet, leather, subtle folds)
 *  - Quadrant BL (0..512,   512..1024): Silky Glossy Hair with broad anisotropic sheen ribbons
 *  - Quadrant BR (512..1024, 512..1024):
 *      * Top half    (512..1024, 512..768): Diamond Fishnet Stockings / Bottoms fabric
 *      * Bottom half (512..1024, 768..1024): Warm contoured Skin / Plush Fur / Metallic Alloy + Leather Boots
 */
public final class CharacterTextureAtlas {

    public static final int ATLAS_SIZE = 1024;

    private String cachedKey = "";
    private Bitmap bitmap;
    private BitmapShader shader;

    public BitmapShader getShaderFor(CharacterModel m) {
        String key = m.base + "_" + m.skinIdx + "_" + m.hairIdx + "_" + m.hairColorIdx + "_"
                + m.outfitIdx + "_" + m.outfitColorIdx + "_" + m.bottomsIdx + "_" + m.shoesIdx + "_" + m.faceIdx;
        if (shader != null && key.equals(cachedKey)) {
            return shader;
        }
        cachedKey = key;
        if (bitmap == null) {
            bitmap = Bitmap.createBitmap(ATLAS_SIZE, ATLAS_SIZE, Bitmap.Config.ARGB_8888);
        }
        paintAtlas(new Canvas(bitmap), m);
        shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        return shader;
    }

    private void paintAtlas(Canvas c, CharacterModel m) {
        int skin = m.getSkinColor();
        int hair = m.getAccentColor();
        int outfit = m.getOutfitColor();

        // 1. TL Quadrant: High-Res Face Texture (0..512, 0..512)
        // Mapped cylindrically around head: u=0.25 -> front center (x=256), v=0 -> crown (y=0), v=1 -> chin (y=512)
        if (m.isHuman()) {
            paintHumanFace(c, m, skin, hair);
        } else {
            paintMascotFace(c, m, skin, hair);
        }

        // 2. TR Quadrant: Stage Couture Fabric (512..1024, 0..512)
        paintOutfitFabric(c, m, outfit, hair);

        // 3. BL Quadrant: Silky Glossy Flowing Hair (0..512, 512..1024)
        paintHairTexture(c, hair);

        // 4. BR Top Half: Bottoms / Fishnet Stockings (512..1024, 512..768)
        paintBottomsTexture(c, m, skin, outfit);

        // 5. BR Bottom Half: Smooth Contoured Skin / Fur / Glossy Boot Leather (512..1024, 768..1024)
        paintSkinAndBootTexture(c, m, skin, outfit);
    }

    /**
     * Paints a soft, photographic-leaning human face onto (0..512, 0..512).
     * Front of face sits at x = 256 (front hemisphere spans x = 128..384).
     * Eyes ~y=256, nose tip ~y=322, lips ~y=370, chin ~y=470. Painted hair covers the scalp so any
     * forehead/hair-cap overlap reads as hair instead of flickering skin.
     * faceIdx 6 ("Natural Beauty") is the Paris Pop look: large hazel doe eyes, soft liner, slim arched
     * brows, small nose and full rosy lips - deliberately understated, no cartoon outlines.
     */
    private void paintHumanFace(Canvas c, CharacterModel m, int skin, int hair) {
        boolean female = (m.base == CharacterModel.BASE_FEMALE);
        boolean natural = (m.faceIdx == 6);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // ---- SKIN BASE: soft top-lit gradient + front key light + side falloff (gives the low-poly head real form) ----
        p.setShader(new LinearGradient(0, 0, 0, 512,
                lighten(skin, 0.02f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(new RadialGradient(256, 250, 210,
                (0x9A << 24) | (lighten(skin, 0.12f) & 0x00FFFFFF), 0x00FFFFFF & skin, Shader.TileMode.CLAMP));
        c.drawRect(40, 40, 472, 472, p);
        int sideShade = (0x46 << 24) | (blend(skin, 0xFF5A2E24, 0.55f) & 0x00FFFFFF);
        p.setShader(new LinearGradient(70, 0, 170, 0, sideShade, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 170, 512, p);
        p.setShader(new LinearGradient(442, 0, 342, 0, sideShade, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(342, 0, 512, 512, p);
        p.setShader(null);

        // Soft cheekbone contour + warm youthful rosy blush
        int contour = (0x48 << 24) | (blend(skin, 0xFF6B3A2C, 0.44f) & 0x00FFFFFF);
        for (int side = -1; side <= 1; side += 2) {
            float cxk = 256 + side * 98;
            p.setShader(new RadialGradient(cxk, 344, 62, contour, 0x00000000, Shader.TileMode.CLAMP));
            c.drawCircle(cxk, 344, 62, p);
            int blushA = natural ? 0x64 : (female ? 0x70 : 0x22);
            int blush = (blushA << 24) | (blend(skin, 0xFFE87886, 0.62f) & 0x00FFFFFF);
            float bx = 256 + side * 72;
            p.setShader(new RadialGradient(bx, 304, 48, blush, 0x00000000, Shader.TileMode.CLAMP));
            c.drawCircle(bx, 304, 48, p);
            // Soft warm glow on the apple of the cheek
            p.setShader(new RadialGradient(256 + side * 60, 294, 24, 0x26FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            c.drawCircle(256 + side * 60, 294, 24, p);
        }
        p.setShader(null);

        // ---- EYES ----
        if (m.faceIdx == 5) {
            p.setColor(0xFF0B1020);
            c.drawRoundRect(new RectF(138, 224, 374, 286), 24, 24, p);
            p.setColor(hair);
            c.drawRoundRect(new RectF(154, 242, 358, 268), 12, 12, p);
        } else {
            int irisCol = natural ? 0xFF7D542E : ((m.faceIdx == 4) ? 0xFF2B6CB0 : (female ? 0xFF5A3620 : 0xFF2F4558));
            int browCol = natural ? darken(hair, 0.80f) : (female ? 0xFF2A1B16 : darken(hair, 0.72f));
            float eyeH = natural ? 1.24f : 1.05f;        // Cute, bright, expressive doe eyes!
            float eyeW = natural ? 1.10f : 1.02f;

            Paint lineP = new Paint(Paint.ANTI_ALIAS_FLAG);
            lineP.setStyle(Paint.Style.STROKE);
            lineP.setStrokeCap(Paint.Cap.ROUND);
            lineP.setStrokeJoin(Paint.Join.ROUND);

            for (int side = -1; side <= 1; side += 2) {
                float ex = 256f + side * 46f;
                float ey = 256f;
                boolean wink = (m.faceIdx == 3 && side < 0);

                // Soft eyelid shading / light eyeshadow
                int shadowCol = natural ? 0x38704C48 : (female ? 0x5A543038 : 0x223A2A28);
                p.setShader(new RadialGradient(ex, ey - 12, 40, shadowCol, 0x00000000, Shader.TileMode.CLAMP));
                c.drawOval(new RectF(ex - 42, ey - 42, ex + 42, ey + 14), p);
                p.setShader(null);

                // Upper-lid crease
                lineP.setColor(0x4C4A2820);
                lineP.setStrokeWidth(2.2f);
                Path crease = new Path();
                crease.moveTo(ex - 27 * eyeW, ey - 16 * eyeH);
                crease.quadTo(ex, ey - 34 * eyeH, ex + 29 * eyeW, ey - 14 * eyeH);
                c.drawPath(crease, lineP);

                if (wink) {
                    lineP.setColor(0xFF1A1014);
                    lineP.setStrokeWidth(4.5f);
                    Path wp = new Path();
                    wp.moveTo(ex - 27, ey + 2);
                    wp.quadTo(ex, ey - 12, ex + 27, ey + 2);
                    c.drawPath(wp, lineP);
                } else {
                    // Almond eye opening (inner corner slightly lower, outer corner lifted)
                    Path eyeShape = new Path();
                    float inX = ex - 28 * side * eyeW, outX = ex + 30 * side * eyeW;
                    eyeShape.moveTo(inX, ey + 3);
                    eyeShape.cubicTo(ex - 13 * side * eyeW, ey - 24 * eyeH, ex + 15 * side * eyeW, ey - 24 * eyeH, outX, ey - 3);
                    eyeShape.cubicTo(ex + 15 * side * eyeW, ey + 18 * eyeH, ex - 13 * side * eyeW, ey + 18 * eyeH, inX, ey + 3);
                    eyeShape.close();

                    // Sclera is never pure white: warm off-white, shaded toward the corners
                    p.setShader(new RadialGradient(ex, ey, 30 * eyeW, 0xFFF4EEEA, 0xFFD8C8C2, Shader.TileMode.CLAMP));
                    c.drawPath(eyeShape, p);
                    p.setShader(null);

                    c.save();
                    c.clipPath(eyeShape);
                    float ix = ex + side * 1.5f;
                    float iy = ey - 1f;
                    float ir = 15.5f * eyeH;
                    // Limbal ring, iris with radial fibres, pupil
                    p.setColor(darken(irisCol, 0.38f));
                    c.drawCircle(ix, iy, ir + 1.6f, p);
                    p.setShader(new RadialGradient(ix, iy + 2, ir, lighten(irisCol, natural ? 0.38f : 0.28f), darken(irisCol, 0.80f), Shader.TileMode.CLAMP));
                    c.drawCircle(ix, iy, ir, p);
                    p.setShader(null);
                    Paint fib = new Paint(Paint.ANTI_ALIAS_FLAG);
                    fib.setStrokeWidth(1.1f);
                    fib.setColor((0x50 << 24) | (lighten(irisCol, 0.55f) & 0x00FFFFFF));
                    for (int k = 0; k < 18; k++) {
                        double a = k * Math.PI * 2.0 / 18.0;
                        float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
                        c.drawLine(ix + ca * ir * 0.48f, iy + sa * ir * 0.48f, ix + ca * ir * 0.92f, iy + sa * ir * 0.92f, fib);
                    }
                    if (natural) { // warm gold ring around the pupil (hazel)
                        p.setColor(0x709A7A2A);
                        c.drawCircle(ix, iy, ir * 0.62f, p);
                    }
                    p.setColor(0xFF0D0A0C);
                    c.drawCircle(ix, iy, ir * 0.46f, p);
                    // Upper-lid shadow cast on the eyeball
                    p.setShader(new LinearGradient(0, ey - 24 * eyeH, 0, ey - 4, 0x70281A1E, 0x00000000, Shader.TileMode.CLAMP));
                    c.drawRect(ex - 34, ey - 28 * eyeH, ex + 34, ey - 2, p);
                    p.setShader(null);
                    // Catchlights (crisp double studio sparkle brings the eyes to life!)
                    p.setColor(0xFAFFFFFF);
                    c.drawCircle(ix - 5.2f, iy - 5.8f, 4.0f, p);
                    p.setColor(0xA0FFFFFF);
                    c.drawCircle(ix + 5.2f, iy + 4.8f, 2.0f, p);
                    c.restore();

                    // Upper lash line: rich dark espresso with subtle feminine lift
                    lineP.setColor(0xF6160D10);
                    lineP.setStrokeWidth(natural ? 4.4f : (female ? 4.8f : 3.0f));
                    Path upperLash = new Path();
                    upperLash.moveTo(inX + side * 1f, ey + 2);
                    upperLash.cubicTo(ex - 13 * side * eyeW, ey - 24 * eyeH, ex + 15 * side * eyeW, ey - 24 * eyeH, outX + 3 * side, ey - 6);
                    c.drawPath(upperLash, lineP);
                    if (female) {
                        // Individual outer lashes instead of a cartoon wing
                        lineP.setStrokeWidth(1.8f);
                        for (int k = 0; k < 5; k++) {
                            float t = 0.45f + k * 0.12f;
                            float lx = ex + side * (-13 + 46 * t) * eyeW * 0.66f;
                            float ly = ey - 20 * eyeH + k * 3.2f;
                            c.drawLine(lx, ly, lx + side * (5 + k * 1.6f), ly - 6 + k * 0.6f, lineP);
                        }
                    }
                    // Lower lash line + soft waterline
                    lineP.setColor(0x6A2E1C1E);
                    lineP.setStrokeWidth(1.8f);
                    Path lowerLash = new Path();
                    lowerLash.moveTo(inX + side * 6f, ey + 6);
                    lowerLash.quadTo(ex, ey + 19 * eyeH, outX, ey - 1);
                    c.drawPath(lowerLash, lineP);
                }

                // Tapered eyebrows: full at the head, thin tail, built from fine hair strokes for realism
                float browTop = (m.faceIdx == 2) ? ey - 40 : ey - 44;
                Path brow = new Path();
                brow.moveTo(ex - 30 * side, ey - 28);
                brow.cubicTo(ex - 12 * side, browTop - (natural ? 6 : 4), ex + 14 * side, browTop - (natural ? 8 : 5), ex + 37 * side, ey - 30);
                brow.cubicTo(ex + 14 * side, browTop + (natural ? 1 : 3), ex - 12 * side, browTop + 6, ex - 30 * side, ey - 20);
                brow.close();
                p.setColor((0xB0 << 24) | (browCol & 0x00FFFFFF));
                c.drawPath(brow, p);
                Paint hairP = new Paint(Paint.ANTI_ALIAS_FLAG);
                hairP.setStrokeWidth(1.4f);
                hairP.setStrokeCap(Paint.Cap.ROUND);
                hairP.setColor((0xC8 << 24) | (darken(browCol, 0.8f) & 0x00FFFFFF));
                for (int k = 0; k < 14; k++) {
                    float t = k / 13f;
                    float bx = ex + side * (-28 + 62 * t);
                    float by = ey - 24 - (float) Math.sin(t * Math.PI * 0.85) * (browTop > ey - 42 ? 14 : 18) + t * 2f;
                    c.drawLine(bx, by + 3, bx + side * (5 + 3 * t), by - 3 + t * 3, hairP);
                }
            }
        }

        // ---- NOSE: soft side planes, bridge highlight, small tip & nostrils (smaller for natural/female) ----
        float ns = natural ? 0.86f : (female ? 0.94f : 1.06f);
        p.setShader(new LinearGradient(236, 0, 254, 0, 0x2E583024, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(234, 270, 254, 324, p);
        p.setShader(new LinearGradient(276, 0, 258, 0, 0x2E583024, 0x00000000, Shader.TileMode.CLAMP));
        c.drawRect(258, 270, 278, 324, p);
        p.setShader(null);
        p.setColor(0x38FFFFFF);
        c.drawOval(new RectF(251, 276, 261, 318), p);
        p.setShader(new RadialGradient(256, 318, 12 * ns, 0x40FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(256, 318, 12 * ns, p);
        p.setShader(null);
        p.setColor(0x4E48241C);
        c.drawOval(new RectF(256 - 15 * ns, 324, 256 - 5 * ns, 331), p);
        c.drawOval(new RectF(256 + 5 * ns, 324, 256 + 15 * ns, 331), p);
        p.setShader(new RadialGradient(256, 340, 16, 0x2448241C, 0x00000000, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(240, 332, 272, 348), p);
        p.setShader(null);

        // ---- LIPS: cute natural rose-coral closed smirk/smile (petite & warm like pop style!) ----
        int lipBase = natural ? 0xFFD46A6E : (female ? 0xFFCE5C6B : blend(skin, 0xFF9E5A58, 0.42f));
        int lipDark = darken(lipBase, 0.78f);
        boolean openSmile = (m.faceIdx == 1);
        float lw = natural ? 0.86f : 1f;
        float L = 256 - 40 * lw, R = 256 + 40 * lw;

        Path upperLip = new Path();
        upperLip.moveTo(L, 364);
        upperLip.cubicTo(232, 356, 246, 352, 256, 358);
        upperLip.cubicTo(266, 352, 280, 356, R, 364);
        upperLip.quadTo(256, openSmile ? 374 : 378, L, 364);
        upperLip.close();
        p.setShader(new LinearGradient(0, 352, 0, 378, darken(lipBase, 0.92f), lipDark, Shader.TileMode.CLAMP));
        c.drawPath(upperLip, p);

        float lowTop = openSmile ? 388 : 379;
        Path lowerLip = new Path();
        lowerLip.moveTo(L + 4, 366);
        lowerLip.quadTo(256, lowTop, R - 4, 366);
        lowerLip.cubicTo(282, 398 + (natural ? 3 : 0), 230, 398 + (natural ? 3 : 0), L + 4, 366);
        lowerLip.close();
        p.setShader(new LinearGradient(0, 372, 0, 400, lipBase, darken(lipBase, 0.80f), Shader.TileMode.CLAMP));
        c.drawPath(lowerLip, p);
        p.setShader(null);

        if (openSmile) {
            Path teeth = new Path();
            teeth.moveTo(L + 10, 366);
            teeth.quadTo(256, 375, R - 10, 366);
            teeth.quadTo(256, 389, L + 10, 366);
            teeth.close();
            p.setColor(0xFFF6F1EC);
            c.drawPath(teeth, p);
        }

        Paint mouthP = new Paint(Paint.ANTI_ALIAS_FLAG);
        mouthP.setStyle(Paint.Style.STROKE);
        mouthP.setStrokeCap(Paint.Cap.ROUND);
        mouthP.setStrokeWidth(2.2f);
        mouthP.setColor(0x9A4A1E24);
        Path mouthLine = new Path();
        mouthLine.moveTo(L - 2, 362);
        mouthLine.quadTo(256, openSmile ? 376 : 381, R + 2, 362);
        c.drawPath(mouthLine, mouthP);
        // Lifted smile corners (soft dimple shadow)
        mouthP.setColor(0x504A1E24);
        mouthP.setStrokeWidth(2.0f);
        c.drawLine(L - 2, 362, L - 7, 356, mouthP);
        c.drawLine(R + 2, 362, R + 7, 356, mouthP);

        // Lip gloss highlight + chin shadow
        p.setColor(female ? 0x5CFFFFFF : 0x24FFFFFF);
        c.drawOval(new RectF(240, 384, 272, 392), p);
        p.setShader(new RadialGradient(256, 410, 30, 0x30583024, 0x00000000, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(226, 400, 286, 420), p);
        p.setShader(null);

        paintScalpHair(c, m, hair);
    }

    /** Paints hair over the scalp with a clean open center-part forehead (zero dark forehead streaks!). */
    private void paintScalpHair(Canvas c, CharacterModel m, int hair) {
        if (m.hairIdx == 9) return; // clean/natural bald look
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Path hl = new Path();
        hl.moveTo(0, 0);
        hl.lineTo(512, 0);
        hl.lineTo(512, 232);
        hl.quadTo(432, 214, 378, 174);
        hl.quadTo(346, 122, 310, 96);
        hl.quadTo(278, 76, 256, 78);
        hl.quadTo(234, 76, 202, 96);
        hl.quadTo(166, 122, 134, 174);
        hl.quadTo(80, 214, 0, 232);
        hl.close();
        p.setShader(new LinearGradient(0, 0, 0, 224, darken(hair, 0.68f), hair, Shader.TileMode.CLAMP));
        c.drawPath(hl, p);
        p.setShader(null);
        // Subtle feathered hairline blend (strictly inside the scalp edge, never down onto the brow!)
        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(7f);
        edge.setColor((0x44 << 24) | (hair & 0x00FFFFFF));
        c.drawPath(hl, edge);
        // Delicate warm spotlight gleam along the crown part
        p.setShader(new RadialGradient(256, 52, 70, 0x36FFE6C4, 0x00FFE6C4, Shader.TileMode.CLAMP));
        c.drawCircle(256, 52, 70, p);
        p.setShader(null);
    }

    /** High-craft fur/mascot face texture (Star Fox / Ratchet & Clank / Sonic Adventure 2 fidelity!) */
    private void paintMascotFace(Canvas c, CharacterModel m, int skin, int accent) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(skin);
        c.drawRect(0, 0, 512, 512, p);

        // Subtle plush fur directional strokes
        Random rng = new Random(m.base * 997L + m.skinIdx * 31L);
        Paint furP = new Paint(Paint.ANTI_ALIAS_FLAG);
        furP.setStrokeWidth(2.5f);
        for (int i = 0; i < 650; i++) {
            float x = rng.nextFloat() * 512;
            float y = rng.nextFloat() * 512;
            furP.setColor((rng.nextBoolean() ? 0x18FFFFFF : 0x18000000));
            c.drawLine(x, y, x + (rng.nextFloat() - 0.5f) * 8, y + 14 + rng.nextFloat() * 14, furP);
        }

        // Cream/lighter facial mask on lower cheeks for Fox / Cat / Bear / Bunny
        if (m.base == CharacterModel.BASE_FOX || m.base == CharacterModel.BASE_BEAR || m.base == CharacterModel.BASE_BUNNY) {
            int cream = blend(skin, 0xFFFFF6E8, 0.72f);
            p.setShader(new RadialGradient(256, 340, 145, cream, 0x00000000, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(100, 240, 412, 470), p);
            p.setShader(null);
        }

        // Expressive stylized illustrated eyes painted right onto the sculpted mascot head!
        if (m.base != CharacterModel.BASE_BOT && m.base != CharacterModel.BASE_FROG) {
            int iris = (m.base == CharacterModel.BASE_FOX) ? 0xFF10B981 : (m.base == CharacterModel.BASE_CAT ? 0xFFF59E0B : 0xFF2563EB);
            for (int side = -1; side <= 1; side += 2) {
                float ex = 256f + side * 46f;
                float ey = 224f;
                p.setColor(0xFFFAF8F6);
                c.drawOval(new RectF(ex - 26, ey - 28, ex + 26, ey + 24), p);
                p.setColor(iris);
                c.drawOval(new RectF(ex - 16, ey - 20, ex + 16, ey + 18), p);
                p.setColor(0xFF0E111A);
                c.drawOval(new RectF(ex - 10, ey - 13, ex + 10, ey + 12), p);
                p.setColor(0xFFFFFFFF);
                c.drawCircle(ex - 6, ey - 9, 5.5f, p);
                c.drawCircle(ex + 6, ey + 6, 2.5f, p);

                Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
                lp.setStyle(Paint.Style.STROKE);
                lp.setStrokeWidth(5f);
                lp.setColor(0xFF141824);
                c.drawArc(new RectF(ex - 27, ey - 30, ex + 27, ey + 24), 190, 160, false, lp);
            }
        }
    }

    /** TR Quadrant (512..1024, 0..512): Fine Glitter Micro-Sequins / Satin Gold / Stage Fabric */
    private void paintOutfitFabric(Canvas c, CharacterModel m, int outfit, int accent) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean glitter = (m.outfitIdx == 1 || m.outfitIdx == 2 || m.outfitIdx == 6);

        // Rich satin vertical base gradient
        p.setShader(new LinearGradient(512, 0, 1024, 512,
                lighten(outfit, 0.14f), darken(outfit, 0.78f), Shader.TileMode.CLAMP));
        c.drawRect(512, 0, 1024, 512, p);
        p.setShader(null);

        Random rng = new Random(m.outfitIdx * 313L + m.outfitColorIdx * 97L);
        if (glitter) {
            // Fine micro-sequin concert sparkle
            for (int i = 0; i < 2400; i++) {
                float x = 514 + rng.nextFloat() * 508;
                float y = 2 + rng.nextFloat() * 508;
                float r = 1.1f + rng.nextFloat() * 2.0f;
                int bright = rng.nextInt(100);
                if (bright > 82) {
                    p.setColor(m.outfitIdx == 2 ? 0xCCFFF8C4 : 0xCCEEF6FF);
                } else if (bright > 45) {
                    p.setColor(0x55FFFFFF);
                } else {
                    p.setColor(0x44000000);
                }
                c.drawCircle(x, y, r, p);
            }
            p.setColor(0x38000000);
            p.setStrokeWidth(2.2f);
            for (int sx = 540; sx < 1010; sx += 56) {
                c.drawLine(sx, 0, sx, 512, p);
            }
        } else if (m.outfitIdx == 0) {
            // Plush deep velvet romper with subtle painted sweetheart neckline cutout at front-top center (x=768, y=0..90)!
            p.setShader(new LinearGradient(512, 0, 512, 512,
                    lighten(outfit, 0.05f), darken(outfit, 0.72f), Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(new RadialGradient(768, 175, 220,
                    (0x22 << 24) | (lighten(outfit, 0.22f) & 0x00FFFFFF), 0x00000000, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Clean painted sweetheart V-dip showing warm bare décolletage skin (zero protruding ellipsoid!)
            int skin = m.getSkinColor();
            Path dip = new Path();
            dip.moveTo(722, 0);
            dip.lineTo(814, 0);
            dip.quadTo(790, 58, 768, 72);
            dip.quadTo(746, 58, 722, 0);
            dip.close();
            p.setColor(darken(skin, 0.96f));
            c.drawPath(dip, p);
        } else {
            // Soft tailored jersey / velvet fabric with realistic draping sheen & gentle shading
            p.setShader(new RadialGradient(768, 210, 260,
                    (0x28 << 24) | (lighten(outfit, 0.35f) & 0x00FFFFFF), 0x00000000, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Subtle knit/ribbed micro-texture & soft fold contours
            p.setColor(0x0DFFFFFF);
            p.setStrokeWidth(2.0f);
            for (int x = 516; x < 1024; x += 10) c.drawLine(x, 0, x, 512, p);
            p.setColor(0x16000000);
            p.setStrokeWidth(14f);
            c.drawLine(610, 0, 595, 512, p);
            c.drawLine(920, 0, 935, 512, p);
            if (m.outfitIdx == 4) { // Track jacket racing stripe
                p.setColor(0xEEFFFFFF);
                c.drawRect(755, 0, 780, 512, p);
            }
        }
    }

    /**
     * BL Quadrant (0..512, 512..1024): smooth, glossy hair. Low-frequency clumps + broad anisotropic
     * highlight ribbons (like real light on straight hair) instead of high-frequency strand noise,
     * which aliased into grain at game resolution.
     */
    private void paintHairTexture(Canvas c, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Warm golden concert spotlight sheen on silky hair
        int root = darken(hair, 0.64f);
        int tip = blend(hair, 0xFF9C6B4B, 0.16f);
        int sheen = blend(lighten(hair, 0.36f), 0xFFFFE4B8, 0.48f);

        p.setShader(new LinearGradient(0, 512, 0, 1024, new int[]{root, hair, tip},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 512, 512, 1024, p);
        p.setShader(null);

        // Broad soft clumps (strand groups), alternating slightly lighter / darker
        Random rng = new Random(hair * 17L + 42L);
        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        sp.setStyle(Paint.Style.STROKE);
        sp.setStrokeCap(Paint.Cap.ROUND);
        int clumps = 34;
        for (int i = 0; i < clumps; i++) {
            float x = (i + 0.5f) * (512f / clumps) + (rng.nextFloat() - 0.5f) * 6f;
            sp.setStrokeWidth(10f + rng.nextFloat() * 8f);
            sp.setColor((i % 2 == 0) ? 0x16000000 : 0x10FFFFFF);
            Path s = new Path();
            float w = (rng.nextFloat() - 0.5f) * 10f;
            s.moveTo(x, 512);
            s.cubicTo(x + w, 680, x - w, 860, x + w * 0.4f, 1024);
            c.drawPath(s, sp);
        }

        // Anisotropic highlight ribbons: a bright band across the crown and a softer one lower down,
        // with jagged strand-tip edges so they read as light on hair rather than a painted stripe.
        float[][] bands = {{604f, 34f, 0.85f}, {800f, 22f, 0.42f}};
        for (float[] b : bands) {
            float by = b[0], bh = b[1];
            int a = (int) (0xB0 * b[2]);
            Path ribbon = new Path();
            ribbon.moveTo(0, by);
            for (int x = 0; x <= 512; x += 16) {
                float wob = (float) Math.sin(x * 0.045f) * 6f;
                float notch = ((x / 16) % 2 == 0) ? -5f : 4f;
                ribbon.lineTo(x, by + wob + notch);
            }
            for (int x = 512; x >= 0; x -= 16) {
                float wob = (float) Math.sin(x * 0.045f) * 6f;
                float notch = ((x / 16) % 2 == 0) ? 9f : -6f;
                ribbon.lineTo(x, by + bh + wob + notch);
            }
            ribbon.close();
            p.setShader(new LinearGradient(0, by - 8, 0, by + bh + 10,
                    new int[]{0x00FFFFFF & sheen, (a << 24) | (sheen & 0x00FFFFFF), 0x00FFFFFF & sheen},
                    new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
            c.drawPath(ribbon, p);
            p.setShader(null);
        }

        // A few fine flyaway strands for detail (sparse, low contrast)
        sp.setStrokeWidth(1.2f);
        for (int i = 0; i < 46; i++) {
            float x = rng.nextFloat() * 512;
            sp.setColor(rng.nextBoolean() ? 0x22FFFFFF : 0x26000000);
            Path s = new Path();
            float w = (rng.nextFloat() - 0.5f) * 16f;
            s.moveTo(x, 520 + rng.nextFloat() * 60);
            s.cubicTo(x + w, 700, x - w, 860, x + w * 0.5f, 1010);
            c.drawPath(s, sp);
        }
    }

    /** BR Top Half (512..1024, 512..768): Real Diamond Fishnets / Bottoms Fabric! */
    private void paintBottomsTexture(Canvas c, CharacterModel m, int skin, int outfit) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (m.bottomsIdx == 0) {
            // Real warm skin under fine black diamond fishnet tights
            p.setColor(darken(skin, 0.94f));
            c.drawRect(512, 512, 1024, 768, p);
            p.setColor(0xB8100E16);
            p.setStrokeWidth(2.0f);
            int step = 14;
            for (int x = 512 - 256; x <= 1024 + 256; x += step) {
                c.drawLine(x, 512, x + 256, 768, p);
                c.drawLine(x + 256, 512, x, 768, p);
            }
        } else {
            int col = (m.bottomsIdx == 4) ? 0xFF264C88 : (m.bottomsIdx == 3 ? 0xFF283244 : outfit);
            p.setShader(new LinearGradient(512, 512, 512, 768,
                    lighten(col, 0.09f), darken(col, 0.78f), Shader.TileMode.CLAMP));
            c.drawRect(512, 512, 1024, 768, p);
            // Soft front-thigh sheen & subtle side shading (smooth concert pants, zero pinstripes!)
            p.setShader(new LinearGradient(512, 512, 1024, 512,
                    new int[]{0x28000000, 0x00000000, 0x16FFFFFF, 0x00000000, 0x28000000},
                    new float[]{0f, 0.25f, 0.50f, 0.75f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(512, 512, 1024, 768, p);
            p.setShader(null);
        }
    }

    /** BR Bottom Half: Left=(512..768, 768..1024) Smooth Skin/Fur, Right=(768..1024, 768..1024) Patent Leather Boots */
    private void paintSkinAndBootTexture(Canvas c, CharacterModel m, int skin, int outfit) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Warm realistic contoured skin tile with soft rosy subsurface undertone & sheen
        int warmShadow = blend(darken(skin, 0.90f), 0xFFB86A5C, 0.16f);
        p.setShader(new LinearGradient(512, 768, 768, 1024, lighten(skin, 0.08f), warmShadow, Shader.TileMode.CLAMP));
        c.drawRect(512, 768, 768, 1024, p);
        p.setShader(new RadialGradient(640, 880, 125, 0x18FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawRect(512, 768, 768, 1024, p);
        p.setShader(null);

        // Sleek opaque matte-satin thigh-high stocking / boot tile (smooth dark velvet sheen!)
        int bootCol = (m.shoesIdx == 0) ? 0xFF101016 : (m.shoesIdx == 1 ? darken(outfit, 0.72f) : outfit);
        p.setShader(new LinearGradient(768, 768, 1024, 768,
                darken(bootCol, 0.65f), lighten(bootCol, m.shoesIdx == 0 ? 0.12f : 0.24f), Shader.TileMode.MIRROR));
        c.drawRect(768, 768, 1024, 1024, p);
        p.setShader(null);
    }

    private static int darken(int c, float f) {
        return Color.rgb((int) (Color.red(c) * f), (int) (Color.green(c) * f), (int) (Color.blue(c) * f));
    }

    private static int lighten(int c, float t) {
        return blend(c, 0xFFFFFFFF, t);
    }

    private static int blend(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return Color.rgb(
                (int) (Color.red(c1) * (1 - t) + Color.red(c2) * t),
                (int) (Color.green(c1) * (1 - t) + Color.green(c2) * t),
                (int) (Color.blue(c1) * (1 - t) + Color.blue(c2) * t));
    }
}
