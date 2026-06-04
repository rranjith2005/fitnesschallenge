package com.simats.fitnesschallenge;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import com.simats.fitnesschallenge.adapter.EditGoalsAdapter;
import com.simats.fitnesschallenge.manager.SharedPreferencesHelper;
import com.simats.fitnesschallenge.model.GenericResponse;
import com.simats.fitnesschallenge.model.UserGoal;
import com.simats.fitnesschallenge.service.RetrofitClient;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditGoalsActivity extends AppCompatActivity implements EditGoalsAdapter.OnGoalDeleteListener {

    private RecyclerView recyclerView;
    private EditGoalsAdapter adapter;
    private ArrayList<UserGoal> goals;
    private int currentUserId;
    private TextInputEditText etNewGoalTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_goals);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finishWithResult());

        SharedPreferencesHelper prefsHelper = new SharedPreferencesHelper(this);
        currentUserId = prefsHelper.getUserId();

        goals = (ArrayList<UserGoal>) getIntent().getSerializableExtra("GOALS_LIST");
        if (goals == null) {
            goals = new ArrayList<>();
        }

        etNewGoalTitle = findViewById(R.id.et_new_goal_title);
        recyclerView = findViewById(R.id.rv_edit_goals);
        adapter = new EditGoalsAdapter(goals, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        Button btnAddGoal = findViewById(R.id.btn_add_goal);
        btnAddGoal.setOnClickListener(v -> addNewGoal());
    }

    @Override
    public void onGoalDelete(UserGoal goal, int position) {
        if (currentUserId == -1) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Goal")
                .setMessage("Are you sure you want to delete this goal?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteGoalFromServer(goal, position);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteGoalFromServer(UserGoal goal, int position) {
        Call<GenericResponse> call = RetrofitClient.getService().deleteUserGoal(currentUserId, goal.getId());
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(EditGoalsActivity.this, "Goal deleted.", Toast.LENGTH_SHORT).show();
                    goals.remove(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, goals.size());
                } else {
                    Toast.makeText(EditGoalsActivity.this, "Failed to delete goal.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(EditGoalsActivity.this, "Network Error.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addNewGoal() {
        String title = etNewGoalTitle.getText().toString().trim();
        if (TextUtils.isEmpty(title)) {
            etNewGoalTitle.setError("Goal title cannot be empty.");
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Adding Goal...");
        progressDialog.show();

        Call<GenericResponse> call = RetrofitClient.getService().addUserGoal(currentUserId, title);
        call.enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                progressDialog.dismiss();
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(EditGoalsActivity.this, "Goal added!", Toast.LENGTH_SHORT).show();
                    etNewGoalTitle.setText(""); // Clear the input field
                    // We need to refresh the list from the ProfileFragment, so we just finish.
                    finishWithResult();
                } else {
                    Toast.makeText(EditGoalsActivity.this, "Failed to add goal.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                progressDialog.dismiss();
                Toast.makeText(EditGoalsActivity.this, "Network Error.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Helper method to ensure we signal back to ProfileFragment
    private void finishWithResult() {
        setResult(Activity.RESULT_OK);
        finish();
    }

    @Override
    public void onBackPressed() {
        finishWithResult();
        super.onBackPressed();
    }
}