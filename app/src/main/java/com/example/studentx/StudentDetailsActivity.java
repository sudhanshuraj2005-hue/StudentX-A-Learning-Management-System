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

public class StudentDetailsActivity extends AppCompatActivity {

    EditText edtName, edtEmail, edtPhone, edtCollege, edtRollNo, edtCourse, edtDomain, edtAddress;
    Button btnProceed;
    Spinner spinnerCourseDuration;

    String courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details);

        // Initialize views
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        edtCollege = findViewById(R.id.edtCollege);
        edtRollNo = findViewById(R.id.edtRollNo);
        edtCourse = findViewById(R.id.edtCourse);
        edtDomain = findViewById(R.id.edtDomain);
        edtAddress = findViewById(R.id.edtAddress);
        btnProceed = findViewById(R.id.btnProceed);
        spinnerCourseDuration = findViewById(R.id.spinnerCourseDuration);

        // Status bar color for Lollipop+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        if (toolbar.getNavigationIcon() != null) {
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Setup course duration spinner
        String[] durations = {"Select Duration", "1 Month", "6 Weeks","2 Months", "3 Months", "6 Months"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, durations);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourseDuration.setAdapter(adapter);

        //  Get course info passed from CourseDetailActivity
        courseId = getIntent().getStringExtra("courseId");
        String courseTitle = getIntent().getStringExtra("title");
        String price = getIntent().getStringExtra("price");


        // Proceed button click
        btnProceed.setOnClickListener(v -> {
            if (!validateFields()) return;

            // Get values
            String name = edtName.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            String college = edtCollege.getText().toString().trim();
            String rollNo = edtRollNo.getText().toString().trim();
            String course = edtCourse.getText().toString().trim();
            String domain = edtDomain.getText().toString().trim();
            String address = edtAddress.getText().toString().trim();
            String duration = spinnerCourseDuration.getSelectedItem().toString();

            // Send details to PaymentActivity
            Intent intent = new Intent(StudentDetailsActivity.this, PaymentActivity.class);
            intent.putExtra("studentName", name);
            intent.putExtra("studentEmail", email);
            intent.putExtra("studentPhone", phone);
            intent.putExtra("college", college);
            intent.putExtra("rollNo", rollNo);
            intent.putExtra("course", course);
            intent.putExtra("domain", domain);
            intent.putExtra("address", address);
            intent.putExtra("duration", duration);
            intent.putExtra("title", courseTitle);
            intent.putExtra("price", price);
            intent.putExtra("courseId", courseId); // ✅ Pass courseId forward
            startActivity(intent);
        });
    }

    // Validation method
    private boolean validateFields() {
        if (edtName.getText().toString().trim().isEmpty() ||
                edtEmail.getText().toString().trim().isEmpty() ||
                edtPhone.getText().toString().trim().isEmpty() ||
                edtCollege.getText().toString().trim().isEmpty() ||
                edtRollNo.getText().toString().trim().isEmpty() ||
                edtCourse.getText().toString().trim().isEmpty() ||
                edtDomain.getText().toString().trim().isEmpty() ||
                edtAddress.getText().toString().trim().isEmpty() ||
                spinnerCourseDuration.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}
