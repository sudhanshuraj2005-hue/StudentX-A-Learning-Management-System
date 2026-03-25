package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class StudentPerformanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PerformanceAdapter adapter;
    private ArrayList<PerformanceModel> performanceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_performance_student);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.admin_top)); }

        recyclerView = findViewById(R.id.recyclerViewPerformance);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        performanceList = new ArrayList<>();
        adapter = new PerformanceAdapter(performanceList);
        recyclerView.setAdapter(adapter);

        String studentId = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        if (studentId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadEnrolledCourses(studentId);
    }

    private void loadEnrolledCourses(String studentId) {
        DatabaseReference enrolledRef = FirebaseDatabase.getInstance()
                .getReference("enrolled")
                .child(studentId);

        enrolledRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(StudentPerformanceActivity.this, "No enrolled courses", Toast.LENGTH_SHORT).show();
                    return;
                }

                for (DataSnapshot courseSnap : snapshot.getChildren()) {
                    String courseTitle = courseSnap.child("courseTitle").getValue(String.class);
                    if (courseTitle != null) fetchPerformance(studentId, courseTitle);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentPerformanceActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchPerformance(String studentId, String courseTitle) {
        String safeCourseTitle = courseTitle.replaceAll("[.#$\\[\\]]", "_");

        DatabaseReference perfRef = FirebaseDatabase.getInstance()
                .getReference("Performance")
                .child(studentId)
                .child(safeCourseTitle);

        perfRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                PerformanceModel model = new PerformanceModel(
                        courseTitle,
                        snapshot.child("punctuality").getValue(String.class),
                        snapshot.child("assignment").getValue(String.class),
                        snapshot.child("attendance").getValue(String.class),
                        snapshot.child("behavior").getValue(String.class),
                        snapshot.child("overall").getValue(String.class)
                );

                performanceList.add(model);
                adapter.notifyItemInserted(performanceList.size() - 1);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
