package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable; // ADD THIS IMPORT
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.simats.fitnesschallenge.Fragment.ChallengesFragment;
import com.simats.fitnesschallenge.Fragment.HomeFragment;
import com.simats.fitnesschallenge.Fragment.ProfileFragment;
import com.simats.fitnesschallenge.Fragment.WarriorsFragment;

public class MainHubActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_hub); // Use your main container layout

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            // Handle the first-time launch
            handleIntent(getIntent());
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            return loadFragmentForTab(itemId, null);
        });
    }

    // --- THIS IS THE CRUCIAL NEW METHOD ---
    // This method is called when the Activity is already running
    // and receives a new Intent (e.g., from your "Done" button).
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // We must handle the new instructions here
        handleIntent(intent);
    }
    // -------------------------------------

    /**
     * ADDED: This is our new, central method for reading instructions
     * from any Intent, whether it's a new launch or an existing one.
     */
    private void handleIntent(Intent intent) {
        int targetTab = intent.getIntExtra("TARGET_TAB_ID", R.id.navigation_home);
        int subTabIndex = intent.getIntExtra("TARGET_SUB_TAB_INDEX", 0);

        Bundle args = new Bundle();
        args.putInt("TARGET_SUB_TAB_INDEX", subTabIndex);

        // Load the correct fragment and highlight the correct tab
        loadFragmentForTab(targetTab, args);
        bottomNavigationView.setSelectedItemId(targetTab);
    }

    private boolean loadFragmentForTab(int itemId, @Nullable Bundle args) {
        Fragment selectedFragment = null;

        if (itemId == R.id.navigation_home) {
            selectedFragment = new HomeFragment();
        } else if (itemId == R.id.navigation_challenges) {
            selectedFragment = new ChallengesFragment();
        } else if (itemId == R.id.navigation_warriors) {
            selectedFragment = new WarriorsFragment();
        } else if (itemId == R.id.navigation_profile) {
            selectedFragment = new ProfileFragment();
        }

        if (selectedFragment != null) {
            if (args != null) {
                selectedFragment.setArguments(args); // Pass the sub-tab index
            }
            loadFragment(selectedFragment);
            return true;
        }
        return false;
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        fragmentTransaction.replace(R.id.fragment_container, fragment);
        fragmentTransaction.commit();
    }
}