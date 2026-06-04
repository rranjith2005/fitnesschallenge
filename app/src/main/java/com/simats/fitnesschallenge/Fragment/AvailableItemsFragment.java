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
import com.simats.fitnesschallenge.adapter.BrowseItemAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.AvailableChallengesResponse;
import com.simats.fitnesschallenge.model.Challenge;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AvailableItemsFragment extends Fragment implements BrowseItemAdapter.OnJoinClickListener {

    private RecyclerView recyclerView;
    private BrowseItemAdapter adapter;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_available_items, container, false);

        // It's safer to get context-dependent items in onViewCreated
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = prefsHelper.getUserId();

        recyclerView = view.findViewById(R.id.rv_browse_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BrowseItemAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAvailableChallenges();
    }

    private void loadAvailableChallenges() {
        Call<AvailableChallengesResponse> call = RetrofitClient.getService().getAvailableChallenges();
        call.enqueue(new Callback<AvailableChallengesResponse>() {
            @Override
            public void onResponse(@NonNull Call<AvailableChallengesResponse> call, @NonNull Response<AvailableChallengesResponse> response) {
                // --- ADDED: Safety Check ---
                // If the user has navigated away, getContext() will be null.
                if (getContext() == null) {
                    return; // Don't do anything.
                }

                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    adapter.updateChallenges(response.body().getChallenges());
                } else {
                    Toast.makeText(getContext(), "Failed to load available challenges.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AvailableChallengesResponse> call, @NonNull Throwable t) {
                // --- THIS IS THE FIX for your crash ---
                if (getContext() == null) {
                    return; // Don't do anything.
                }
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onJoinClick(Challenge challenge) {
        if (currentUserId == -1) {
            Toast.makeText(getContext(), "You must be logged in to join a challenge.", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<GenericResponse> call = RetrofitClient.getService().joinChallenge(currentUserId, challenge.getId());
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(@NonNull Call<GenericResponse> call, @NonNull Response<GenericResponse> response) {
                // --- ADDED: Safety Check ---
                if (getContext() == null) {
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), response.body().getMessage(), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(getContext(), "Failed to join challenge.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<GenericResponse> call, @NonNull Throwable t) {
                // --- ADDED: Safety Check ---
                if (getContext() == null) {
                    return;
                }
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}