package com.example.brickblast;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.ScoreManager;

/**
 * Shows the final score and stats.
 * This screen uses findViewById() (the classic way, Lab 3) on purpose, so we can
 * compare it with View Binding used in GameActivity.
 * The results arrive from GameActivity through the Intent (getIntExtra).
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

        // 4) Buttons
        btnPlayAgain.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });
        btnHome.setOnClickListener(v -> finish());   // goes back to the screen below (home)
    }
}
