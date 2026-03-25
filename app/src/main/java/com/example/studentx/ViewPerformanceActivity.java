package com.example.studentx;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ViewPerformanceActivity extends AppCompatActivity {

    private TextView tvStudentName, tvCourseTitle, tvPunctuality, tvAssignment,
            tvAttendance, tvBehavior, tvOverall;
    private DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_performance);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Student Performance");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // back arrow
        }

        // Bind Views
        tvStudentName = findViewById(R.id.tvStudentName);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        tvPunctuality = findViewById(R.id.tvPunctuality);
        tvAssignment = findViewById(R.id.tvAssignment);
        tvAttendance = findViewById(R.id.tvAttendance);
        tvBehavior = findViewById(R.id.tvBehavior);
        tvOverall = findViewById(R.id.tvOverall);

        // Get Intent Data
        String studentId = getIntent().getStringExtra("studentId");
        String studentName = getIntent().getStringExtra("studentName");
        String courseTitle = getIntent().getStringExtra("courseTitle");

        if (studentId == null || studentName == null || courseTitle == null) {
            Toast.makeText(this, "Missing data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Show basic info
        tvStudentName.setText(studentName);
        tvCourseTitle.setText(courseTitle);

        // Firebase Reference → studentId → courseTitle (safe)
        String safeCourseTitle = courseTitle.replace(".", "_");
        ref = FirebaseDatabase.getInstance()
                .getReference("Performance")
                .child(studentId)
                .child(safeCourseTitle);

        // Fetch data
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Performance perf = snapshot.getValue(Performance.class);
                    if (perf != null) {
                        tvPunctuality.setText("Punctuality: " + perf.getPunctuality());
                        tvAssignment.setText("Assignment Submission: " + perf.getAssignment());
                        tvAttendance.setText("Attendance: " + perf.getAttendance());
                        tvBehavior.setText("Behavior: " + perf.getBehavior());
                        tvOverall.setText("Overall: " + perf.getOverall());
                    } else {
                        Toast.makeText(ViewPerformanceActivity.this, "No performance data found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ViewPerformanceActivity.this, "No performance data found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewPerformanceActivity.this, "Failed to fetch data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Back arrow functionality
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
