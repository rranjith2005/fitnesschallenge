package com.simats.fitnesschallenge;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Change_password extends AppCompatActivity {

    // REMOVED: The EditText for the current password is no longer needed.
    private EditText etNewPassword, etConfirmPassword;
    private Button btnReset;

    private boolean isNewPassVisible = false;
    private boolean isConfirmPassVisible = false;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        // Initialize views
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        btnReset = findViewById(R.id.btn_reset);

        // --- PASSWORD VISIBILITY TOGGLES (Your existing code is perfect) ---
        etNewPassword.setOnTouchListener((v, event) -> {
            final int DRAWABLE_END = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (etNewPassword.getRight() - etNewPassword.getCompoundDrawables()[DRAWABLE_END].getBounds().width())) {
                    if (isNewPassVisible) {
                        etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        isNewPassVisible = false;
                    } else {
                        etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        isNewPassVisible = true;
                    }
                    etNewPassword.setSelection(etNewPassword.getText().length());
                    return true;
                }
            }
            return false;
        });

        etConfirmPassword.setOnTouchListener((v, event) -> {
            final int DRAWABLE_END = 2;
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (etConfirmPassword.getRight() - etConfirmPassword.getCompoundDrawables()[DRAWABLE_END].getBounds().width())) {
                    if (isConfirmPassVisible) {
                        etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        isConfirmPassVisible = false;
                    } else {
                        etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        isConfirmPassVisible = true;
                    }
                    etConfirmPassword.setSelection(etConfirmPassword.getText().length());
                    return true;
                }
            }
            return false;
        });

        // UPDATED: The Reset button no longer checks for the current password
        btnReset.setOnClickListener(v -> {
            String newPass = etNewPassword.getText().toString().trim();
            String confirmPass = etConfirmPassword.getText().toString().trim();

            if (validateInputs(newPass, confirmPass)) {
                changePasswordOnServer(newPass);
            }
        });
    }

    // --- UPDATED: This method now only takes the new password ---
    private void changePasswordOnServer(String newPassword) {
        if (currentUserId == -1) {
            Toast.makeText(this, "Error: You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Updating Password...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // UPDATED: The Retrofit call now uses the simplified method
        Call<GenericResponse> call = RetrofitClient.getService().changePassword(currentUserId, newPassword);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(Change_password.this, response.body().getMessage(), Toast.LENGTH_LONG).show();

                    if ("success".equalsIgnoreCase(response.body().getStatus())) {
                        finish(); // Go back to the profile screen on success
                    }
                } else {
                    Toast.makeText(Change_password.this, "Server error, please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(Change_password.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Your existing validation logic is excellent and remains unchanged
    private boolean validateInputs(String newPass, String confirmPass) {
        if (TextUtils.isEmpty(newPass)) {
            etNewPassword.setError("Enter new password");
            return false;
        }
        if (newPass.length() < 8) {
            etNewPassword.setError("At least 8 characters required");
            return false;
        }
        if (!newPass.matches(".*[A-Z].*")) {
            etNewPassword.setError("Must include an uppercase letter");
            return false;
        }
        if (!newPass.matches(".*[a-z].*")) {
            etNewPassword.setError("Must include a lowercase letter");
            return false;
        }
        if (!newPass.matches(".*[0-9].*")) {
            etNewPassword.setError("Must include a number");
            return false;
        }
        if (!newPass.matches(".*[!@#$%^&*+=?-].*")) {
            etNewPassword.setError("Must include a special character");
            return false;
        }
        if (!newPass.equals(confirmPass)) {
            etConfirmPassword.setError("Passwords do not match");
            return false;
        }
        return true;
    }
}