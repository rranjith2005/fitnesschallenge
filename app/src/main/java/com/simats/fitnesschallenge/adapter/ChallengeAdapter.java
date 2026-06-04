package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Challenge;

import java.util.List;

public class ChallengeAdapter extends RecyclerView.Adapter<ChallengeAdapter.ChallengeViewHolder> {

    private List<Challenge> challengeList;
    // ADDED: A listener to communicate clicks back to the activity
    private OnJoinClickListener listener;

    // ADDED: Interface definition for the click listener
    public interface OnJoinClickListener {
        void onJoinButtonClick(Challenge challenge);
    }

    // UPDATED: The constructor now requires the listener
    public ChallengeAdapter(List<Challenge> challengeList, OnJoinClickListener listener) {
        this.challengeList = challengeList;
        this.listener = listener;
    }

    public void updateChallenges(List<Challenge> newChallenges) {
        this.challengeList.clear();
        this.challengeList.addAll(newChallenges);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_challenge, parent, false);
        return new ChallengeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChallengeViewHolder holder, int position) {
        // UPDATED: Pass the listener to the bind method
        holder.bind(challengeList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return challengeList.size();
    }

    public static class ChallengeViewHolder extends RecyclerView.ViewHolder {
        ImageView userAvatar, challengeIcon;
        TextView userName, challengeTitle, challengeGoal, duration;
        MaterialButton joinButton;

        public ChallengeViewHolder(@NonNull View itemView) {
            super(itemView);
            userAvatar = itemView.findViewById(R.id.image_user_avatar);
            challengeIcon = itemView.findViewById(R.id.icon_challenge_type);
            userName = itemView.findViewById(R.id.text_user_name);
            challengeTitle = itemView.findViewById(R.id.text_challenge_title);
            challengeGoal = itemView.findViewById(R.id.text_challenge_goal);
            duration = itemView.findViewById(R.id.text_duration);
            joinButton = itemView.findViewById(R.id.button_join);
        }

        // UPDATED: The bind method now sets the click listener on the button
        public void bind(final Challenge challenge, final OnJoinClickListener listener) {
            userName.setText(challenge.getCreatorName());
            challengeTitle.setText(challenge.getTitle());
            challengeGoal.setText(challenge.getDescription());
            String durationText = challenge.getDuration() + " days left";
            duration.setText(durationText);

            userAvatar.setImageResource(R.drawable.ic_user);
            challengeIcon.setImageResource(R.drawable.ic_steps);

            // This is the key change: when the button is clicked, it calls the listener
            joinButton.setOnClickListener(v -> listener.onJoinButtonClick(challenge));
        }
    }
}