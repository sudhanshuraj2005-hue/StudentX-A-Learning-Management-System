package com.example.studentx;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.appbar.MaterialToolbar;

public class ManageStaffActivity extends AppCompatActivity {

    private MaterialToolbar topAppBarStaff;
    private CardView cardViewAllStaff, cardAddStaff, cardEditDeleteStaff, cardAssignTaskStaff, cardViewAssignedTasksStaff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_staff);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar
        topAppBarStaff = findViewById(R.id.topAppBarStaff);
        topAppBarStaff.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        topAppBarStaff.setTitle("Manage Staff");
        topAppBarStaff.setTitleTextColor(Color.WHITE);
        topAppBarStaff.setNavigationOnClickListener(v -> finish());

        // Cards
        cardViewAllStaff = findViewById(R.id.cardViewAllStaff);
        cardAddStaff = findViewById(R.id.cardAddStaff);
        cardEditDeleteStaff = findViewById(R.id.cardEditDeleteStaff);
        cardAssignTaskStaff = findViewById(R.id.cardAssignTaskStaff);
        cardViewAssignedTasksStaff = findViewById(R.id.cardViewAssignedTasksStaff);

        // Card click listeners with Toasts
        cardViewAllStaff.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewAllStaffActivity.class));
        });
        cardAddStaff.setOnClickListener(v -> {
                    startActivity(new Intent(this, AddStaffActivity.class));
                });

        cardEditDeleteStaff.setOnClickListener(v ->{
            startActivity(new Intent(this, ViewAllStaffActivity.class));
                });
        cardAssignTaskStaff.setOnClickListener(v ->{
            startActivity(new Intent(this, AssignStaffTaskActivity.class));
                });

        cardViewAssignedTasksStaff.setOnClickListener(v ->{
            startActivity(new Intent(this, ViewStaffTasksActivity.class));
        });
    }
}
