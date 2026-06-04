package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class SubscriptionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);

        MaterialButton btnStartPremium = findViewById(R.id.btn_start_premium);
        TextView tvMaybeLater = findViewById(R.id.tv_maybe_later);

        // Logic 1: If Subscription button is touched -> Move to Login Page
        btnStartPremium.setOnClickListener(v -> {
            // Optional: Close this screen so back button doesn't return here
        });

        // Logic 2: If "Maybe Later" is touched -> No response
        tvMaybeLater.setOnClickListener(v -> {
            Intent intent = new Intent(SubscriptionActivity.this, Login.class);
            startActivity(intent);
            finish();
        });
    }
}