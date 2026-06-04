package com.simats.fitnesschallenge;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.simats.fitnesschallenge.adapter.HabitAdapter;
import com.simats.fitnesschallenge.model.Habit;
import java.util.ArrayList;
import java.util.List;

public class Daily_habit_goal extends AppCompatActivity implements HabitAdapter.OnHabitClickListener {

    private TextInputEditText etHabitDescription;

    // --- UPDATED: Variable to store data from the previous screen ---
    private String selectedMode;

    private final ActivityResultLauncher<Intent> viewAllHabitsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String selectedHabitTitle = result.getData().getStringExtra("SELECTED_HABIT_TITLE");
                    if (selectedHabitTitle != null) {
                        etHabitDescription.setText(selectedHabitTitle);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_habit_goal);

        // --- UPDATED: Receive the mode from Challenge_mode activity ---
        selectedMode = getIntent().getStringExtra("CHALLENGE_MODE");

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        etHabitDescription = findViewById(R.id.et_habit_description);
        RecyclerView rvSuggestedHabits = findViewById(R.id.rv_suggested_habits);

        TextView btnViewAll = findViewById(R.id.btn_view_all_habits);
        btnViewAll.setOnClickListener(v -> {
            Intent intent = new Intent(this, View_all_habits.class);
            viewAllHabitsLauncher.launch(intent);
        });

        setupSuggestedHabits(rvSuggestedHabits);

        Button btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> {
            String habitDescription = etHabitDescription.getText().toString().trim();
            if (habitDescription.isEmpty()) {
                etHabitDescription.setError("Please enter a habit description.");
                return;
            }

            Intent intent = new Intent(this, Challenge_duration.class);

            // --- UPDATED: Pass the mode and the habit description as the "metric" ---
            intent.putExtra("CHALLENGE_MODE", selectedMode);
            intent.putExtra("CHALLENGE_METRIC", habitDescription);
            startActivity(intent);
        });
    }

    private void setupSuggestedHabits(RecyclerView rv) {
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        List<Habit> suggestedHabits = new ArrayList<>();
        suggestedHabits.add(new Habit(R.drawable.habit_water, "Drink 8 glasses of water"));
        suggestedHabits.add(new Habit(R.drawable.habit_read, "Read for 15 minutes"));
        suggestedHabits.add(new Habit(R.drawable.habit_call, "Call or connect with a loved one"));

        HabitAdapter habitAdapter = new HabitAdapter(suggestedHabits, this);
        rv.setAdapter(habitAdapter);
    }

    @Override
    public void onHabitClick(Habit habit) {
        etHabitDescription.setText(habit.getTitle());
    }
}
