package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.fitnesschallenge.adapter.FriendsListAdapter;
import com.simats.fitnesschallenge.model.Achievement;
import com.simats.fitnesschallenge.model.Challenges;
import com.simats.fitnesschallenge.model.Friends;

import java.util.ArrayList;
import java.util.List;

public class Friends_list extends AppCompatActivity implements FriendsListAdapter.OnFriendClickListener {

    private RecyclerView rvFriendsList;
    private FriendsListAdapter friendsListAdapter;
    private List<Friends> friendList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friends_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvFriendsList = findViewById(R.id.rv_friends_list);
        rvFriendsList.setLayoutManager(new LinearLayoutManager(this));

        loadFriendsData();
    }

    private void loadFriendsData() {
        friendList = createMockFriendsList();
        friendsListAdapter = new FriendsListAdapter(this, friendList, this);
        rvFriendsList.setAdapter(friendsListAdapter);
    }

    /**
     * UPDATED: Now creates unique achievements and challenges for each friend.
     */
    private List<Friends> createMockFriendsList() {
        List<Friends> mockList = new ArrayList<>();

        // --- Friend 1: Sai Suryha ---
        List<Achievement> suryhaAchievements = new ArrayList<>();
        suryhaAchievements.add(new Achievement("Early Bird", "Completed 10 workouts before 7 AM"));
        suryhaAchievements.add(new Achievement("Streak Master", "Maintained a 15-day workout streak"));
        List<Challenges> suryhaChallenges = new ArrayList<>();
        suryhaChallenges.add(new Challenges("30-Day Strength Challenge", 75));
        mockList.add(new Friends("sai suryha", "@suryhafit", R.drawable.sai_suryha, suryhaAchievements, suryhaChallenges));

        // --- Friend 2: Srimathi ---
        List<Achievement> srimathiAchievements = new ArrayList<>();
        srimathiAchievements.add(new Achievement("Cardio King", "Ran 100km in a month"));
        List<Challenges> srimathiChallenges = new ArrayList<>();
        srimathiChallenges.add(new Challenges("Weekend Cardio Blast", 40));
        srimathiChallenges.add(new Challenges("Weekly Step Goal", 90));
        mockList.add(new Friends("srimathi", "@srimathifit", R.drawable.srimathi, srimathiAchievements, srimathiChallenges));

        // --- Friend 3: Santhosh ---
        List<Achievement> santhoshAchievements = new ArrayList<>();
        santhoshAchievements.add(new Achievement("Mountain Climber", "Hiked 3 major trails"));
        List<Challenges> santhoshChallenges = new ArrayList<>();
        mockList.add(new Friends("santhosh", "@santhosh_lift", R.drawable.santhosh, santhoshAchievements, santhoshChallenges));

        // Add more friends here...

        return mockList;
    }

    /**
     * UPDATED: Now passes the entire friend object.
     */
    @Override
    public void onViewProfileClick(Friends friend) {
        Intent intent = new Intent(this, Friend_profile.class);
        // Pass the entire Friend object, which contains all their data
        intent.putExtra("FRIEND_DATA", friend);
        startActivity(intent);
    }

    @Override
    public void onRemoveFriendClick(Friends friend, int position) {
        Toast.makeText(this, "Removed " + friend.getName(), Toast.LENGTH_SHORT).show();
        friendList.remove(position);
        friendsListAdapter.notifyItemRemoved(position);
    }
}