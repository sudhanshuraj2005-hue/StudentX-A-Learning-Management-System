package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AssignTaskActivity extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private Spinner spinnerMentors;
    private EditText editTextTitle, editTextDesc;
    private Button btnAssignTask;

    private DatabaseReference mentorsRef, tasksRef;
    private List<String> mentorDisplayList; // Name + Role for spinner
    private List<String> mentorKeys;        // Firebase IDs

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_task);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.top_appbar));
        }

        // Toolbar setup
        topAppBar = findViewById(R.id.topAppBarAssignTask);
        topAppBar.setBackgroundColor(ContextCompat.getColor(this, R.color.top_appbar));
        topAppBar.setTitle("Assign Task");
        topAppBar.setTitleTextColor(ContextCompat.getColor(this, android.R.color.white));
        topAppBar.setNavigationOnClickListener(v -> finish());

        // Views
        spinnerMentors = findViewById(R.id.spinnerMentors);
        editTextTitle = findViewById(R.id.editTextTaskTitle);
        editTextDesc = findViewById(R.id.editTextTaskDesc);
        btnAssignTask = findViewById(R.id.btnAssignTask);

        // Firebase references
        mentorsRef = FirebaseDatabase.getInstance().getReference("MentorProfiles");
        tasksRef = FirebaseDatabase.getInstance().getReference("MentorTasks");

        mentorDisplayList = new ArrayList<>();
        mentorKeys = new ArrayList<>();

        loadMentors();

        btnAssignTask.setOnClickListener(v -> assignTask());
    }

    private void loadMentors() {
        mentorsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mentorDisplayList.clear();
                mentorKeys.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Mentor mentor = data.getValue(Mentor.class);
                    if (mentor != null) {
                        // Show name + role in spinner
                        String display = mentor.getName() + " - " + mentor.getRole();
                        mentorDisplayList.add(display);
                        mentorKeys.add(data.getKey());
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(AssignTaskActivity.this,
                        android.R.layout.simple_spinner_item, mentorDisplayList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerMentors.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AssignTaskActivity.this, "Failed to load mentors: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void assignTask() {
        int selectedIndex = spinnerMentors.getSelectedItemPosition();
        if (selectedIndex == -1 || mentorKeys.isEmpty()) {
            Toast.makeText(this, "Please select a mentor", Toast.LENGTH_SHORT).show();
            return;
        }

        String mentorId = mentorKeys.get(selectedIndex);
        String title = editTextTitle.getText().toString().trim();
        String desc = editTextDesc.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch mentor details from Firebase before saving task
        mentorsRef.child(mentorId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Mentor mentor = snapshot.getValue(Mentor.class);
                if (mentor == null) {
                    Toast.makeText(AssignTaskActivity.this, "Mentor details not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String taskId = tasksRef.push().getKey();
                MentorTask task = new MentorTask(
                        title,
                        desc,
                        mentor.getName(),
                        mentor.getRole()
                );

                tasksRef.child(mentorId).child(taskId).setValue(task).addOnCompleteListener(task1 -> {
                    if (task1.isSuccessful()) {
                        Toast.makeText(AssignTaskActivity.this, "Task assigned successfully!", Toast.LENGTH_SHORT).show();
                        editTextTitle.setText("");
                        editTextDesc.setText("");
                    } else {
                        Toast.makeText(AssignTaskActivity.this, "Failed to assign task!", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AssignTaskActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
