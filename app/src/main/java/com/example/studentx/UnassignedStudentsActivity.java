package com.example.studentx;

import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class UnassignedStudentsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UnassignedStudentAdapter adapter;
    private ArrayList<UnassignedStudent> unassignedStudents;
    private DatabaseReference enrollmentRef;
    private TextView tvNoStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unassigned_students);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.dark_gray));
        }

        recyclerView = findViewById(R.id.recyclerUnassignedStudents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tvNoStudents = findViewById(R.id.tvNoStudents);

        unassignedStudents = new ArrayList<>();
        adapter = new UnassignedStudentAdapter(this, unassignedStudents);
        recyclerView.setAdapter(adapter);

        adapter.setOnAssignBatchClickListener((student, position) -> showAssignBatchDialog(student));

        enrollmentRef = FirebaseDatabase.getInstance().getReference("enrolled");

        fetchUnassignedStudents();
    }

    private void fetchUnassignedStudents() {
        enrollmentRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                unassignedStudents.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot uidSnap : snapshot.getChildren()) {
                        String studentId = uidSnap.getKey(); // Firebase UID
                        for (DataSnapshot courseSnap : uidSnap.getChildren()) {

                            // Check if batchId is missing, null, or empty
                            boolean noBatchAssigned = !courseSnap.hasChild("batchId")
                                    || courseSnap.child("batchId").getValue() == null
                                    || courseSnap.child("batchId").getValue().toString().isEmpty();

                            if (noBatchAssigned) {
                                String studentName = courseSnap.child("studentName").getValue(String.class);
                                String studentEmail = courseSnap.child("studentEmail").getValue(String.class);
                                String studentRoll = courseSnap.child("studentRoll").getValue(String.class);
                                String studentCollege = courseSnap.child("studentCollege").getValue(String.class);

                                String courseId = courseSnap.child("courseId").getValue(String.class);
                                String courseTitle = courseSnap.child("courseTitle").getValue(String.class);
                                String courseDuration = courseSnap.child("courseDuration").getValue(String.class);

                                UnassignedStudent student = new UnassignedStudent(
                                        studentId, studentName, studentEmail, studentRoll,
                                        studentCollege, courseId, courseTitle, courseDuration
                                );

                                unassignedStudents.add(student);
                            }
                        }
                    }
                }

                if (unassignedStudents.isEmpty()) {
                    tvNoStudents.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    tvNoStudents.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UnassignedStudentsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAssignBatchDialog(UnassignedStudent student) {
        android.app.Dialog dialog = new android.app.Dialog(this);
        dialog.setContentView(R.layout.dialog_assign_batch); // Make sure this layout has RecyclerView
        dialog.setCancelable(true);

        RecyclerView recyclerBatches = dialog.findViewById(R.id.recyclerBatches);
        recyclerBatches.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<Batch> batchList = new ArrayList<>();
        AssignBatchAdapter batchAdapter = new AssignBatchAdapter(this, batchList, batch -> {
            assignBatchToStudent(student, batch.getBatchId());
            dialog.dismiss();
        });
        recyclerBatches.setAdapter(batchAdapter);

        // Fetch all batches without filtering by course
        DatabaseReference batchesRef = FirebaseDatabase.getInstance().getReference("Batches");
        batchesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                batchList.clear();
                for (DataSnapshot batchSnap : snapshot.getChildren()) {
                    Batch batch = batchSnap.getValue(Batch.class);
                    if (batch != null) batchList.add(batch);
                }


                batchAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UnassignedStudentsActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }


    private void assignBatchToStudent(UnassignedStudent student, String batchId) {
        DatabaseReference studentRef = FirebaseDatabase.getInstance().getReference("enrolled")
                .child(student.getStudentId())
                .child(student.getCourseId())
                .child("batchId");

        studentRef.setValue(batchId)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Batch assigned successfully", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to assign batch", Toast.LENGTH_SHORT).show());
    }
}
