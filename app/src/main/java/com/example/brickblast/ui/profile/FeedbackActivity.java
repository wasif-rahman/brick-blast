package com.example.brickblast.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.R;
import com.example.brickblast.databinding.ActivityFeedbackBinding;
import com.example.brickblast.model.Feedback;
import com.example.brickblast.utils.InsetsHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * FEEDBACK (Lab 9): saves a rating + message to Firebase REALTIME DATABASE.
 * push() creates a new child with a unique key under "feedback/".
 */
public class FeedbackActivity extends AppCompatActivity {

    private ActivityFeedbackBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFeedbackBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.scrollRoot);

        binding.header.tvHeaderTitle.setText(R.string.feedback_title);
        binding.header.btnHeaderBack.setOnClickListener(v -> finish());
        binding.btnSend.setOnClickListener(v -> sendFeedback());
    }

    private void sendFeedback() {
        int rating = (int) binding.ratingBar.getRating();
        String message = binding.etMessage.getText() == null ? "" : binding.etMessage.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, R.string.err_rating, Toast.LENGTH_SHORT).show();
            return;
        }
        if (message.length() < 5) {
            binding.tilMessage.setError(getString(R.string.err_feedback_length));
            return;
        }
        binding.tilMessage.setError(null);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        Feedback feedback = new Feedback(
                user != null ? user.getUid() : "guest",
                user != null ? user.getEmail() : "",
                rating, message);

        setLoading(true);
        try {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("feedback").push();
            ref.setValue(feedback.toMap())
                    .addOnSuccessListener(x -> {
                        Toast.makeText(this, R.string.feedback_sent, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        setLoading(false);
                        Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
                    });
        } catch (RuntimeException e) {
            // e.g. the Realtime Database URL is missing from google-services.json
            setLoading(false);
            Toast.makeText(this, R.string.network_error, Toast.LENGTH_LONG).show();
        }
    }

    private void setLoading(boolean loading) {
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSend.setEnabled(!loading);
    }
}
