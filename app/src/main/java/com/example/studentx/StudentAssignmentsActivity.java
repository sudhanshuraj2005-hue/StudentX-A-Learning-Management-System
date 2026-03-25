package com.example.studentx;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class StudentAssignmentsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentCourseAssignmentAdapter adapter;
    private List<StudentCourseAssignment> assignmentList = new ArrayList<>();
    private List<String> enrolledCourseIds = new ArrayList<>();
    private TextView tvNoAssignments; // ✅ placeholder text

    private DatabaseReference assignmentsRef, enrolledRef;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_assignments);

        recyclerView = findViewById(R.id.recyclerAssignments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentCourseAssignmentAdapter(this, assignmentList);
        recyclerView.setAdapter(adapter);

        tvNoAssignments = findViewById(R.id.tvNoAssignments);

        studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        assignmentsRef = FirebaseDatabase.getInstance().getReference("Assignments");
        enrolledRef = FirebaseDatabase.getInstance().getReference("enrolled");

        // fetch enrolled courses
        enrolledRef.child(studentId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    enrolledCourseIds.clear();
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        String courseId = ds.getKey();
                        enrolledCourseIds.add(courseId);
                        Log.d("Enrolled Course", "courseId = " + courseId);
                    }
                    fetchAssignments();
                } else {
                    Log.d("Enrolled", "No enrolled courses found");
                    showNoAssignmentsMessage();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("Enrolled", "Error fetching enrolled courses: " + error.getMessage());
                showNoAssignmentsMessage();
            }
        });
    }

    private void fetchAssignments() {
        assignmentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                assignmentList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        StudentCourseAssignment assignment = ds.getValue(StudentCourseAssignment.class);
                        if (assignment != null && enrolledCourseIds.contains(assignment.getCourseId())) {
                            assignmentList.add(assignment);
                            Log.d("Assignment", "Added: " + assignment.getTitle());
                        }
                    }
                }

                adapter.notifyDataSetChanged();
                if (assignmentList.isEmpty()) {
                    showNoAssignmentsMessage();
                } else {
                    hideNoAssignmentsMessage();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("Assignments", "Error fetching assignments: " + error.getMessage());
                showNoAssignmentsMessage();
            }
        });
    }

    private void showNoAssignmentsMessage() {
        tvNoAssignments.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
    }

    private void hideNoAssignmentsMessage() {
        tvNoAssignments.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }
}
