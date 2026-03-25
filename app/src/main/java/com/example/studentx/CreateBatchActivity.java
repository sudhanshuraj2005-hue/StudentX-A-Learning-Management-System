package com.example.studentx;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class CreateBatchActivity extends AppCompatActivity {

    private EditText etBatchId, etBatchName, etCourseId, etMentor;
    private Button btnCreateBatch;
    private DatabaseReference batchesRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_batch);

        // Initialize UI
        etBatchId = findViewById(R.id.etBatchId);
        etBatchName = findViewById(R.id.etBatchName);
        etCourseId = findViewById(R.id.etCourseId);
        etMentor = findViewById(R.id.etMentor);
        btnCreateBatch = findViewById(R.id.btnCreateBatch);

        // Firebase reference
        batchesRef = FirebaseDatabase.getInstance().getReference("Batches");

        // Progress Dialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Creating Batch");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);

        // Button Click
        btnCreateBatch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createBatch();
            }
        });
    }

    private void createBatch() {
        String batchId = etBatchId.getText().toString().trim();
        String batchName = etBatchName.getText().toString().trim();
        String courseId = etCourseId.getText().toString().trim();
        String mentor = etMentor.getText().toString().trim();

        // Validate input
        if (TextUtils.isEmpty(batchId) || TextUtils.isEmpty(batchName)
                || TextUtils.isEmpty(courseId) || TextUtils.isEmpty(mentor)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        // Create Batch object
        Batch batch = new Batch(batchId, batchName, courseId, mentor);

        // Upload to Firebase
        batchesRef.child(batchId).setValue(batch)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();
                    if (task.isSuccessful()) {
                        Toast.makeText(CreateBatchActivity.this, "Batch created successfully", Toast.LENGTH_SHORT).show();

                        // Clear input fields
                        etBatchId.setText("");
                        etBatchName.setText("");
                        etCourseId.setText("");
                        etMentor.setText("");

                        // Navigate to Batch List screen
                        Intent intent = new Intent(CreateBatchActivity.this, BatchListActivity.class);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(CreateBatchActivity.this, "Failed to create batch: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
