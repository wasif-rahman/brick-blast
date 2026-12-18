package com.example.brickblast.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * MODEL CLASS: one puzzle piece that the player drags onto the board.
 *
 * A shape is stored as a 2D int array (rows x columns).
 *   1 = this square is part of the piece
 *   0 = empty space
 * Example: an L shape  {{1,0},
 *                       {1,1}}
 *
 * colorIndex points into the palette in game/BlockColors (1..7).
 */
public class Block {

    private final int[][] shape;
    private final int colorIndex;
    private boolean used;            // true once the piece has been placed on the board

    // ---------- Constructor ----------
    public Block(int[][] shape, int colorIndex) {
        this.shape = shape;
        this.colorIndex = colorIndex;
        this.used = false;
    }

    // ---------- Getters / Setters ----------
    public int[][] getShape() { return shape; }
    public int getRows() { return shape.length; }
    public int getCols() { return shape[0].length; }
    public int getColorIndex() { return colorIndex; }
    public boolean isUsed() { return used; }
    public void setUsed(boolean used) { this.used = used; }

    /** Returns true if the square at (r, c) inside this piece is filled. */
    public boolean isFilled(int r, int c) {
        return r >= 0 && r < getRows() && c >= 0 && c < getCols() && shape[r][c] == 1;
    }

    /** Number of filled squares (used for scoring: 1 point per square). */
    public int getCellCount() {
        int count = 0;
        for (int[] row : shape) {
            for (int value : row) {
                count += value;
            }
        }
        return count;
    }

    // =====================================================================
    //  SHAPE LIBRARY: all possible pieces (stored in an ArrayList)
    // =====================================================================
    private static final List<int[][]> SHAPES = new ArrayList<>();
    private static final Random RANDOM = new Random();
    public static final int COLOR_COUNT = 7;

    // A static block runs once, when the class is first used.
    static {
        // Single square
        SHAPES.add(new int[][]{{1}});

        // Straight lines of length 2, 3, 4 and 5 (horizontal + vertical)
        addWithRotations(new int[][]{{1, 1}}, 2);
        addWithRotations(new int[][]{{1, 1, 1}}, 2);
        addWithRotations(new int[][]{{1, 1, 1, 1}}, 2);
        addWithRotations(new int[][]{{1, 1, 1, 1, 1}}, 2);

        // Squares 2x2 and 3x3
        SHAPES.add(new int[][]{{1, 1}, {1, 1}});
        SHAPES.add(new int[][]{{1, 1, 1}, {1, 1, 1}, {1, 1, 1}});

        // Rectangle 2x3 (and 3x2)
        addWithRotations(new int[][]{{1, 1, 1}, {1, 1, 1}}, 2);

        // Small corner (3 squares), all 4 rotations
        addWithRotations(new int[][]{{1, 0}, {1, 1}}, 4);

        // Big corner (5 squares), all 4 rotations
        addWithRotations(new int[][]{{1, 0, 0}, {1, 0, 0}, {1, 1, 1}}, 4);

        // L shape (4 squares), all 4 rotations
        addWithRotations(new int[][]{{1, 0}, {1, 0}, {1, 1}}, 4);

        // T shape, all 4 rotations
        addWithRotations(new int[][]{{1, 1, 1}, {0, 1, 0}}, 4);

        // S and Z shapes (2 rotations each)
        addWithRotations(new int[][]{{0, 1, 1}, {1, 1, 0}}, 2);
        addWithRotations(new int[][]{{1, 1, 0}, {0, 1, 1}}, 2);
    }

    /** Adds a shape and its next (count - 1) clockwise rotations to the library. */
    private static void addWithRotations(int[][] shape, int count) {
        int[][] current = shape;
        for (int i = 0; i < count; i++) {
            SHAPES.add(current);
            current = rotateClockwise(current);
        }
    }

    /** Rotates a 2D array 90 degrees clockwise: new[c][rows-1-r] = old[r][c]. */
    private static int[][] rotateClockwise(int[][] shape) {
        int rows = shape.length;
        int cols = shape[0].length;
        int[][] rotated = new int[cols][rows];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                rotated[c][rows - 1 - r] = shape[r][c];
            }
        }
        return rotated;
    }

    /** Factory method: creates a new piece with a random shape and a random colour. */
    public static Block createRandomBlock() {
        int[][] shape = SHAPES.get(RANDOM.nextInt(SHAPES.size()));
        int colorIndex = 1 + RANDOM.nextInt(COLOR_COUNT);
        return new Block(shape, colorIndex);
    }

    public static int getShapeCount() {
        return SHAPES.size();
    }
}
