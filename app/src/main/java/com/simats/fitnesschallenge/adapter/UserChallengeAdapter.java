package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Challenge;
import java.util.List;
import java.util.Locale;

public class UserChallengeAdapter extends RecyclerView.Adapter<UserChallengeAdapter.ViewHolder> {

    private List<Challenge> challengeList;
    private OnChallengeClickListener listener;

    public interface OnChallengeClickListener {
        void onChallengeClick(Challenge challenge);
    }

    public UserChallengeAdapter(List<Challenge> challengeList, OnChallengeClickListener listener) {
        this.challengeList = challengeList;
        this.listener = listener;
    }

    public void updateChallenges(List<Challenge> newChallenges) {
        this.challengeList.clear();
        this.challengeList.addAll(newChallenges);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_challenge, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(challengeList.get(position), listener);
    }

    @Override
    public int getItemCount() { return challengeList.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView challengeImage, creatorAvatar;
        TextView challengeName, challengeDates, participantInfo, createdBy;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            challengeImage = itemView.findViewById(R.id.iv_challenge_image);
            creatorAvatar = itemView.findViewById(R.id.iv_creator_avatar);
            challengeName = itemView.findViewById(R.id.tv_challenge_name);
            challengeDates = itemView.findViewById(R.id.tv_challenge_dates);
            participantInfo = itemView.findViewById(R.id.tv_participant_info);
            createdBy = itemView.findViewById(R.id.tv_created_by);
        }

        public void bind(final Challenge challenge, final OnChallengeClickListener listener) {
            challengeName.setText(challenge.getTitle());
            String participants = String.format(Locale.getDefault(), "%d participant(s)", challenge.getParticipantCount());
            participantInfo.setText(participants);
            String dates = String.format(Locale.getDefault(), "%d-day challenge", challenge.getDuration());
            challengeDates.setText(dates);
            createdBy.setText("Created by: " + challenge.getCreatorName());

            // --- UPDATED: Uses the new default images ---
            creatorAvatar.setImageResource(R.drawable.ic_user); // Keep the user icon
            challengeImage.setImageResource(R.drawable.ic_challenge_default); // Use the new trophy icon
            // --------------------------------------------

            itemView.setOnClickListener(v -> listener.onChallengeClick(challenge));
        }
    }
}