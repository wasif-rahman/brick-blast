package com.example.brickblast.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.brickblast.model.Match;

import java.util.List;

/**
 * DAO = Data Access Object. We only write the method + SQL,
 * and Room generates the real code for us at compile time.
 */
@Dao
public interface MatchDao {

    @Insert                                   // CREATE
    long insert(Match match);

    @Query("SELECT * FROM matches WHERE title LIKE '%' || :search || '%' ORDER BY dateMillis DESC")
    List<Match> getNewestFirst(String search);        // READ (sorted by date)

    @Query("SELECT * FROM matches WHERE title LIKE '%' || :search || '%' ORDER BY score DESC")
    List<Match> getHighestScoreFirst(String search);  // READ (sorted by score)

    @Query("SELECT * FROM matches WHERE id = :id")
    Match getById(int id);                             // READ one

    @Update                                   // UPDATE
    int update(Match match);

    @Delete                                   // DELETE
    int delete(Match match);
}
