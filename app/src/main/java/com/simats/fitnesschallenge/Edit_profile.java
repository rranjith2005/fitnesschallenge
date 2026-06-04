package com.simats.fitnesschallenge;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.model.UserProfile;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Edit_profile extends AppCompatActivity {

    private ImageView ivBack;
    private TextView btnSave;
    private TextInputEditText etFullName, etUsername, etEmail, etPhone, etBio;
    private TextInputEditText etHeight, etWeight, etAge, etWeeklyGoal;
    private AutoCompleteTextView etFitnessLevel;

    // REMOVED btnNotificationSettings from here
    private LinearLayout btnChangePassword, btnLogOut, btnDeleteAccount;

    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        initViews();
        setupFitnessLevelDropdown();
        populateFields();
        setupListeners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.iv_back);
        btnSave = findViewById(R.id.btn_save);

        etFullName = findViewById(R.id.et_full_name);
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);

        // Force Phone Field to Number Only in Java (Safe Fallback)
        etPhone.setInputType(InputType.TYPE_CLASS_NUMBER);

        etHeight = findViewById(R.id.et_height);
        etWeight = findViewById(R.id.et_weight);
        etAge = findViewById(R.id.et_age);
        etFitnessLevel = findViewById(R.id.et_fitness_level);
        etWeeklyGoal = findViewById(R.id.et_weekly_goal);
        // etBio = findViewById(R.id.et_bio);

        btnChangePassword = findViewById(R.id.btn_change_password);
        btnLogOut = findViewById(R.id.btn_log_out);
        btnDeleteAccount = findViewById(R.id.btn_delete_account);
    }

    private void setupFitnessLevelDropdown() {
        String[] fitnessLevels = new String[]{"Beginner", "Intermediate", "Advanced", "Expert"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, fitnessLevels);
        etFitnessLevel.setAdapter(adapter);
    }

    private void populateFields() {
        UserProfile userProfile = (UserProfile) getIntent().getSerializableExtra("USER_PROFILE_DATA");
        if (userProfile != null) {
            etFullName.setText(userProfile.getFullName());
            etUsername.setText(userProfile.getUsername());
            etEmail.setText(userProfile.getEmail());
            etPhone.setText(userProfile.getPhone());
            etHeight.setText(userProfile.getHeight());
            etWeight.setText(userProfile.getWeight());
            if (userProfile.getAge() > 0) etAge.setText(String.valueOf(userProfile.getAge()));
            etWeeklyGoal.setText(userProfile.getWeeklyGoal());
            etFitnessLevel.setText(userProfile.getFitnessLevel(), false);
            if(etBio != null) etBio.setText(userProfile.getBio());
        }
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> onBackPressed());
        btnSave.setOnClickListener(v -> saveProfileChangesToServer());

        btnChangePassword.setOnClickListener(v -> startActivity(new Intent(this, Change_password.class)));
        btnLogOut.setOnClickListener(v -> startActivity(new Intent(this, Logout_confirmation.class)));
        btnDeleteAccount.setOnClickListener(v -> startActivity(new Intent(this, Delete_account.class)));
    }

    private void saveProfileChangesToServer() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Saving Profile...");
        progressDialog.setCancelable(false);
        progressDialog.show();
        updateTextFieldsOnly(progressDialog);
    }

    private void updateTextFieldsOnly(ProgressDialog progressDialog) {
        String fullName = etFullName.getText().toString();
        String username = etUsername.getText().toString();
        String email = etEmail.getText().toString();
        String phone = etPhone.getText().toString().trim(); // Trim spaces
        String heightStr = etHeight.getText().toString();
        String weightStr = etWeight.getText().toString();
        int age = etAge.getText().toString().isEmpty() ? 0 : Integer.parseInt(etAge.getText().toString());
        String fitnessLevel = etFitnessLevel.getText().toString();
        String weeklyGoal = etWeeklyGoal.getText().toString();
        String bio = (etBio != null) ? etBio.getText().toString() : "";

        // UPDATED VALIDATION BLOCK
        if (!phone.isEmpty()) {
            // Check 1: Must contain only digits (No alphabets or special chars)
            if (!phone.matches("\\d+")) {
                etPhone.setError("Phone number can only contain numbers.");
                progressDialog.dismiss();
                return;
            }
            // Check 2: Must be exactly 10 digits
            if (phone.length() != 10) {
                etPhone.setError("Phone number must be exactly 10 digits.");
                progressDialog.dismiss();
                return;
            }
        }

        try {
            if (!heightStr.isEmpty()) {
                float heightCm = Float.parseFloat(heightStr);
                if (heightCm < 50 || heightCm > 250) {
                    etHeight.setError("Enter realistic height (50-250 cm).");
                    progressDialog.dismiss();
                    return;
                }
            }
            if (!weightStr.isEmpty()) {
                float weightKg = Float.parseFloat(weightStr);
                if (weightKg < 30 || weightKg > 300) {
                    etWeight.setError("Enter realistic weight (20-300 kg).");
                    progressDialog.dismiss();
                    return;
                }
            }
        } catch (NumberFormatException e) {
            etHeight.setError("Invalid number");
            etWeight.setError("Invalid number");
            progressDialog.dismiss();
            return;
        }

        Call<GenericResponse> call = RetrofitClient.getService().updateUserProfile(
                currentUserId, fullName, username, email, phone, heightStr, weightStr, age, fitnessLevel, weeklyGoal, bio
        );
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    setResult(Activity.RESULT_OK);
                    finish();
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Failed to update profile.";
                    Toast.makeText(Edit_profile.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(Edit_profile.this, "Update Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}