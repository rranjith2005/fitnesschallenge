package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.StepEntry;
import java.util.List;
import java.util.Locale;

public class StepHistoryAdapter extends RecyclerView.Adapter<StepHistoryAdapter.ViewHolder> {

    private List<StepEntry> stepHistoryList;

    public StepHistoryAdapter(List<StepEntry> stepHistoryList) {
        this.stepHistoryList = stepHistoryList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_step_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StepEntry entry = stepHistoryList.get(position);
        holder.bind(entry);
    }

    @Override
    public int getItemCount() {
        return stepHistoryList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayOfWeek, tvDate, tvStepCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayOfWeek = itemView.findViewById(R.id.tv_day_of_week);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStepCount = itemView.findViewById(R.id.tv_step_count);
        }

        public void bind(StepEntry entry) {
            tvDayOfWeek.setText(entry.getDayOfWeek());
            tvDate.setText(entry.getDate());
            tvStepCount.setText(String.format(Locale.getDefault(), "%,d", entry.getStepCount()));
        }
    }
}