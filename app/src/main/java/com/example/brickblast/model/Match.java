package com.example.brickblast.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * MODEL + ROOM ENTITY: one saved game in the match history.
 * @Entity tells Room to create a table "matches" with one column per field.
 * This is our MAIN CRUD data (Create, Read, Update, Delete).
 */
@Entity(tableName = "matches")
public class Match {

    @PrimaryKey(autoGenerate = true)   // Room gives every new row a unique id (1, 2, 3 ...)
    private int id;

    private String title;       // name the player gives the match, e.g. "Best run ever"
    private String note;        // optional comment
    private int score;
    private int linesCleared;
    private int bestCombo;
    private int bestStreak;
    private int moves;
    private long dateMillis;    // when the match was played

    // Room uses this empty constructor
    public Match() { }

    @Ignore   // Room uses the empty constructor; this one is for our own code
    public Match(String title, String note, int score, int linesCleared,
                 int bestCombo, int bestStreak, int moves, long dateMillis) {
        this.title = title;
        this.note = note;
        this.score = score;
        this.linesCleared = linesCleared;
        this.bestCombo = bestCombo;
        this.bestStreak = bestStreak;
        this.moves = moves;
        this.dateMillis = dateMillis;
    }

    // ---------- Getters and setters (Room needs them) ----------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getLinesCleared() { return linesCleared; }
    public void setLinesCleared(int linesCleared) { this.linesCleared = linesCleared; }
    public int getBestCombo() { return bestCombo; }
    public void setBestCombo(int bestCombo) { this.bestCombo = bestCombo; }
    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }
    public int getMoves() { return moves; }
    public void setMoves(int moves) { this.moves = moves; }
    public long getDateMillis() { return dateMillis; }
    public void setDateMillis(long dateMillis) { this.dateMillis = dateMillis; }
}
