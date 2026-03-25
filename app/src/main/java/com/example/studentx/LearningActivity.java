package com.example.studentx;

import android.os.Bundle;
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

public class LearningActivity extends AppCompatActivity {

    private TextView tvCourseTitle;
    private RecyclerView rvLessons;

    private String courseId, courseTitle;
    private DatabaseReference lessonsRef;
    private LessonsAdapter lessonsAdapter;
    private List<String> lessonsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_learning);

        // Initialize views
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        rvLessons = findViewById(R.id.rvLessons);

        // Get courseId & courseTitle from intent
        courseId = getIntent().getStringExtra("courseId");
        courseTitle = getIntent().getStringExtra("courseTitle");

        tvCourseTitle.setText(courseTitle);

        // Setup RecyclerView
        lessonsList = new ArrayList<>();
        lessonsAdapter = new LessonsAdapter(lessonsList);
        rvLessons.setLayoutManager(new LinearLayoutManager(this));
        rvLessons.setAdapter(lessonsAdapter);

        // Reference to lessons under the course
        lessonsRef = FirebaseDatabase.getInstance().getReference("Lessons").child(courseId);

        // Fetch lessons
        lessonsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                lessonsList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    String lessonTitle = ds.child("title").getValue(String.class);
                    if (lessonTitle != null) {
                        lessonsList.add(lessonTitle);
                    }
                }
                lessonsAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LearningActivity.this, "Failed to load lessons.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
