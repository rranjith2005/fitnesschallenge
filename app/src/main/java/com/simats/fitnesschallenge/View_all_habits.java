package com.simats.fitnesschallenge;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.adapter.FullHabitListAdapter;
import com.simats.fitnesschallenge.model.Habit;
import java.util.ArrayList;
import java.util.List;

public class View_all_habits extends AppCompatActivity implements FullHabitListAdapter.OnFullHabitClickListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_habits);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rvFullHabitList = findViewById(R.id.rv_full_habit_list);
        rvFullHabitList.setLayoutManager(new LinearLayoutManager(this));

        // In a real app, this list would come from a database or server
        FullHabitListAdapter adapter = new FullHabitListAdapter(createFullHabitList(), this);
        rvFullHabitList.setAdapter(adapter);
    }

    @Override
    public void onFullHabitClick(Habit habit) {
        // When a habit is clicked, send its title back to the previous activity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("SELECTED_HABIT_TITLE", habit.getTitle());
        setResult(Activity.RESULT_OK, resultIntent);
        finish(); // Close this screen
    }

    private List<Habit> createFullHabitList() {
        List<Habit> fullList = new ArrayList<>();
        fullList.add(new Habit(R.drawable.habit_water, "Drink 8 glasses of water"));
        fullList.add(new Habit(R.drawable.habit_read, "Read for 15 minutes"));
        fullList.add(new Habit(R.drawable.habit_call, "Call or connect with a loved one"));
        fullList.add(new Habit(R.drawable.habit_sleep, "Get 8 hours of sleep"));
        fullList.add(new Habit(R.drawable.habit_meditate, "Meditate for 5 minutes"));
        fullList.add(new Habit(R.drawable.habit_vegan, "Eat a vegetarian or vegan meal"));
        return fullList;
    }
}