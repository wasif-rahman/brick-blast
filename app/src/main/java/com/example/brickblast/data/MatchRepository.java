package com.example.brickblast.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.brickblast.model.Match;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runs all database work on a BACKGROUND thread (Android does not allow database
 * work on the main/UI thread because it could freeze the screen), then sends the
 * result back to the main thread with a Handler so we can update the UI.
 */
public class MatchRepository {

    /** Simple callback: the screen gives us code to run when the result is ready. */
    public interface Callback<T> {
        void onResult(T result);
    }

    public static final int SORT_NEWEST = 0;
    public static final int SORT_HIGHEST = 1;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private final MatchDao dao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public MatchRepository(Context context) {
        dao = AppDatabase.getInstance(context).matchDao();
    }

    /** Runs the work in the background, and delivers the result (or null on error) on the main thread. */
    private <T> void run(java.util.concurrent.Callable<T> work, Callback<T> callback) {
        EXECUTOR.execute(() -> {
            T result;
            try {
                result = work.call();
            } catch (Exception e) {
                result = null;      // the screen shows an error Toast when it gets null
            }
            final T finalResult = result;
            if (callback != null) {
                mainHandler.post(() -> callback.onResult(finalResult));
            }
        });
    }

    public void insert(Match match, Callback<Long> callback) {
        run(() -> dao.insert(match), callback);
    }

    public void getAll(String search, int sortMode, Callback<List<Match>> callback) {
        String query = search == null ? "" : search.trim();
        run(() -> sortMode == SORT_HIGHEST ? dao.getHighestScoreFirst(query) : dao.getNewestFirst(query), callback);
    }

    public void getById(int id, Callback<Match> callback) {
        run(() -> dao.getById(id), callback);
    }

    public void update(Match match, Callback<Integer> callback) {
        run(() -> dao.update(match), callback);
    }

    public void delete(Match match, Callback<Integer> callback) {
        run(() -> dao.delete(match), callback);
    }
}
