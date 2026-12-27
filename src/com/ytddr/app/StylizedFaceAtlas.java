package com.ytddr.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Universal High-Craft 1024x1024 Stylized Cel-Shaded Texture Atlas ("Cosmic Dance / Cel-Comic" Style).
 *
 * Supports ALL 9 Character Bases (Female, Male, Fox, Cat, Bunny, Bear, Frog, Cyber Bot, Duck),
 * ALL 17 Stage Outfits, ALL 11 Expressions, ALL 10 Bottoms, and ALL 10 Shoes — including all
 * 45+ trophy-unlockable cosmic wardrobe pieces!
 *
 * UV Layout (0..1 x 0..1):
 *  - TL (0.0..0.5, 0.0..0.5): Expressive stylized Face (Human, Mascot, or Cyber Bot LED visor!)
 *  - TR (0.5..1.0, 0.0..0.5): Continuous Torso + Collarbone + Outfit bodice/jacket/prism-mesh/kimono
 *  - BL (0.0..0.5, 0.5..1.0): Stylized glossy Hair / Fur / Plume with bold anime halo band
 *  - BR-Left  (0.5..0.75, 0.5..1.0): Continuous Leg (shorts/pants -> bare thigh -> fishnets/thigh-highs -> boots/sneakers)
 *  - BR-Right (0.75..1.0, 0.5..0.875): Continuous Arm/Sleeve -> bare Wrist/Hand
 *  - BR-Corner (0.75..0.875, 0.875..1.0): Matte obsidian accessory tile (headset mic, heels, shades)
 *  - BR-Corner (0.875..1.0, 0.875..1.0): Bright luminous accent/gold/neon trim tile (tiaras, wings, rings, guitar!)
 */
public final class StylizedFaceAtlas {

    public static final int SIZE = 1024;
    private final int texSize;
    private Bitmap bitmap;
    private int version = 0;
    private String cachedKey = "";

    public StylizedFaceAtlas() {
        this(SIZE);
    }

    public StylizedFaceAtlas(int texSize) {
        this.texSize = Math.max(128, Math.min(SIZE, texSize));
    }

    public Bitmap getBitmap(CharacterModel m) {
        String key = m.base + "_" + m.skinIdx + "_" + m.hairIdx + "_" + m.hairColorIdx + "_"
                + m.outfitIdx + "_" + m.outfitColorIdx + "_" + m.bottomsIdx + "_" + m.shoesIdx + "_" + m.faceIdx;
        if (bitmap != null && key.equals(cachedKey)) return bitmap;
        cachedKey = key;
        if (bitmap == null) {
            bitmap = Bitmap.createBitmap(texSize, texSize, Bitmap.Config.ARGB_8888);
        }
        Canvas c = new Canvas(bitmap);
        if (texSize != SIZE) {
            float sc = texSize / (float) SIZE;
            c.scale(sc, sc);
        }
        paint(c, m);
        version++;
        return bitmap;
    }

    public int getVersion() { return version; }

    private void paint(Canvas c, CharacterModel m) {
        int skin = m.getSkinColor();
        int hair = m.getAccentColor();
        int outfit = m.getOutfitColor();

        paintFace(c, m, skin, hair);
        paintTorsoAndOutfit(c, m, skin, outfit, hair);
        paintStylizedHair(c, m, hair);
        paintLegsArmsAndSwatches(c, m, skin, outfit, hair);
    }

    // =========================================================================
    //  TL (0..512, 0..512): EXPRESSIVE STYLIZED FACE FOR ALL 9 BASES & 11 FACES
    // =========================================================================

    private void paintFace(Canvas c, CharacterModel m, int skin, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. Base skin / fur / alloy fill
        if (m.base == CharacterModel.BASE_BOT) {
            paintCyberBotFace(c, skin, hair, m.faceIdx);
            return;
        }
        // Dedicated High-Fidelity Stylized Duck Face runs BEFORE human faces so saved Duck profiles never get human helmet bands!
        if (m.base == CharacterModel.BASE_DUCK && m.faceIdx != 18) {
            paintDuckFace(c, skin);
            return;
        }
        if (m.faceIdx == 11) {
            paintBubsFace(c, m, skin, hair);
            return;
        }
        if (m.faceIdx == 12) {
            paintSantaFace(c, skin);
            return;
        }
        if (m.faceIdx == 13) {
            paintKarateFace(c, skin, hair);
            return;
        }
        if (m.faceIdx == 14) {
            paintKnightFace(c);
            return;
        }
        if (m.faceIdx == 15) {
            paintSciFiGirlFace(c, skin, hair);
            return;
        }
        if (m.faceIdx == 16) {
            paintSheetGhostFace(c);
            return;
        }
        if (m.faceIdx == 17) {
            paintMummyFace(c);
            return;
        }
        if (m.faceIdx == 18) {
            paintWerewolfFace(c);
            return;
        }
        if (m.faceIdx == 19) {
            paintSwoleFace(c, skin);
            return;
        }
        if (m.faceIdx == 20) {
            paintDudeFace(c, skin, hair);
            return;
        }
        if (m.faceIdx == 21) {
            paintDanFace(c, skin, hair);
            return;
        }
        if (m.faceIdx == 22) {
            paintWizardFace(c, skin);
            return;
        }
        if (m.faceIdx == 23) {
            paintSasquatchFace(c);
            return;
        }
        if (m.faceIdx == 24) {
            paintNinjaFace(c, skin);
            return;
        }
        if (m.faceIdx == 25) {
            paintAlienFace(c);
            return;
        }
        if (m.faceIdx == 26) {
            paintFootballFace(c, skin);
            return;
        }
        if (m.faceIdx == 27) {
            paintSkaterFace(c, skin);
            return;
        }
        if (m.faceIdx == 28) {
            paintHotdogFace(c, skin);
            return;
        }
        if (m.faceIdx == 29) {
            paintSnowmanFace(c);
            return;
        }
        if (m.faceIdx == 30) {
            paintCorgiFace(c);
            return;
        }
        if (m.faceIdx == 31) {
            paintGingyFace(c);
            return;
        }
        if (m.faceIdx == 32) {
            paintTimothyFace(c);
            return;
        }
        if (m.faceIdx == 33) {
            paintFarmerFace(c, skin);
            return;
        }
        if (m.faceIdx == 34) {
            paintAstronautVisorFace(c);
            return;
        }
        // Dedicated High-Fidelity Stylized Animal Faces (matching Corgi & Gingy fidelity!)
        if (m.base == CharacterModel.BASE_BUNNY && m.faceIdx != 18) {
            paintBunnyFace(c, skin);
            return;
        }
        if (m.base == CharacterModel.BASE_FOX && m.faceIdx != 30 && m.outfitIdx != 37 && m.faceIdx != 18 && m.outfitIdx != 24) {
            paintFoxFace(c, skin);
            return;
        }

        p.setShader(new LinearGradient(0, 0, 0, 512,
                lighten(skin, 0.08f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(new RadialGradient(256, 250, 210,
                (0x80 << 24) | (lighten(skin, 0.14f) & 0x00FFFFFF), 0x00FFFFFF & skin, Shader.TileMode.CLAMP));
        c.drawRect(24, 24, 488, 488, p);
        p.setShader(null);

        // Species fur cheek blazes & muzzle patterns
        if (m.base == CharacterModel.BASE_FOX) {
            // Iconic cream fox cheek tufts & lower muzzle blaze!
            p.setColor(0xFFFFF5E6);
            Path blaze = new Path();
            blaze.moveTo(0, 290);
            blaze.quadTo(140, 260, 256, 315);
            blaze.quadTo(372, 260, 512, 290);
            blaze.lineTo(512, 512);
            blaze.lineTo(0, 512);
            blaze.close();
            c.drawPath(blaze, p);
        } else if (m.base == CharacterModel.BASE_BEAR || m.base == CharacterModel.BASE_CAT || m.base == CharacterModel.BASE_BUNNY) {
            // Soft warm cream muzzle oval
            p.setColor(blend(lighten(skin, 0.45f), 0xFFFFF6EA, 0.55f));
            c.drawOval(new RectF(186, 294, 326, 408), p);
        }

        // Warm coral-peach Cel-Comic cheek blush (softer on male)
        int blushAlpha = (m.base == CharacterModel.BASE_MALE) ? 0x36 : 0x6C;
        for (int side = -1; side <= 1; side += 2) {
            float bx = 256 + side * 76;
            p.setShader(new RadialGradient(bx, 294, 46,
                    (blushAlpha << 24) | 0x00E86A82, 0x00E86A82, Shader.TileMode.CLAMP));
            c.drawCircle(bx, 294, 46, p);
            if (m.base != CharacterModel.BASE_MALE) {
                p.setShader(null);
                p.setColor(0x52FFFFFF);
                c.drawOval(new RectF(bx - 13 + side * 5, 282, bx + 11 + side * 5, 291), p);
            }
        }
        p.setShader(null);

        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        // ---- EYES (11 Expressions + Species Variants!) ----
        if (m.faceIdx == 5 || m.faceIdx == 10) {
            // Cyber Visor (#5) or Cool Neon Shades (#10)
            boolean neonShades = (m.faceIdx == 10);
            int v1 = neonShades ? 0xFFFF2A85 : 0xFF00F0FF;
            int v2 = neonShades ? 0xFF00F0FF : 0xFF7C3AED;
            RectF vr = new RectF(152, 214, 360, 286);
            p.setShader(new LinearGradient(152, 214, 360, 286, v1, v2, Shader.TileMode.CLAMP));
            c.drawRoundRect(vr, 24, 24, p);
            p.setShader(null);
            lp.setColor(0xFF140A24);
            lp.setStrokeWidth(7f);
            c.drawRoundRect(vr, 24, 24, lp);
            // Crisp diagonal anime lens reflection
            p.setColor(0x88FFFFFF);
            Path glare = new Path();
            glare.moveTo(186, 222); glare.lineTo(224, 222); glare.lineTo(194, 278); glare.lineTo(164, 278); glare.close();
            c.drawPath(glare, p);
            Path glare2 = new Path();
            glare2.moveTo(286, 222); glare2.lineTo(312, 222); glare2.lineTo(288, 278); glare2.lineTo(266, 278); glare2.close();
            c.drawPath(glare2, p);
        } else if (m.base != CharacterModel.BASE_FROG) {
            // Frog eyes are 3D top-mounted on head; all other bases paint lush expressive eyes here!
            int irisTop, irisMid, irisBot;
            if (m.faceIdx == 7) { // Cosmic Star Eyes!
                irisTop = 0xFF2E1065; irisMid = 0xFF9333EA; irisBot = 0xFF22D3EE;
            } else if (m.faceIdx == 9) { // Hyper Idol Sparkle!
                irisTop = 0xFF831843; irisMid = 0xFFEC4899; irisBot = 0xFFFDE047;
            } else if (m.base == CharacterModel.BASE_FOX) {
                irisTop = 0xFF7C2D12; irisMid = 0xFFEA580C; irisBot = 0xFFFDE047;
            } else if (m.base == CharacterModel.BASE_CAT) {
                irisTop = 0xFF064E3B; irisMid = 0xFF10B981; irisBot = 0xFFA7F3D0;
            } else if (m.base == CharacterModel.BASE_BUNNY) {
                irisTop = 0xFF701A75; irisMid = 0xFFD946EF; irisBot = 0xFFFBCFE8;
            } else if (m.base == CharacterModel.BASE_MALE) {
                irisTop = 0xFF1E293B; irisMid = 0xFF475569; irisBot = 0xFF38BDF8;
            } else {
                irisTop = 0xFF4A2511; irisMid = 0xFF8C5228; irisBot = 0xFFE6A445;
            }

            int lashInk = 0xFF1A0D1C;
            boolean isWink = (m.faceIdx == 3 || m.faceIdx == 8);
            boolean isFierce = (m.faceIdx == 2);
            boolean starCatch = (m.faceIdx == 4 || m.faceIdx == 7 || m.faceIdx == 9);
            float eyeHScale = (m.base == CharacterModel.BASE_MALE) ? 0.78f : 1.0f;

            for (int side = -1; side <= 1; side += 2) {
                float ex = 256f + side * 52f;
                float ey = 252f;

                if (isWink && side == 1) {
                    // Playful crisp curved anime wink!
                    lp.setColor(lashInk);
                    lp.setStrokeWidth(7.5f);
                    Path wink = new Path();
                    wink.moveTo(ex - 30, ey + 6);
                    wink.quadTo(ex, ey - 18, ex + 34, ey + 4);
                    c.drawPath(wink, lp);
                    lp.setStrokeWidth(3.2f);
                    c.drawLine(ex + 26, ey - 2, ex + 40, ey - 10, lp);
                } else {
                    if (m.base != CharacterModel.BASE_MALE) {
                        p.setShader(new RadialGradient(ex, ey - 14, 46, 0x4CA84E68, 0x00A84E68, Shader.TileMode.CLAMP));
                        c.drawOval(new RectF(ex - 48, ey - 46, ex + 48, ey + 14), p);
                        p.setShader(null);
                    }

                    Path eye = new Path();
                    float inX = ex - 33 * side, outX = ex + 36 * side;
                    float topLift = (isFierce ? 24f : 32f) * eyeHScale;
                    float botDrop = 24f * eyeHScale;
                    eye.moveTo(inX, ey + 6);
                    eye.cubicTo(ex - 16 * side, ey - topLift, ex + 18 * side, ey - topLift, outX, ey - 4);
                    eye.cubicTo(ex + 18 * side, ey + botDrop, ex - 16 * side, ey + botDrop, inX, ey + 6);
                    eye.close();

                    p.setShader(new LinearGradient(0, ey - 30, 0, ey + 22, 0xFFDAD0DC, 0xFFFFFBF8, Shader.TileMode.CLAMP));
                    c.drawPath(eye, p);
                    p.setShader(null);

                    c.save();
                    c.clipPath(eye);
                    float ix = ex - side * 4.5f;
                    float iy = ey - 1.5f;
                    float ir = (m.base == CharacterModel.BASE_MALE) ? 19f : 22.5f;

                    p.setColor(lashInk);
                    c.drawCircle(ix, iy, ir + 2.2f, p);
                    p.setShader(new LinearGradient(ix, iy - ir, ix, iy + ir,
                            new int[]{irisTop, irisMid, irisBot}, new float[]{0.15f, 0.55f, 0.95f}, Shader.TileMode.CLAMP));
                    c.drawCircle(ix, iy, ir, p);
                    p.setShader(null);

                    p.setShader(new RadialGradient(ix, iy + ir * 0.48f, ir * 0.65f, 0xCCFFE082, 0x00FFE082, Shader.TileMode.CLAMP));
                    c.drawCircle(ix, iy + ir * 0.42f, ir * 0.68f, p);
                    p.setShader(null);

                    p.setColor(0xFF120814);
                    c.drawCircle(ix, iy - 1f, ir * 0.44f, p);

                    p.setShader(new LinearGradient(0, ey - 30, 0, ey - 4, 0x851A0A22, 0x00000000, Shader.TileMode.CLAMP));
                    c.drawRect(ex - 42, ey - 32, ex + 42, ey - 2, p);
                    p.setShader(null);

                    // Bold studio catchlights (or 4-point comic star catchlights for Starry/Cosmic faces!)
                    if (starCatch) {
                        drawMiniStar(c, ix - 6f, iy - 7f, 10f, 0xFFFFFFFF);
                        drawMiniStar(c, ix + 7f, iy + 6f, 6f, 0xFFFFE066);
                    } else {
                        p.setColor(0xFFFFFFFF);
                        c.drawOval(new RectF(ix - 12f, iy - 13f, ix - 2.5f, iy - 4.5f), p);
                        p.setColor(0xE0FFFFFF);
                        c.drawCircle(ix + 7.5f, iy + 6.5f, 3.2f, p);
                    }
                    c.restore();

                    lp.setColor(lashInk);
                    lp.setStrokeWidth(m.base == CharacterModel.BASE_MALE ? 5.2f : 6.2f);
                    Path upperLash = new Path();
                    upperLash.moveTo(inX + side * 1f, ey + 5);
                    upperLash.cubicTo(ex - 16 * side, ey - topLift, ex + 18 * side, ey - topLift, outX + 6 * side, ey - 10);
                    c.drawPath(upperLash, lp);
                    if (m.base != CharacterModel.BASE_MALE) {
                        lp.setStrokeWidth(2.8f);
                        c.drawLine(outX + 1 * side, ey - 6, outX + 10 * side, ey - 14, lp);
                    }
                }

                // Expressive brows (sharper on fierce/male!)
                Path brow = new Path();
                float innerY = isFierce ? (ey - 28) : (ey - 34);
                float outerY = isFierce ? (ey - 44) : (ey - 36);
                float thick = (m.base == CharacterModel.BASE_MALE) ? 13f : 8.5f;
                brow.moveTo(ex - 32 * side, innerY);
                brow.cubicTo(ex - 12 * side, ey - 54, ex + 16 * side, ey - 56, ex + 40 * side, outerY);
                brow.cubicTo(ex + 16 * side, ey - 45, ex - 12 * side, innerY + thick, ex - 32 * side, innerY + thick);
                brow.close();
                p.setColor(darken(hair, 0.72f));
                c.drawPath(brow, p);
            }
        }

        // ---- NOSE & MOUTH ----
        if (m.base == CharacterModel.BASE_FOX || m.base == CharacterModel.BASE_CAT
                || m.base == CharacterModel.BASE_BUNNY || m.base == CharacterModel.BASE_BEAR) {
            // Cute stylized mascot button nose + ":3" smile + whiskers!
            p.setColor(m.base == CharacterModel.BASE_BUNNY ? 0xFFF472B6 : 0xFF1A0F1E);
            c.drawOval(new RectF(238, 298, 274, 322), p);
            p.setColor(0x90FFFFFF);
            c.drawOval(new RectF(246, 302, 260, 309), p);

            lp.setColor(0xFF1E1024);
            lp.setStrokeWidth(4.5f);
            Path wMouth = new Path();
            wMouth.moveTo(214, 356);
            wMouth.quadTo(235, 376, 256, 350);
            wMouth.quadTo(277, 376, 298, 356);
            c.drawPath(wMouth, lp);
            c.drawLine(256, 322, 256, 350, lp);

            if (m.base == CharacterModel.BASE_CAT || m.base == CharacterModel.BASE_FOX) {
                lp.setColor(0xAA1E1024);
                lp.setStrokeWidth(3.0f);
                for (int side = -1; side <= 1; side += 2) {
                    c.drawLine(256 + side * 78, 320, 256 + side * 136, 310, lp);
                    c.drawLine(256 + side * 78, 338, 256 + side * 138, 342, lp);
                }
            }
        } else if (m.base == CharacterModel.BASE_FROG) {
            // Wide joyful pop-frog smile!
            lp.setColor(0xFF122818);
            lp.setStrokeWidth(6.0f);
            Path grin = new Path();
            grin.moveTo(156, 326);
            grin.quadTo(256, 396, 356, 326);
            c.drawPath(grin, lp);
        } else if (m.base == CharacterModel.BASE_DUCK) {
            // Bill is sculpted in 3D, so paint clean golden face underneath
        } else {
            // Human dainty nose + expressive smile (Paris Pop / Male / Idol!)
            p.setShader(new RadialGradient(256, 306, 11, 0x62FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            c.drawCircle(256, 306, 11, p);
            p.setShader(new RadialGradient(256, 316, 11, 0x3A984846, 0x00984846, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(246, 311, 266, 322), p);
            p.setShader(null);
            p.setColor(0x55582624);
            c.drawOval(new RectF(247, 314, 252, 318), p);
            c.drawOval(new RectF(260, 314, 265, 318), p);

            float L = 212f, R = 300f;
            if (m.base == CharacterModel.BASE_MALE) {
                // Clean confident male pop smile
                lp.setColor(0xCC4A1E24);
                lp.setStrokeWidth(4.0f);
                Path sm = new Path();
                sm.moveTo(L + 8, 354);
                sm.quadTo(256, 374, R - 8, 354);
                c.drawPath(sm, lp);
                p.setColor(0x40C06068);
                c.drawOval(new RectF(230, 362, 282, 376), p);
            } else {
                int lipTop = (m.faceIdx == 0 || m.faceIdx == 9) ? 0xFFE11D48 : 0xFFC94462;
                int lipBot = (m.faceIdx == 0 || m.faceIdx == 9) ? 0xFFFB7185 : 0xFFE66882;
                Path uLip = new Path();
                uLip.moveTo(L, 354);
                uLip.cubicTo(232, 341, 247, 340, 256, 348);
                uLip.cubicTo(265, 340, 280, 341, R, 354);
                uLip.quadTo(256, 366, L, 354);
                uLip.close();
                p.setColor(lipTop);
                c.drawPath(uLip, p);

                Path teeth = new Path();
                teeth.moveTo(L + 12, 355);
                teeth.quadTo(256, 366, R - 12, 355);
                teeth.quadTo(256, 372, L + 12, 355);
                teeth.close();
                p.setColor(0xFFFDF8FA);
                c.drawPath(teeth, p);

                Path lLip = new Path();
                lLip.moveTo(L + 5, 356);
                lLip.quadTo(256, 372, R - 5, 356);
                lLip.cubicTo(282, 392, 230, 392, L + 5, 356);
                lLip.close();
                p.setShader(new LinearGradient(0, 360, 0, 392, lipBot, darken(lipTop, 0.78f), Shader.TileMode.CLAMP));
                c.drawPath(lLip, p);
                p.setShader(null);

                if (m.faceIdx == 8) { // Cheeky Tongue Wink!
                    p.setColor(0xFFFF6B8B);
                    c.drawOval(new RectF(248, 364, 282, 398), p);
                    lp.setColor(0xAA881337);
                    lp.setStrokeWidth(2.4f);
                    c.drawLine(265, 368, 266, 388, lp);
                }

                lp.setColor(0xD0461224);
                lp.setStrokeWidth(2.8f);
                Path mLine = new Path();
                mLine.moveTo(L - 4, 350);
                mLine.quadTo(256, 369, R + 4, 350);
                c.drawPath(mLine, lp);

                p.setColor(0xA8FFFFFF);
                c.drawOval(new RectF(239, 373, 273, 381), p);
            }
        }

        // Scalp hairline for humans with hair
        if (m.isHuman() && m.hairIdx != 9) {
            Path scalp = new Path();
            scalp.moveTo(0, 0); scalp.lineTo(512, 0); scalp.lineTo(512, 260);
            scalp.quadTo(426, 224, 368, 174);
            scalp.quadTo(328, 134, 294, 118);
            scalp.quadTo(268, 108, 256, 122);
            scalp.quadTo(244, 108, 218, 118);
            scalp.quadTo(184, 134, 144, 174);
            scalp.quadTo(86, 224, 0, 260);
            scalp.close();
            p.setShader(new LinearGradient(0, 0, 0, 240, darken(hair, 0.48f), hair, Shader.TileMode.CLAMP));
            c.drawPath(scalp, p);
            p.setShader(null);
        }
    }

    /** Classic Jolly Santa face: rosy glowing cheeks & nose, twinkling smiling eyes, bushy white brows & lush white beard/mustache! */
    private void paintSantaFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        int warmSkin = blend(skin, 0xFFF5BFA6, 0.55f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(warmSkin, 0.08f), darken(warmSkin, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Rosy winter-glow Santa cheeks & plump cherry-peach nose!
        for (int side = -1; side <= 1; side += 2) {
            float bx = 256 + side * 68;
            p.setShader(new RadialGradient(bx, 286, 52, 0x72E25858, 0x00E25858, Shader.TileMode.CLAMP));
            c.drawCircle(bx, 286, 52, p);
        }
        p.setShader(new RadialGradient(256, 294, 28, 0x76DE5656, 0x00DE5656, Shader.TileMode.CLAMP));
        c.drawCircle(256, 294, 28, p);
        p.setShader(null);

        // Twinkling cheerful eyes + bushy snow-white eyebrows!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 48f;
            float ey = 248f;

            Path eye = new Path();
            eye.addOval(new RectF(ex - 26, ey - 18, ex + 26, ey + 16), Path.Direction.CW);
            p.setColor(0xFFFAF8F5);
            c.drawPath(eye, p);

            c.save();
            c.clipPath(eye);
            p.setColor(0xFF1F3B5C);
            c.drawCircle(ex, ey, 14f, p);
            p.setColor(0xFF3B82C4);
            c.drawCircle(ex, ey + 2f, 10f, p);
            p.setColor(0xFF0B111E);
            c.drawCircle(ex, ey, 6.2f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex - 4.5f, ey - 4.5f, 4.2f, p);
            c.restore();

            // Jolly laugh-crinkle eyelids
            lp.setColor(0xFF3E201C);
            lp.setStrokeWidth(4.5f);
            c.drawArc(new RectF(ex - 26, ey - 18, ex + 26, ey + 16), 195, 150, false, lp);
            lp.setColor(0x886E3830);
            lp.setStrokeWidth(2.6f);
            c.drawLine(ex + side * 26, ey - 2, ex + side * 38, ey - 8, lp);
            c.drawLine(ex + side * 26, ey + 6, ex + side * 38, ey + 8, lp);

            // Thick fluffy snow-white Santa eyebrows!
            p.setColor(0xFFFDFBF6);
            c.drawOval(new RectF(ex - 36, ey - 42, ex + 36, ey - 18), p);
            lp.setColor(0x55D4C8B8);
            lp.setStrokeWidth(2.2f);
            c.drawArc(new RectF(ex - 34, ey - 40, ex + 34, ey - 20), 190, 160, false, lp);
        }

        // Plump shiny nose highlight
        p.setColor(0x88FFE6DC);
        c.drawOval(new RectF(246, 282, 266, 294), p);

        // Lush curly white beard base wrapping lower face & jaw (seamless beneath 3D sculpted beard!)
        p.setShader(new LinearGradient(0, 315, 0, 512, 0xFFFFFDF8, 0xFFEAE2D4, Shader.TileMode.CLAMP));
        Path beard = new Path();
        beard.moveTo(0, 290);
        beard.quadTo(110, 305, 182, 326);
        beard.quadTo(256, 308, 330, 326);
        beard.quadTo(402, 305, 512, 290);
        beard.lineTo(512, 512);
        beard.lineTo(0, 512);
        beard.close();
        c.drawPath(beard, p);
        p.setShader(null);

        // Warm jolly smile peeking beneath the mustache
        p.setColor(0xFFB93848);
        c.drawOval(new RectF(230, 344, 282, 366), p);

        // Big curved white handlebar mustache puffs!
        p.setColor(0xFFFFFEF9);
        for (int side = -1; side <= 1; side += 2) {
            Path stache = new Path();
            stache.moveTo(256, 316);
            stache.cubicTo(256 + side * 38, 304, 256 + side * 88, 326, 256 + side * 98, 354);
            stache.cubicTo(256 + side * 72, 368, 256 + side * 34, 354, 256, 344);
            stache.close();
            c.drawPath(stache, p);
            lp.setColor(0x55C8BEB0);
            lp.setStrokeWidth(2.6f);
            c.drawPath(stache, lp);
        }

        // White hair around temples & upper scalp beneath Santa hat
        p.setColor(0xFFF8F4EC);
        c.drawRect(0, 0, 512, 168, p);
        c.drawOval(new RectF(32, 148, 142, 300), p);
        c.drawOval(new RectF(370, 148, 480, 300), p);
    }

    /** Karate Guy Battle-Cry Face: squinted fierce eyes behind aviator nerd glasses, scruffy brown stubble & yelling HI-YA!! mouth! */
    private void paintKarateFace(Canvas c, int skin, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        int warmSkin = blend(skin, 0xFFF2C2A2, 0.50f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(warmSkin, 0.08f), darken(warmSkin, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Scruffy chestnut-brown beard stubble along jawline, chin & upper lip
        p.setShader(new RadialGradient(256, 392, 142, 0x86543322, 0x00543322, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(112, 290, 400, 482), p);
        p.setShader(null);
        p.setColor(0x664A2B1A);
        for (int k = 0; k < 44; k++) {
            float sx = 152 + ((k * 37) % 208);
            float sy = 330 + ((k * 23) % 104);
            if (Math.abs(sx - 256) < 42 && sy > 336 && sy < 394) continue; // keep mouth clear
            c.drawCircle(sx, sy, 2.2f, p);
        }

        // Translucent warm-amber retro aviator glasses tint & intense fiercely squinted eyes!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 56f;
            float ey = 252f;
            p.setColor(0x28D4A858);
            c.drawRoundRect(new RectF(ex - 48, ey - 38, ex + 48, ey + 44), 22, 22, p);

            // Narrow intense battle-focus eyes!
            Path eye = new Path();
            eye.moveTo(ex - 30 * side, ey + 2);
            eye.quadTo(ex, ey - 20, ex + 32 * side, ey - 4);
            eye.quadTo(ex, ey + 14, ex - 30 * side, ey + 2);
            eye.close();
            p.setColor(0xFFFDFBF8);
            c.drawPath(eye, p);

            c.save();
            c.clipPath(eye);
            p.setColor(0xFF4A2B18);
            c.drawCircle(ex, ey - 1f, 12.5f, p);
            p.setColor(0xFF100A08);
            c.drawCircle(ex, ey - 1f, 6.5f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex - 4f, ey - 5f, 3.6f, p);
            c.restore();

            lp.setColor(0xFF281610);
            lp.setStrokeWidth(4.5f);
            c.drawPath(eye, lp);

            // Glossy diagonal glass sheen
            p.setColor(0x40FFFFFF);
            Path sheen = new Path();
            sheen.moveTo(ex - 30, ey - 34); sheen.lineTo(ex - 12, ey - 34);
            sheen.lineTo(ex - 26, ey + 34); sheen.lineTo(ex - 40, ey + 34);
            sheen.close();
            c.drawPath(sheen, p);

            // Expressive arched furrowed chestnut-brown eyebrows!
            Path brow = new Path();
            brow.moveTo(ex - 34 * side, ey - 22);
            brow.quadTo(ex - 4 * side, ey - 46, ex + 36 * side, ey - 28);
            brow.quadTo(ex, ey - 34, ex - 34 * side, ey - 12);
            brow.close();
            p.setColor(darken(hair, 0.72f));
            c.drawPath(brow, p);
        }

        // Wrinkled nose bridge + flared nostrils!
        lp.setColor(0x706A3828);
        lp.setStrokeWidth(3.0f);
        c.drawLine(246, 250, 266, 250, lp);
        c.drawLine(248, 258, 264, 258, lp);
        p.setColor(0x805A2820);
        c.drawOval(new RectF(238, 304, 250, 314), p);
        c.drawOval(new RectF(262, 304, 274, 314), p);

        // HILARIOUS INTENSE BATTLE-CRY "HI-YA!!" OPEN MOUTH SHOWING TEETH!!
        RectF mouthBox = new RectF(214, 336, 298, 396);
        p.setColor(0xFF5A0D18);
        c.drawOval(mouthBox, p);
        // Upper & lower teeth rows
        p.setColor(0xFFFFFDF8);
        c.drawRoundRect(new RectF(226, 340, 286, 358), 6, 6, p);
        c.drawRoundRect(new RectF(230, 376, 282, 391), 6, 6, p);
        // Tongue
        p.setColor(0xFFD6455D);
        c.drawOval(new RectF(236, 362, 276, 382), p);
        // Thick shouting lips outline
        lp.setColor(0xFF9C3A3C);
        lp.setStrokeWidth(7.5f);
        c.drawOval(mouthBox, lp);
        lp.setColor(0xFF3A1214);
        lp.setStrokeWidth(3.2f);
        c.drawOval(mouthBox, lp);

        // Chestnut-brown curly hairline at top
        p.setColor(darken(hair, 0.78f));
        c.drawRect(0, 0, 512, 166, p);
    }

    /** Medieval Knight Visor Face: gleaming cel-shaded brushed steel faceplate, dark visor slit, breathing vents & glowing eyes! */
    private void paintKnightFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);

        // Gleaming brushed silver-steel helmet base
        p.setShader(new LinearGradient(0, 0, 512, 512,
                new int[]{0xFFCBD5E1, 0xFFF8FAFC, 0xFF94A3B8, 0xFF475569},
                new float[]{0f, 0.35f, 0.70f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Royal gold vertical & brow helmet cross-trim!
        p.setShader(new LinearGradient(236, 0, 276, 0, 0xFFB45309, 0xFFFDE047, Shader.TileMode.CLAMP));
        c.drawRect(242, 0, 270, 512, p);
        c.drawRect(88, 206, 424, 224, p);
        p.setShader(null);

        // Dark charcoal horizontal medieval visor eye-slit + vertical center T-slit!
        p.setColor(0xFF0A0D18);
        c.drawRoundRect(new RectF(126, 226, 386, 286), 14, 14, p);
        c.drawRect(245, 276, 267, 368, p);
        lp.setColor(0xFFFACC15);
        lp.setStrokeWidth(5f);
        c.drawRoundRect(new RectF(126, 226, 386, 286), 14, 14, lp);

        // Heroic piercing glowing cyan-gold knight eyes shining out from behind the dark visor!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 56f;
            p.setShader(new RadialGradient(ex, 256, 34, 0xCC00F0FF, 0x0000F0FF, Shader.TileMode.CLAMP));
            c.drawCircle(ex, 256, 34, p);
            p.setShader(null);
            p.setColor(0xFFFFFFFF);
            Path eyeGlow = new Path();
            eyeGlow.moveTo(ex - 26 * side, 256);
            eyeGlow.quadTo(ex, 240, ex + 26 * side, 248);
            eyeGlow.quadTo(ex, 268, ex - 26 * side, 256);
            eyeGlow.close();
            c.drawPath(eyeGlow, p);
        }

        // Medieval steel breathing vents & rivets on lower cheek guards
        p.setColor(0xFF1E293B);
        for (int side = -1; side <= 1; side += 2) {
            for (int r = 0; r < 3; r++) {
                float vy = 324 + r * 24;
                c.drawRoundRect(new RectF(256 + side * 50 - 16, vy, 256 + side * 50 + 16, vy + 9), 4, 4, p);
                c.drawCircle(256 + side * 116, vy + 4, 6f, p);
            }
        }
    }

    /** Future SciFi Girl Face (Quorra-inspired): cool porcelain skin, dramatic smoky winged eyeliner, piercing ice-cyan eyes & micro-bangs! */
    private void paintSciFiGirlFace(Canvas c, int skin, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        int porcelain = blend(skin, 0xFFF2E2DA, 0.60f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(porcelain, 0.06f), darken(porcelain, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        for (int side = -1; side <= 1; side += 2) {
            float bx = 256 + side * 78;
            p.setShader(new RadialGradient(bx, 300, 48, 0x3C9E5E76, 0x009E5E76, Shader.TileMode.CLAMP));
            c.drawCircle(bx, 300, 48, p);
        }
        p.setShader(null);

        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 52f;
            float ey = 252f;

            p.setShader(new RadialGradient(ex + side * 6, ey - 2, 46, 0x95101824, 0x00101824, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(ex - 48, ey - 36, ex + 48, ey + 28), p);
            p.setShader(null);

            Path eye = new Path();
            float inX = ex - 32 * side, outX = ex + 36 * side;
            eye.moveTo(inX, ey + 5);
            eye.cubicTo(ex - 14 * side, ey - 26, ex + 18 * side, ey - 26, outX, ey - 8);
            eye.cubicTo(ex + 18 * side, ey + 20, ex - 14 * side, ey + 20, inX, ey + 5);
            eye.close();
            p.setColor(0xFFF6FBFF);
            c.drawPath(eye, p);

            c.save();
            c.clipPath(eye);
            float ix = ex - side * 3f, iy = ey - 1f, ir = 21f;
            p.setColor(0xFF0A1420);
            c.drawCircle(ix, iy, ir + 2.2f, p);
            p.setShader(new LinearGradient(ix, iy - ir, ix, iy + ir,
                    new int[]{0xFF0F3A4E, 0xFF22B8CF, 0xFFB2F5EA}, new float[]{0.15f, 0.55f, 0.95f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, ir, p);
            p.setShader(null);
            p.setColor(0xFF080E16);
            c.drawCircle(ix, iy, 9.2f, p);
            p.setColor(0xFFFFFFFF);
            c.drawOval(new RectF(ix - 11, iy - 12, ix - 2, iy - 4), p);
            c.drawCircle(ix + 7, iy + 6, 3.0f, p);
            c.restore();

            lp.setColor(0xFF0A0C14);
            lp.setStrokeWidth(7.2f);
            Path liner = new Path();
            liner.moveTo(inX, ey + 5);
            liner.cubicTo(ex - 14 * side, ey - 27, ex + 18 * side, ey - 27, outX + 12 * side, ey - 16);
            c.drawPath(liner, lp);
            lp.setStrokeWidth(4.0f);
            Path under = new Path();
            under.moveTo(inX + side * 6, ey + 8);
            under.quadTo(ex, ey + 22, outX + 4 * side, ey - 6);
            c.drawPath(under, lp);

            Path brow = new Path();
            brow.moveTo(ex - 30 * side, ey - 32);
            brow.quadTo(ex + 4 * side, ey - 48, ex + 40 * side, ey - 38);
            brow.quadTo(ex + 4 * side, ey - 38, ex - 30 * side, ey - 24);
            brow.close();
            p.setColor(0xFF14121C);
            c.drawPath(brow, p);
        }

        p.setShader(new RadialGradient(256, 306, 10, 0x58FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(256, 306, 10, p);
        p.setShader(null);
        p.setColor(0x55582C30);
        c.drawOval(new RectF(247, 314, 252, 318), p);
        c.drawOval(new RectF(260, 314, 265, 318), p);

        Path uLip = new Path();
        uLip.moveTo(214, 356); uLip.cubicTo(234, 344, 248, 343, 256, 350);
        uLip.cubicTo(264, 343, 278, 344, 298, 356); uLip.quadTo(256, 365, 214, 356); uLip.close();
        p.setColor(0xFFAD4E60);
        c.drawPath(uLip, p);
        Path lLip = new Path();
        lLip.moveTo(220, 358); lLip.quadTo(256, 366, 292, 358);
        lLip.cubicTo(278, 386, 234, 386, 220, 358); lLip.close();
        p.setColor(0xFFC9687A);
        c.drawPath(lLip, p);
        p.setColor(0x88FFFFFF);
        c.drawOval(new RectF(242, 368, 270, 375), p);

        Path bangs = new Path();
        bangs.moveTo(0, 0); bangs.lineTo(512, 0); bangs.lineTo(512, 230);
        bangs.lineTo(395, 212);
        int[] xs = {372, 344, 318, 288, 256, 224, 194, 168, 140, 118};
        int[] ys = {184, 198, 182, 196, 180, 197, 183, 196, 184, 212};
        for (int i = 0; i < xs.length; i++) bangs.lineTo(xs[i], ys[i]);
        bangs.lineTo(0, 230);
        bangs.close();
        p.setShader(new LinearGradient(0, 0, 0, 210, 0xFF0A0A12, 0xFF1A1E2E, Shader.TileMode.CLAMP));
        c.drawPath(bangs, p);
        p.setShader(null);
    }

    /** Sheet Ghost Face: Crisp draped white cotton bedsheet with vertical drapery folds & black oval sunglasses! */
    private void paintSheetGhostFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 512, 512, 0xFFFCFBF8, 0xFFE2E6EE, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Soft vertical bedsheet cloth folds draping downward from the nose/brow!
        Paint fold = new Paint(Paint.ANTI_ALIAS_FLAG);
        fold.setStyle(Paint.Style.STROKE);
        for (int i = -4; i <= 4; i++) {
            float x = 256 + i * 48f;
            fold.setColor(0x30808CA4);
            fold.setStrokeWidth(16f);
            c.drawLine(x, 120, x + i * 12f, 512, fold);
            fold.setColor(0x50FFFFFF);
            fold.setStrokeWidth(7f);
            c.drawLine(x + 9f, 120, x + i * 12f + 9f, 512, fold);
        }
        // Subtle shadow behind the 3D matte-black oval retro sunglasses!
        p.setColor(0x45121824);
        c.drawOval(new RectF(158, 224, 246, 286), p);
        c.drawOval(new RectF(266, 224, 354, 286), p);
    }

    /** Ancient Mummy Face: Crisscrossed aged parchment linen bandages with dark tomb crevice & glowing golden-emerald eyes! */
    private void paintMummyFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Dark shadowy tomb void peeking between unwrapped eye slit!
        p.setColor(0xFF14110E);
        c.drawRect(0, 0, 512, 512, p);

        // Layered diagonal parchment-ivory linen bandage strips across upper & lower head!
        paintBandageStrips(c, 0, 0, 512, 224, 34);
        paintBandageStrips(c, 0, 286, 512, 512, 34);
        // Side wrap bands framing the glowing eye slot
        paintBandageStrips(c, 0, 210, 148, 300, 28);
        paintBandageStrips(c, 364, 210, 512, 300, 28);

        // Eerie glowing golden-emerald ancient Pharaoh eyes peering out from the dark wrap gap!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 50f;
            float ey = 254f;
            p.setShader(new RadialGradient(ex, ey, 38, 0xDD4ADE80, 0x004ADE80, Shader.TileMode.CLAMP));
            c.drawCircle(ex, ey, 38, p);
            p.setShader(null);
            p.setColor(0xFFFEF08A);
            Path eye = new Path();
            eye.moveTo(ex - 26 * side, ey + 4);
            eye.quadTo(ex, ey - 16, ex + 28 * side, ey - 4);
            eye.quadTo(ex, ey + 14, ex - 26 * side, ey + 4);
            eye.close();
            c.drawPath(eye, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex, ey - 1f, 6.5f, p);
        }
    }

    /** Feral Reworked Werewolf Face: Lush shaggy charcoal-midnight & ash-silver fur strokes, blazing glowing amber eyes, snarling snout & white fangs! */
    private void paintWerewolfFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        // 1. Rich layered charcoal-slate & midnight wolf fur gradient + shaggy fur strokes
        p.setShader(new LinearGradient(0, 0, 0, 512, 0xFF3E4454, 0xFF151822, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        lp.setStrokeWidth(4.5f);
        for (int y = 16; y < 500; y += 18) {
            for (int x = 14; x < 500; x += 22) {
                lp.setColor(((x + y) % 3 == 0) ? 0x2E7A849A : 0x360C0E16);
                c.drawLine(x, y, x + ((x < 256) ? -7 : 7), y + 14, lp);
            }
        }

        // 2. Shaggy ash-silver cheek ruffs & pale-grey wolf lower muzzle blaze
        p.setShader(new LinearGradient(256, 260, 256, 512, 0xFF8C94A6, 0xFF4A5060, Shader.TileMode.CLAMP));
        Path blaze = new Path();
        blaze.moveTo(26, 276);
        blaze.quadTo(154, 248, 256, 294);
        blaze.quadTo(358, 248, 486, 276);
        blaze.lineTo(486, 512); blaze.lineTo(26, 512); blaze.close();
        c.drawPath(blaze, p);
        p.setShader(null);

        // 3. Blazing Glowing Golden-Amber Lycan Eyes with fierce slit pupils & heavy furrowed wolf brows!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 50f, ey = 218f;
            p.setShader(new RadialGradient(ex, ey, 44, 0xB8F59E0B, 0x00F59E0B, Shader.TileMode.CLAMP));
            c.drawCircle(ex, ey, 44, p);
            p.setShader(null);
            Path eye = new Path();
            eye.moveTo(ex - 30 * side, ey + 10);
            eye.quadTo(ex - 2 * side, ey - 26, ex + 34 * side, ey - 14);
            eye.quadTo(ex + 2 * side, ey + 22, ex - 30 * side, ey + 10);
            eye.close();
            p.setColor(0xFF100B08);
            c.drawPath(eye, p);
            c.save(); c.clipPath(eye);
            p.setShader(new RadialGradient(ex, ey, 26, 0xFFFFF066, 0xFFEA580C, Shader.TileMode.CLAMP));
            c.drawCircle(ex, ey, 26, p);
            p.setShader(null);
            // Razor vertical wolf-slit pupil + intense specular gleam
            p.setColor(0xFF140808);
            c.drawOval(new RectF(ex - 5.5f, ey - 14f, ex + 5.5f, ey + 14f), p);
            p.setColor(0xEEFFFFFF);
            c.drawCircle(ex - 7f, ey - 6f, 4.5f, p);
            c.restore();
            lp.setColor(0xFF0A0B10); lp.setStrokeWidth(8.5f);
            c.drawLine(ex - 36 * side, ey - 10, ex + 38 * side, ey - 36, lp);
        }

        // 4. Wet Obsidian Wolf Nose backing + Fierce Snarling Crimson Mouth & Razor White Fangs!
        p.setShader(new RadialGradient(256, 286, 36, 0xFF282C36, 0xFF08090C, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(220, 266, 292, 310), p);
        p.setShader(null);
        p.setColor(0x55FFFFFF);
        c.drawOval(new RectF(236, 272, 268, 282), p);

        Path snarl = new Path();
        snarl.moveTo(176, 348); snarl.quadTo(256, 322, 336, 348);
        snarl.quadTo(256, 408, 176, 348); snarl.close();
        p.setColor(0xFF6B0F1A);
        c.drawPath(snarl, p);
        lp.setColor(0xFF140A0E); lp.setStrokeWidth(5.5f);
        c.drawPath(snarl, lp);
        // Sharp upper & lower ivory fangs + snarling teeth!
        p.setColor(0xFFFFFDF8);
        for (int side = -1; side <= 1; side += 2) {
            Path fangU = new Path();
            fangU.moveTo(256 + side * 48, 340); fangU.lineTo(256 + side * 38, 380); fangU.lineTo(256 + side * 26, 340); fangU.close();
            c.drawPath(fangU, p);
            Path fangL = new Path();
            fangL.moveTo(256 + side * 30, 386); fangL.lineTo(256 + side * 22, 360); fangL.lineTo(256 + side * 14, 386); fangL.close();
            c.drawPath(fangL, p);
        }
    }

    /** Stylized Cartoon Disco Duck Face: Plush golden-yellow plumage, bright expressive cartoon duck eyes & cheeky arched brows (real 2-part orange bill is sculpted in 3D!). */
    private void paintDuckFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int goldTop = lighten(skin, 0.14f);
        int goldBot = darken(skin, 0.86f);
        p.setShader(new LinearGradient(0, 0, 0, 512, goldTop, goldBot, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        // Warm soft creamy-yellow cheek feathers
        p.setShader(new RadialGradient(256, 286, 200, 0x66FFFBE0, 0x00FFFBE0, Shader.TileMode.CLAMP));
        c.drawRect(0, 120, 512, 512, p);
        p.setShader(null);
        // Subtle fluffy feather strokes
        lp.setStrokeWidth(3.5f);
        for (int y = 24; y < 480; y += 26) {
            for (int x = 22; x < 490; x += 30) {
                lp.setColor(((x + y) % 2 == 0) ? 0x24FFFFFF : 0x1CC27808);
                c.drawArc(new RectF(x, y, x + 20, y + 14), 20f, 140f, false, lp);
            }
        }

        // Big expressive friendly cartoon duck eyes sitting cleanly above his sculpted orange bill!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 42f, ey = 216f;
            Path eye = new Path();
            eye.addOval(new RectF(ex - 30f, ey - 42f, ex + 30f, ey + 32f), Path.Direction.CW);
            p.setShader(new LinearGradient(0, ey - 42f, 0, ey + 32f, 0xFFEDF6FF, 0xFFFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(eye, p);
            p.setShader(null);
            c.save(); c.clipPath(eye);
            float ix = ex - side * 4f, iy = ey + 2f;
            p.setShader(new RadialGradient(ix, iy, 22f,
                    new int[]{0xFF38BDF8, 0xFF0284C7, 0xFF0C4A6E}, new float[]{0.3f, 0.72f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, 21f, p);
            p.setShader(null);
            p.setColor(0xFF0A101C);
            c.drawCircle(ix, iy, 11.5f, p);
            p.setColor(0xFFFFFFFF);
            c.drawOval(new RectF(ix - 11f, iy - 13f, ix - 1f, iy - 4f), p);
            c.drawCircle(ix + 6f, iy + 8f, 3.6f, p);
            c.restore();
            lp.setColor(0xFF4A2508); lp.setStrokeWidth(4.8f);
            c.drawPath(eye, lp);
            // Cheerful expressive arched golden-amber duck brows!
            lp.setColor(0xFFD97706); lp.setStrokeWidth(9.5f);
            c.drawArc(new RectF(ex - 26f, ey - 60f, ex + 26f, ey - 32f), 200f, 140f, false, lp);
        }
        // Soft warm golden-orange bill seam blend (NO muddy dark stain!)
        p.setShader(new RadialGradient(256, 306, 68, 0x55EA7808, 0x00EA7808, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(182, 268, 330, 348), p);
        p.setShader(null);
    }

    /** Adorable Stylized Pop Bunny Face: Lush sakura-cream plush fur, snowy-white bunny cheeks, huge sparkling eyes, pink nose & cute twin buck teeth! */
    private void paintBunnyFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        // Soft plush sakura-pink & warm cream rabbit fur gradient
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(skin, 0.14f), darken(skin, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Plush snowy-white lower bunny cheeks & fluffy muzzle mask!
        p.setColor(0xFFFFF8FA);
        Path muzzle = new Path();
        muzzle.moveTo(36, 274);
        muzzle.cubicTo(132, 246, 210, 260, 256, 272);
        muzzle.cubicTo(302, 260, 380, 246, 476, 274);
        muzzle.lineTo(476, 512); muzzle.lineTo(36, 512); muzzle.close();
        c.drawPath(muzzle, p);

        // Soft rosy cheek puffs
        for (int side = -1; side <= 1; side += 2) {
            p.setShader(new RadialGradient(256 + side * 88, 294, 48, 0x70FF7AA8, 0x00FF7AA8, Shader.TileMode.CLAMP));
            c.drawCircle(256 + side * 88, 294, 48, p);
        }
        p.setShader(null);

        // Huge adorable animated-film bunny eyes with sparkly magenta-violet irises & star catchlights!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 52f, ey = 212f;
            Path eye = new Path();
            eye.addOval(new RectF(ex - 34f, ey - 38f, ex + 34f, ey + 30f), Path.Direction.CW);
            p.setShader(new LinearGradient(0, ey - 38f, 0, ey + 30f, 0xFFF3E8FF, 0xFFFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(eye, p);
            p.setShader(null);
            c.save(); c.clipPath(eye);
            float ix = ex - side * 4f, iy = ey + 1f;
            p.setShader(new LinearGradient(ix, iy - 24, ix, iy + 24,
                    new int[]{0xFF6B21A8, 0xFFD946EF, 0xFFFBCFE8}, new float[]{0.15f, 0.58f, 0.96f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, 23f, p);
            p.setShader(null);
            p.setColor(0xFF1A0924);
            c.drawCircle(ix, iy, 12.5f, p);
            drawMiniStar(c, ix - 7f, iy - 8f, 11f, 0xFFFFFFFF);
            p.setColor(0xE8FFFFFF);
            c.drawCircle(ix + 8f, iy + 7f, 4.2f, p);
            c.restore();
            lp.setColor(0xFF2E1038); lp.setStrokeWidth(5.5f);
            c.drawPath(eye, lp);
            // Cute curved lashes + soft expressive bunny brow
            lp.setStrokeWidth(3.5f);
            c.drawLine(ex + 30 * side, ey - 10, ex + 42 * side, ey - 20, lp);
            lp.setColor(0xFFB84C7C); lp.setStrokeWidth(7.5f);
            c.drawArc(new RectF(ex - 26, ey - 58, ex + 26, ey - 32), 200f, 140f, false, lp);
        }

        // Cute Glossy Pink Triangle Bunny Nose + ":3" Rabbit Smile + Adorable Twin White Buck Teeth + Whiskers!
        Path nose = new Path();
        nose.moveTo(234, 276); nose.lineTo(278, 276); nose.quadTo(256, 306, 234, 276); nose.close();
        p.setColor(0xFFFF5C93);
        c.drawPath(nose, p);
        p.setColor(0x99FFFFFF);
        c.drawOval(new RectF(244, 279, 260, 286), p);

        // Twin cute white bunny buck teeth!
        p.setColor(0xFFFFFFFF);
        c.drawRoundRect(new RectF(240, 326, 255, 356), 5f, 5f, p);
        c.drawRoundRect(new RectF(257, 326, 272, 356), 5f, 5f, p);
        lp.setColor(0xFF4A2038); lp.setStrokeWidth(3.6f);
        c.drawRoundRect(new RectF(240, 326, 255, 356), 5f, 5f, lp);
        c.drawRoundRect(new RectF(257, 326, 272, 356), 5f, 5f, lp);

        lp.setColor(0xFF2E1038); lp.setStrokeWidth(5.2f);
        c.drawLine(256, 300, 256, 326, lp);
        Path wMouth = new Path();
        wMouth.moveTo(208, 326);
        wMouth.quadTo(232, 348, 256, 324);
        wMouth.quadTo(280, 348, 304, 326);
        c.drawPath(wMouth, lp);
        // Delicate bunny whiskers
        lp.setColor(0x883E1C36); lp.setStrokeWidth(3.0f);
        for (int side = -1; side <= 1; side += 2) {
            c.drawLine(256 + side * 74, 308, 256 + side * 136, 298, lp);
            c.drawLine(256 + side * 74, 324, 256 + side * 138, 328, lp);
        }
    }

    /** Sleek Stylized Cartoon DJ Fox Face: Vibrant sunset-orange fur, crisp white cheek-tuft blaze, sly confident amber eyes & dark fox snout! */
    private void paintFoxFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        // 1. Vibrant fox upper fur honoring skin color (default skinIdx=5 stays exact sunset-orange; variants allow Arctic/Silver/Mint/Lavender foxes!)
        int foxTop = (skin == 0xFFE26D28) ? 0xFFF27D2C : lighten(skin, 0.14f);
        int foxBot = (skin == 0xFFE26D28) ? 0xFFC24610 : darken(skin, 0.80f);
        p.setShader(new LinearGradient(0, 0, 0, 512, foxTop, foxBot, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        lp.setStrokeWidth(3.6f);
        for (int y = 20; y < 290; y += 22) {
            for (int x = 18; x < 495; x += 26) {
                lp.setColor(((x + y) % 2 == 0) ? 0x26FFD8A8 : 0x24681E06);
                c.drawLine(x, y, x + ((x < 256) ? -6 : 6), y + 14, lp);
            }
        }

        // 2. Crisp Iconic Sweeping Snowy-White Fox Cheek Ruff & Lower Muzzle Mask!
        p.setColor(0xFFFFF8EE);
        Path blaze = new Path();
        blaze.moveTo(0, 270);
        blaze.cubicTo(96, 240, 178, 258, 256, 298);
        blaze.cubicTo(334, 258, 416, 240, 512, 270);
        blaze.lineTo(512, 512); blaze.lineTo(0, 512); blaze.close();
        c.drawPath(blaze, p);
        // Warm subtle orange bridge running down top of fox snout
        p.setShader(new LinearGradient(256, 210, 256, 304, 0xFFEA6E20, 0x00EA6E20, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(220, 216, 292, 310), p);
        p.setShader(null);

        // 3. Cool Confident Sly Animated-Film Fox Eyes (white sclera + blazing golden-emerald/amber irises + expressive sleek brows!)
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 52f, ey = 216f;
            Path eye = new Path();
            eye.moveTo(ex - 32 * side, ey + 8);
            eye.cubicTo(ex - 12 * side, ey - 28, ex + 18 * side, ey - 26, ex + 36 * side, ey - 8);
            eye.cubicTo(ex + 16 * side, ey + 24, ex - 16 * side, ey + 24, ex - 32 * side, ey + 8);
            eye.close();
            p.setShader(new LinearGradient(0, ey - 28, 0, ey + 24, 0xFFE6EBF2, 0xFFFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(eye, p);
            p.setShader(null);
            c.save(); c.clipPath(eye);
            float ix = ex - side * 3f, iy = ey + 1f;
            p.setShader(new RadialGradient(ix, iy, 21f,
                    new int[]{0xFFFACC15, 0xFFEA580C, 0xFF5C1E08}, new float[]{0.3f, 0.72f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, 20f, p);
            p.setShader(null);
            p.setColor(0xFF140808);
            c.drawCircle(ix, iy, 10.5f, p);
            p.setColor(0xFFFFFFFF);
            c.drawOval(new RectF(ix - 11f, iy - 12f, ix - 2f, iy - 3f), p);
            c.restore();
            lp.setColor(0xFF1E0D08); lp.setStrokeWidth(5.8f);
            c.drawPath(eye, lp);
            // Sleek confident fox eyebrows
            lp.setColor(0xFF4A1A06); lp.setStrokeWidth(9.5f);
            c.drawLine(ex - 30 * side, ey - 30, ex + 32 * side, ey - 42, lp);
        }

        // 4. Glossy Black Wet Fox Nose + Cool Sly Fox Smirk + Whiskers!
        p.setShader(new RadialGradient(256, 286, 30, 0xFF282C34, 0xFF0A0B0E, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(228, 268, 284, 306), p);
        p.setShader(null);
        p.setColor(0x75FFFFFF);
        c.drawOval(new RectF(240, 273, 264, 282), p);

        lp.setColor(0xFF1E0D08); lp.setStrokeWidth(5.2f);
        c.drawLine(256, 306, 256, 330, lp);
        Path smirk = new Path();
        smirk.moveTo(202, 334);
        smirk.cubicTo(228, 354, 248, 344, 256, 330);
        smirk.cubicTo(268, 348, 294, 350, 318, 320);
        c.drawPath(smirk, lp);
        lp.setColor(0x88341608); lp.setStrokeWidth(3.0f);
        for (int side = -1; side <= 1; side += 2) {
            c.drawLine(256 + side * 78, 314, 256 + side * 140, 304, lp);
            c.drawLine(256 + side * 78, 332, 256 + side * 142, 336, lp);
        }
    }

    /** Swole Guy Face: Shiny bald oiled bronze head, raised confident brows & huge proud champion grin! */
    private void paintSwoleFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int bronze = blend(skin, 0xFF7A4424, 0.55f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(bronze, 0.22f), darken(bronze, 0.72f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        // Glossy bald-head stage-spotlight sheen right on his forehead & crown!
        p.setShader(new RadialGradient(256, 130, 128, 0x78FFE6C8, 0x00FFE6C8, Shader.TileMode.CLAMP));
        c.drawCircle(256, 130, 128, p);
        p.setShader(null);

        // Determined beaming eyes + thick raised champion brows!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 50f, ey = 248f;
            Path eye = new Path();
            eye.addOval(new RectF(ex - 26, ey - 16, ex + 26, ey + 14), Path.Direction.CW);
            p.setColor(0xFFFAF6F0);
            c.drawPath(eye, p);
            c.save(); c.clipPath(eye);
            p.setColor(0xFF28160C); c.drawCircle(ex, ey, 12f, p);
            p.setColor(0xFF0A0604); c.drawCircle(ex, ey, 6f, p);
            p.setColor(0xFFFFFFFF); c.drawCircle(ex - 4f, ey - 4f, 3.8f, p);
            c.restore();
            lp.setColor(0xFF1A0C06); lp.setStrokeWidth(5f);
            c.drawArc(new RectF(ex - 26, ey - 16, ex + 26, ey + 14), 190, 160, false, lp);
            p.setColor(0xFF1A0E08);
            c.drawRoundRect(new RectF(ex - 34, ey - 36, ex + 34, ey - 22), 6, 6, p);
        }

        // Broad sculpted nose + HUGE beaming "YEAH BUDDY!!" championship grin!
        p.setShader(new RadialGradient(256, 302, 22, 0x45FFE0C0, 0x00FFE0C0, Shader.TileMode.CLAMP));
        c.drawCircle(256, 302, 22, p);
        p.setShader(null);
        p.setColor(0x70220E08);
        c.drawOval(new RectF(232, 308, 246, 318), p);
        c.drawOval(new RectF(266, 308, 280, 318), p);

        // Big proud toothy smile + chin goatee shadow
        Path smile = new Path();
        smile.moveTo(192, 348); smile.quadTo(256, 344, 320, 348);
        smile.quadTo(256, 404, 192, 348); smile.close();
        p.setColor(0xFF421418);
        c.drawPath(smile, p);
        p.setColor(0xFFFFFDF8);
        c.drawRoundRect(new RectF(208, 350, 304, 372), 8, 8, p);
        lp.setColor(0xFF2B120C); lp.setStrokeWidth(5.5f);
        c.drawPath(smile, lp);
    }

    /** Duder Face: Realistic weathered surfer face, scruffy cheek stubble & full shaggy salt-and-pepper goatee & mustache! */
    private void paintDudeFace(Canvas c, int skin, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int warm = blend(skin, 0xFFEBC09C, 0.55f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(warm, 0.08f), darken(warm, 0.86f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Warm tanned cheek contour & light scruffy jawline stubble
        p.setShader(new RadialGradient(256, 378, 152, 0x555E4432, 0x005E4432, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(104, 286, 408, 492), p);
        p.setShader(null);

        // Relaxed cool eyes & expressive surfer brows (visible slightly above his Wayfarer shades)
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 50f, ey = 250f;
            p.setColor(0xFFFAF6F0);
            c.drawOval(new RectF(ex - 24, ey - 11, ex + 24, ey + 11), p);
            p.setColor(0xFF3E4A5C); c.drawCircle(ex, ey, 8.5f, p);
            p.setColor(0xFF12161E); c.drawCircle(ex, ey, 4.8f, p);
            p.setColor(darken(hair, 0.72f));
            c.drawRoundRect(new RectF(ex - 34, ey - 36, ex + 34, ey - 22), 6, 6, p);
        }

        // Sculpted nose bridge & tip
        p.setShader(new RadialGradient(256, 304, 15, 0x52FFF0E0, 0x00FFF0E0, Shader.TileMode.CLAMP));
        c.drawCircle(256, 304, 15, p);
        p.setShader(null);
        p.setColor(0x66582C22);
        c.drawOval(new RectF(242, 311, 250, 317), p);
        c.drawOval(new RectF(262, 311, 270, 317), p);

        // Iconic full shaggy Jeff Bridges salt-and-pepper goatee & bushy mustache!
        int beardDark = blend(darken(hair, 0.58f), 0xFF4F3E30, 0.50f);
        int beardSalt = 0xFF9C9184;
        // Full chin beard & soul patch
        p.setShader(new LinearGradient(0, 355, 0, 474, beardDark, darken(beardDark, 0.74f), Shader.TileMode.CLAMP));
        Path chinBeard = new Path();
        chinBeard.moveTo(192, 344);
        chinBeard.cubicTo(182, 412, 208, 468, 256, 474);
        chinBeard.cubicTo(304, 468, 330, 412, 320, 344);
        chinBeard.quadTo(256, 376, 192, 344);
        chinBeard.close();
        c.drawPath(chinBeard, p);
        p.setShader(null);
        // Subtle salt-and-pepper beard highlight strands!
        lp.setColor(beardSalt); lp.setStrokeWidth(3.2f);
        for (int k = -3; k <= 3; k++) {
            float sx = 256 + k * 15f;
            c.drawLine(sx, 386, sx + k * 2f, 444 - Math.abs(k) * 8f, lp);
        }
        // Bushy curved mustache draping cleanly around mouth corners
        p.setColor(beardDark);
        Path stache = new Path();
        stache.moveTo(256, 326);
        stache.cubicTo(222, 322, 194, 336, 188, 362);
        stache.quadTo(212, 356, 256, 346);
        stache.quadTo(300, 356, 324, 362);
        stache.cubicTo(318, 336, 290, 322, 256, 326);
        stache.close();
        c.drawPath(stache, p);

        // Relaxed chill lip & half-smirk peeking between mustache & chin beard!
        p.setColor(0xFFC2726A);
        c.drawOval(new RectF(224, 354, 288, 372), p);
        lp.setColor(0xCC3A1A16); lp.setStrokeWidth(3.6f);
        Path smirk = new Path();
        smirk.moveTo(220, 360); smirk.quadTo(256, 369, 294, 357);
        c.drawPath(smirk, lp);

        // Shaggy hair roots at upper scalp
        p.setShader(new LinearGradient(0, 0, 0, 175, darken(hair, 0.55f), hair, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 168, p);
        p.setShader(null);
    }

    /** Dan Face: Cocky squinted sideways stare, furrowed brows & thick brown circle goatee! */
    private void paintDanFace(Canvas c, int skin, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int warm = blend(skin, 0xFFF5C8A6, 0.55f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(warm, 0.08f), darken(warm, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Warm sun-kissed cheeks
        for (int side = -1; side <= 1; side += 2) {
            p.setShader(new RadialGradient(256 + side * 72, 296, 48, 0x3CE07264, 0x00E07264, Shader.TileMode.CLAMP));
            c.drawCircle(256 + side * 72, 296, 48, p);
        }
        p.setShader(null);

        // Cocky narrowed squinted eyes looking slyly forward + low furrowed brown brows
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 52f, ey = 252f;
            Path eye = new Path();
            eye.moveTo(ex - 28 * side, ey + 2);
            eye.quadTo(ex, ey - 13, ex + 30 * side, ey - 2);
            eye.quadTo(ex, ey + 11, ex - 28 * side, ey + 2);
            eye.close();
            p.setColor(0xFFFAF8F5);
            c.drawPath(eye, p);
            c.save(); c.clipPath(eye);
            p.setColor(0xFF4A5D52); c.drawCircle(ex - 3f, ey, 11f, p);
            p.setColor(0xFF101412); c.drawCircle(ex - 3f, ey, 5.5f, p);
            p.setColor(0xFFFFFFFF); c.drawCircle(ex - 6f, ey - 3.5f, 3.0f, p);
            c.restore();
            lp.setColor(0xFF281610); lp.setStrokeWidth(4.5f);
            c.drawPath(eye, lp);
            // Low confident furrowed brow
            p.setColor(darken(hair, 0.70f));
            Path brow = new Path();
            brow.moveTo(ex - 34 * side, ey - 16);
            brow.lineTo(ex + 36 * side, ey - 26);
            brow.lineTo(ex + 34 * side, ey - 14);
            brow.lineTo(ex - 34 * side, ey - 5);
            brow.close();
            c.drawPath(brow, p);
        }

        // Broad nose + iconic thick neat brown CIRCLE GOATEE framing a smug half-smirk!
        p.setColor(0x66582C22);
        c.drawOval(new RectF(238, 304, 249, 312), p);
        c.drawOval(new RectF(263, 304, 274, 312), p);

        int gCol = blend(darken(hair, 0.65f), 0xFF4A2B18, 0.50f);
        lp.setColor(gCol); lp.setStrokeWidth(22f);
        c.drawOval(new RectF(204, 326, 308, 418), lp);
        // Smug confident crooked half-smile inside the circle goatee!
        lp.setColor(0xCC5E2424); lp.setStrokeWidth(4.8f);
        Path smirk = new Path();
        smirk.moveTo(226, 366); smirk.quadTo(258, 374, 290, 354);
        c.drawPath(smirk, lp);

        // Curly dark brown hairline
        p.setColor(darken(hair, 0.72f));
        c.drawRect(0, 0, 512, 166, p);
    }

    /** Wise Wizard Face: Weathered noble brow, piercing glowing blue-grey eyes, bushy silver brows & flowing silver beard! */
    private void paintWizardFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int warm = blend(skin, 0xFFDFB89E, 0.55f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(warm, 0.06f), darken(warm, 0.84f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Deep noble brow shadow under wide wizard hat + intense wise glowing eyes!
        p.setShader(new LinearGradient(0, 170, 0, 265, 0x70241C18, 0x00241C18, Shader.TileMode.CLAMP));
        c.drawRect(0, 170, 512, 265, p);
        p.setShader(null);

        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 48f, ey = 252f;
            p.setColor(0xFFF6FAFF);
            c.drawOval(new RectF(ex - 25, ey - 14, ex + 25, ey + 13), p);
            p.setColor(0xFF38BDF8);
            c.drawCircle(ex, ey, 11f, p);
            p.setColor(0xFF0C1826);
            c.drawCircle(ex, ey, 5.2f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex - 3.5f, ey - 3.5f, 3.4f, p);
            lp.setColor(0xFF2E221C); lp.setStrokeWidth(4f);
            c.drawArc(new RectF(ex - 25, ey - 14, ex + 25, ey + 13), 192, 156, false, lp);
            // Long stern bushy silver-white wizard eyebrows!
            p.setColor(0xFFECE9E0);
            Path brow = new Path();
            brow.moveTo(ex - 34 * side, ey - 16);
            brow.quadTo(ex, ey - 38, ex + 42 * side, ey - 28);
            brow.quadTo(ex, ey - 20, ex - 34 * side, ey - 8);
            brow.close();
            c.drawPath(brow, p);
        }

        // Flowing silver-white wizard beard & mustache covering lower jaw (blends into sculpted 3D beard!)
        p.setShader(new LinearGradient(0, 315, 0, 512, 0xFFF4F1E8, 0xFFCFC8B8, Shader.TileMode.CLAMP));
        Path beard = new Path();
        beard.moveTo(0, 290); beard.quadTo(120, 304, 188, 326);
        beard.quadTo(256, 308, 324, 326); beard.quadTo(392, 304, 512, 290);
        beard.lineTo(512, 512); beard.lineTo(0, 512); beard.close();
        c.drawPath(beard, p);
        p.setShader(null);
        // Mustache strands
        lp.setColor(0x888E8678); lp.setStrokeWidth(3.0f);
        for (int s = -4; s <= 4; s++) c.drawLine(256 + s * 22, 326, 256 + s * 28, 492, lp);
        // Silver-white wizard hair beneath pointed hat
        p.setColor(0xFFEAE6DC);
        c.drawRect(0, 0, 512, 168, p);
    }

    /** Sasquatch Face: Natural primal gorilla/ape face — heavy furrowed brow, deep shadowed eyes, broad leathery ape nose & stern muzzle blending organically into shaggy fur! */
    private void paintSasquatchFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        // 1. Thick shaggy dark-brown/ash Bigfoot fur covering entire scalp, temples, jaw & beard!
        paintShaggyFur(c, 0, 0, 512, 512);

        // 2. Soft feathered weathered primate face skin (brow, eyes, broad cheekbones & gorilla muzzle — ZERO hard oval sticker!)
        p.setShader(new RadialGradient(256, 290, 128, 0xFF7B6550, 0x00403125, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(132, 178, 380, 412), p);
        p.setShader(null);
        // Stronger weathered bronze-taupe highlight across protruding muzzle, nose bridge & cheekbones
        p.setShader(new RadialGradient(256, 314, 84, 0xCC917962, 0x007A644E, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(168, 250, 344, 392), p);
        p.setShader(null);

        // 3. Heavy sculpted overhanging gorilla brow ridge & deep shadow trough beneath it!
        p.setShader(new LinearGradient(0, 196, 0, 262, 0xDD2E2219, 0x002E2219, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(156, 196, 356, 266), 24, 24, p);
        p.setShader(null);
        // Subtle sunlit weathered brow-shelf ridge highlight right above eye sockets
        p.setColor(0x58B29A82);
        c.drawRoundRect(new RectF(176, 198, 336, 220), 12, 12, p);
        // Furrowed vertical glabella crease between heavy brows
        lp.setColor(0xBB1C130E); lp.setStrokeWidth(5f);
        c.drawLine(256, 198, 256, 244, lp);

        // 4. Deep-set dark intense ape eyes (dark recessed sockets + dark amber-brown eyes, NOT wide cartoon sclera!)
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 40f, ey = 246f;
            p.setShader(new RadialGradient(ex, ey, 34, 0xEE18100B, 0x0018100B, Shader.TileMode.CLAMP));
            c.drawCircle(ex, ey, 34, p);
            p.setShader(null);
            // Narrow almond shadowed primate eye
            p.setColor(0xFF4B3A2C);
            c.drawOval(new RectF(ex - 15, ey - 8, ex + 15, ey + 7), p);
            p.setColor(0xFF140C08);
            c.drawCircle(ex, ey, 7.2f, p);
            p.setColor(0xCCFFEED8);
            c.drawCircle(ex - 2.2f, ey - 2.2f, 2.0f, p);
        }

        // 5. Broad flat gorilla nose with flared wide nostrils & leathery bridge
        p.setColor(0xFF564436);
        c.drawOval(new RectF(214, 274, 298, 314), p);
        p.setColor(0x55A88F78);
        c.drawOval(new RectF(230, 276, 282, 296), p);
        p.setColor(0xFF1B120C);
        c.drawOval(new RectF(222, 290, 248, 310), p);
        c.drawOval(new RectF(264, 290, 290, 310), p);

        // 6. Wide stern primal gorilla mouth & nasolabial creases framed by shaggy cheek/chin fur!
        lp.setColor(0x8832241A); lp.setStrokeWidth(4.5f);
        c.drawArc(new RectF(178, 290, 240, 378), 115, 75, false, lp);
        c.drawArc(new RectF(272, 290, 334, 378), -10, 75, false, lp);
        lp.setColor(0xEE1A110C); lp.setStrokeWidth(6.5f);
        Path mouth = new Path();
        mouth.moveTo(202, 354); mouth.quadTo(256, 338, 310, 354);
        c.drawPath(mouth, lp);
        // Subtle lower lip shadow + natural feathery dark beard fur tufts along jaw/cheeks!
        lp.setColor(0xAA261B14); lp.setStrokeWidth(4.5f);
        for (int s = -6; s <= 6; s++) {
            float bx = 256 + s * 16f;
            float by = 374 + Math.abs(s) * 3f;
            c.drawLine(bx, by, bx + s * 2f, by + 34f, lp);
        }
        // Feathered fur strands framing temples & forehead hairline (no hard edge!)
        for (int s = -7; s <= 7; s++) {
            float fx = 256 + s * 16f;
            float fy = 172 + Math.abs(s) * 4f;
            c.drawLine(fx, fy - 18f, fx + s * 1.5f, fy + 16f, lp);
        }
    }

    /** Ninja Face: Stealth matte-black shinobi face mask with fierce focused narrowed warrior eyes peering through the slit! */
    private void paintNinjaFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        // Matte stealth-black ninja hood & mask fabric
        p.setShader(new LinearGradient(0, 0, 512, 512, 0xFF1E222E, 0xFF0A0C12, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Exposed skin eye-slit opening across the upper face!
        RectF slit = new RectF(146, 202, 366, 286);
        p.setShader(new LinearGradient(146, 202, 146, 286, lighten(skin, 0.04f), darken(skin, 0.86f), Shader.TileMode.CLAMP));
        c.drawRoundRect(slit, 26, 26, p);
        p.setShader(null);
        lp.setColor(0xFF06080E); lp.setStrokeWidth(6f);
        c.drawRoundRect(slit, 26, 26, lp);

        // Fierce focused ninja eyes & intensely furrowed warrior brows!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 48f, ey = 250f;
            Path eye = new Path();
            eye.moveTo(ex - 26 * side, ey + 4);
            eye.quadTo(ex, ey - 14, ex + 28 * side, ey - 4);
            eye.quadTo(ex, ey + 12, ex - 26 * side, ey + 4);
            eye.close();
            p.setColor(0xFFFDFBF8); c.drawPath(eye, p);
            c.save(); c.clipPath(eye);
            p.setColor(0xFF2E2218); c.drawCircle(ex, ey, 11f, p);
            p.setColor(0xFF08080C); c.drawCircle(ex, ey, 5.5f, p);
            p.setColor(0xFFFFFFFF); c.drawCircle(ex - 3.5f, ey - 3.5f, 3.2f, p);
            c.restore();
            lp.setColor(0xFF140E0C); lp.setStrokeWidth(4.5f);
            c.drawPath(eye, lp);
            // Fierce angled ninja brow
            p.setColor(0xFF181414);
            Path brow = new Path();
            brow.moveTo(ex - 30 * side, ey - 12);
            brow.lineTo(ex + 32 * side, ey - 28);
            brow.lineTo(ex + 30 * side, ey - 16);
            brow.lineTo(ex - 30 * side, ey - 2);
            brow.close();
            c.drawPath(brow, p);
        }
        // Subtle cloth folds across black ninja face mask below eyes
        lp.setColor(0x454A5568); lp.setStrokeWidth(4f);
        c.drawLine(160, 326, 352, 314, lp);
        c.drawLine(170, 366, 342, 358, lp);
    }

    /** Alien Face: Mottled sage-olive extraterrestrial skin, HUGE glossy tilted almond obsidian eyes, subtle slit nostrils & narrow serious mouth! */
    private void paintAlienFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        // 1. Mottled grey-green sage martian skin base with subtle cellular shading!
        paintAlienSkin(c, 0, 0, 512, 512);
        // Sculpted brow & hollow cheekbone shading
        p.setShader(new RadialGradient(256, 150, 185, 0x44B5C9A8, 0x00B5C9A8, Shader.TileMode.CLAMP));
        c.drawCircle(256, 150, 185, p);
        p.setShader(null);
        for (int side = -1; side <= 1; side += 2) {
            p.setShader(new RadialGradient(256 + side * 86, 326, 60, 0x50263324, 0x00263324, Shader.TileMode.CLAMP));
            c.drawCircle(256 + side * 86, 326, 60, p);
        }
        p.setShader(null);

        // 2. ICONIC HUGE GLOSSY TILTED ALMOND JET-BLACK ALIEN EYES
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 58f, ey = 258f;
            // Deep green-charcoal orbital socket ridge framing the eye
            c.save();
            c.translate(ex, ey);
            c.rotate(-side * 18f);
            p.setColor(0x88243020);
            c.drawOval(new RectF(-54, -36, 54, 36), p);
            // Glossy pitch-black obsidian almond eyeball!
            p.setShader(new RadialGradient(-10 * side, -10, 48, 0xFF283036, 0xFF040507, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(-46, -29, 46, 29), p);
            p.setShader(null);
            // Crisp curved specular skylight reflection across the glossy black eye!
            p.setColor(0xCCEEF8FF);
            c.drawOval(new RectF(-26, -20, 4, -8), p);
            p.setColor(0x6698B8D0);
            c.drawOval(new RectF(10, 8, 28, 17), p);
            c.restore();
        }

        // 3. Subtle narrow alien nose ridge & twin tiny slit nostrils
        p.setColor(0xCC1E281C);
        c.drawOval(new RectF(244, 326, 251, 336), p);
        c.drawOval(new RectF(261, 326, 268, 336), p);

        // 4. Narrow serious alien mouth with fine vertical lip texture!
        lp.setColor(0xDD1A2418); lp.setStrokeWidth(4.5f);
        Path mouth = new Path();
        mouth.moveTo(222, 376); mouth.quadTo(256, 370, 290, 376);
        c.drawPath(mouth, lp);
        lp.setColor(0x661C2618); lp.setStrokeWidth(2.2f);
        for (int x = 232; x <= 280; x += 12) c.drawLine(x, 369, x, 381, lp);
    }

    /** Football Player Face: Focused dark-skinned athlete with intense eyes, matte-black eye-black stripes & white chinstrap! */
    private void paintFootballFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int deep = blend(skin, 0xFF563220, 0.50f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(deep, 0.08f), darken(deep, 0.80f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Helmet inner foam shadow across upper forehead
        p.setColor(0xFF1A1C22);
        c.drawRect(0, 0, 512, 188, p);

        // Intense game-day focused eyes + bold matte-black athlete EYE-BLACK stripes under cheeks!
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 46f, ey = 248f;
            p.setColor(0xFFFAF8F5);
            c.drawOval(new RectF(ex - 23, ey - 13, ex + 23, ey + 12), p);
            p.setColor(0xFF18100C);
            c.drawCircle(ex, ey, 10f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex - 3f, ey - 3f, 3.2f, p);
            // Focused furrowed brow
            lp.setColor(0xFF100A08); lp.setStrokeWidth(7.5f);
            c.drawLine(ex - 26 * side, ey - 14, ex + 26 * side, ey - 24, lp);
            // Classic matte-black football eye-black smudges on upper cheekbones!
            p.setColor(0xDD101218);
            c.drawRoundRect(new RectF(ex - 24, ey + 18, ex + 24, ey + 34), 6, 6, p);
        }

        // Broad nose & determined clenched mouth
        p.setColor(0x6622100A);
        c.drawOval(new RectF(236, 300, 249, 310), p);
        c.drawOval(new RectF(263, 300, 276, 310), p);
        lp.setColor(0xDD1A0C08); lp.setStrokeWidth(5.5f);
        c.drawLine(218, 356, 294, 356, lp);

        // Crisp WHITE padded football helmet CHINSTRAP cupping lower jaw & chin!
        p.setColor(0xFFF1F5F9);
        c.drawRoundRect(new RectF(196, 384, 316, 444), 22, 22, p);
        lp.setColor(0xFFE2E8F0); lp.setStrokeWidth(14f);
        c.drawLine(196, 408, 96, 310, lp);
        c.drawLine(316, 408, 416, 310, lp);
    }

    /** Skateboarder Face: Sun-tanned focused vert skater expression + snug black skate helmet chinstrap! */
    private void paintSkaterFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE); lp.setStrokeCap(Paint.Cap.ROUND);

        int tan = blend(skin, 0xFFD9956A, 0.45f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(tan, 0.08f), darken(tan, 0.84f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        // Dark skate helmet brow shadow along top forehead
        p.setColor(0xFF181A20);
        c.drawRect(0, 0, 512, 178, p);
        // Focused mid-air skater eyes & determined brows
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 46f, ey = 248f;
            p.setColor(0xFFFAF8F5);
            c.drawOval(new RectF(ex - 22, ey - 13, ex + 22, ey + 12), p);
            p.setColor(0xFF3E4C5E);
            c.drawCircle(ex, ey, 9.5f, p);
            p.setColor(0xFF101218);
            c.drawCircle(ex, ey, 4.8f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex - 3f, ey - 3f, 3.0f, p);
            lp.setColor(0xFF3A251A); lp.setStrokeWidth(6.5f);
            c.drawLine(ex - 24 * side, ey - 16, ex + 26 * side, ey - 22, lp);
        }
        // Sun-kissed nose & focused pursed vert-trick mouth!
        p.setColor(0x557C3C28);
        c.drawOval(new RectF(240, 302, 250, 310), p);
        c.drawOval(new RectF(262, 302, 272, 310), p);
        lp.setColor(0xCC6A2E26); lp.setStrokeWidth(5f);
        Path mouth = new Path();
        mouth.moveTo(226, 356); mouth.quadTo(256, 362, 286, 352);
        c.drawPath(mouth, lp);
        // Snug matte-black vert helmet chinstrap along cheeks & under jaw!
        lp.setColor(0xFF16181F); lp.setStrokeWidth(12f);
        c.drawLine(112, 260, 176, 412, lp);
        c.drawLine(400, 260, 336, 412, lp);
        c.drawLine(176, 412, 336, 412, lp);
    }

    /** Hotdog Man Face: Happy grinning guy with brown stubble & tousled bangs peeking out of the hot dog hood! */
    private void paintHotdogFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(skin, 0.10f), darken(skin, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Messy dark brown bangs peeking at the top of the oval hot-dog face cutout
        p.setColor(0xFF3E2618);
        c.drawRect(0, 0, 512, 132, p);
        for (int i = 0; i < 6; i++) {
            float bx = 92 + i * 64;
            c.drawOval(new RectF(bx - 36, 98, bx + 36, 166), p);
        }

        // Warm rosy cheeks & neat scruffy brown beard/stubble around jaw & chin
        p.setColor(0x40E06868);
        c.drawOval(new RectF(108, 252, 186, 304), p);
        c.drawOval(new RectF(326, 252, 404, 304), p);
        p.setColor(0x664A2E1E);
        c.drawArc(new RectF(110, 232, 402, 444), 10, 160, true, p);
        p.setColor(0x553B2316);
        c.drawOval(new RectF(164, 304, 348, 356), p);

        // Happy eyes behind his cool black shades
        p.setColor(0xFF2E1A10);
        c.drawOval(new RectF(158, 206, 214, 240), p);
        c.drawOval(new RectF(298, 206, 354, 240), p);

        // Big cheerful white-tooth grin!
        p.setColor(0xFF4A181C);
        c.drawArc(new RectF(182, 302, 330, 392), 0, 180, true, p);
        p.setColor(0xFFFDFDF8);
        c.drawArc(new RectF(192, 310, 320, 366), 0, 180, true, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4f);
        p.setColor(0xFF7A2828);
        c.drawArc(new RectF(182, 302, 330, 392), 0, 180, false, p);
    }

    /** Mean Snowman Face: Textured icy-white snow, heavy furrowed angry brow, deep jagged black coal eyes & scowling coal-pebble frown! */
    private void paintSnowmanFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Cool frosty snow gradient (crisp ice-white crown shading to powder-blue shadows!)
        p.setShader(new LinearGradient(0, 0, 0, 512, 0xFFF4FAFF, 0xFFADC9E8, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        // Subtle packed-snow dimple speckle texture
        for (int y = 24; y < 490; y += 28) {
            for (int x = 24; x < 490; x += 30) {
                p.setColor(((x * 3 + y * 7) % 5 == 0) ? 0x26FFFFFF : 0x227A9EC4);
                c.drawCircle(x + ((y % 56 == 0) ? 10 : 0), y, 8.5f, p);
            }
        }
        // Heavy shadowed angry V-furrow between brows (menacing scowl!)
        p.setShader(new RadialGradient(256, 218, 72, 0x995B7FA8, 0x005B7FA8, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(170, 168, 342, 260), p);
        p.setShader(null);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setColor(0xCC4B6B92);
        lp.setStrokeWidth(10f);
        c.drawLine(176, 178, 252, 224, lp);
        c.drawLine(336, 178, 260, 224, lp);

        // Deep menacing slanted matte-black coal eye sockets (exact fierce angry V-shape!)
        p.setColor(0xFF0A0C12);
        Path lEye = new Path();
        lEye.moveTo(156, 200);
        lEye.lineTo(234, 224);
        lEye.lineTo(222, 264);
        lEye.quadTo(176, 268, 152, 232);
        lEye.close();
        c.drawPath(lEye, p);

        Path rEye = new Path();
        rEye.moveTo(356, 200);
        rEye.lineTo(278, 224);
        rEye.lineTo(290, 264);
        rEye.quadTo(336, 268, 360, 232);
        rEye.close();
        c.drawPath(rEye, p);

        // Subtle icy glint inside the angry black coal eyes so they read fiercely under club lighting
        p.setColor(0x5588CCFF);
        c.drawCircle(186, 226, 6.5f, p);
        c.drawCircle(326, 226, 6.5f, p);

        // Small shadowed snow dimple at nose socket (where the 3D orange carrot plugs in!)
        p.setColor(0x664A6C90);
        c.drawCircle(256, 286, 15f, p);

        // Angry downturned coal-pebble scowl mouth!
        int[][] stones = {{194, 356, 13}, {222, 340, 14}, {256, 336, 15}, {290, 340, 14}, {318, 356, 13}};
        for (int[] st : stones) {
            p.setColor(0xFF0B0D14);
            c.drawCircle(st[0], st[1], st[2], p);
            p.setColor(0x387088A8);
            c.drawCircle(st[0] - 3, st[1] - 3, st[2] * 0.35f, p);
        }
    }

    /** Adorable Expressive 3D Animated-Film Corgi Face: Rich foxy-ginger forehead, crisp snowy-white blaze & lower muzzle, big expressive eyes with bright white sclera & amber irises, cute arched brows & wet black dog nose! */
    private void paintCorgiFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // 1. Vibrant warm foxy-ginger / golden-orange Pembroke Corgi upper coat
        p.setShader(new LinearGradient(0, 0, 0, 320, 0xFFF29636, 0xFFC45512, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        // Subtle directional soft fur brush texture on orange forehead & crown
        Paint fur = new Paint(Paint.ANTI_ALIAS_FLAG);
        fur.setStyle(Paint.Style.STROKE);
        fur.setStrokeCap(Paint.Cap.ROUND);
        fur.setStrokeWidth(4.5f);
        for (int y = 14; y < 275; y += 14) {
            for (int x = 14; x < 498; x += 18) {
                fur.setColor(((x + y) % 3 == 0) ? 0x34FFECC8 : 0x247C2E06);
                float dx = (x < 256) ? -8f : 8f;
                c.drawLine(x, y, x + dx, y + 10f, fur);
            }
        }

        // 2. Clean, Iconic Snowy-White Forehead Blaze widening cleanly across the ENTIRE lower muzzle, cheeks & dog neck!
        Path blaze = new Path();
        blaze.moveTo(234, 6);
        blaze.lineTo(278, 6);
        blaze.cubicTo(276, 118, 282, 194, 306, 242);
        blaze.cubicTo(362, 248, 434, 246, 512, 242);
        blaze.lineTo(512, 512);
        blaze.lineTo(0, 512);
        blaze.lineTo(0, 242);
        blaze.cubicTo(78, 246, 150, 248, 206, 242);
        blaze.cubicTo(230, 194, 236, 118, 234, 6);
        blaze.close();
        p.setShader(new LinearGradient(0, 80, 0, 512, 0xFFFFFFFF, 0xFFE8EEF5, Shader.TileMode.CLAMP));
        c.drawPath(blaze, p);
        p.setShader(null);

        // Soft icy-blue-grey fur shadow gently sculpting under chin & muzzle sides
        p.setShader(new RadialGradient(256, 395, 145, 0x368A9EB8, 0x008A9EB8, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(100, 315, 412, 470), p);
        p.setShader(null);

        // 3. BIG, EXPRESSIVE, CLOSE-SET ANIMATED-DOG EYES (Bright white sclera + warm honey-amber irises + expressive arched brows!)
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 52f;
            float ey = 210f;

            // Soft warm chestnut eye-socket shadow around lids
            p.setShader(new RadialGradient(ex, ey, 44f, 0x506A280A, 0x006A280A, Shader.TileMode.CLAMP));
            c.drawCircle(ex, ey, 44f, p);
            p.setShader(null);

            // Large expressive oval eye shape with crisp BRIGHT WHITE SCLERA!
            Path eyePath = new Path();
            eyePath.addOval(new RectF(ex - 32f, ey - 34f, ex + 32f, ey + 28f), Path.Direction.CW);
            p.setShader(new LinearGradient(0, ey - 34f, 0, ey + 28f, 0xFFE6EBF2, 0xFFFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(eyePath, p);
            p.setShader(null);

            c.save();
            c.clipPath(eyePath);
            // Warm glowing honey-amber / reddish-brown dog iris!
            float ix = ex - side * 4.5f;
            float iy = ey + 1.5f;
            p.setColor(0xFF3E180A);
            c.drawCircle(ix, iy, 22.5f, p);
            p.setShader(new RadialGradient(ix, iy + 2f, 21f,
                    new int[]{0xFFE08A54, 0xFFA44820, 0xFF421808},
                    new float[]{0.35f, 0.78f, 1.0f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, 20.5f, p);
            p.setShader(null);
            // Deep glossy black pupil
            p.setColor(0xFF0A0605);
            c.drawCircle(ix, iy, 12.2f, p);
            // Big lively studio catchlight + lower warm gleam!
            p.setColor(0xFCFFFFFF);
            c.drawOval(new RectF(ix - 12f, iy - 13f, ix - 2f, iy - 3.5f), p);
            p.setColor(0xAAFFFFFF);
            c.drawCircle(ix + 7f, iy + 7f, 3.6f, p);
            c.restore();

            // Clean crisp dark-brown canine eyelid rim
            lp.setColor(0xFF2A1208);
            lp.setStrokeWidth(4.8f);
            c.drawPath(eyePath, lp);

            // Cute expressive slightly-raised arched dark-ginger dog eyebrow!
            Path brow = new Path();
            brow.moveTo(ex - 28f * side, ey - 40f);
            brow.cubicTo(ex - 8f * side, ey - 54f, ex + 16f * side, ey - 50f, ex + 32f * side, ey - 36f);
            brow.cubicTo(ex + 16f * side, ey - 40f, ex - 8f * side, ey - 42f, ex - 28f * side, ey - 28f);
            brow.close();
            p.setColor(0xFF6B280C);
            c.drawPath(brow, p);
        }

        // 4. Glossy Black Dog Nose backing right on snout tip
        p.setShader(new RadialGradient(256, 286, 36, 0xFF2A2C34, 0xFF08090C, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(220, 262, 292, 310), p);
        p.setShader(null);
        p.setColor(0x70FFFFFF);
        c.drawOval(new RectF(238, 268, 270, 280), p);

        // 5. Sweet Expressive Curved Doggy Grin + Adorable Happy Little Pink Tongue Peek!
        lp.setColor(0xEE181A22);
        lp.setStrokeWidth(5.8f);
        c.drawLine(256, 308, 256, 336, lp);
        Path smile = new Path();
        smile.moveTo(196, 330);
        smile.cubicTo(218, 356, 246, 354, 256, 338);
        smile.cubicTo(266, 354, 294, 356, 316, 330);
        c.drawPath(smile, lp);
        // Cute happy pink puppy tongue peek!
        p.setShader(new LinearGradient(256, 344, 256, 386, 0xFFFF88A4, 0xFFE25678, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(236, 342, 276, 382), p);
        p.setShader(null);
        lp.setColor(0x889E2846);
        lp.setStrokeWidth(3.0f);
        c.drawLine(256, 346, 256, 372, lp);
    }

    /** Paints warm baked golden-brown gingerbread biscuit dough with fine baked pores & sugar speckles! */
    private static void paintGingerbreadCookie(Canvas c, int left, int top, int right, int bot) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(left, top, right, bot,
                new int[]{0xFFB26A34, 0xFF985626, 0xFF7D431A},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(left, top, right, bot, p);
        p.setShader(null);
        // Subtle authentic baked cookie surface pores & golden toasted sugar crumb speckles
        for (int y = top + 6; y < bot; y += 16) {
            for (int x = left + 6; x < right; x += 16) {
                int h = (x * 37 + y * 91) & 15;
                if (h < 5) {
                    p.setColor(0x2E4E2208);
                    c.drawCircle(x + (h * 2), y + ((h * 3) & 7), 2.8f + (h % 3), p);
                } else if (h > 11) {
                    p.setColor(0x22E8A86A);
                    c.drawCircle(x + ((h * 5) & 7), y + (h & 3), 2.4f, p);
                }
            }
        }
    }

    /** Draws a thick glossy white royal-icing wavy squiggle line with soft cookie shadow & specular gleam! */
    private static void drawIcingWaveH(Canvas c, float x0, float x1, float cy, float amp, int cycles, float width) {
        Path wave = new Path();
        int steps = Math.max(12, cycles * 8);
        for (int i = 0; i <= steps; i++) {
            float f = i / (float) steps;
            float x = x0 + (x1 - x0) * f;
            float y = cy + (float) Math.sin(f * cycles * Math.PI * 2.0) * amp;
            if (i == 0) wave.moveTo(x, y);
            else wave.lineTo(x, y);
        }
        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        sp.setStyle(Paint.Style.STROKE);
        sp.setStrokeCap(Paint.Cap.ROUND);
        sp.setStrokeJoin(Paint.Join.ROUND);
        // Warm baked drop shadow beneath icing
        c.save(); c.translate(0f, 4.5f);
        sp.setColor(0x55421C06); sp.setStrokeWidth(width + 3f);
        c.drawPath(wave, sp);
        c.restore();
        // Creamy off-white royal icing base
        sp.setColor(0xFFF6F2EC); sp.setStrokeWidth(width);
        c.drawPath(wave, sp);
        // Pure glossy white center highlight
        c.save(); c.translate(0f, -2.0f);
        sp.setColor(0xFFFFFFFF); sp.setStrokeWidth(width * 0.42f);
        c.drawPath(wave, sp);
        c.restore();
    }

    /** Iconic Gingy Gingerbread Cookie Face: Baked gingerbread dough, raised glossy white icing eyes & tilted eyebrows, and bright red piped open smile! */
    private void paintGingyFace(Canvas c) {
        paintGingerbreadCookie(c, 0, 0, 512, 512);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Subtle toasted-cookie vignette around outer face rim
        p.setShader(new RadialGradient(256, 250, 260,
                new int[]{0x18F2B070, 0x00A65E2B, 0x6250240A},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // 1. Glossy White Royal-Icing Button Eyes & Cute Tilted White Icing Eyebrows!
        Paint icing = new Paint(Paint.ANTI_ALIAS_FLAG);
        icing.setStyle(Paint.Style.STROKE);
        icing.setStrokeCap(Paint.Cap.ROUND);
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 46f;
            float ey = 224f;
            // Soft shadow under raised icing eye bead
            p.setColor(0x5E4A2008);
            c.drawOval(new RectF(ex - 20f, ey - 16f, ex + 20f, ey + 24f), p);
            // Glossy white piped icing eye bead
            p.setShader(new RadialGradient(ex - 5f, ey - 6f, 22f,
                    0xFFFFFFFF, 0xFFE4DDD4, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(ex - 18f, ey - 18f, ex + 18f, ey + 18f), p);
            p.setShader(null);
            // Tiny glossy catchlight dot
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ex - 6f, ey - 6f, 5.5f, p);

            // Cute cheerful arched/tilted white icing eyebrow above each eye (matches reference!)
            Path brow = new Path();
            if (side < 0) {
                brow.moveTo(ex - 24f, ey - 28f);
                brow.quadTo(ex - 8f, ey - 48f, ex + 12f, ey - 44f);
            } else {
                brow.moveTo(ex - 14f, ey - 48f);
                brow.quadTo(ex + 6f, ey - 50f, ex + 22f, ey - 38f);
            }
            c.save(); c.translate(0f, 4f);
            icing.setColor(0x584A2008); icing.setStrokeWidth(18f);
            c.drawPath(brow, icing);
            c.restore();
            icing.setColor(0xFFF8F5F0); icing.setStrokeWidth(15f);
            c.drawPath(brow, icing);
            icing.setColor(0xFFFFFFFF); icing.setStrokeWidth(6f);
            c.drawPath(brow, icing);
        }

        // 2. Iconic Bright Red/Coral Piped-Icing Open Smile Mouth (exact U-loop shape from reference!)
        Path mouth = new Path();
        mouth.moveTo(206f, 274f);
        mouth.cubicTo(226f, 280f, 286f, 278f, 306f, 266f);
        mouth.cubicTo(316f, 294f, 292f, 322f, 256f, 322f);
        mouth.cubicTo(220f, 322f, 198f, 300f, 206f, 274f);
        mouth.close();

        // Dark warm toasted cookie mouth interior
        p.setColor(0xFF5A2A0E);
        c.drawPath(mouth, p);
        // Drop shadow under thick red piped icing lip outline
        c.save(); c.translate(0f, 4.5f);
        icing.setColor(0x60421806); icing.setStrokeWidth(22f);
        c.drawPath(mouth, icing);
        c.restore();
        // Thick glossy bright red-pink royal icing lip loop!
        icing.setColor(0xFFF63656); icing.setStrokeWidth(18f);
        c.drawPath(mouth, icing);
        // Specular gloss highlight along top of icing lip!
        c.save(); c.translate(0f, -2.5f);
        icing.setColor(0x88FF9BAE); icing.setStrokeWidth(6.5f);
        c.drawPath(mouth, icing);
        c.restore();
    }

    /** Adorable Stylized Cartoon Termite Face ("Timothy"): Glossy warm amber-caramel chitin head capsule, big expressive bug eyes & cheeky wood-chomping grin! */
    private void paintTimothyFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        // 1. Glossy warm caramel-amber termite head capsule gradient
        p.setShader(new LinearGradient(0, 0, 0, 512, 0xFFE59A45, 0xFF944816, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        // Glossy beetle/termite carapace sheen across forehead & crown!
        p.setShader(new RadialGradient(256, 130, 180, 0x72FFF0C8, 0x00FFF0C8, Shader.TileMode.CLAMP));
        c.drawCircle(256, 130, 180, p);
        // Warm soft honey-tan lower face & cheek glow
        p.setShader(new RadialGradient(256, 315, 165, 0x58FFE2B8, 0x00FFE2B8, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(84, 215, 428, 435), p);
        p.setShader(null);

        // Cute subtle rosy-peach cartoon bug cheeks!
        for (int side = -1; side <= 1; side += 2) {
            p.setShader(new RadialGradient(256 + side * 88f, 290f, 42f, 0x52FF7060, 0x00FF7060, Shader.TileMode.CLAMP));
            c.drawCircle(256 + side * 88f, 290f, 42f, p);
        }
        p.setShader(null);

        // 2. Huge Expressive Cartoon Insect Eyes (bright white sclera, emerald-amber irises, big glossy pupils & studio catchlights!)
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 52f;
            float ey = 224f;
            Path eye = new Path();
            eye.addOval(new RectF(ex - 36f, ey - 42f, ex + 36f, ey + 36f), Path.Direction.CW);
            p.setShader(new LinearGradient(0, ey - 42f, 0, ey + 36f, 0xFFEFF8F2, 0xFFFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(eye, p);
            p.setShader(null);

            c.save();
            c.clipPath(eye);
            float ix = ex - side * 5f, iy = ey + 2f;
            p.setShader(new RadialGradient(ix, iy, 25f,
                    new int[]{0xFF4ADE80, 0xFF15803D, 0xFF064E3B},
                    new float[]{0.30f, 0.72f, 1.0f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, 24f, p);
            p.setShader(null);
            p.setColor(0xFF0A0D0E);
            c.drawCircle(ix, iy, 14f, p);
            p.setColor(0xFFFFFFFF);
            c.drawOval(new RectF(ix - 12f, iy - 15f, ix - 2f, iy - 4f), p);
            c.drawCircle(ix + 7f, iy + 8f, 4.2f, p);
            c.restore();

            lp.setColor(0xFF3E1A08);
            lp.setStrokeWidth(5.5f);
            c.drawPath(eye, lp);

            // Expressive cheerful arched dark-mahogany bug eyebrows!
            lp.setColor(0xFF52220A);
            lp.setStrokeWidth(10f);
            c.drawArc(new RectF(ex - 30f, ey - 64f, ex + 30f, ey - 36f), 200f, 140f, false, lp);
        }

        // 3. Cheeky Wide Wood-Chomping Cartoon Termite Grin with cute white smile (3D curved mandibles flank both corners!)
        Path smile = new Path();
        smile.moveTo(192f, 310f);
        smile.quadTo(256f, 324f, 320f, 310f);
        smile.cubicTo(312f, 366f, 200f, 366f, 192f, 310f);
        smile.close();
        p.setColor(0xFF5A1614);
        c.drawPath(smile, p);
        // Cute row of cheerful upper cartoon teeth!
        p.setColor(0xFFFFFDF8);
        c.save();
        c.clipPath(smile);
        c.drawRoundRect(new RectF(204f, 304f, 308f, 332f), 8f, 8f, p);
        p.setColor(0xFFE86A78);
        c.drawOval(new RectF(228f, 340f, 284f, 368f), p);
        c.restore();
        lp.setColor(0xFF3A1608);
        lp.setStrokeWidth(5.5f);
        c.drawPath(smile, lp);
    }

    /** Natural Stylized Human Farmer Face: Matches the cohesive DuckStep Duo human face style (glossy hazel-green eyes with sclera & catchlights, sculpted warm chestnut brows, subtle sun-kissed freckles, natural nose & friendly warm grin under his straw hat!). */
    private void paintFarmerFace(Canvas c, int skin) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        // 1. Natural warm sun-kissed skin shading matching our other stylized human faces
        int warm = blend(skin, 0xFFEBB68E, 0.45f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(warm, 0.08f), darken(warm, 0.88f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(new RadialGradient(256, 252, 210,
                (0x74 << 24) | (lighten(warm, 0.14f) & 0x00FFFFFF), 0x00FFFFFF & warm, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Soft warm cheeks + subtle sunny farm freckles across nose & upper cheeks
        for (int side = -1; side <= 1; side += 2) {
            float bx = 256f + side * 72f;
            p.setShader(new RadialGradient(bx, 294f, 44f, 0x3EE06B64, 0x00E06B64, Shader.TileMode.CLAMP));
            c.drawCircle(bx, 294f, 44f, p);
        }
        p.setShader(null);
        p.setColor(0x46985432);
        float[][] freckles = {
                {204, 286}, {218, 292}, {192, 296}, {226, 284},
                {308, 286}, {294, 292}, {320, 296}, {286, 284},
                {248, 288}, {264, 288}
        };
        for (float[] f : freckles) c.drawCircle(f[0], f[1], 2.6f, p);

        // 2. Natural Stylized Human Eyes (matching BASE_MALE proportions: white sclera, rich warm hazel-green iris, catchlights & clean lash line!)
        int lashInk = 0xFF24140E;
        int browCol = 0xFF5A2E16;
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256f + side * 50f;
            float ey = 252f;
            float inX = ex - 31f * side, outX = ex + 34f * side;

            Path eye = new Path();
            eye.moveTo(inX, ey + 5f);
            eye.cubicTo(ex - 14f * side, ey - 22f, ex + 16f * side, ey - 22f, outX, ey - 2f);
            eye.cubicTo(ex + 16f * side, ey + 18f, ex - 14f * side, ey + 18f, inX, ey + 5f);
            eye.close();

            // Sclera with soft top lid shading
            p.setShader(new LinearGradient(0, ey - 22f, 0, ey + 18f, 0xFFDAD4DC, 0xFFFFFBF8, Shader.TileMode.CLAMP));
            c.drawPath(eye, p);
            p.setShader(null);

            // Clipped glossy hazel-green iris + pupil + dual catchlights
            c.save();
            c.clipPath(eye);
            float ix = ex - side * 3.5f;
            float iy = ey - 1f;
            float ir = 17.5f;

            p.setColor(lashInk);
            c.drawCircle(ix, iy, ir + 2.0f, p);
            p.setShader(new LinearGradient(ix, iy - ir, ix, iy + ir,
                    new int[]{0xFF274026, 0xFF4D7B3E, 0xFFB8D46A},
                    new float[]{0.15f, 0.56f, 0.95f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, ir, p);
            p.setShader(null);

            p.setShader(new RadialGradient(ix, iy + ir * 0.45f, ir * 0.62f, 0xBBFFE696, 0x00FFE696, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy + ir * 0.40f, ir * 0.65f, p);
            p.setShader(null);

            p.setColor(0xFF140C08);
            c.drawCircle(ix, iy - 0.8f, ir * 0.45f, p);

            // Upper eyelid cast shadow
            p.setShader(new LinearGradient(0, ey - 24f, 0, ey - 2f, 0x70201008, 0x00000000, Shader.TileMode.CLAMP));
            c.drawRect(ex - 38f, ey - 24f, ex + 38f, ey - 2f, p);
            p.setShader(null);

            // Crisp specular catchlights
            p.setColor(0xFFFFFFFF);
            c.drawCircle(ix - 5.5f, iy - 5.5f, 5.0f, p);
            p.setColor(0xCCFFFFFF);
            c.drawCircle(ix + 5.0f, iy + 5.5f, 2.4f, p);
            c.restore();

            // Clean natural upper lash line + gentle lower rim + eyelid crease
            lp.setColor(lashInk);
            lp.setStrokeWidth(6.2f);
            Path upper = new Path();
            upper.moveTo(inX, ey + 4f);
            upper.cubicTo(ex - 14f * side, ey - 22f, ex + 16f * side, ey - 22f, outX + 2f * side, ey - 3f);
            c.drawPath(upper, lp);

            lp.setColor(0x883A2016);
            lp.setStrokeWidth(2.6f);
            Path lower = new Path();
            lower.moveTo(inX + 6f * side, ey + 9f);
            lower.quadTo(ex, ey + 17f, outX - 6f * side, ey + 6f);
            c.drawPath(lower, lp);

            lp.setColor(0x555E3422);
            lp.setStrokeWidth(2.4f);
            Path crease = new Path();
            crease.moveTo(ex - 20f * side, ey - 22f);
            crease.quadTo(ex, ey - 30f, ex + 24f * side, ey - 18f);
            c.drawPath(crease, lp);

            // Sculpted friendly chestnut-brown male eyebrow
            p.setColor(browCol);
            Path brow = new Path();
            brow.moveTo(ex - 32f * side, ey - 31f);
            brow.quadTo(ex, ey - 44f, ex + 34f * side, ey - 29f);
            brow.quadTo(ex, ey - 34f, ex - 32f * side, ey - 23f);
            brow.close();
            c.drawPath(brow, p);
        }

        // 3. Natural cel-shaded nose (matching other human faces)
        p.setShader(new RadialGradient(256, 304, 12, 0x58FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(256, 304, 12, p);
        p.setShader(null);
        lp.setColor(0x666E3C26);
        lp.setStrokeWidth(3.2f);
        Path nose = new Path();
        nose.moveTo(251, 294);
        nose.quadTo(247, 309, 258, 312);
        c.drawPath(nose, lp);
        p.setColor(0x506A3826);
        c.drawOval(new RectF(243, 309, 251, 314), p);
        c.drawOval(new RectF(261, 309, 269, 314), p);

        // 4. Warm, natural, genuine friendly human smile (subtle pearly glint + natural lip contour!)
        Path smileFill = new Path();
        smileFill.moveTo(222f, 344f);
        smileFill.quadTo(256f, 354f, 290f, 344f);
        smileFill.quadTo(256f, 372f, 222f, 344f);
        smileFill.close();
        p.setColor(0xFFFFFBF4);
        c.drawPath(smileFill, p);
        lp.setColor(0xFF7B332E);
        lp.setStrokeWidth(4.4f);
        c.drawPath(smileFill, lp);
        // Subtle smile dimples & lower lip shadow
        lp.setColor(0x4C7A3B28);
        lp.setStrokeWidth(2.6f);
        c.drawArc(new RectF(240, 366, 272, 378), 20f, 140f, false, lp);
        c.drawArc(new RectF(212, 336, 224, 352), 120f, 110f, false, lp);
        c.drawArc(new RectF(288, 336, 300, 352), -50f, 110f, false, lp);

        // 5. Neat tousled chestnut-brown hairline & temple sideburns peeking cleanly beneath his straw hat!
        p.setShader(new LinearGradient(0, 0, 0, 195, 0xFF4A2510, 0xFF733C1D, Shader.TileMode.CLAMP));
        Path hairCap = new Path();
        hairCap.moveTo(0, 0); hairCap.lineTo(512, 0); hairCap.lineTo(512, 232);
        hairCap.lineTo(448, 226);
        hairCap.quadTo(418, 178, 384, 158);
        hairCap.quadTo(334, 168, 294, 152);
        hairCap.quadTo(256, 174, 218, 152);
        hairCap.quadTo(176, 168, 128, 158);
        hairCap.quadTo(94, 178, 64, 226);
        hairCap.lineTo(0, 232);
        hairCap.close();
        c.drawPath(hairCap, p);
        p.setShader(null);
    }

    /** Apollo A7L EVA Space Helmet Visor Face: Pressurized pearl-white helmet frame surrounding a dark reflective golden-obsidian panoramic visor with horizon sky reflection! */
    private void paintAstronautVisorFace(Canvas c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);

        // 1. Crisp pearl-white outer EVA helmet shell & thick neck pressure ring
        p.setShader(new LinearGradient(0, 0, 0, 512, 0xFFF7F9FC, 0xFFC8CFD8, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);
        // Subtle helmet shell panel seams & neck ring gasket
        lp.setColor(0x55748090); lp.setStrokeWidth(4f);
        c.drawArc(new RectF(26, 26, 486, 468), 185f, 170f, false, lp);
        p.setColor(0xFF9EA7B4);
        c.drawRect(0, 444, 512, 474, p);
        p.setColor(0xFF525A66);
        c.drawRect(0, 468, 512, 484, p);

        // 2. Large Recessed Panoramic Dark Reflective Space Visor (exact iconic Apollo bubble visor silhouette!)
        RectF vr = new RectF(86, 108, 426, 396);
        // Dark metallic visor gasket bezel
        p.setColor(0xFF282C34);
        c.drawRoundRect(new RectF(76, 98, 436, 406), 118f, 118f, p);
        p.setColor(0xFFAEB6C2);
        lp.setColor(0xFFAEB6C2); lp.setStrokeWidth(7f);
        c.drawRoundRect(new RectF(78, 100, 434, 404), 116f, 116f, lp);

        // Clipped reflective visor interior: dark obsidian-bronze base + glowing horizon sky reflection (matching reference!)
        Path vp = new Path();
        vp.addRoundRect(vr, 108f, 108f, Path.Direction.CW);
        p.setShader(new LinearGradient(0, 108, 0, 396,
                new int[]{0xFF1A1E2A, 0xFF2C221C, 0xFF120E0B},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(vp, p);
        p.setShader(null);

        c.save();
        c.clipPath(vp);
        // Curved reflective sky dome & golden sunrise horizon flare inside visor!
        p.setShader(new RadialGradient(224, 198, 138,
                new int[]{0xFFFFF4DC, 0xFFEEB678, 0xCC7B8EC2, 0x00181C26},
                new float[]{0.08f, 0.28f, 0.56f, 1f}, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(104, 110, 360, 296), p);
        p.setShader(null);
        // Dark curved lunar/horizon terrain silhouette reflected across lower half of visor
        p.setColor(0xDD14110E);
        Path terr = new Path();
        terr.moveTo(76, 286);
        terr.quadTo(166, 258, 256, 278);
        terr.quadTo(352, 294, 436, 260);
        terr.lineTo(436, 410); terr.lineTo(76, 410); terr.close();
        c.drawPath(terr, p);
        // Crisp glossy curved glass rim specular highlight!
        lp.setColor(0x88FFFFFF); lp.setStrokeWidth(10f);
        c.drawArc(new RectF(108, 126, 396, 360), 205f, 75f, false, lp);
        lp.setColor(0x45FFD996); lp.setStrokeWidth(6f);
        c.drawArc(new RectF(112, 132, 404, 376), 15f, 65f, false, lp);
        c.restore();
    }

    /** Paints mottled sage-olive extraterrestrial skin with subtle organic texture! */
    private static void paintAlienSkin(Canvas c, int left, int top, int right, int bot) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(left, top, right, bot, 0xFF7B9072, 0xFF475842, Shader.TileMode.CLAMP));
        c.drawRect(left, top, right, bot, p);
        p.setShader(null);
        for (int y = top; y < bot; y += 26) {
            for (int x = left; x < right; x += 26) {
                p.setColor(((x * 3 + y * 5) % 4 == 0) ? 0x269AB08E : 0x28263322);
                c.drawCircle(x + ((y % 52 == 0) ? 8 : 0), y, 10f, p);
            }
        }
    }

    /** Paints lush dark espresso & ash-frosted shaggy Sasquatch fur texture! */
    private static void paintShaggyFur(Canvas c, int left, int top, int right, int bot) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(left, top, right, bot, 0xFF4A3B2E, 0xFF241B14, Shader.TileMode.CLAMP));
        c.drawRect(left, top, right, bot, p);
        p.setShader(null);
        Paint str = new Paint(Paint.ANTI_ALIAS_FLAG);
        str.setStyle(Paint.Style.STROKE); str.setStrokeWidth(4f);
        for (int y = top; y < bot; y += 22) {
            for (int x = left; x < right; x += 26) {
                str.setColor(((x + y) % 3 == 0) ? 0x458A7A68 : 0x5516100C);
                c.drawLine(x, y, x + 6, y + 18, str);
            }
        }
    }

    /** Paints authentic crisscrossed aged Egyptian linen mummy bandages! */
    private static void paintBandageStrips(Canvas c, int left, int top, int right, int bot, int step) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE); edge.setStrokeWidth(3.0f); edge.setColor(0xAA6A583E);
        p.setColor(0xFFD6C8A8);
        c.drawRect(left, top, right, bot, p);
        for (int y = top - 60; y < bot + 60; y += step) {
            Path strip = new Path();
            float tilt = ((y / step) % 2 == 0) ? 26f : -22f;
            strip.moveTo(left - 10, y);
            strip.lineTo(right + 10, y + tilt);
            strip.lineTo(right + 10, y + tilt + step - 4);
            strip.lineTo(left - 10, y + step - 4);
            strip.close();
            p.setColor(((y / step) % 3 == 0) ? 0xFFE6DAC0 : (((y / step) % 3 == 1) ? 0xFFCBB996 : 0xFFDDD0B4));
            c.drawPath(strip, p);
            c.drawPath(strip, edge);
        }
    }

    /** Iconic Bubs expression: warm rosy cheeks, HUGE magnified wide-open eyes, thick-lens gleam & signature downturned frown! */
    private void paintBubsFace(Canvas c, CharacterModel m, int skin, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
        lp.setStyle(Paint.Style.STROKE);
        lp.setStrokeCap(Paint.Cap.ROUND);
        lp.setStrokeJoin(Paint.Join.ROUND);

        // Warm rosy fair skin base
        int fair = blend(skin, 0xFFF7CBB4, 0.55f);
        p.setShader(new LinearGradient(0, 0, 0, 512, lighten(fair, 0.08f), darken(fair, 0.90f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Rosy warm cheek, nose & chin flush (matches reference lighting!)
        for (int side = -1; side <= 1; side += 2) {
            float bx = 256 + side * 72;
            p.setShader(new RadialGradient(bx, 312, 56, 0x56E06C62, 0x00E06C62, Shader.TileMode.CLAMP));
            c.drawCircle(bx, 312, 56, p);
        }
        p.setShader(new RadialGradient(256, 308, 30, 0x58D9645A, 0x00D9645A, Shader.TileMode.CLAMP));
        c.drawCircle(256, 308, 30, p);
        p.setShader(null);

        // Subtle warm glass lens tint & shadow cast behind the thick 3D coke-bottle frames
        for (int side = -1; side <= 1; side += 2) {
            float ex = 256 + side * 58f;
            float ey = 250f;
            p.setColor(0x28C48A5A);
            c.drawRoundRect(new RectF(ex - 48, ey - 40, ex + 48, ey + 40), 28, 28, p);

            // HUGE magnified wide-open round eyes!
            Path eye = new Path();
            eye.addOval(new RectF(ex - 38, ey - 31, ex + 38, ey + 28), Path.Direction.CW);
            p.setShader(new LinearGradient(0, ey - 30, 0, ey + 28, 0xFFE6ECF5, 0xFFFFFFFF, Shader.TileMode.CLAMP));
            c.drawPath(eye, p);
            p.setShader(null);

            c.save();
            c.clipPath(eye);
            // Magnified slightly-inward intense dark blue-grey irises + huge pupils!
            float ix = ex - side * 5f;
            float iy = ey - 3f;
            float ir = 25.5f;
            p.setColor(0xFF101828);
            c.drawCircle(ix, iy, ir + 2f, p);
            p.setShader(new RadialGradient(ix, iy, ir,
                    new int[]{0xFF0A101E, 0xFF28436A, 0xFF5A7EA8}, new float[]{0.35f, 0.72f, 1.0f}, Shader.TileMode.CLAMP));
            c.drawCircle(ix, iy, ir, p);
            p.setShader(null);
            // Big dark magnified pupil
            p.setColor(0xFF060912);
            c.drawCircle(ix, iy, 13.5f, p);
            // Bright crisp studio catchlight!
            p.setColor(0xFFFFFFFF);
            c.drawOval(new RectF(ix - 13, iy - 13, ix - 3, iy - 4), p);
            p.setColor(0xBBFFFFFF);
            c.drawCircle(ix + 8, iy + 7, 3.8f, p);
            c.restore();

            // Expressive eyelid crease & upper rim
            lp.setColor(0xFF2A1614);
            lp.setStrokeWidth(4.8f);
            c.drawArc(new RectF(ex - 38, ey - 31, ex + 38, ey + 28), 192, 156, false, lp);
            lp.setColor(0x70804038);
            lp.setStrokeWidth(2.6f);
            c.drawArc(new RectF(ex - 38, ey - 28, ex + 38, ey + 30), 20, 140, false, lp);

            // Glossy diagonal glass refraction sheen across the thick lens!
            p.setColor(0x40FFFFFF);
            Path sheen = new Path();
            sheen.moveTo(ex - 32, ey - 34); sheen.lineTo(ex - 12, ey - 34);
            sheen.lineTo(ex - 28, ey + 32); sheen.lineTo(ex - 42, ey + 32);
            sheen.close();
            c.drawPath(sheen, p);
            p.setColor(0x55FFF8E8);
            c.drawOval(new RectF(ex - 34, ey + 8, ex - 16, ey + 20), p);

            // Sandy-blonde raised earnest eyebrows!
            p.setColor(darken(hair, 0.85f));
            Path brow = new Path();
            brow.moveTo(ex - 36 * side, ey - 42);
            brow.quadTo(ex, ey - 54, ex + 36 * side, ey - 45);
            brow.quadTo(ex, ey - 44, ex - 36 * side, ey - 33);
            brow.close();
            c.drawPath(brow, p);
        }

        // Warm round nose tip & nostrils
        p.setShader(new RadialGradient(256, 304, 15, 0x60FFF0E8, 0x00FFF0E8, Shader.TileMode.CLAMP));
        c.drawCircle(256, 304, 15, p);
        p.setShader(null);
        p.setColor(0x785C2824);
        c.drawOval(new RectF(240, 312, 250, 319), p);
        c.drawOval(new RectF(262, 312, 272, 319), p);

        // ICONIC QUIVERING DOWNTURNED FROWN & POUTY DIMPLED CHIN!!
        p.setColor(0x46B84C4C);
        Path poutLip = new Path();
        poutLip.moveTo(204, 368);
        poutLip.quadTo(256, 336, 308, 368);
        poutLip.quadTo(256, 358, 204, 368);
        poutLip.close();
        c.drawPath(poutLip, p);

        // Bold crisp downturned frown crease!
        lp.setColor(0xE03A1214);
        lp.setStrokeWidth(5.2f);
        Path frown = new Path();
        frown.moveTo(202, 370);
        frown.cubicTo(226, 344, 286, 344, 310, 370);
        c.drawPath(frown, lp);

        // Lower lip highlight & dimpled pouty chin crease underneath
        p.setColor(0x66FFE2D6);
        c.drawOval(new RectF(232, 355, 280, 368), p);
        p.setShader(new RadialGradient(256, 396, 32, 0x4C8C4840, 0x008C4840, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(220, 372, 292, 418), p);
        p.setShader(null);
        // Subtle dimpled chin shading dots
        p.setColor(0x367A3C36);
        c.drawCircle(246, 392, 5.5f, p);
        c.drawCircle(262, 396, 5.0f, p);
        c.drawCircle(254, 405, 4.5f, p);

        // Side-parted high-forehead sandy-blonde scalp hairline!
        if (m.hairIdx != 9) {
            Path scalp = new Path();
            scalp.moveTo(0, 0); scalp.lineTo(512, 0); scalp.lineTo(512, 250);
            scalp.quadTo(418, 202, 372, 134);
            scalp.quadTo(286, 94, 178, 128);
            scalp.quadTo(124, 152, 92, 212);
            scalp.lineTo(0, 250);
            scalp.close();
            p.setShader(new LinearGradient(0, 0, 0, 220, darken(hair, 0.65f), hair, Shader.TileMode.CLAMP));
            c.drawPath(scalp, p);
            p.setShader(null);
        }
    }

    private void paintCyberBotFace(Canvas c, int alloy, int accent, int faceIdx) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Chunky retro-futuristic brushed silver/teal CRT TV Monitor chassis & bezel!
        p.setShader(new LinearGradient(0, 0, 512, 512, lighten(alloy, 0.28f), darken(alloy, 0.65f), Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 512, 512, p);
        p.setShader(null);

        // Recessed dark metallic CRT TV frame bezel
        RectF bezel = new RectF(86, 134, 426, 386);
        p.setColor(0xFF1E293B);
        c.drawRoundRect(bezel, 32, 32, p);
        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        sp.setStyle(Paint.Style.STROKE);
        sp.setStrokeWidth(7f);
        sp.setColor(0xFF64748B);
        c.drawRoundRect(bezel, 32, 32, sp);

        // Glossy deep obsidian-teal CRT glass screen (live animated 3D faces render crisply on top!)
        RectF screen = new RectF(108, 154, 404, 356);
        p.setShader(new RadialGradient(256, 255, 190, 0xFF0E2036, 0xFF050A14, Shader.TileMode.CLAMP));
        c.drawRoundRect(screen, 24, 24, p);
        p.setShader(null);
        // Subtle horizontal CRT scanlines
        p.setColor(0x1E00F0FF);
        for (int y = 162; y < 350; y += 8) c.drawRect(114, y, 398, y + 2, p);
        // Subtle diagonal glass screen reflection
        p.setColor(0x18FFFFFF);
        Path gl = new Path();
        gl.moveTo(132, 160); gl.lineTo(192, 160); gl.lineTo(148, 348); gl.lineTo(114, 348); gl.close();
        c.drawPath(gl, p);
        // Crisp glowing neon screen rim + retro green TV power LED dot & volume knobs along bottom bezel!
        sp.setStrokeWidth(4.5f);
        sp.setColor(accent);
        c.drawRoundRect(screen, 24, 24, sp);
        p.setColor(0xFF22C55E);
        c.drawCircle(384, 372, 7.5f, p);
        p.setColor(0xFF94A3B8);
        c.drawCircle(134, 372, 6f, p);
        c.drawCircle(158, 372, 6f, p);
    }

    // =========================================================================
    //  TR (512..1024, 0..512): CONTINUOUS TORSO + ALL 17 STAGE OUTFITS!
    // =========================================================================

    private void paintTorsoAndOutfit(Canvas c, CharacterModel m, int skin, int outfit, int accent) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Bare skin / fur base across upper chest & midriff
        p.setShader(new LinearGradient(512, 0, 512, 512,
                lighten(skin, 0.05f), darken(skin, 0.92f), Shader.TileMode.CLAMP));
        c.drawRect(512, 0, 1024, 512, p);
        p.setShader(null);

        // Soft collarbone shadow
        p.setShader(new RadialGradient(768, 126, 55, 0x349A4C44, 0x009A4C44, Shader.TileMode.CLAMP));
        c.drawOval(new RectF(712, 104, 824, 148), p);
        p.setShader(null);

        int velBase = blend(outfit, 0xFF282040, (outfit == 0xFF121218) ? 0.55f : 0.14f);
        int velDark = darken(velBase, 0.68f);
        int velMid  = lighten(velBase, 0.14f);

        Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(3.5f);
        ink.setColor(0xFF0A0714);

        int o = m.outfitIdx;
        if (m.base == CharacterModel.BASE_DUCK && m.faceIdx != 18) {
            // Reworked Disco Duck: Honors custom feather skin & disco vest colors for crowd/player variants while keeping default Disco Duck exact golden-yellow + purple!
            boolean defDuckSkin = (m.skinIdx == 8);
            int dTop = defDuckSkin ? 0xFFFDE047 : lighten(skin, 0.14f);
            int dBot = defDuckSkin ? 0xFFE5A20C : darken(skin, 0.84f);
            int dBelly = defDuckSkin ? 0xFFFFFBE0 : blend(lighten(skin, 0.65f), 0xFFFFFFFF, 0.55f);
            boolean defDuckVest = (m.outfitColorIdx == 0 || m.outfitColorIdx == 7);
            int vTop = defDuckVest ? 0xFF7C3AED : lighten(outfit, 0.12f);
            int vBot = defDuckVest ? 0xFF3B0764 : darken(outfit, 0.48f);
            int vLapel = defDuckVest ? 0xFFFACC15 : lighten(accent, 0.25f);
            p.setShader(new LinearGradient(512, 0, 512, 512, dTop, dBot, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Soft fluffy duck chest & belly plumage
            p.setColor(dBelly);
            c.drawOval(new RectF(692, 130, 844, 468), p);
            // Funky open-front 70s disco vest wrapping sides & back with flashy trim!
            p.setShader(new LinearGradient(512, 86, 512, 392, vTop, vBot, Shader.TileMode.CLAMP));
            c.drawRect(512, 88, 706, 390, p);
            c.drawRect(830, 88, 1024, 390, p);
            p.setShader(null);
            // Disco vest lapels & shiny medallion on duck chest!
            p.setColor(vLapel);
            c.drawRect(698, 88, 712, 390, p);
            c.drawRect(824, 88, 838, 390, p);
            Paint chain = new Paint(Paint.ANTI_ALIAS_FLAG);
            chain.setStyle(Paint.Style.STROKE); chain.setStrokeWidth(5f); chain.setColor(vLapel);
            c.drawArc(new RectF(724, 72, 812, 198), 20f, 140f, false, chain);
            p.setColor(darken(vLapel, 0.88f)); c.drawCircle(768, 206, 20f, p);
            p.setColor(lighten(vLapel, 0.35f)); c.drawCircle(768, 206, 13f, p);
            return;
        }
        if (m.base == CharacterModel.BASE_BUNNY && m.faceIdx != 18) {
            // Reworked Pop Bunny: Honors custom fur skin & stage top color while keeping default Pop Bunny exact sakura-pink + hot-pink!
            boolean defBunSkin = (m.skinIdx == 6);
            int bTop = defBunSkin ? 0xFFF9C0D6 : lighten(skin, 0.14f);
            int bBot = defBunSkin ? 0xFFDF82A8 : darken(skin, 0.84f);
            boolean defBunTop = (m.outfitColorIdx == 0 || m.outfitColorIdx == 1);
            int tTop = defBunTop ? 0xFFFF3D9A : lighten(outfit, 0.14f);
            int tBot = defBunTop ? 0xFFBE185D : darken(outfit, 0.62f);
            p.setShader(new LinearGradient(512, 0, 512, 512, bTop, bBot, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Fluffy snowy-cream plush rabbit tummy oval!
            p.setColor(0xFFFFF8FA);
            c.drawOval(new RectF(696, 150, 840, 466), p);
            // Sparkling pop-idol cropped stage top (y=115..295) with crisp white trim & golden star emblem!
            p.setShader(new LinearGradient(512, 115, 512, 295, tTop, tBot, Shader.TileMode.CLAMP));
            c.drawRect(512, 128, 1024, 292, p);
            p.setShader(null);
            p.setColor(0xFFFFFFFF);
            c.drawRect(512, 124, 1024, 134, p);
            c.drawRect(512, 286, 1024, 296, p);
            drawMiniStar(c, 768f, 212f, 34f, 0xFFFDE047);
            return;
        }
        if (o == 0) {
            // 0: ICONIC PARIS POP SAILOR ROMPER (exact approved look!)
            drawSweetheartBodice(c, p, ink, velMid, velDark, 512);
            // Back sailor drape flap + front white double-striped X-collar!
            p.setColor(0xFFF8FAFC);
            c.drawRect(512, 76, 636, 158, p);
            c.drawRect(900, 76, 1024, 158, p);
            p.setColor(0xFF141624);
            c.drawRect(512, 134, 636, 141, p); c.drawRect(512, 147, 636, 152, p);
            c.drawRect(900, 134, 1024, 141, p); c.drawRect(900, 147, 1024, 152, p);
            Paint bw = new Paint(Paint.ANTI_ALIAS_FLAG);
            bw.setStyle(Paint.Style.STROKE);
            Paint bb = new Paint(Paint.ANTI_ALIAS_FLAG);
            bb.setStyle(Paint.Style.STROKE); bb.setColor(0xFF141624);
            for (int side = -1; side <= 1; side += 2) {
                float x0 = 768 - side * 116f, y0 = 66f;
                float x1 = 768 + side * 56f,  y1 = 178f;
                bw.setColor(0x403A1E24); bw.setStrokeWidth(32f); c.drawLine(x0, y0 + 5, x1, y1 + 5, bw);
                bw.setColor(0xFFFAFCFF); bw.setStrokeWidth(26f); c.drawLine(x0, y0, x1, y1, bw);
                bb.setStrokeWidth(3.2f);
                float dx = (y1 - y0), dy = -(x1 - x0);
                float len = (float) Math.hypot(dx, dy);
                dx = dx / len * 6.5f; dy = dy / len * 6.5f;
                c.drawLine(x0 + dx, y0 + dy, x1 + dx, y1 + dy, bb);
                c.drawLine(x0 - dx, y0 - dy, x1 - dx, y1 - dy, bb);
                bb.setStrokeWidth(2.0f);
                c.drawLine(x0 + dx * 2f, y0 + dy * 2f, x1 + dx * 2f, y1 + dy * 2f, bb);
                c.drawLine(x0 - dx * 2f, y0 - dy * 2f, x1 - dx * 2f, y1 - dy * 2f, bb);
            }
        } else if (o == 11) {
            // 11: PRISM MESH TOP (Unlockable — direct Cosmic Dance W70DODF.mp4 tribute!)
            // Neon cyan/magenta halter bralette + crisp white/rainbow diamond mesh overlay + bare midriff + high-waist shorts!
            p.setShader(new LinearGradient(680, 175, 856, 290, 0xFFFF2A85, 0xFF00F0FF, Shader.TileMode.CLAMP));
            c.drawRoundRect(new RectF(672, 180, 864, 286), 28, 28, p);
            p.setShader(null);
            // Crisp diamond fishnet lattice across chest & ribs (y=130..315)
            Paint meshP = new Paint(Paint.ANTI_ALIAS_FLAG);
            meshP.setStyle(Paint.Style.STROKE);
            meshP.setStrokeWidth(3.2f);
            meshP.setColor(0xEEFFF5FA);
            for (int d = -220; d <= 520; d += 22) {
                c.drawLine(512 + d, 130, 512 + d + 185, 315, meshP);
                c.drawLine(512 + d + 185, 130, 512 + d, 315, meshP);
            }
            // High-waist cyber-blue/obsidian shorts with hot neon belt at bottom (y=368..512)
            p.setShader(new LinearGradient(512, 368, 512, 512, velMid, velDark, Shader.TileMode.CLAMP));
            c.drawRect(512, 368, 1024, 512, p);
            p.setShader(null);
            p.setColor(0xFF00F0FF);
            c.drawRect(512, 362, 1024, 378, p);
            p.setColor(0xFFFF2A85);
            c.drawRect(738, 356, 798, 384, p);
        } else if (o == 12) {
            // 12: COSMIC STARLIGHT SUIT (Unlockable!)
            drawSweetheartBodice(c, p, ink, 0xFF2E1065, 0xFF0F0728, 512);
            // Diagonal glowing golden-cyan nebula comet sash & stars!
            Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
            glow.setStyle(Paint.Style.STROKE);
            glow.setStrokeWidth(18f);
            glow.setShader(new LinearGradient(640, 180, 900, 440, 0xFF00F0FF, 0xFFFFD84D, Shader.TileMode.CLAMP));
            c.drawLine(640, 195, 895, 435, glow);
            drawMiniStar(c, 730, 250, 16f, 0xFFFFE066);
            drawMiniStar(c, 818, 330, 13f, 0xFF38F6FF);
            drawMiniStar(c, 768, 395, 11f, 0xFFFF66CC);
        } else if (o == 1 || o == 2 || o == 6 || o == 15) {
            // Glam Bodysuits / Golden Goddess / Disco Halter / Royal Gala Gown
            int cTop = (o == 2) ? 0xFFFDE047 : velMid;
            int cBot = (o == 2) ? 0xFFB45309 : velDark;
            drawSweetheartBodice(c, p, ink, cTop, cBot, 512);
            // Metallic waist belt & sparkle diamonds
            p.setColor((o == 2 || o == 15) ? 0xFFFFD84D : 0xFFE2E8F0);
            c.drawRect(512, 336, 1024, 358, p);
            for (int k = 0; k < 14; k++) {
                float sx = 540 + (k * 37) % 450;
                float sy = 195 + (k * 53) % 270;
                drawMiniStar(c, sx, sy, 8f, 0xCCFFFFFF);
            }
            // Delicate halter / jewel straps
            Paint st = new Paint(Paint.ANTI_ALIAS_FLAG);
            st.setStyle(Paint.Style.STROKE); st.setStrokeWidth(10f);
            st.setColor((o == 2 || o == 15) ? 0xFFFFD84D : 0xFFE2E8F0);
            c.drawLine(724, 175, 756, 72, st);
            c.drawLine(812, 175, 780, 72, st);
        } else if (o == 3 || o == 10 || o == 16) {
            // Cropped Corset / Crop Top & Flares / Galaxy Crop Hoodie (exposed stylish midriff!)
            p.setShader(new LinearGradient(512, 145, 512, 305, velMid, velDark, Shader.TileMode.CLAMP));
            c.drawRect(512, 145, 1024, 305, p);
            p.setShader(null);
            if (o == 16) {
                // Galaxy chest stripe + hoodie drawstrings
                p.setShader(new LinearGradient(660, 210, 876, 250, 0xFF00F0FF, 0xFFFF2A85, Shader.TileMode.CLAMP));
                c.drawRect(512, 224, 1024, 248, p);
                p.setShader(null);
                p.setColor(0xFFFFFFFF);
                c.drawRect(746, 130, 754, 215, p);
                c.drawRect(782, 130, 790, 215, p);
            }
            // Low-rise bottoms waistband + silver buckle at bottom
            p.setColor(velDark);
            c.drawRect(512, 392, 1024, 512, p);
            p.setColor(0xFFE2E8F0);
            c.drawRect(744, 394, 792, 418, p);
        } else if (o == 14) {
            // 14: VELVET IDOL KIMONO (Unlockable!)
            p.setShader(new LinearGradient(512, 95, 512, 512, velMid, velDark, Shader.TileMode.CLAMP));
            c.drawRect(512, 95, 1024, 512, p);
            p.setShader(null);
            // Crisp diagonal white/gold kimono collar wrap
            Paint kw = new Paint(Paint.ANTI_ALIAS_FLAG);
            kw.setStyle(Paint.Style.STROKE); kw.setStrokeWidth(22f); kw.setColor(0xFFFFF8F0);
            c.drawLine(705, 86, 820, 255, kw);
            c.drawLine(831, 86, 738, 225, kw);
            // Rich gold Obi sash at waist
            p.setShader(new LinearGradient(512, 315, 512, 390, 0xFFFFD84D, 0xFFB45309, Shader.TileMode.CLAMP));
            c.drawRect(512, 318, 1024, 386, p);
            p.setShader(null);
            p.setColor(0xFFFF2A85);
            c.drawRect(512, 348, 1024, 360, p);
        } else if (o == 17) {
            // 17: WESTERN PLAID FLANNEL SHIRT (Buttoned-up collar right to neck + pearl snaps + chest flap pockets!)
            paintWesternPlaid(c, 512, 46, 1024, 424);

            // Pointed Western shoulder yokes (stitched V-seams across upper chest!)
            Paint seam = new Paint(Paint.ANTI_ALIAS_FLAG);
            seam.setStyle(Paint.Style.STROKE);
            seam.setStrokeWidth(3.2f);
            seam.setColor(0xCC1A0E0C);
            Path yokeL = new Path();
            yokeL.moveTo(644, 118); yokeL.quadTo(695, 162, 744, 136);
            c.drawPath(yokeL, seam);
            Path yokeR = new Path();
            yokeR.moveTo(892, 118); yokeR.quadTo(841, 162, 792, 136);
            c.drawPath(yokeR, seam);

            // Crisp small buttoned-up collar opening at base of neck + folded pointed plaid collar flaps!
            Path neckV = new Path();
            neckV.moveTo(748, 44); neckV.lineTo(788, 44); neckV.lineTo(768, 92); neckV.close();
            p.setColor(skin);
            c.drawPath(neckV, p);

            Path colL = new Path();
            colL.moveTo(768, 94); colL.lineTo(716, 62); colL.lineTo(732, 118); colL.close();
            Path colR = new Path();
            colR.moveTo(768, 94); colR.lineTo(820, 62); colR.lineTo(804, 118); colR.close();
            p.setColor(0xCC8A2614);
            c.drawPath(colL, p); c.drawPath(colR, p);
            c.drawPath(colL, ink); c.drawPath(colR, ink);

            // Center button placket + shiny pearl snap buttons!
            p.setColor(0x36140A08);
            c.drawRect(756, 94, 780, 420, p);
            c.drawLine(756, 94, 756, 420, seam);
            c.drawLine(780, 94, 780, 420, seam);
            for (int by = 122; by <= 398; by += 46) {
                p.setColor(0xFF2B2020); c.drawCircle(768, by, 7.2f, p);
                p.setColor(0xFFF4F6FA); c.drawCircle(768, by, 5.2f, p);
                p.setColor(0xFFFFFFFF); c.drawCircle(766, by - 1.5f, 2.0f, p);
            }

            // Two Western buttoned chest pockets with pointed flaps!
            for (int side = -1; side <= 1; side += 2) {
                float px = 768 + side * 66f;
                RectF pkt = new RectF(px - 32, 224, px + 32, 294);
                p.setColor(0x28000000);
                c.drawRect(pkt, p);
                c.drawRect(pkt, seam);
                Path flap = new Path();
                flap.moveTo(px - 32, 224); flap.lineTo(px + 32, 224);
                flap.lineTo(px + 32, 240); flap.lineTo(px, 254); flap.lineTo(px - 32, 240);
                flap.close();
                p.setColor(0x36140A08);
                c.drawPath(flap, p);
                c.drawPath(flap, seam);
                p.setColor(0xFFF4F6FA);
                c.drawCircle(px, 244, 4.5f, p);
            }

            // Classic leather belt + blue denim jeans waistband below (y=418..512)
            p.setColor(0xFF2A1810);
            c.drawRect(512, 418, 1024, 444, p);
            p.setColor(0xFFC8A860);
            c.drawRoundRect(new RectF(746, 416, 790, 446), 4, 4, p);
            p.setColor(0xFF2B4C7E);
            c.drawRect(512, 444, 1024, 512, p);
        } else if (o == 18) {
            // 18: CLASSIC SANTA VELVET SUIT (Rich crimson velvet coat, plush white fur trim, wide brown belt & antique brass buckle!)
            p.setShader(new LinearGradient(512, 40, 512, 370, 0xFFD61A28, 0xFF9E0E1B, Shader.TileMode.CLAMP));
            c.drawRect(512, 40, 1024, 410, p);
            p.setShader(null);

            // Soft white fur collar trim at top of coat
            p.setColor(0xFFFDFBF7);
            c.drawRect(512, 40, 1024, 88, p);

            // Subtle dark coat center seam + antique dark brass buttons
            Paint seam = new Paint(Paint.ANTI_ALIAS_FLAG);
            seam.setStyle(Paint.Style.STROKE); seam.setStrokeWidth(3f); seam.setColor(0x7038060A);
            c.drawLine(768, 88, 768, 360, seam);
            for (int by : new int[]{142, 204, 336}) {
                p.setColor(0xFF2C1E18); c.drawCircle(768, by, 8.5f, p);
                p.setColor(0xFF8C7250); c.drawCircle(766, by - 2, 4.0f, p);
            }

            // Wide dark espresso-brown leather belt + big brass buckle
            p.setShader(new LinearGradient(512, 250, 512, 312, 0xFF4B2B1A, 0xFF28150C, Shader.TileMode.CLAMP));
            c.drawRect(512, 252, 1024, 310, p);
            p.setShader(null);
            // Red belt loop to the right of buckle
            p.setColor(0xFFB81220);
            c.drawRect(822, 248, 842, 314, p);
            // Antique bronze/gold rectangular belt buckle!
            Paint bk = new Paint(Paint.ANTI_ALIAS_FLAG);
            bk.setStyle(Paint.Style.STROKE); bk.setStrokeWidth(11f); bk.setColor(0xFFC49A52);
            c.drawRoundRect(new RectF(734, 246, 802, 316), 8, 8, bk);
            bk.setStrokeWidth(3f); bk.setColor(0xFF4A3214);
            c.drawRoundRect(new RectF(734, 246, 802, 316), 8, 8, bk);

            // Seamless crimson velvet below belt right down to plush white hem (no double white stripe!)
            p.setShader(new LinearGradient(512, 310, 512, 446, 0xFFBF1220, 0xFF960C18, Shader.TileMode.CLAMP));
            c.drawRect(512, 310, 1024, 446, p);
            p.setShader(null);
            // Plush snow-white fluffy fur coat hem (y=446..512)!
            p.setShader(new LinearGradient(512, 446, 512, 512, 0xFFFFFFFF, 0xFFE5DFD5, Shader.TileMode.CLAMP));
            c.drawRect(512, 446, 1024, 512, p);
            p.setShader(null);
        } else if (o == 19) {
            // 19: TRADITIONAL WHITE KARATE GI + HEAVY BLACK BELT
            p.setShader(new LinearGradient(512, 46, 512, 512, 0xFFFBF9F4, 0xFFDDD8CE, Shader.TileMode.CLAMP));
            c.drawRect(512, 46, 1024, 512, p);
            p.setShader(null);

            // Subtle crisp cotton gi folds
            Paint fold = new Paint(Paint.ANTI_ALIAS_FLAG);
            fold.setStyle(Paint.Style.STROKE); fold.setStrokeWidth(3.5f); fold.setColor(0x459A9284);
            c.drawLine(670, 175, 738, 310, fold);
            c.drawLine(866, 175, 798, 310, fold);

            // Small V-neck skin & white t-shirt undershirt peek at collar
            Path vNeck = new Path();
            vNeck.moveTo(724, 46); vNeck.lineTo(812, 46); vNeck.lineTo(768, 134); vNeck.close();
            p.setColor(skin);
            c.drawPath(vNeck, p);
            Path tee = new Path();
            tee.moveTo(732, 84); tee.quadTo(768, 102, 804, 84); tee.lineTo(768, 138); tee.close();
            p.setColor(0xFFECEAE4);
            c.drawPath(tee, p);

            // Thick ribbed overlapping diagonal Karate Gi lapels (left-over-right traditional wrap!)
            Paint lapel = new Paint(Paint.ANTI_ALIAS_FLAG);
            lapel.setStyle(Paint.Style.STROKE); lapel.setStrokeWidth(26f); lapel.setColor(0xFFF6F4EE);
            c.drawLine(814, 54, 718, 250, lapel);
            c.drawLine(722, 54, 822, 312, lapel);
            // Crisp dark lapel stitching & shadow border
            Paint lStitch = new Paint(Paint.ANTI_ALIAS_FLAG);
            lStitch.setStyle(Paint.Style.STROKE); lStitch.setStrokeWidth(3.5f); lStitch.setColor(0x887C756A);
            c.drawLine(710, 54, 810, 312, lStitch);
            c.drawLine(734, 54, 834, 312, lStitch);
            c.drawLine(802, 54, 710, 240, lStitch);

            // HEAVY JET-BLACK KARATE BELT wrapped tightly around the waist (y=314..372)!
            p.setShader(new LinearGradient(512, 314, 512, 372, 0xFF22222A, 0xFF0A0A10, Shader.TileMode.CLAMP));
            c.drawRect(512, 314, 1024, 372, p);
            p.setShader(null);
            // Woven black-belt horizontal stitch rows + central knot
            Paint bStitch = new Paint(Paint.ANTI_ALIAS_FLAG);
            bStitch.setStyle(Paint.Style.STROKE); bStitch.setStrokeWidth(2.2f); bStitch.setColor(0x4594A3B8);
            for (int sy = 326; sy <= 362; sy += 12) c.drawLine(512, sy, 1024, sy, bStitch);
            p.setColor(0xFF14141C);
            c.drawRoundRect(new RectF(742, 308, 794, 378), 10, 10, p);
            c.drawRoundRect(new RectF(742, 308, 794, 378), 10, 10, bStitch);
        } else if (o == 20) {
            // 20: SHINING MEDIEVAL PLATE ARMOR + CHAINMAIL COIF NECK + ROYAL HERALDIC SURCOAT TABARD!
            // Dark steel chainmail coif protecting the neck (y=0..56 — zero bare skin gap under helmet!)
            p.setShader(new LinearGradient(512, 0, 1024, 56, 0xFF334155, 0xFF64748B, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 56, p);
            p.setShader(null);
            // Polished brushed silver-steel breastplate (y=46..326)
            p.setShader(new LinearGradient(512, 46, 1024, 326,
                    new int[]{0xFF64748B, 0xFFF1F5F9, 0xFFCBD5E1, 0xFF475569},
                    new float[]{0f, 0.42f, 0.65f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(512, 46, 1024, 326, p);
            p.setShader(null);

            // Central royal cobalt/crimson heraldic surcoat panel + gleaming gold knight cross crest!
            int tabCol = blend(outfit, 0xFF1D4ED8, 0.35f);
            p.setShader(new LinearGradient(702, 110, 834, 512, lighten(tabCol, 0.14f), darken(tabCol, 0.65f), Shader.TileMode.CLAMP));
            c.drawRect(706, 118, 830, 512, p);
            p.setShader(null);
            // Gold armored gorget collar & chest crest cross
            p.setColor(0xFFFACC15);
            c.drawRect(512, 54, 1024, 84, p);
            c.drawRect(758, 146, 778, 266, p);
            c.drawRect(722, 182, 814, 202, p);
            // Riveted steel armor seam lines
            Paint riv = new Paint(Paint.ANTI_ALIAS_FLAG);
            riv.setStyle(Paint.Style.STROKE); riv.setStrokeWidth(4f); riv.setColor(0xFF334155);
            c.drawLine(706, 118, 706, 512, riv);
            c.drawLine(830, 118, 830, 512, riv);
            c.drawLine(512, 232, 706, 232, riv);
            c.drawLine(830, 232, 1024, 232, riv);

            // Dark medieval leather sword belt + antique gold buckle (y=314..358)
            p.setColor(0xFF3B2214);
            c.drawRect(512, 314, 1024, 358, p);
            Paint bk = new Paint(Paint.ANTI_ALIAS_FLAG);
            bk.setStyle(Paint.Style.STROKE); bk.setStrokeWidth(9f); bk.setColor(0xFFFACC15);
            c.drawRoundRect(new RectF(742, 310, 794, 362), 6, 6, bk);

            // Steel armored skirt plates beside the central royal tabard (y=358..512)
            p.setShader(new LinearGradient(512, 358, 512, 512, 0xFFCBD5E1, 0xFF475569, Shader.TileMode.CLAMP));
            c.drawRect(512, 358, 706, 512, p);
            c.drawRect(830, 358, 1024, 512, p);
            p.setShader(null);
            p.setColor(0xFFFACC15);
            c.drawRect(512, 492, 1024, 506, p);
        } else if (o == 21) {
            // 21: FUTURE SCIFI GIRL NEON GRID CATSUIT (Glossy obsidian suit + high cyber collar + ice-cyan glowing circuit lines!)
            p.setShader(new LinearGradient(512, 26, 1024, 512,
                    new int[]{0xFF0A0D16, 0xFF1E293B, 0xFF0E1320, 0xFF070A12},
                    new float[]{0f, 0.36f, 0.68f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(512, 26, 1024, 512, p);
            p.setShader(null);

            p.setColor(0x2838BDF8);
            c.drawRect(512, 250, 1024, 340, p);

            Paint glowHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
            glowHalo.setStyle(Paint.Style.STROKE); glowHalo.setStrokeCap(Paint.Cap.ROUND);
            glowHalo.setColor(0x8800F0FF); glowHalo.setStrokeWidth(15f);
            Paint glowCore = new Paint(Paint.ANTI_ALIAS_FLAG);
            glowCore.setStyle(Paint.Style.STROKE); glowCore.setStrokeCap(Paint.Cap.ROUND);
            glowCore.setColor(0xFFE8FDFF); glowCore.setStrokeWidth(6.5f);

            c.drawLine(512, 54, 1024, 54, glowHalo);
            c.drawLine(512, 54, 1024, 54, glowCore);
            Path frontCirc = new Path();
            frontCirc.moveTo(682, 92); frontCirc.lineTo(724, 215); frontCirc.lineTo(724, 355);
            frontCirc.moveTo(854, 92); frontCirc.lineTo(812, 215); frontCirc.lineTo(812, 355);
            frontCirc.moveTo(548, 128); frontCirc.lineTo(596, 250); frontCirc.lineTo(596, 355);
            frontCirc.moveTo(988, 128); frontCirc.lineTo(940, 250); frontCirc.lineTo(940, 355);
            frontCirc.moveTo(512, 355); frontCirc.lineTo(1024, 355);
            c.drawPath(frontCirc, glowHalo);
            c.drawPath(frontCirc, glowCore);
            p.setColor(0xFF00F0FF);
            c.drawCircle(768, 355, 16f, p);
            p.setColor(0xFFFFFFFF);
            c.drawCircle(768, 355, 8f, p);
        } else if (o == 22) {
            // 22: BEDSHEET GHOST COSTUME (Crisp draped white cotton bedsheet with soft vertical drapery folds!)
            p.setShader(new LinearGradient(512, 0, 1024, 512, 0xFFFAF9F6, 0xFFDCE2EC, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            Paint fold = new Paint(Paint.ANTI_ALIAS_FLAG);
            fold.setStyle(Paint.Style.STROKE);
            for (int x = 528; x <= 1008; x += 38) {
                fold.setColor(0x367A86A0); fold.setStrokeWidth(14f);
                c.drawLine(x, 0, x, 512, fold);
                fold.setColor(0x66FFFFFF); fold.setStrokeWidth(6f);
                c.drawLine(x + 9, 0, x + 9, 512, fold);
            }
        } else if (o == 23) {
            // 23: ANCIENT MUMMY BANDAGES (Head-to-toe crisscrossed aged tomb linen wraps!)
            paintBandageStrips(c, 512, 0, 1024, 512, 32);
        } else if (o == 24) {
            // 24: RIPPED WEREWOLF LUMBERJACK SHIRT (Red/black plaid torn wide open down chest showing shaggy dark wolf fur!)
            paintWesternPlaid(c, 512, 46, 1024, 430);
            // Jagged shredded chest tear exposing lush shaggy charcoal & silver wolf chest fur (NO flat oval!)
            Path tear = new Path();
            tear.moveTo(706, 46); tear.lineTo(830, 46);
            tear.lineTo(848, 132); tear.lineTo(816, 188); tear.lineTo(844, 268); tear.lineTo(804, 362);
            tear.lineTo(768, 404); tear.lineTo(732, 362); tear.lineTo(692, 268); tear.lineTo(720, 188); tear.lineTo(688, 132);
            tear.close();
            p.setShader(new LinearGradient(688, 46, 848, 404, 0xFF343A4A, 0xFF141720, Shader.TileMode.CLAMP));
            c.drawPath(tear, p);
            p.setShader(null);
            // Layered shaggy chest fur strokes & muscular wolf chest contour!
            Paint wf = new Paint(Paint.ANTI_ALIAS_FLAG);
            wf.setStyle(Paint.Style.STROKE); wf.setStrokeCap(Paint.Cap.ROUND);
            for (int fy = 78; fy < 370; fy += 22) {
                for (int fx = 716; fx <= 820; fx += 18) {
                    wf.setStrokeWidth(5.5f);
                    wf.setColor(((fx + fy) % 3 == 0) ? 0xAA6A7388 : 0xCC1E222E);
                    c.drawLine(fx, fy, fx + ((fx < 768) ? -8 : 8), fy + 22, wf);
                }
            }
            // Crisp dark ragged tear outline along flannel edges
            wf.setColor(0xDD1A0808); wf.setStrokeWidth(4.5f);
            c.drawPath(tear, wf);
            // Shredded denim waist below
            p.setColor(0xFF23395B);
            c.drawRect(512, 428, 1024, 512, p);
        } else if (o == 25) {
            // 25: SWOLE GUY MR. OLYMPIA (Oiled glossy bronze torso, HIGH squared-off athletic pec shelves, shredded 6-pack abs & posing trunks #03!)
            int br = blend(skin, 0xFF7A4424, 0.55f);
            p.setShader(new LinearGradient(512, 0, 512, 412, lighten(br, 0.16f), darken(br, 0.72f), Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 412, p);
            p.setShader(null);

            // HIGH, WIDE, SQUARED-OFF ATHLETIC PEC SHELVES (y=102..182 — right under collarbones, NOT sagging down on stomach!)
            Paint mInk = new Paint(Paint.ANTI_ALIAS_FLAG);
            mInk.setStyle(Paint.Style.STROKE); mInk.setStrokeCap(Paint.Cap.ROUND);
            mInk.setColor(0xA8261006); mInk.setStrokeWidth(6.5f);
            for (int side = -1; side <= 1; side += 2) {
                float px = 768 + side * 66f;
                p.setShader(new RadialGradient(px, 134, 62, 0x62FFE4C4, 0x00FFE4C4, Shader.TileMode.CLAMP));
                c.drawRoundRect(new RectF(px - 60, 102, px + 60, 178), 18, 18, p);
                p.setShader(null);
                // Crisp squared lower-pec shelf line & upper collarbone bevel!
                Path pecLine = new Path();
                pecLine.moveTo(768 + side * 8, 174);
                pecLine.lineTo(768 + side * 116, 168);
                pecLine.quadTo(768 + side * 128, 142, 768 + side * 122, 114);
                c.drawPath(pecLine, mInk);
            }
            // Center sternum cleavage + raised shredded 6-pack abs & serrated obliques (y=198..380)!
            c.drawLine(768, 110, 768, 386, mInk);
            mInk.setStrokeWidth(5.0f);
            for (int row = 0; row < 3; row++) {
                float ay = 202 + row * 54;
                for (int side = -1; side <= 1; side += 2) {
                    float ax = 768 + side * 32f;
                    p.setShader(new RadialGradient(ax, ay + 18, 30, 0x4CFFE0BE, 0x00FFE0BE, Shader.TileMode.CLAMP));
                    c.drawRoundRect(new RectF(ax - 26, ay, ax + 26, ay + 42), 10, 10, p);
                    p.setShader(null);
                    c.drawRoundRect(new RectF(ax - 26, ay, ax + 26, ay + 42), 10, 10, mInk);
                }
            }
            // Serratus / oblique muscle ribs on sides of torso
            mInk.setStrokeWidth(3.5f);
            for (int side = -1; side <= 1; side += 2) {
                for (int r = 0; r < 3; r++) {
                    c.drawLine(768 + side * 74, 214 + r * 32, 768 + side * 108, 232 + r * 32, mInk);
                }
            }
            // Metallic royal-purple Mr. Olympia Posing Trunks + iconic white Competitor Tag "#03" on hip!
            p.setShader(new LinearGradient(512, 412, 1024, 512, 0xFF4C1D95, 0xFF9333EA, Shader.TileMode.CLAMP));
            c.drawRect(512, 412, 1024, 512, p);
            p.setShader(null);
            p.setColor(0xFFFACC15);
            c.drawRect(512, 410, 1024, 420, p);
            p.setColor(0xFFFFFFFF);
            c.drawRect(822, 424, 872, 458, p);
            p.setColor(0xFF111827);
            p.setTextSize(24f); p.setTextAlign(Paint.Align.CENTER);
            c.drawText("03", 847, 450, p);
        } else if (o == 26) {
            // 26: DUDER PLUSH BATHROBE (Rich cozy mocha-taupe terrycloth robe with thick shawl lapels, deep pockets, relaxed white V-neck tee & plaid shorts!)
            p.setShader(new LinearGradient(512, 42, 1024, 512, 0xFF8E7462, 0xFF6B5546, Shader.TileMode.CLAMP));
            c.drawRect(512, 42, 1024, 512, p);
            p.setShader(null);

            // Subtle plush terrycloth vertical robe drapery & big cozy hip pockets!
            Paint rFold = new Paint(Paint.ANTI_ALIAS_FLAG);
            rFold.setStyle(Paint.Style.STROKE); rFold.setStrokeWidth(4f); rFold.setColor(0x403D2B20);
            c.drawRect(634, 304, 704, 386, rFold);
            c.drawRect(832, 304, 902, 386, rFold);

            // Relaxed open white V-neck t-shirt down center front
            Path tee = new Path();
            tee.moveTo(714, 44); tee.lineTo(822, 44); tee.lineTo(808, 404); tee.lineTo(728, 404); tee.close();
            p.setShader(new LinearGradient(714, 44, 822, 404, 0xFFF7F5F0, 0xFFDCD9D0, Shader.TileMode.CLAMP));
            c.drawPath(tee, p);
            p.setShader(null);
            // Casual V-neck skin opening at upper chest
            Path vSkin = new Path();
            vSkin.moveTo(740, 44); vSkin.lineTo(796, 44); vSkin.lineTo(768, 122); vSkin.close();
            p.setColor(skin);
            c.drawPath(vSkin, p);

            // Wide plush folded terrycloth shawl collar lapels framing the tee!
            Paint lapel = new Paint(Paint.ANTI_ALIAS_FLAG);
            lapel.setStyle(Paint.Style.STROKE); lapel.setStrokeWidth(36f); lapel.setColor(0xFF9F8471);
            c.drawLine(702, 48, 722, 412, lapel);
            c.drawLine(834, 48, 814, 412, lapel);
            Paint lEdge = new Paint(Paint.ANTI_ALIAS_FLAG);
            lEdge.setStyle(Paint.Style.STROKE); lEdge.setStrokeWidth(4f); lEdge.setColor(0xAA423127);
            c.drawLine(720, 48, 740, 412, lEdge);
            c.drawLine(816, 48, 796, 412, lEdge);

            // Relaxed green-and-charcoal plaid pajama shorts waistband at bottom center (y=404..512)!
            p.setColor(0xFF425C4F);
            c.drawRect(718, 404, 818, 512, p);
            p.setColor(0x701A2420);
            for (int x = 718; x < 818; x += 18) c.drawRect(x, 404, x + 8, 512, p);
            for (int y = 404; y < 512; y += 18) c.drawRect(718, y, 818, y + 8, p);
        } else if (o == 27) {
            // 27: CLASSIC MALE NAVY SAILOR DRESS WHITES (Crisp white jumper, navy-blue sailor collar with white stripes & black neckerchief!)
            p.setShader(new LinearGradient(512, 46, 512, 512, 0xFFFFFFFF, 0xFFE2E8F0, Shader.TileMode.CLAMP));
            c.drawRect(512, 46, 1024, 512, p);
            p.setShader(null);
            // Back square navy-blue sailor collar flap (wraps around sides of UV x=512..650 and x=886..1024)
            p.setColor(0xFF10244E);
            c.drawRect(512, 54, 660, 178, p);
            c.drawRect(876, 54, 1024, 178, p);
            p.setColor(0xFFFFFFFF);
            c.drawRect(512, 152, 660, 159, p); c.drawRect(512, 165, 660, 171, p);
            c.drawRect(876, 152, 1024, 159, p); c.drawRect(876, 165, 1024, 171, p);
            // Front deep V-collar with navy trim + classic knotted black sailor neckerchief!
            Path vSkin = new Path();
            vSkin.moveTo(736, 46); vSkin.lineTo(800, 46); vSkin.lineTo(768, 134); vSkin.close();
            p.setColor(skin);
            c.drawPath(vSkin, p);
            Paint colP = new Paint(Paint.ANTI_ALIAS_FLAG);
            colP.setStyle(Paint.Style.STROKE); colP.setStrokeWidth(26f); colP.setColor(0xFF10244E);
            c.drawLine(722, 52, 768, 162, colP);
            c.drawLine(814, 52, 768, 162, colP);
            // Black silk neckerchief knot & hanging tails
            p.setColor(0xFF12141E);
            c.drawRoundRect(new RectF(752, 148, 784, 176), 6, 6, p);
            Path tieL = new Path(); tieL.moveTo(760, 172); tieL.lineTo(740, 260); tieL.lineTo(762, 256); tieL.close();
            Path tieR = new Path(); tieR.moveTo(776, 172); tieR.lineTo(796, 260); tieR.lineTo(774, 256); tieR.close();
            c.drawPath(tieL, p); c.drawPath(tieR, p);
            // Navy anchor chest pocket badge & blue waist trim
            p.setColor(0xFF10244E);
            c.drawRect(806, 210, 846, 248, p);
            p.setColor(0xFFFACC15);
            c.drawCircle(826, 229, 8f, p);
            p.setColor(0xFF10244E);
            c.drawRect(512, 398, 1024, 412, p);
        } else if (o == 28) {
            // 28: DAN SLEEVELESS DARK BROWN CUT-OFF MUSCLE TEE
            p.setShader(new LinearGradient(512, 54, 1024, 424, 0xFF3E2922, 0xFF231612, Shader.TileMode.CLAMP));
            c.drawRect(512, 54, 1024, 424, p);
            p.setShader(null);
            // Crew-neck ribbed collar + casual fabric fold lines
            Paint collar = new Paint(Paint.ANTI_ALIAS_FLAG);
            collar.setStyle(Paint.Style.STROKE); collar.setStrokeWidth(14f); collar.setColor(0xFF2B1C17);
            c.drawArc(new RectF(718, 32, 818, 114), 10, 160, false, collar);
            // Bare neck above crew collar
            p.setColor(skin);
            c.drawOval(new RectF(726, 20, 810, 96), p);
            // Classic blue denim waistband + belt below (y=424..512)
            p.setColor(0xFF1E120C);
            c.drawRect(512, 422, 1024, 446, p);
            p.setColor(0xFFC8A860);
            c.drawRoundRect(new RectF(746, 420, 790, 448), 4, 4, p);
            p.setColor(0xFF2B4C7E);
            c.drawRect(512, 446, 1024, 512, p);
        } else if (o == 29) {
            // 29: ARCANE WIZARD ROBES
            p.setShader(new LinearGradient(512, 40, 1024, 512, 0xFFA69888, 0xFF6B6056, Shader.TileMode.CLAMP));
            c.drawRect(512, 40, 1024, 512, p);
            p.setShader(null);

            // Pleated dark silver-slate inner tunic showing down the front V!
            Path inner = new Path();
            inner.moveTo(708, 44); inner.lineTo(828, 44); inner.lineTo(848, 512); inner.lineTo(688, 512); inner.close();
            p.setShader(new LinearGradient(688, 44, 848, 512, 0xFF70757E, 0xFF3E424A, Shader.TileMode.CLAMP));
            c.drawPath(inner, p);
            p.setShader(null);
            // Crisp vertical pleated tunic folds
            Paint pl = new Paint(Paint.ANTI_ALIAS_FLAG);
            pl.setStyle(Paint.Style.STROKE); pl.setStrokeWidth(4f); pl.setColor(0x55181C22);
            for (int x = 716; x <= 820; x += 20) c.drawLine(x, 60, x, 512, pl);

            // Wide draped stone-taupe wizard cloak lapels on either side
            Paint lp = new Paint(Paint.ANTI_ALIAS_FLAG);
            lp.setStyle(Paint.Style.STROKE); lp.setStrokeWidth(34f); lp.setColor(0xFFB5A898);
            c.drawLine(696, 52, 678, 512, lp);
            c.drawLine(840, 52, 858, 512, lp);

            // Iconic crossed weathered brown leather Wizard Belts & silver buckle
            Paint bP = new Paint(Paint.ANTI_ALIAS_FLAG);
            bP.setStyle(Paint.Style.STROKE); bP.setStrokeWidth(26f); bP.setColor(0xFF5A3822);
            c.drawLine(680, 294, 856, 336, bP);
            c.drawLine(680, 344, 856, 306, bP);
            Paint bk = new Paint(Paint.ANTI_ALIAS_FLAG);
            bk.setStyle(Paint.Style.STROKE); bk.setStrokeWidth(7f); bk.setColor(0xFFD4D8E0);
            c.drawRoundRect(new RectF(746, 292, 790, 332), 6, 6, bk);
        } else if (o == 30) {
            // 30: SASQUATCH SHAGGY FULL-BODY BIGFOOT FUR
            paintShaggyFur(c, 512, 0, 1024, 512);
            // Subtle darker muscular chest shading beneath thick shaggy fur
            p.setShader(new RadialGradient(724, 185, 58, 0x368A7A68, 0x008A7A68, Shader.TileMode.CLAMP));
            c.drawCircle(724, 185, 58, p);
            p.setShader(new RadialGradient(812, 185, 58, 0x368A7A68, 0x008A7A68, Shader.TileMode.CLAMP));
            c.drawCircle(812, 185, 58, p);
            p.setShader(null);
        } else if (o == 31) {
            // 31: BLACK SHINOBI NINJA GI
            p.setShader(new LinearGradient(512, 0, 1024, 512, 0xFF1C202B, 0xFF0A0C12, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Subtle fabric cowl folds around the neck (y=0..72) blending hood right into kimono collar!
            Paint nFold = new Paint(Paint.ANTI_ALIAS_FLAG);
            nFold.setStyle(Paint.Style.STROKE); nFold.setStrokeWidth(4.5f); nFold.setColor(0x454B5568);
            c.drawArc(new RectF(692, 10, 844, 62), 18, 144, false, nFold);
            c.drawArc(new RectF(680, 30, 856, 86), 18, 144, false, nFold);
            // Crisp diagonal overlapping shinobi V-lapels + subtle cloth crease highlights
            Paint lap = new Paint(Paint.ANTI_ALIAS_FLAG);
            lap.setStyle(Paint.Style.STROKE); lap.setStrokeWidth(22f); lap.setColor(0xFF141822);
            c.drawLine(722, 48, 820, 300, lap);
            c.drawLine(814, 48, 720, 236, lap);
            Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
            edge.setStyle(Paint.Style.STROKE); edge.setStrokeWidth(3.5f); edge.setColor(0x66546078);
            c.drawLine(712, 48, 810, 300, edge);
            c.drawLine(732, 48, 830, 300, edge);
            c.drawLine(804, 48, 712, 230, edge);
            // Matte stealth shinobi waist sash
            p.setColor(0xFF080A10);
            c.drawRect(512, 316, 1024, 372, p);
            c.drawLine(512, 318, 1024, 318, edge);
            c.drawLine(512, 370, 1024, 370, edge);
        } else if (o == 32) {
            // 32: MARTIAN ALIEN SKIN
            paintAlienSkin(c, 512, 0, 1024, 512);
            Paint rib = new Paint(Paint.ANTI_ALIAS_FLAG);
            rib.setStyle(Paint.Style.STROKE); rib.setStrokeWidth(5.5f); rib.setColor(0x66222E20);
            // Sculpted alien collarbones & ribcage contours
            c.drawLine(704, 118, 764, 134, rib);
            c.drawLine(832, 118, 772, 134, rib);
            c.drawArc(new RectF(692, 160, 768, 224), 10, 160, false, rib);
            c.drawArc(new RectF(768, 160, 844, 224), 10, 160, false, rib);
            rib.setStrokeWidth(4f);
            for (int r = 0; r < 3; r++) {
                float ry = 248 + r * 28f;
                c.drawArc(new RectF(700, ry, 764, ry + 26), 15, 130, false, rib);
                c.drawArc(new RectF(772, ry, 836, ry + 26), 35, 130, false, rib);
            }
        } else if (o == 33) {
            // 33: GRIDIRON #54 FOOTBALL JERSEY
            p.setShader(new LinearGradient(512, 56, 1024, 430, 0xFFDC1E2C, 0xFFA6121E, Shader.TileMode.CLAMP));
            c.drawRect(512, 56, 1024, 430, p);
            p.setShader(null);
            // Subtle athletic jersey mesh dots
            p.setColor(0x24000000);
            for (int y = 68; y < 420; y += 16) {
                for (int x = 524; x < 1012; x += 16) c.drawCircle(x, y, 2.2f, p);
            }
            // Crisp black & white athletic V-neck collar
            Paint vc = new Paint(Paint.ANTI_ALIAS_FLAG);
            vc.setStyle(Paint.Style.STROKE); vc.setStrokeWidth(16f); vc.setColor(0xFF14161D);
            c.drawLine(722, 56, 768, 126, vc);
            c.drawLine(814, 56, 768, 126, vc);
            vc.setStrokeWidth(6f); vc.setColor(0xFFF8FAFC);
            c.drawLine(728, 56, 768, 118, vc);
            c.drawLine(808, 56, 768, 118, vc);
            // Bold White Block Jersey Number "54" with charcoal outline centered cleanly on chest (ZERO weird shoulder text, ZERO team logos!)
            Paint num = new Paint(Paint.ANTI_ALIAS_FLAG);
            num.setTextAlign(Paint.Align.CENTER);
            num.setFakeBoldText(true);
            num.setTextSize(144f);
            num.setStyle(Paint.Style.STROKE);
            num.setStrokeWidth(16f);
            num.setColor(0xFF181B22);
            c.drawText("54", 768, 298, num);
            num.setStyle(Paint.Style.FILL);
            num.setColor(0xFFF8FAFC);
            c.drawText("54", 768, 298, num);
            // Pewter-grey football pant waistband & dark belt below (y=430..512)
            p.setColor(0xFF6B655E);
            c.drawRect(512, 430, 1024, 512, p);
            p.setColor(0xFF161820);
            c.drawRect(512, 426, 1024, 444, p);
        } else if (o == 34) {
            // 34: SKATEBOARDER HEATHER-GREY GRAPHIC TEE
            p.setShader(new LinearGradient(512, 54, 1024, 428, 0xFFB0B6C0, 0xFF7E8591, Shader.TileMode.CLAMP));
            c.drawRect(512, 54, 1024, 428, p);
            p.setShader(null);
            // Subtle heather-knit fleck texture
            p.setColor(0x20181C24);
            for (int y = 64; y < 420; y += 14) {
                for (int x = 520; x < 1014; x += 22) c.drawRect(x + (y % 28 == 0 ? 6 : 0), y, x + 8, y + 3, p);
            }
            // Ribbed crew-neck collar + bare neck above
            Paint col = new Paint(Paint.ANTI_ALIAS_FLAG);
            col.setStyle(Paint.Style.STROKE); col.setStrokeWidth(14f); col.setColor(0xFF6E7480);
            c.drawArc(new RectF(718, 34, 818, 114), 10, 160, false, col);
            p.setColor(skin);
            c.drawOval(new RectF(726, 18, 810, 96), p);
            // Cool stylized dark charcoal abstract skate graphic across chest (zero brand logos!)
            p.setColor(0xCC282D38);
            c.drawRoundRect(new RectF(706, 166, 830, 290), 18, 18, p);
            Paint gr = new Paint(Paint.ANTI_ALIAS_FLAG);
            gr.setStyle(Paint.Style.STROKE); gr.setStrokeWidth(10f); gr.setColor(0xFFD8DEE8);
            c.drawArc(new RectF(726, 188, 810, 268), 200, 170, false, gr);
            c.drawLine(724, 256, 812, 206, gr);
            // Baggy black skate shorts waistband below (y=428..512)
            p.setColor(0xFF14161D);
            c.drawRect(512, 428, 1024, 512, p);
        } else if (o == 35) {
            // 35: INFLATABLE HOT DOG COSTUME ATLAS (x = 512..1024, y = 0..512):
            //   - Left Band (512..640): Toasted Golden-Orange Bun + Creamy Sliced Inner Bun Edge
            //   - Center Band (640..896): Glossy Bright Red Frankfurter Sausage + Chunky Wavy Yellow Mustard Zig-Zag!
            //   - Right Band (896..1024): Chunky Diced Green Relish Seam + Toasted Golden-Orange Bun!
            p.setShader(new LinearGradient(512, 0, 624, 0, 0xFFD96E2C, 0xFFF79C56, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 624, 512, p);
            p.setShader(null);
            // Creamy beige sliced inner bun strip right next to the sausage (x=612..640)
            p.setColor(0xFFEDE0C4);
            c.drawRect(612, 0, 640, 512, p);

            // Bright Glossy Red Frankfurter Sausage Center (x=640..896)
            p.setShader(new LinearGradient(640, 0, 896, 0,
                    new int[]{0xFFC81D1A, 0xFFF23F36, 0xFFE32B24, 0xFFB81816},
                    new float[]{0f, 0.35f, 0.70f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(640, 0, 896, 512, p);
            p.setShader(null);

            // Iconic Chunky Wavy Golden-Yellow Mustard Zig-Zag running down the entire front of the red sausage!
            Path mustard = new Path();
            float mx = 768f;
            mustard.moveTo(mx + 22f, 76f);
            float[] mY = {112f, 152f, 192f, 232f, 272f, 312f, 352f, 392f, 434f, 466f};
            float[] mX = {-48f, 48f, -52f, 52f, -54f, 54f, -52f, 50f, -40f, 16f};
            for (int k = 0; k < mY.length; k++) {
                float prevY = (k == 0) ? 76f : mY[k - 1];
                float prevX = (k == 0) ? 22f : mX[k - 1];
                mustard.cubicTo(mx + prevX, (prevY + mY[k]) * 0.5f,
                        mx + mX[k], (prevY + mY[k]) * 0.5f,
                        mx + mX[k], mY[k]);
            }
            Paint mp = new Paint(Paint.ANTI_ALIAS_FLAG);
            mp.setStyle(Paint.Style.STROKE);
            mp.setStrokeCap(Paint.Cap.ROUND);
            mp.setStrokeJoin(Paint.Join.ROUND);
            mp.setStrokeWidth(34f); mp.setColor(0xFFC2820A);
            c.drawPath(mustard, mp);
            mp.setStrokeWidth(26f); mp.setColor(0xFFF6C62A);
            c.drawPath(mustard, mp);
            mp.setStrokeWidth(8f); mp.setColor(0xCCFFF6BE);
            c.save(); c.translate(-4f, -3f); c.drawPath(mustard, mp); c.restore();

            // Right Band (896..1024): Chunky Diced Green Pickle Relish Seam (896..944) + Toasted Golden Bun (944..1024)!
            p.setColor(0xFF2E6B24);
            c.drawRect(896, 0, 944, 512, p);
            for (int ry = 10; ry < 502; ry += 22) {
                p.setColor((ry % 44 == 0) ? 0xFF7EC242 : 0xFFAAD448);
                c.drawRoundRect(new RectF(901 + (ry % 12), ry, 922 + (ry % 10), ry + 15), 4, 4, p);
                p.setColor(0xFF4F9632);
                c.drawRoundRect(new RectF(920, ry + 8, 940, ry + 21), 4, 4, p);
            }
            p.setShader(new LinearGradient(944, 0, 1024, 0, 0xFFF79C56, 0xFFD26626, Shader.TileMode.CLAMP));
            c.drawRect(944, 0, 1024, 512, p);
            p.setShader(null);
        } else if (o == 36) {
            // Snowman Stacked Snowball Torso: Crisp frosty snow shading + packed-snow dimples + 3 big chunky matte-black coal buttons!
            p.setShader(new LinearGradient(512, 0, 512, 512, 0xFFF2F9FF, 0xFFAAC6E6, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            for (int y = 20; y < 500; y += 30) {
                for (int x = 528; x < 1012; x += 34) {
                    p.setColor(((x + y) % 4 == 0) ? 0x26FFFFFF : 0x207094BA);
                    c.drawCircle(x + ((y % 60 == 0) ? 10 : 0), y, 9f, p);
                }
            }
            // Soft icy shadow crease separating middle & bottom snowballs (3D coal buttons are sculpted directly on the chest mesh!)
            p.setShader(new LinearGradient(512, 330, 512, 385, 0x005C82AC, 0x665C82AC, Shader.TileMode.CLAMP));
            c.drawRect(512, 330, 1024, 385, p);
            p.setShader(null);
        } else if (o == 37) {
            // Corgi Cute Denim Overalls over Warm Golden-Mustard Collared Work Shirt (NO Hammer / Tools!)
            // 1. Fluffy Snowy-White Corgi Neck Ruff peeking cleanly at collar top (y=0..82)
            p.setShader(new LinearGradient(512, 0, 512, 86, 0xFFFFFDF8, 0xFFE6DDD0, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 86, p);
            p.setShader(null);
            // 2. Warm Golden-Mustard Collared Work Shirt across upper chest, shoulders & back (y=82..340)
            p.setShader(new LinearGradient(512, 82, 1024, 340, 0xFFE59D18, 0xFFB8740C, Shader.TileMode.CLAMP));
            c.drawRect(512, 82, 1024, 360, p);
            p.setShader(null);
            // Crisp work-shirt collar lapels at front center (x=768)
            p.setColor(0xFF9C5E08);
            Path colL = new Path(); colL.moveTo(768, 128); colL.lineTo(712, 86); colL.lineTo(732, 138); colL.close();
            Path colR = new Path(); colR.moveTo(768, 128); colR.lineTo(824, 86); colR.lineTo(804, 138); colR.close();
            c.drawPath(colL, p); c.drawPath(colR, p);

            // 3. Classic Washed Indigo-Blue Denim Overalls (Lower torso + Front Bib + Twin Shoulder Straps + Square Pocket!)
            int denimTop = 0xFF3E5E82, denimBot = 0xFF213752;
            p.setShader(new LinearGradient(512, 240, 512, 512, denimTop, denimBot, Shader.TileMode.CLAMP));
            // Lower waist & hips wrapped full 360 in washed indigo denim
            c.drawRect(512, 315, 1024, 512, p);
            // Classic front denim overalls bib (centered at x=768, width 176px)
            c.drawRect(680, 178, 856, 330, p);
            // Twin denim shoulder straps going up over front & back shoulders
            c.drawRect(684, 82, 718, 190, p);
            c.drawRect(818, 82, 852, 190, p);
            // Back overall straps crossing cleanly behind shoulders (x=512..560 & 976..1024)
            c.drawRect(512, 82, 560, 325, p);
            c.drawRect(976, 82, 1024, 325, p);
            p.setShader(null);

            // Subtle denim stitching & pockets (clean solid indigo wash without distracting horizontal stripes!)
            Paint stitch = new Paint(Paint.ANTI_ALIAS_FLAG);
            stitch.setStyle(Paint.Style.STROKE);
            // Golden-ochre denim contrast topstitching around bib, straps, waist seam & cute square chest pocket!
            stitch.setColor(0xD8D49438);
            stitch.setStrokeWidth(3.4f);
            c.drawRect(686, 184, 850, 322, stitch);
            c.drawLine(512, 322, 1024, 322, stitch);
            // Stitched square front bib pocket (just like reference!)
            p.setColor(0xFF284260);
            c.drawRect(732, 214, 804, 282, p);
            c.drawRect(732, 214, 804, 282, stitch);
            // Cute antique-brass hardware overall buttons on top corners of bib!
            for (int bx : new int[]{701, 835}) {
                p.setColor(0xFF4A3418);
                c.drawCircle(bx, 200, 12f, p);
                p.setColor(0xFFD4A24C);
                c.drawCircle(bx, 200, 9f, p);
                p.setColor(0xFFFFE6A8);
                c.drawCircle(bx - 2.5f, 197.5f, 3f, p);
            }
        } else if (o == 38) {
            // Gingy Baked Gingerbread Cookie Torso + Wavy White Royal-Icing Waist Squiggle + Soft Backing for 3D Gumdrops!
            paintGingerbreadCookie(c, 512, 0, 1024, 512);
            // Subtle toasted cookie seam shading at edges
            p.setShader(new LinearGradient(512, 0, 1024, 0,
                    new int[]{0x444A2008, 0x004A2008, 0x004A2008, 0x444A2008},
                    new float[]{0f, 0.22f, 0.78f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Soft drop-shadow backing circles behind his 3D Pastel Pink & Emerald Green Gumdrop Buttons
            p.setColor(0x45421A06);
            c.drawCircle(768, 219, 28f, p);
            c.drawCircle(768, 307, 28f, p);
            // Iconic Wavy Horizontal White Royal-Icing Waist Belt across his front belly!
            drawIcingWaveH(c, 650f, 886f, 366f, 11f, 3, 18f);
        } else if (o == 39) {
            // Timothy Termite Segmented Glossy Amber-Caramel Chitin Thorax + Creamy Honey Segmented Belly!
            p.setShader(new LinearGradient(512, 0, 512, 512, 0xFFDF8E3A, 0xFF8C4112, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Glossy curved dark-amber chitin back carapace ridge lines
            Paint seg = new Paint(Paint.ANTI_ALIAS_FLAG);
            seg.setStyle(Paint.Style.STROKE); seg.setStrokeCap(Paint.Cap.ROUND);
            for (int sy = 120; sy <= 420; sy += 74) {
                seg.setColor(0x884A1E08); seg.setStrokeWidth(10f);
                c.drawLine(512, sy, 1024, sy, seg);
                seg.setColor(0x55FFE8B8); seg.setStrokeWidth(4.5f);
                c.drawLine(512, sy + 9, 1024, sy + 9, seg);
            }
            // Creamy honey-tan segmented front termite belly plate (centered at x=768!)
            p.setShader(new LinearGradient(768, 104, 768, 480, 0xFFFFE8C2, 0xFFE2AE6C, Shader.TileMode.CLAMP));
            c.drawOval(new RectF(678, 110, 858, 476), p);
            p.setShader(null);
            // Crisp curved horizontal insect belly segment grooves!
            seg.setColor(0xAA7C3A12); seg.setStrokeWidth(6f);
            for (int sy = 178; sy <= 410; sy += 58) {
                c.drawArc(new RectF(688, sy - 16, 848, sy + 18), 12f, 156f, false, seg);
            }
        } else if (o == 40) {
            // Farmer Golden-Ochre Plaid Flannel Shirt + Forest-Green Bib Overalls with Silver Clasps & Front Pocket (matching reference!)
            // 1. Warm Golden-Ochre & Chestnut Plaid Flannel Shirt across upper chest, collar & back (y=46..345)
            p.setColor(0xFFE09F34);
            c.drawRect(512, 46, 1024, 360, p);
            for (int x = 512; x < 1024; x += 36) {
                p.setColor(0x887C3D12); c.drawRect(x, 46, x + 16, 360, p);
                p.setColor(0x554A2008); c.drawRect(x + 22, 46, x + 28, 360, p);
            }
            for (int y = 46; y < 360; y += 36) {
                p.setColor(0x887C3D12); c.drawRect(512, y, 1024, y + 16, p);
                p.setColor(0x554A2008); c.drawRect(512, y + 22, 1024, y + 28, p);
            }
            // Pointed plaid shirt collar & front button placket
            p.setColor(skin);
            Path neckV = new Path();
            neckV.moveTo(746, 46); neckV.lineTo(790, 46); neckV.lineTo(768, 96); neckV.close();
            c.drawPath(neckV, p);
            p.setColor(0xFF9C5418);
            Path colL = new Path(); colL.moveTo(768, 96); colL.lineTo(718, 62); colL.lineTo(732, 118); colL.close();
            Path colR = new Path(); colR.moveTo(768, 96); colR.lineTo(818, 62); colR.lineTo(804, 118); colR.close();
            c.drawPath(colL, p); c.drawPath(colR, p);
            for (int by : new int[]{122, 162}) {
                p.setColor(0xFF5A2A0C); c.drawCircle(768, by, 6f, p);
            }

            // 2. Classic Forest-Green Canvas Bib Overalls (lower waist/hips + front bib + twin shoulder straps + pocket + silver metal clasps!)
            p.setShader(new LinearGradient(512, 170, 512, 512, 0xFF476944, 0xFF284227, Shader.TileMode.CLAMP));
            c.drawRect(512, 310, 1024, 512, p); // full lower overalls waist & hips
            c.drawRect(676, 178, 860, 326, p);  // front bib panel
            c.drawRect(682, 56, 718, 192, p);   // left overall strap
            c.drawRect(818, 56, 854, 192, p);   // right overall strap
            c.drawRect(512, 56, 562, 320, p);   // back left strap
            c.drawRect(974, 56, 1024, 320, p);  // back right strap
            p.setShader(null);

            // Crisp lighter-sage canvas overall seam stitching & rounded front bib pocket!
            Paint st = new Paint(Paint.ANTI_ALIAS_FLAG);
            st.setStyle(Paint.Style.STROKE); st.setStrokeWidth(3.5f); st.setColor(0x8820341E);
            c.drawRect(680, 182, 856, 320, st);
            c.drawLine(512, 318, 1024, 318, st);
            p.setColor(0xFF345232);
            c.drawRoundRect(new RectF(726, 218, 810, 286), 10f, 10f, p);
            c.drawRoundRect(new RectF(726, 218, 810, 286), 10f, 10f, st);
            // Shiny brushed-silver rectangular overall strap clasps right at top of bib!
            for (float bx : new float[]{700f, 836f}) {
                p.setColor(0xFF94A3B8);
                c.drawRoundRect(new RectF(bx - 20f, 172f, bx + 20f, 196f), 5f, 5f, p);
                p.setColor(0xFFE2E8F0);
                c.drawRoundRect(new RectF(bx - 16f, 175f, bx + 16f, 186f), 3f, 3f, p);
            }
        } else if (o == 41) {
            // Pressurized White EVA Spacesuit Torso (clean quilted white suit, harness webbing, chest RCU panel & 4 cobalt-blue + 2 crimson-red life-support hose ports)
            p.setShader(new LinearGradient(512, 0, 512, 512, 0xFFF4F6FA, 0xFFD0D6E0, Shader.TileMode.CLAMP));
            c.drawRect(512, 0, 1024, 512, p);
            p.setShader(null);
            // Subtle quilted pressurized fabric folds & diagonal harness straps
            Paint seam = new Paint(Paint.ANTI_ALIAS_FLAG);
            seam.setStyle(Paint.Style.STROKE); seam.setStrokeWidth(3.5f); seam.setColor(0x558A94A4);
            c.drawLine(512, 136, 1024, 136, seam);
            c.drawLine(512, 338, 1024, 338, seam);
            // Tan-olive woven harness straps flanking chest ports (matching reference!)
            p.setColor(0xFF9E9A84);
            c.drawRect(674, 186, 694, 418, p);
            c.drawRect(842, 186, 862, 418, p);
            // Neck pressure disconnect collar ring
            p.setColor(0xFF8C94A2);
            c.drawRect(512, 44, 1024, 72, p);
            p.setColor(0xFFD8DEE8);
            c.drawRect(512, 48, 1024, 60, p);
            // Upper-chest RCU control box plate (clean white housing + dark central switch bank)
            p.setColor(0xFFE2E7EF);
            c.drawRoundRect(new RectF(722, 104, 814, 186), 8f, 8f, p);
            seam.setColor(0x88687282); seam.setStrokeWidth(4f);
            c.drawRoundRect(new RectF(722, 104, 814, 186), 8f, 8f, seam);
            p.setColor(0xFF282D38);
            c.drawRoundRect(new RectF(756, 114, 780, 174), 4f, 4f, p);
            p.setColor(0xFFD4DBE6);
            for (int sy = 122; sy <= 166; sy += 14) c.drawCircle(768, sy, 3.6f, p);

            // 6 Iconic Color-Coded Life-Support Hose Ports (4 Cobalt-Blue upper/mid + 2 Crimson-Red lower!)
            float[][] ports = {
                    {730f, 224f, 0f}, {806f, 224f, 0f}, // Top pair: Cobalt Blue
                    {718f, 286f, 0f}, {818f, 286f, 0f}, // Mid pair: Cobalt Blue
                    {718f, 348f, 1f}, {818f, 348f, 1f}  // Lower pair: Crimson Red
            };
            for (float[] pt : ports) {
                boolean red = (pt[2] > 0.5f);
                p.setColor(red ? 0xFFA61E26 : 0xFF1E3A8A);
                c.drawCircle(pt[0], pt[1], 20f, p);
                p.setColor(red ? 0xFFE2363E : 0xFF2E58B8);
                c.drawCircle(pt[0], pt[1], 14f, p);
                p.setColor(0xFF181C24);
                c.drawCircle(pt[0], pt[1], 7f, p);
            }
            // Lower central waist zipper / pressure flap
            p.setColor(0xFFD4DAE4);
            c.drawRoundRect(new RectF(738, 388, 798, 466), 14f, 14f, p);
            c.drawRoundRect(new RectF(738, 388, 798, 466), 14f, 14f, seam);
        } else {
            // Athletic / Street / Cyber Jackets (Track #4, Varsity #5, Cyber Armor #7, Arcade Hoodie #8, Blazer #9, Neon Cyber Jacket #13)
            p.setShader(new LinearGradient(512, 86, 512, 512, velMid, velDark, Shader.TileMode.CLAMP));
            c.drawRect(512, 86, 1024, 512, p);
            p.setShader(null);

            // Inner contrasting V-shirt / tech core panel at center front (x=768)
            Path inner = new Path();
            inner.moveTo(732, 86); inner.lineTo(804, 86); inner.lineTo(790, 390); inner.lineTo(746, 390); inner.close();
            p.setColor(o == 7 || o == 13 ? 0xFF0E1328 : 0xFFF8FAFC);
            c.drawPath(inner, p);

            // Bold neon accent piping / racing stripes / cyber core!
            p.setColor(o == 7 || o == 13 ? 0xFF00F0FF : accent);
            c.drawRect(724, 86, 735, 420, p);
            c.drawRect(801, 86, 812, 420, p);
            if (o == 7 || o == 13) {
                // Glowing hexagonal cyber chest core!
                p.setColor(0xFF00F0FF);
                c.drawCircle(768, 215, 24f, p);
                p.setColor(0xFFFFFFFF);
                c.drawCircle(768, 215, 12f, p);
                // Glowing neon collar
                p.setColor(0xFFFF2A85);
                c.drawRect(512, 86, 1024, 104, p);
            } else {
                // Crisp striped hem & collar cuff
                p.setColor(0xFFFFFFFF);
                c.drawRect(512, 390, 1024, 404, p);
                p.setColor(accent);
                c.drawRect(512, 404, 1024, 418, p);
            }
            // Lower pants top color (y=418..512)
            p.setColor(darken(velDark, 0.78f));
            c.drawRect(512, 418, 1024, 512, p);
        }
    }

    private void drawSweetheartBodice(Canvas c, Paint p, Paint ink, int velMid, int velDark, int botY) {
        Path bodice = new Path();
        bodice.moveTo(512, 184);
        bodice.lineTo(665, 184);
        bodice.cubicTo(706, 152, 744, 158, 768, 198);
        bodice.cubicTo(792, 158, 830, 152, 871, 184);
        bodice.lineTo(1024, 184);
        bodice.lineTo(1024, botY);
        bodice.lineTo(512, botY);
        bodice.close();

        p.setShader(new LinearGradient(512, 156, 512, botY, velMid, velDark, Shader.TileMode.CLAMP));
        c.drawPath(bodice, p);
        p.setShader(new RadialGradient(724, 224, 58, 0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(724, 224, 58, p);
        p.setShader(new RadialGradient(812, 224, 58, 0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawCircle(812, 224, 58, p);
        p.setShader(null);
        Paint dart = new Paint(Paint.ANTI_ALIAS_FLAG);
        dart.setStyle(Paint.Style.STROKE); dart.setStrokeWidth(2.4f); dart.setColor(0x45090616);
        c.drawLine(724, 200, 734, 445, dart);
        c.drawLine(812, 200, 802, 445, dart);
        c.drawPath(bodice, ink);
    }

    // =========================================================================
    //  BL (0..512, 512..1024): STYLIZED GLOSSY HAIR / ACCENT FUR
    // =========================================================================

    private void paintStylizedHair(Canvas c, CharacterModel m, int hair) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // BL (0..512, 512..1024): Corgi Dual Fur Swatch (Top half = Warm Ginger Outer Coat/Ears; Bottom half = Soft Cream-Pink Inner Ear & Fluffy White Ruff!)
        if (m.outfitIdx == 37 || m.faceIdx == 30) {
            p.setShader(new LinearGradient(0, 512, 0, 768, 0xFFE5953E, 0xFFC2621A, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 768, p);
            p.setShader(new LinearGradient(0, 768, 0, 1024, 0xFFFFFAF2, 0xFFF3CFC0, Shader.TileMode.CLAMP));
            c.drawRect(0, 768, 512, 1024, p);
            p.setShader(null);
            Paint fstr = new Paint(Paint.ANTI_ALIAS_FLAG);
            fstr.setStyle(Paint.Style.STROKE); fstr.setStrokeWidth(4f);
            for (int y = 524; y < 1010; y += 22) {
                for (int x = 16; x < 500; x += 26) {
                    fstr.setColor(y < 768 ? 0x26FFF2DC : 0x26D49A86);
                    c.drawLine(x, y, x + 5, y + 14, fstr);
                }
            }
            return;
        }
        // BL Dual Swatch for Reworked Pop Bunny (Top = Plush Ear Fur honoring skin; Bottom = Creamy-Pink Inner Ear & Snowy Cotton Tail!)
        if (m.base == CharacterModel.BASE_BUNNY && m.faceIdx != 18) {
            int bTop = (m.skinIdx == 6) ? 0xFFF9BDD4 : lighten(m.getSkinColor(), 0.14f);
            int bBot = (m.skinIdx == 6) ? 0xFFE68BB0 : darken(m.getSkinColor(), 0.85f);
            p.setShader(new LinearGradient(0, 512, 0, 768, bTop, bBot, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 768, p);
            p.setShader(new LinearGradient(0, 768, 0, 1024, 0xFFFFF8FA, 0xFFFFCFE2, Shader.TileMode.CLAMP));
            c.drawRect(0, 768, 512, 1024, p);
            p.setShader(null);
            return;
        }
        // BL Dual Swatch for Reworked DJ Fox (Top = Outer Ear/Tail honoring skin; Bottom = Snowy-White Inner Ear & Bushy White Tail Tip!)
        if (m.base == CharacterModel.BASE_FOX && m.faceIdx != 18 && m.outfitIdx != 24) {
            int fTop = (m.skinIdx == 5) ? 0xFFF27D2C : lighten(m.getSkinColor(), 0.14f);
            int fBot = (m.skinIdx == 5) ? 0xFFC24410 : darken(m.getSkinColor(), 0.80f);
            p.setShader(new LinearGradient(0, 512, 0, 768, fTop, fBot, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 768, p);
            p.setShader(new LinearGradient(0, 768, 0, 1024, 0xFFFFFAF2, 0xFFF0E4D4, Shader.TileMode.CLAMP));
            c.drawRect(0, 768, 512, 1024, p);
            p.setShader(null);
            return;
        }
        // BL Dual Swatch for Reworked Disco Duck (Top = Feathers honoring skin; Bottom = Glossy Tangerine-Orange Bill & Webbed Feet!)
        if (m.base == CharacterModel.BASE_DUCK && m.faceIdx != 18) {
            int dTop = (m.skinIdx == 8) ? 0xFFFDE047 : lighten(m.getSkinColor(), 0.14f);
            int dBot = (m.skinIdx == 8) ? 0xFFEAB308 : darken(m.getSkinColor(), 0.84f);
            p.setShader(new LinearGradient(0, 512, 0, 768, dTop, dBot, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 768, p);
            p.setShader(new LinearGradient(0, 768, 0, 1024, 0xFFFF9F1C, 0xFFEA580C, Shader.TileMode.CLAMP));
            c.drawRect(0, 768, 512, 1024, p);
            p.setShader(null);
            return;
        }
        // BL Dual Swatch for Reworked Werewolf (Top = Shaggy Charcoal-Midnight Wolf Mane/Tail; Bottom = Pale Ivory-Bone Claws & Fangs!)
        if (m.faceIdx == 18 || m.outfitIdx == 24) {
            p.setShader(new LinearGradient(0, 512, 0, 768, 0xFF3E4454, 0xFF181B24, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 768, p);
            p.setShader(new LinearGradient(0, 768, 0, 1024, 0xFFFFFDF8, 0xFFE6DEC8, Shader.TileMode.CLAMP));
            c.drawRect(0, 768, 512, 1024, p);
            p.setShader(null);
            return;
        }
        // BL Dual Swatch for Timothy Termite (Top = Glossy Dark-Mahogany Chitin Mandibles/Antennae; Bottom = Color-Matched Glossy Amber-Caramel Segmented Ant/Termite Gaster!)
        if (m.outfitIdx == 39 || m.faceIdx == 32) {
            p.setShader(new LinearGradient(0, 512, 0, 768, 0xFF7A3612, 0xFF3C1606, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 768, p);
            p.setShader(new LinearGradient(0, 768, 0, 1024, 0xFFDF8E3A, 0xFF944614, Shader.TileMode.CLAMP));
            c.drawRect(0, 768, 512, 1024, p);
            p.setShader(null);
            // Crisp glossy dark-chestnut chitin segment bands matching Timothy's exact amber-caramel torso!
            for (int sy = 796; sy < 1024; sy += 46) {
                p.setColor(0xFF5A2609);
                c.drawRect(0, sy, 512, sy + 14, p);
                p.setColor(0x45FFE4B8);
                c.drawRect(0, sy + 14, 512, sy + 20, p);
            }
            return;
        }
        // BL (0..512, 512..1024): Snowy creamy-white fluffy texture for Santa Beard/Hair & Wizard Silver Beard!
        if (m.hairIdx == 18 || m.hairIdx == 24) {
            p.setShader(new LinearGradient(0, 512, 0, 1024,
                    new int[]{0xFFFFFDF9, 0xFFF5EFE4, 0xFFE6DDD0}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(0, 512, 512, 1024, p);
            p.setShader(null);
            Paint curl = new Paint(Paint.ANTI_ALIAS_FLAG);
            curl.setStyle(Paint.Style.STROKE); curl.setStrokeWidth(5f); curl.setColor(0x36C0B4A4);
            for (int row = 0; row < 10; row++) {
                for (int col = 0; col < 10; col++) {
                    c.drawCircle(24 + col * 52, 536 + row * 48, 18f, curl);
                }
            }
            return;
        }
        int root = blend(darken(hair, 0.50f), 0xFF220E36, 0.35f);
        int mid  = hair;
        int tip  = blend(lighten(hair, 0.18f), 0xFFB06848, 0.22f);

        p.setShader(new LinearGradient(0, 512, 0, 1024,
                new int[]{root, mid, tip}, new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 512, 512, 1024, p);
        p.setShader(null);

        Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < 16; i++) {
            float x = i * 32f;
            sp.setColor((i % 2 == 0) ? 0x200E0520 : 0x18FFE4C4);
            c.drawRect(x, 512, x + 16, 1024, sp);
        }

        // Crisp Cel-Comic / anime jagged specular halo highlight band
        Path halo = new Path();
        halo.moveTo(0, 616);
        for (int x = 0; x <= 512; x += 24) {
            halo.lineTo(x, 622 + (((x / 24) % 2 == 0) ? -14f : 8f));
        }
        for (int x = 512; x >= 0; x -= 24) {
            halo.lineTo(x, 666 + (((x / 24) % 2 == 0) ? 14f : -6f));
        }
        halo.close();
        p.setShader(new LinearGradient(0, 608, 0, 680,
                new int[]{0x00FFD8A8, 0xCCFFF0D4, 0x00FFD8A8}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(halo, p);
        p.setShader(null);
    }

    // =========================================================================
    //  BR (512..1024, 512..1024): CONTINUOUS LEGS, SLEEVED/BARE ARMS & SWATCHES
    // =========================================================================

    private void paintLegsArmsAndSwatches(Canvas c, CharacterModel m, int skin, int outfit, int accent) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        boolean fullPants = (m.bottomsIdx == 3 || m.bottomsIdx == 4 || m.bottomsIdx == 5
                || m.bottomsIdx == 9 || m.bottomsIdx == 10 || m.bottomsIdx == 11 || m.bottomsIdx == 12
                || m.bottomsIdx == 13 || m.bottomsIdx == 14 || m.bottomsIdx == 15 || m.bottomsIdx == 18
                || m.bottomsIdx == 19 || m.bottomsIdx == 20 || m.bottomsIdx == 21 || m.bottomsIdx == 22
                || m.bottomsIdx == 23 || m.bottomsIdx == 24 || m.bottomsIdx == 25 || m.bottomsIdx == 26 || m.bottomsIdx == 27 || m.bottomsIdx == 28 || m.bottomsIdx == 29 || m.bottomsIdx == 30);
        boolean fishnets = (m.bottomsIdx == 0);
        boolean cosmicStockings = (m.bottomsIdx == 6);
        boolean bareLegs = !fullPants && (m.shoesIdx == 2 || m.shoesIdx == 3 || m.shoesIdx == 4 || m.shoesIdx == 8 || m.shoesIdx == 9 || m.shoesIdx == 11 || m.shoesIdx == 15) && !cosmicStockings;

        int shortsCol = (m.bottomsIdx == 17) ? 0xFF4A6658
                : ((m.bottomsIdx == 16) ? 0xFF6D28D9
                : blend(outfit, 0xFF221B36, (outfit == 0xFF121218) ? 0.50f : 0.18f));
        int shoeCol = (m.shoesIdx == 25) ? 0xFFDCE1EA
                : ((m.shoesIdx == 24) ? 0xFF7B4A2E
                : ((m.shoesIdx == 23) ? 0xFF6B3010
                : ((m.shoesIdx == 22) ? 0xFF7D431A
                : ((m.shoesIdx == 21) ? 0xFFEDE0CE
                : ((m.shoesIdx == 20) ? 0xFFD4E8FA
                : ((m.shoesIdx == 19) ? 0xFF14161D
                : ((m.shoesIdx == 18) ? 0xFFD91E2A
                : ((m.shoesIdx == 16) ? 0xFF3E3024
                : ((m.shoesIdx == 17) ? 0xFF10121A
                : ((m.shoesIdx == 11 || m.shoesIdx == 15) ? skin
                : ((m.shoesIdx == 14) ? 0xFFD6C8A8
                : ((m.shoesIdx == 13) ? 0xFF0C1220
                : ((m.shoesIdx == 12) ? 0xFF94A3B8
                : ((m.shoesIdx == 10) ? 0xFF6B4226
                : ((m.shoesIdx == 0) ? 0xFF1A182B : ((m.shoesIdx == 6 || m.shoesIdx == 8) ? 0xFF00E5FF : ((m.shoesIdx == 7 || m.shoesIdx == 9) ? 0xFFFF2A85 : accent)))))))))))))))));

        // 1. Continuous Leg UV Map (x = 512..768, y = 512..1024)
        boolean isReworkedDuck  = (m.base == CharacterModel.BASE_DUCK && m.faceIdx != 18);
        boolean isReworkedBunny = (m.base == CharacterModel.BASE_BUNNY && m.faceIdx != 18);
        boolean isReworkedFox   = (m.base == CharacterModel.BASE_FOX && m.faceIdx != 30 && m.outfitIdx != 37 && m.faceIdx != 18 && m.outfitIdx != 24);
        if (isReworkedDuck) {
            // Reworked Disco Duck: Plump feathered upper thighs (honoring skin) -> bright tangerine-orange duck legs & webbed feet!
            int dLo = (m.skinIdx == 8) ? 0xFFD99F08 : darken(skin, 0.82f);
            int dHi = (m.skinIdx == 8) ? 0xFFFDE047 : lighten(skin, 0.14f);
            p.setShader(new LinearGradient(512, 512, 768, 512, dLo, dHi, Shader.TileMode.CLAMP));
            c.drawRect(512, 512, 768, 706, p);
            p.setShader(new LinearGradient(512, 706, 768, 706, 0xFFEA580C, 0xFFFF9F1C, Shader.TileMode.CLAMP));
            c.drawRect(512, 706, 768, 1024, p);
            p.setShader(null);
            shoeCol = 0xFFFF9F1C;
        } else if (isReworkedBunny) {
            // Reworked Pop Bunny: Plush rabbit legs (honoring skin) + soft snowy-cream plush bunny paws/thumper feet!
            int bLo = (m.skinIdx == 6) ? 0xFFD8789E : darken(skin, 0.82f);
            int bHi = (m.skinIdx == 6) ? 0xFFF9C0D6 : lighten(skin, 0.14f);
            p.setShader(new LinearGradient(512, 512, 768, 512, bLo, bHi, Shader.TileMode.CLAMP));
            c.drawRect(512, 512, 768, 868, p);
            p.setShader(new LinearGradient(512, 868, 768, 868, 0xFFEFD6E0, 0xFFFFFAF8, Shader.TileMode.CLAMP));
            c.drawRect(512, 868, 768, 1024, p);
            p.setShader(null);
            shoeCol = 0xFFFFF5F8;
        } else if (isReworkedFox) {
            // Reworked DJ Fox: Street shorts -> fur thighs (honoring skin) -> iconic red-fox charcoal-black lower legs & fox paws!
            int fLo = (m.skinIdx == 5) ? 0xFFC24610 : darken(skin, 0.80f);
            int fHi = (m.skinIdx == 5) ? 0xFFF27D2C : lighten(skin, 0.14f);
            p.setColor(shortsCol);
            c.drawRect(512, 512, 768, 636, p);
            p.setShader(new LinearGradient(512, 636, 768, 636, fLo, fHi, Shader.TileMode.CLAMP));
            c.drawRect(512, 636, 768, 760, p);
            p.setShader(new LinearGradient(512, 760, 768, 760, 0xFF141218, 0xFF342D38, Shader.TileMode.CLAMP));
            c.drawRect(512, 760, 768, 1024, p);
            p.setShader(null);
            shoeCol = 0xFF1C1922;
        } else if (fullPants) {
            if (m.bottomsIdx == 14) {
                // Wrapped Mummy Bandage Legs!
                paintBandageStrips(c, 512, 512, 768, 1024, 30);
            } else if (m.bottomsIdx == 19) {
                // Sasquatch Shaggy Fur Legs!
                paintShaggyFur(c, 512, 512, 768, 962);
            } else if (m.bottomsIdx == 21) {
                // Alien Bare Mottled Sage-Green Legs!
                paintAlienSkin(c, 512, 512, 768, 962);
            } else if (m.bottomsIdx == 26) {
                // Corgi Washed Indigo Denim Overalls Pant Legs reaching down to cute rolled cuff right above stubby cream dog paws!
                p.setShader(new LinearGradient(512, 512, 768, 512,
                        new int[]{0xFF203650, 0xFF42658C, 0xFF203650}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 512, 768, 916, p);
                p.setShader(null);
                // Cute rolled denim cuff & ochre topstitch right above his fluffy paws
                p.setColor(0xFF56799E);
                c.drawRect(512, 898, 768, 922, p);
                p.setColor(0xFFD49438);
                c.drawRect(512, 894, 768, 899, p);
                // Fluffy cream-white corgi lower ankles & paws!
                p.setShader(new LinearGradient(512, 922, 768, 922,
                        new int[]{0xFFD8C6AE, 0xFFF7EFE2, 0xFFD8C6AE}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 922, 768, 962, p);
                p.setShader(null);
            } else if (m.bottomsIdx == 27) {
                // Gingy Frosted Cookie Legs: Baked gingerbread dough + 3 iconic vertical wavy white icing stripes on front of each shin!
                paintGingerbreadCookie(c, 512, 512, 768, 962);
                // Slightly darker toasted cookie bottom trim
                p.setShader(new LinearGradient(512, 900, 512, 962, 0x004E2208, 0x554E2208, Shader.TileMode.CLAMP));
                c.drawRect(512, 900, 768, 962, p);
                p.setShader(null);
                // Three vertical wavy white royal-icing stripes centered on front shin (x ~ 640)!
                Paint vIce = new Paint(Paint.ANTI_ALIAS_FLAG);
                vIce.setStyle(Paint.Style.STROKE);
                vIce.setStrokeCap(Paint.Cap.ROUND);
                vIce.setStrokeJoin(Paint.Join.ROUND);
                float[][] cols = {
                        {606f, 706f, 880f, 6f, 12f},
                        {640f, 676f, 904f, 7f, 15f},
                        {674f, 706f, 880f, 6f, 12f}
                };
                for (float[] col : cols) {
                    Path vp = new Path();
                    for (int i = 0; i <= 14; i++) {
                        float f = i / 14f;
                        float py = col[1] + (col[2] - col[1]) * f;
                        float px = col[0] + (float) Math.sin(f * Math.PI * 3.0) * col[3];
                        if (i == 0) vp.moveTo(px, py); else vp.lineTo(px, py);
                    }
                    c.save(); c.translate(3f, 3f);
                    vIce.setColor(0x55421C06); vIce.setStrokeWidth(col[4] + 3f);
                    c.drawPath(vp, vIce);
                    c.restore();
                    vIce.setColor(0xFFF8F5F0); vIce.setStrokeWidth(col[4]);
                    c.drawPath(vp, vIce);
                    vIce.setColor(0xFFFFFFFF); vIce.setStrokeWidth(col[4] * 0.4f);
                    c.drawPath(vp, vIce);
                }
            } else if (m.bottomsIdx == 28) {
                // Timothy Termite Glossy Segmented Amber Chitin Insect Legs with dark chestnut joint rings!
                p.setShader(new LinearGradient(512, 512, 768, 512,
                        new int[]{0xFF8C4112, 0xFFDF8E3A, 0xFF8C4112}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 512, 768, 962, p);
                p.setShader(null);
                p.setColor(0xFF562408);
                c.drawRect(512, 742, 768, 774, p); // knee insect joint ring
                c.drawRect(512, 916, 768, 944, p); // ankle insect joint ring
                p.setColor(0x45FFE8B8);
                c.drawRect(512, 774, 768, 784, p);
            } else if (m.bottomsIdx == 29) {
                // Farmer Forest-Green Overall Legs tucked cleanly into tall Chestnut-Brown Rubber Farm Boots (y=845..962)!
                p.setShader(new LinearGradient(512, 512, 768, 512,
                        new int[]{0xFF263F25, 0xFF4A6E47, 0xFF263F25}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 512, 768, 848, p);
                p.setShader(new LinearGradient(512, 848, 768, 848,
                        new int[]{0xFF56301B, 0xFF8C5636, 0xFF56301B}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 848, 768, 962, p);
                p.setShader(null);
                p.setColor(0xFF3E2010);
                c.drawRect(512, 845, 768, 855, p);
            } else if (m.bottomsIdx == 30) {
                // Astronaut Pressurized White EVA Spacesuit Pants with Quilted Knee Patch, Thigh Utility Pocket & Chunky Lunar Boots!
                p.setShader(new LinearGradient(512, 512, 768, 512,
                        new int[]{0xFFCBD2DC, 0xFFF4F6FA, 0xFFCBD2DC}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 512, 768, 922, p);
                p.setShader(null);
                // Quilted knee patch & subtle accordion knee pleats
                Paint seam = new Paint(Paint.ANTI_ALIAS_FLAG);
                seam.setStyle(Paint.Style.STROKE); seam.setStrokeWidth(3.5f); seam.setColor(0x667C8696);
                p.setColor(0xFFE6EBF2);
                c.drawRoundRect(new RectF(586, 686, 694, 774), 22f, 22f, p);
                c.drawRoundRect(new RectF(586, 686, 694, 774), 22f, 22f, seam);
                c.drawLine(512, 624, 768, 624, seam);
                c.drawLine(512, 848, 768, 848, seam);
                // Chunky white & slate lunar EVA boot cuff + dark treaded sole band!
                p.setShader(new LinearGradient(512, 888, 768, 888,
                        new int[]{0xFF9EA7B4, 0xFFE8ECF2, 0xFF9EA7B4}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 888, 768, 962, p);
                p.setShader(null);
                p.setColor(0xFF424A56);
                c.drawRect(512, 944, 768, 962, p);
            } else if (m.bottomsIdx == 23) {
                // Skateboarder: Baggy Black Skate Shorts + Black Vert Knee Pads + Bare Calves + Striped Crew Skate Socks
                p.setColor(0xFF14161D);
                c.drawRect(512, 512, 768, 720, p);
                // Scuffed dark grey/black knee pad band
                p.setColor(0xFF282C36);
                c.drawRect(512, 720, 768, 800, p);
                p.setColor(0xFF0E1016);
                c.drawRect(512, 720, 768, 730, p); c.drawRect(512, 790, 768, 800, p);
                // Bare sun-tanned calves!
                p.setColor(0xFFFFFFFF); p.setAlpha(255);
                p.setShader(new LinearGradient(512, 800, 768, 800,
                        new int[]{darken(skin, 0.86f), lighten(skin, 0.06f), darken(skin, 0.86f)},
                        new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 800, 768, 888, p);
                p.setShader(null);
                // Striped grey & black skate crew socks!
                p.setColor(0xFF7B8290);
                c.drawRect(512, 888, 768, 962, p);
                p.setColor(0xFF1C2028);
                for (int sy = 894; sy < 958; sy += 16) c.drawRect(512, sy, 768, sy + 7, p);
            } else if (m.bottomsIdx == 22) {
                // Gridiron Pewter Football Pants with Crimson/Black Side Stripes + Tall Black Football Socks
                p.setShader(new LinearGradient(512, 512, 768, 512,
                        new int[]{0xFF4A4642, 0xFF7B756D, 0xFF4A4642}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 512, 768, 822, p);
                p.setShader(null);
                // Bold Crimson & Black side leg stripe!
                p.setColor(0xFF14161D);
                c.drawRect(622, 512, 658, 822, p);
                p.setColor(0xFFD91E2A);
                c.drawRect(630, 512, 650, 822, p);
                // Tall matte-black football calf socks (y=822..962)
                p.setColor(0xFF12141A);
                c.drawRect(512, 822, 768, 962, p);
            } else {
                int pCol = (m.bottomsIdx == 25) ? 0xFFDCECFB
                        : ((m.bottomsIdx == 20 || m.bottomsIdx == 24) ? 0xFF12151E
                        : ((m.bottomsIdx == 18) ? 0xFFF8FAFC
                        : ((m.bottomsIdx == 15) ? 0xFF23395B
                        : ((m.bottomsIdx == 13) ? 0xFF121826
                        : ((m.bottomsIdx == 11) ? 0xFFF3F0E8
                        : ((m.bottomsIdx == 12) ? 0xFFCBD5E1
                        : ((m.bottomsIdx == 10) ? 0xFFB81220
                        : ((m.bottomsIdx == 4) ? 0xFF2B4C7E : ((m.bottomsIdx == 9) ? 0xFF16182E : shortsCol)))))))));
                int pantsBotY = (m.bottomsIdx == 15) ? 748 : ((m.shoesIdx == 10) ? 855 : ((m.shoesIdx == 11) ? 934 : 962));
                p.setShader(new LinearGradient(512, 512, 768, 512,
                        new int[]{darken(pCol, 0.72f), lighten(pCol, m.bottomsIdx == 13 ? 0.22f : 0.14f), darken(pCol, 0.72f)},
                        new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 512, 768, pantsBotY, p);
                p.setShader(null);
                if (m.bottomsIdx == 15) {
                    // Shredded torn knee-length werewolf jeans showing muscular shaggy dark wolf lower legs & paws!
                    p.setShader(new LinearGradient(512, 748, 768, 962, 0xFF3E4456, 0xFF181B24, Shader.TileMode.CLAMP));
                    c.drawRect(512, 748, 768, 962, p);
                    p.setShader(null);
                    // Jagged ripped denim fringe triangles
                    p.setColor(0xFF23395B);
                    for (int x = 512; x < 768; x += 28) {
                        Path rip = new Path();
                        rip.moveTo(x, 742); rip.lineTo(x + 14, 780); rip.lineTo(x + 28, 742); rip.close();
                        c.drawPath(rip, p);
                    }
                }
                if (m.bottomsIdx == 13) {
                    p.setColor(0x8800F0FF);
                    c.drawRect(628, 512, 652, 962, p);
                    c.drawRect(512, 774, 768, 796, p);
                    p.setColor(0xFFE8FDFF);
                    c.drawRect(636, 512, 644, 962, p);
                    c.drawRect(512, 781, 768, 789, p);
                }
            }
            if (m.shoesIdx == 11) {
                // Bare skin ankles below white karate gi pant cuffs!
                p.setShader(new LinearGradient(512, 934, 768, 934, darken(skin, 0.88f), lighten(skin, 0.08f), Shader.TileMode.CLAMP));
                c.drawRect(512, 934, 768, 962, p);
                p.setShader(null);
            }
            if (m.bottomsIdx == 12) {
                // Dark chainmail knee joint + golden knight poleyn knee-guard band!
                p.setColor(0xFF334155);
                c.drawRect(512, 768, 768, 820, p);
                p.setColor(0xFFFACC15);
                c.drawRect(512, 764, 768, 774, p);
                c.drawRect(512, 816, 768, 826, p);
                c.drawRect(512, 948, 768, 960, p);
            }
            if (m.shoesIdx == 10) {
                // Tall warm chestnut-brown cuffed Santa leather boots rising up lower calves (y=855..962)!
                p.setShader(new LinearGradient(512, 855, 768, 855,
                        new int[]{0xFF4A2B16, 0xFF7D4E2E, 0xFF4A2B16}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 855, 768, 962, p);
                p.setShader(null);
                p.setColor(0xFF3A1F0E);
                c.drawRect(512, 902, 768, 910, p);
            }
            if (m.bottomsIdx == 9) { // Cyber Neon Pants side laser stripe!
                p.setColor(0xFF00F0FF);
                c.drawRect(632, 512, 648, 962, p);
            }
        } else {
            // Shorts top (longer mid-thigh checkered pajama shorts for Duder bottomsIdx==17!)
            int shortsEndY = (m.bottomsIdx == 17) ? 706 : 588;
            p.setColor(m.bottomsIdx == 8 ? 0xFFFF2A85 : shortsCol);
            c.drawRect(512, 512, 768, shortsEndY, p);
            if (m.bottomsIdx == 17) {
                p.setColor(0x701A2420);
                for (int x = 512; x < 768; x += 22) c.drawRect(x, 512, x + 10, shortsEndY, p);
                for (int y = 512; y < shortsEndY; y += 22) c.drawRect(512, y, 768, y + 10, p);
            }

            // Warm sunlit bare skin (ALWAYS reset alpha=255 before gradient shaders!)
            p.setColor(0xFFFFFFFF);
            p.setAlpha(255);
            p.setShader(new LinearGradient(512, shortsEndY, 768, shortsEndY,
                    new int[]{darken(skin, 0.88f), lighten(skin, 0.08f), darken(skin, 0.88f)},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(512, shortsEndY, 768, 962, p);
            p.setShader(new LinearGradient(0, shortsEndY, 0, shortsEndY + 20, 0x55481E24, 0x00481E24, Shader.TileMode.CLAMP));
            c.drawRect(512, shortsEndY, 768, shortsEndY + 20, p);
            p.setShader(null);
            p.setAlpha(255);
            if (m.bottomsIdx == 16) {
                // Swole Guy shredded quad separation shading!
                Paint qInk = new Paint(Paint.ANTI_ALIAS_FLAG);
                qInk.setStyle(Paint.Style.STROKE); qInk.setStrokeWidth(4.5f); qInk.setColor(0x78281006);
                c.drawLine(640, 610, 640, 770, qInk);
                c.drawArc(new RectF(584, 650, 696, 780), 20, 140, false, qInk);
            }

            if (fishnets) {
                Paint fn = new Paint(Paint.ANTI_ALIAS_FLAG);
                fn.setStyle(Paint.Style.STROKE); fn.setStrokeWidth(2.4f); fn.setColor(0x99120A1E);
                for (int d = -260; d <= 380; d += 22) {
                    c.drawLine(512 + d, 588, 512 + d + 240, 962, fn);
                    c.drawLine(512 + d + 240, 588, 512 + d, 962, fn);
                }
            }
            if (!bareLegs) {
                // Opaque thigh-high stockings / Cosmic Thigh-Highs (y=716..968)
                int stMid = cosmicStockings ? 0xFF3B1A78 : 0xFF201E30;
                int stEdge = cosmicStockings ? 0xFF160B36 : 0xFF0A0912;
                p.setShader(new LinearGradient(512, 716, 768, 716,
                        new int[]{stEdge, stMid, stEdge}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(512, 716, 768, 968, p);
                p.setShader(null);
                p.setColor(cosmicStockings ? 0xFF00F0FF : 0xFF08070F);
                c.drawRect(512, 712, 768, 724, p);
                if (cosmicStockings) {
                    drawMiniStar(c, 640, 765, 14f, 0xFFFFE066);
                    drawMiniStar(c, 640, 845, 12f, 0xFF00F0FF);
                }
            }
        }

        // Shoe / Boot lower leg & foot leather (y=962..1024)
        p.setColor(0xFFFFFFFF);
        p.setAlpha(255);
        p.setShader(new LinearGradient(512, 962, 768, 1024, lighten(shoeCol, 0.18f), darken(shoeCol, 0.65f), Shader.TileMode.CLAMP));
        c.drawRect(512, 962, 768, 1024, p);
        p.setShader(null);

        // 2. Continuous Arm / Sleeve + Bare Hand (x = 768..1024, y = 512..896)
        p.setColor(0xFFFFFFFF);
        p.setAlpha(255);
        boolean sleeved = (m.outfitIdx == 4 || m.outfitIdx == 5 || m.outfitIdx == 7
                || m.outfitIdx == 8 || m.outfitIdx == 9 || m.outfitIdx == 13 || m.outfitIdx == 14
                || m.outfitIdx == 16 || m.outfitIdx == 17 || m.outfitIdx == 18
                || m.outfitIdx == 19 || m.outfitIdx == 20 || m.outfitIdx == 21
                || m.outfitIdx == 22 || m.outfitIdx == 23 || m.outfitIdx == 24 || m.outfitIdx == 26
                || m.outfitIdx == 27 || m.outfitIdx == 29 || m.outfitIdx == 30 || m.outfitIdx == 31
                || m.outfitIdx == 32 || m.outfitIdx == 33 || m.outfitIdx == 34 || m.outfitIdx == 35 || m.outfitIdx == 36 || m.outfitIdx == 37 || m.outfitIdx == 38 || m.outfitIdx == 39 || m.outfitIdx == 40 || m.outfitIdx == 41);
        if (isReworkedDuck) {
            // Reworked Disco Duck: Feathered Wings honoring skin color (never overridden by sleeved outfits or armor!)
            int wTop = (m.skinIdx == 8) ? 0xFFFDE047 : lighten(skin, 0.14f);
            int wBot = (m.skinIdx == 8) ? 0xFFE59E0C : darken(skin, 0.82f);
            p.setShader(new LinearGradient(768, 512, 768, 896, wTop, wBot, Shader.TileMode.CLAMP));
            c.drawRect(768, 512, 1024, 896, p);
            p.setShader(null);
            Paint fLine = new Paint(Paint.ANTI_ALIAS_FLAG);
            fLine.setStyle(Paint.Style.STROKE); fLine.setStrokeWidth(4.5f);
            for (int fy = 550; fy < 880; fy += 34) {
                fLine.setColor((0x45 << 24) | (darken(wBot, 0.65f) & 0x00FFFFFF));
                c.drawArc(new RectF(772, fy, 1020, fy + 26), 15f, 150f, false, fLine);
            }
        } else if (isReworkedBunny) {
            // Reworked Pop Bunny: Plush rabbit arms (honoring skin) blending into creamy-white bunny paws!
            int bTop = (m.skinIdx == 6) ? 0xFFF9C0D6 : lighten(skin, 0.14f);
            int bBot = (m.skinIdx == 6) ? 0xFFE284AA : darken(skin, 0.84f);
            p.setShader(new LinearGradient(768, 512, 768, 796, bTop, bBot, Shader.TileMode.CLAMP));
            c.drawRect(768, 512, 1024, 796, p);
            p.setShader(new LinearGradient(768, 796, 768, 896, 0xFFFFF8FA, 0xFFF2D6E2, Shader.TileMode.CLAMP));
            c.drawRect(768, 796, 1024, 896, p);
            p.setShader(null);
        } else if (sleeved) {
            if (m.outfitIdx == 41) {
                // Astronaut Pressurized White EVA Sleeves (blank white pocket — ZERO flags/logos!) + Metallic Wrist Disconnect Ring + Slate-Grey Insulated Gloves & Charcoal Fingertips!
                p.setShader(new LinearGradient(768, 512, 1024, 512,
                        new int[]{0xFFCBD2DC, 0xFFF4F6FA, 0xFFCBD2DC}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 774, p);
                p.setShader(null);
                // Blank quilted upper-arm utility patch & subtle elbow bellows rings
                Paint seam = new Paint(Paint.ANTI_ALIAS_FLAG);
                seam.setStyle(Paint.Style.STROKE); seam.setStrokeWidth(3.5f); seam.setColor(0x667C8696);
                c.drawRoundRect(new RectF(836, 566, 956, 628), 10f, 10f, seam);
                c.drawLine(768, 672, 1024, 672, seam);
                c.drawLine(768, 690, 1024, 690, seam);
                // Metallic anodized wrist lock ring
                p.setColor(0xFF7B8596);
                c.drawRect(768, 764, 1024, 784, p);
                // Slate-grey insulated EVA spacesuit gloves + dark charcoal grip fingertips!
                p.setShader(new LinearGradient(768, 784, 768, 868, 0xFF6B7380, 0xFF4C5360, Shader.TileMode.CLAMP));
                c.drawRect(768, 784, 1024, 868, p);
                p.setShader(null);
                p.setColor(0xFF262C36);
                c.drawRect(768, 864, 1024, 896, p);
            } else if (m.outfitIdx == 40) {
                // Farmer Golden-Ochre Plaid Flannel Rolled Sleeves (y=512..680) + Cream Rolled Cuffs + Bare Forearms & Hands!
                p.setColor(0xFFE09F34);
                c.drawRect(768, 512, 1024, 678, p);
                for (int x = 768; x < 1024; x += 32) {
                    p.setColor(0x887C3D12); c.drawRect(x, 512, x + 14, 678, p);
                }
                for (int y = 512; y < 678; y += 32) {
                    p.setColor(0x887C3D12); c.drawRect(768, y, 1024, y + 14, p);
                }
                // Cream rolled-up flannel sleeve cuff!
                p.setColor(0xFFF3E2B8);
                c.drawRect(768, 660, 1024, 690, p);
                p.setColor(0x668C6432);
                c.drawRect(768, 686, 1024, 693, p);
                // Bare sunlit forearms & hands!
                p.setShader(new LinearGradient(768, 692, 768, 896, lighten(skin, 0.06f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 692, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 39) {
                // Timothy Termite Segmented Glossy Amber Bug Arms + Dark Chestnut Elbow & Wrist Joints!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF8C4112, 0xFFDF8E3A, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 896, p);
                p.setShader(null);
                p.setColor(0xFF562408);
                c.drawRect(768, 676, 1024, 704, p);
                c.drawRect(768, 790, 1024, 814, p);
            } else if (m.outfitIdx == 38) {
                // Gingy Baked Gingerbread Cookie Arms + Iconic Wavy White Royal-Icing Wrist Squiggle Cuffs!
                paintGingerbreadCookie(c, 768, 512, 1024, 896);
                drawIcingWaveH(c, 774f, 1018f, 790f, 10f, 3, 18f);
            } else if (m.outfitIdx == 37) {
                // Corgi Golden-Mustard Work Shirt Sleeves + Rolled Cuff + Fluffy Cream-Tan Dog Paws!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFFB8720C, 0xFFE8A220, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 756, p);
                p.setShader(null);
                p.setColor(0xFF7A4B0C);
                c.drawRect(768, 744, 1024, 762, p);
                // Soft furry cream-tan corgi paws!
                p.setShader(new LinearGradient(768, 762, 768, 896, 0xFFF3E6D4, 0xFFCDB89D, Shader.TileMode.CLAMP));
                c.drawRect(768, 762, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 36) {
                // Snowman Gnarled Dark Wooden Branch Stick Arms & Creepy Twig Claws!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF1C120E, 0xFF422C1E, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 896, p);
                p.setShader(null);
                p.setColor(0x660A0605);
                for (int by = 524; by < 890; by += 26) c.drawRect(768, by, 1024, by + 6, p);
            } else if (m.outfitIdx == 35) {
                // Hotdog Man: Matte Jet-Black Long Sleeves + Bare Human Hands poking out of the inflatable bun!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF0E1016, 0xFF242732, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 782, p);
                p.setShader(new LinearGradient(768, 782, 768, 896, lighten(skin, 0.06f), darken(skin, 0.88f), Shader.TileMode.CLAMP));
                c.drawRect(768, 782, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 34) {
                // Skateboarder: Short Heather-Grey Tee Sleeve + Bare Arms + Black Protective Elbow Pad Band + Watch + Bare Hands!
                p.setColor(0xFF9EA4AE);
                c.drawRect(768, 512, 1024, 608, p);
                p.setShader(new LinearGradient(768, 608, 768, 896, lighten(skin, 0.05f), darken(skin, 0.88f), Shader.TileMode.CLAMP));
                c.drawRect(768, 608, 1024, 896, p);
                p.setShader(null);
                // Black protective vert elbow pad sleeve!
                p.setColor(0xFF161820);
                c.drawRect(768, 650, 1024, 728, p);
                p.setColor(0xFF2E3340);
                c.drawRect(768, 668, 1024, 710, p);
                // Sport wristwatch band near wrist
                p.setColor(0xFF1E242E);
                c.drawRect(768, 774, 1024, 790, p);
            } else if (m.outfitIdx == 32) {
                // Alien Bare Mottled Sage-Green Arms & Hands!
                paintAlienSkin(c, 768, 512, 1024, 896);
            } else if (m.outfitIdx == 33) {
                // Football Player: Short Red Jersey Shoulder Sleeve + Bare Muscular Arms + Black Wrist Tape + Red/Black Receiver Gloves!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFFA6121E, 0xFFDC1E2C, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 608, p);
                p.setShader(new LinearGradient(768, 608, 768, 796, lighten(skin, 0.05f), darken(skin, 0.85f), Shader.TileMode.CLAMP));
                c.drawRect(768, 608, 1024, 796, p);
                p.setShader(null);
                // Black athletic wrist brace & crimson/black receiver gloves!
                p.setColor(0xFF14161D);
                c.drawRect(768, 772, 1024, 816, p);
                p.setColor(0xFFD91E2A);
                c.drawRect(768, 816, 1024, 896, p);
                p.setColor(0xFF14161D);
                c.drawRect(768, 840, 1024, 858, p);
            } else if (m.outfitIdx == 30) {
                // Sasquatch Shaggy Bigfoot Arms + Weathered Primate Hands!
                paintShaggyFur(c, 768, 512, 1024, 796);
                p.setColor(0xFF4E3D30);
                c.drawRect(768, 796, 1024, 896, p);
            } else if (m.outfitIdx == 31) {
                // Ninja Jet-Black Stealth Gi Sleeves + Bare Warrior Hands!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF0A0C12, 0xFF222632, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 770, p);
                p.setShader(new LinearGradient(768, 770, 768, 896, lighten(skin, 0.05f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 770, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 29) {
                // Wide draped stone-taupe Wizard cloak sleeves + bare wizened hands!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF7A6E62, 0xFFB8AA9A, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 772, p);
                p.setShader(new LinearGradient(768, 772, 768, 896, lighten(skin, 0.05f), darken(skin, 0.88f), Shader.TileMode.CLAMP));
                c.drawRect(768, 772, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 27) {
                // Crisp White Navy Dress Sleeves + Dark Navy Striped Cuffs + Bare Hands!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFFE2E8F0, 0xFFFFFFFF, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 782, p);
                p.setShader(null);
                p.setColor(0xFF10244E);
                c.drawRect(768, 742, 1024, 782, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(768, 756, 1024, 764, p);
                p.setShader(new LinearGradient(768, 782, 768, 896, lighten(skin, 0.05f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 782, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 26) {
                // Duder plush taupe bathrobe rolled sleeves + bare hands!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF6E584A, 0xFF967D6C, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 742, p);
                p.setShader(new LinearGradient(768, 742, 768, 896, lighten(skin, 0.05f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 742, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 22) {
                // Sheet Ghost: draped white bedsheet sleeve covering arm + BARE HUMAN HAND poking out
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFFE2E6EE, 0xFFFAF9F6, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 772, p);
                p.setShader(new LinearGradient(768, 772, 768, 896, lighten(skin, 0.05f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 772, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 23) {
                // Mummy: wrapped linen bandages all the way down arms & hands!
                paintBandageStrips(c, 768, 512, 1024, 896, 28);
            } else if (m.outfitIdx == 24) {
                // Reworked Werewolf: shredded torn flannel upper sleeves + dark shaggy werewolf forearms & furry beast paws!
                paintWesternPlaid(c, 768, 512, 1024, 636);
                p.setShader(new LinearGradient(768, 636, 1024, 896, 0xFF3A4050, 0xFF181B24, Shader.TileMode.CLAMP));
                c.drawRect(768, 636, 1024, 896, p);
                p.setShader(null);
            } else if (m.base == CharacterModel.BASE_FOX && m.outfitIdx != 37 && m.faceIdx != 30) {
                // Reworked DJ Fox: Vibrant Street DJ Track Jacket upper sleeves + iconic red-fox charcoal-black lower forearms & fox paws!
                p.setShader(new LinearGradient(768, 512, 1024, 512, darken(outfit, 0.78f), lighten(outfit, 0.14f), Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 718, p);
                p.setColor(accent);
                c.drawRect(768, 706, 1024, 722, p);
                p.setShader(new LinearGradient(768, 722, 768, 896, 0xFF28222A, 0xFF121016, Shader.TileMode.CLAMP));
                c.drawRect(768, 722, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 21) {
                p.setShader(new LinearGradient(768, 512, 768, 588, lighten(skin, 0.06f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 588, p);
                p.setShader(new LinearGradient(768, 588, 1024, 588, 0xFF0A0E18, 0xFF243044, Shader.TileMode.CLAMP));
                c.drawRect(768, 588, 1024, 896, p);
                p.setShader(null);
                p.setColor(0x8800F0FF);
                c.drawRect(884, 588, 908, 868, p);
                p.setColor(0xFFE8FDFF);
                c.drawRect(892, 588, 900, 868, p);
            } else if (m.outfitIdx == 19) {
                // 3/4 White Cotton Karate Gi sleeves + bare muscular forearms & fists
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFFDCD7CD, 0xFFFBF9F4, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 712, p);
                p.setShader(null);
                p.setColor(0xFFBDB6AA);
                c.drawRect(768, 704, 1024, 714, p);
                p.setShader(new LinearGradient(768, 714, 768, 896, lighten(skin, 0.05f), darken(skin, 0.90f), Shader.TileMode.CLAMP));
                c.drawRect(768, 714, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 20) {
                // Shining Medieval Steel Plate Arms + Gold Vambrace Trim + Armored Steel Gauntlets!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF64748B, 0xFFF1F5F9, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 896, p);
                p.setShader(null);
                p.setColor(0xFF334155);
                c.drawRect(768, 650, 1024, 676, p); // chainmail elbow joint
                p.setColor(0xFFFACC15);
                c.drawRect(768, 770, 1024, 786, p); // gold gauntlet cuff
            } else if (m.outfitIdx == 18) {
                // Rich crimson velvet Santa sleeves + plush snow-white fur cuff + warm brown leather gloves!
                p.setShader(new LinearGradient(768, 512, 1024, 512, 0xFF980D1A, 0xFFD91E2E, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 738, p);
                p.setShader(null);
                p.setShader(new LinearGradient(768, 738, 768, 796, 0xFFFFFFFF, 0xFFE6E0D6, Shader.TileMode.CLAMP));
                c.drawRect(768, 738, 1024, 796, p);
                p.setShader(new LinearGradient(768, 796, 768, 896, 0xFF563420, 0xFF341E12, Shader.TileMode.CLAMP));
                c.drawRect(768, 796, 1024, 896, p);
                p.setShader(null);
            } else if (m.outfitIdx == 17) {
                paintWesternPlaid(c, 768, 512, 1024, 784);
                p.setColor(0xFF2A1814);
                c.drawRect(768, 766, 1024, 786, p);
                p.setColor(0xFFF4F6FA);
                c.drawCircle(896, 776, 5f, p);
                p.setShader(new LinearGradient(768, 786, 768, 896, lighten(skin, 0.05f), darken(skin, 0.92f), Shader.TileMode.CLAMP));
                c.drawRect(768, 786, 1024, 896, p);
                p.setShader(null);
            } else {
                int sCol = (m.outfitIdx == 5) ? 0xFFF1F5F9 : blend(outfit, 0xFF282040, 0.18f);
                p.setShader(new LinearGradient(768, 512, 1024, 512, darken(sCol, 0.78f), lighten(sCol, 0.14f), Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 784, p);
                p.setShader(null);
                p.setColor(accent);
                c.drawRect(768, 768, 1024, 786, p);
                p.setShader(new LinearGradient(768, 786, 768, 896, lighten(skin, 0.05f), darken(skin, 0.92f), Shader.TileMode.CLAMP));
                c.drawRect(768, 786, 1024, 896, p);
                p.setShader(null);
            }
        } else {
            if (isReworkedDuck) {
                // Reworked Disco Duck: Layered Feathered Wings honoring skin color with crisp feather scallop streaks!
                int wTop = (m.skinIdx == 8) ? 0xFFFDE047 : lighten(skin, 0.14f);
                int wBot = (m.skinIdx == 8) ? 0xFFE59E0C : darken(skin, 0.82f);
                p.setShader(new LinearGradient(768, 512, 768, 896, wTop, wBot, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 896, p);
                p.setShader(null);
                Paint fLine = new Paint(Paint.ANTI_ALIAS_FLAG);
                fLine.setStyle(Paint.Style.STROKE); fLine.setStrokeWidth(4.5f);
                for (int fy = 550; fy < 880; fy += 34) {
                    fLine.setColor((0x45 << 24) | (darken(wBot, 0.65f) & 0x00FFFFFF));
                    c.drawArc(new RectF(772, fy, 1020, fy + 26), 15f, 150f, false, fLine);
                }
            } else if (isReworkedBunny) {
                // Reworked Pop Bunny: Plush rabbit arms honoring skin blending into creamy-white bunny paws!
                int bTop = (m.skinIdx == 6) ? 0xFFF9C0D6 : lighten(skin, 0.14f);
                int bBot = (m.skinIdx == 6) ? 0xFFE284AA : darken(skin, 0.84f);
                p.setShader(new LinearGradient(768, 512, 768, 796, bTop, bBot, Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 796, p);
                p.setShader(new LinearGradient(768, 796, 768, 896, 0xFFFFF8FA, 0xFFF2D6E2, Shader.TileMode.CLAMP));
                c.drawRect(768, 796, 1024, 896, p);
                p.setShader(null);
            } else {
                p.setShader(new LinearGradient(768, 512, 768, 896,
                        lighten(skin, 0.06f), blend(darken(skin, 0.92f), 0xFFE07882, 0.12f), Shader.TileMode.CLAMP));
                c.drawRect(768, 512, 1024, 896, p);
                p.setShader(null);
            }
        }

        // 3. Bottom-Right Accessory Swatches (y = 896..1024)
        // Left half (768..896): Matte dark obsidian (mic, heels, headphones, shades)
        p.setColor(0xFF141322);
        c.drawRect(768, 896, 896, 1024, p);
        // Right half (896..1024): Warm amber-tortoise for Thick Retro Glasses, or golden/neon cosmic trim!
        if (m.headgearIdx == 16) {
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFEA8A36, 0xFFA44816, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 17) {
            // Rich Crimson Velvet swatch for the 3D sculpted Santa Hat body (white trim uses hair UV BL!)
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFE01B2C, 0xFF9C0B18, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 18) {
            // Retro translucent champagne-gold aviator nerd glasses swatch!
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFF3D999, 0xFFB88B3E, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.outfitIdx == 37) {
            // Antique Brass hardware swatch for Corgi's denim overalls buttons!
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFE8BC68, 0xFF7A561E, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 28 || m.outfitIdx == 41 || m.backIdx == 17) {
            // Astronaut EVA Helmet & PLSS Backpack Dual Swatch: Top half (v=0.875..0.945) crisp pearl-white EVA shell; Bottom half (v=0.945..1.0) cool anodized slate-silver hardware!
            p.setShader(new LinearGradient(896, 896, 1024, 968, 0xFFF7F9FC, 0xFFCFD6E0, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 968, p);
            p.setShader(new LinearGradient(896, 968, 1024, 1024, 0xFF94A0B0, 0xFF485260, Shader.TileMode.CLAMP));
            c.drawRect(896, 968, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 27) {
            // Farmer Woven Straw Hat Dual Swatch: Top half (v=0.875..0.945) woven golden straw crosshatch; Bottom half (v=0.945..1.0) forest-green hatband!
            p.setShader(new LinearGradient(896, 896, 1024, 968, 0xFFF0D290, 0xFFC29552, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 968, p);
            p.setShader(null);
            // Crisp woven straw crosshatch texture!
            Paint wv = new Paint(Paint.ANTI_ALIAS_FLAG);
            wv.setStyle(Paint.Style.STROKE); wv.setStrokeWidth(2.2f);
            for (int y = 900; y < 968; y += 8) {
                wv.setColor(0x458A5E24); c.drawLine(896, y, 1024, y, wv);
            }
            for (int x = 900; x < 1024; x += 10) {
                wv.setColor(0x389E6F2E); c.drawLine(x, 896, x, 968, wv);
            }
            p.setShader(new LinearGradient(896, 968, 1024, 1024, 0xFF476B44, 0xFF284227, Shader.TileMode.CLAMP));
            c.drawRect(896, 968, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 26) {
            // Snowman Icy-Blue Top Hat Dual Swatch: Top half (v=0.875..0.945) vibrant frosted blue felt; Bottom half (v=0.945..1.0) deep navy hatband!
            p.setShader(new LinearGradient(896, 896, 1024, 968, 0xFF60C5FF, 0xFF1D4ED8, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 968, p);
            p.setShader(new LinearGradient(896, 968, 1024, 1024, 0xFF1E3A8A, 0xFF0F172A, Shader.TileMode.CLAMP));
            c.drawRect(896, 968, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 25) {
            // Matte-black vented Vert Skate Helmet swatch
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFF343944, 0xFF14161D, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 24) {
            // Glossy Metallic Gunmetal-Pewter Football Helmet shell swatch
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFF7B808A, 0xFF2B2E36, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 22) {
            // Weathered stone-taupe felt swatch for Wizard's towering Pointed Hat
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFBFB3A4, 0xFF6B6056, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 21) {
            // Crisp bright white cotton swatch for Male Navy Sailor's Dixie Cup Hat!
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFFFFFFF, 0xFFDCE4F0, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.headgearIdx == 19) {
            // Knight Helmet Dual Swatch: Top half (v=0.875..0.9375) = Gleaming Silver Steel; Bottom half (v=0.9375..1.0) = Royal Crimson-Gold Plume!
            p.setShader(new LinearGradient(896, 896, 1024, 960, 0xFFF1F5F9, 0xFF64748B, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 960, p);
            p.setShader(new LinearGradient(896, 960, 1024, 1024, 0xFFE11D48, 0xFFFACC15, Shader.TileMode.CLAMP));
            c.drawRect(896, 960, 1024, 1024, p);
            p.setShader(null);
        } else if (m.backIdx == 15) {
            // Aged linen parchment swatch for trailing 3D Mummy Bandages!
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFE8DEC4, 0xFFB8A684, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else if (m.backIdx == 14) {
            // Blazing Ice-Cyan Neon Light Disc swatch for Future SciFi Girl!
            p.setShader(new LinearGradient(896, 896, 1024, 1024, 0xFFE8FDFF, 0xFF00E5FF, Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        } else {
            int trimCol = (m.base == CharacterModel.BASE_DUCK) ? 0xFFFF9F1C
                    : blend(lighten(accent, 0.22f), 0xFFFFD84D, 0.32f);
            p.setShader(new LinearGradient(896, 896, 1024, 1024, lighten(trimCol, 0.25f), darken(trimCol, 0.78f), Shader.TileMode.CLAMP));
            c.drawRect(896, 896, 1024, 1024, p);
            p.setShader(null);
        }
    }

    /** Paints authentic rust-red, charcoal-brown, cream & tan woven Western Plaid Flannel pattern! */
    private static void paintWesternPlaid(Canvas c, int left, int top, int right, int bot) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Warm cream woven cloth base
        p.setColor(0xFFEAE0CC);
        c.drawRect(left, top, right, bot, p);

        int step = 28;
        // Vertical bands (rust-red + dark charcoal-espresso + golden-tan thin accent)
        for (int x = left; x < right; x += step) {
            p.setColor(0xCC9A2E18);
            c.drawRect(x, top, Math.min(right, x + 13), bot, p);
            p.setColor(0xC8201412);
            c.drawRect(x + 15, top, Math.min(right, x + 22), bot, p);
            p.setColor(0x90C87A3C);
            c.drawRect(x + 24, top, Math.min(right, x + 26), bot, p);
        }
        // Horizontal cross-bands (semi-transparent weave so intersections deepen authentically!)
        for (int y = top; y < bot; y += step) {
            p.setColor(0x9E982C16);
            c.drawRect(left, y, right, Math.min(bot, y + 13), p);
            p.setColor(0xB81D1311);
            c.drawRect(left, y + 15, right, Math.min(bot, y + 22), p);
            p.setColor(0x78C87A3C);
            c.drawRect(left, y + 24, right, Math.min(bot, y + 26), p);
        }
    }

    private static void drawMiniStar(Canvas c, float cx, float cy, float r, int col) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(col);
        Path s = new Path();
        float w = r * 0.26f;
        s.moveTo(cx, cy - r);
        s.lineTo(cx + w, cy - w);
        s.lineTo(cx + r, cy);
        s.lineTo(cx + w, cy + w);
        s.lineTo(cx, cy + r);
        s.lineTo(cx - w, cy + w);
        s.lineTo(cx - r, cy);
        s.lineTo(cx - w, cy - w);
        s.close();
        c.drawPath(s, p);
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
