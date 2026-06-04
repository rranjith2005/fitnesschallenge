package com.simats.fitnesschallenge.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.adapter.MyActivitiesPagerAdapter;

public class ChallengesFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_my_activities, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Toolbar toolbar = view.findViewById(R.id.toolbar);
        if (getActivity() instanceof AppCompatActivity) {
            ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);
            if (((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
                ((AppCompatActivity) getActivity()).getSupportActionBar().setTitle("Challenges");
            }
        }

        ViewPager2 viewPager = view.findViewById(R.id.view_pager);
        TabLayout tabLayout = view.findViewById(R.id.tab_layout);

        MyActivitiesPagerAdapter pagerAdapter = new MyActivitiesPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText("Browse"); break;
                        case 1: tab.setText("Your Challenges"); break;
                        case 2: tab.setText("Invites"); break;
                    }
                }).attach();

        // --- ADDED: This logic reads the instruction from MainActivity ---
        // It checks if arguments were passed and gets the sub-tab index.
        if (getArguments() != null) {
            int subTabIndex = getArguments().getInt("TARGET_SUB_TAB_INDEX", 0);
            if (subTabIndex > 0) {
                // This line automatically switches the ViewPager to the "Your Challenges" tab
                viewPager.setCurrentItem(subTabIndex, false);
            }
        }
        // -----------------------------------------------------------------
    }
}