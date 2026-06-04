package com.simats.fitnesschallenge.Fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.simats.fitnesschallenge.Available_challenges;
import com.simats.fitnesschallenge.Calories_detail;
import com.simats.fitnesschallenge.Challenge_mode;
// Removed Join_friends_challenge import
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.StepCounterService;
import com.simats.fitnesschallenge.Steps_detail;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.CaloriesHistoryResponse;
import com.simats.fitnesschallenge.model.StepsHistoryResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import com.simats.fitnesschallenge.viewmodel.StepViewModel;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    // --- UI Views ---
    private Button btnStartChallenge; // Removed btnjoinfriends
    private LinearLayout cardSteps, cardCalories, cardDistance;
    private ExtendedFloatingActionButton fabCreateChallenge;
    private TextView tvStepCount, tvCaloriesCount, tvDistanceCount;

    private StepViewModel stepViewModel;

    // Helper to get User ID
    private SharedPreferencesHelper sharedPreferencesHelper;
    private int currentUserId;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startStepCounterService();
                } else {
                    Toast.makeText(getContext(), "Permission denied. Step counter will not work.", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_user_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- 1. Initialize Helper & User ID ---
        sharedPreferencesHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = sharedPreferencesHelper.getUserId();

        initializeViews(view);
        setupClickListeners();

        stepViewModel = new ViewModelProvider(requireActivity()).get(StepViewModel.class);
        setupObservers();

        // --- 2. Load Local Data First (Instant) ---
        updateStepCountUI();
        updateCaloriesUI();
        updateDistanceUI();

        // --- 3. Sync with Server (Fixes the "0 steps" issue) ---
        fetchServerData();

        checkAndRequestPermission();
    }

    private void initializeViews(View view) {
        btnStartChallenge = view.findViewById(R.id.btn_start_challenge);
        // Removed: btnjoinfriends = view.findViewById(R.id.btn_join_friend);

        cardSteps = view.findViewById(R.id.card_steps);
        cardCalories = view.findViewById(R.id.card_calories);
        fabCreateChallenge = view.findViewById(R.id.fab_create_challenge);
        tvStepCount = view.findViewById(R.id.tv_step_count);
        tvCaloriesCount = view.findViewById(R.id.tv_calories_count);
        cardDistance = view.findViewById(R.id.card_distance);
        tvDistanceCount = view.findViewById(R.id.tv_distance_count);
    }

    private void setupClickListeners() {
        btnStartChallenge.setOnClickListener(v -> startActivity(new Intent(getActivity(), Available_challenges.class)));
        // Removed: btnjoinfriends listener

        cardSteps.setOnClickListener(v -> startActivity(new Intent(getActivity(), Steps_detail.class)));
        cardCalories.setOnClickListener(v -> startActivity(new Intent(getActivity(), Calories_detail.class)));
        fabCreateChallenge.setOnClickListener(v -> startActivity(new Intent(getActivity(), Challenge_mode.class)));
    }

    private void setupObservers() {
        stepViewModel.getStepCount().observe(getViewLifecycleOwner(), steps -> {
            if (tvStepCount != null && steps != null) {
                // If ViewModel has valid data (non-zero), show it
                if (steps > 0) {
                    tvStepCount.setText(String.format(Locale.getDefault(), "%,d", steps));
                }
            }
        });

        stepViewModel.getCaloriesBurned().observe(getViewLifecycleOwner(), calories -> {
            if (tvCaloriesCount != null && calories != null) {
                if (calories > 0) {
                    tvCaloriesCount.setText(String.format(Locale.getDefault(), "%,.0f", calories));
                }
            }
        });

        stepViewModel.getDistanceKm().observe(getViewLifecycleOwner(), distance -> {
            if (tvDistanceCount != null && distance != null) {
                if (distance > 0) {
                    tvDistanceCount.setText(String.format(Locale.getDefault(), "%.2f km", distance));
                }
            }
        });
    }

    // --- Fetch Data from Server ---
    private void fetchServerData() {
        if (currentUserId == -1) return;

        // 1. Get Steps
        RetrofitClient.getService().getStepsHistory(currentUserId).enqueue(new Callback<StepsHistoryResponse>() {
            @Override
            public void onResponse(Call<StepsHistoryResponse> call, Response<StepsHistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getHistory() != null) {
                    if (!response.body().getHistory().isEmpty()) {
                        // The first item is usually the latest (Today)
                        int serverSteps = response.body().getHistory().get(0).getStepCount();

                        // Update UI
                        if (tvStepCount != null) {
                            tvStepCount.setText(String.format(Locale.getDefault(), "%,d", serverSteps));
                        }
                        // Update Local Storage so Service picks it up
                        saveToPrefs("daily_steps", serverSteps);
                    }
                }
            }
            @Override
            public void onFailure(Call<StepsHistoryResponse> call, Throwable t) { Log.e("Dashboard", "Steps Sync Failed"); }
        });

        // 2. Get Calories
        RetrofitClient.getService().getCaloriesHistory(currentUserId).enqueue(new Callback<CaloriesHistoryResponse>() {
            @Override
            public void onResponse(Call<CaloriesHistoryResponse> call, Response<CaloriesHistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getHistory() != null) {
                    if (!response.body().getHistory().isEmpty()) {
                        float serverCal = response.body().getHistory().get(0).getCalorieCount();
                        if (tvCaloriesCount != null) {
                            tvCaloriesCount.setText(String.format(Locale.getDefault(), "%,.0f", serverCal));
                        }
                        // Update Local Storage
                        saveToPrefsFloat("calories_burned", serverCal);
                    }
                }
            }
            @Override
            public void onFailure(Call<CaloriesHistoryResponse> call, Throwable t) { Log.e("Dashboard", "Calories Sync Failed"); }
        });
    }

    // Helper to update SharedPreferences
    private void saveToPrefs(String key, int value) {
        if (getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
            // Only update if server value is greater than local (prevents overwriting progress made offline)
            int localValue = prefs.getInt(key, 0);
            if (value > localValue) {
                prefs.edit().putInt(key, value).apply();
            }
        }
    }

    private void saveToPrefsFloat(String key, float value) {
        if (getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
            float localValue = prefs.getFloat(key, 0f);
            if (value > localValue) {
                prefs.edit().putFloat(key, value).apply();
            }
        }
    }
    // -------------------------------------

    private void checkAndRequestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
                startStepCounterService();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
            }
        } else {
            startStepCounterService();
        }
    }

    private void startStepCounterService() {
        Intent serviceIntent = new Intent(getActivity(), StepCounterService.class);
        if (getActivity() != null) {
            getActivity().startService(serviceIntent);
        }
    }

    private void updateStepCountUI() {
        if (getContext() == null) return;
        SharedPreferences prefs = getContext().getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
        int steps = prefs.getInt("daily_steps", 0);
        if (tvStepCount != null) {
            tvStepCount.setText(String.format(Locale.getDefault(), "%,d", steps));
        }
    }

    private void updateCaloriesUI() {
        if (getContext() == null) return;
        SharedPreferences prefs = getContext().getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
        float calories = prefs.getFloat("calories_burned", 0f);
        if (tvCaloriesCount != null) {
            tvCaloriesCount.setText(String.format(Locale.getDefault(), "%,.0f", calories));
        }
    }

    private void updateDistanceUI() {
        if (getContext() == null) return;
        SharedPreferences prefs = getContext().getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
        float distance = prefs.getFloat("distance_km", 0f);
        if (tvDistanceCount != null) {
            tvDistanceCount.setText(String.format(Locale.getDefault(), "%.2f km", distance));
        }
    }
}