package com.ytddr.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

/**
 * Custom vector renderer of the L-TEK "Next Level" Gaming Mat (Model YCUU1).
 *
 * Depicts the real hardware reference:
 *  - Top electronics control console: recessed USB socket, Left & Right hand-wave sensors,
 *    and central multi-LED profile status bar.
 *  - 3x3 textured matte-black / brushed-metal panel grid:
 *      Top row:    [BACK / SELECT corner]  [UP ARROW]       [START / CONFIRM corner]
 *      Middle row: [LEFT ARROW]            [L-TEK CENTER]   [RIGHT ARROW]
 *      Bottom row: [AUX CORNER L]          [DOWN ARROW]     [AUX CORNER R]
 *  - Live glowing highlights for the currently prompted calibration panel & live pad presses!
 */
public final class LTekPadRenderer {

    private final Paint pFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrowPath = new Path();
    private final RectF tmp = new RectF();

    public LTekPadRenderer() {
        pStroke.setStyle(Paint.Style.STROKE);
        pText.setTextAlign(Paint.Align.CENTER);
        pText.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
    }

    /**
     * Draw the L-TEK Next Level dance pad inside `bounds`.
     * @param activeAction   Action index (0..5) currently prompted to press, or -1 if test/preview mode
     * @param pressedActions boolean[6] live pressed state for real-time test feedback
     * @param config         PlayerPadConfig to display bound key labels on panels (nullable)
     * @param playerIdx      0 = P1 (Cyan accent), 1 = P2 (Magenta accent)
     * @param timeSec        Animation clock in seconds
     */
    public void draw(Canvas c, RectF bounds, int activeAction, boolean[] pressedActions,
                     PadConfigStore.PlayerPadConfig config, int playerIdx, float timeSec) {
        int playerAccent = (playerIdx == 0) ? 0xFF22D3EE : 0xFFF43F5E;
        float size = Math.min(bounds.width(), bounds.height() * 0.92f);
        float padW = size;
        float consoleH = size * 0.135f;
        float padH = size * 0.90f;
        float totalH = consoleH + padH;

        float left = bounds.centerX() - padW * 0.5f;
        float top = bounds.centerY() - totalH * 0.5f;

        // 1. Outer drop shadow & mat silhouette
        pFill.setShader(null);
        pFill.setColor(0x88000000);
        tmp.set(left + 6, top + 10, left + padW + 6, top + totalH + 10);
        c.drawRoundRect(tmp, 22, 22, pFill);

        // 2. Top L-TEK Next Level Electronics Console Bar
        RectF console = new RectF(left + padW * 0.08f, top, left + padW * 0.92f, top + consoleH + 10);
        pFill.setShader(new LinearGradient(console.left, console.top, console.left, console.bottom,
                0xFF2B3144, 0xFF151924, Shader.TileMode.CLAMP));
        c.drawRoundRect(console, 14, 14, pFill);
        pFill.setShader(null);
        pStroke.setColor(0xFF475569);
        pStroke.setStrokeWidth(2.5f);
        c.drawRoundRect(console, 14, 14, pStroke);

        // Recessed USB port at top center
        float usbW = console.width() * 0.08f;
        float usbH = consoleH * 0.24f;
        pFill.setColor(0xFF0A0D14);
        tmp.set(console.centerX() - usbW * 0.5f, console.top + 3, console.centerX() + usbW * 0.5f, console.top + 3 + usbH);
        c.drawRoundRect(tmp, 3, 3, pFill);

        // Left & Right Hand-Wave Sensors (signature L-TEK Next Level YCUU1 feature)
        float sensorW = console.width() * 0.16f;
        float sensorH = consoleH * 0.42f;
        float sensorY = console.top + consoleH * 0.32f;
        drawSensorBadge(c, console.left + console.width() * 0.08f, sensorY, sensorW, sensorH, "L SENSOR");
        drawSensorBadge(c, console.right - console.width() * 0.08f - sensorW, sensorY, sensorW, sensorH, "R SENSOR");

        // Center LED Strip (pulses outward like the real YCUU1)
        int leds = 7;
        float ledSpan = console.width() * 0.34f;
        float ledStart = console.centerX() - ledSpan * 0.5f;
        float ledY = console.top + consoleH * 0.56f;
        float pulse = 0.5f + 0.5f * (float) Math.sin(timeSec * 5.0f);
        for (int i = 0; i < leds; i++) {
            float lx = ledStart + (i + 0.5f) * (ledSpan / leds);
            int distFromCenter = Math.abs(i - leds / 2);
            float brightness = Math.max(0.25f, 1f - distFromCenter * 0.2f + pulse * 0.25f);
            int a = Math.min(255, (int) (brightness * 230));
            pFill.setColor((a << 24) | (playerAccent & 0x00FFFFFF));
            c.drawCircle(lx, ledY, Math.max(3.2f, consoleH * 0.09f), pFill);
        }

        // L-TEK brand tag on console
        pText.setColor(0xFFCBD5E1);
        pText.setTextSize(Math.max(10f, consoleH * 0.24f));
        c.drawText("L-TEK  NEXT LEVEL", console.centerX(), console.top + consoleH * 0.35f, pText);

        // 3. Main Mat Chassis Frame
        float matTop = top + consoleH;
        RectF matRect = new RectF(left, matTop, left + padW, matTop + padH);
        pFill.setShader(new LinearGradient(matRect.left, matRect.top, matRect.right, matRect.bottom,
                0xFF202638, 0xFF101420, Shader.TileMode.CLAMP));
        c.drawRoundRect(matRect, 18, 18, pFill);
        pFill.setShader(null);

        pStroke.setColor(playerAccent);
        pStroke.setStrokeWidth(3.5f);
        c.drawRoundRect(matRect, 18, 18, pStroke);

        // 4. 3x3 Panel Grid
        float margin = padW * 0.045f;
        float gap = padW * 0.024f;
        float cellW = (padW - margin * 2f - gap * 2f) / 3f;
        float cellH = (padH - margin * 2f - gap * 2f) / 3f;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                float cx = left + margin + col * (cellW + gap);
                float cy = matTop + margin + row * (cellH + gap);
                RectF cell = new RectF(cx, cy, cx + cellW, cy + cellH);

                int action = panelActionForCell(row, col);
                boolean isTarget = (action >= 0 && action == activeAction);
                boolean isPressed = (action >= 0 && pressedActions != null && action < pressedActions.length && pressedActions[action]);
                boolean isBound = (action >= 0 && config != null && config.bindings[action].isBound());

                drawPanel(c, cell, row, col, action, isTarget, isPressed, isBound, config, playerAccent, timeSec);
            }
        }
    }

    private void drawSensorBadge(Canvas c, float x, float y, float w, float h, String label) {
        pFill.setColor(0xFF10141F);
        tmp.set(x, y, x + w, y + h);
        c.drawRoundRect(tmp, 6, 6, pFill);
        pStroke.setColor(0xFF334155);
        pStroke.setStrokeWidth(1.5f);
        c.drawRoundRect(tmp, 6, 6, pStroke);
        pText.setColor(0xFF94A3B8);
        pText.setTextSize(Math.max(8f, h * 0.48f));
        c.drawText(label, tmp.centerX(), tmp.centerY() + h * 0.17f, pText);
    }

    private static int panelActionForCell(int row, int col) {
        if (row == 0 && col == 0) return PadConfigStore.ACTION_BACK;
        if (row == 0 && col == 1) return PadConfigStore.ACTION_UP;
        if (row == 0 && col == 2) return PadConfigStore.ACTION_START;
        if (row == 1 && col == 0) return PadConfigStore.ACTION_LEFT;
        if (row == 1 && col == 2) return PadConfigStore.ACTION_RIGHT;
        if (row == 2 && col == 1) return PadConfigStore.ACTION_DOWN;
        return -1;
    }

    private void drawPanel(Canvas c, RectF r, int row, int col, int action,
                           boolean isTarget, boolean isPressed, boolean isBound,
                           PadConfigStore.PlayerPadConfig config, int playerAccent, float timeSec) {
        boolean isArrow = (action >= 0 && action <= 3);
        boolean isCornerAction = (action == PadConfigStore.ACTION_START || action == PadConfigStore.ACTION_BACK);
        boolean isCenter = (row == 1 && col == 1);

        int panelBaseColor;
        int panelAccent;
        if (isArrow) {
            panelAccent = laneColor(action);
            panelBaseColor = isPressed ? blend(0xFF1F2937, panelAccent, 0.72f)
                    : (isTarget ? blend(0xFF1B2336, panelAccent, 0.35f + 0.25f * (float) Math.sin(timeSec * 8f))
                    : 0xFF1B243B);
        } else if (isCornerAction) {
            panelAccent = (action == PadConfigStore.ACTION_START) ? 0xFF34D399 : 0xFFF59E0B;
            panelBaseColor = isPressed ? blend(0xFF1F2937, panelAccent, 0.7f)
                    : (isTarget ? blend(0xFF1A2030, panelAccent, 0.35f + 0.25f * (float) Math.sin(timeSec * 8f))
                    : 0xFF181E2E);
        } else if (isCenter) {
            panelAccent = playerAccent;
            panelBaseColor = 0xFF141926;
        } else {
            panelAccent = 0xFF334155;
            panelBaseColor = 0xFF151A26;
        }

        // Glow ring if active target or currently stepped on
        if (isTarget || isPressed) {
            float pulse = isPressed ? 1f : (0.55f + 0.45f * (float) Math.sin(timeSec * 8f));
            pGlow.setStyle(Paint.Style.STROKE);
            pGlow.setColor(((int) (pulse * 190) << 24) | (panelAccent & 0x00FFFFFF));
            pGlow.setStrokeWidth(isPressed ? 10f : 7f);
            tmp.set(r.left - 3, r.top - 3, r.right + 3, r.bottom + 3);
            c.drawRoundRect(tmp, 14, 14, pGlow);
        }

        // Panel polycarbonate fill
        pFill.setColor(panelBaseColor);
        c.drawRoundRect(r, 11, 11, pFill);

        // Subtle metallic screw dots in corners (authentic L-TEK aesthetic)
        pFill.setColor(0xFF475569);
        float sr = Math.max(2f, r.width() * 0.025f);
        float inset = r.width() * 0.10f;
        c.drawCircle(r.left + inset, r.top + inset, sr, pFill);
        c.drawCircle(r.right - inset, r.top + inset, sr, pFill);
        c.drawCircle(r.left + inset, r.bottom - inset, sr, pFill);
        c.drawCircle(r.right - inset, r.bottom - inset, sr, pFill);

        // Panel border
        pStroke.setColor(isTarget || isPressed ? panelAccent : (isBound ? blend(0xFF475569, panelAccent, 0.55f) : 0xFF334155));
        pStroke.setStrokeWidth(isTarget || isPressed ? 3.5f : 2f);
        c.drawRoundRect(r, 11, 11, pStroke);

        // Panel graphic
        if (isArrow) {
            drawArrowIcon(c, r.centerX(), r.centerY() - r.height() * 0.06f,
                    Math.min(r.width(), r.height()) * 0.54f, action,
                    isPressed ? Color.WHITE : (isTarget ? panelAccent : blend(panelAccent, 0xFF94A3B8, 0.25f)));
        } else if (isCornerAction) {
            pText.setColor(isPressed ? Color.WHITE : panelAccent);
            pText.setTextSize(Math.max(11f, r.height() * 0.18f));
            c.drawText(action == PadConfigStore.ACTION_START ? "START" : "BACK",
                    r.centerX(), r.centerY() - r.height() * 0.04f, pText);
        } else if (isCenter) {
            // Center L-TEK hexagon hub emblem
            pStroke.setColor(0x5538BDF8);
            pStroke.setStrokeWidth(2f);
            c.drawCircle(r.centerX(), r.centerY(), r.width() * 0.28f, pStroke);
            pText.setColor(0xFF94A3B8);
            pText.setTextSize(Math.max(10f, r.height() * 0.16f));
            c.drawText("P" + (playerAccent == 0xFF22D3EE ? "1" : "2"), r.centerX(), r.centerY() + r.height() * 0.05f, pText);
        } else {
            // Diagonal traction stripes on decorative bottom corners
            pStroke.setColor(0x2864748B);
            pStroke.setStrokeWidth(2f);
            c.drawLine(r.left + r.width() * 0.25f, r.bottom - r.height() * 0.25f,
                    r.right - r.width() * 0.25f, r.top + r.height() * 0.25f, pStroke);
        }

        // Bound label pill at bottom of active panels
        if (action >= 0) {
            String sub;
            if (isTarget) {
                sub = "STEP NOW!";
            } else if (config != null && config.bindings[action].isBound()) {
                sub = config.bindings[action].label;
                if (sub.length() > 11) sub = sub.substring(0, 10) + ".";
            } else {
                sub = isCornerAction ? "(optional)" : "---";
            }
            pText.setTextSize(Math.max(9f, r.height() * 0.135f));
            pText.setColor(isTarget ? Color.WHITE : (isBound ? 0xFFBAE6FD : 0xFF64748B));
            c.drawText(sub, r.centerX(), r.bottom - r.height() * 0.10f, pText);
        }
    }

    private void drawArrowIcon(Canvas c, float cx, float cy, float size, int lane, int color) {
        float r = size * 0.5f;
        arrowPath.reset();
        // Draw pointing UP, then rotate around center
        arrowPath.moveTo(0, -r);
        arrowPath.lineTo(r * 0.92f, -r * 0.02f);
        arrowPath.lineTo(r * 0.44f, -r * 0.02f);
        arrowPath.lineTo(r * 0.44f, r * 0.92f);
        arrowPath.lineTo(-r * 0.44f, r * 0.92f);
        arrowPath.lineTo(-r * 0.44f, -r * 0.02f);
        arrowPath.lineTo(-r * 0.92f, -r * 0.02f);
        arrowPath.close();

        float deg = 0f;
        if (lane == PadConfigStore.ACTION_LEFT) deg = -90f;
        else if (lane == PadConfigStore.ACTION_DOWN) deg = 180f;
        else if (lane == PadConfigStore.ACTION_RIGHT) deg = 90f;

        c.save();
        c.translate(cx, cy);
        c.rotate(deg);
        pFill.setColor(color);
        c.drawPath(arrowPath, pFill);
        pStroke.setColor(0x99FFFFFF);
        pStroke.setStrokeWidth(2f);
        c.drawPath(arrowPath, pStroke);
        c.restore();
    }

    public static int laneColor(int lane) {
        switch (lane) {
            case 0: return 0xFFFBBF24; // Left - Gold/Amber
            case 1: return 0xFF22D3EE; // Down - Cyan
            case 2: return 0xFFF43F5E; // Up - Magenta/Rose
            default: return 0xFF34D399; // Right - Emerald/Lime
        }
    }

    private static int blend(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (Color.red(c1) * (1 - t) + Color.red(c2) * t);
        int g = (int) (Color.green(c1) * (1 - t) + Color.green(c2) * t);
        int b = (int) (Color.blue(c1) * (1 - t) + Color.blue(c2) * t);
        return Color.rgb(r, g, b);
    }
}
