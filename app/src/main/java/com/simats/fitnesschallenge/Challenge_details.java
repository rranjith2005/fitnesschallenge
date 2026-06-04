package com.simats.fitnesschallenge;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.CreateChallengeResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Challenge_details extends AppCompatActivity {

    private TextInputEditText etChallengeName, etChallengeDescription;

    private int currentUserId;
    private String mode, metric, startDate;
    private int duration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_details);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        if (currentUserId == -1) {
            Toast.makeText(this, "Error: You are not logged in.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, Login.class));
            finish();
            return;
        }

        Intent intent = getIntent();
        mode = intent.getStringExtra("CHALLENGE_MODE");
        metric = intent.getStringExtra("CHALLENGE_METRIC");
        duration = intent.getIntExtra("CHALLENGE_DURATION", 7);
        startDate = intent.getStringExtra("CHALLENGE_START_DATE");

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        etChallengeName = findViewById(R.id.et_challenge_name);
        etChallengeDescription = findViewById(R.id.et_challenge_description);

        findViewById(R.id.btn_save_and_review).setOnClickListener(v -> {
            String title = etChallengeName.getText().toString().trim();
            String description = etChallengeDescription.getText().toString().trim();

            if (title.isEmpty()) {
                etChallengeName.setError("Challenge name is required.");
                return;
            }
            createChallengeOnServer(title, description, mode, metric, duration, startDate);
        });
    }

    private void createChallengeOnServer(String title, String description, String mode, String metric, int duration, String startDate) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Creating Challenge...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Call<CreateChallengeResponse> call = RetrofitClient.getService().createChallenge(
                currentUserId, title, description, mode, metric, duration, startDate
        );

        call.enqueue(new Callback<CreateChallengeResponse>() {
            @Override
            public void onResponse(@NonNull Call<CreateChallengeResponse> call, @NonNull Response<CreateChallengeResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(Challenge_details.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();

                    int newChallengeId = response.body().getChallengeId();

                    Intent intent = new Intent(Challenge_details.this, Challenge_summary.class);
                    intent.putExtra("CHALLENGE_ID", newChallengeId);
                    intent.putExtra("CHALLENGE_NAME", title);
                    intent.putExtra("CHALLENGE_DESCRIPTION", description);

                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(Challenge_details.this, "Failed to create challenge.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(@NonNull Call<CreateChallengeResponse> call, @NonNull Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(Challenge_details.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}