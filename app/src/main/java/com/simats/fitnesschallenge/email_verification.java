package com.simats.fitnesschallenge;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class email_verification extends AppCompatActivity {

    private ImageView backArrow;
    private TextView emailTextView, resendCodeText, returnToLoginText;
    private EditText verificationCodeEditText;
    private Button verifyCodeButton;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_verification);

        userEmail = getIntent().getStringExtra("USER_EMAIL");

        initViews();
        displayMaskedEmail();
        setupClickListeners();
    }

    private void initViews() {
        backArrow = findViewById(R.id.back_arrow);
        emailTextView = findViewById(R.id.email);
        verificationCodeEditText = findViewById(R.id.verification_code);
        verifyCodeButton = findViewById(R.id.verify_code_btn);
        resendCodeText = findViewById(R.id.resend_code);
        returnToLoginText = findViewById(R.id.return_to_login);
    }

    private void displayMaskedEmail() {
        if (userEmail != null && !userEmail.isEmpty() && emailTextView != null) {
            int atIndex = userEmail.indexOf('@');
            if (atIndex > 2) {
                String start = userEmail.substring(0, 1);
                String end = userEmail.substring(atIndex - 1);
                emailTextView.setText(start + "****" + end);
            } else {
                emailTextView.setText(userEmail);
            }
        }
    }

    private void setupClickListeners() {
        backArrow.setOnClickListener(v -> finish());
        resendCodeText.setOnClickListener(v -> resendOtp());
        returnToLoginText.setOnClickListener(v -> {
            Intent intent = new Intent(this, Login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        verifyCodeButton.setOnClickListener(v -> {
            String code = verificationCodeEditText.getText().toString().trim();
            if (TextUtils.isEmpty(code)) {
                verificationCodeEditText.setError("Verification code is required.");
                return;
            }
            verifyOtpOnServer(code);
        });
    }

    private void verifyOtpOnServer(String otp) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Verifying OTP...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        RetrofitClient.getService().verifyOtp(otp).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(email_verification.this, "OTP Verified!", Toast.LENGTH_SHORT).show();
                    // Navigate to the reset password screen on success
                    Intent intent = new Intent(email_verification.this, reset_password.class);
                    startActivity(intent);
                } else {
                    String message = (response.body() != null) ? response.body().getMessage() : "Invalid OTP.";
                    Toast.makeText(email_verification.this, message, Toast.LENGTH_LONG).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(email_verification.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendOtp() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Resending OTP...");
        progressDialog.show();

        RetrofitClient.getService().generateOtp(userEmail).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(email_verification.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
            }
        });
    }
}