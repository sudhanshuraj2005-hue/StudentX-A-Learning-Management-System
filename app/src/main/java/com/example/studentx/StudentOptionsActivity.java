package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class StudentOptionsActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentRoll, tvCourseTitle;
    private Button btnViewAttendance, btnMarkAttendance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_options);

        // Bind Views
        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentRoll = findViewById(R.id.tvStudentRoll);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        btnViewAttendance = findViewById(R.id.btnViewAttendance);
        btnMarkAttendance = findViewById(R.id.btnMarkAttendance);
        Button btnProjects = findViewById(R.id.btnProjects);
        Button btnPerformance = findViewById(R.id.btnPerformance);



        // Get Data from Intent
        String studentId = getIntent().getStringExtra("studentId");   // Unique studentId
        String name = getIntent().getStringExtra("studentName");
        String roll = getIntent().getStringExtra("studentRoll");
        String courseId = getIntent().getStringExtra("courseId");     // Course Id
        String courseTitle = getIntent().getStringExtra("courseTitle");

        // Show Data
        tvStudentName.setText(name);
        tvStudentRoll.setText("Roll No: " + roll);
        tvCourseTitle.setText("Course: " + courseTitle);



        // View Attendance
        btnViewAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(StudentOptionsActivity.this, ViewAttendanceActivity.class);
            // Pass all relevant student data
            intent.putExtra("studentId", studentId);       // Firebase UID or unique ID
            intent.putExtra("studentName", name);
            intent.putExtra("studentRoll", roll);
            intent.putExtra("courseId", courseId);
            intent.putExtra("courseTitle", courseTitle);
            startActivity(intent);
        });


        btnProjects.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(StudentOptionsActivity.this);
            builder.setTitle("Projects")
                    .setItems(new CharSequence[]{"Update Status", "View Status"}, (dialog, which) -> {
                        if (which == 0) {
                            // Update Status clicked
                            Intent intent = new Intent(StudentOptionsActivity.this, UpdateProjectActivity.class);
                            intent.putExtra("studentId", studentId);
                            intent.putExtra("studentName", name);
                            intent.putExtra("studentRoll", roll);
                            intent.putExtra("courseId", courseId);
                            intent.putExtra("courseTitle", courseTitle);
                            startActivity(intent);
                        } else if (which == 1) {
                            // View Status clicked
                            Intent intent = new Intent(StudentOptionsActivity.this, ViewProjectActivity.class);
                            intent.putExtra("studentId", studentId);
                            intent.putExtra("studentName", name);
                            intent.putExtra("studentRoll", roll);
                            intent.putExtra("courseId", courseId);
                            intent.putExtra("courseTitle", courseTitle);
                            startActivity(intent);
                        }
                    })
                    .show();
        });

        btnPerformance.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(StudentOptionsActivity.this);
            builder.setTitle("Overall Performance")
                    .setItems(new CharSequence[]{"Update Performance", "View Performance"}, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(StudentOptionsActivity.this, UpdatePerformanceActivity.class);
                            intent.putExtra("studentId", studentId);
                            intent.putExtra("studentName", name);
                            intent.putExtra("studentRoll", roll);
                            intent.putExtra("courseId", courseId);
                            intent.putExtra("courseTitle", courseTitle);
                            startActivity(intent);
                        } else if (which == 1) {
                            Intent intent = new Intent(StudentOptionsActivity.this, ViewPerformanceActivity.class);
                            intent.putExtra("studentId", studentId);
                            intent.putExtra("studentName", name);
                            intent.putExtra("studentRoll", roll);
                            intent.putExtra("courseId", courseId);
                            intent.putExtra("courseTitle", courseTitle);
                            startActivity(intent);
                        }
                    })
                    .show();
        });



        // Mark Attendance
        btnMarkAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(StudentOptionsActivity.this, MarkAttendanceActivity.class);
            intent.putExtra("studentId", studentId);
            intent.putExtra("studentName", name);
            intent.putExtra("studentRoll", roll);
            intent.putExtra("courseId", courseId);
            intent.putExtra("courseTitle", courseTitle);
            startActivity(intent);
        });
    }
}
