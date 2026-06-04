package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Invite;

public class InviteDetailsBottomSheetFragment extends BottomSheetDialogFragment {

    public static final String TAG = "InviteDetailsBottomSheet";
    private static final String ARG_INVITE = "arg_invite";

    // ADDED: Interface to communicate back to the fragment
    private OnInviteAcceptedListener mListener;

    public interface OnInviteAcceptedListener {
        void onInviteAccepted(Invite invite);
    }

    public void setOnInviteAcceptedListener(OnInviteAcceptedListener listener) {
        this.mListener = listener;
    }

    public static InviteDetailsBottomSheetFragment newInstance(Invite invite) {
        InviteDetailsBottomSheetFragment fragment = new InviteDetailsBottomSheetFragment();
        Bundle args = new Bundle();
        // UPDATED: Pass the full Invite object
        args.putSerializable(ARG_INVITE, invite);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_invite_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvChallengeTitle = view.findViewById(R.id.tv_challenge_title);
        ImageView ivChallengeImage = view.findViewById(R.id.iv_challenge_image);
        TextView tvDuration = view.findViewById(R.id.tv_duration);
        Button btnJoin = view.findViewById(R.id.btn_join_challenge);

        // Retrieve the invite data
        if (getArguments() != null) {
            Invite invite = (Invite) getArguments().getSerializable(ARG_INVITE);
            if (invite != null) {
                tvChallengeTitle.setText(invite.getChallengeName());
                // You would set the image and other details here
                ivChallengeImage.setImageResource(R.drawable.challenge_image_placeholder);
                tvDuration.setText(invite.getChallengeDate());

                // UPDATED: Set the join button listener
                btnJoin.setOnClickListener(v -> {
                    if (mListener != null) {
                        mListener.onInviteAccepted(invite);
                    }
                    dismiss();
                });
            }
        }
    }
}