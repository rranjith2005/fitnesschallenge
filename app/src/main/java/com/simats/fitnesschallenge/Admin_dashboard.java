package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView; // ADDED

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Admin_dashboard extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // --- Find views ---
        Button createChallengeButton = findViewById(R.id.btn_create_challenge);
        // ADDED: Find the profile ImageView by its new ID
        ImageView profileIcon = findViewById(R.id.profile_icon);


        // --- Set click listeners ---
        createChallengeButton.setOnClickListener(view -> {
            Intent intent = new Intent(Admin_dashboard.this, Create_challenge.class);
            startActivity(intent);
        });

        // ADDED: Set a click listener for the profile icon
        profileIcon.setOnClickListener(view -> {
            Intent intent = new Intent(Admin_dashboard.this, Admin_profile.class);
            startActivity(intent);
        });
    }
}