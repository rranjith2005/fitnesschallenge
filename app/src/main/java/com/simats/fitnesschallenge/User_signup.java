package com.simats.fitnesschallenge;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.simats.fitnesschallenge.service.User_signupResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import java.text.Normalizer;
import java.util.Arrays;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class User_signup extends AppCompatActivity {

    private EditText editName, editEmail, editPassword, confirmPassword;
    private Button btnSignup;
    private TextView tvLoginLink;

    private boolean isNewPassVisible = false;
    private boolean isConfirmPassVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_signup);

        // Initialize Views
        editName = findViewById(R.id.edit_fullname);
        editEmail = findViewById(R.id.edit_email);
        editPassword = findViewById(R.id.edit_password);
        confirmPassword = findViewById(R.id.edit_confirm_password);
        btnSignup = findViewById(R.id.btn_signup);
        tvLoginLink = findViewById(R.id.tv_login);

        confirmPassword.setImeOptions(EditorInfo.IME_ACTION_DONE);
        confirmPassword.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);

        setupPasswordToggles();

        // Signup button
        btnSignup.setOnClickListener(v -> {
            String name = safeToString(editName.getText()).trim();
            String email = safeToString(editEmail.getText()).trim();

            // Clean/normalize BEFORE validation
            String password = clean(safeToString(editPassword.getText()));
            String confirmPass = clean(safeToString(confirmPassword.getText()));

            if (validateInputs(name, email, password, confirmPass)) {
                userSignup(name, email, password, confirmPass);
            }
        });

        // Login link
        tvLoginLink.setOnClickListener(v ->
                startActivity(new Intent(User_signup.this, Login.class)));
    }

    // ===== Helpers =====

    private static String safeToString(Editable e) {
        return e == null ? "" : e.toString();
    }

    private String clean(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFKC);
        s = s.replaceAll("\\p{Cf}", "");
        return s.trim();
    }

    private void setPasswordHidden(EditText et) {
        et.setTransformationMethod(PasswordTransformationMethod.getInstance());
        et.setSelection(et.getText().length());
    }

    private void setPasswordVisible(EditText et) {
        et.setTransformationMethod(null);
        et.setSelection(et.getText().length());
    }

    private boolean tappedEndIcon(EditText et, MotionEvent event) {
        final int DRAWABLE_END = 2;
        if (et.getCompoundDrawables()[DRAWABLE_END] == null) return false;
        int iconWidth = et.getCompoundDrawables()[DRAWABLE_END].getBounds().width();
        int touchAreaStart = et.getRight() - et.getPaddingEnd() - iconWidth;
        return event.getAction() == MotionEvent.ACTION_UP && event.getRawX() >= touchAreaStart;
    }

    private void setupPasswordToggles() {
        setPasswordHidden(editPassword);
        setPasswordHidden(confirmPassword);

        editPassword.setOnTouchListener((v, event) -> {
            if (tappedEndIcon(editPassword, event)) {
                if (isNewPassVisible) {
                    setPasswordHidden(editPassword);
                    editPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0);
                } else {
                    setPasswordVisible(editPassword);
                    editPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0);
                }
                isNewPassVisible = !isNewPassVisible;
                return true;
            }
            return false;
        });

        confirmPassword.setOnTouchListener((v, event) -> {
            if (tappedEndIcon(confirmPassword, event)) {
                if (isConfirmPassVisible) {
                    setPasswordHidden(confirmPassword);
                    confirmPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0);
                } else {
                    setPasswordVisible(confirmPassword);
                    confirmPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0);
                }
                isConfirmPassVisible = !isConfirmPassVisible;
                return true;
            }
            return false;
        });
    }

    // ===== Validation =====

    private boolean validateInputs(String name, String email, String password, String confirmPass) {
        if (TextUtils.isEmpty(name)) {
            editName.setError("Enter your name");
            return false;
        }

        // --- EMAIL VALIDATION UPDATED ---
        if (TextUtils.isEmpty(email)) {
            editEmail.setError("Enter your email");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Please enter a valid email address.");
            return false;
        }

        String emailLower = email.toLowerCase();
        if (!emailLower.endsWith("@gmail.com") && !emailLower.endsWith("@mail.com")) {
            editEmail.setError("Invalid format. We only accept @gmail.com or @mail.com addresses.");
            return false;
        }
        // --------------------------------

        if (TextUtils.isEmpty(password)) {
            editPassword.setError("Enter your password");
            return false;
        }
        if (TextUtils.isEmpty(confirmPass)) {
            confirmPassword.setError("Confirm your password");
            return false;
        }
        if (!password.equals(confirmPass)) {
            confirmPassword.setError("Passwords do not match");
            return false;
        }

        // --- PASSWORD VALIDATION UPDATED FOR DESCRIPTIVE ERRORS ---
        if (password.length() < 8) {
            editPassword.setError("Missing Requirement: Password must be at least 8 characters long.");
            return false;
        }
        if (!password.matches(".*[A-Z].*")) {
            editPassword.setError("Missing Requirement: Add at least one uppercase letter (A-Z).");
            return false;
        }
        if (!password.matches(".*[a-z].*")) {
            editPassword.setError("Missing Requirement: Add at least one lowercase letter (a-z).");
            return false;
        }
        if (!password.matches(".*[0-9].*")) {
            editPassword.setError("Missing Requirement: Add at least one number (0-9).");
            return false;
        }
        if (!password.matches(".*[!@#$%^&+=?\\-].*")) {
            editPassword.setError("Missing Requirement: Add at least one special character (!@#$%^&+=?-).");
            return false;
        }
        // ----------------------------------------------------------

        return true;
    }

    // ===== Network =====

    private void userSignup(String name, String email, String password, String confirmPass) {
        ProgressDialog p = new ProgressDialog(this);
        p.setMessage("Signing you up...");
        p.setCancelable(false);
        p.show();

        Call<User_signupResponse> call = RetrofitClient.getService()
                .registerUser(name, email, password, confirmPass);

        call.enqueue(new Callback<User_signupResponse>() {
            @Override
            public void onResponse(Call<User_signupResponse> call, Response<User_signupResponse> response) {
                p.dismiss();
                if (response.isSuccessful() && response.body() != null) {
                    if ("success".equalsIgnoreCase(response.body().getStatus())) {
                        Toast.makeText(User_signup.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(User_signup.this, Login.class));
                        finish();
                    } else {
                        Toast.makeText(User_signup.this, response.body().getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(User_signup.this, "Server error, please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User_signupResponse> call, Throwable t) {
                p.dismiss();
                Toast.makeText(User_signup.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}