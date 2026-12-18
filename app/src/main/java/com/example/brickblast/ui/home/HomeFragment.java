package com.example.brickblast.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.brickblast.R;
import com.example.brickblast.ui.game.GameActivity;
import com.example.brickblast.utils.ScoreManager;
import com.example.brickblast.utils.SessionManager;

/**
 * Fragment 1: Play screen. Uses findViewById() (Lab 3 style).
 */
public class HomeFragment extends Fragment {

    private TextView tvHighScore;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvHighScore = view.findViewById(R.id.tv_home_high_score);
        TextView tvGreeting = view.findViewById(R.id.tv_greeting);
        ImageView logo = view.findViewById(R.id.iv_logo);
        Button btnPlay = view.findViewById(R.id.btn_play);
        Button btnInstructions = view.findViewById(R.id.btn_instructions);

        String nickname = new SessionManager(requireContext()).getNickname();
        tvGreeting.setText(getString(R.string.greeting, nickname));

        // Gentle floating animation on the logo
        logo.animate().translationY(-12f).setDuration(1200).withEndAction(() ->
                logo.animate().translationY(0f).setDuration(1200).start()).start();

        btnPlay.setOnClickListener(v -> startActivity(new Intent(requireContext(), GameActivity.class)));
        btnInstructions.setOnClickListener(v -> startActivity(new Intent(requireContext(), InstructionsActivity.class)));
    }

    /** LIFECYCLE: onResume runs each time we come back (e.g. after a game), so the best score is fresh. */
    @Override
    public void onResume() {
        super.onResume();
        tvHighScore.setText(String.valueOf(new ScoreManager(requireContext()).getHighScore()));
    }
}
