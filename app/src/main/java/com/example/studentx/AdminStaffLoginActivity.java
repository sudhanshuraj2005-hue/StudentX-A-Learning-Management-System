package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminStaffLoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private DatabaseReference staffRef;

    // SharedPreferences constants
    private static final String PREFS_NAME = "UserSession";
    private static final String KEY_ROLE = "role";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "name";
    private static final String KEY_VERIFIED = "verified_once"; // new flag

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ✅ Check if already logged in
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String role = prefs.getString(KEY_ROLE, null);
        boolean verified = prefs.getBoolean(KEY_VERIFIED, false);

        if ("admin_staff".equals(role)) {
            if (!verified) {
                // First-time verification
                startActivity(new Intent(AdminStaffLoginActivity.this, VerificationActivity.class));
            } else {
                // Already verified → go straight to dashboard
                startActivity(new Intent(AdminStaffLoginActivity.this, AdminStaffDashboardActivity.class));
            }
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_staff_login);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.login_top_bar));
        }

        staffRef = FirebaseDatabase.getInstance().getReference("AdminStaffProfiles");

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        TextView forgotPassword = findViewById(R.id.forgotPassword);
        TextView signupLink = findViewById(R.id.signupLink);
        TextView roleSelection = findViewById(R.id.roleSelection);

        // Switch role
        roleSelection.setOnClickListener(v -> {
            startActivity(new Intent(AdminStaffLoginActivity.this, RoleSelectionActivity.class));
            finish();
        });

        // Signup email intent
        signupLink.setOnClickListener(v -> sendEmail(
                "anshinfotech1@gmail.com",
                "New Account Request",
                "Dear Sir,\n\nMy name is [Your Name], and I would like to create a new account on your app. Kindly assist me with the process.\n\nThank you.\n[Your Name]"
        ));

        // Forgot password email intent
        forgotPassword.setOnClickListener(v -> sendEmail(
                "anshinfotech1@gmail.com",
                "Password Reset Request",
                "Dear Sir,\n\nMy name is [Your Name], and I have forgotten my password. Kindly assist me with the password reset process.\n\nThank you.\n[Your Name]"
        ));

        btnLogin.setOnClickListener(v -> loginStaff());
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

    private void loginStaff() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        staffRef.orderByChild("email").equalTo(email)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            boolean matched = false;
                            for (DataSnapshot staffSnap : snapshot.getChildren()) {
                                String dbPassword = staffSnap.child("password").getValue(String.class);
                                String staffName = staffSnap.child("name").getValue(String.class);

                                if (password.equals(dbPassword)) {
                                    matched = true;

                                    // ✅ Save session and reset verification flag
                                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                                    prefs.edit()
                                            .putString(KEY_ROLE, "admin_staff")
                                            .putString(KEY_EMAIL, email)
                                            .putString(KEY_NAME, staffName)
                                            .putBoolean(KEY_VERIFIED, false) // will verify next
                                            .apply();

                                    // Open VerificationActivity first
                                    startActivity(new Intent(AdminStaffLoginActivity.this, VerificationActivity.class));
                                    finish();
                                    break;
                                }
                            }
                            if (!matched) {
                                Toast.makeText(AdminStaffLoginActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(AdminStaffLoginActivity.this, "Staff not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(AdminStaffLoginActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
