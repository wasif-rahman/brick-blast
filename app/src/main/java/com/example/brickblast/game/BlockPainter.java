package com.example.brickblast.game;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Draws ONE shiny 3D-looking block square on a Canvas.
 * Used by both BoardView (the 8x8 board) and BlockView (the pieces),
 * so every block in the game looks the same.
 *
 * A block is drawn in 3 layers:
 *   1. a dark rounded square  (the bottom "edge" / shadow)
 *   2. a lighter gradient face on top of it (the main colour)
 *   3. a thin white shine near the top (the glossy highlight)
 */
public final class BlockPainter {

    /** Space between squares, as a fraction of the square size. */
    public static final float GAP_RATIO = 0.05f;

    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF TEMP = new RectF();
    private static final int EMPTY_OUTER = Color.parseColor("#221F52");
    private static final int EMPTY_INNER = Color.parseColor("#1A1842");

    private BlockPainter() { }

    /**
     * @param rect  where to draw the square
     * @param color base colour of the block
     * @param alpha 0 (invisible) .. 255 (solid)
     */
    public static void drawBlock(Canvas canvas, RectF rect, int color, int alpha) {
        float w = rect.width();
        float h = rect.height();
        float radius = w * 0.18f;

        // 1) Dark bottom edge
        PAINT.setShader(null);
        PAINT.setColor(BlockColors.darken(color, 0.62f));
        PAINT.setAlpha(alpha);
        canvas.drawRoundRect(rect, radius, radius, PAINT);

        // 2) Main face with a top-to-bottom gradient (light -> base colour)
        TEMP.set(rect.left, rect.top, rect.right, rect.bottom - h * 0.11f);
        PAINT.setShader(new LinearGradient(0, TEMP.top, 0, TEMP.bottom,
                BlockColors.lighten(color, 0.28f), color, Shader.TileMode.CLAMP));
        PAINT.setAlpha(alpha);
        canvas.drawRoundRect(TEMP, radius, radius, PAINT);

        // 3) Glossy shine
        PAINT.setShader(null);
        PAINT.setColor(Color.WHITE);
        PAINT.setAlpha((int) (alpha * 0.32f));
        TEMP.set(rect.left + w * 0.16f, rect.top + h * 0.10f,
                rect.right - w * 0.16f, rect.top + h * 0.24f);
        canvas.drawRoundRect(TEMP, h * 0.07f, h * 0.07f, PAINT);
    }

    /** Draws an empty board square (dark, slightly lighter border). */
    public static void drawEmptyCell(Canvas canvas, RectF rect) {
        float radius = rect.width() * 0.16f;
        PAINT.setShader(null);
        PAINT.setColor(EMPTY_OUTER);
        canvas.drawRoundRect(rect, radius, radius, PAINT);
        PAINT.setColor(EMPTY_INNER);
        TEMP.set(rect.left + rect.width() * 0.08f, rect.top + rect.height() * 0.08f,
                rect.right - rect.width() * 0.08f, rect.bottom - rect.height() * 0.08f);
        canvas.drawRoundRect(TEMP, radius * 0.8f, radius * 0.8f, PAINT);
    }

    /** Draws a white glow square (used for the flash when lines are cleared). */
    public static void drawFlash(Canvas canvas, RectF rect, int alpha) {
        float radius = rect.width() * 0.18f;
        PAINT.setShader(null);
        PAINT.setColor(Color.WHITE);
        PAINT.setAlpha(alpha);
        canvas.drawRoundRect(rect, radius, radius, PAINT);
    }
}
