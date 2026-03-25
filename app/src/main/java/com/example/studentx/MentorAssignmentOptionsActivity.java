package com.example.studentx;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MentorAssignmentOptionsActivity extends AppCompatActivity {

    private LinearLayout btnAddAssignment, btnViewAssignments, btnDeleteAssignment;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mentor_assignment_options);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }
        toolbar = findViewById(R.id.toolbarAssignmentOptions);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Assignment Options");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        toolbar.setTitleTextColor(Color.WHITE);
        btnAddAssignment = findViewById(R.id.btnAddAssignment);
        btnViewAssignments = findViewById(R.id.btnViewAssignments);
        btnDeleteAssignment = findViewById(R.id.btnDeleteAssignment);

        btnAddAssignment.setOnClickListener(v -> {
            Intent intent = new Intent(MentorAssignmentOptionsActivity.this, AddAssignmentActivity.class);
            startActivity(intent);
        });

        btnViewAssignments.setOnClickListener(v -> {
            Intent intent = new Intent(MentorAssignmentOptionsActivity.this, ViewAssignmentsActivity.class);
            startActivity(intent);
        });

        btnDeleteAssignment.setOnClickListener(v -> {
            Intent intent = new Intent(MentorAssignmentOptionsActivity.this, DeleteAssignmentActivity.class);
            startActivity(intent);
        });

    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
