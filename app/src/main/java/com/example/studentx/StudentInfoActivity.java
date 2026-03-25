package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class StudentInfoActivity extends AppCompatActivity {

    private EditText etStudentId, etName, etEmail, etPhone, etCourse, etYear, etInstitute, etAddress;
    private Button btnSave;

    private FirebaseAuth mAuth;
    private DatabaseReference studentsRef;
    private ProgressBar progressBar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_info);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.role_top_bar));
        }

        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        // Firebase
        mAuth = FirebaseAuth.getInstance();
        studentsRef = FirebaseDatabase.getInstance().getReference("Students");

        // UI
        etStudentId = findViewById(R.id.etStudentId);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etCourse = findViewById(R.id.etCourse);
        etYear = findViewById(R.id.etYear);
        etInstitute = findViewById(R.id.etInstitute);
        etAddress = findViewById(R.id.etAddress);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);


        btnSave.setOnClickListener(v -> saveStudentInfo());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // ✅ Back to Role Selection Activity
            startActivity(new Intent(StudentInfoActivity.this, RoleSelectionActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void saveStudentInfo() {
        String studentId = etStudentId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String year = etYear.getText().toString().trim();
        String institute = etInstitute.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        // Basic validation
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(course)) {
            Toast.makeText(this, "Name and Course are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();

        HashMap<String, Object> studentData = new HashMap<>();
        studentData.put("studentId", studentId);
        studentData.put("name", name);
        studentData.put("email", email);
        studentData.put("phone", phone);
        studentData.put("course", course);
        studentData.put("year", year);
        studentData.put("institute", institute);
        studentData.put("address", address);

        // ✅ Show progress and disable button
        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        studentsRef.child(uid).setValue(studentData)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);

                    Toast.makeText(StudentInfoActivity.this, "Profile saved successfully!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(StudentInfoActivity.this, MainActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);

                    Toast.makeText(StudentInfoActivity.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

}
