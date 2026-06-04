package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.adapter.ParticipantAdapter;
import com.simats.fitnesschallenge.model.Challenge;
import com.simats.fitnesschallenge.model.ChallengeLeaderboardResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChallengeLeaderboardFragment extends Fragment {

    private RecyclerView recyclerView;
    private ParticipantAdapter adapter;
    private Challenge challenge;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Get the challenge data from the arguments passed by the PagerAdapter
        if (getArguments() != null) {
            challenge = (Challenge) getArguments().getSerializable("CHALLENGE_DATA");
        }
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_challenge_leaderboard, container, false);
        recyclerView = view.findViewById(R.id.rv_leaderboard);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ParticipantAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLeaderboard();
    }

    private void loadLeaderboard() {
        if (challenge == null) {
            Toast.makeText(getContext(), "Error: Challenge data not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<ChallengeLeaderboardResponse> call = RetrofitClient.getService().getChallengeLeaderboard(challenge.getId());
        call.enqueue(new Callback<ChallengeLeaderboardResponse>() {
            @Override
            public void onResponse(Call<ChallengeLeaderboardResponse> call, Response<ChallengeLeaderboardResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    adapter.updateParticipants(response.body().getLeaderboard());
                } else {
                    Toast.makeText(getContext(), "Failed to load leaderboard.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ChallengeLeaderboardResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}