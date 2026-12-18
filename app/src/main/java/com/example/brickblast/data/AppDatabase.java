package com.example.brickblast.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.brickblast.model.Match;

/**
 * The Room (SQLite) database of the app. The file "brickblast.db" stays on the phone,
 * so saved matches are still there after the app is closed and opened again.
 *
 * SINGLETON pattern: only ONE database object is created for the whole app.
 */
@Database(entities = {Match.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract MatchDao matchDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "brickblast.db").build();
                }
            }
        }
        return instance;
    }
}
