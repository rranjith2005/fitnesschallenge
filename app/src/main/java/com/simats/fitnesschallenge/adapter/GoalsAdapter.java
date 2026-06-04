package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.UserGoal; // UPDATED to use our new model
import java.util.List;

public class GoalsAdapter extends RecyclerView.Adapter<GoalsAdapter.GoalViewHolder> {

    // It now holds a list of the correct UserGoal objects
    private List<UserGoal> goalList;

    public GoalsAdapter(List<UserGoal> goalList) {
        this.goalList = goalList;
    }

    // This method allows the fragment to update the list with new data from the server
    public void updateGoals(List<UserGoal> newGoals) {
        this.goalList.clear();
        this.goalList.addAll(newGoals);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal, parent, false);
        return new GoalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        UserGoal currentGoal = goalList.get(position);
        holder.goalTitle.setText(currentGoal.getTitle());
        String progressText = currentGoal.getProgress() + "%";
        holder.goalProgressText.setText(progressText);
        holder.goalProgressBar.setProgress(currentGoal.getProgress());
    }

    @Override
    public int getItemCount() {
        return goalList.size();
    }

    public static class GoalViewHolder extends RecyclerView.ViewHolder {
        TextView goalTitle, goalProgressText;
        LinearProgressIndicator goalProgressBar;
        public GoalViewHolder(@NonNull View itemView) {
            super(itemView);
            goalTitle = itemView.findViewById(R.id.tv_goal_title);
            goalProgressText = itemView.findViewById(R.id.tv_goal_progress_text);
            goalProgressBar = itemView.findViewById(R.id.progress_goal);
        }
    }
}