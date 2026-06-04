package com.simats.fitnesschallenge;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Challenge_duration extends AppCompatActivity {

    // --- ADDED: Variables to store the selected data ---
    private String selectedMode;
    private String selectedMetric;
    private int selectedDuration;
    private String selectedStartDate = ""; // YYYY-MM-DD format

    private AutoCompleteTextView etDuration;
    private TextInputEditText etStartDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_duration);

        // --- Get the data from the previous screens ---
        selectedMode = getIntent().getStringExtra("CHALLENGE_MODE");
        selectedMetric = getIntent().getStringExtra("CHALLENGE_METRIC");

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        // Setup Duration Dropdown
        etDuration = findViewById(R.id.et_duration);
        String[] durations = new String[]{"1 day", "3 days", "7 days", "14 days", "30 days"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, durations);
        etDuration.setAdapter(adapter);

        // Setup Start Date Picker
        etStartDate = findViewById(R.id.et_start_date);
        etStartDate.setOnClickListener(v -> showDatePickerDialog(etStartDate));

        // Setup Continue Button
        Button btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> {
            // Validate that a date has been selected
            if (selectedStartDate.isEmpty()) {
                etStartDate.setError("Please select a start date.");
                return;
            }

            // Get the duration from the text field
            String durationText = etDuration.getText().toString();
            selectedDuration = Integer.parseInt(durationText.split(" ")[0]); // "7 days" -> 7

            // Pass all data to the next screen
            Intent intent = new Intent(this, Challenge_details.class);
            intent.putExtra("CHALLENGE_MODE", selectedMode);
            intent.putExtra("CHALLENGE_METRIC", selectedMetric);
            intent.putExtra("CHALLENGE_DURATION", selectedDuration);
            intent.putExtra("CHALLENGE_START_DATE", selectedStartDate); // Send the correct format
            startActivity(intent);
        });
    }

    // --- UPDATED: This method now saves the date in YYYY-MM-DD format ---
    private void showDatePickerDialog(TextInputEditText dateField) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    // Set the calendar to the user's choice
                    calendar.set(year, month, dayOfMonth);

                    // Format for display (e.g., 22/10/2025)
                    SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    dateField.setText(displayFormat.format(calendar.getTime()));

                    // Format for the server (e.g., 2025-10-22)
                    SimpleDateFormat serverFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    selectedStartDate = serverFormat.format(calendar.getTime());
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
}