package com.example.studentx;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.appbar.MaterialToolbar;

public class ManageMentorsActivity extends AppCompatActivity implements View.OnClickListener {

    private MaterialToolbar topAppBarMentors;
    private CardView cardViewAllMentors, cardAddMentor, cardEditDeleteMentor, cardAssignTaskMentor, cardPerformanceMentor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_mentors);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Initialize Toolbar
        topAppBarMentors = findViewById(R.id.topAppBarMentors);
        topAppBarMentors.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        topAppBarMentors.setTitle("Manage Mentors");
        topAppBarMentors.setTitleTextColor(Color.WHITE);
        topAppBarMentors.setNavigationOnClickListener(v -> finish()); // Back button

        // Initialize Cards
        cardViewAllMentors = findViewById(R.id.cardViewAllMentors);
        cardAddMentor = findViewById(R.id.cardAddMentor);
        cardEditDeleteMentor = findViewById(R.id.cardEditDeleteMentor);
        cardAssignTaskMentor = findViewById(R.id.cardAssignTaskMentor);
        cardPerformanceMentor = findViewById(R.id.cardPerformanceMentor);

        // Set Click Listeners
        cardViewAllMentors.setOnClickListener(this);
        cardAddMentor.setOnClickListener(this);
        cardEditDeleteMentor.setOnClickListener(this);
        cardAssignTaskMentor.setOnClickListener(this);
        cardPerformanceMentor.setOnClickListener(this);
    }

    @Override

    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.cardViewAllMentors) {

            Intent intent = new Intent(this, ViewAllMentorsActivity.class);
            startActivity(intent);
        }
        else if (id == R.id.cardAddMentor) {
            Intent intent = new Intent(this, AddMentorActivity.class);
            startActivity(intent);
        } else if (id == R.id.cardEditDeleteMentor) {
            Intent intent = new Intent(this, ViewAllMentorsActivity.class);
            startActivity(intent);
        } else if (id == R.id.cardAssignTaskMentor) {
            Intent intent = new Intent(this, AssignTaskActivity.class);
            startActivity(intent);
        } else if (id == R.id.cardPerformanceMentor) {
            Intent intent = new Intent(this, ViewTasksActivity.class);
            startActivity(intent);
        }
    }

}
