package com.example.brickblast.game;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.brickblast.R;
import com.example.brickblast.model.Block;
import com.example.brickblast.utils.ThemeHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * CUSTOM VIEW that draws the 8x8 board itself using Canvas (in onDraw).
 *
 * Why a custom view instead of 64 small Views?
 *  - much smoother: when something changes we call invalidate() and
 *    Android calls onDraw() again to redraw the board
 *  - we can draw the ghost preview, line highlights and animations easily
 */
public class BoardView extends View {

    private static final int SIZE = GameLogic.GRID_SIZE;

    private GameLogic gameLogic;
    private float cellSize;
    private final RectF cellRect = new RectF();

    // ---- Ghost preview while the player drags a piece ----
    private Block previewBlock;
    private int previewRow;
    private int previewCol;
    private boolean[] previewFullRows = new boolean[SIZE];
    private boolean[] previewFullCols = new boolean[SIZE];

    // ---- "Pop" animation for squares that were just placed ----
    private final boolean[][] popping = new boolean[SIZE][SIZE];
    private float popProgress = 1f;

    // ---- Clear animation: squares that were removed {row, col, colour} ----
    private final List<int[]> clearingCells = new ArrayList<>();
    private float clearProgress = 1f;

    // Empty-square colours, read from the current theme
    private int cellOuter;
    private int cellInner;

    public BoardView(Context context) { super(context); loadThemeColors(); }
    public BoardView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); loadThemeColors(); }

    private void loadThemeColors() {
        cellOuter = ThemeHelper.color(getContext(), R.attr.bb_cell_outer);
        cellInner = ThemeHelper.color(getContext(), R.attr.bb_cell_inner);
    }

    public void setGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        invalidate();
    }

    public float getCellSize() { return cellSize; }

    /** Keep the board square: height = width (but never taller than the space we have). */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = width;
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED && height > 0) {
            size = Math.min(width, height);
        }
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        cellSize = (w - getPaddingLeft() - getPaddingRight()) / (float) SIZE;
    }

    /**
     * Converts a point on the SCREEN into a board square.
     * @return {row, col} (may be outside 0..7 if the point is off the board)
     */
    public int[] screenPointToCell(float screenX, float screenY) {
        int[] location = new int[2];
        getLocationOnScreen(location);
        float x = screenX - location[0] - getPaddingLeft();
        float y = screenY - location[1] - getPaddingTop();
        return new int[]{(int) Math.floor(y / cellSize), (int) Math.floor(x / cellSize)};
    }

    // ===================== Preview =====================

    /** Show a see-through copy of the piece where it would land, and highlight lines that would clear. */
    public void showPreview(Block block, int row, int col) {
        if (block == previewBlock && row == previewRow && col == previewCol) {
            return;     // nothing changed, no need to redraw
        }
        previewBlock = block;
        previewRow = row;
        previewCol = col;
        boolean[][] lines = gameLogic.findLinesToClear(block, row, col);
        previewFullRows = lines[0];
        previewFullCols = lines[1];
        invalidate();
    }

    public void clearPreview() {
        if (previewBlock == null) return;
        previewBlock = null;
        invalidate();
    }

    private boolean isPreviewCell(int r, int c) {
        return previewBlock != null && previewBlock.isFilled(r - previewRow, c - previewCol);
    }

    private boolean isPreviewLine(int r, int c) {
        return previewBlock != null && (previewFullRows[r] || previewFullCols[c]);
    }

    // ===================== Animations =====================

    /** Placed squares quickly grow with a little bounce. */
    public void playPlaceAnimation(List<int[]> cells) {
        for (int[] cell : cells) {
            popping[cell[0]][cell[1]] = true;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(220);
        animator.setInterpolator(new OvershootInterpolator(2.5f));
        animator.addUpdateListener(a -> {
            popProgress = (float) a.getAnimatedValue();
            if (a.getAnimatedFraction() >= 1f) {
                for (int r = 0; r < SIZE; r++) {
                    for (int c = 0; c < SIZE; c++) popping[r][c] = false;
                }
            }
            invalidate();
        });
        animator.start();
    }

    /** Cleared squares flash white, then shrink and fade away. */
    public void playClearAnimation(List<int[]> cells) {
        clearingCells.clear();
        clearingCells.addAll(cells);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(450);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            clearProgress = (float) a.getAnimatedValue();
            if (clearProgress >= 1f) clearingCells.clear();
            invalidate();
        });
        animator.start();
    }

    // ===================== Drawing =====================

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (gameLogic == null || cellSize <= 0) return;

        int[][] board = gameLogic.getBoard();
        int previewColor = previewBlock != null ? BlockColors.get(previewBlock.getColorIndex()) : 0;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                setCellRect(r, c, 1f);
                int value = board[r][c];

                if (value != 0) {
                    // A filled square. If its line is about to be cleared, show it in the
                    // dragged piece's colour so the player sees the line will "pop".
                    int color = isPreviewLine(r, c) ? previewColor : BlockColors.get(value);
                    if (popping[r][c]) setCellRect(r, c, 0.6f + 0.4f * popProgress);
                    BlockPainter.drawBlock(canvas, cellRect, color, 255);
                } else {
                    BlockPainter.drawEmptyCell(canvas, cellRect, cellOuter, cellInner);
                    if (isPreviewCell(r, c)) {
                        // Ghost: brighter if this move clears a line
                        int alpha = isPreviewLine(r, c) ? 235 : 120;
                        BlockPainter.drawBlock(canvas, cellRect, previewColor, alpha);
                    }
                }
            }
        }

        // Squares being cleared are drawn on top of everything
        if (!clearingCells.isEmpty()) {
            float p = clearProgress;
            int alpha = (int) (255 * (1f - p));
            for (int[] cell : clearingCells) {
                setCellRect(cell[0], cell[1], 1f - 0.7f * p);
                BlockPainter.drawBlock(canvas, cellRect, BlockColors.get(cell[2]), alpha);
                BlockPainter.drawFlash(canvas, cellRect, (int) (200 * Math.max(0f, 1f - p * 2.5f)));
            }
        }
    }

    /** Works out the rectangle for square (r, c), scaled around its centre. */
    private void setCellRect(int r, int c, float scale) {
        float gap = cellSize * BlockPainter.GAP_RATIO;
        float left = getPaddingLeft() + c * cellSize + gap;
        float top = getPaddingTop() + r * cellSize + gap;
        float size = cellSize - 2 * gap;
        float inset = size * (1f - scale) / 2f;
        cellRect.set(left + inset, top + inset, left + size - inset, top + size - inset);
    }
}
