package com.simats.fitnesschallenge;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.StepSaveResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;
import com.simats.fitnesschallenge.viewmodel.StepViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StepCounterService extends Service implements SensorEventListener {

    private SensorManager sensorManager;
    private int currentUserId;
    private String deviceId;
    private static final String CHANNEL_ID = "FitnessStepChannel";

    private boolean isFirstSensorReading = true;

    @Override
    public void onCreate() {
        super.onCreate();
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        Sensor stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI);
        }

        deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        isFirstSensorReading = true;

        startForegroundServiceNotification();
    }

    private void startForegroundServiceNotification() {
        createNotificationChannel();
        Intent notificationIntent = new Intent(this, User_dashboard.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Fitness Tracker Active")
                .setContentText("Counting steps & distance...")
                .setSmallIcon(R.drawable.ic_trophy)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();

        startForeground(1, notification);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID, "Step Counter Service", NotificationManager.IMPORTANCE_LOW
            );
            getSystemService(NotificationManager.class).createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            int currentSensorValue = (int) event.values[0];

            // 1. Calculate Steps
            int dailySteps = calculateStepsAnchor(currentSensorValue);

            // 2. Fetch User Metrics
            SharedPreferences prefs = getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);

            // --- CRITICAL FIX: FORCE NON-ZERO HEIGHT ---
            float userHeight = prefs.getFloat("user_height", 0f);
            if (userHeight < 50.0f) { // If height is missing or 0, use average
                userHeight = 170.0f;
            }

            float userWeight = prefs.getFloat("user_weight", 0f);
            if (userWeight < 20.0f) { // If weight is missing, use average
                userWeight = 70.0f;
            }

            // 3. Accurate Math
            // Stride Length (cm) = Height * 0.415
            float strideLengthCm = userHeight * 0.415f;
            float strideLengthMeters = strideLengthCm / 100f;

            // Distance (km) = (Steps * Stride) / 1000
            float distanceKm = (dailySteps * strideLengthMeters) / 1000f;

            // Calories
            float caloriesBurned = dailySteps * userWeight * 0.0005f;

            // 4. Save & Update
            saveToLocalstorage(dailySteps, caloriesBurned, distanceKm);
            saveStepsToServer(dailySteps, caloriesBurned, distanceKm);
            StepViewModel.getInstance().postStepUpdate(dailySteps, caloriesBurned, distanceKm);
        }
    }

    private int calculateStepsAnchor(int currentSensorValue) {
        SharedPreferences prefs = getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastSavedDate = prefs.getString("last_saved_date", "");

        int anchorValue = prefs.getInt("anchor_step_value", -1);
        int bankedSteps = prefs.getInt("banked_steps", 0);
        int lastSeenValue = prefs.getInt("last_seen_sensor_value", 0);

        if (!todayDate.equals(lastSavedDate)) {
            anchorValue = currentSensorValue;
            bankedSteps = 0;
            editor.putString("last_saved_date", todayDate);
            editor.putInt("anchor_step_value", anchorValue);
            editor.putInt("banked_steps", 0);
        }
        else if (anchorValue == -1) {
            anchorValue = currentSensorValue;
            editor.putInt("anchor_step_value", anchorValue);
        }
        else if (currentSensorValue < lastSeenValue) {
            int stepsBeforeReboot = lastSeenValue - anchorValue;
            if (stepsBeforeReboot > 0) bankedSteps += stepsBeforeReboot;
            anchorValue = currentSensorValue;
            editor.putInt("banked_steps", bankedSteps);
            editor.putInt("anchor_step_value", anchorValue);
        }

        editor.putInt("last_seen_sensor_value", currentSensorValue);
        editor.apply();

        int todayTotalSteps = bankedSteps + (currentSensorValue - anchorValue);
        if (todayTotalSteps < 0) todayTotalSteps = 0;

        return todayTotalSteps;
    }

    private void saveToLocalstorage(int steps, float calories, float distanceKm) {
        SharedPreferences prefs = getSharedPreferences("FitnessAppPrefs", Context.MODE_PRIVATE);
        prefs.edit()
                .putInt("daily_steps", steps)
                .putFloat("calories_burned", calories)
                .putFloat("distance_km", distanceKm)
                .apply();
    }

    private void saveStepsToServer(int steps, float calories, float distanceKm) {
        if (currentUserId == -1) return;

        Call<StepSaveResponse> call = RetrofitClient.getService().saveSteps(
                currentUserId, deviceId, steps, calories, distanceKm
        );
        call.enqueue(new Callback<StepSaveResponse>() {
            @Override
            public void onResponse(@NonNull Call<StepSaveResponse> call, @NonNull Response<StepSaveResponse> response) {}
            @Override
            public void onFailure(@NonNull Call<StepSaveResponse> call, @NonNull Throwable t) {}
        });
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}