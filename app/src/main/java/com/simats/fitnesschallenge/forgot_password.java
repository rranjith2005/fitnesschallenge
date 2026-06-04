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

import com.simats.fitnesschallenge.model.CheckEmailResponse;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class forgot_password extends AppCompatActivity {

    private ImageView backArrow;
    private EditText emailEditText;
    private Button continueButton;
    private TextView returnToLoginText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        initViews();
        setupClickListeners();
    }

    private void initViews() {
        backArrow = findViewById(R.id.back_arrow);
        emailEditText = findViewById(R.id.email);
        continueButton = findViewById(R.id.continue_btn);
        returnToLoginText = findViewById(R.id.return_to_login);
    }

    private void setupClickListeners() {
        backArrow.setOnClickListener(v -> finish());
        returnToLoginText.setOnClickListener(v -> startActivity(new Intent(this, Login.class)));

        continueButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                emailEditText.setError("Email address is required.");
                return;
            }
            checkEmailAndGenerateOtp(email);
        });
    }

    private void checkEmailAndGenerateOtp(String email) {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Sending OTP...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        RetrofitClient.getService().checkEmailExists(email).enqueue(new Callback<CheckEmailResponse>() {
            @Override
            public void onResponse(Call<CheckEmailResponse> call, Response<CheckEmailResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isExists()) {
                    RetrofitClient.getService().generateOtp(email).enqueue(new Callback<GenericResponse>() {
                        @Override
                        public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                            progressDialog.dismiss();
                            if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                                Toast.makeText(forgot_password.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(forgot_password.this, email_verification.class);
                                intent.putExtra("USER_EMAIL", email);
                                startActivity(intent);
                            } else {
                                Toast.makeText(forgot_password.this, "Failed to send OTP.", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<GenericResponse> call, Throwable t) {
                            progressDialog.dismiss();
                            Toast.makeText(forgot_password.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    progressDialog.dismiss();
                    emailEditText.setError("No account found with this email address.");
                }
            }

            @Override
            public void onFailure(Call<CheckEmailResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(forgot_password.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}