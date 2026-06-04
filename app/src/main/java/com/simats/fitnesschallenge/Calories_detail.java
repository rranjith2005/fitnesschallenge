package com.simats.fitnesschallenge;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color; // Added for color fallback
import android.os.Bundle;
import android.util.Log;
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
import com.simats.fitnesschallenge.adapter.CalorieHistoryAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper; // Import Helper
import com.simats.fitnesschallenge.model.CalorieEntry;
import com.simats.fitnesschallenge.model.CaloriesHistoryResponse;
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

public class Calories_detail extends AppCompatActivity {

    private RecyclerView rvCaloriesHistory;
    private TextView tvTodayCaloriesLarge, tvWeeklyAverage;
    private BottomNavigationView bottomNavigationView;
    private BarChart barChart;

    // --- FIX 1: Remove "= 1" and add Helper variable ---
    private int currentUserId;
    private SharedPreferencesHelper sharedPreferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calories_detail);

        // --- FIX 2: Initialize Helper and get REAL User ID ---
        sharedPreferencesHelper = new SharedPreferencesHelper(this);
        currentUserId = sharedPreferencesHelper.getUserId();

        // Debug check
        Log.d("CALORIES_DEBUG", "Loading history for User ID: " + currentUserId);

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
        tvTodayCaloriesLarge = findViewById(R.id.tv_today_calories_large);
        tvWeeklyAverage = findViewById(R.id.tv_weekly_average_calories);
        rvCaloriesHistory = findViewById(R.id.rv_calories_history);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        barChart = findViewById(R.id.bar_chart_calories);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> onBackPressed());
        }
    }

    private void loadHistoryDataFromServer() {
        Call<CaloriesHistoryResponse> call = RetrofitClient.getService().getCaloriesHistory(currentUserId);
        call.enqueue(new Callback<CaloriesHistoryResponse>() {
            @Override
            public void onResponse(@NonNull Call<CaloriesHistoryResponse> call, @NonNull Response<CaloriesHistoryResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    List<CalorieEntry> history = response.body().getHistory();

                    for (CalorieEntry entry : history) {
                        entry.setDayOfWeek(formatDayOfWeek(entry.getDate()));
                    }

                    populateHeader(history);
                    setupRecyclerView(history);
                    setupBarChart(history);
                } else {
                    Toast.makeText(Calories_detail.this, "No history found.", Toast.LENGTH_SHORT).show();
                    if(barChart != null) barChart.clear();
                }
            }

            @Override
            public void onFailure(@NonNull Call<CaloriesHistoryResponse> call, @NonNull Throwable t) {
                Toast.makeText(Calories_detail.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("CaloriesDetail", "API Call Failed", t);
            }
        });
    }

    private void populateHeader(List<CalorieEntry> history) {
        if (history == null || history.isEmpty()) {
            tvTodayCaloriesLarge.setText("0");
            tvWeeklyAverage.setText("Weekly Average: 0 kcal");
            return;
        }

        // Use server data for today's count (more accurate than local cache)
        float todayCalories = history.get(0).getCalorieCount();
        tvTodayCaloriesLarge.setText(String.format(Locale.getDefault(), "%,.0f", todayCalories));

        float totalCalories = 0;
        for (CalorieEntry entry : history) {
            totalCalories += entry.getCalorieCount();
        }

        int average = totalCalories > 0 ? (int)(totalCalories / history.size()) : 0;
        tvWeeklyAverage.setText(String.format(Locale.getDefault(), "Weekly Average: %,d kcal", average));
    }

    private void setupRecyclerView(List<CalorieEntry> history) {
        rvCaloriesHistory.setLayoutManager(new LinearLayoutManager(this));
        CalorieHistoryAdapter adapter = new CalorieHistoryAdapter(history);
        rvCaloriesHistory.setAdapter(adapter);
    }

    private void setupBarChart(List<CalorieEntry> history) {
        if (history == null || history.isEmpty()) return;

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        List<CalorieEntry> reversedHistory = new ArrayList<>(history);
        Collections.reverse(reversedHistory);

        for (int i = 0; i < reversedHistory.size(); i++) {
            CalorieEntry entry = reversedHistory.get(i);
            entries.add(new BarEntry(i, entry.getCalorieCount()));
            labels.add(entry.getDayOfWeek());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Weekly Calories");

        // --- FIX 3: Safe Color Handling ---
        try {
            dataSet.setColor(getColor(R.color.accent_primary));
            dataSet.setValueTextColor(getColor(R.color.text_primary));
        } catch (Exception e) {
            dataSet.setColor(Color.RED); // Using RED for calories
            dataSet.setValueTextColor(Color.BLACK);
        }
        dataSet.setValueTextSize(10f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        barChart.setData(barData);
        styleBarChart(labels);
        barChart.invalidate();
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

        // Remove decimal points from Left Axis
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
            return "";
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