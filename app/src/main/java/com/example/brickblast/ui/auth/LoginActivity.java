package com.example.brickblast.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.R;
import com.example.brickblast.data.UserRepository;
import com.example.brickblast.databinding.ActivityLoginBinding;
import com.example.brickblast.ui.home.MainActivity;
import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;

/**
 * LOGIN (Labs 5 + 11): validates the inputs, then signs in with
 * Firebase Authentication (email + password).
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_NICKNAME = "extra_nickname";

    private ActivityLoginBinding binding;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.scrollRoot);

        auth = FirebaseAuth.getInstance();
        binding.tvGoSignup.setText(Html.fromHtml(getString(R.string.no_account), Html.FROM_HTML_MODE_LEGACY));

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.tvGoSignup.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));
        binding.tvForgot.setOnClickListener(v -> sendPasswordReset());
    }

    /** Returns true if the inputs are OK; otherwise shows the error under the field. */
    private boolean validate(String email, String password) {
        boolean ok = true;
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.err_email));
            ok = false;
        } else {
            binding.tilEmail.setError(null);
        }
        if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.err_password));
            ok = false;
        } else {
            binding.tilPassword.setError(null);
        }
        return ok;
    }

    private void attemptLogin() {
        String email = text(binding.etEmail);
        String password = text(binding.etPassword);
        if (!validate(email, password)) return;

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> loadProfileAndOpenHome(email))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    /** Reads the nickname from Firestore, saves the session, then opens Home. */
    private void loadProfileAndOpenHome(String email) {
        UserRepository repo = new UserRepository();
        String uid = repo.currentUser().getUid();
        repo.userDoc(uid).get()
                .addOnCompleteListener(task -> {
                    String nickname = "Player";
                    if (task.isSuccessful() && task.getResult() != null
                            && task.getResult().getString("nickname") != null) {
                        nickname = task.getResult().getString("nickname");
                    }
                    new SessionManager(this).saveSession(nickname, email);
                    Toast.makeText(this, getString(R.string.login_success, nickname), Toast.LENGTH_SHORT).show();
                    openHome(nickname);
                });
    }

    private void openHome(String nickname) {
        // Send the nickname to MainActivity with putExtra (read there with getStringExtra)
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(EXTRA_NICKNAME, nickname);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void sendPasswordReset() {
        String email = text(binding.etEmail);
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.err_email));
            return;
        }
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> Toast.makeText(this, R.string.reset_sent, Toast.LENGTH_LONG).show())
                .addOnFailureListener(e -> Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show());
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!loading);
        binding.btnLogin.setAlpha(loading ? 0.5f : 1f);
    }

    private static String text(com.google.android.material.textfield.TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
