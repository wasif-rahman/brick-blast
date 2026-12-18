package com.example.brickblast.ui.home;

import com.example.brickblast.R;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.utils.InsetsHelper;

public class InstructionsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instructions);
        InsetsHelper.applySystemBarPadding(((android.view.ViewGroup) findViewById(android.R.id.content)).getChildAt(0));

        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());
    }
}
