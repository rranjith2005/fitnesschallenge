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
import com.simats.fitnesschallenge.model.WarriorRequest;
import java.util.List;

public class WarriorRequestAdapter extends RecyclerView.Adapter<WarriorRequestAdapter.ViewHolder> {

    private List<WarriorRequest> requestList;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAccept(int requestId);
        void onDecline(int requestId);
    }

    public WarriorRequestAdapter(List<WarriorRequest> requestList, OnRequestActionListener listener) {
        this.requestList = requestList;
        this.listener = listener;
    }

    public void updateList(List<WarriorRequest> newRequests) {
        this.requestList.clear();
        this.requestList.addAll(newRequests);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_warrior_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(requestList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return requestList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAvatar;
        TextView tvName, tvMutual;
        Button btnAccept, btnDecline;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_requester_avatar);
            tvName = itemView.findViewById(R.id.tv_requester_name);
            tvMutual = itemView.findViewById(R.id.tv_mutual_warriors);
            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnDecline = itemView.findViewById(R.id.btn_decline);
        }

        void bind(final WarriorRequest request, final OnRequestActionListener listener) {
            ivAvatar.setImageResource(R.drawable.ic_user); // Placeholder
            tvName.setText(request.getName());
            tvMutual.setText(request.getMutualWarriorsInfo());

            btnAccept.setOnClickListener(v -> listener.onAccept(request.getRequestId()));
            btnDecline.setOnClickListener(v -> listener.onDecline(request.getRequestId()));
        }
    }
}