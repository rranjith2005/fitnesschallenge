package com.simats.fitnesschallenge;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Delete_account extends AppCompatActivity {

    private EditText etPassword;
    private int currentUserId; // ADDED: To store the logged-in user's ID
    private SharedPreferencesHelper prefsHelper; // ADDED: To handle logout

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_account);

        // --- ADDED: Get the logged-in user's ID ---
        prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        // Find views
        TextView btnDelete = findViewById(R.id.btn_delete_account);
        TextView btnCancel = findViewById(R.id.btn_cancel);
        etPassword = findViewById(R.id.et_password);

        // --- UPDATED: The Delete button now calls the server ---
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password = etPassword.getText().toString().trim();

                if (TextUtils.isEmpty(password)) {
                    etPassword.setError("Password is required to delete your account.");
                    return;
                }

                // If validation passes, call the method to perform the API call
                deleteUserAccount(password);
            }
        });

        // Cancel button logic is unchanged
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // --- ADDED: This is the new method that handles the entire server communication ---
    private void deleteUserAccount(String password) {
        // Safety check
        if (currentUserId == -1) {
            Toast.makeText(this, "Error: You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Deleting Account...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Create the network call using Retrofit
        Call<GenericResponse> call = RetrofitClient.getService().deleteAccount(currentUserId, password);

        // Execute the call asynchronously
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();

                if (response.isSuccessful() && response.body() != null) {
                    // Check the 'status' from your PHP script's JSON response
                    if ("success".equalsIgnoreCase(response.body().getStatus())) {
                        Toast.makeText(Delete_account.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();

                        // --- IMPORTANT: Log the user out completely ---
                        // This clears their saved user ID from the phone
                        prefsHelper.logoutUser();

                        // Navigate to the confirmation screen
                        Intent intent = new Intent(Delete_account.this, Account_deleted.class);
                        // Clear all previous screens from the back stack
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        // Show the error message from the server (e.g., "Incorrect password.")
                        Toast.makeText(Delete_account.this, response.body().getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    // Handle server errors
                    Toast.makeText(Delete_account.this, "Server error, please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                // Handle network errors
                Toast.makeText(Delete_account.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}