package com.example.brickblast.ui.game;

import com.example.brickblast.R;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.data.MatchRepository;
import com.example.brickblast.data.UserRepository;
import com.example.brickblast.model.Match;
import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.ScoreManager;
import com.example.brickblast.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseUser;

import android.widget.Toast;

import java.text.DateFormat;
import java.util.Date;

/**
 * Shows the final score and stats.
 * This screen uses findViewById() (the classic way, Lab 3) on purpose, so we can
 * compare it with View Binding used in GameActivity.
 * The results arrive from GameActivity through the Intent (getIntExtra).
 *
 * It also:
 *  - CREATES a Match in the Room database when the player taps "Save match"
 *  - sends the score to Firestore (best score + games played) for the leaderboard
 */
public class GameOverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.game_over_content));

        // 1) Read the data sent by GameActivity with putExtra()
        Intent data = getIntent();
        int finalScore = data.getIntExtra(GameActivity.EXTRA_SCORE, 0);
        int lines = data.getIntExtra(GameActivity.EXTRA_LINES, 0);
        int bestCombo = data.getIntExtra(GameActivity.EXTRA_BEST_COMBO, 0);
        int bestStreak = data.getIntExtra(GameActivity.EXTRA_BEST_STREAK, 0);
        int moves = data.getIntExtra(GameActivity.EXTRA_MOVES, 0);

        // 2) Save the high score (SharedPreferences)
        ScoreManager scoreManager = new ScoreManager(this);
        boolean isNewRecord = scoreManager.checkAndSaveHighScore(finalScore);

        // 3) Find the views and show the values
        TextView tvFinalScore = findViewById(R.id.tv_final_score);
        TextView tvHighScore = findViewById(R.id.tv_high_score);
        TextView tvBadge = findViewById(R.id.tv_new_high_score_badge);
        TextView tvLines = findViewById(R.id.tv_stat_lines);
        TextView tvCombo = findViewById(R.id.tv_stat_combo);
        TextView tvStreak = findViewById(R.id.tv_stat_streak);
        Button btnPlayAgain = findViewById(R.id.btn_play_again);
        Button btnHome = findViewById(R.id.btn_home);

        tvFinalScore.setText(String.valueOf(finalScore));
        tvHighScore.setText(getString(R.string.best_score_label) + ": " + scoreManager.getHighScore());
        tvLines.setText(String.valueOf(lines));
        tvCombo.setText("x" + bestCombo);
        tvStreak.setText("x" + bestStreak);

        if (isNewRecord && finalScore > 0) {
            tvBadge.setVisibility(View.VISIBLE);
            tvBadge.animate().scaleX(1.15f).scaleY(1.15f).setDuration(500)
                    .withEndAction(() -> tvBadge.animate().scaleX(1f).scaleY(1f).setDuration(500).start())
                    .start();
        }

        // 4) Save form (CREATE in Room)
        TextInputLayout tilTitle = findViewById(R.id.til_title);
        TextInputEditText etTitle = findViewById(R.id.et_title);
        TextInputEditText etNote = findViewById(R.id.et_note);
        Button btnSave = findViewById(R.id.btn_save_match);
        etTitle.setText(getString(R.string.app_name) + " · "
                + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date()));

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
            String note = etNote.getText() == null ? "" : etNote.getText().toString().trim();
            if (title.length() < 3 || title.length() > 30) {
                tilTitle.setError(getString(R.string.err_title_length));   // validation error
                return;
            }
            tilTitle.setError(null);
            btnSave.setEnabled(false);

            Match match = new Match(title, note, finalScore, lines, bestCombo, bestStreak, moves,
                    System.currentTimeMillis());
            new MatchRepository(this).insert(match, id -> {
                if (id != null && id > 0) {
                    Toast.makeText(this, R.string.match_saved, Toast.LENGTH_SHORT).show();
                    findViewById(R.id.layout_save).setVisibility(View.GONE);
                } else {
                    btnSave.setEnabled(true);
                    Toast.makeText(this, R.string.db_error, Toast.LENGTH_SHORT).show();
                }
            });
        });

        // 5) Send the score to Firestore for the leaderboard (only when logged in)
        UserRepository userRepository = new UserRepository();
        FirebaseUser user = userRepository.currentUser();
        if (user != null) {
            SessionManager session = new SessionManager(this);
            userRepository.submitScore(user.getUid(), session.getNickname(), user.getEmail(), finalScore);
        }

        // 6) Buttons
        btnPlayAgain.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });
        btnHome.setOnClickListener(v -> finish());   // goes back to the screen below (home)
    }
}
