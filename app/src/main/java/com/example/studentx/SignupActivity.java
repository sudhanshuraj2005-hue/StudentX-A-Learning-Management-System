package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SignupActivity extends AppCompatActivity {

    private EditText emailSignup, passwordSignup, cnfPasswordSignup;
    private Button btnRegister;
    private TextView loginRedirect;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.login_top_bar));
        }

        // Initialize Views
        emailSignup = findViewById(R.id.emailSignup);
        passwordSignup = findViewById(R.id.passwordSignup);
        cnfPasswordSignup = findViewById(R.id.cnfPasswordSignup);
        btnRegister = findViewById(R.id.btnRegister);
        loginRedirect = findViewById(R.id.loginRedirect);

        firebaseAuth = FirebaseAuth.getInstance();

        // Handle Register Button
        btnRegister.setOnClickListener(v -> registerUser());

        // Handle Redirect to Login
        loginRedirect.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {
        String email = emailSignup.getText().toString().trim();
        String password = passwordSignup.getText().toString().trim();
        String confirmPassword = cnfPasswordSignup.getText().toString().trim();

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

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // ✅ Sign out after account creation
                        firebaseAuth.signOut();

                        Toast.makeText(this, "Account created successfully. Please login.", Toast.LENGTH_SHORT).show();

                        // ✅ Redirect to login after signup
                        Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                        intent.putExtra("email", email);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Sign-Up Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
