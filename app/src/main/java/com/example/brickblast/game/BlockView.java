package com.example.brickblast.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.brickblast.model.Block;

/**
 * CUSTOM VIEW that draws one piece (a Block).
 * Used in two places:
 *  - small, inside the 3 tray slots at the bottom of the game screen
 *  - full size, as the "floating" piece that follows your finger while dragging
 */
public class BlockView extends View {

    private Block block;
    private float cellSize;
    private final RectF cellRect = new RectF();

    public BlockView(Context context) { super(context); }
    public BlockView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); }

    /** Show this piece, drawing every square cellSize pixels wide. */
    public void setBlock(Block block, float cellSize) {
        this.block = block;
        this.cellSize = cellSize;
        requestLayout();   // size changed -> measure again
        invalidate();      // look changed -> draw again
    }

    public Block getBlock() { return block; }

    /** The view is exactly as big as the piece: columns x cellSize by rows x cellSize. */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (block == null) {
            setMeasuredDimension(0, 0);
            return;
        }
        setMeasuredDimension((int) (block.getCols() * cellSize), (int) (block.getRows() * cellSize));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (block == null) return;

        int color = BlockColors.get(block.getColorIndex());
        float gap = cellSize * BlockPainter.GAP_RATIO;
        for (int r = 0; r < block.getRows(); r++) {
            for (int c = 0; c < block.getCols(); c++) {
                if (block.isFilled(r, c)) {
                    cellRect.set(c * cellSize + gap, r * cellSize + gap,
                            (c + 1) * cellSize - gap, (r + 1) * cellSize - gap);
                    BlockPainter.drawBlock(canvas, cellRect, color, 255);
                }
            }
        }
    }
}
