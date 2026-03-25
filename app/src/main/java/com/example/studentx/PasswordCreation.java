package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class PasswordCreation extends AppCompatActivity {

    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button createAccountButton;
    private FirebaseAuth firebaseAuth;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_creation);

        email = getIntent().getStringExtra("email");

        email = email.trim();

        // Check if email is null or empty
        if (email == null || email.isEmpty()) {
            showToast("Email is not valid. Please try again.");
            finish(); // Close the activity if email is invalid
            return;
        }

        initViews();
        setupFirebase();
        setupCreateAccountButton();
    }

    private void initViews() {
        passwordEditText = findViewById(R.id.passwordInput);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordInput);
        createAccountButton = findViewById(R.id.btnCreateAccount);
    }

    private void setupFirebase() {
        firebaseAuth = FirebaseAuth.getInstance();
    }

    private void setupCreateAccountButton() {
        createAccountButton.setOnClickListener(v -> {
            String password = passwordEditText.getText().toString().trim();
            String confirmPassword = confirmPasswordEditText.getText().toString().trim();

            if (password.isEmpty() || confirmPassword.isEmpty()) {
                showToast("Please fill in both password fields.");
                return;
            }

            if (password.equals(confirmPassword)) {
                createAccount(email, password);
            } else {
                showToast("Passwords do not match");
            }
        });
    }

    private void createAccount(String email, String password) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Account created successfully
                        Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();
                        // Optionally, you can redirect to another activity here
                    } else {
                        // Handle exceptions
                        showToast("Error: " + task.getException().getMessage());
                    }
                });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}