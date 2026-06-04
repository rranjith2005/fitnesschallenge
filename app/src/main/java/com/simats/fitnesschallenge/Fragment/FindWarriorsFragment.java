package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.adapter.FindWarriorsAdapter;
// ADDED: Import your helper class
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.FindWarriorsResponse;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FindWarriorsFragment extends Fragment implements FindWarriorsAdapter.OnAddWarriorListener {

    private RecyclerView recyclerView;
    private FindWarriorsAdapter adapter;
    private TextInputEditText etSearch;
    // ADDED: Declare your helper
    private SharedPreferencesHelper sharedPreferencesHelper;
    // UPDATED: Remove the hardcoded '1'
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_find_warriors, container, false);
        recyclerView = view.findViewById(R.id.rv_find_warriors);
        etSearch = view.findViewById(R.id.et_search_warriors);

        // --- UPDATED: Get the REAL user ID ---
        sharedPreferencesHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = sharedPreferencesHelper.getUserId();

        if (currentUserId == -1) {
            Toast.makeText(getContext(), "Error: User not logged in.", Toast.LENGTH_LONG).show();
            etSearch.setEnabled(false); // Disable search if not logged in
        }

        setupRecyclerView();
        setupSearchListener();

        return view;
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FindWarriorsAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Check for user ID again in case of lifecycle changes
                if (sharedPreferencesHelper.isLoggedIn()) {
                    searchForWarriors(s.toString());
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void searchForWarriors(String searchTerm) {
        // Prevent searching on empty string after clearing text
        if (searchTerm.trim().isEmpty()) {
            adapter.updateList(new ArrayList<>());
            return;
        }
        Call<FindWarriorsResponse> call = RetrofitClient.getService().findWarriors(currentUserId, searchTerm);
        call.enqueue(new Callback<FindWarriorsResponse>() {
            @Override
            public void onResponse(@NonNull Call<FindWarriorsResponse> call, @NonNull Response<FindWarriorsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateList(response.body().getUsers());
                } else {
                    Log.e("FindWarriors", "API response not successful. Code: " + response.code());
                }
            }
            @Override
            public void onFailure(@NonNull Call<FindWarriorsResponse> call, @NonNull Throwable t) {
                Log.e("FindWarriors", "API call failed: " + t.getMessage());
            }
        });
    }

    @Override
    public void onAddWarrior(int receiverId) {
        if (!sharedPreferencesHelper.isLoggedIn()) {
            Toast.makeText(getContext(), "Cannot add warrior. User not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<GenericResponse> call = RetrofitClient.getService().sendFriendRequest(currentUserId, receiverId);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(@NonNull Call<GenericResponse> call, @NonNull Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    // Clear search to provide feedback and refresh the state
                    etSearch.setText("");
                } else {
                    Toast.makeText(getContext(), "Failed to send request.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<GenericResponse> call, @NonNull Throwable t) {
                Log.e("FindWarriors", "Send Request Failed: " + t.getMessage());
                Toast.makeText(getContext(), "Network Error.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

