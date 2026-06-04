package com.simats.fitnesschallenge.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback; // Import Callback
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.User_dashboard; // Import Dashboard
import com.simats.fitnesschallenge.View_screen;
import com.simats.fitnesschallenge.adapter.UserChallengeAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.Challenge;
import com.simats.fitnesschallenge.model.UserChallengesResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class YourChallengesFragment extends Fragment implements UserChallengeAdapter.OnChallengeClickListener {

    private RecyclerView recyclerView;
    private UserChallengeAdapter adapter;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_items, container, false);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = prefsHelper.getUserId();

        recyclerView = view.findViewById(R.id.rv_user_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UserChallengeAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- BACK BUTTON LOGIC ---
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(requireActivity(), User_dashboard.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                requireActivity().finish();
            }
        });
        // -------------------------
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserChallenges();
    }

    private void loadUserChallenges() {
        if (currentUserId == -1) {
            Toast.makeText(getContext(), "You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<UserChallengesResponse> call = RetrofitClient.getService().getUserChallenges(currentUserId);
        call.enqueue(new Callback<UserChallengesResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserChallengesResponse> call, @NonNull Response<UserChallengesResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    adapter.updateChallenges(response.body().getChallenges());
                } else {
                    Toast.makeText(getContext(), "Failed to load your challenges.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserChallengesResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onChallengeClick(Challenge challenge) {
        Intent intent = new Intent(getActivity(), View_screen.class);
        intent.putExtra("CHALLENGE_DATA", challenge);
        startActivity(intent);
    }
}