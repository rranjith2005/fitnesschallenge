package com.simats.fitnesschallenge;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class reset_password extends AppCompatActivity {

    private EditText etNewPassword, etConfirmPassword;
    private Button btnResetPassword;
    private ImageView backArrow, eyeNew, eyeConfirm;

    private boolean isNewPassVisible = false;
    private boolean isConfirmPassVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etNewPassword = findViewById(R.id.new_password);
        etConfirmPassword = findViewById(R.id.confirm_password);
        btnResetPassword = findViewById(R.id.reset_password_btn);
        backArrow = findViewById(R.id.back_arrow);
        eyeNew = findViewById(R.id.eye_new);
        eyeConfirm = findViewById(R.id.eye_confirm);
    }

    private void setupClickListeners() {
        backArrow.setOnClickListener(v -> finish());

        btnResetPassword.setOnClickListener(v -> {
            String newPass = etNewPassword.getText().toString().trim();
            String confirmPass = etConfirmPassword.getText().toString().trim();

            if (validateInputs(newPass, confirmPass)) {
                // Pass both passwords to the server method
                resetPasswordOnServer(newPass, confirmPass);
            }
        });

        // --- Password Visibility Toggle Logic (Unchanged) ---
        eyeNew.setOnClickListener(v -> {
            if (isNewPassVisible) {
                etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                isNewPassVisible = false;
            } else {
                etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                isNewPassVisible = true;
            }
            etNewPassword.setSelection(etNewPassword.getText().length());
        });

        eyeConfirm.setOnClickListener(v -> {
            if (isConfirmPassVisible) {
                etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                isConfirmPassVisible = false;
            } else {
                etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                isConfirmPassVisible = true;
            }
            etConfirmPassword.setSelection(etConfirmPassword.getText().length());
        });
    }

    // --- UPDATED: This method now sends both passwords to the server ---
    private void resetPasswordOnServer(String newPassword, String confirmPassword) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Resetting Password...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // UPDATED: The Retrofit call now uses the updated method with two parameters
        Call<GenericResponse> call = RetrofitClient.getService().resetPassword(newPassword, confirmPassword);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(reset_password.this, response.body().getMessage(), Toast.LENGTH_LONG).show();

                    if ("success".equalsIgnoreCase(response.body().getStatus())) {
                        Intent intent = new Intent(reset_password.this, Login.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                } else {
                    Toast.makeText(reset_password.this, "Server error, please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(reset_password.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Client-side validation is unchanged and still provides good, instant feedback.
    private boolean validateInputs(String newPass, String confirmPass) {
        if (TextUtils.isEmpty(newPass)) { etNewPassword.setError("Enter new password"); return false; }
        if (newPass.length() < 8) { etNewPassword.setError("At least 8 characters required"); return false; }
        if (!newPass.matches(".*[A-Z].*")) { etNewPassword.setError("Must include an uppercase letter"); return false; }
        if (!newPass.matches(".*[a-z].*")) { etNewPassword.setError("Must include a lowercase letter"); return false; }
        if (!newPass.matches(".*[0-9].*")) { etNewPassword.setError("Must include a number"); return false; }
        if (!newPass.matches(".*[!@#$%^&*+=?-].*")) { etNewPassword.setError("Must include a special character"); return false; }
        if (!newPass.equals(confirmPass)) { etConfirmPassword.setError("Passwords do not match"); return false; }
        return true;
    }
}