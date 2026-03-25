package com.example.studentx;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewAllMentorsActivity extends AppCompatActivity {

    private MaterialToolbar topAppBarViewMentors;
    private RecyclerView recyclerViewMentors;
    private MentorAdapter mentorAdapter;
    private List<Mentor> mentorList;
    private List<String> mentorKeys;
    private DatabaseReference mentorsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_mentors);

        // Set status bar color (safe for newer Android versions)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(
                    ContextCompat.getColor(this, R.color.top_appbar)
            );
        }

        // Toolbar setup
        topAppBarViewMentors = findViewById(R.id.topAppBarViewMentors);
        topAppBarViewMentors.setBackgroundColor(
                ContextCompat.getColor(this, R.color.top_appbar)
        );
        topAppBarViewMentors.setTitle("Available Mentors");
        topAppBarViewMentors.setTitleTextColor(Color.WHITE);
        topAppBarViewMentors.setNavigationOnClickListener(v -> finish());

        // RecyclerView setup
        recyclerViewMentors = findViewById(R.id.recyclerViewMentors);
        recyclerViewMentors.setLayoutManager(new LinearLayoutManager(this));

        mentorList = new ArrayList<>();
        mentorKeys = new ArrayList<>();

        // Firebase reference
        mentorsRef = FirebaseDatabase.getInstance().getReference("MentorProfiles");

        // Adapter
        mentorAdapter = new MentorAdapter(
                this,
                mentorList,
                mentorKeys,
                mentor -> Toast.makeText(
                        ViewAllMentorsActivity.this,
                        "Clicked: " + mentor.getName(),
                        Toast.LENGTH_SHORT
                ).show()
        );

        recyclerViewMentors.setAdapter(mentorAdapter);

        // Fetch data
        fetchMentorsFromFirebase();
    }

    private void fetchMentorsFromFirebase() {
        mentorsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                mentorList.clear();
                mentorKeys.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Mentor mentor = data.getValue(Mentor.class);
                    if (mentor != null) {
                        mentorList.add(mentor);
                        mentorKeys.add(data.getKey());
                    }
                }

                mentorAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(
                        ViewAllMentorsActivity.this,
                        "Failed: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}
