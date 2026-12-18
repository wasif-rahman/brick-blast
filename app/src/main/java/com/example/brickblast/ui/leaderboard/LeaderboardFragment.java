package com.example.brickblast.ui.leaderboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.brickblast.R;
import com.example.brickblast.data.UserRepository;
import com.example.brickblast.databinding.FragmentLeaderboardBinding;
import com.example.brickblast.model.UserProfile;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment 3: LIVE leaderboard from Firestore (Labs 10 + 12).
 *  - Query: users ordered by bestScore (highest first), top 20
 *  - addSnapshotListener(): Firestore calls us again EVERY time the data changes,
 *    so the list updates instantly when anybody gets a new best score.
 */
public class LeaderboardFragment extends Fragment {

    private FragmentLeaderboardBinding binding;
    private ListenerRegistration listener;   // used to stop listening when the screen closes

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentLeaderboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        UserRepository repo = new UserRepository();
        FirebaseUser me = repo.currentUser();
        LeaderboardAdapter adapter = new LeaderboardAdapter(me != null ? me.getUid() : null);
        binding.rvLeaderboard.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLeaderboard.setAdapter(adapter);

        listener = repo.leaderboardQuery().addSnapshotListener((snapshot, error) -> {
            if (binding == null) return;
            binding.progress.setVisibility(View.GONE);
            if (error != null || snapshot == null) {
                Toast.makeText(requireContext(), R.string.network_error, Toast.LENGTH_SHORT).show();
                return;
            }
            List<UserProfile> players = new ArrayList<>();
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                UserProfile p = doc.toObject(UserProfile.class);   // document -> Java object
                if (p != null) players.add(p);
            }
            adapter.setPlayers(players);
            binding.tvEmpty.setVisibility(players.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listener != null) listener.remove();   // stop live updates
        binding = null;
    }
}
