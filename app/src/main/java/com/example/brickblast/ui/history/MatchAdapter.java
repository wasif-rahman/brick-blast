package com.example.brickblast.ui.history;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.brickblast.R;
import com.example.brickblast.databinding.ItemMatchBinding;
import com.example.brickblast.game.BlockColors;
import com.example.brickblast.model.Match;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * RecyclerView ADAPTER (Lab 7): turns each Match in the list into a card on screen.
 *  - onCreateViewHolder: inflates item_match.xml (only a few times, views get REUSED)
 *  - onBindViewHolder:   puts the data of item "position" into a recycled card
 *  - getItemCount:       how many items the list has
 */
public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {

    /** The fragment passes this in to know which item was tapped. */
    public interface OnMatchClickListener {
        void onMatchClick(Match match);
    }

    private final List<Match> matches = new ArrayList<>();
    private final OnMatchClickListener listener;

    public MatchAdapter(OnMatchClickListener listener) {
        this.listener = listener;
    }

    public void setMatches(List<Match> newMatches) {
        matches.clear();
        matches.addAll(newMatches);
        notifyDataSetChanged();   // tell the RecyclerView to redraw
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMatchBinding binding = ItemMatchBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MatchViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matches.get(position);
        ItemMatchBinding b = holder.binding;
        b.tvItemTitle.setText(match.getTitle());
        b.tvItemDate.setText(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(new Date(match.getDateMillis())));
        b.tvItemStats.setText(b.getRoot().getContext().getString(R.string.match_stats_format,
                match.getLinesCleared(), match.getBestCombo(), match.getBestStreak()));
        b.tvItemScore.setText(String.valueOf(match.getScore()));
        // Colourful bar on the left: a different block colour for each row
        b.viewColorBar.setBackgroundColor(BlockColors.get(1 + (match.getId() % 7)));
        b.getRoot().setOnClickListener(v -> listener.onMatchClick(match));
    }

    @Override
    public int getItemCount() {
        return matches.size();
    }

    /** VIEWHOLDER: keeps references to the views of one card so they are not searched again. */
    static class MatchViewHolder extends RecyclerView.ViewHolder {
        final ItemMatchBinding binding;

        MatchViewHolder(ItemMatchBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
