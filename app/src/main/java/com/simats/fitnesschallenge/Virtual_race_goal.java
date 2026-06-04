package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;

public class Virtual_race_goal extends AppCompatActivity {

    // --- UPDATED: Variable to store data from the previous screen ---
    private String selectedMode;
    private TextInputEditText etRaceDistance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_virtual_race_goal);

        // --- UPDATED: Receive the mode from Challenge_mode activity ---
        selectedMode = getIntent().getStringExtra("CHALLENGE_MODE");

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        // Find the EditText for the race distance
        etRaceDistance = findViewById(R.id.et_race_distance);

        Button btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> {
            String raceDistance = etRaceDistance.getText().toString().trim();
            if (raceDistance.isEmpty()) {
                etRaceDistance.setError("Please enter a race distance.");
                return;
            }

            Intent intent = new Intent(this, Challenge_duration.class);

            // --- UPDATED: Pass the mode and the race distance as the "metric" ---
            intent.putExtra("CHALLENGE_MODE", selectedMode);
            // Example: "5 km" or "10 miles"
            intent.putExtra("CHALLENGE_METRIC", raceDistance);
            startActivity(intent);
        });
    }
}
