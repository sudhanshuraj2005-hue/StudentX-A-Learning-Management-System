package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MentorLoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private DatabaseReference mentorRef;

    // SharedPreferences constants
    private static final String PREFS_NAME = "UserSession";
    private static final String KEY_ROLE = "role";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "name";
    private static final String KEY_VERIFIED = "verified_once";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Check session first
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String role = prefs.getString(KEY_ROLE, null);
        boolean verified = prefs.getBoolean(KEY_VERIFIED, false);

        if ("mentor".equals(role)) {
            if (!verified) {
                // First-time verification → go to Google Sign-In
                startActivity(new Intent(MentorLoginActivity.this, MentorVerificationActivity.class));
            } else {
                // Already verified → go to dashboard
                startActivity(new Intent(MentorLoginActivity.this, MentorHomeActivity.class));
            }
            finish();
            return;
        }

        setContentView(R.layout.activity_mentor_login);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.login_top_bar));
        }

        mentorRef = FirebaseDatabase.getInstance().getReference("MentorProfiles");

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        TextView tvSignUp = findViewById(R.id.tvSignUp);
        TextView roleSelection = findViewById(R.id.roleSelection);

        // Switch role
        roleSelection.setOnClickListener(v -> {
            startActivity(new Intent(MentorLoginActivity.this, RoleSelectionActivity.class));
            finish();
        });

        // Sign-up email
        tvSignUp.setOnClickListener(v -> sendEmail(
                "anshinfotech1@gmail.com",
                "New Account Request",
                "Dear Sir,\n\nMy name is [Your Name], and I would like to create a new account on your app. Kindly assist me with the process.\n\nThank you.\n[Your Name]"
        ));

        // Forgot password email
        tvForgotPassword.setOnClickListener(v -> sendEmail(
                "anshinfotech1@gmail.com",
                "Password Reset Request",
                "Dear Sir,\n\nMy name is [Your Name], and I have forgotten my password. Kindly assist me with the reset process.\n\nThank you.\n[Your Name]"
        ));

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter a valid email address", Toast.LENGTH_SHORT).show();
            } else {
                checkMentorLogin(email, password);
            }
        });
    }

    private void sendEmail(String recipient, String subject, String body) {
        try {
            String uriText = "mailto:" + Uri.encode(recipient) +
                    "?subject=" + Uri.encode(subject) +
                    "&body=" + Uri.encode(body);
            Uri uri = Uri.parse(uriText);

            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(uri);
            startActivity(Intent.createChooser(emailIntent, "Send email using:"));
        } catch (Exception e) {
            Toast.makeText(this, "No email client installed.", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkMentorLogin(String email, String password) {
        mentorRef.orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            boolean matched = false;
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                String dbPassword = ds.child("password").getValue(String.class);
                                String mentorName = ds.child("name").getValue(String.class);

                                if (password.equals(dbPassword)) {
                                    matched = true;

                                    // ✅ Save session and reset verification flag
                                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                                    prefs.edit()
                                            .putString(KEY_ROLE, "mentor")
                                            .putString(KEY_EMAIL, email)
                                            .putString(KEY_NAME, mentorName)
                                            .putBoolean(KEY_VERIFIED, false)
                                            .apply();

                                    // Redirect to verification step
                                    startActivity(new Intent(MentorLoginActivity.this, MentorVerificationActivity.class));
                                    finish();
                                    break;
                                }
                            }
                            if (!matched) {
                                Toast.makeText(MentorLoginActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(MentorLoginActivity.this, "Mentor not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                        Toast.makeText(MentorLoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
