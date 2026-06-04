package com.simats.fitnesschallenge.adapter; // Or your package name

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.simats.fitnesschallenge.R; // Make sure to import your R file
import com.simats.fitnesschallenge.model.Notification; // Import your Notification model

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<Notification> notifications;
    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
        void onAcceptChallenge(Notification notification);
        void onDeclineChallenge(Notification notification);
        void onAcceptFriend(Notification notification);
        void onDeclineFriend(Notification notification);
    }

    public NotificationAdapter(List<Notification> notifications, OnNotificationClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(getLayoutForType(viewType), parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.bind(notification, listener);
        animateViewEntry(holder.itemView, position);
    }

    @Override
    public int getItemViewType(int position) {
        return notifications.get(position).getType().ordinal();
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    private int getLayoutForType(int viewType) {
        Notification.Type type = Notification.Type.values()[viewType];
        switch (type) {
            case CHALLENGE_INVITATION:
                return R.layout.item_notification_challenge;
            case FRIEND_REQUEST:
                return R.layout.item_notification_friend_request;
            case ACHIEVEMENT:
                return R.layout.item_notification_achievement;
            case WORKOUT_REMINDER:
                return R.layout.item_notification_reminder;
            default:
                return R.layout.item_notification_default;
        }
    }

    private void animateViewEntry(View view, int position) {
        view.setAlpha(0f);
        view.setTranslationY(50f);

        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .setStartDelay(position * 50L)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    public void addNotification(Notification notification) {
        notifications.add(0, notification);
        notifyItemInserted(0);
    }

    // ADDED: This method allows the activity to remove an item from the list
    public void removeItem(int position) {
        if (position >= 0 && position < notifications.size()) {
            notifications.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, notifications.size());
        }
    }

    // ADDED: This method allows the activity to get the currently displayed list
    public List<Notification> getDisplayedNotifications() {
        return notifications;
    }

    public void markAsRead(int position) {
        if (position >= 0 && position < notifications.size()) {
            notifications.get(position).setRead(true);
            notifyItemChanged(position);
        }
    }

    public void updateNotifications(List<Notification> newNotifications) {
        this.notifications.clear();
        this.notifications.addAll(newNotifications);
        notifyDataSetChanged();
    }

    // --- ViewHolder Class ---

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvTimestamp, tvExtraInfo;
        ImageView ivIcon, ivAvatar;
        View unreadIndicator;
        LinearLayout layoutActions;
        Button btnPrimaryAction, btnSecondaryAction;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            initViews();
        }

        private void initViews() {
            tvTitle = itemView.findViewById(R.id.tv_notification_title);
            tvSubtitle = itemView.findViewById(R.id.tv_notification_subtitle);
            tvTimestamp = itemView.findViewById(R.id.tv_timestamp);
            tvExtraInfo = itemView.findViewById(R.id.tv_notification_extra);
            ivIcon = itemView.findViewById(R.id.iv_notification_icon);
            ivAvatar = itemView.findViewById(R.id.iv_avatar);
            unreadIndicator = itemView.findViewById(R.id.unread_indicator);
            layoutActions = itemView.findViewById(R.id.layout_actions);
            btnPrimaryAction = itemView.findViewById(R.id.btn_primary_action);
            btnSecondaryAction = itemView.findViewById(R.id.btn_secondary_action);
        }

        public void bind(final Notification notification, final OnNotificationClickListener listener) {
            if (tvTitle != null) {
                tvTitle.setText(notification.getTitle());
            }
            if (tvSubtitle != null) {
                tvSubtitle.setText(notification.getSubtitle());
            }
            if (tvTimestamp != null) {
                tvTimestamp.setText(notification.getTimestamp());
            }

            if (unreadIndicator != null) {
                unreadIndicator.setVisibility(notification.isRead() ? View.GONE : View.VISIBLE);
            }

            if (notification.getAvatarUrl() != null) {
                if (ivAvatar != null) {
                    ivAvatar.setVisibility(View.VISIBLE);
                }
                if (ivIcon != null) {
                    ivIcon.setVisibility(View.GONE);
                }
            } else {
                if (ivAvatar != null) {
                    ivAvatar.setVisibility(View.GONE);
                }
                if (ivIcon != null) {
                    ivIcon.setVisibility(View.VISIBLE);
                    setIconForType(notification.getType());
                }
            }

            if (layoutActions != null) {
                setupActions(notification, listener);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNotificationClick(notification);
                }
            });
        }

        private void setIconForType(Notification.Type type) {
            switch (type) {
                case CHALLENGE_INVITATION:
                    ivIcon.setImageResource(R.drawable.ic_fitness_challenge);
                    ivIcon.setBackgroundResource(R.drawable.bg_challenge_circle);
                    break;
                case FRIEND_REQUEST:
                    ivIcon.setImageResource(R.drawable.ic_person_add);
                    ivIcon.setBackgroundResource(R.drawable.bg_friend_circle);
                    break;
                case ACHIEVEMENT:
                    ivIcon.setImageResource(R.drawable.ic_achievement_medal);
                    ivIcon.setBackgroundResource(R.drawable.bg_achievement_circle);
                    break;
                case WORKOUT_REMINDER:
                    ivIcon.setImageResource(R.drawable.ic_schedule);
                    ivIcon.setBackgroundResource(R.drawable.bg_reminder_circle);
                    break;
                case WEEKLY_SUMMARY:
                    ivIcon.setImageResource(R.drawable.ic_analytics);
                    ivIcon.setBackgroundResource(R.drawable.bg_analytics_circle);
                    break;
                case GROUP_ACTIVITY:
                    ivIcon.setImageResource(R.drawable.ic_group_activity);
                    ivIcon.setBackgroundResource(R.drawable.bg_community_circle);
                    break;
                default:
                    ivIcon.setImageResource(R.drawable.ic_notifications_none);
                    ivIcon.setBackgroundResource(R.drawable.bg_info_circle);
                    break;
            }
        }

        private void setupActions(final Notification notification, final OnNotificationClickListener listener) {
            if (notification.hasActions()) {
                layoutActions.setVisibility(View.VISIBLE);

                if (btnPrimaryAction != null && btnSecondaryAction != null) {
                    switch (notification.getType()) {
                        case CHALLENGE_INVITATION:
                            btnSecondaryAction.setText("Decline");
                            btnPrimaryAction.setText("Accept");
                            btnSecondaryAction.setOnClickListener(v -> listener.onDeclineChallenge(notification));
                            btnPrimaryAction.setOnClickListener(v -> listener.onAcceptChallenge(notification));
                            break;

                        case FRIEND_REQUEST:
                            btnSecondaryAction.setText("Decline");
                            btnPrimaryAction.setText("Accept");
                            btnSecondaryAction.setOnClickListener(v -> listener.onDeclineFriend(notification));
                            btnPrimaryAction.setOnClickListener(v -> listener.onAcceptFriend(notification));
                            break;

                        default:
                            layoutActions.setVisibility(View.GONE);
                            break;
                    }
                }
            } else {
                layoutActions.setVisibility(View.GONE);
            }
        }
    }
}