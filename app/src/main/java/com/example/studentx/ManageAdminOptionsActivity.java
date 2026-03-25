package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class ManageAdminOptionsActivity extends AppCompatActivity {

    private CardView btnViewAdmins, btnAddAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_admin_options);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Initialize CardViews
        btnViewAdmins = findViewById(R.id.btnViewAdmins);
        btnAddAdmin = findViewById(R.id.btnAddAdmin);


        // Set click listeners
        btnViewAdmins.setOnClickListener(v -> {
            // Navigate to ViewAdminsActivity
            Intent intent = new Intent(this, ViewAdminsActivity.class);
            startActivity(intent);
        });


        btnAddAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddAdminActivity.class);
            startActivity(intent);
        });


    }
}
