package com.example.studentx;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddStaffActivity extends AppCompatActivity {

    private EditText etID, etName, etEmail, etRole, etPassword;
    private MaterialToolbar topAppBarAddStaff;
    private Button btnAddStaff;
    private ProgressBar progressBar; // Added
    private DatabaseReference staffRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_staff);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar
        topAppBarAddStaff = findViewById(R.id.topAppBarAddStaff);
        topAppBarAddStaff.setTitle("Add New Staff");
        topAppBarAddStaff.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        topAppBarAddStaff.setTitleTextColor(Color.WHITE);
        topAppBarAddStaff.setNavigationOnClickListener(v -> finish());

        // Initialize views
        etID = findViewById(R.id.etStaffID);
        etName = findViewById(R.id.etStaffName);
        etEmail = findViewById(R.id.etStaffEmail);
        etRole = findViewById(R.id.etStaffRole);
        etPassword = findViewById(R.id.etStaffPassword);
        btnAddStaff = findViewById(R.id.btnAddStaff);
        progressBar = findViewById(R.id.progressBar); // Add progress bar in XML

        // Firebase reference
        staffRef = FirebaseDatabase.getInstance().getReference("StaffProfiles");

        btnAddStaff.setOnClickListener(v -> addNewStaff());
    }

    private void addNewStaff() {
        String id = etID.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String role = etRole.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty() || email.isEmpty() || role.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress and disable button
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnAddStaff.setEnabled(false);

        String staffKey = staffRef.push().getKey();
        Staff staff = new Staff(id, name, role, email, password);

        if (staffKey != null) {
            staffRef.child(staffKey).setValue(staff).addOnCompleteListener(task -> {
                progressBar.setVisibility(android.view.View.GONE);
                btnAddStaff.setEnabled(true);

                if (task.isSuccessful()) {
                    Toast.makeText(this, "Staff added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add staff", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
