package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

public class MentorScheduleOptionsActivity extends AppCompatActivity {

    private CardView btnScheduleClass, btnViewClasses;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mentor_schedule_options);

        // Toolbar
        toolbar = findViewById(R.id.toolbarScheduleOptions);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Schedule Options");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        toolbar.setTitleTextColor(getResources().getColor(android.R.color.white));

        // Card Buttons
        btnScheduleClass = findViewById(R.id.btnScheduleClass);
        btnViewClasses = findViewById(R.id.btnViewClasses);

        // Click listeners
        btnScheduleClass.setOnClickListener(v -> {
            startActivity(new Intent(this, AddLiveClassActivity.class));
        });

        btnViewClasses.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewLiveClassesActivity.class));
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
