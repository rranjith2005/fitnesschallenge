package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.adapter.WarriorRequestAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.model.WarriorRequest;
import com.simats.fitnesschallenge.model.WarriorRequestsResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WarriorRequestsFragment extends Fragment implements WarriorRequestAdapter.OnRequestActionListener {

    private RecyclerView recyclerView;
    private TextView tvPlaceholder;
    private WarriorRequestAdapter adapter;
    private SharedPreferencesHelper sharedPreferencesHelper;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Step 1: Inflate the new layout file that contains both views.
        View view = inflater.inflate(R.layout.fragment_list_with_placeholder, container, false);

        // Step 2: Get references to both the RecyclerView and the TextView.
        recyclerView = view.findViewById(R.id.recyclerView);
        tvPlaceholder = view.findViewById(R.id.tv_placeholder);

        // Step 3: Set the custom placeholder text for this specific screen.
        tvPlaceholder.setText("No new warrior requests.");

        // Initialize SharedPreferences and get the logged-in user's ID.
        sharedPreferencesHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = sharedPreferencesHelper.getUserId();

        setupRecyclerView();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Fetch the latest data every time the fragment is shown.
        if (currentUserId != -1) {
            loadWarriorRequests();
        } else {
            // Handle the case where the user is not logged in.
            recyclerView.setVisibility(View.GONE);
            tvPlaceholder.setText("Please log in to view requests.");
            tvPlaceholder.setVisibility(View.VISIBLE);
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new WarriorRequestAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    private void loadWarriorRequests() {
        Call<WarriorRequestsResponse> call = RetrofitClient.getService().getWarriorRequests(currentUserId);
        call.enqueue(new Callback<WarriorRequestsResponse>() {
            @Override
            public void onResponse(@NonNull Call<WarriorRequestsResponse> call, @NonNull Response<WarriorRequestsResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<WarriorRequest> requests = response.body().getRequests();

                    // --- Step 4: The Core Logic for Showing/Hiding Views ---
                    if (requests != null && !requests.isEmpty()) {
                        // If the list has data: show the list, hide the message.
                        recyclerView.setVisibility(View.VISIBLE);
                        tvPlaceholder.setVisibility(View.GONE);
                        adapter.updateList(requests);
                    } else {
                        // If the list is empty: hide the list, show the message.
                        recyclerView.setVisibility(View.GONE);
                        tvPlaceholder.setVisibility(View.VISIBLE);
                    }
                } else {
                    // Also show placeholder on API error.
                    recyclerView.setVisibility(View.GONE);
                    tvPlaceholder.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Failed to load requests.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<WarriorRequestsResponse> call, @NonNull Throwable t) {
                // Also show placeholder on network failure.
                recyclerView.setVisibility(View.GONE);
                tvPlaceholder.setVisibility(View.VISIBLE);
                Log.e("WarriorRequestsFrag", "Network Error: " + t.getMessage());
                Toast.makeText(getContext(), "Network Error. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onAccept(int requestId) {
        respondToRequest(requestId, "accepted");
    }

    @Override
    public void onDecline(int requestId) {
        respondToRequest(requestId, "rejected");
    }

    private void respondToRequest(int requestId, String status) {
        Call<GenericResponse> call = RetrofitClient.getService().respondToFriendRequest(requestId, status);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(@NonNull Call<GenericResponse> call, @NonNull Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    // After responding, refresh the list to remove the request.
                    loadWarriorRequests();
                } else {
                    Toast.makeText(getContext(), "Failed to respond to request.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<GenericResponse> call, @NonNull Throwable t) {
                Log.e("WarriorRequestsFrag", "Respond Request Failed: " + t.getMessage());
                Toast.makeText(getContext(), "Network Error.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

