package com.example.brickblast.ui.history;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.R;
import com.example.brickblast.data.MatchRepository;
import com.example.brickblast.databinding.ActivityEditMatchBinding;
import com.example.brickblast.model.Match;
import com.example.brickblast.utils.InsetsHelper;

/**
 * UPDATE: the form opens PRE-FILLED with the saved title and note,
 * validates the input, then saves the changes to Room.
 */
public class EditMatchActivity extends AppCompatActivity {

    private ActivityEditMatchBinding binding;
    private MatchRepository repository;
    private Match match;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditMatchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.scrollRoot);

        binding.header.tvHeaderTitle.setText(R.string.edit_match);
        binding.header.btnHeaderBack.setOnClickListener(v -> finish());
        binding.btnSave.setEnabled(false);   // enabled once the data is loaded

        repository = new MatchRepository(this);
        int id = getIntent().getIntExtra(MatchDetailActivity.EXTRA_MATCH_ID, -1);
        repository.getById(id, result -> {
            if (result == null) {
                Toast.makeText(this, R.string.db_error, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            match = result;
            // Pre-fill the form
            binding.tvScoreInfo.setText(getString(R.string.points_format, match.getScore()));
            binding.etTitle.setText(match.getTitle());
            binding.etNote.setText(match.getNote());
            binding.btnSave.setEnabled(true);
        });

        binding.btnSave.setOnClickListener(v -> saveChanges());
    }

    private void saveChanges() {
        String title = binding.etTitle.getText() == null ? "" : binding.etTitle.getText().toString().trim();
        String note = binding.etNote.getText() == null ? "" : binding.etNote.getText().toString().trim();

        if (title.length() < 3 || title.length() > 30) {
            binding.tilTitle.setError(getString(R.string.err_title_length));
            return;
        }
        binding.tilTitle.setError(null);

        match.setTitle(title);
        match.setNote(note);
        repository.update(match, rows -> {
            if (rows != null && rows > 0) {
                Toast.makeText(this, R.string.match_updated, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.db_error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
