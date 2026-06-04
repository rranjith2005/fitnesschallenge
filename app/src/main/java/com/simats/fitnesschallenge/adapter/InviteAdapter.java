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
import com.simats.fitnesschallenge.model.ChallengeInvite; // UPDATED

import java.util.List;

public class InviteAdapter extends RecyclerView.Adapter<InviteAdapter.ViewHolder> {

    private List<ChallengeInvite> inviteList; // UPDATED
    private OnInviteActionClickListener listener;

    public interface OnInviteActionClickListener {
        // UPDATED: Methods now use the correct ChallengeInvite model
        void onAcceptClick(ChallengeInvite invite);
        void onDeclineClick(ChallengeInvite invite);
    }

    public InviteAdapter(List<ChallengeInvite> inviteList, OnInviteActionClickListener listener) { // UPDATED
        this.inviteList = inviteList;
        this.listener = listener;
    }

    // ADDED: Method to update the adapter with new data from the server
    public void updateInvites(List<ChallengeInvite> newInvites) {
        this.inviteList.clear();
        this.inviteList.addAll(newInvites);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // NOTE: Your old layout 'item_challenge_invite' might need updating
        // if the IDs are different. For now, we assume it's okay.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_challenge_invite, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(inviteList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return inviteList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvInviteText, tvDate;
        Button btnAccept, btnDecline; // Assuming your buttons are named this way

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_inviter_avatar);
            tvInviteText = itemView.findViewById(R.id.tv_invite_text);
            tvDate = itemView.findViewById(R.id.tv_challenge_date);
            btnAccept = itemView.findViewById(R.id.btn_view_invite); // Renamed to 'btn_accept' in logic
            btnDecline = itemView.findViewById(R.id.btn_decline_invite);
        }

        // UPDATED: The bind method now uses the real data from the server
        public void bind(final ChallengeInvite invite, final OnInviteActionClickListener listener) {
            // Use a placeholder avatar for now
            ivAvatar.setImageResource(R.drawable.ic_user);
            String inviteText = invite.getInviterName() + " invited you to " + invite.getChallengeTitle() + ".";
            tvInviteText.setText(inviteText);

            // We can parse and format the date later if needed. For now, just show the raw date.
            tvDate.setText("Received on: " + invite.getCreatedAt().substring(0, 10)); // Shows YYYY-MM-DD

            btnAccept.setText("Accept"); // Change button text for clarity
            btnAccept.setOnClickListener(v -> listener.onAcceptClick(invite));
            btnDecline.setOnClickListener(v -> listener.onDeclineClick(invite));
        }
    }
}