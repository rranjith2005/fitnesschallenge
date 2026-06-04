package com.simats.fitnesschallenge;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class Account_deleted extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_deleted);

        TextView returnToStartBtn = findViewById(R.id.btn_return_start);
        TextView createAccountBtn = findViewById(R.id.btn_create_account);

        // Navigate to MainActivity when "Return to Start" is clicked
        returnToStartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Account_deleted.this, MainActivity.class);
                startActivity(intent);
                finish();  // Close the current activity
            }
        });

        // Navigate to User_signup activity when "Create New Account" is clicked
        createAccountBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Account_deleted.this, User_signup.class);
                startActivity(intent);
            }
        });
    }
}
