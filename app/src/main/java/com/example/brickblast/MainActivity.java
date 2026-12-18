package com.example.brickblast;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvHighScore;
    private ScoreManager scoreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        scoreManager = new ScoreManager(this);

        tvHighScore = findViewById(R.id.tv_home_high_score);
        Button btnPlay = findViewById(R.id.btn_play);
        Button btnInstructions = findViewById(R.id.btn_instructions);

        btnPlay.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            startActivity(intent);
        });

        btnInstructions.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, InstructionsActivity.class);
            startActivity(intent);
        });

        updateHighScoreDisplay();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHighScoreDisplay();
    }

    private void updateHighScoreDisplay() {
        int highScore = scoreManager.getHighScore();
        tvHighScore.setText(String.valueOf(highScore));
    }
}
