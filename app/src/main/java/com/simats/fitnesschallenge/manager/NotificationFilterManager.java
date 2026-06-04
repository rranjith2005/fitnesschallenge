package com.simats.fitnesschallenge.manager; // Or your package name

import com.simats.fitnesschallenge.model.Notification; // Import your Notification model

import java.util.ArrayList;
import java.util.List;

public class NotificationFilterManager {

    public enum FilterType {
        ALL, CHALLENGES, FRIENDS, ACHIEVEMENTS, REMINDERS
    }

    private FilterType currentFilter = FilterType.ALL;
    private List<Notification> allNotifications;
    private List<Notification> filteredNotifications;

    public NotificationFilterManager(List<Notification> notifications) {
        this.allNotifications = new ArrayList<>(notifications);
        this.filteredNotifications = new ArrayList<>(notifications);
    }

    public List<Notification> applyFilter(FilterType filter) {
        currentFilter = filter;
        filteredNotifications.clear();

        switch (filter) {
            case ALL:
                filteredNotifications.addAll(allNotifications);
                break;
            case CHALLENGES:
                for (Notification notification : allNotifications) {
                    if (notification.getType() == Notification.Type.CHALLENGE_INVITATION ||
                            notification.getType() == Notification.Type.CHALLENGE_COMPLETED) {
                        filteredNotifications.add(notification);
                    }
                }
                break;
            case FRIENDS:
                for (Notification notification : allNotifications) {
                    if (notification.getType() == Notification.Type.FRIEND_REQUEST ||
                            notification.getType() == Notification.Type.USER_JOINED) {
                        filteredNotifications.add(notification);
                    }
                }
                break;
            case ACHIEVEMENTS:
                for (Notification notification : allNotifications) {
                    if (notification.getType() == Notification.Type.ACHIEVEMENT) {
                        filteredNotifications.add(notification);
                    }
                }
                break;
            case REMINDERS:
                for (Notification notification : allNotifications) {
                    if (notification.getType() == Notification.Type.WORKOUT_REMINDER) {
                        filteredNotifications.add(notification);
                    }
                }
                break;
        }

        return new ArrayList<>(filteredNotifications);
    }

    public FilterType getCurrentFilter() {
        return currentFilter;
    }

    public void updateNotifications(List<Notification> newNotifications) {
        this.allNotifications = new ArrayList<>(newNotifications);
        applyFilter(currentFilter); // Reapply current filter
    }
}