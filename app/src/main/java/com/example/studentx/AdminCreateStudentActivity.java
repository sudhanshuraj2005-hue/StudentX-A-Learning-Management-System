package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AdminCreateStudentActivity extends AppCompatActivity {

    private EditText emailStudent, passwordStudent, cnfPasswordStudent;
    private Button btnCreateStudent;
    private ProgressBar progressBar; // Added
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_create_student);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Initialize views
        emailStudent = findViewById(R.id.emailStudent);
        passwordStudent = findViewById(R.id.passwordStudent);
        cnfPasswordStudent = findViewById(R.id.cnfPasswordStudent);
        btnCreateStudent = findViewById(R.id.btnCreateStudent);
        progressBar = findViewById(R.id.progressBar); // Make sure to add in XML

        firebaseAuth = FirebaseAuth.getInstance();

        btnCreateStudent.setOnClickListener(v -> createStudentAccount());
    }

    private void createStudentAccount() {
        String email = emailStudent.getText().toString().trim();
        String password = passwordStudent.getText().toString().trim();
        String confirmPassword = cnfPasswordStudent.getText().toString().trim();

        // Validation
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress and disable button
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnCreateStudent.setEnabled(false);

        // Create student account in Firebase Authentication
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(android.view.View.GONE);
                    btnCreateStudent.setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            String uid = user.getUid(); // ✅ get UID

                            Toast.makeText(this, "Student account created!", Toast.LENGTH_SHORT).show();

                            // Sign out admin to stay logged in correctly
                            firebaseAuth.signOut();

                            // Redirect to AddNewStudentActivity with UID + email
                            Intent intent = new Intent(AdminCreateStudentActivity.this, AddNewStudentActivity.class);
                            intent.putExtra("uid", uid);
                            intent.putExtra("email", email);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                        }
                    } else {
                        Toast.makeText(this, "Sign-Up Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
