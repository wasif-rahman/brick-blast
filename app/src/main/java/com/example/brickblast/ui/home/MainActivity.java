package com.example.brickblast.ui.home;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.brickblast.R;
import com.example.brickblast.databinding.ActivityMainBinding;
import com.example.brickblast.ui.auth.LoginActivity;
import com.example.brickblast.ui.history.HistoryFragment;
import com.example.brickblast.ui.leaderboard.LeaderboardFragment;
import com.example.brickblast.ui.profile.ProfileFragment;
import com.example.brickblast.utils.SessionManager;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * HOME SCREEN with BOTTOM NAVIGATION (Lab 6).
 * It holds 4 fragments: Home, History, Leaderboard, Profile.
 * Tapping a tab swaps the fragment inside fragment_container using the FragmentManager.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyInsets();

        // Data from Login/SignUp sent with putExtra(); read it with getStringExtra()
        String nickname = getIntent().getStringExtra(LoginActivity.EXTRA_NICKNAME);
        if (nickname != null) {
            SessionManager session = new SessionManager(this);
            session.saveSession(nickname, session.getEmail());
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showFragment(new HomeFragment());
            } else if (id == R.id.nav_history) {
                showFragment(new HistoryFragment());
            } else if (id == R.id.nav_leaderboard) {
                showFragment(new LeaderboardFragment());
            } else if (id == R.id.nav_profile) {
                showFragment(new ProfileFragment());
            }
            return true;
        });

        // First launch: show Home. (After a rotation Android restores the fragment itself.)
        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    /** Replaces the fragment shown in the container (FragmentManager + FragmentTransaction). */
    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    /** Padding for the status bar on top and the navigation bar under the bottom menu. */
    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.fragmentContainer.setPadding(bars.left, bars.top, bars.right, 0);
            binding.bottomNav.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });
    }
}
