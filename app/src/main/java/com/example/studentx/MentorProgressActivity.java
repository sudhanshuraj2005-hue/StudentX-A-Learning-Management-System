package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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
import java.util.List;

public class MentorProgressActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MentorProgressAdapter adapter;
    private List<Enrollment> enrollmentList;
    private TextView openSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mentor_progress);

        recyclerView = findViewById(R.id.recyclerMentorProgress);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        openSearch = findViewById(R.id.openSearch);
        openSearch.setOnClickListener(v -> {
            Intent intent = new Intent(MentorProgressActivity.this, SearchStudentActivity.class);
            startActivity(intent);
        });

        enrollmentList = new ArrayList<>();
        adapter = new MentorProgressAdapter(this, enrollmentList);
        recyclerView.setAdapter(adapter);

        loadEnrollments();
    }

    private void loadEnrollments() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("enrolled");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                enrollmentList.clear();

                for (DataSnapshot studentSnap : snapshot.getChildren()) { // studentId
                    for (DataSnapshot courseSnap : studentSnap.getChildren()) { // courseId
                        try {
                            Enrollment enrollment = courseSnap.getValue(Enrollment.class);
                            if (enrollment != null) {
                                enrollmentList.add(enrollment);
                            }
                        } catch (Exception e) {
                            Log.e("ENROLLMENT", "Skipping invalid node: " + courseSnap.getKey(), e);
                        }
                    }
                }

                adapter.notifyDataSetChanged();

                if (enrollmentList.isEmpty()) {
                    Toast.makeText(MentorProgressActivity.this, "No students enrolled yet", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ENROLLMENT", "Failed to load enrollments: " + error.getMessage());
            }
        });
    }
}
