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
public class My_activities extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_activities);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ViewPager2 viewPager = findViewById(R.id.view_pager);
        TabLayout tabLayout = findViewById(R.id.tab_layout);

       // MyActivitiesPagerAdapter pagerAdapter = new MyActivitiesPagerAdapter(this);
        //viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Browse");
                            break;
                        case 1:
                            tab.setText("Your Challenges");
                            break;
                        case 2:
                            tab.setText("Invites");
                            break;
                    }
                }).attach();

        // ADDED: Logic to check for an incoming intent and select the correct tab
        int selectedTab = getIntent().getIntExtra("SELECT_TAB", 0);
        if (selectedTab > 0) {
            viewPager.setCurrentItem(selectedTab, false); // Switch to the specified tab
        }

        // Initialize and set up the bottom navigation
       // bottomNavigationView = findViewById(R.id.bottom_navigation);
        setupBottomNavigation();
    }

    // Method to handle bottom navigation logic
    private void setupBottomNavigation() {
        // Set the "Challenges" item as the currently selected one
        bottomNavigationView.setSelectedItemId(R.id.navigation_challenges);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(getApplicationContext(), User_dashboard.class));
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
                return true;
            } else if (itemId == R.id.navigation_challenges) {
                return true; // Already on this screen
            } else if (itemId == R.id.navigation_warriors) { // ADDED THIS BLOCK
                startActivity(new Intent(getApplicationContext(), Warriors.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
                return true;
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