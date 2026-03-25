package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddAdminActivity extends AppCompatActivity {

    private EditText etName, etEmail, etRole;
    private Button btnAddAdmin;
    private DatabaseReference adminsRef;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_admin);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.role_top_bar));
        }

        etName = findViewById(R.id.etAdminName);
        etEmail = findViewById(R.id.etAdminEmail);
        etRole = findViewById(R.id.etAdminRole);
        btnAddAdmin = findViewById(R.id.btnAddAdmin);
        progressBar = findViewById(R.id.progressBar);

        adminsRef = FirebaseDatabase.getInstance().getReference("Admins");

        btnAddAdmin.setOnClickListener(v -> addAdmin());
    }

    private void addAdmin() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String role = etRole.getText().toString().trim();

        if(name.isEmpty() || email.isEmpty() || role.isEmpty()){
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        String key = adminsRef.push().getKey();
        Admin admin = new Admin(name, email, role);

        if(key != null){

            progressBar.setVisibility(View.VISIBLE);
            btnAddAdmin.setEnabled(false);

            adminsRef.child(key).setValue(admin)
                    .addOnSuccessListener(aVoid -> {
                        progressBar.setVisibility(View.GONE);
                        btnAddAdmin.setEnabled(true);

                        Toast.makeText(this, "Admin added successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Close activity
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnAddAdmin.setEnabled(true);

                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

}
