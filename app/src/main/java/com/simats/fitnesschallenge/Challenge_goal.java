package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class Challenge_goal extends AppCompatActivity {

    private ChipGroup chipGroupMetrics;
    private TextView tvMetricDescription;

    // This variable will hold the mode (e.g., "LEADERBOARD") passed from the previous screen.
    private String selectedMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_goal);

        // Receive the mode from the Challenge_mode activity.
        selectedMode = getIntent().getStringExtra("CHALLENGE_MODE");

        // Standard Toolbar and UI setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        chipGroupMetrics = findViewById(R.id.chip_group_metrics);
        tvMetricDescription = findViewById(R.id.tv_metric_description);

        // Set initial description text based on the default selected chip
        updateDescriptionText(chipGroupMetrics.getCheckedChipId());

        // Update the description whenever the user selects a different chip
        chipGroupMetrics.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                updateDescriptionText(checkedIds.get(0));
            }
        });

        Button btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(Challenge_goal.this, Challenge_duration.class);

            // Pass BOTH the mode from the previous screen AND the newly selected metric to the next screen.
            intent.putExtra("CHALLENGE_MODE", selectedMode);
            intent.putExtra("CHALLENGE_METRIC", getSelectedMetric());
            startActivity(intent);
        });
    }

    // Helper method to get the text of the currently selected chip.
    private String getSelectedMetric() {
        int checkedId = chipGroupMetrics.getCheckedChipId();
        if (checkedId != View.NO_ID) {
            Chip selectedChip = findViewById(checkedId);
            return selectedChip.getText().toString();
        }
        return "Steps"; // Default value in case none is selected for safety.
    }

    // Updates the descriptive text below the chips.
    private void updateDescriptionText(int checkedId) {
        String description = "";
        if (checkedId == R.id.chip_steps) {
            description = "Your Leaderboard challenge will be scored high to low based on total steps moved.";
        } else if (checkedId == R.id.chip_distance) {
            description = "Your Leaderboard challenge will be scored high to low based on total distance covered.";
        } else if (checkedId == R.id.chip_minutes) {
            description = "Your Leaderboard challenge will be scored high to low based on total active minutes.";
        }
        tvMetricDescription.setText(description);
    }
}

