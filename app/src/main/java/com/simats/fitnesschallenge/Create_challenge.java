package com.simats.fitnesschallenge;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class Create_challenge extends AppCompatActivity {

    private Button btnStartDate, btnEndDate, btnCreate;
    private EditText etChallengeTitle, etChallengeDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_challenge);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        etChallengeTitle = findViewById(R.id.et_challenge_title);
        etChallengeDetails = findViewById(R.id.et_challenge_details);
        btnStartDate = findViewById(R.id.btn_start_date);
        btnEndDate = findViewById(R.id.btn_end_date);
        btnCreate = findViewById(R.id.btn_create);
    }

    private void setupClickListeners() {
        btnStartDate.setOnClickListener(v -> showDatePickerDialog(btnStartDate));
        btnEndDate.setOnClickListener(v -> showDatePickerDialog(btnEndDate));

        // UPDATED: This listener now gathers and sends the data
        btnCreate.setOnClickListener(v -> {
            String title = etChallengeTitle.getText().toString();
            String startDate = btnStartDate.getText().toString();
            String endDate = btnEndDate.getText().toString();

            // Navigate to the confirmation screen
            Intent intent = new Intent(Create_challenge.this, Challenge_created.class);

            // Pass the data to the next screen
            intent.putExtra("CHALLENGE_TITLE", title);
            intent.putExtra("START_DATE", startDate);
            intent.putExtra("END_DATE", endDate);

            startActivity(intent);
        });
    }

    private void showDatePickerDialog(final Button dateButton) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDayOfMonth) -> {
                    // Month is 0-based, so add 1
                    String selectedDate = selectedDayOfMonth + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    dateButton.setText(selectedDate);
                },
                year, month, day);
        datePickerDialog.show();
    }
}