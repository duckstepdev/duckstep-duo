package com.ytddr.app;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/**
 * Signature "DuckStep Duo" Kinetic Club-Arcade Typography & Chamfered Neon UI Toolkit!
 *
 * Replaces sterile flat Android rounded boxes with:
 *  - Condensed Bold-Italic kinetic rhythm-arcade typography with crisp drop-shadow depth
 *  - Asymmetric 45-degree chamfered arcade plates (diagonal cut corners matching the club marquee!)
 *  - Diagonal glass sheen slashes, glowing neon corner bracket ticks & outer glow bloom!
 */
public final class ClubUiStyle {

    private static final Typeface TF_DISPLAY = Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC);
    private static final Typeface TF_BODY    = Typeface.create("sans-serif-condensed", Typeface.BOLD);

    private static final Path tmpPath = new Path();
    private static final Path sheenPath = new Path();

    // Small zero-GC LinearGradient cache for repeated per-frame panels (e.g. P1/P2 gameplay highways!)
    private static final int GRAD_CACHE_SIZE = 8;
    private static final float[] gcL = new float[GRAD_CACHE_SIZE];
    private static final float[] gcT = new float[GRAD_CACHE_SIZE];
    private static final float[] gcR = new float[GRAD_CACHE_SIZE];
    private static final float[] gcB = new float[GRAD_CACHE_SIZE];
    private static final int[] gcC1 = new int[GRAD_CACHE_SIZE];
    private static final int[] gcC2 = new int[GRAD_CACHE_SIZE];
    private static final LinearGradient[] gcShader = new LinearGradient[GRAD_CACHE_SIZE];
    private static int gcNext = 0;

    private static LinearGradient getCachedGradient(float l, float t, float r, float b, int c1, int c2) {
        for (int i = 0; i < GRAD_CACHE_SIZE; i++) {
            if (gcShader[i] != null && gcL[i] == l && gcT[i] == t && gcR[i] == r && gcB[i] == b
                    && gcC1[i] == c1 && gcC2[i] == c2) {
                return gcShader[i];
            }
        }
        LinearGradient g = new LinearGradient(l, t, r, b, c1, c2, Shader.TileMode.CLAMP);
        int slot = gcNext;
        gcNext = (gcNext + 1) % GRAD_CACHE_SIZE;
        gcL[slot] = l; gcT[slot] = t; gcR[slot] = r; gcB[slot] = b;
        gcC1[slot] = c1; gcC2[slot] = c2; gcShader[slot] = g;
        return g;
    }

    public static void styleDisplayText(Paint p) {
        p.setTypeface(TF_DISPLAY);
        p.setLetterSpacing(0.065f);
        p.setShadowLayer(4.5f, 2f, 2.5f, 0xCC060312);
    }

    public static void styleBodyText(Paint p) {
        p.setTypeface(TF_BODY);
        p.setLetterSpacing(0.035f);
    }

    /** Builds a sleek asymmetric chamfered club-arcade plate path (top-left & bottom-right 45-deg notches!). */
    public static void buildChamferPath(Path out, RectF r, float cut) {
        float c = Math.max(4f, Math.min(cut, Math.min(r.width(), r.height()) * 0.32f));
        out.reset();
        out.moveTo(r.left + c, r.top);
        out.lineTo(r.right, r.top);
        out.lineTo(r.right, r.bottom - c);
        out.lineTo(r.right - c, r.bottom);
        out.lineTo(r.left, r.bottom);
        out.lineTo(r.left, r.top + c);
        out.close();
    }

    /** Draws a rich chamfered club-arcade card/panel with subtle top sheen, outer neon glow & corner accent ticks! */
    public static void drawClubPanel(Canvas c, RectF r, float cut, int fillTop, int fillBot,
                                     int borderCol, float borderW, Paint pFill, Paint pStroke) {
        buildChamferPath(tmpPath, r, cut);

        // Soft outer neon halo glow
        pStroke.setShader(null);
        pStroke.setColor((0x32 << 24) | (borderCol & 0x00FFFFFF));
        pStroke.setStrokeWidth(borderW + 5.5f);
        c.drawPath(tmpPath, pStroke);

        // Vertical obsidian-to-midnight gradient plate (cached — zero per-frame Skia shader allocs!)
        pFill.setColor(0xFFFFFFFF);
        pFill.setShader(getCachedGradient(r.left, r.top, r.right, r.bottom, fillTop, fillBot));
        c.drawPath(tmpPath, pFill);
        pFill.setShader(null);

        // Subtle diagonal glass highlight across upper edge
        float shH = Math.min(r.height() * 0.34f, 34f);
        sheenPath.reset();
        sheenPath.moveTo(r.left + cut, r.top + 1.5f);
        sheenPath.lineTo(r.right - 2f, r.top + 1.5f);
        sheenPath.lineTo(r.right - 2f, r.top + shH);
        sheenPath.lineTo(r.left + 2f, r.top + shH * 0.65f);
        sheenPath.lineTo(r.left + 2f, r.top + cut);
        sheenPath.close();
        pFill.setColor(0x14FFFFFF);
        c.drawPath(sheenPath, pFill);
        pFill.setColor(0xFFFFFFFF);

        // Crisp neon border stroke
        pStroke.setColor(borderCol);
        pStroke.setStrokeWidth(borderW);
        c.drawPath(tmpPath, pStroke);

        // Kinetic corner accent ticks (top-right & bottom-left) for real arcade-cabinet polish!
        float tk = Math.min(18f, r.width() * 0.14f);
        pStroke.setColor(0xDDFFFFFF);
        pStroke.setStrokeWidth(Math.max(2f, borderW * 0.9f));
        c.drawLine(r.right - tk, r.top + 1.5f, r.right - 1.5f, r.top + 1.5f, pStroke);
        c.drawLine(r.left + 1.5f, r.bottom - 1.5f, r.left + tk, r.bottom - 1.5f, pStroke);
    }

    /** Draws a tactile chamfered club-arcade button with kinetic slash highlight & glowing edge! */
    public static void drawClubButton(Canvas c, RectF r, String label, int c1, int c2, int border,
                                      float textSz, Paint pFill, Paint pStroke, Paint pText) {
        float cut = Math.min(14f, Math.min(r.width(), r.height()) * 0.24f);
        buildChamferPath(tmpPath, r, cut);

        // Subtle outer glow
        pStroke.setShader(null);
        pStroke.setColor((0x38 << 24) | (border & 0x00FFFFFF));
        pStroke.setStrokeWidth(6.5f);
        c.drawPath(tmpPath, pStroke);

        // Vibrant diagonal fill gradient
        pFill.setColor(0xFFFFFFFF);
        pFill.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom, c1, c2, Shader.TileMode.CLAMP));
        c.drawPath(tmpPath, pFill);
        pFill.setShader(null);

        // Diagonal glossy arcade sheen band
        sheenPath.reset();
        sheenPath.moveTo(r.left + cut, r.top + 2f);
        sheenPath.lineTo(r.right - 2f, r.top + 2f);
        sheenPath.lineTo(r.right - 2f, r.top + r.height() * 0.32f);
        sheenPath.lineTo(r.left + 2f, r.top + r.height() * 0.44f);
        sheenPath.lineTo(r.left + 2f, r.top + cut);
        sheenPath.close();
        pFill.setColor(0x1EFFFFFF);
        c.drawPath(sheenPath, pFill);
        pFill.setColor(0xFFFFFFFF);

        // Left kinetic accent bar
        pFill.setColor(border);
        c.drawRect(r.left + 1.5f, r.top + cut + 2f, r.left + 6.5f, r.bottom - 3f, pFill);

        // Crisp neon border
        pStroke.setColor(border);
        pStroke.setStrokeWidth(2.4f);
        c.drawPath(tmpPath, pStroke);

        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTextSize(textSz);
        pText.setColor(0xFFFFFFFF);
        c.drawText(label, r.centerX(), r.centerY() + textSz * 0.35f, pText);
    }

    /** Draws a chamfered club-arcade toggle switch with glowing LED indicator bar! */
    public static void drawClubToggle(Canvas c, RectF r, String label, boolean on, int accent,
                                      Paint pFill, Paint pStroke, Paint pText) {
        float cut = Math.min(12f, Math.min(r.width(), r.height()) * 0.24f);
        buildChamferPath(tmpPath, r, cut);

        if (on) {
            pStroke.setColor((0x36 << 24) | (accent & 0x00FFFFFF));
            pStroke.setStrokeWidth(6.5f);
            c.drawPath(tmpPath, pStroke);
        }
        pFill.setColor(on ? 0xFF1D143B : 0xFF0C0A1A);
        c.drawPath(tmpPath, pFill);
        if (on) {
            pFill.setColor((0x2A << 24) | (accent & 0x00FFFFFF));
            c.drawPath(tmpPath, pFill);
            // Glowing LED status rail along bottom edge!
            pFill.setColor(accent);
            c.drawRect(r.left + 6f, r.bottom - 4.5f, r.right - cut - 4f, r.bottom - 1.5f, pFill);
        }
        pStroke.setColor(on ? accent : 0xFF332E52);
        pStroke.setStrokeWidth(on ? 2.6f : 1.7f);
        c.drawPath(tmpPath, pStroke);

        pText.setTextAlign(Paint.Align.CENTER);
        float ts = Math.min(r.height() * 0.35f, 27f);
        pText.setTextSize(ts);
        pText.setColor(on ? 0xFFFFFFFF : 0xFF94A3B8);
        c.drawText(label, r.centerX(), r.centerY() + ts * 0.33f, pText);
    }
}
