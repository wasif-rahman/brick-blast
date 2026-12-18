package com.example.brickblast.model;

import java.util.ArrayList;
import java.util.List;

/**
 * MODEL CLASS: what happened after the player placed one piece.
 * GameLogic fills this in, and GameActivity reads it to play the right
 * animations, sounds and vibrations.
 */
public class MoveResult {

    /** Squares where the piece was placed: each item is {row, col}. */
    private final List<int[]> placedCells = new ArrayList<>();

    /** Squares that were removed by a line clear: each item is {row, col, colorIndex}. */
    private final List<int[]> clearedCells = new ArrayList<>();

    private int linesCleared;   // rows + columns cleared by this move (the "combo")
    private int streak;         // how many moves in a row have cleared at least one line
    private int points;         // points earned by this move
    private boolean perfectClear; // board became completely empty

    public List<int[]> getPlacedCells() { return placedCells; }
    public List<int[]> getClearedCells() { return clearedCells; }

    public int getLinesCleared() { return linesCleared; }
    public void setLinesCleared(int linesCleared) { this.linesCleared = linesCleared; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public boolean isPerfectClear() { return perfectClear; }
    public void setPerfectClear(boolean perfectClear) { this.perfectClear = perfectClear; }
}
