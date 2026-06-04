package com.simats.fitnesschallenge;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseDetection;
import com.google.mlkit.vision.pose.PoseDetector;
import com.google.mlkit.vision.pose.PoseLandmark;
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions;
import com.simats.fitnesschallenge.adapter.LeaderboardAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.model.LeaderboardEntry;
import com.simats.fitnesschallenge.model.LeaderboardResponse;
import com.simats.fitnesschallenge.service.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Pushup_challenge extends AppCompatActivity {

    // ===================== CONSTANTS =====================
    private static final int CAMERA_PERMISSION_CODE = 1001;
    private static final int PUSHUP_CHALLENGE_ID = 1;

    // --- Elbow Angles for Pushup Phase ---
    private static final double ANGLE_DOWN_THRESHOLD = 105.0;
    private static final double ANGLE_UP_THRESHOLD = 155.0;

    // --- Body Alignment (Plank) Thresholds ---
    private static final double PLANK_ANGLE_MIN = 140.0;
    private static final double PLANK_ANGLE_MAX = 220.0;

    // --- Torso Orientation Threshold (ANTI-CHEAT) ---
    // Tightened from 45 to 30 degrees to ensure user is actually horizontal
    private static final double MAX_TORSO_INCLINATION = 30.0;

    private static final long INACTIVITY_TIMEOUT_MS = 5000;
    private static final long MIN_PUSHUP_INTERVAL_MS = 600;

    // ===================== UI =====================
    private PreviewView previewView;
    private ImageView startButton;
    private TextView pushupCountView;
    private TextView tvFeedback;
    private TextView tvLeaderboardPositionSummary;
    private RecyclerView leaderboardRecyclerView;

    // ===================== CAMERA & ML =====================
    private ExecutorService cameraExecutor;
    private PoseDetector poseDetector;

    // ===================== STATE =====================
    private boolean isDown = false;
    private int pushUpCount = 0;
    private long lastPushUpTime = 0;
    private long lastCountTime = 0;
    private boolean challengeCompleted = false;

    private final Handler inactivityHandler = new Handler(Looper.getMainLooper());

    private final Runnable inactivityRunnable = () -> {
        if (!challengeCompleted && pushUpCount > 0 &&
                System.currentTimeMillis() - lastPushUpTime >= INACTIVITY_TIMEOUT_MS) {
            challengeCompleted = true;
            showCompletionDialog();
        }
    };

    // ===================== DATA =====================
    private LeaderboardAdapter leaderboardAdapter;
    private int currentUserId;

    // ===================== LIFECYCLE =====================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pushup_challenge);

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        setupViews();
        setupLeaderboard();
        setupClickListeners();

        cameraExecutor = Executors.newSingleThreadExecutor();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLeaderboard();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) cameraExecutor.shutdown();
        if (poseDetector != null) poseDetector.close();
        inactivityHandler.removeCallbacks(inactivityRunnable);
    }

    // ===================== SETUP =====================
    private void setupViews() {
        previewView = new PreviewView(this);
        ((ViewGroup) findViewById(R.id.camera_frame)).addView(previewView, 0);

        startButton = findViewById(R.id.start_button);
        pushupCountView = findViewById(R.id.pushup_count);
        tvLeaderboardPositionSummary = findViewById(R.id.tv_leaderboard_position_summary);
        tvFeedback = findViewById(R.id.tv_feedback);

        findViewById(R.id.restart_button).setOnClickListener(v -> resetChallenge());
    }

    private void setupClickListeners() {
        startButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                startCamera();
                startButton.setVisibility(View.GONE);
                updateFeedback("Show Full Body in Plank!");
            }
        });
    }

    private void setupLeaderboard() {
        leaderboardRecyclerView = findViewById(R.id.rv_leaderboard);
        leaderboardRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        leaderboardAdapter = new LeaderboardAdapter(new ArrayList<>());
        leaderboardRecyclerView.setAdapter(leaderboardAdapter);
    }

    // ===================== CAMERA =====================
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                CameraSelector selector = CameraSelector.DEFAULT_FRONT_CAMERA;

                AccuratePoseDetectorOptions options =
                        new AccuratePoseDetectorOptions.Builder()
                                .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
                                .build();

                poseDetector = PoseDetection.getClient(options);

                ImageAnalysis analysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                analysis.setAnalyzer(cameraExecutor, this::processImageProxy);

                provider.unbindAll();
                provider.bindToLifecycle(this, selector, preview, analysis);

            } catch (ExecutionException | InterruptedException e) {
                Log.e("CameraX", "Camera start failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @ExperimentalGetImage
    private void processImageProxy(ImageProxy imageProxy) {
        if (imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }

        InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
        );

        poseDetector.process(image)
                .addOnSuccessListener(this::detectPushUp)
                .addOnCompleteListener(task -> imageProxy.close());
    }

    // ===================== UPGRADED ANTI-CHEAT LOGIC =====================
    private void detectPushUp(Pose pose) {
        if (challengeCompleted) return;

        PoseLandmark leftShoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER);
        PoseLandmark leftElbow = pose.getPoseLandmark(PoseLandmark.LEFT_ELBOW);
        PoseLandmark leftWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST);
        PoseLandmark leftHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP);
        PoseLandmark leftKnee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE);

        PoseLandmark rightShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER);
        PoseLandmark rightElbow = pose.getPoseLandmark(PoseLandmark.RIGHT_ELBOW);
        PoseLandmark rightWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST);
        PoseLandmark rightHip = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP);
        PoseLandmark rightKnee = pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE);

        // 1. Strict Visibility Check (Prevents "Hand Only" detection)
        // If we can't see hips/knees with high confidence, it's not a valid frame.
        boolean isLeftVisible = isVisible(leftShoulder, leftElbow, leftWrist, leftHip, leftKnee);
        boolean isRightVisible = isVisible(rightShoulder, rightElbow, rightWrist, rightHip, rightKnee);

        if (!isLeftVisible && !isRightVisible) {
            updateFeedback("Show Full Body (Head to Knees)!");
            return;
        }

        boolean useLeft = isLeftVisible;
        if (isLeftVisible && isRightVisible) {
            if (rightShoulder.getInFrameLikelihood() > leftShoulder.getInFrameLikelihood()) {
                useLeft = false;
            }
        }

        PoseLandmark shoulder = useLeft ? leftShoulder : rightShoulder;
        PoseLandmark elbow = useLeft ? leftElbow : rightElbow;
        PoseLandmark wrist = useLeft ? leftWrist : rightWrist;
        PoseLandmark hip = useLeft ? leftHip : rightHip;
        PoseLandmark knee = useLeft ? leftKnee : rightKnee;

        // 2. Wrist Anchor Check (Anti-Cheat)
        // Wrist (Y) must be GREATER than Shoulder (Y) because Y increases downwards.
        // If wrist is above shoulder (Y is smaller), user is likely raising hands/cheating.
        if (wrist.getPosition().y < shoulder.getPosition().y) {
            updateFeedback("Hands must be on floor!");
            return;
        }

        // 3. Strict Plank Angle
        double plankAngle = getAngle(shoulder, hip, knee);
        boolean isPlankValid = plankAngle > PLANK_ANGLE_MIN && plankAngle < PLANK_ANGLE_MAX;

        // 4. Strict Torso Horizontal Check
        double torsoInclination = Math.abs(getAbsoluteAngle(shoulder, hip));
        boolean isHorizontal = torsoInclination < MAX_TORSO_INCLINATION ||
                torsoInclination > (180 - MAX_TORSO_INCLINATION);

        if (!isPlankValid) {
            updateFeedback("Straighten your back!");
            return;
        }
        if (!isHorizontal) {
            updateFeedback("Get into horizontal Plank!");
            return;
        }

        // 5. Pushup Cycle
        double elbowAngle = getAngle(shoulder, elbow, wrist);

        if (elbowAngle < ANGLE_DOWN_THRESHOLD) {
            isDown = true;
            updateFeedback("Good! Now Up!");
        } else if (isDown) {
            updateFeedback("Push Up!");
        } else {
            updateFeedback("Go Down!");
        }

        if (isDown && elbowAngle > ANGLE_UP_THRESHOLD) {
            long now = System.currentTimeMillis();
            if (now - lastCountTime > MIN_PUSHUP_INTERVAL_MS) {
                pushUpCount++;
                lastCountTime = now;
                lastPushUpTime = now;

                runOnUiThread(() -> {
                    pushupCountView.setText(String.valueOf(pushUpCount));
                    updateFeedback("Great Rep! " + pushUpCount);
                });

                inactivityHandler.removeCallbacks(inactivityRunnable);
                inactivityHandler.postDelayed(inactivityRunnable, INACTIVITY_TIMEOUT_MS);
            }
            isDown = false;
        }
    }

    private void updateFeedback(String message) {
        if (tvFeedback != null) {
            runOnUiThread(() -> tvFeedback.setText(message));
        }
    }

    // Helper: Strict Visibility Threshold (0.75f) to avoid "guessing"
    private boolean isVisible(PoseLandmark... landmarks) {
        for (PoseLandmark l : landmarks) {
            // Increased from 0.5f to 0.75f to stop "Hand Shake" cheat
            if (l == null || l.getInFrameLikelihood() < 0.75f) return false;
        }
        return true;
    }

    private double getAngle(PoseLandmark a, PoseLandmark b, PoseLandmark c) {
        double angle = Math.toDegrees(
                Math.atan2(c.getPosition().y - b.getPosition().y,
                        c.getPosition().x - b.getPosition().x) -
                        Math.atan2(a.getPosition().y - b.getPosition().y,
                                a.getPosition().x - b.getPosition().x)
        );
        angle = Math.abs(angle);
        return angle > 180 ? 360 - angle : angle;
    }

    private double getAbsoluteAngle(PoseLandmark first, PoseLandmark second) {
        return Math.toDegrees(
                Math.atan2(second.getPosition().y - first.getPosition().y,
                        second.getPosition().x - first.getPosition().x)
        );
    }

    // ===================== COMPLETION =====================
    private void showCompletionDialog() {
        stopCamera();
        saveScoreToServer();

        runOnUiThread(() -> new AlertDialog.Builder(this)
                .setTitle("Session Completed")
                .setMessage("You completed " + pushUpCount + " push-ups 💪")
                .setCancelable(false)
                .setPositiveButton("OK",
                        (d, w) -> loadLeaderboard())
                .show());
    }

    private void saveScoreToServer() {
        if (currentUserId == -1 || pushUpCount == 0) return;

        RetrofitClient.getService()
                .savePushupScore(
                        currentUserId,
                        PUSHUP_CHALLENGE_ID,
                        pushUpCount
                ).enqueue(new Callback<GenericResponse>() {
                    @Override
                    public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                        Toast.makeText(Pushup_challenge.this, "Score saved!", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(Call<GenericResponse> call, Throwable t) {
                        Toast.makeText(Pushup_challenge.this, "Network error", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ===================== LEADERBOARD =====================
    private void loadLeaderboard() {
        RetrofitClient.getService()
                .getPushupLeaderboard(PUSHUP_CHALLENGE_ID)
                .enqueue(new Callback<LeaderboardResponse>() {
                    @Override
                    public void onResponse(Call<LeaderboardResponse> call, Response<LeaderboardResponse> response) {
                        if (response.body() == null) return;
                        List<LeaderboardEntry> list = response.body().getLeaderboard();
                        leaderboardAdapter.updateLeaderboard(list);

                        boolean found = false;
                        for (int i = 0; i < list.size(); i++) {
                            if (list.get(i).getUserId() == currentUserId) {
                                tvLeaderboardPositionSummary.setText("You're in " + getRankString(i + 1));
                                found = true;
                                break;
                            }
                        }
                        if (!found) tvLeaderboardPositionSummary.setText("You're not ranked yet!");
                    }
                    @Override
                    public void onFailure(Call<LeaderboardResponse> call, Throwable t) {}
                });
    }

    private String getRankString(int rank) {
        if (rank % 100 >= 11 && rank % 100 <= 13) return rank + "th";
        switch (rank % 10) {
            case 1: return rank + "st";
            case 2: return rank + "nd";
            case 3: return rank + "rd";
            default: return rank + "th";
        }
    }

    // ===================== UTILS =====================
    private void resetChallenge() {
        stopCamera();
        pushUpCount = 0;
        isDown = false;
        challengeCompleted = false;
        lastPushUpTime = 0;

        pushupCountView.setText("0");
        startButton.setVisibility(View.VISIBLE);
        if (tvFeedback != null) tvFeedback.setText("");
    }

    private void stopCamera() {
        ProcessCameraProvider.getInstance(this).addListener(() -> {
            try {
                ProcessCameraProvider.getInstance(this).get().unbindAll();
            } catch (Exception ignored) {}
        }, ContextCompat.getMainExecutor(this));
    }
}