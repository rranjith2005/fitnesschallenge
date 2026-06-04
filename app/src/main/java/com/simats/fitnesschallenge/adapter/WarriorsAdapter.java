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
import com.simats.fitnesschallenge.model.Warrior;
import java.util.List;

public class WarriorsAdapter extends RecyclerView.Adapter<WarriorsAdapter.ViewHolder> {

    private List<Warrior> warriorList;

    public WarriorsAdapter(List<Warrior> warriorList) {
        this.warriorList = warriorList;
    }

    public void updateList(List<Warrior> newWarriors) {
        this.warriorList.clear();
        this.warriorList.addAll(newWarriors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_warrior, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(warriorList.get(position));
    }

    @Override
    public int getItemCount() {
        return warriorList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvUsername, tvStats;
        Button btnProfile;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_warrior_avatar);
            tvName = itemView.findViewById(R.id.tv_warrior_name);
            tvUsername = itemView.findViewById(R.id.tv_warrior_username);
            tvStats = itemView.findViewById(R.id.tv_warrior_stats);
            btnProfile = itemView.findViewById(R.id.btn_view_profile);
        }

        void bind(Warrior warrior) {
            ivAvatar.setImageResource(R.drawable.ic_user);

            // --- UPDATED BINDING LOGIC ---
            // Now warrior.getName() will have the correct value ("sai") instead of null
            tvName.setText(warrior.getName());

            // We will display the email in the username field
            if (warrior.getEmail() != null) {
                tvUsername.setText("@" + warrior.getEmail().split("@")[0]); // Show part before @
            } else {
                tvUsername.setText("@username");
            }

            // You can set real stats later
            tvStats.setText("Weekly Average: 0 steps");
        }
    }
}
