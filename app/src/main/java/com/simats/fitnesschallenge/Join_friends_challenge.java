package com.simats.fitnesschallenge;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.adapter.ChallengeAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.Challenge; // ADDED
import com.simats.fitnesschallenge.model.GenericResponse; // ADDED
import com.simats.fitnesschallenge.model.UserChallengesResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// UPDATED: The activity now implements our new listener interface
public class Join_friends_challenge extends AppCompatActivity implements ChallengeAdapter.OnJoinClickListener {

    private RecyclerView recyclerView;
    private ChallengeAdapter adapter;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_friends_challenge);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        recyclerView = findViewById(R.id.recycler_view_challenges);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // UPDATED: Pass 'this' as the listener to the adapter's constructor
        adapter = new ChallengeAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFriendsChallenges();
    }

    private void loadFriendsChallenges() {
        if (currentUserId == -1) {
            Toast.makeText(this, "You are not logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        Call<UserChallengesResponse> call = RetrofitClient.getService().getFriendsChallenges(currentUserId);
        call.enqueue(new Callback<UserChallengesResponse>() {
            @Override
            public void onResponse(Call<UserChallengesResponse> call, Response<UserChallengesResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    adapter.updateChallenges(response.body().getChallenges());
                } else {
                    Toast.makeText(Join_friends_challenge.this, "Failed to load friends' challenges.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserChallengesResponse> call, Throwable t) {
                Toast.makeText(Join_friends_challenge.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ADDED: This method is required by the listener. It is called when a "Join" button is clicked.
    @Override
    public void onJoinButtonClick(Challenge challenge) {
        if (currentUserId == -1) {
            Toast.makeText(this, "You must be logged in to join a challenge.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Make the API call to join the challenge
        Call<GenericResponse> call = RetrofitClient.getService().joinChallenge(currentUserId, challenge.getId());
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(Join_friends_challenge.this, response.body().getMessage(), Toast.LENGTH_LONG).show();

                    // If the join was successful, refresh the list to remove the joined challenge
                    if ("success".equals(response.body().getStatus())) {
                        loadFriendsChallenges();
                    }
                } else {
                    Toast.makeText(Join_friends_challenge.this, "Failed to join challenge.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(Join_friends_challenge.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}