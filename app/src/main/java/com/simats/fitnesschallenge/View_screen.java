package com.simats.fitnesschallenge;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.simats.fitnesschallenge.adapter.ViewScreenPagerAdapter;
import com.simats.fitnesschallenge.model.Challenge; // UPDATED

public class View_screen extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_screen);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // --- UPDATED: It now correctly receives the 'Challenge' object ---
        Challenge challenge = (Challenge) getIntent().getSerializableExtra("CHALLENGE_DATA");

        CollapsingToolbarLayout collapsingToolbar = findViewById(R.id.collapsing_toolbar);
        ImageView headerImage = findViewById(R.id.iv_header_image);

        if (challenge != null) {
            collapsingToolbar.setTitle(challenge.getTitle());
            headerImage.setImageResource(R.drawable.challenge_image_placeholder);

            // --- UPDATED: Pass the challenge object to the PagerAdapter ---
            ViewScreenPagerAdapter pagerAdapter = new ViewScreenPagerAdapter(this, challenge);
            ViewPager2 viewPager = findViewById(R.id.view_pager);
            TabLayout tabLayout = findViewById(R.id.tab_layout);
            viewPager.setAdapter(pagerAdapter);

            new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                if (position == 0) {
                    tab.setText("Leaderboard");
                } else {
                    tab.setText("Breakdown");
                }
            }).attach();
        } else {
            Toast.makeText(this, "Error: Challenge data not found.", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}