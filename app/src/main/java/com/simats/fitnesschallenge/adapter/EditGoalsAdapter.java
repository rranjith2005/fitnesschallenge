package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.UserGoal;
import java.util.List;

public class EditGoalsAdapter extends RecyclerView.Adapter<EditGoalsAdapter.ViewHolder> {

    private List<UserGoal> goalList;
    private OnGoalDeleteListener listener;

    public interface OnGoalDeleteListener {
        void onGoalDelete(UserGoal goal, int position);
    }

    public EditGoalsAdapter(List<UserGoal> goalList, OnGoalDeleteListener listener) {
        this.goalList = goalList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_edit_goal, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(goalList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return goalList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvGoalTitle;
        ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGoalTitle = itemView.findViewById(R.id.tv_goal_title);
            btnDelete = itemView.findViewById(R.id.btn_delete_goal);
        }

        void bind(final UserGoal goal, final OnGoalDeleteListener listener) {
            tvGoalTitle.setText(goal.getTitle());
            btnDelete.setOnClickListener(v -> listener.onGoalDelete(goal, getAdapterPosition()));
        }
    }
}