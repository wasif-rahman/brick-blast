package com.example.brickblast;

import java.util.Random;

public class Block {
    private final int[][] shape;
    private final int drawableResId;
    private boolean isUsed;

    public Block(int[][] shape, int drawableResId) {
        this.shape = shape;
        this.drawableResId = drawableResId;
        this.isUsed = false;
    }

    public int[][] getShape() {
        return shape;
    }

    public int getRows() {
        return shape.length;
    }

    public int getCols() {
        return shape[0].length;
    }

    public int getDrawableResId() {
        return drawableResId;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean used) {
        isUsed = used;
    }

    /**
     * Factory method to generate a random block shape from predefined shape templates.
     */
    public static Block createRandomBlock() {
        Random random = new Random();
        int shapeType = random.nextInt(10);
        int colorType = random.nextInt(6);

        int drawableResId;
        switch (colorType) {
            case 0:
                drawableResId = R.drawable.block_purple;
                break;
            case 1:
                drawableResId = R.drawable.block_blue;
                break;
            case 2:
                drawableResId = R.drawable.block_green;
                break;
            case 3:
                drawableResId = R.drawable.block_orange;
                break;
            case 4:
                drawableResId = R.drawable.block_yellow;
                break;
            default:
                drawableResId = R.drawable.block_pink;
                break;
        }

        int[][] shape;
        switch (shapeType) {
            case 0:
                // Single Square 1x1
                shape = new int[][]{{1}};
                break;
            case 1:
                // Horizontal Line 2x1
                shape = new int[][]{{1, 1}};
                break;
            case 2:
                // Horizontal Line 3x1
                shape = new int[][]{{1, 1, 1}};
                break;
            case 3:
                // Vertical Line 1x2
                shape = new int[][]{{1}, {1}};
                break;
            case 4:
                // Vertical Line 1x3
                shape = new int[][]{{1}, {1}, {1}};
                break;
            case 5:
                // Square Block 2x2
                shape = new int[][]{{1, 1}, {1, 1}};
                break;
            case 6:
                // L Shape 2x2
                shape = new int[][]{{1, 0}, {1, 1}};
                break;
            case 7:
                // Inverted L Shape 2x2
                shape = new int[][]{{0, 1}, {1, 1}};
                break;
            case 8:
                // T Shape 3x2
                shape = new int[][]{{1, 1, 1}, {0, 1, 0}};
                break;
            default:
                // L Corner 3x3
                shape = new int[][]{{1, 0, 0}, {1, 0, 0}, {1, 1, 1}};
                break;
        }

        return new Block(shape, drawableResId);
    }
}
