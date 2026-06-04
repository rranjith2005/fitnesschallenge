package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;

public class MainActivity extends AppCompatActivity {

    Button btnGetStarted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- 1. AUTO-LOGIN CHECK ---
        // This runs immediately. If logged in, we skip this screen.
        try {
            SharedPreferencesHelper prefs = new SharedPreferencesHelper(this);
            int userId = prefs.getUserId();

            if (userId != -1) {
                String role = prefs.getUserRole();
                Intent intent;
                if ("admin".equalsIgnoreCase(role)) {
                    intent = new Intent(MainActivity.this, Admin_dashboard.class);
                } else {
                    // Redirects to your Home Dashboard
                    intent = new Intent(MainActivity.this, MainHubActivity.class);
                }
                startActivity(intent);
                finish(); // Close this activity so back button doesn't return here
                return;
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Auto-login failed: " + e.getMessage());
        }
        // ---------------------------

        setContentView(R.layout.activity_main);

        // --- 2. SETUP UI ---
        // We only initialize the button that actually exists in your XML
        btnGetStarted = findViewById(R.id.btn_get_started);

        if (btnGetStarted != null) {
            btnGetStarted.setOnClickListener(v -> {
                // Navigate to Subscription or Login/Signup flow
                startActivity(new Intent(MainActivity.this, SubscriptionActivity.class));
                finish();
            });
        }
    }
}