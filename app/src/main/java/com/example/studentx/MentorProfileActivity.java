package com.example.studentx;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MentorProfileActivity extends AppCompatActivity {

    private TextView tvMentorName, tvMentorRole, tvMentorEmail, tvMentorPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mentor_profile);

        tvMentorName = findViewById(R.id.tvMentorName);
        tvMentorRole = findViewById(R.id.tvMentorRole);
        tvMentorEmail = findViewById(R.id.tvMentorEmail);
        tvMentorPassword = findViewById(R.id.tvMentorPassword);

        Mentor mentor = (Mentor) getIntent().getSerializableExtra("mentorData");

        if (mentor != null) {
            tvMentorName.setText(mentor.getName());
            tvMentorRole.setText(mentor.getRole());
            tvMentorEmail.setText(mentor.getEmail());
            tvMentorPassword.setText(mentor.getPassword());
        }
    }
}
