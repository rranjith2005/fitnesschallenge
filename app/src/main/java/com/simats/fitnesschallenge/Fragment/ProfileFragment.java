package com.simats.fitnesschallenge.Fragment;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;

import com.simats.fitnesschallenge.adapter.GoalsAdapter;
import com.simats.fitnesschallenge.model.UserGoal;
import com.simats.fitnesschallenge.model.UserGoalsResponse;

import com.simats.fitnesschallenge.About;
import com.simats.fitnesschallenge.Change_password;
import com.simats.fitnesschallenge.Delete_account;
import com.simats.fitnesschallenge.EditGoalsActivity;
import com.simats.fitnesschallenge.Edit_profile;
import com.simats.fitnesschallenge.Logout_confirmation;
import com.simats.fitnesschallenge.R;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.UserProfile;
import com.simats.fitnesschallenge.model.UserProfileResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    // --- UI Views ---
    private TextView tvDisplayName, tvDisplayBio, tvUsername, tvEmail, tvPhone, tvHeight, tvWeight, tvAge, tvFitnessLevel, tvWeeklyGoal;
    private MaterialButton btnEditProfile, btnLogout;
    private ImageButton btnEditGoals;
    private RecyclerView rvGoals;
    private ShapeableImageView ivProfilePicture;
    // Removed notification settings button
    private TextView menuChangePassword, menuPrivacySettings, menuDeleteAccount;

    // --- Server & State Data ---
    private int currentUserId;
    private UserProfile currentUserProfile;

    private ArrayList<UserGoal> goalsList;
    private GoalsAdapter goalsAdapter;

    // --- Activity Result Launchers ---
    private final ActivityResultLauncher<Intent> editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Toast.makeText(getContext(), "Profile Refreshed!", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> editGoalsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Toast.makeText(getContext(), "Goals Refreshed!", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_user_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(requireContext());
        currentUserId = prefsHelper.getUserId();

        initializeViews(view);
        setupGoalsRecyclerView();
        setupClickListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileFromServer();
        loadGoalsFromServer();
    }

    private void initializeViews(View view) {
        //ivProfilePicture = view.findViewById(R.id.iv_profile_picture);
        tvDisplayName = view.findViewById(R.id.tv_user_name);
        tvDisplayBio = view.findViewById(R.id.tv_user_bio);
        tvUsername = view.findViewById(R.id.tv_profile_username);
        tvEmail = view.findViewById(R.id.tv_profile_email);
        tvPhone = view.findViewById(R.id.tv_profile_phone);
        tvHeight = view.findViewById(R.id.tv_profile_height);
        tvWeight = view.findViewById(R.id.tv_profile_weight);
        tvAge = view.findViewById(R.id.tv_profile_age);
        tvFitnessLevel = view.findViewById(R.id.tv_profile_fitness_level);
        tvWeeklyGoal = view.findViewById(R.id.tv_profile_weekly_goal);
        rvGoals = view.findViewById(R.id.rv_goals);
        btnEditGoals = view.findViewById(R.id.btn_edit_goals);

        menuChangePassword = view.findViewById(R.id.menu_change_password);
        // menuNotificationSettings removed
        menuPrivacySettings = view.findViewById(R.id.menu_privacy_settings);
        menuDeleteAccount = view.findViewById(R.id.menu_delete_account);
        btnLogout = view.findViewById(R.id.btn_logout);
        btnEditProfile = view.findViewById(R.id.btn_edit_profile);
    }

    private void setupGoalsRecyclerView() {
        goalsList = new ArrayList<>();
        goalsAdapter = new GoalsAdapter(goalsList);
        rvGoals.setLayoutManager(new LinearLayoutManager(getContext()));
        rvGoals.setAdapter(goalsAdapter);
    }

    private void setupClickListeners() {
        btnEditProfile.setOnClickListener(v -> {
            if (currentUserProfile == null) {
                Toast.makeText(getContext(), "Profile data is still loading...", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(getActivity(), Edit_profile.class);
            intent.putExtra("USER_PROFILE_DATA", currentUserProfile);
            editProfileLauncher.launch(intent);
        });

        btnEditGoals.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditGoalsActivity.class);
            intent.putExtra("GOALS_LIST", goalsList);
            editGoalsLauncher.launch(intent);
        });

        menuChangePassword.setOnClickListener(v -> startActivity(new Intent(getActivity(), Change_password.class)));
        menuDeleteAccount.setOnClickListener(v -> startActivity(new Intent(getActivity(), Delete_account.class)));
        menuPrivacySettings.setOnClickListener(v -> startActivity(new Intent(getActivity(), About.class)));
        btnLogout.setOnClickListener(v -> startActivity(new Intent(getActivity(), Logout_confirmation.class)));
    }

    private void loadProfileFromServer() {
        if (currentUserId == -1) { return; }
        Call<UserProfileResponse> call = RetrofitClient.getService().getUserProfile(currentUserId);
        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    currentUserProfile = response.body().getUser();
                    populateUI(currentUserProfile);
                }
            }
            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                Log.e("ProfileFragment", "Error loading profile: " + t.getMessage());
            }
        });
    }

    private void loadGoalsFromServer() {
        if (currentUserId == -1) return;

        Call<UserGoalsResponse> call = RetrofitClient.getService().getUserGoals(currentUserId);
        call.enqueue(new Callback<UserGoalsResponse>() {
            @Override
            public void onResponse(Call<UserGoalsResponse> call, Response<UserGoalsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if ("success".equals(response.body().getStatus())) {
                        goalsList.clear();
                        if (response.body().getGoals() != null) {
                            goalsList.addAll(response.body().getGoals());
                        }
                        goalsAdapter.updateGoals(goalsList);
                    }
                }
            }
            @Override
            public void onFailure(Call<UserGoalsResponse> call, Throwable t) {
                Log.e("ProfileFragment", "Goal Load Error: " + t.getMessage());
            }
        });
    }

    private void populateUI(UserProfile user) {
        if (user != null) {
            tvDisplayName.setText(user.getFullName());
            tvDisplayBio.setText(user.getBio());
            tvUsername.setText(user.getUsername());
            tvEmail.setText(user.getEmail());
            tvPhone.setText(user.getPhone());
            tvHeight.setText(user.getHeight());
            tvWeight.setText(user.getWeight());
            tvAge.setText(user.getAge() > 0 ? String.valueOf(user.getAge()) : "");
            tvFitnessLevel.setText(user.getFitnessLevel());
            tvWeeklyGoal.setText(user.getWeeklyGoal());
        }
    }
}