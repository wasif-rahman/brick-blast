package com.example.brickblast.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.R;
import com.example.brickblast.data.MatchRepository;
import com.example.brickblast.databinding.ActivityMatchDetailBinding;
import com.example.brickblast.model.Match;
import com.example.brickblast.utils.InsetsHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.DateFormat;
import java.util.Date;

/**
 * READ one match (its id arrives through the Intent), with buttons to
 * UPDATE (opens EditMatchActivity) and DELETE (after an AlertDialog).
 */
public class MatchDetailActivity extends AppCompatActivity {

    public static final String EXTRA_MATCH_ID = "extra_match_id";

    private ActivityMatchDetailBinding binding;
    private MatchRepository repository;
    private int matchId;
    private Match match;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatchDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.scrollRoot);

        binding.header.tvHeaderTitle.setText(R.string.match_details);
        binding.header.btnHeaderBack.setOnClickListener(v -> finish());

        repository = new MatchRepository(this);
        matchId = getIntent().getIntExtra(EXTRA_MATCH_ID, -1);

        binding.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditMatchActivity.class);
            intent.putExtra(EXTRA_MATCH_ID, matchId);
            startActivity(intent);
        });
        binding.btnDelete.setOnClickListener(v -> confirmDelete());
    }

    /** LIFECYCLE: reload in onResume, so after editing we see the new title/note. */
    @Override
    protected void onResume() {
        super.onResume();
        repository.getById(matchId, result -> {
            if (result == null) {
                Toast.makeText(this, R.string.db_error, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            match = result;
            showMatch();
        });
    }

    private void showMatch() {
        binding.tvTitle.setText(match.getTitle());
        binding.tvDate.setText(DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT)
                .format(new Date(match.getDateMillis())));
        binding.tvScore.setText(String.valueOf(match.getScore()));
        binding.tvLines.setText(String.valueOf(match.getLinesCleared()));
        binding.tvCombo.setText("x" + match.getBestCombo());
        binding.tvStreak.setText("x" + match.getBestStreak());
        binding.tvMoves.setText(String.valueOf(match.getMoves()));
        String note = match.getNote();
        binding.tvNote.setText(note == null || note.isEmpty() ? getString(R.string.no_note) : note);
    }

    /** DELETE only after the user confirms in an AlertDialog. */
    private void confirmDelete() {
        if (match == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_match_title)
                .setMessage(getString(R.string.delete_match_message, match.getTitle()))
                .setIcon(R.drawable.ic_delete)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.btn_delete, (dialog, which) ->
                        repository.delete(match, rows -> {
                            if (rows != null && rows > 0) {
                                Toast.makeText(this, R.string.match_deleted, Toast.LENGTH_SHORT).show();
                                finish();   // back to the list, which reloads in onResume
                            } else {
                                Toast.makeText(this, R.string.db_error, Toast.LENGTH_SHORT).show();
                            }
                        }))
                .show();
    }
}
