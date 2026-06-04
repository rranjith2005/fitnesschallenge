package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

// UPDATED: Renamed class to follow conventions
public class Warriors extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warriors);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        ViewPager2 viewPager = findViewById(R.id.view_pager_warriors);
        TabLayout tabLayout = findViewById(R.id.tab_layout_warriors);

        // ADDED: Initialize the BottomNavigationView
        bottomNavigationView = findViewById(R.id.bottom_navigation);

       // viewPager.setAdapter(new WarriorsPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("My Warriors");
                    break;
                case 1:
                    tab.setText("Warrior Requests");
                    break;
                case 2:
                    tab.setText("Find Warriors");
                    break;
            }
        }).attach();

        // ADDED: Set up the navigation logic
        setupBottomNavigation();
    }

    // ADDED: New method to handle bottom navigation clicks
    private void setupBottomNavigation() {
        // Set the "Warriors" item as the currently selected one
        bottomNavigationView.setSelectedItemId(R.id.navigation_warriors);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), User_dashboard.class));
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
                return true;
            } else if (itemId == R.id.navigation_challenges) {
                startActivity(new Intent(getApplicationContext(), My_activities.class));
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
                return true;
            } else if (itemId == R.id.navigation_warriors) {
                return true; // You are already on this screen
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), User_profile.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
                return true;
            }
            return false;
        });
    }
}