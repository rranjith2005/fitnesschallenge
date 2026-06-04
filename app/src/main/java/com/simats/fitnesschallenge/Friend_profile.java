package com.simats.fitnesschallenge;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.simats.fitnesschallenge.adapter.AchievementAdapter;
import com.simats.fitnesschallenge.adapter.ChallengesAdapter;
import com.simats.fitnesschallenge.model.Friends;

public class Friend_profile extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // --- UPDATED: Get the entire Friends object from the Intent ---
        Friends friend = (Friends) getIntent().getSerializableExtra("FRIEND_DATA");

        // If the friend data is null, finish the activity to prevent a crash
        if (friend == null) {
            finish();
            return;
        }

        // --- Find Views ---
        CollapsingToolbarLayout collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        ImageView profileBackdrop = findViewById(R.id.iv_profile_backdrop);
        ImageView profilePicture = findViewById(R.id.iv_friend_profile_picture);
        TextView profileName = findViewById(R.id.tv_friend_profile_name);
        TextView profileUsername = findViewById(R.id.tv_friend_profile_username);

        // --- Populate Header using data from the Friend object ---
        collapsingToolbar.setTitle(friend.getName());
        profileBackdrop.setImageResource(friend.getProfileImageResId());
        profilePicture.setImageResource(friend.getProfileImageResId());
        profileName.setText(friend.getName());
        profileUsername.setText(friend.getUsername());

        // --- Setup Achievements RecyclerView using the friend's specific list ---
        RecyclerView rvAchievements = findViewById(R.id.rv_achievements);
        rvAchievements.setLayoutManager(new LinearLayoutManager(this));
        AchievementAdapter achievementAdapter = new AchievementAdapter(friend.getAchievements());
        rvAchievements.setAdapter(achievementAdapter);

        // --- Setup Current Challenges RecyclerView using the friend's specific list ---
        RecyclerView rvChallenges = findViewById(R.id.rv_current_challenges);
        rvChallenges.setLayoutManager(new LinearLayoutManager(this));
        ChallengesAdapter challengesAdapter = new ChallengesAdapter(friend.getChallenges());
        rvChallenges.setAdapter(challengesAdapter);
    }

    // REMOVED: The createMockAchievements() and createMockChallenges() methods are no longer needed here.
}