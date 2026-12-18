package com.example.brickblast;

import java.util.ArrayList;
import java.util.List;

public class GameLogic {
    public static final int GRID_SIZE = 8;
    private final int[][] board;
    private final List<Block> currentShapes;
    private int currentScore;

    public GameLogic() {
        this.board = new int[GRID_SIZE][GRID_SIZE];
        this.currentShapes = new ArrayList<>();
        this.currentScore = 0;
        resetGame();
    }

    public void resetGame() {
        for (int r = 0; r < GRID_SIZE; r++) {
            for (int c = 0; c < GRID_SIZE; c++) {
                board[r][c] = 0;
            }
        }
        this.currentScore = 0;
        generateNewShapes();
    }

    public int[][] getBoard() {
        return board;
    }

    public int getCell(int r, int c) {
        if (r >= 0 && r < GRID_SIZE && c >= 0 && c < GRID_SIZE) {
            return board[r][c];
        }
        return 0;
    }

    public List<Block> getCurrentShapes() {
        return currentShapes;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public void generateNewShapes() {
        currentShapes.clear();
        for (int i = 0; i < 3; i++) {
            currentShapes.add(Block.createRandomBlock());
        }
    }

    public boolean canPlaceBlock(Block block, int startRow, int startCol) {
        if (block == null || block.isUsed()) {
            return false;
        }

        int rows = block.getRows();
        int cols = block.getCols();

        if (startRow < 0 || startCol < 0 || startRow + rows > GRID_SIZE || startCol + cols > GRID_SIZE) {
            return false;
        }

        int[][] shape = block.getShape();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (shape[r][c] != 0 && board[startRow + r][startCol + c] != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean placeBlock(int shapeIndex, int startRow, int startCol) {
        if (shapeIndex < 0 || shapeIndex >= currentShapes.size()) {
            return false;
        }

        Block block = currentShapes.get(shapeIndex);
        if (!canPlaceBlock(block, startRow, startCol)) {
            return false;
        }

        int[][] shape = block.getShape();
        int rows = block.getRows();
        int cols = block.getCols();
        int placedCellCount = 0;

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (shape[r][c] != 0) {
                    board[startRow + r][startCol + c] = block.getDrawableResId();
                    placedCellCount++;
                }
            }
        }

        block.setUsed(true);

        // Rule 1: Award 1 point for every individual cell successfully placed
        currentScore += placedCellCount;

        // Rules 2, 3, 4: Clear completed rows and columns, award +10 points per line
        clearCompletedLines();

        // Check if all 3 shapes have been used, if so generate 3 new shapes
        if (areAllShapesUsed()) {
            generateNewShapes();
        }

        return true;
    }

    public List<Integer> getCompletedRows() {
        List<Integer> completedRows = new ArrayList<>();
        for (int r = 0; r < GRID_SIZE; r++) {
            boolean isFull = true;
            for (int c = 0; c < GRID_SIZE; c++) {
                if (board[r][c] == 0) {
                    isFull = false;
                    break;
                }
            }
            if (isFull) {
                completedRows.add(r);
            }
        }
        return completedRows;
    }

    public List<Integer> getCompletedColumns() {
        List<Integer> completedCols = new ArrayList<>();
        for (int c = 0; c < GRID_SIZE; c++) {
            boolean isFull = true;
            for (int r = 0; r < GRID_SIZE; r++) {
                if (board[r][c] == 0) {
                    isFull = false;
                    break;
                }
            }
            if (isFull) {
                completedCols.add(c);
            }
        }
        return completedCols;
    }

    public int clearCompletedLines() {
        List<Integer> fullRows = getCompletedRows();
        List<Integer> fullCols = getCompletedColumns();

        // Clear completed rows from board array
        for (int r : fullRows) {
            for (int c = 0; c < GRID_SIZE; c++) {
                board[r][c] = 0;
            }
        }

        // Clear completed columns from board array
        for (int c : fullCols) {
            for (int r = 0; r < GRID_SIZE; r++) {
                board[r][c] = 0;
            }
        }

        int totalLinesCleared = fullRows.size() + fullCols.size();
        if (totalLinesCleared > 0) {
            currentScore += totalLinesCleared * 10;
        }
        return totalLinesCleared;
    }

    public boolean areAllShapesUsed() {
        for (Block block : currentShapes) {
            if (block != null && !block.isUsed()) {
                return false;
            }
        }
        return true;
    }

    public boolean isGameOver() {
        for (Block block : currentShapes) {
            if (block != null && !block.isUsed()) {
                for (int r = 0; r < GRID_SIZE; r++) {
                    for (int c = 0; c < GRID_SIZE; c++) {
                        if (canPlaceBlock(block, r, c)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }
}
