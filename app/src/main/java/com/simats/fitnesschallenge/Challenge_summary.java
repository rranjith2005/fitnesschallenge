package com.simats.fitnesschallenge;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class Challenge_summary extends AppCompatActivity {

    private int challengeId;
    private String challengeName, challengeDescription, imageUriString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_challenge_summary);

        Toolbar toolbar = findViewById(R.id.toolbar);
        Button btnDone = findViewById(R.id.btn_done);
        Button btnEdit = findViewById(R.id.btn_edit);
        Button btnInviteFriends = findViewById(R.id.btn_invite_friends);

        // This line will now receive the REAL ID (e.g., 22) instead of 0 or -1
        challengeId = getIntent().getIntExtra("CHALLENGE_ID", -1);
        challengeName = getIntent().getStringExtra("CHALLENGE_NAME");
        challengeDescription = getIntent().getStringExtra("CHALLENGE_DESCRIPTION");
        imageUriString = getIntent().getStringExtra("CHALLENGE_IMAGE_URI");

        // Populate the UI
        ImageView ivChallengeImage = findViewById(R.id.iv_challenge_summary_image);
        TextView tvChallengeName = findViewById(R.id.tv_challenge_summary_name);
        TextView tvChallengeDescription = findViewById(R.id.tv_challenge_summary_description);
        tvChallengeName.setText(challengeName);
        tvChallengeDescription.setText(challengeDescription);
        if (imageUriString != null) {
            ivChallengeImage.setImageURI(Uri.parse(imageUriString));
        }

        // UPDATED: "Done" button now correctly navigates back to MainActivity
        btnDone.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainHubActivity.class); // Or MainHubActivity
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            // You can optionally tell MainActivity to select the "Challenges" tab
            // intent.putExtra("SELECT_TAB", R.id.navigation_challenges);
            startActivity(intent);
            finish();
        });

        btnEdit.setOnClickListener(v -> onBackPressed()); // Go back to Challenge_details

        btnInviteFriends.setOnClickListener(v -> {
            // Safety check
            if (challengeId == -1) {
                Toast.makeText(this, "Error: Invalid Challenge ID. Cannot invite friends.", Toast.LENGTH_SHORT).show();
                return;
            }
            // This intent will now have the REAL ID, and your invite feature will work.
            Intent intent = new Intent(this, InviteWarriorsActivity.class);
            intent.putExtra("CHALLENGE_ID", challengeId);
            startActivity(intent);
        });
    }
}