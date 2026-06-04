package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Pushup_start_challenge extends AppCompatActivity {

    private Button btnStartChallenge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pushup_start_challenge);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnStartChallenge = findViewById(R.id.btn_start_challenge);

        // Only Start Challenge logic remains
        btnStartChallenge.setOnClickListener(view -> {
            Intent intent = new Intent(Pushup_start_challenge.this, Pushup_challenge.class);
            startActivity(intent);
        });
    }
}