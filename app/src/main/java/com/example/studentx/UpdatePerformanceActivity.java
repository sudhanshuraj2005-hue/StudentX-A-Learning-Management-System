package com.example.studentx;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class UpdatePerformanceActivity extends AppCompatActivity {

    private EditText etPunctuality, etAssignment, etAttendance, etBehavior, etOverall;
    private Button btnSave;
    private String studentId, name, roll, courseId, courseTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_performance);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Update Performance");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Bind Views
        etPunctuality = findViewById(R.id.etPunctuality);
        etAssignment = findViewById(R.id.etAssignment);
        etAttendance = findViewById(R.id.etAttendance);
        etBehavior   = findViewById(R.id.etBehavior);
        etOverall    = findViewById(R.id.etOverall);
        btnSave      = findViewById(R.id.btnSavePerformance);
        TextView tvTitle = findViewById(R.id.tvUpdatePerformanceTitle);

        // Get student data from intent
        studentId   = getIntent().getStringExtra("studentId");
        name        = getIntent().getStringExtra("studentName");
        roll        = getIntent().getStringExtra("studentRoll");
        courseId    = getIntent().getStringExtra("courseId");
        courseTitle = getIntent().getStringExtra("courseTitle");

        tvTitle.setText("Update Performance for " + name + " (Roll: " + roll + ")");

        // Save Button Click
        btnSave.setOnClickListener(v -> savePerformance());
    }

    private void savePerformance() {
        String punctuality = etPunctuality.getText().toString().trim();
        String assignment  = etAssignment.getText().toString().trim();
        String attendance  = etAttendance.getText().toString().trim();
        String behavior    = etBehavior.getText().toString().trim();
        String overall     = etOverall.getText().toString().trim();

        if (punctuality.isEmpty() || assignment.isEmpty() || attendance.isEmpty()
                || behavior.isEmpty() || overall.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Replace forbidden characters in Firebase keys
        String safeCourseTitle = courseTitle.replace(".", "_")
                .replace("#","_")
                .replace("$","_")
                .replace("[","_")
                .replace("]","_");

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Performance")
                .child(studentId)
                .child(safeCourseTitle);

        Log.d("FirebasePath", "Updating path: Performance/" + studentId + "/" + safeCourseTitle);

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("roll", roll);
        updates.put("courseTitle", courseTitle);
        updates.put("punctuality", punctuality);
        updates.put("assignment", assignment);
        updates.put("attendance", attendance);
        updates.put("behavior", behavior);
        updates.put("overall", overall);

        ref.updateChildren(updates)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Performance Updated Successfully", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // Back arrow functionality
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
