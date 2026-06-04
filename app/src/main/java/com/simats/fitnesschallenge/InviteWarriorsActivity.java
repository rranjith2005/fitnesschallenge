package com.simats.fitnesschallenge;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.adapter.InviteWarriorAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.model.MyWarriorsResponse;
import com.simats.fitnesschallenge.model.Warrior;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InviteWarriorsActivity extends AppCompatActivity implements InviteWarriorAdapter.OnInviteClickListener {

    private RecyclerView recyclerView;
    private InviteWarriorAdapter adapter;
    private int currentUserId;
    private int challengeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invite_warriors);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();
        challengeId = getIntent().getIntExtra("CHALLENGE_ID", -1);

        if (challengeId == -1) {
            Toast.makeText(this, "Error: Challenge ID is missing.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        recyclerView = findViewById(R.id.rv_invite_warriors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // This is now correct, as it initializes the updated adapter.
        adapter = new InviteWarriorAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyWarriors();
    }

    private void loadMyWarriors() {
        if (currentUserId == -1) { return; }
        Call<MyWarriorsResponse> call = RetrofitClient.getService().getMyWarriors(currentUserId);
        call.enqueue(new Callback<MyWarriorsResponse>() {
            @Override
            public void onResponse(Call<MyWarriorsResponse> call, Response<MyWarriorsResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    adapter.updateWarriors(response.body().getWarriors());
                } else {
                    Toast.makeText(InviteWarriorsActivity.this, "Failed to load your warriors.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<MyWarriorsResponse> call, Throwable t) {
                Toast.makeText(InviteWarriorsActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // This method now correctly implements the interface from the updated adapter.
    @Override
    public void onInviteClick(Warrior warrior, Button inviteButton) {
        if (currentUserId == -1) { return; }

        // This call is now correct because our Warrior model has the getId() method.
        Call<GenericResponse> call = RetrofitClient.getService().sendChallengeInvite(challengeId, currentUserId, warrior.getId());
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(InviteWarriorsActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    if ("success".equals(response.body().getStatus())) {
                        inviteButton.setEnabled(false);
                        inviteButton.setText("Invited");
                    }
                } else {
                    Toast.makeText(InviteWarriorsActivity.this, "Failed to send invite.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(InviteWarriorsActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }

        });
    }
}