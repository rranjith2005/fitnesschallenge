package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.CalorieEntry;
import java.util.List;
import java.util.Locale;

public class CalorieHistoryAdapter extends RecyclerView.Adapter<CalorieHistoryAdapter.ViewHolder> {

    private List<CalorieEntry> historyList;

    public CalorieHistoryAdapter(List<CalorieEntry> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_calorie_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(historyList.get(position));
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayOfWeek, tvDate, tvCalorieCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayOfWeek = itemView.findViewById(R.id.tv_day_of_week);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvCalorieCount = itemView.findViewById(R.id.tv_calorie_count);
        }

        public void bind(CalorieEntry entry) {
            tvDayOfWeek.setText(entry.getDayOfWeek());
            tvDate.setText(entry.getDate());

            // UPDATED: Changed "%d" to "%,.0f" to correctly format a float as a whole number
            tvCalorieCount.setText(String.format(Locale.getDefault(), "%,.0f kcal", entry.getCalorieCount()));
        }
    }
}