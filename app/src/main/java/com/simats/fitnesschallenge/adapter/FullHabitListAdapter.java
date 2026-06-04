package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Habit;
import java.util.List;

public class FullHabitListAdapter extends RecyclerView.Adapter<FullHabitListAdapter.ViewHolder> {

    private List<Habit> habitList;
    private OnFullHabitClickListener listener;

    public interface OnFullHabitClickListener {
        void onFullHabitClick(Habit habit);
    }

    public FullHabitListAdapter(List<Habit> habitList, OnFullHabitClickListener listener) {
        this.habitList = habitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit_full, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Habit habit = habitList.get(position);
        holder.bind(habit, listener);
    }

    @Override
    public int getItemCount() {
        return habitList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView habitIcon;
        TextView habitTitle;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            habitIcon = itemView.findViewById(R.id.iv_habit_icon);
            habitTitle = itemView.findViewById(R.id.tv_habit_title);
        }

        public void bind(final Habit habit, final OnFullHabitClickListener listener) {
            habitIcon.setImageResource(habit.getImageResId());
            habitTitle.setText(habit.getTitle());
            itemView.setOnClickListener(v -> listener.onFullHabitClick(habit));
        }
    }
}