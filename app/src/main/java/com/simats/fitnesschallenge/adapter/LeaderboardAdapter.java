package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.LeaderboardEntry; // UPDATED
import java.util.List;
import java.util.Locale;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {

    private List<LeaderboardEntry> leaderboardList; // UPDATED

    public LeaderboardAdapter(List<LeaderboardEntry> leaderboardList) { // UPDATED
        this.leaderboardList = leaderboardList;
    }

    // ADDED: Method to update the adapter with new data from the server
    public void updateLeaderboard(List<LeaderboardEntry> newEntries) {
        this.leaderboardList.clear();
        this.leaderboardList.addAll(newEntries);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leaderboard_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Pass the position + 1 to display the rank correctly (1, 2, 3...)
        holder.bind(leaderboardList.get(position), position + 1);
    }

    @Override
    public int getItemCount() {
        return leaderboardList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvName, tvScore;
        ImageView ivAvatar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tv_rank);
            tvName = itemView.findViewById(R.id.name);
            tvScore = itemView.findViewById(R.id.score);
            ivAvatar = itemView.findViewById(R.id.ic_profile);
        }

        // UPDATED: Bind method now uses the correct data from the new LeaderboardEntry model
        public void bind(LeaderboardEntry entry, int rank) {
            tvRank.setText(String.valueOf(rank));
            tvName.setText(entry.getFullName());
            // Format the score with commas for readability (e.g., 1,234)
            tvScore.setText(String.format(Locale.getDefault(), "%,d", entry.getTotalScore()));
            // Use a placeholder avatar for now
            ivAvatar.setImageResource(R.drawable.ic_user);
        }
    }
}