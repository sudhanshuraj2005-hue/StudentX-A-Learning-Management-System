package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ApplyInternshipActivity extends AppCompatActivity {

    private EditText etName, etEmail, etAddress, etDomain, etCollege;
    private Button btnSubmit;
    private ProgressBar progressBar;

    private DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_apply_internship);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        etDomain = findViewById(R.id.etDomain);
        etCollege = findViewById(R.id.etCollege);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar); // Add this in your XML

        // Firebase reference
        databaseRef = FirebaseDatabase.getInstance().getReference("InternshipApplications");

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                submitApplication();
            }
        });
    }

    private void submitApplication() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String domain = etDomain.getText().toString().trim();
        String college = etCollege.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || address.isEmpty() || domain.isEmpty() || college.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE); // Show progress

        String id = databaseRef.push().getKey();
        InternshipApplication application = new InternshipApplication(name, email, address, domain, college);

        databaseRef.child(id).setValue(application)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE); // Hide progress
                    Toast.makeText(ApplyInternshipActivity.this, "Application submitted successfully!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE); // Hide progress
                    Toast.makeText(ApplyInternshipActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
