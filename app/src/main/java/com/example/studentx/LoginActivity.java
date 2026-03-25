package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth firebaseAuth;
    private DatabaseReference studentRef;

    private TextView signupLink, forgotPassword;
    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.login_top_bar));
        }

        setContentView(R.layout.activity_login);
        initViews();

        firebaseAuth = FirebaseAuth.getInstance();
        studentRef = FirebaseDatabase.getInstance().getReference("Students");

        // Auto login if user already logged in
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            checkStudentProfile(currentUser.getUid(), false);
            return;
        }

        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            showLoading(true);
            firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        showLoading(false);
                        if (task.isSuccessful()) {
                            FirebaseUser user = firebaseAuth.getCurrentUser();
                            if (user != null) {
                                // ✅ This part is only reached when tapping the login button
                                checkStudentProfile(user.getUid(), true);
                            }
                        } else {
                            Toast.makeText(this, "Login failed: " +
                                    task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });


        String passedEmail = getIntent().getStringExtra("email");
        if (passedEmail != null) {
            emailEditText.setText(passedEmail);
        }

        setupSignupLink();
        setupForgotPassword();
        setupLoginButton();
    }

    // Initialize all views
    private void initViews() {
        signupLink = findViewById(R.id.signupLink);
        forgotPassword = findViewById(R.id.forgotPassword);
        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
    }

    // Login button logic
    private void setupLoginButton() {
        loginButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            showLoading(true);
            firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        showLoading(false);
                        if (task.isSuccessful()) {
                            FirebaseUser user = firebaseAuth.getCurrentUser();
                            if (user != null) {
                                // ✅ Manual login → allow StudentInfoActivity if profile missing
                                checkStudentProfile(user.getUid(), true);
                            }
                        } else {
                            Toast.makeText(this, "Login failed: " +
                                    task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    // Check if student profile exists in Firebase
    private void checkStudentProfile(String uid, boolean isManualLogin) {
        showLoading(true);
        studentRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                showLoading(false);
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String course = snapshot.child("course").getValue(String.class);

                    if (name != null && !name.isEmpty() && course != null && !course.isEmpty()) {
                        // ✅ Profile complete → go to MainActivity
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        // ❌ Profile incomplete
                        if (isManualLogin) {
                            // Only allow StudentInfoActivity if clicked login
                            startActivity(new Intent(LoginActivity.this, StudentInfoActivity.class));
                            finish();
                        } else {
                            // Auto login → stay on login screen
                            firebaseAuth.signOut();
                        }
                    }
                } else {
                    // ❌ No profile in Students node
                    if (isManualLogin) {
                        startActivity(new Intent(LoginActivity.this, StudentInfoActivity.class));
                        finish();
                    } else {
                        firebaseAuth.signOut(); // stay on login screen
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSignupLink() {
        signupLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignupChoiceActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void setupForgotPassword() {
        forgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RoleSelectionActivity.class);
            startActivity(intent);
            finish();
        });
    }

    // Show or hide loading state
    private void showLoading(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }
        if (loginButton != null) {
            loginButton.setEnabled(!isLoading);
        }
    }
}
