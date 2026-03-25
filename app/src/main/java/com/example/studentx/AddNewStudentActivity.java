package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class AddNewStudentActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPhone, edtCollege, edtRollNo;
    private EditText edtCourseId, edtCourse, edtDomain, edtPrice;
    private EditText edtPaidAmount, edtDueAmount;
    private Spinner spinnerCourseDuration;
    private Button btnProceed;

    private String uid;

    private FirebaseAuth firebaseAuth;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_enrollment);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("enrolled");

        uid = getIntent().getStringExtra("uid");
        if (uid == null) {
            Toast.makeText(this, "Invalid UID! Cannot proceed.", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Link views
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtCollege = findViewById(R.id.edtCollege);
        edtRollNo = findViewById(R.id.edtRollNo);
        edtCourseId = findViewById(R.id.edtCourseId);
        edtCourse = findViewById(R.id.edtCourse);
        edtDomain = findViewById(R.id.edtDomain);
        edtPrice = findViewById(R.id.edtPrice);
        edtPaidAmount = findViewById(R.id.edtPaidAmount);
        edtDueAmount = findViewById(R.id.edtDueAmount);
        spinnerCourseDuration = findViewById(R.id.spinnerCourseDuration);
        btnProceed = findViewById(R.id.btnProceed);


        // Spinner
        String[] durations = {"1 Month", "3 Months", "6 Months", "1 Year"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, durations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourseDuration.setAdapter(adapter);

        btnProceed.setOnClickListener(v -> saveStudentData());
    }

    private void saveStudentData() {
        String name = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();
        String college = edtCollege.getText().toString().trim();
        String roll = edtRollNo.getText().toString().trim();
        String courseId = edtCourseId.getText().toString().trim();
        String courseTitle = edtCourse.getText().toString().trim();
        String domain = edtDomain.getText().toString().trim();
        String price = edtPrice.getText().toString().trim();
        String duration = spinnerCourseDuration.getSelectedItem().toString();
        String paidStr = edtPaidAmount.getText().toString().trim();
        String dueStr = edtDueAmount.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || college.isEmpty() || roll.isEmpty()
                || courseId.isEmpty() || courseTitle.isEmpty() || domain.isEmpty() || price.isEmpty()
                || paidStr.isEmpty() || dueStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double paidAmount, dueAmount;
        try {
            paidAmount = Double.parseDouble(paidStr);
            dueAmount = Double.parseDouble(dueStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number for Paid or Due Amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Example: generate receipt number
        String receiptNo = "RCPT" + new Random().nextInt(100000);

        // Enrollment map
        Map<String, Object> enrollmentMap = new HashMap<>();
        enrollmentMap.put("studentId", uid);
        enrollmentMap.put("studentName", name);
        enrollmentMap.put("studentEmail", email);
        enrollmentMap.put("studentPhone", phone);
        enrollmentMap.put("studentCollege", college);
        enrollmentMap.put("studentRoll", roll);
        enrollmentMap.put("courseId", courseId);
        enrollmentMap.put("courseTitle", courseTitle);
        enrollmentMap.put("courseDomain", domain);
        enrollmentMap.put("coursePrice", price);
        enrollmentMap.put("courseDuration", duration);
        enrollmentMap.put("enrollmentDate", String.valueOf(System.currentTimeMillis()));
        enrollmentMap.put("receiptNo", receiptNo);
        enrollmentMap.put("paidAmount", paidStr);
        enrollmentMap.put("dueAmount", dueStr);

        dbRef.child(uid).child(courseId).setValue(enrollmentMap)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(AddNewStudentActivity.this,
                                "Student enrolled successfully!", Toast.LENGTH_SHORT).show();

                        Enrollment enrollment = new Enrollment(
                                courseId, courseTitle, domain, duration, price,
                                uid, name, email, phone, college, roll,
                                receiptNo, paidStr, dueStr,
                                String.valueOf(System.currentTimeMillis())
                        );

                        Intent intent = new Intent(AddNewStudentActivity.this, OfflineEnrolledActivity.class);
                        intent.putExtra("enrollment", enrollment);
                        intent.putExtra("receiptNo", receiptNo);
                        intent.putExtra("paidAmount", paidStr);
                        intent.putExtra("dueAmount", dueStr);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(AddNewStudentActivity.this,
                                "Failed to save: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
