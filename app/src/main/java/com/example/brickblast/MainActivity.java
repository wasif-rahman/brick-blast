package com.example.brickblast;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.ScoreManager;

public class MainActivity extends AppCompatActivity {

    private TextView tvHighScore;
    private ScoreManager scoreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        InsetsHelper.applySystemBarPadding(((android.view.ViewGroup) findViewById(android.R.id.content)).getChildAt(0));

        scoreManager = new ScoreManager(this);
        tvHighScore = findViewById(R.id.tv_home_high_score);
        Button btnPlay = findViewById(R.id.btn_play);
        Button btnInstructions = findViewById(R.id.btn_instructions);

        btnPlay.setOnClickListener(v -> startActivity(new Intent(this, GameActivity.class)));
        btnInstructions.setOnClickListener(v -> startActivity(new Intent(this, InstructionsActivity.class)));
    }

    /** onResume runs every time the screen comes back, so the best score is always fresh. */
    @Override
    protected void onResume() {
        super.onResume();
        tvHighScore.setText(String.valueOf(scoreManager.getHighScore()));
    }
}
