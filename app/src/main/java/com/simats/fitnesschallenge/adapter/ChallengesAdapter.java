package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Challenges;

import java.util.List;

// UPDATED: Class name is now ChallengesAdapter
public class ChallengesAdapter extends RecyclerView.Adapter<ChallengesAdapter.ViewHolder> {

    private List<Challenges> challenges;

    // UPDATED: Constructor name now matches the class name
    public ChallengesAdapter(List<Challenges> challenges) {
        this.challenges = challenges;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_challenge_progress, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Challenges challenge = challenges.get(position);
        holder.title.setText(challenge.getTitle());
        holder.progressText.setText(challenge.getProgress() + "%");
        holder.progressBar.setProgress(challenge.getProgress());
    }

    @Override
    public int getItemCount() {
        return challenges.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, progressText;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_challenge_title);
            progressText = itemView.findViewById(R.id.tv_challenge_progress_text);
            progressBar = itemView.findViewById(R.id.progress_challenge);
        }
    }
}