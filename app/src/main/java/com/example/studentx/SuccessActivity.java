package com.example.studentx;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

public class SuccessActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvFileName, tvCourseTitle, tvDescription;
    private MaterialButton btnAddAnother, btnGoToLibrary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_successful);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.teal_900));
        }

        // Toolbar setup
        toolbar = findViewById(R.id.toolbarSuccess);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(Color.WHITE);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Initialize views
        tvFileName = findViewById(R.id.tvFileName);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        tvDescription = findViewById(R.id.tvDescription);
        btnAddAnother = findViewById(R.id.btnAddAnother);
        btnGoToLibrary = findViewById(R.id.btnGoToLibrary);

        // Get data from intent
        Intent intent = getIntent();
        String fileName = intent.getStringExtra("fileName");
        String courseTitle = intent.getStringExtra("courseTitle");
        String description = intent.getStringExtra("description");

        if (fileName != null && courseTitle != null && description != null) {
            tvFileName.setText("📄 " + fileName);
            tvCourseTitle.setText("📘 " + courseTitle);
            tvDescription.setText("📝 " + description);
        } else {
            Toast.makeText(this, "No data received", Toast.LENGTH_SHORT).show();
        }

        // Button listeners
        btnAddAnother.setOnClickListener(v -> {
            Intent addIntent = new Intent(SuccessActivity.this, AddMaterialActivity.class);
            addIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(addIntent);
        });

        btnGoToLibrary.setOnClickListener(v -> {
            Intent homeIntent = new Intent(SuccessActivity.this, MentorDashboardActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finish();
        });
    }
}
