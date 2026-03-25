package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddAssignmentActivity extends AppCompatActivity {

    private EditText etTitle, etPdfUrl, etDueDate, etSubject, etCourseId;
    private Button btnSubmit;

    private DatabaseReference assignmentRef;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_assignment);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        etTitle = findViewById(R.id.etAssignmentTitle);
        etPdfUrl = findViewById(R.id.etPdfUrl);
        etDueDate = findViewById(R.id.etDueDate);
        etSubject = findViewById(R.id.etSubject);
        etCourseId = findViewById(R.id.etCourseId);
        btnSubmit = findViewById(R.id.btnAddAssignmentSubmit);
        progressBar = findViewById(R.id.progressBar);

        assignmentRef = FirebaseDatabase.getInstance().getReference("Assignments");

        btnSubmit.setOnClickListener(v -> addAssignment());
    }

    private void addAssignment() {
        String title = etTitle.getText().toString().trim();
        String pdfUrl = etPdfUrl.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String courseId = etCourseId.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title required");
            return;
        }
        if (TextUtils.isEmpty(courseId)) {
            etCourseId.setError("Course ID required");
            return;
        }

        String assignmentId = assignmentRef.push().getKey();
        AssignmentModel assignment = new AssignmentModel(title, pdfUrl, dueDate, subject, courseId);

        if (assignmentId != null) {
            // ✅ Show progress
            progressBar.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false);

            assignmentRef.child(assignmentId).setValue(assignment).addOnCompleteListener(task -> {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);

                if (task.isSuccessful()) {
                    Toast.makeText(AddAssignmentActivity.this, "Assignment added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddAssignmentActivity.this, "Failed to add assignment", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Failed to generate assignment ID", Toast.LENGTH_SHORT).show();
        }
    }

}
