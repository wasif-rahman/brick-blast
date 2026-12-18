package com.example.brickblast.ui.auth;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.R;
import com.example.brickblast.ui.home.MainActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * SPLASH SCREEN (Lab 5): animated logo, then the AUTH-STATE CHECK (Lab 11):
 *   - already logged in  -> go straight to MainActivity
 *   - not logged in      -> go to LoginActivity
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1800;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openNext = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.iv_splash_logo);
        TextView title = findViewById(R.id.tv_splash_title);
        TextView subtitle = findViewById(R.id.tv_splash_subtitle);

        // Logo: starts small and turned, then pops to full size
        logo.setScaleX(0.2f);
        logo.setScaleY(0.2f);
        logo.setRotation(-90f);
        logo.setAlpha(0f);
        logo.animate().scaleX(1f).scaleY(1f).rotation(0f).alpha(1f)
                .setDuration(800).setInterpolator(new OvershootInterpolator(1.6f)).start();

        // Texts slide up and fade in, one after the other
        animateIn(title, 500);
        animateIn(subtitle, 750);

        handler.postDelayed(openNext, SPLASH_DELAY_MS);
    }

    private void animateIn(View view, long delay) {
        view.setAlpha(0f);
        view.setTranslationY(40f);
        view.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(500).start();
    }

    private void openNextScreen() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        Class<?> next = (user != null) ? MainActivity.class : LoginActivity.class;
        startActivity(new Intent(this, next));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();   // remove the splash so Back does not return to it
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(openNext);
    }
}
