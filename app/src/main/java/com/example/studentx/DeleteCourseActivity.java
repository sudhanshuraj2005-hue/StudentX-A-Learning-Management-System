package com.example.studentx;

import android.os.Bundle;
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

public class DeleteCourseActivity extends AppCompatActivity {

    private RecyclerView recyclerViewCourses;
    private DeleteCourseAdapter courseAdapter;
    private List<SubjectModel> courseList;
    private DatabaseReference subjectsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_course);

        recyclerViewCourses = findViewById(R.id.recyclerViewCourses);
        recyclerViewCourses.setLayoutManager(new LinearLayoutManager(this));

        courseList = new ArrayList<>();
        courseAdapter = new DeleteCourseAdapter(this, courseList, new DeleteCourseAdapter.OnCourseActionListener() {
            @Override
            public void onDelete(SubjectModel course) {
                deleteCourse(course);
            }
        });

        recyclerViewCourses.setAdapter(courseAdapter);

        subjectsRef = FirebaseDatabase.getInstance().getReference("Subject"); // Node is Subject
        fetchCourses();
    }

    private void fetchCourses() {
        subjectsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                courseList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    try {
                        SubjectModel course = snap.getValue(SubjectModel.class);
                        if (course != null) {
                            // Handle rating conversion safely
                            Object ratingObj = snap.child("rating").getValue();
                            if (ratingObj instanceof String) {
                                course.setRating(Float.parseFloat((String) ratingObj));
                            } else if (ratingObj instanceof Number) {
                                course.setRating(((Number) ratingObj).floatValue());
                            }
                            // Save Firebase key as ID
                            course.setId(snap.getKey());
                            courseList.add(course);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                if (courseList.isEmpty()) {
                    Toast.makeText(DeleteCourseActivity.this, "No courses found", Toast.LENGTH_SHORT).show();
                }

                courseAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DeleteCourseActivity.this, "Failed to load courses: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteCourse(SubjectModel course) {
        if (course.getId() != null) {
            subjectsRef.child(course.getId()).removeValue().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(DeleteCourseActivity.this, "Course deleted successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(DeleteCourseActivity.this, "Failed to delete course", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Course ID not found", Toast.LENGTH_SHORT).show();
        }
    }
}
