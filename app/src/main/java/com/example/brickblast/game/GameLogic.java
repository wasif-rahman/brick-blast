package com.example.brickblast.game;

import com.example.brickblast.model.Block;
import com.example.brickblast.model.MoveResult;

import java.util.ArrayList;
import java.util.List;

/**
 * The "brain" of the game. It has NO Android UI code, only the rules:
 *  - the 8x8 board (a 2D int array: 0 = empty, 1..7 = colour of the block)
 *  - the 3 pieces the player can use right now
 *  - placing a piece, clearing full rows/columns, scoring, game over
 *
 * SCORING RULES
 *  - 1 point for every square placed
 *  - Combo: clearing N lines in ONE move gives 10 x N x N points
 *           (1 line = 10, 2 lines = 40, 3 lines = 90 ...)
 *  - Streak: clearing lines on moves back to back multiplies the line
 *           points by the streak (x2, x3 ... up to x5)
 *  - Perfect clear: an empty board after a clear gives +100
 */
public class GameLogic {

    public static final int GRID_SIZE = 8;
    public static final int PIECES_PER_ROUND = 3;
    private static final int MAX_STREAK_MULTIPLIER = 5;
    private static final int PERFECT_CLEAR_BONUS = 100;

    private final int[][] board = new int[GRID_SIZE][GRID_SIZE];
    private final List<Block> currentShapes = new ArrayList<>();

    private int score;
    private int streak;
    // Statistics for the match history
    private int totalLinesCleared;
    private int bestCombo;
    private int bestStreak;
    private int movesMade;

    public GameLogic() {
        resetGame();
    }

    /** Empties the board, resets the score and deals 3 new pieces. */
    public void resetGame() {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                board[r][c] = 0;
            }
        }
        score = 0;
        streak = 0;
        totalLinesCleared = 0;
        bestCombo = 0;
        bestStreak = 0;
        movesMade = 0;
        generateNewShapes();
    }

    // ---------------- Getters ----------------
    public int[][] getBoard() { return board; }
    public List<Block> getCurrentShapes() { return currentShapes; }
    public int getScore() { return score; }
    public int getStreak() { return streak; }
    public int getTotalLinesCleared() { return totalLinesCleared; }
    public int getBestCombo() { return bestCombo; }
    public int getBestStreak() { return bestStreak; }
    public int getMovesMade() { return movesMade; }

    public Block getShape(int index) {
        if (index < 0 || index >= currentShapes.size()) {
            return null;
        }
        return currentShapes.get(index);
    }

    /**
     * Deals 3 new random pieces. To be fair, we try a few times to make sure
     * at least one of them fits on the current board.
     */
    private void generateNewShapes() {
        for (int attempt = 0; attempt < 15; attempt++) {
            currentShapes.clear();
            for (int i = 0; i < PIECES_PER_ROUND; i++) {
                currentShapes.add(Block.createRandomBlock());
            }
            if (!isGameOver()) {
                return;
            }
        }
    }

    /** Can this piece go with its top-left corner at (startRow, startCol)? */
    public boolean canPlaceBlock(Block block, int startRow, int startCol) {
        if (block == null || block.isUsed()) {
            return false;
        }
        if (startRow < 0 || startCol < 0
                || startRow + block.getRows() > GRID_SIZE
                || startCol + block.getCols() > GRID_SIZE) {
            return false;   // piece would stick out of the board
        }
        for (int r = 0; r < block.getRows(); r++) {
            for (int c = 0; c < block.getCols(); c++) {
                if (block.isFilled(r, c) && board[startRow + r][startCol + c] != 0) {
                    return false;   // that square is already taken
                }
            }
        }
        return true;
    }

    /**
     * Places piece number shapeIndex on the board.
     * @return what happened (for animations), or null if the move is not allowed.
     */
    public MoveResult placeBlock(int shapeIndex, int startRow, int startCol) {
        Block block = getShape(shapeIndex);
        if (!canPlaceBlock(block, startRow, startCol)) {
            return null;
        }

        MoveResult result = new MoveResult();

        // 1) Copy the piece's squares into the board
        for (int r = 0; r < block.getRows(); r++) {
            for (int c = 0; c < block.getCols(); c++) {
                if (block.isFilled(r, c)) {
                    board[startRow + r][startCol + c] = block.getColorIndex();
                    result.getPlacedCells().add(new int[]{startRow + r, startCol + c});
                }
            }
        }
        block.setUsed(true);
        movesMade++;
        int points = block.getCellCount();

        // 2) Find and clear full rows and columns
        int lines = clearCompletedLines(result.getClearedCells());

        // 3) Combo + streak scoring
        if (lines > 0) {
            streak++;
            int multiplier = Math.min(streak, MAX_STREAK_MULTIPLIER);
            points += 10 * lines * lines * multiplier;
            if (isBoardEmpty()) {
                points += PERFECT_CLEAR_BONUS;
                result.setPerfectClear(true);
            }
            totalLinesCleared += lines;
            bestCombo = Math.max(bestCombo, lines);
            bestStreak = Math.max(bestStreak, streak);
        } else {
            streak = 0;   // no line cleared -> streak is broken
        }

        score += points;
        result.setLinesCleared(lines);
        result.setStreak(streak);
        result.setPoints(points);

        // 4) All 3 pieces used? Deal 3 new ones.
        if (areAllShapesUsed()) {
            generateNewShapes();
        }
        return result;
    }

    /**
     * Clears every full row and column.
     * @param clearedOut receives {row, col, colour} of every removed square (for the animation)
     * @return number of lines cleared
     */
    private int clearCompletedLines(List<int[]> clearedOut) {
        List<Integer> fullRows = new ArrayList<>();
        List<Integer> fullCols = new ArrayList<>();
        for (int i = 0; i < GRID_SIZE; i++) {
            if (isRowFull(i)) fullRows.add(i);
            if (isColFull(i)) fullCols.add(i);
        }

        // Mark squares to clear first (a square can be in a full row AND a full column)
        boolean[][] toClear = new boolean[GRID_SIZE][GRID_SIZE];
        for (int r : fullRows) {
            for (int c = 0; c < GRID_SIZE; c++) toClear[r][c] = true;
        }
        for (int c : fullCols) {
            for (int r = 0; r < GRID_SIZE; r++) toClear[r][c] = true;
        }

        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                if (toClear[r][c]) {
                    clearedOut.add(new int[]{r, c, board[r][c]});
                    board[r][c] = 0;
                }
            }
        }
        return fullRows.size() + fullCols.size();
    }

    private boolean isRowFull(int r) {
        for (int c = 0; c < GRID_SIZE; c++) {
            if (board[r][c] == 0) return false;
        }
        return true;
    }

    private boolean isColFull(int c) {
        for (int r = 0; r < GRID_SIZE; r++) {
            if (board[r][c] == 0) return false;
        }
        return true;
    }

    private boolean isBoardEmpty() {
        for (int[] row : board) {
            for (int value : row) {
                if (value != 0) return false;
            }
        }
        return true;
    }

    /**
     * Used for the preview while dragging: which rows / columns WOULD become
     * full if the piece was dropped here? (The board is not changed.)
     * @return array of 2 boolean arrays: [0] = rows, [1] = columns
     */
    public boolean[][] findLinesToClear(Block block, int startRow, int startCol) {
        boolean[] rows = new boolean[GRID_SIZE];
        boolean[] cols = new boolean[GRID_SIZE];
        for (int i = 0; i < GRID_SIZE; i++) {
            rows[i] = true;
            cols[i] = true;
        }
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                boolean filled = board[r][c] != 0
                        || block.isFilled(r - startRow, c - startCol);
                if (!filled) {
                    rows[r] = false;
                    cols[c] = false;
                }
            }
        }
        return new boolean[][]{rows, cols};
    }

    public boolean areAllShapesUsed() {
        for (Block block : currentShapes) {
            if (!block.isUsed()) return false;
        }
        return true;
    }

    /** Game over = none of the unused pieces fits anywhere on the board. */
    public boolean isGameOver() {
        for (Block block : currentShapes) {
            if (block.isUsed()) continue;
            for (int r = 0; r < GRID_SIZE; r++) {
                for (int c = 0; c < GRID_SIZE; c++) {
                    if (canPlaceBlock(block, r, c)) return false;
                }
            }
        }
        return true;
    }

    /** True if this particular piece can go somewhere (used to dim pieces that don't fit). */
    public boolean canPlaceAnywhere(Block block) {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                if (canPlaceBlock(block, r, c)) return true;
            }
        }
        return false;
    }
}
