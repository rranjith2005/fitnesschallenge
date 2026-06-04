package com.simats.fitnesschallenge;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.service.LoginResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Login extends AppCompatActivity {

    private EditText email, password;
    private Button loginButton;
    private TextView forgotpassword, signup;
    private ImageView togglePassword; // Declared ImageView
    private SharedPreferencesHelper sharedPreferencesHelper;

    // Boolean to track password visibility state
    private boolean isPasswordVisible = false;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = findViewById(R.id.et_email);
        password = findViewById(R.id.et_password);
        loginButton = findViewById(R.id.btn_login);
        forgotpassword = findViewById(R.id.tv_forgot_password);
        signup = findViewById(R.id.tv_signup);
        togglePassword = findViewById(R.id.iv_toggle_password); // Initialize ImageView

        sharedPreferencesHelper = new SharedPreferencesHelper(this);

        setupClickListeners();
    }

    private void setupClickListeners() {
        // --- PASSWORD TOGGLE LOGIC ---
        togglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                // Hide Password
                password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                // Optional: Change icon to "eye with slash" if you have that drawable
                // togglePassword.setImageResource(R.drawable.ic_visibility_off);
                isPasswordVisible = false;
            } else {
                // Show Password
                password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                // Optional: Change icon to "open eye"
                // togglePassword.setImageResource(R.drawable.ic_visibility);
                isPasswordVisible = true;
            }
            // Move cursor to the end of the text
            password.setSelection(password.getText().length());
        });
        // -----------------------------

        loginButton.setOnClickListener(view -> {
            String emailString = email.getText().toString().trim();
            String passwordString = password.getText().toString().trim();
            if (emailString.isEmpty() || passwordString.isEmpty()) {
                Toast.makeText(Login.this, "Enter email and password", Toast.LENGTH_SHORT).show();
            } else {
                login(emailString, passwordString);
            }
        });

        forgotpassword.setOnClickListener(view -> {
            startActivity(new Intent(Login.this, forgot_password.class));
        });

        signup.setOnClickListener(view -> {
            startActivity(new Intent(Login.this, User_signup.class));
        });
    }

    private void login(String email, String password) {
        ProgressDialog p = new ProgressDialog(this);
        p.setMessage("Logging In...");
        p.setCancelable(false);
        p.show();

        RetrofitClient.getService().login(email, password).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                p.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse res = response.body();
                    if (res.getStatus().equalsIgnoreCase("success")) {
                        Toast.makeText(Login.this, res.getMessage(), Toast.LENGTH_SHORT).show();

                        LoginResponse.User user = res.getUser();
                        if (user != null) {
                            getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE)
                                    .edit()
                                    .clear()
                                    .apply();

                            sharedPreferencesHelper.saveUserSession(user.getId(), user.getRole());

                            if ("admin".equalsIgnoreCase(user.getRole())) {
                                startActivity(new Intent(Login.this, Admin_dashboard.class));
                            } else {
                                startActivity(new Intent(Login.this, MainHubActivity.class));
                            }
                            finish();
                        } else {
                            Toast.makeText(Login.this, "User data not found.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(Login.this, res.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Login.this, "Server Error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                p.dismiss();
                Toast.makeText(Login.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}