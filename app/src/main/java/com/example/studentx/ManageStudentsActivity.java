package com.example.studentx;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.appbar.MaterialToolbar;

public class ManageStudentsActivity extends AppCompatActivity implements View.OnClickListener {

    private MaterialToolbar topAppBarStudents;
    private CardView cardViewAllStudents, cardAddStudent, cardEditDeleteStudent, cardSearchStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_students);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Initialize Toolbar
        topAppBarStudents = findViewById(R.id.topAppBarStudents);
        topAppBarStudents.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        topAppBarStudents.setTitle("Manage Students");
        topAppBarStudents.setTitleTextColor(Color.WHITE);
        topAppBarStudents.setNavigationOnClickListener(v -> finish()); // back button functionality

        // Initialize Cards
        cardViewAllStudents = findViewById(R.id.cardViewAllStudents);
        cardAddStudent = findViewById(R.id.cardAddStudent);
        cardEditDeleteStudent = findViewById(R.id.cardEditDeleteStudent);
        cardSearchStudent = findViewById(R.id.cardSearchStudent);

        // Set click listeners
        cardViewAllStudents.setOnClickListener(this);
        cardAddStudent.setOnClickListener(this);
        cardEditDeleteStudent.setOnClickListener(this);
        cardSearchStudent.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.cardViewAllStudents) {
            // Open the activity to view all students
            Intent intent = new Intent(ManageStudentsActivity.this, BatchListActivity.class);
            startActivity(intent);

        } else if (id == R.id.cardAddStudent) {
            // Open activity to add a new student
            Intent intent = new Intent(ManageStudentsActivity.this, AdminCreateStudentActivity.class);
            startActivity(intent);

        } else if (id == R.id.cardEditDeleteStudent) {
            // Open activity to edit or delete students
            Intent intent = new Intent(ManageStudentsActivity.this, DeleteStudentActivity.class);
            startActivity(intent);

        } else if (id == R.id.cardSearchStudent) {
            // Open activity to search/filter students
            Intent intent = new Intent(ManageStudentsActivity.this, SearchStudentActivity.class);
            startActivity(intent);
        }
    }
}
