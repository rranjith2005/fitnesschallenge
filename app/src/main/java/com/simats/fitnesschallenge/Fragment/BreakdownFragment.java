package com.simats.fitnesschallenge.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.simats.fitnesschallenge.InviteWarriorsActivity;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.model.Challenge;
import java.util.Locale;

public class BreakdownFragment extends Fragment {

    private TextView tvGoalDescription, tvDuration, tvParticipants;
    private Button btnInviteFriends;
    private Challenge challenge;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            challenge = (Challenge) getArguments().getSerializable("CHALLENGE_DATA");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_breakdown, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvGoalDescription = view.findViewById(R.id.tv_challenge_goal_description);
        tvDuration = view.findViewById(R.id.tv_detail_duration);
        tvParticipants = view.findViewById(R.id.tv_detail_participants);
        btnInviteFriends = view.findViewById(R.id.btn_invite_friends);

        if (challenge != null) {
            tvGoalDescription.setText(challenge.getDescription());
            String durationText = String.format(Locale.getDefault(), "Duration: %d days", challenge.getDuration());
            tvDuration.setText(durationText);
            String participantsText = String.format(Locale.getDefault(), "%d Participants", challenge.getParticipantCount());
            tvParticipants.setText(participantsText);
        }

        btnInviteFriends.setOnClickListener(v -> {
            Intent inviteIntent = new Intent(getActivity(), InviteWarriorsActivity.class);
            inviteIntent.putExtra("CHALLENGE_ID", challenge.getId());
            startActivity(inviteIntent);
        });
    }
}