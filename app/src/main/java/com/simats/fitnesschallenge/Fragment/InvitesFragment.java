package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.adapter.InviteAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.ChallengeInvite;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.model.InvitesResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// UPDATED: The fragment now implements the new, simpler listener
public class InvitesFragment extends Fragment implements InviteAdapter.OnInviteActionClickListener {

    private RecyclerView recyclerView;
    private InviteAdapter adapter;
    private LinearLayout emptyState;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_invites, container, false);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = prefsHelper.getUserId();

        recyclerView = view.findViewById(R.id.rv_invites);
        emptyState = view.findViewById(R.id.empty_state_invites);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize the adapter with an empty list. Data will be loaded from the server.
        adapter = new InviteAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Load (or refresh) the invites every time the tab becomes visible.
        loadInvitesFromServer();
    }

    // --- ADDED: Method to fetch live data from the server ---
    private void loadInvitesFromServer() {
        if (currentUserId == -1) {
            Toast.makeText(getContext(), "Error: Not logged in.", Toast.LENGTH_SHORT).show();
            updateEmptyState(true);
            return;
        }

        Call<InvitesResponse> call = RetrofitClient.getService().getChallengeInvites(currentUserId);
        call.enqueue(new Callback<InvitesResponse>() {
            @Override
            public void onResponse(@NonNull Call<InvitesResponse> call, @NonNull Response<InvitesResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    if (response.body().getInvites().isEmpty()) {
                        updateEmptyState(true);
                    } else {
                        updateEmptyState(false);
                        adapter.updateInvites(response.body().getInvites());
                    }
                } else {
                    Toast.makeText(getContext(), "Failed to load invites.", Toast.LENGTH_SHORT).show();
                    updateEmptyState(true);
                }
            }

            @Override
            public void onFailure(@NonNull Call<InvitesResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                updateEmptyState(true);
            }
        });
    }

    // --- ADDED: Implementation for the adapter's click listeners ---
    @Override
    public void onAcceptClick(ChallengeInvite invite) {
        respondToInvite(invite.getInviteId(), "accepted");
    }

    @Override
    public void onDeclineClick(ChallengeInvite invite) {
        respondToInvite(invite.getInviteId(), "rejected");
    }

    // --- ADDED: Helper method to call the 'respond' API endpoint ---
    private void respondToInvite(int inviteId, String status) {
        Call<GenericResponse> call = RetrofitClient.getService().respondToChallengeInvite(inviteId, status);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(@NonNull Call<GenericResponse> call, @NonNull Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(getContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    // Refresh the list to remove the invite that was just handled.
                    loadInvitesFromServer();
                } else {
                    Toast.makeText(getContext(), "Failed to respond to invite.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<GenericResponse> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper method to show/hide the empty state UI
    private void updateEmptyState(boolean show) {
        if (show) {
            recyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }
}