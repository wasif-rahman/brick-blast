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
import com.example.brickblast.databinding.ActivitySignUpBinding;
import com.example.brickblast.model.UserProfile;
import com.example.brickblast.ui.home.MainActivity;
import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * SIGN UP (Labs 5 + 11 + 12):
 *  1. validate the form
 *  2. create the account in Firebase Authentication
 *  3. CREATE the user's profile document in Firestore
 */
public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.scrollRoot);

        binding.tvGoLogin.setText(Html.fromHtml(getString(R.string.have_account), Html.FROM_HTML_MODE_LEGACY));
        binding.tvGoLogin.setOnClickListener(v -> finish());   // back to Login
        binding.btnSignup.setOnClickListener(v -> attemptSignUp());
    }

    private boolean validate(String nickname, String email, String password, String confirm) {
        boolean ok = true;
        if (nickname.length() < 3 || nickname.length() > 15) {
            binding.tilNickname.setError(getString(R.string.err_nickname));
            ok = false;
        } else binding.tilNickname.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.err_email));
            ok = false;
        } else binding.tilEmail.setError(null);

        if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.err_password));
            ok = false;
        } else binding.tilPassword.setError(null);

        if (!confirm.equals(password)) {
            binding.tilConfirm.setError(getString(R.string.err_password_match));
            ok = false;
        } else binding.tilConfirm.setError(null);
        return ok;
    }

    private void attemptSignUp() {
        String nickname = text(binding.etNickname);
        String email = text(binding.etEmail);
        String password = text(binding.etPassword);
        String confirm = text(binding.etConfirm);
        if (!validate(nickname, email, password, confirm)) return;

        setLoading(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        setLoading(false);
                        return;
                    }
                    // CREATE the profile document in Firestore
                    UserProfile profile = new UserProfile(user.getUid(), nickname, email);
                    new UserRepository().createProfile(profile)
                            .addOnCompleteListener(task -> {
                                // Even if Firestore failed, the account exists, so continue
                                new SessionManager(this).saveSession(nickname, email);
                                Toast.makeText(this, R.string.signup_success, Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(this, MainActivity.class);
                                intent.putExtra(LoginActivity.EXTRA_NICKNAME, nickname);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSignup.setEnabled(!loading);
        binding.btnSignup.setAlpha(loading ? 0.5f : 1f);
    }

    private static String text(com.google.android.material.textfield.TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
