package com.example.brickblast.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.brickblast.R;
import com.example.brickblast.data.MatchRepository;
import com.example.brickblast.databinding.FragmentHistoryBinding;

/**
 * Fragment 2: READ all saved matches from Room, shown in a RecyclerView.
 * Search box filters by title, chips sort by date or score.
 * Tapping a card opens MatchDetailActivity (the id is sent with putExtra).
 */
public class HistoryFragment extends Fragment {

    private FragmentHistoryBinding binding;
    private MatchRepository repository;
    private MatchAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new MatchRepository(requireContext());

        adapter = new MatchAdapter(match -> {
            Intent intent = new Intent(requireContext(), MatchDetailActivity.class);
            intent.putExtra(MatchDetailActivity.EXTRA_MATCH_ID, match.getId());
            startActivity(intent);
        });
        binding.rvMatches.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMatches.setAdapter(adapter);

        // Reload when the search text changes
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) { loadMatches(); }
        });
        binding.chipGroupSort.setOnCheckedStateChangeListener((group, checkedIds) -> loadMatches());
    }

    /** LIFECYCLE: refresh the list every time this screen becomes visible (e.g. after an edit/delete). */
    @Override
    public void onResume() {
        super.onResume();
        loadMatches();
    }

    private void loadMatches() {
        if (binding == null) return;
        String search = binding.etSearch.getText() == null ? "" : binding.etSearch.getText().toString();
        int sort = binding.chipTop.isChecked() ? MatchRepository.SORT_HIGHEST : MatchRepository.SORT_NEWEST;

        repository.getAll(search, sort, matches -> {
            if (binding == null) return;          // screen was closed meanwhile
            if (matches == null) {
                Toast.makeText(requireContext(), R.string.db_error, Toast.LENGTH_SHORT).show();
                return;
            }
            adapter.setMatches(matches);
            // Empty list -> show the message instead
            binding.tvEmpty.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;   // avoid memory leaks: the fragment can outlive its view
    }
}
