package com.simats.fitnesschallenge;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Available_challenges extends AppCompatActivity {

    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_available_challenges);

        // Get the logged-in user's ID
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        // Find all the buttons
        Button pushupBtn = findViewById(R.id.challenge3);
        //Button squatsBtn = findViewById(R.id.challenge2);
        //Button stepsBtn = findViewById(R.id.challenge1); // This button links to the Situps Challenge in your DB

        // The Pushup Challenge has id = 1 in your database
        pushupBtn.setOnClickListener(v -> {
            joinChallengeAndNavigate(1, Pushup_start_challenge.class);
        });

        /*The Squats Challenge has id = 3 in your database
        squatsBtn.setOnClickListener(v -> {
            joinChallengeAndNavigate(3, Squats_start_challenge.class);
        });*/

        /*The Situps Challenge has id = 2 in your database.
        stepsBtn.setOnClickListener(v -> {
            joinChallengeAndNavigate(2, Steps_challenge_start.class);
        });*/
    }

    /**
     * This helper method now contains the updated logic to handle the "already joined" case.
     *
     * @param challengeId      The ID of the challenge to join (e.g., 1 for Pushups).
     * @param destinationClass The Activity to navigate to on success (e.g., Pushup_start_challenge.class).
     */
    private void joinChallengeAndNavigate(int challengeId, Class<?> destinationClass) {
        if (currentUserId == -1) {
            Toast.makeText(this, "You must be logged in to join a challenge.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Use a more neutral message for the loading dialog
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Checking Challenge Status...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Call<GenericResponse> call = RetrofitClient.getService().joinChallenge(currentUserId, challengeId);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    String status = response.body().getStatus();
                    String message = response.body().getMessage();

                    // --- THIS IS THE CORRECTED LOGIC ---
                    // The app now checks for two success conditions:
                    // 1. The server reports "success".
                    // 2. The server's message confirms the user has "already joined".
                    //
                    if ("success".equals(status) || (message != null && message.toLowerCase().contains("already joined"))) {
                        // If either condition is true, navigate to the next screen.
                        Intent intent = new Intent(Available_challenges.this, destinationClass);
                        startActivity(intent);
                    } else {
                        // Show any other actual error message from the server
                        Toast.makeText(Available_challenges.this, message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Handle server errors like 404 or 500
                    Toast.makeText(Available_challenges.this, "Failed to join. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                // Handle network errors like no internet connection
                Toast.makeText(Available_challenges.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}