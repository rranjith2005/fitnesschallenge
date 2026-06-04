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
import com.simats.fitnesschallenge.adapter.WarriorsAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.MyWarriorsResponse;
import com.simats.fitnesschallenge.model.Warrior;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyWarriorsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvPlaceholder;
    private WarriorsAdapter adapter;
    private SharedPreferencesHelper sharedPreferencesHelper;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Step 1: Inflate the layout that contains both the list and the placeholder.
        View view = inflater.inflate(R.layout.fragment_list_with_placeholder, container, false);

        // Step 2: Get references to both views.
        recyclerView = view.findViewById(R.id.recyclerView);
        tvPlaceholder = view.findViewById(R.id.tv_placeholder);

        // Step 3: Set the custom placeholder text for this screen.
        tvPlaceholder.setText("You haven't added any warriors yet.");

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
            loadMyWarriors();
        } else {
            // Handle the case where the user is not logged in.
            recyclerView.setVisibility(View.GONE);
            tvPlaceholder.setText("Please log in to view your warriors.");
            tvPlaceholder.setVisibility(View.VISIBLE);
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new WarriorsAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);
    }

    private void loadMyWarriors() {
        Call<MyWarriorsResponse> call = RetrofitClient.getService().getMyWarriors(currentUserId);
        call.enqueue(new Callback<MyWarriorsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MyWarriorsResponse> call, @NonNull Response<MyWarriorsResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<Warrior> warriors = response.body().getWarriors();

                    // --- Step 4: The Core Logic for Showing/Hiding Views ---
                    if (warriors != null && !warriors.isEmpty()) {
                        // If the list has friends, show the RecyclerView and hide the placeholder.
                        recyclerView.setVisibility(View.VISIBLE);
                        tvPlaceholder.setVisibility(View.GONE);
                        adapter.updateList(warriors);
                    } else {
                        // If the list is empty, hide the RecyclerView and show the placeholder.
                        recyclerView.setVisibility(View.GONE);
                        tvPlaceholder.setVisibility(View.VISIBLE);
                    }
                } else {
                    // Also show placeholder on API error.
                    recyclerView.setVisibility(View.GONE);
                    tvPlaceholder.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Failed to load warriors.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MyWarriorsResponse> call, @NonNull Throwable t) {
                // Also show placeholder on network failure.
                recyclerView.setVisibility(View.GONE);
                tvPlaceholder.setVisibility(View.VISIBLE);
                Log.e("MyWarriorsFragment", "Network Error: " + t.getMessage());
                Toast.makeText(getContext(), "Network Error. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

