package com.simats.fitnesschallenge.adapter;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.simats.fitnesschallenge.Fragment.BreakdownFragment;
import com.simats.fitnesschallenge.Fragment.ChallengeLeaderboardFragment;
import com.simats.fitnesschallenge.model.Challenge;

public class ViewScreenPagerAdapter extends FragmentStateAdapter {

    private Challenge challenge; // ADDED

    // UPDATED: Constructor now accepts the challenge data
    public ViewScreenPagerAdapter(@NonNull FragmentActivity fa, Challenge challenge) {
        super(fa);
        this.challenge = challenge;
    }

    @NonNull @Override
    public Fragment createFragment(int position) {
        Fragment fragment;
        if (position == 1) {
            fragment = new BreakdownFragment();
        } else {
            fragment = new ChallengeLeaderboardFragment();
        }

        // ADDED: Pass the challenge data to the fragment using arguments
        Bundle args = new Bundle();
        args.putSerializable("CHALLENGE_DATA", challenge);
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public int getItemCount() { return 2; }
}