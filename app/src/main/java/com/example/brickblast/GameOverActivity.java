package com.example.brickblast;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GameOverActivity extends AppCompatActivity {

    public static final String EXTRA_FINAL_SCORE = "extra_final_score";

    private ScoreManager scoreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        scoreManager = new ScoreManager(this);

        TextView tvFinalScore = findViewById(R.id.tv_final_score);
        TextView tvHighScore = findViewById(R.id.tv_high_score);
        TextView tvNewHighScoreBadge = findViewById(R.id.tv_new_high_score_badge);
        Button btnPlayAgain = findViewById(R.id.btn_play_again);
        Button btnHome = findViewById(R.id.btn_home);

        int finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, scoreManager.getCurrentScore());
        boolean isNewRecord = scoreManager.checkAndSaveHighScore(finalScore);
        int highScore = scoreManager.getHighScore();

        tvFinalScore.setText(String.valueOf(finalScore));
        tvHighScore.setText(String.valueOf(highScore));

        if (isNewRecord && finalScore > 0) {
            tvNewHighScoreBadge.setVisibility(View.VISIBLE);
        } else {
            tvNewHighScoreBadge.setVisibility(View.GONE);
        }

        btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(GameOverActivity.this, GameActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(GameOverActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
