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
import com.simats.fitnesschallenge.model.ChallengeMode;

import java.util.List;

public class ChallengeModeAdapter extends RecyclerView.Adapter<ChallengeModeAdapter.ViewHolder> {

    private List<ChallengeMode> modeList;
    private OnModeSelectedListener listener;

    public interface OnModeSelectedListener {
        void onModeSelected(ChallengeMode mode);
    }

    public ChallengeModeAdapter(List<ChallengeMode> modeList, OnModeSelectedListener listener) {
        this.modeList = modeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_challenge_mode, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChallengeMode mode = modeList.get(position);
        holder.bind(mode, listener);
    }

    @Override
    public int getItemCount() {
        return modeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title, description;
        Button selectButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.iv_mode_icon);
            title = itemView.findViewById(R.id.tv_mode_title);
            description = itemView.findViewById(R.id.tv_mode_description);
            selectButton = itemView.findViewById(R.id.btn_select_mode);
        }

        public void bind(final ChallengeMode mode, final OnModeSelectedListener listener) {
            icon.setImageResource(mode.getIconResId());
            title.setText(mode.getTitle());
            description.setText(mode.getDescription());
            selectButton.setOnClickListener(v -> listener.onModeSelected(mode));
        }
    }
}