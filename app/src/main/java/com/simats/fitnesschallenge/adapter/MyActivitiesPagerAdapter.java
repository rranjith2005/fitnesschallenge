package com.simats.fitnesschallenge.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
// REMOVED: No longer need FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.simats.fitnesschallenge.Fragment.InvitesFragment;
import com.simats.fitnesschallenge.Fragment.AvailableItemsFragment;
import com.simats.fitnesschallenge.Fragment.YourChallengesFragment;

public class MyActivitiesPagerAdapter extends FragmentStateAdapter {

    // --- THIS IS THE UPDATED CONSTRUCTOR ---
    // The "lock" has been changed. It now correctly accepts a Fragment.
    public MyActivitiesPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }
    // ------------------------------------------

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return new YourChallengesFragment();
            case 2:
                return new InvitesFragment();
            default: // Case 0
                return new AvailableItemsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}