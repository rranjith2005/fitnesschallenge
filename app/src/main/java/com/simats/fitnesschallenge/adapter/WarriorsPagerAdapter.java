package com.simats.fitnesschallenge.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.simats.fitnesschallenge.Fragment.FindWarriorsFragment;
import com.simats.fitnesschallenge.Fragment.MyWarriorsFragment;
import com.simats.fitnesschallenge.Fragment.WarriorRequestsFragment;

public class WarriorsPagerAdapter extends FragmentStateAdapter {

    // The constructor now correctly accepts a Fragment
    public WarriorsPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1: return new WarriorRequestsFragment();
            case 2: return new FindWarriorsFragment();
            default: return new MyWarriorsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}