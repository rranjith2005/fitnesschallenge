package com.simats.fitnesschallenge;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class Choose_location extends AppCompatActivity {

    private MaterialCardView autoDetectCard, selectOnMapCard;
    private LinearLayout locationResultLayout;
    private TextView tvSelectedAddress;
    private TextInputEditText etLatitude, etLongitude;
    private MaterialButton btnSave, btnSkip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_location);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        autoDetectCard = findViewById(R.id.card_auto_detect);
        selectOnMapCard = findViewById(R.id.card_select_on_map);
        locationResultLayout = findViewById(R.id.location_result_layout);
        tvSelectedAddress = findViewById(R.id.tv_selected_address);
        etLatitude = findViewById(R.id.et_latitude);
        etLongitude = findViewById(R.id.et_longitude);
        btnSave = findViewById(R.id.btn_save_and_continue);
        btnSkip = findViewById(R.id.btn_skip);
    }

    private void setupClickListeners() {
        autoDetectCard.setOnClickListener(v -> {
            // TODO: Launch your auto-detect location activity
            Toast.makeText(this, "Auto-detecting location...", Toast.LENGTH_SHORT).show();
            // As an example, we will just show the result view
            showLocationResult("22G8+C47 Saveetha Gardens, Kuthambakkam, Tamil Nadu 602105, India", 13.0263, 80.0159);
        });

        selectOnMapCard.setOnClickListener(v -> {
            // TODO: Launch your map picker activity
            Toast.makeText(this, "Opening map...", Toast.LENGTH_SHORT).show();
        });

        btnSave.setOnClickListener(v -> {
            // TODO: Add logic to save the selected location
            Toast.makeText(this, "Location Saved!", Toast.LENGTH_SHORT).show();
        });

        btnSkip.setOnClickListener(v -> {
            // TODO: Add logic to skip this step
            finish();
        });
    }

    // This method shows the result section and populates it with data
    private void showLocationResult(String address, double latitude, double longitude) {
        locationResultLayout.setVisibility(View.VISIBLE);
        tvSelectedAddress.setText(address);
        etLatitude.setText(String.valueOf(latitude));
        etLongitude.setText(String.valueOf(longitude));
    }
}