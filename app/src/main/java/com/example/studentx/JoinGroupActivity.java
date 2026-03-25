package com.example.studentx;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent; // Import Intent for navigation
import android.os.Bundle;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

// ... (Other necessary imports)

public class JoinGroupActivity extends AppCompatActivity {

    private TextInputEditText etStudentJoinCode;
    private MaterialButton btnJoinGroup;

    private FirebaseAuth auth;
    private DatabaseReference groupsRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_group);

        // Firebase initialization
        auth = FirebaseAuth.getInstance();
        groupsRef = FirebaseDatabase.getInstance().getReference("groups");
        currentUser = auth.getCurrentUser();

        // UI Initialization
        etStudentJoinCode = findViewById(R.id.etStudentJoinCode);
        btnJoinGroup = findViewById(R.id.btnJoinGroup);

        btnJoinGroup.setOnClickListener(v -> joinGroup());
    }

    private void joinGroup() {
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to join a group.", Toast.LENGTH_SHORT).show();
            return;
        }

        String joinCode = etStudentJoinCode.getText().toString().trim();

        if (joinCode.isEmpty() || joinCode.length() != 6) {
            etStudentJoinCode.setError("Please enter a valid 6-digit code.");
            return;
        }

        btnJoinGroup.setEnabled(false);

        Query checkCodeQuery = groupsRef.orderByChild("joinCode").equalTo(joinCode);

        checkCodeQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                btnJoinGroup.setEnabled(true);

                if (snapshot.exists()) {
                    for (DataSnapshot groupSnapshot : snapshot.getChildren()) {
                        String groupId = groupSnapshot.getKey();

                        // Proceed to add the student and navigate
                        addStudentToGroup(groupId);
                        return;
                    }
                } else {
                    Toast.makeText(JoinGroupActivity.this, "Invalid Join Code. Please try again.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                btnJoinGroup.setEnabled(true);
                Toast.makeText(JoinGroupActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addStudentToGroup(String groupId) {
        String studentUid = currentUser.getUid();

        // Add the student's UID to the group's "members" child
        groupsRef.child(groupId).child("members").child(studentUid).setValue(true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(JoinGroupActivity.this, "Successfully joined the group!", Toast.LENGTH_SHORT).show();

                    // --- CORE CHANGE: Navigate to Chat Activity ---
                    Intent intent = new Intent(JoinGroupActivity.this, GroupChatActivity.class);

                    // Pass the unique ID of the group to the chat activity
                    intent.putExtra("groupId", groupId);

                    startActivity(intent);
                    finish(); // Close the Join Group activity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(JoinGroupActivity.this, "Failed to join group: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}