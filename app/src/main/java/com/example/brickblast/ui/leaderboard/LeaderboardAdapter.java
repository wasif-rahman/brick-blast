package com.example.brickblast.ui.leaderboard;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.brickblast.R;
import com.example.brickblast.utils.ThemeHelper;
import com.example.brickblast.databinding.ItemLeaderboardBinding;
import com.example.brickblast.model.UserProfile;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the leaderboard rows. Avatars are loaded from the internet with Glide. */
public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.Holder> {

    private final List<UserProfile> players = new ArrayList<>();
    private final String myUid;

    public LeaderboardAdapter(String myUid) {
        this.myUid = myUid;
    }

    public void setPlayers(List<UserProfile> list) {
        players.clear();
        players.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemLeaderboardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        UserProfile p = players.get(position);
        ItemLeaderboardBinding b = holder.binding;
        int rank = position + 1;

        b.tvRank.setText(String.valueOf(rank));
        // Gold, silver, bronze for the top 3
        int rankAttr = rank == 1 ? R.attr.bb_gold
                : rank == 2 ? R.attr.bb_text_muted
                : rank == 3 ? R.attr.bb_warm : R.attr.bb_outline;
        b.tvRank.setTextColor(ThemeHelper.color(b.getRoot().getContext(), rankAttr));

        boolean isMe = p.getUid() != null && p.getUid().equals(myUid);
        String name = p.getNickname() + (isMe ? " " + b.getRoot().getContext().getString(R.string.you) : "");
        b.tvName.setText(name);
        b.tvGames.setText(b.getRoot().getContext().getString(R.string.games_format, p.getGamesPlayed()));
        b.tvBest.setText(String.valueOf(p.getBestScore()));
        b.card.setStrokeColor(ThemeHelper.color(b.getRoot().getContext(),
                isMe ? R.attr.bb_accent : R.attr.bb_card_stroke));

        // GLIDE: download the online image and show it (cached automatically)
        Glide.with(b.ivAvatar)
                .load(p.getAvatarUrl())
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(b.ivAvatar);
    }

    @Override
    public int getItemCount() {
        return players.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ItemLeaderboardBinding binding;

        Holder(ItemLeaderboardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
