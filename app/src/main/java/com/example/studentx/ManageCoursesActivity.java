package com.example.studentx;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

public class ManageCoursesActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private CardView cardAddCourse, cardViewCourses, cardDeleteCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_courses);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar
        toolbar = findViewById(R.id.toolbarManageCourses);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Manage Courses");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        toolbar.setTitleTextColor(Color.WHITE);

        // Initialize Cards
        cardAddCourse = findViewById(R.id.cardAddCourse);
        cardViewCourses = findViewById(R.id.cardViewCourses);
        cardDeleteCourse = findViewById(R.id.cardDeleteCourse);

        // Click listeners
        cardAddCourse.setOnClickListener(v -> {
            startActivity(new Intent(this, AddCourseActivity.class));
        });

        cardViewCourses.setOnClickListener(v -> {
            startActivity(new Intent(this, AllSubjectsActivity.class));
        });

        cardDeleteCourse.setOnClickListener(v -> {
            startActivity(new Intent(this, DeleteCourseActivity.class));
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
