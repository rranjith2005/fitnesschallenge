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
import com.simats.fitnesschallenge.model.Challenge;

import java.util.List;

public class BrowseItemAdapter extends RecyclerView.Adapter<BrowseItemAdapter.ViewHolder> {

    private List<Challenge> challengeList;
    private OnJoinClickListener listener;

    public interface OnJoinClickListener {
        void onJoinClick(Challenge challenge);
    }

    public BrowseItemAdapter(List<Challenge> challengeList, OnJoinClickListener listener) {
        this.challengeList = challengeList;
        this.listener = listener;
    }

    // A method to update the data from the server
    public void updateChallenges(List<Challenge> newChallenges) {
        this.challengeList.clear();
        this.challengeList.addAll(newChallenges);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_browse_challenge, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(challengeList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return challengeList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvTitle;
        Button btnJoin;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_challenge_image);
            tvTitle = itemView.findViewById(R.id.tv_challenge_title);
            btnJoin = itemView.findViewById(R.id.btn_join_challenge);
        }

        public void bind(final Challenge challenge, final OnJoinClickListener listener) {
            // --- UPDATED: Uses the new default purple trophy image ---
            ivImage.setImageResource(R.drawable.ic_challenge_default);
            // ---------------------------------------------------------

            tvTitle.setText(challenge.getTitle());
            btnJoin.setOnClickListener(v -> listener.onJoinClick(challenge));
        }
    }
}