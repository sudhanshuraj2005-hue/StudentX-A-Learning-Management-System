package com.example.studentx;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private SharedPreferences sharedPreferences;

    private static final String PREF_NAME = "AdminPrefs";
    private static final String KEY_EMAIL = "adminEmail";
    private static final String KEY_NAME = "userName";
    private static final String KEY_VERIFIED = "admin_verified_once";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // ✅ Auto-login if already verified
        boolean verified = sharedPreferences.getBoolean(KEY_VERIFIED, false);
        if (verified) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_login);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.login_top_bar));
        }

        // Initialize views
        etEmail = findViewById(R.id.etAdminEmail);
        etPassword = findViewById(R.id.etAdminPassword);
        btnLogin = findViewById(R.id.btnAdminLogin);
        TextView roleSelection = findViewById(R.id.roleSelection);

        // Navigate to role selection
        roleSelection.setOnClickListener(v -> {
            startActivity(new Intent(AdminLoginActivity.this, RoleSelectionActivity.class));
            finish();
        });

        // Login button click
        btnLogin.setOnClickListener(v -> loginAdmin());
    }

    private void loginAdmin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Input validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            etPassword.requestFocus();
            return;
        }

        // Show progress
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Logging in...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Firebase check
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Admins");
        ref.orderByChild("email").equalTo(email).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                progressDialog.dismiss();

                if (snapshot.exists()) {
                    boolean loginSuccess = false;
                    for (DataSnapshot adminSnap : snapshot.getChildren()) {
                        String dbPassword = adminSnap.child("password").getValue(String.class);
                        String adminName = adminSnap.child("name").getValue(String.class); // dynamic name
                        if (password.equals(dbPassword)) {
                            // Save email & name temporarily before verification
                            sharedPreferences.edit()
                                    .putString(KEY_EMAIL, email)
                                    .putString(KEY_NAME, adminName)
                                    .apply();

                            // Open AdminVerificationActivity (one-time verification)
                            startActivity(new Intent(AdminLoginActivity.this, AdminVerificationActivity.class));
                            finish();
                            loginSuccess = true;
                            break;
                        }
                    }
                    if (!loginSuccess) {
                        Toast.makeText(AdminLoginActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AdminLoginActivity.this, "Admin not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                progressDialog.dismiss();
                Toast.makeText(AdminLoginActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ✅ Logout method
    public static void logoutAdmin(AppCompatActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        prefs.edit().clear().apply();

        Intent intent = new Intent(activity, RoleSelectionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        activity.startActivity(intent);
        activity.finish();
    }

    // Logout confirmation dialog
    public void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes", (dialog, which) -> logoutAdmin(AdminLoginActivity.this))
                .setNegativeButton("No", null)
                .show();
    }
}
