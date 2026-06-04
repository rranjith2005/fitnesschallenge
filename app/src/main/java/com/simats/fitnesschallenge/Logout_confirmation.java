package com.simats.fitnesschallenge;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Logout_confirmation extends AppCompatActivity {

    TextView btnLogout, btnStayConnected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_logout_confirmation);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnLogout = findViewById(R.id.btn_logout);
        btnStayConnected = findViewById(R.id.btn_stay_connected);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    // --- 1. NUCLEAR WIPE (Clear Every Possible Save File) ---
                    // We clear "FitnessAppPrefs" (CamelCase)
                    getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE).edit().clear().commit();

                    // We ALSO clear "fitness_app_prefs" (lowercase) just in case
                    getSharedPreferences("fitness_app_prefs", Context.MODE_PRIVATE).edit().clear().commit();

                    // Note: using .commit() here instead of .apply() to force it to happen INSTANTLY
                    // -------------------------------------------------------

                    Toast.makeText(Logout_confirmation.this, "Logged Out", Toast.LENGTH_SHORT).show();

                    // --- 2. GO TO LOGIN PAGE (Safer than MainActivity) ---
                    Intent intent = new Intent(Logout_confirmation.this, Login.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();

                } catch (Exception e) {
                    // If it crashes during clearing, force close anyway
                    Toast.makeText(Logout_confirmation.this, "Error during logout", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        btnStayConnected.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}