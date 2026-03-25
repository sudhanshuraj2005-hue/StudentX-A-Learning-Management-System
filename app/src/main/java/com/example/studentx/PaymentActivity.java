package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    private EditText etCardNumber, etExpiry, etCVV;
    private Button btnPayNow;
    private TextView tvPayment;
    private ProgressBar progressBar;


    // Student & Course info
    private String studentName, studentEmail, studentPhone, studentCollege, studentRoll;
    private String courseId, title, courseDomain, courseDuration, courseAddress, coursePrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Views
        etCardNumber = findViewById(R.id.etCardNumber);
        etExpiry = findViewById(R.id.etExpiry);
        etCVV = findViewById(R.id.etCVV);
        btnPayNow = findViewById(R.id.btnPayNow);
        tvPayment = findViewById(R.id.tvPayment);
        progressBar = findViewById(R.id.progressBar);
        progressBar = findViewById(R.id.progressBar);

        // ✅ Fetch data from Intent (use same keys as StudentDetailsActivity)
        Intent intent = getIntent();
        studentName   = intent.getStringExtra("studentName");
        studentEmail  = intent.getStringExtra("studentEmail");
        studentPhone  = intent.getStringExtra("studentPhone");
        studentCollege= intent.getStringExtra("college");
        studentRoll   = intent.getStringExtra("rollNo");

        courseId      = intent.getStringExtra("courseId");
        title   = intent.getStringExtra("title");
        courseDomain  = intent.getStringExtra("domain");
        courseDuration= intent.getStringExtra("duration");
        courseAddress = intent.getStringExtra("address");
        coursePrice   = intent.getStringExtra("price");

        btnPayNow.setOnClickListener(v -> processPayment());
    }

    private void processPayment() {
        String cardNumber = etCardNumber.getText().toString().trim().replace(" ", "");
        String expiry = etExpiry.getText().toString().trim();
        String cvv = etCVV.getText().toString().trim();

        // --- Validation ---
        if (TextUtils.isEmpty(cardNumber) || TextUtils.isEmpty(expiry) || TextUtils.isEmpty(cvv)) {
            tvPayment.setText("⚠ Please fill all payment fields.");
            return;
        }
        if (!TextUtils.isDigitsOnly(cardNumber) || cardNumber.length() < 12 || cardNumber.length() > 16) {
            tvPayment.setText("⚠ Invalid card number");
            return;
        }
        if (!TextUtils.isDigitsOnly(cvv) || cvv.length() < 3 || cvv.length() > 4) {
            tvPayment.setText("⚠ Invalid CVV");
            return;
        }
        if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            tvPayment.setText("⚠ Invalid expiry date (MM/YY)");
            return;
        }

        // --- Show ProgressBar and disable button ---
        progressBar.setVisibility(View.VISIBLE);
        btnPayNow.setEnabled(false);

        // --- Firebase Auth UID ---
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            btnPayNow.setEnabled(true);
            return;
        }
        String uid = user.getUid();

        // --- Format enrollment date ---
        String enrollmentDate = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(new Date());

        // --- Mask card ---
        String maskedCard = "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);

        // --- Create Enrollment object ---
        Enrollment enrollment = new Enrollment(
                courseId, title, courseDomain, courseDuration, coursePrice,
                uid, studentName, studentEmail, studentPhone, studentCollege,
                studentRoll, maskedCard, expiry, cvv, enrollmentDate
        );

        // --- Save enrollment in Firebase ---
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("enrolled")
                .child(uid);

        if (TextUtils.isEmpty(courseId)) {
            courseId = ref.push().getKey(); // fallback
        }

        ref.child(courseId).setValue(enrollment)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE); // hide progress
                    btnPayNow.setEnabled(true);

                    Toast.makeText(PaymentActivity.this, "Enrollment successful!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(PaymentActivity.this, EnrolledCourseActivity.class);
                    intent.putExtra("courseId", courseId);
                    intent.putExtra("courseTitle", title);
                    intent.putExtra("courseDomain", courseDomain);
                    intent.putExtra("courseDuration", courseDuration);
                    intent.putExtra("studentName", studentName);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnPayNow.setEnabled(true);
                    Toast.makeText(PaymentActivity.this, "Failed to save enrollment.", Toast.LENGTH_SHORT).show();
                });
    }

}
