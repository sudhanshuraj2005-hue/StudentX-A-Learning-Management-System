package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class BatchStudentsActivity extends AppCompatActivity {

    private static final String TAG = "BatchStudents";

    private RecyclerView recyclerView;
    private TextView txtBatchHeader;
    private ArrayList<Enrolled> studentList;
    private EnrolledAdapter adapter;

    private String batchId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_batch_students);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        recyclerView = findViewById(R.id.recyclerStudents);
        txtBatchHeader = findViewById(R.id.txtBatchHeader);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentList = new ArrayList<>();
        adapter = new EnrolledAdapter(this, studentList);
        recyclerView.setAdapter(adapter);

        // Get batchId and batchName from Intent
        batchId = getIntent().getStringExtra("batchId");
        String batchName = getIntent().getStringExtra("batchName");

        if (batchId == null) {
            Toast.makeText(this, "Batch not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtBatchHeader.setText(batchName != null ? batchName : "Batch Students");
        Log.d(TAG, "Selected Batch ID: " + batchId);

        // Fetch students for the selected batch
        fetchStudentsByBatch(batchId);
    }

    private void fetchStudentsByBatch(String batchId) {
        DatabaseReference enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled");

        // Use ValueEventListener for real-time updates
        enrolledRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                studentList.clear();

                for (DataSnapshot uidSnap : snapshot.getChildren()) {
                    // Each child is a student UID node
                    for (DataSnapshot courseSnap : uidSnap.getChildren()) {
                        String studentBatchId = courseSnap.child("batchId").getValue(String.class);

                        // Only include students assigned to this batch
                        if (batchId.equals(studentBatchId)) {
                            Enrolled student = courseSnap.getValue(Enrolled.class);
                            if (student != null) {
                                if (student.getStudentName() == null) student.setStudentName("N/A");
                                if (student.getCourseTitle() == null) student.setCourseTitle("N/A");

                                studentList.add(student);
                            }
                        }
                    }
                }

                adapter.notifyDataSetChanged();

                if (studentList.isEmpty()) {
                    Toast.makeText(BatchStudentsActivity.this, "No students in this batch", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(BatchStudentsActivity.this, "Failed to load students", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Firebase error: " + error.getMessage());
            }
        });
    }

}
