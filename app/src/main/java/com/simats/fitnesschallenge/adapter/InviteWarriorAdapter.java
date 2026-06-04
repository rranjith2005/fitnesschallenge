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
import com.simats.fitnesschallenge.model.Warrior; // This import is now correct
import java.util.List;

public class InviteWarriorAdapter extends RecyclerView.Adapter<InviteWarriorAdapter.ViewHolder> {

    private List<Warrior> warriorList;
    private OnInviteClickListener listener;

    // This interface now correctly uses the new 'Warrior' model
    public interface OnInviteClickListener {
        void onInviteClick(Warrior warrior, Button inviteButton);
    }

    public InviteWarriorAdapter(List<Warrior> warriorList, OnInviteClickListener listener) {
        this.warriorList = warriorList;
        this.listener = listener;
    }

    public void updateWarriors(List<Warrior> newWarriors) {
        this.warriorList.clear();
        this.warriorList.addAll(newWarriors);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_invite_warrior, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(warriorList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return warriorList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName;
        Button btnInvite;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_warrior_avatar);
            tvName = itemView.findViewById(R.id.tv_warrior_name);
            btnInvite = itemView.findViewById(R.id.btn_invite);
        }

        // The bind method now uses the correct methods from the new Warrior model
        void bind(final Warrior warrior, final OnInviteClickListener listener) {
            // Since the new model doesn't have an avatar, we use a placeholder.
            ivAvatar.setImageResource(R.drawable.ic_user);

            tvName.setText(warrior.getName());

            btnInvite.setOnClickListener(v -> listener.onInviteClick(warrior, btnInvite));
        }
    }
}