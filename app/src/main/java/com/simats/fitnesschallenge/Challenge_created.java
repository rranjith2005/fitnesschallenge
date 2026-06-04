package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Challenge_created extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_challenge_created);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- ADDED: Find the views ---
        TextView tvTitle = findViewById(R.id.tv_challenge_title);
        TextView tvDuration = findViewById(R.id.tv_duration);
        Button btnViewChallenge = findViewById(R.id.viewChallengeButton);
        TextView tvBackToHome = findViewById(R.id.backToHome);
        ImageView backArrow = findViewById(R.id.back_arrow);

        // --- ADDED: Get the data from the Intent ---
        Intent intent = getIntent();
        String title = intent.getStringExtra("CHALLENGE_TITLE");
        String startDate = intent.getStringExtra("START_DATE");
        String endDate = intent.getStringExtra("END_DATE");
        String duration = startDate + " - " + endDate;

        // --- ADDED: Populate the views with the received data ---
        tvTitle.setText(title);
        tvDuration.setText(duration);

        // --- ADDED: Set up click listeners for navigation ---
        btnViewChallenge.setOnClickListener(v -> {
            // TODO: Navigate to the specific challenge details screen
            // For now, let's go to the main user dashboard
            Intent dashboardIntent = new Intent(this, Admin_dashboard.class);
            dashboardIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(dashboardIntent);
            finish();
        });

        tvBackToHome.setOnClickListener(v -> {
            Intent dashboardIntent = new Intent(this, Admin_dashboard.class);
            dashboardIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(dashboardIntent);
            finish();
        });

        backArrow.setOnClickListener(v -> finish());
    }
}