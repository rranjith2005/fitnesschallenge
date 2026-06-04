package com.simats.fitnesschallenge.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Friends;

import java.util.ArrayList;
import java.util.List;

public class FriendsListAdapter extends RecyclerView.Adapter<FriendsListAdapter.FriendViewHolder> {

    private List<Friends> friendList;
    private List<Friends> friendListFull; // A copy of the original list for filtering
    private OnFriendClickListener listener;
    private Context context;

    public interface OnFriendClickListener {
        void onViewProfileClick(Friends friend);
        void onRemoveFriendClick(Friends friend, int position);
    }

    public FriendsListAdapter(Context context, List<Friends> friendList, OnFriendClickListener listener) {
        this.context = context;
        this.friendList = friendList;
        this.friendListFull = new ArrayList<>(friendList); // Create a copy for filtering
        this.listener = listener;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_friends, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friends currentFriend = friendList.get(position);
        holder.bind(currentFriend, listener);
    }

    @Override
    public int getItemCount() {
        return friendList.size();
    }

    // ADDED: Method to filter the list for a search bar
    public void filter(String text) {
        friendList.clear();
        if(text.isEmpty()){
            friendList.addAll(friendListFull);
        } else{
            text = text.toLowerCase();
            for(Friends item: friendListFull){
                if(item.getName().toLowerCase().contains(text) || item.getUsername().toLowerCase().contains(text)){
                    friendList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class FriendViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvUsername;
        Button btnViewProfile, btnRemoveFriend;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_friend_avatar);
            tvName = itemView.findViewById(R.id.tv_friend_name);
            tvUsername = itemView.findViewById(R.id.tv_friend_username);
            btnViewProfile = itemView.findViewById(R.id.btn_view_profile);
            btnRemoveFriend = itemView.findViewById(R.id.btn_remove_friend);
        }

        public void bind(final Friends friend, final OnFriendClickListener listener) {
            tvName.setText(friend.getName());
            tvUsername.setText(friend.getUsername());

            // UPDATED: Added logic to set the profile picture
            // This assumes your Friends model uses an integer resource ID for local images
            if (friend.getProfileImageResId() != 0) {
                ivAvatar.setImageResource(friend.getProfileImageResId());
            } else {
                // Set a default image if none is provided
                ivAvatar.setImageResource(R.drawable.ic_person);
            }


            if (listener != null) {
                btnViewProfile.setOnClickListener(v -> listener.onViewProfileClick(friend));
                btnRemoveFriend.setOnClickListener(v -> listener.onRemoveFriendClick(friend, getAdapterPosition()));
            }
        }
    }
}