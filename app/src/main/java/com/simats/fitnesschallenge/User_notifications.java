package com.simats.fitnesschallenge;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.simats.fitnesschallenge.adapter.NotificationAdapter;
import com.simats.fitnesschallenge.manager.NotificationFilterManager;
import com.simats.fitnesschallenge.manager.UserChallengeManager; // ADDED
import com.simats.fitnesschallenge.model.Notification;
import com.simats.fitnesschallenge.model.UserChallenge; // ADDED

import java.util.ArrayList;
import java.util.List;

public class User_notifications extends AppCompatActivity implements NotificationAdapter.OnNotificationClickListener {

    private RecyclerView recyclerNotifications;
    private NotificationAdapter notificationAdapter;
    private List<Notification> allNotifications;
    private NotificationFilterManager filterManager;
    private TabLayout tabLayout;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout emptyState;
    private LinearLayout unreadIndicator;
    private TextView tvUnreadCount;
    private ImageView btnBack, btnNotificationSettings, btnMarkAllRead;
    private CoordinatorLayout rootLayout;
    private ExtendedFloatingActionButton fabQuickAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_notifications_enhanced);

        initializeViews();
        setupRecyclerView();
        setupTabLayout();
        setupClickListeners();
        loadInitialNotifications();
    }

    private void initializeViews() {
        rootLayout = findViewById(R.id.main);
        recyclerNotifications = findViewById(R.id.recycler_notifications);
        tabLayout = findViewById(R.id.tab_layout);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh);
        emptyState = findViewById(R.id.empty_state);
        unreadIndicator = findViewById(R.id.unread_indicator);
        tvUnreadCount = findViewById(R.id.tv_unread_count);
        btnBack = findViewById(R.id.btn_back);
        btnNotificationSettings = findViewById(R.id.btn_notification_settings);
        btnMarkAllRead = findViewById(R.id.btn_mark_all_read);
        fabQuickAction = findViewById(R.id.fab_quick_action);
    }

    private void setupRecyclerView() {
        recyclerNotifications.setLayoutManager(new LinearLayoutManager(this));
        notificationAdapter = new NotificationAdapter(new ArrayList<>(), this);
        recyclerNotifications.setAdapter(notificationAdapter);
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (filterManager == null) return;
                NotificationFilterManager.FilterType selectedFilter;
                switch (tab.getPosition()) {
                    case 1: selectedFilter = NotificationFilterManager.FilterType.CHALLENGES; break;
                    case 2: selectedFilter = NotificationFilterManager.FilterType.FRIENDS; break;
                    case 3: selectedFilter = NotificationFilterManager.FilterType.ACHIEVEMENTS; break;
                    case 4: selectedFilter = NotificationFilterManager.FilterType.REMINDERS; break;
                    default: selectedFilter = NotificationFilterManager.FilterType.ALL; break;
                }
                updateDisplayedNotifications(filterManager.applyFilter(selectedFilter));
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> onBackPressed());
        btnNotificationSettings.setOnClickListener(v -> Toast.makeText(this, "Settings clicked", Toast.LENGTH_SHORT).show());
        btnMarkAllRead.setOnClickListener(v -> Toast.makeText(this, "Mark all as read clicked", Toast.LENGTH_SHORT).show());
        swipeRefreshLayout.setOnRefreshListener(this::refreshNotifications);
        fabQuickAction.setOnClickListener(view -> {
            Intent intent = new Intent(User_notifications.this, Challenge_mode.class);
            startActivity(intent);
        });
    }

    private void loadInitialNotifications() {
        swipeRefreshLayout.setRefreshing(true);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            allNotifications = createMockNotifications();
            filterManager = new NotificationFilterManager(allNotifications);
            int selectedTabPosition = tabLayout.getSelectedTabPosition();
            TabLayout.Tab selectedTab = tabLayout.getTabAt(selectedTabPosition);
            if (selectedTab != null) {
                selectedTab.select();
            } else {
                updateDisplayedNotifications(filterManager.applyFilter(NotificationFilterManager.FilterType.ALL));
            }
            updateUnreadIndicator();
            swipeRefreshLayout.setRefreshing(false);
        }, 1000);
    }

    private void refreshNotifications() {
        loadInitialNotifications();
    }

    private void updateDisplayedNotifications(List<Notification> notifications) {
        notificationAdapter.updateNotifications(notifications);
        checkEmptyState();
    }

    private void checkEmptyState() {
        if (notificationAdapter.getItemCount() == 0) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerNotifications.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerNotifications.setVisibility(View.VISIBLE);
        }
    }

    private void updateUnreadIndicator() {
        int count = 0;
        for (Notification n : allNotifications) {
            if (!n.isRead()) {
                count++;
            }
        }
        if (count > 0) {
            unreadIndicator.setVisibility(View.VISIBLE);
            tvUnreadCount.setText("You have " + count + " unread notifications");
        } else {
            unreadIndicator.setVisibility(View.GONE);
        }
    }

    // --- Interface Method Implementations ---

    @Override
    public void onNotificationClick(Notification notification) {
        Toast.makeText(this, "Clicked on: " + notification.getTitle(), Toast.LENGTH_SHORT).show();
    }

    /**
     * UPDATED: This method now adds the challenge to the user's list and navigates.
     */
    @Override
    public void onAcceptChallenge(Notification notification) {
        // 1. Create a UserChallenge object from the notification details
        UserChallenge acceptedChallenge = new UserChallenge(
                "30-Day Strength", // Using a placeholder name from your mock data
                "Sep 04 - Oct 03", // Placeholder date
                "2 participants",
                notification.getSubtitle(), // "Alex Thompson invited you..."
                null,
                R.drawable.santhosh // Using a placeholder avatar for the creator
        );

        // 2. Add the challenge to the central manager
        UserChallengeManager.getInstance().addUserChallenge(acceptedChallenge);

        // 3. Remove the notification and navigate
        removeNotificationFromLists(notification);

        Intent intent = new Intent(this, My_activities.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("SELECT_TAB", 1); // Tell My_activities to open the "Your Challenges" tab
        startActivity(intent);
        finish();
    }

    /**
     * UPDATED: This method now removes the notification from the list.
     */
    @Override
    public void onDeclineChallenge(Notification notification) {
        removeNotificationFromLists(notification);
        Snackbar.make(rootLayout, "Challenge Declined.", Snackbar.LENGTH_SHORT).show();
    }

    // ADDED: Helper method to find and remove a notification
    private void removeNotificationFromLists(Notification notification) {
        int positionInAdapter = -1;
        List<Notification> currentlyDisplayed = notificationAdapter.getDisplayedNotifications();
        for (int i = 0; i < currentlyDisplayed.size(); i++) {
            if (currentlyDisplayed.get(i).getId().equals(notification.getId())) {
                positionInAdapter = i;
                break;
            }
        }

        if (positionInAdapter != -1) {
            notificationAdapter.removeItem(positionInAdapter);
        }

        allNotifications.removeIf(n -> n.getId().equals(notification.getId()));
        updateUnreadIndicator();
        checkEmptyState();
    }

    @Override
    public void onAcceptFriend(Notification notification) {
        Snackbar.make(rootLayout, "Friend Request Accepted!", Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDeclineFriend(Notification notification) {
        Snackbar.make(rootLayout, "Friend Request Declined.", Snackbar.LENGTH_SHORT).show();
    }

    private List<Notification> createMockNotifications() {
        List<Notification> mockList = new ArrayList<>();
        Notification challenge = new Notification("1", Notification.Type.CHALLENGE_INVITATION, "Challenge Invitation", "Alex Thompson");
        challenge.setHasActions(true);
        challenge.setTimestamp("2m ago");
        mockList.add(challenge);
        Notification friend = new Notification("2", Notification.Type.FRIEND_REQUEST, "Friend Request", "Maria Rodriguez wants to connect.");
        friend.setHasActions(true);
        friend.setRead(true);
        friend.setTimestamp("1h ago");
        mockList.add(friend);
        Notification achievement = new Notification("3", Notification.Type.ACHIEVEMENT, "Achievement Unlocked!", "Consistency Champion - 7 day streak");
        achievement.setTimestamp("3h ago");
        mockList.add(achievement);
        return mockList;
    }
}