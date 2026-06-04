package com.simats.fitnesschallenge;

import android.content.Intent;
import android.graphics.Color; // Added for color fallback
import android.os.Bundle;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.simats.fitnesschallenge.adapter.StepHistoryAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper; // Import Helper
import com.simats.fitnesschallenge.model.StepEntry;
import com.simats.fitnesschallenge.model.StepsHistoryResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Steps_detail extends AppCompatActivity {

    private RecyclerView rvStepsHistory;
    private StepHistoryAdapter adapter;
    private TextView tvTodayStepsLarge, tvWeeklyAverage, tvProgressGoal;
    private BottomNavigationView bottomNavigationView;
    private ProgressBar dailyProgressBar;
    private BarChart barChart;

    private final int STEP_GOAL = 10000;

    // --- FIX 1: Remove "= 1" and add Helper variable ---
    private int currentUserId;
    private SharedPreferencesHelper sharedPreferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_steps_detail);

        // --- FIX 2: Initialize Helper and get REAL User ID ---
        sharedPreferencesHelper = new SharedPreferencesHelper(this);
        currentUserId = sharedPreferencesHelper.getUserId();

        // Debug check
        Log.d("STEPS_DEBUG", "Loading history for User ID: " + currentUserId);

        // Safety check: If user not logged in, redirect to Login
        if (currentUserId == -1) {
            Toast.makeText(this, "Session expired, please login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        initializeViews();
        setupToolbar();
        setupBottomNavigation();
        loadHistoryDataFromServer();
    }

    private void initializeViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        tvTodayStepsLarge = findViewById(R.id.tv_today_steps_large);
        tvWeeklyAverage = findViewById(R.id.tv_weekly_average);
        rvStepsHistory = findViewById(R.id.rv_steps_history);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        dailyProgressBar = findViewById(R.id.daily_progress_bar);
        tvProgressGoal = findViewById(R.id.tv_progress_goal);
        barChart = findViewById(R.id.bar_chart);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }
    }

    private void loadHistoryDataFromServer() {
        Call<StepsHistoryResponse> call = RetrofitClient.getService().getStepsHistory(currentUserId);
        call.enqueue(new Callback<StepsHistoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<StepsHistoryResponse> call, @NonNull Response<StepsHistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<StepEntry> history = response.body().getHistory();

                    // Format dates for display
                    for (StepEntry entry : history) {
                        entry.setDayOfWeek(formatDayOfWeek(entry.getDate()));
                    }

                    populateHeader(history);
                    setupRecyclerView(history);
                    setupBarChart(history); // Setup chart
                } else {
                    Toast.makeText(Steps_detail.this, "No history found for this user.", Toast.LENGTH_SHORT).show();
                    // Clear chart if no data
                    if(barChart != null) barChart.clear();
                }
            }
            @Override
            public void onFailure(@NonNull Call<StepsHistoryResponse> call, @NonNull Throwable t) {
                Toast.makeText(Steps_detail.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("Steps_detail", "API Call Failed", t);
            }
        });
    }

    private void populateHeader(List<StepEntry> history) {
        if (history == null || history.isEmpty()) {
            tvTodayStepsLarge.setText("0");
            tvWeeklyAverage.setText("Weekly Average: 0 steps");
            updateProgressBar(0);
            return;
        }
        int todaySteps = history.get(0).getStepCount();
        tvTodayStepsLarge.setText(String.format(Locale.getDefault(), "%,d", todaySteps));
        updateProgressBar(todaySteps);

        long totalSteps = 0; // Changed to long to prevent overflow
        for (StepEntry entry : history) {
            totalSteps += entry.getStepCount();
        }
        long average = totalSteps > 0 ? totalSteps / history.size() : 0;
        tvWeeklyAverage.setText(String.format(Locale.getDefault(), "Weekly Average: %,d steps", average));
    }

    private void updateProgressBar(int currentSteps) {
        if (dailyProgressBar != null) {
            int progress = (int) (((float) currentSteps / STEP_GOAL) * 100);
            dailyProgressBar.setProgress(progress);
        }
        if (tvProgressGoal != null) {
            tvProgressGoal.setText(String.format(Locale.getDefault(), "Goal: %,d", STEP_GOAL));
        }
    }

    private void setupRecyclerView(List<StepEntry> history) {
        rvStepsHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StepHistoryAdapter(history);
        rvStepsHistory.setAdapter(adapter);
    }

    private void setupBarChart(List<StepEntry> history) {
        if (history == null || history.isEmpty()) return;

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        // Reverse list to show Oldest -> Newest (Left to Right)
        List<StepEntry> reversedHistory = new ArrayList<>(history);
        Collections.reverse(reversedHistory);

        for (int i = 0; i < reversedHistory.size(); i++) {
            StepEntry entry = reversedHistory.get(i);
            entries.add(new BarEntry(i, entry.getStepCount()));
            labels.add(entry.getDayOfWeek());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Weekly Steps");

        // --- FIX 3: Safe Color Handling ---
        // Using standard BLUE if your custom color resource causes a crash
        try {
            dataSet.setColor(getColor(R.color.accent_primary));
            dataSet.setValueTextColor(getColor(R.color.text_primary));
        } catch (Exception e) {
            dataSet.setColor(Color.BLUE);
            dataSet.setValueTextColor(Color.BLACK);
        }
        dataSet.setValueTextSize(10f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        barChart.setData(barData);
        styleBarChart(labels);
        barChart.invalidate(); // Refresh
    }

    private void styleBarChart(final ArrayList<String> labels) {
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setDrawValueAboveBar(true);
        barChart.setFitBars(true);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);

        // --- FIX 4: CRITICAL GRANULARITY SETTINGS ---
        // This ensures the labels (Mon, Tue) appear correctly centered under each bar
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setLabelCount(labels.size());

        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    return labels.get(index);
                }
                return "";
            }
        });

        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setDrawGridLines(true);

        // Remove decimal points from Left Axis (show 10 instead of 10.0)
        barChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf((int) value);
            }
        });
    }

    private String formatDayOfWeek(String dateString) {
        try {
            SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = dbFormat.parse(dateString);
            SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
            return dayFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
            return dateString; // Fallback
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), User_dashboard.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.navigation_challenges) {
                startActivity(new Intent(getApplicationContext(), My_activities.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), User_profile.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }
}