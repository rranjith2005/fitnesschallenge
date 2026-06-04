package com.simats.fitnesschallenge;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.simats.fitnesschallenge.viewmodel.StepViewModel;

import java.util.Locale;

public class User_dashboard extends AppCompatActivity {

    private Button btnStartChallenge;
    private LinearLayout cardSteps, cardCalories;
    private ExtendedFloatingActionButton fabCreateChallenge;
    private BottomNavigationView bottomNavigationView;

    private TextView tvStepCount;
    private TextView tvCaloriesCount;
    private TextView tvDistanceCount;

    private TextView tvSeeAllChallenges;
    private StepViewModel stepViewModel;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startStepCounterService();
                } else {
                    Toast.makeText(this, "Permission denied. Step counter will not work.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        initializeViews();
        setupClickListeners();
        setupBottomNavigation();

        stepViewModel = StepViewModel.getInstance();
        setupObservers();

        // Initial Load
        updateDashboardUI();

        checkAndRequestPermission();
    }

    private void initializeViews() {
        btnStartChallenge = findViewById(R.id.btn_start_challenge);
        cardSteps = findViewById(R.id.card_steps);
        cardCalories = findViewById(R.id.card_calories);
        fabCreateChallenge = findViewById(R.id.fab_create_challenge);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        tvStepCount = findViewById(R.id.tv_step_count);
        tvCaloriesCount = findViewById(R.id.tv_calories_count);
        tvDistanceCount = findViewById(R.id.tv_distance_count); // Ensure this ID exists in XML
    }

    private void setupClickListeners() {
        btnStartChallenge.setOnClickListener(view -> startActivity(new Intent(User_dashboard.this, Available_challenges.class)));
        cardSteps.setOnClickListener(view -> startActivity(new Intent(User_dashboard.this, Steps_detail.class)));
        cardCalories.setOnClickListener(view -> startActivity(new Intent(User_dashboard.this, Calories_detail.class)));
        fabCreateChallenge.setOnClickListener(view -> startActivity(new Intent(User_dashboard.this, Challenge_mode.class)));
    }

    private void setupObservers() {
        // Steps Observer
        stepViewModel.getStepCount().observe(this, steps -> {
            if (tvStepCount != null && steps != null) {
                tvStepCount.setText(String.format(Locale.getDefault(), "%,d", steps));

                // --- FALLBACK DISTANCE FIX ---
                // If the ViewModel/Service sends 0 distance, calculate it here
                if (tvDistanceCount != null && tvDistanceCount.getText().toString().startsWith("0.00")) {
                    float fallbackDist = (steps * 0.762f) / 1000f; // Approx avg stride
                    tvDistanceCount.setText(String.format(Locale.getDefault(), "%.2f km", fallbackDist));
                }
            }
        });

        // Calories Observer
        stepViewModel.getCaloriesBurned().observe(this, calories -> {
            if (tvCaloriesCount != null && calories != null) {
                tvCaloriesCount.setText(String.format(Locale.getDefault(), "%,.0f", calories));
            }
        });

        // Distance Observer
        stepViewModel.getDistanceKm().observe(this, distance -> {
            if (tvDistanceCount != null) {
                if (distance != null && distance > 0.01) {
                    tvDistanceCount.setText(String.format(Locale.getDefault(), "%.2f km", distance));
                }
            }
        });
    }

    private void checkAndRequestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
                startStepCounterService();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
            }
        } else {
            startStepCounterService();
        }
    }

    private void startStepCounterService() {
        Intent serviceIntent = new Intent(this, StepCounterService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    private void updateDashboardUI() {
        SharedPreferences prefs = getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);

        int steps = prefs.getInt("daily_steps", 0);
        float calories = prefs.getFloat("calories_burned", 0f);
        float distance = prefs.getFloat("distance_km", 0f);

        // --- FINAL SAFETY CHECK ---
        // If stored distance is 0, calculate it immediately
        if (distance < 0.01f && steps > 0) {
            distance = (steps * 0.762f) / 1000f;
        }

        if (tvStepCount != null) tvStepCount.setText(String.format(Locale.getDefault(), "%,d", steps));
        if (tvCaloriesCount != null) tvCaloriesCount.setText(String.format(Locale.getDefault(), "%,.0f", calories));
        if (tvDistanceCount != null) tvDistanceCount.setText(String.format(Locale.getDefault(), "%.2f km", distance));
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) return true;
            else if (itemId == R.id.navigation_challenges) {
                startActivity(new Intent(getApplicationContext(), My_activities.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
                return true;
            } else if (itemId == R.id.navigation_warriors) {
                startActivity(new Intent(getApplicationContext(), Warriors.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), User_profile.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
                return true;
            }
            return false;
        });
    }
}