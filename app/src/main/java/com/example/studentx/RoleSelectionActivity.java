package com.example.studentx;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class RoleSelectionActivity extends AppCompatActivity {

    private MaterialCardView btnStudent, btnMentor, btnAdmin, btnAdminStaff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.role_top_bar));
        }


        btnStudent = findViewById(R.id.btnStudent);
        btnMentor = findViewById(R.id.btnMentor);
        btnAdmin = findViewById(R.id.btnAdmin);
        btnAdminStaff = findViewById(R.id.btnAdminStaff);

        // Student click
        btnStudent.setOnClickListener(v -> saveRoleAndGo("student", LoginActivity.class));

        // Mentor click
        btnMentor.setOnClickListener(v -> saveRoleAndGo("mentor", MentorLoginActivity.class));

        // Admin click
        btnAdmin.setOnClickListener(v -> saveRoleAndGo("admin", AdminLoginActivity.class));

        // Admin Staff click
        btnAdminStaff.setOnClickListener(v -> saveRoleAndGo("admin_staff", AdminStaffLoginActivity.class));
    }

    private void saveRoleAndGo(String role, Class<?> activityClass) {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        prefs.edit().putString("role", role).apply();

        Intent intent = new Intent(RoleSelectionActivity.this, activityClass);
        startActivity(intent);
        finish();
    }
}
