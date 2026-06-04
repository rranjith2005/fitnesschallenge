package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.LeaderboardParticipant;
import java.util.List;
import java.util.Locale;

public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.ViewHolder> {

    private List<LeaderboardParticipant> participants;

    public ParticipantAdapter(List<LeaderboardParticipant> participants) {
        this.participants = participants;
    }

    public void updateParticipants(List<LeaderboardParticipant> newParticipants) {
        this.participants.clear();
        this.participants.addAll(newParticipants);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // TODO: Create an 'item_participant.xml' layout if you don't have one
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_leaderboard_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(participants.get(position), position + 1);
    }

    @Override
    public int getItemCount() {
        return participants.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvName, tvScore;
        ImageView ivAvatar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRank = itemView.findViewById(R.id.tv_rank);
            tvName = itemView.findViewById(R.id.name);
            tvScore = itemView.findViewById(R.id.score);
            ivAvatar = itemView.findViewById(R.id.ic_profile);
        }

        void bind(LeaderboardParticipant participant, int rank) {
            tvRank.setText(String.valueOf(rank));
            tvName.setText(participant.getFullName());
            tvScore.setText(String.format(Locale.getDefault(), "%,d", participant.getTotalScore()));
            ivAvatar.setImageResource(R.drawable.ic_user); // Use placeholder
        }
    }
}