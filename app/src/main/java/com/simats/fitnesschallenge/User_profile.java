package com.simats.fitnesschallenge;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.UserGoal; // IMPORTED YOUR MODEL
import com.simats.fitnesschallenge.model.UserGoalsResponse; // IMPORTED YOUR RESPONSE
import com.simats.fitnesschallenge.model.UserProfile;
import com.simats.fitnesschallenge.model.UserProfileResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class User_profile extends AppCompatActivity {

    // --- UI Views ---
    private TextView tvDisplayName, tvDisplayBio, tvUsername, tvEmail, tvPhone, tvHeight, tvWeight, tvAge, tvFitnessLevel, tvWeeklyGoal;
    private TextView menuChangePassword, menuNotificationSettings, menuPrivacySettings, menuDeleteAccount;
    private MaterialButton btnEditProfile, btnLogout;
    private ImageButton btnEditGoals;
    private RecyclerView rvGoals;
    private BottomNavigationView bottomNavigationView;

    private int currentUserId;
    private UserProfile currentUserProfile;

    // --- UPDATED: Using UserGoal instead of inner class ---
    private List<UserGoal> goals;
    private GoalsAdapter adapter;

    // --- Launchers ---
    private final ActivityResultLauncher<Intent> editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadProfileFromServer();
                }
            });

    private final ActivityResultLauncher<Intent> editGoalsLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // When we come back from editing, reload from server to see changes
                loadGoalsFromServer();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_profile);

        // Handle Back Button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(User_profile.this, User_dashboard.class));
                finish();
            }
        });

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        initViews();
        setupToolbarAndInsets();
        setupGoalsRecyclerView();
        setupClickListeners();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileFromServer();

        // --- THIS IS THE MISSING PIECE ---
        loadGoalsFromServer();
        // --------------------------------
    }

    private void initViews() {
        tvDisplayName = findViewById(R.id.tv_user_name);
        tvDisplayBio = findViewById(R.id.tv_user_bio);
        tvUsername = findViewById(R.id.tv_profile_username);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvPhone = findViewById(R.id.tv_profile_phone);
        tvHeight = findViewById(R.id.tv_profile_height);
        tvWeight = findViewById(R.id.tv_profile_weight);
        tvAge = findViewById(R.id.tv_profile_age);
        tvFitnessLevel = findViewById(R.id.tv_profile_fitness_level);
        tvWeeklyGoal = findViewById(R.id.tv_profile_weekly_goal);

        rvGoals = findViewById(R.id.rv_goals);
        btnEditGoals = findViewById(R.id.btn_edit_goals);

        menuChangePassword = findViewById(R.id.menu_change_password);
       // menuNotificationSettings = findViewById(R.id.menu_notification_settings);
        menuPrivacySettings = findViewById(R.id.menu_privacy_settings);
        menuDeleteAccount = findViewById(R.id.menu_delete_account);

        btnLogout = findViewById(R.id.btn_logout);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setupGoalsRecyclerView() {
        goals = new ArrayList<>();
        // Note: No dummy data added here. We wait for the server.

        adapter = new GoalsAdapter(goals);
        rvGoals.setLayoutManager(new LinearLayoutManager(this));
        rvGoals.setAdapter(adapter);
    }

    // --- NEW METHOD TO FETCH GOALS ---
    private void loadGoalsFromServer() {
        if (currentUserId == -1) return;

        Call<UserGoalsResponse> call = RetrofitClient.getService().getUserGoals(currentUserId);
        call.enqueue(new Callback<UserGoalsResponse>() {
            @Override
            public void onResponse(Call<UserGoalsResponse> call, Response<UserGoalsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if ("success".equals(response.body().getStatus())) {
                        List<UserGoal> serverGoals = response.body().getGoals();

                        goals.clear();
                        if (serverGoals != null) {
                            goals.addAll(serverGoals);
                        }
                        adapter.notifyDataSetChanged(); // Shows the real goals!
                    }
                }
            }

            @Override
            public void onFailure(Call<UserGoalsResponse> call, Throwable t) {
                // Optional error handling
            }
        });
    }

    private void loadProfileFromServer() {
        if (currentUserId == -1) return;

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
                Toast.makeText(User_profile.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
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

    private void setupClickListeners() {
        btnEditProfile.setOnClickListener(v -> {
            if (currentUserProfile == null) return;
            Intent intent = new Intent(User_profile.this, Edit_profile.class);
            intent.putExtra("USER_PROFILE_DATA", currentUserProfile);
            editProfileLauncher.launch(intent);
        });

        btnEditGoals.setOnClickListener(v -> {
            Intent intent = new Intent(User_profile.this, EditGoalsActivity.class);
            // We rely on the server now, so we don't need to pass the list manually
            editGoalsLauncher.launch(intent);
        });

        menuChangePassword.setOnClickListener(v -> startActivity(new Intent(User_profile.this, Change_password.class)));
        menuDeleteAccount.setOnClickListener(v -> startActivity(new Intent(User_profile.this, Delete_account.class)));
        menuPrivacySettings.setOnClickListener(v -> startActivity(new Intent(User_profile.this, About.class)));
        btnLogout.setOnClickListener(v -> startActivity(new Intent(User_profile.this, Logout_confirmation.class)));

        if (menuNotificationSettings != null) {
            menuNotificationSettings.setOnClickListener(v -> showNotificationSettingsDialog());
        }
    }

    private void showNotificationSettingsDialog() {
        final CharSequence[] options = {"Open App Info", "Cancel"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Manage Notifications");
        builder.setItems(options, (dialog, item) -> {
            if (options[item].equals("Open App Info")) {
                try {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                }
            }
            dialog.dismiss();
        });
        builder.show();
    }

    private void setupToolbarAndInsets() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.navigation_profile);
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
                startActivity(new Intent(getApplicationContext(), Warriors.class));
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                finish();
                return true;
            } else if (itemId == R.id.navigation_profile) {
                return true;
            }
            return false;
        });
    }

    // --- UPDATED ADAPTER: Works with UserGoal Model ---
    public static class GoalsAdapter extends RecyclerView.Adapter<GoalsAdapter.GoalViewHolder> {
        private final List<UserGoal> goalList;

        public GoalsAdapter(List<UserGoal> goalList) {
            this.goalList = goalList;
        }

        @NonNull
        @Override
        public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal, parent, false);
            return new GoalViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
            UserGoal currentGoal = goalList.get(position);
            holder.goalTitle.setText(currentGoal.getTitle());
            holder.goalProgressText.setText(currentGoal.getProgress() + "%");
            holder.goalProgressBar.setProgress(currentGoal.getProgress());
        }

        @Override
        public int getItemCount() {
            return goalList.size();
        }

        public static class GoalViewHolder extends RecyclerView.ViewHolder {
            TextView goalTitle, goalProgressText;
            LinearProgressIndicator goalProgressBar;

            public GoalViewHolder(@NonNull View itemView) {
                super(itemView);
                goalTitle = itemView.findViewById(R.id.tv_goal_title);
                goalProgressText = itemView.findViewById(R.id.tv_goal_progress_text);
                goalProgressBar = itemView.findViewById(R.id.progress_goal);
            }
        }
    }
}