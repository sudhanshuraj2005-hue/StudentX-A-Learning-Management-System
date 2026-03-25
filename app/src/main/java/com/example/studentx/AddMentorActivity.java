package com.example.studentx;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddMentorActivity extends AppCompatActivity {

    private EditText editTextName, editTextRole, editTextEmail, editTextPassword;
    private Button btnSaveMentor;
    private ProgressBar progressBar;
    private DatabaseReference mentorsRef;
    private String mentorKey = null; // Used in edit mode

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_mentor);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar
        MaterialToolbar topAppBarAddMentor = findViewById(R.id.topAppBarAddMentor);
        topAppBarAddMentor.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        topAppBarAddMentor.setTitle("Update Mentor");
        topAppBarAddMentor.setTitleTextColor(Color.WHITE);
        topAppBarAddMentor.setNavigationOnClickListener(v -> finish());

        // Firebase reference
        mentorsRef = FirebaseDatabase.getInstance().getReference("MentorProfiles");

        // Views
        editTextName = findViewById(R.id.editTextName);
        editTextRole = findViewById(R.id.editTextRole);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnSaveMentor = findViewById(R.id.btnSaveMentor);
        progressBar = findViewById(R.id.progressBar); // Add progress bar in XML

        // Edit mode
        if (getIntent() != null) {
            mentorKey = getIntent().getStringExtra("mentorKey");
            String name = getIntent().getStringExtra("mentorName");
            String role = getIntent().getStringExtra("mentorRole");
            String email = getIntent().getStringExtra("mentorEmail");
            String password = getIntent().getStringExtra("mentorPassword");

            if (name != null) editTextName.setText(name);
            if (role != null) editTextRole.setText(role);
            if (email != null) editTextEmail.setText(email);
            if (password != null) editTextPassword.setText(password);

            if (mentorKey != null) {
                topAppBarAddMentor.setTitle("Edit Mentor");
                btnSaveMentor.setText("Update Mentor");
            }
        }

        btnSaveMentor.setOnClickListener(v -> saveMentor());
    }

    private void saveMentor() {
        String name = editTextName.getText().toString().trim();
        String role = editTextRole.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(role) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password)) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        Mentor mentor = new Mentor(name, role, email, password);

        // Show progress and disable button
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnSaveMentor.setEnabled(false);

        if (mentorKey != null) {
            // Edit mode
            mentorsRef.child(mentorKey).setValue(mentor).addOnCompleteListener(task -> {
                progressBar.setVisibility(android.view.View.GONE);
                btnSaveMentor.setEnabled(true);

                if (task.isSuccessful()) {
                    Toast.makeText(this, "Mentor updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update mentor!", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add mode
            String newId = mentorsRef.push().getKey();
            mentorsRef.child(newId).setValue(mentor).addOnCompleteListener(task -> {
                progressBar.setVisibility(android.view.View.GONE);
                btnSaveMentor.setEnabled(true);

                if (task.isSuccessful()) {
                    Toast.makeText(this, "Mentor added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add mentor!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
