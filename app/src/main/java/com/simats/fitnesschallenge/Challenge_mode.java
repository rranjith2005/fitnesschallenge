package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.adapter.ChallengeModeAdapter;
import com.simats.fitnesschallenge.model.ChallengeMode;
import java.util.ArrayList;
import java.util.List;

public class Challenge_mode extends AppCompatActivity implements ChallengeModeAdapter.OnModeSelectedListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_mode);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());

        RecyclerView rvChallengeModes = findViewById(R.id.rv_challenge_modes);
        rvChallengeModes.setLayoutManager(new LinearLayoutManager(this));

        List<ChallengeMode> modes = createMockChallengeModes();
        ChallengeModeAdapter adapter = new ChallengeModeAdapter(modes, this);
        rvChallengeModes.setAdapter(adapter);
    }

    @Override
    public void onModeSelected(ChallengeMode mode) {
        String modeTitle = mode.getTitle();
        Intent intent = null;

        // --- UPDATED: All paths are now handled correctly ---
        if (modeTitle.equals("LEADERBOARD") || modeTitle.equals("STREAK")) {
            intent = new Intent(this, Challenge_goal.class);
        } else if (modeTitle.equals("DAILY HABIT")) {
            intent = new Intent(this, Daily_habit_goal.class);
        } else if (modeTitle.equals("VIRTUAL RACE")) {
            intent = new Intent(this, Virtual_race_goal.class);
        }

        if (intent != null) {
            // Pass the selected mode to the next activity
            intent.putExtra("CHALLENGE_MODE", modeTitle);
            startActivity(intent);
        }
    }

    private List<ChallengeMode> createMockChallengeModes() {
        List<ChallengeMode> mockList = new ArrayList<>();
        mockList.add(new ChallengeMode(R.drawable.ic_analytics, "LEADERBOARD", "A competition to see who can get the most steps, distance, or active minutes."));
        mockList.add(new ChallengeMode(R.drawable.ic_check_circle_filled, "DAILY HABIT", "Complete the same action each day of the challenge. Track anything—get creative!"));
        mockList.add(new ChallengeMode(R.drawable.ic_flag, "VIRTUAL RACE", "Participate in a virtual race. Choose your total distance and race track theme."));
        mockList.add(new ChallengeMode(R.drawable.ic_fire, "STREAK", "See how many days in a row you can reach a specified activity goal."));
        return mockList;
    }
}

