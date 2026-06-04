package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Achievement;

import java.util.List;

// In adapters package -> AchievementAdapter.java
public class AchievementAdapter extends RecyclerView.Adapter<AchievementAdapter.ViewHolder> {
    private List<Achievement> achievements;
    public AchievementAdapter(List<Achievement> achievements) { this.achievements = achievements; }
    @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_achievement, parent, false);
        return new ViewHolder(view);
    }
    @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Achievement achievement = achievements.get(position);
        holder.title.setText(achievement.getTitle());
        holder.description.setText(achievement.getDescription());
    }
    @Override public int getItemCount() { return achievements.size(); }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, description;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_achievement_title);
            description = itemView.findViewById(R.id.tv_achievement_description);
        }
    }
}