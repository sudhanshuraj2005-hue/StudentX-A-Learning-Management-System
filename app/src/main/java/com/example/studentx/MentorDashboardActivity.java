package com.example.studentx;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

public class MentorDashboardActivity extends AppCompatActivity {

    private CardView cardAddMaterial, cardViewMaterials;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study_material_options);

        // Initialize Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set title and title color
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Study Materials Section");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setTitleTextColor(Color.WHITE);

        // Change status bar color (Lollipop and above)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Initialize cards
        cardAddMaterial = findViewById(R.id.card_add_material);
        cardViewMaterials = findViewById(R.id.card_view_materials);

        // Set click listeners
        cardAddMaterial.setOnClickListener(v -> openAddMaterial());
        cardViewMaterials.setOnClickListener(v -> openViewMaterials());
    }

    private void openAddMaterial() {
        Intent intent = new Intent(MentorDashboardActivity.this, AddMaterialActivity.class);
        startActivity(intent);
    }

    private void openViewMaterials() {
        Intent intent = new Intent(MentorDashboardActivity.this, ViewMaterialsActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish(); // Handle back button
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
