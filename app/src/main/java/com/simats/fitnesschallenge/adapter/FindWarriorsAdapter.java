package com.simats.fitnesschallenge.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.WarriorSuggestion;
import java.util.List;

public class FindWarriorsAdapter extends RecyclerView.Adapter<FindWarriorsAdapter.ViewHolder> {

    private List<WarriorSuggestion> suggestionList;
    private OnAddWarriorListener listener;

    public interface OnAddWarriorListener {
        void onAddWarrior(int receiverId);
    }

    public FindWarriorsAdapter(List<WarriorSuggestion> suggestionList, OnAddWarriorListener listener) {
        this.suggestionList = suggestionList;
        this.listener = listener;
    }

    public void updateList(List<WarriorSuggestion> newList) {
        this.suggestionList.clear();
        this.suggestionList.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_find_warrior, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(suggestionList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return suggestionList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvReason;
        Button btnAdd;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_suggestion_avatar);
            tvName = itemView.findViewById(R.id.tv_suggestion_name);
            tvReason = itemView.findViewById(R.id.tv_suggestion_reason);
            btnAdd = itemView.findViewById(R.id.btn_add_warrior);
        }

        void bind(final WarriorSuggestion suggestion, final OnAddWarriorListener listener) {
            ivAvatar.setImageResource(suggestion.getAvatarResId());
            tvName.setText(suggestion.getName());
            tvReason.setText(suggestion.getSuggestionReason());
            btnAdd.setOnClickListener(v -> listener.onAddWarrior(suggestion.getId()));
        }
    }
}