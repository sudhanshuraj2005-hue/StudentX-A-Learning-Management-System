package com.example.studentx;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent; // Import Intent
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton; // Import FAB
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewMaterialsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MaterialAdapter adapter;
    private List<LearningResource> materialList;
    private DatabaseReference databaseRef;
    private Toolbar toolbar;
    private FloatingActionButton fabAddMaterial; // Declare FAB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_all_materials);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.mentor_main_color));
        }

        // 1. Setup Toolbar and Back Arrow (Up Button)
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // 2. Initialize FAB and set click listener
        fabAddMaterial = findViewById(R.id.fab_add_material);
        fabAddMaterial.setOnClickListener(v -> {
            // ACTION: Open the AllSubjectActivity when FAB is clicked
            Intent intent = new Intent(ViewMaterialsActivity.this, AddMaterialActivity.class);
            startActivity(intent);
        });

        // 3. Initialize RecyclerView
        recyclerView = findViewById(R.id.materials_recycler_view);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 4. Initialize list and adapter
        materialList = new ArrayList<>();
        adapter = new MaterialAdapter(this, materialList);
        recyclerView.setAdapter(adapter);

        // 5. Initialize Firebase
        databaseRef = FirebaseDatabase.getInstance().getReference("study_material");

        // 6. Fetch Data
        fetchMaterials();
    }

    // This method handles clicks on the Up button (the back arrow)
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Close this activity and return to the activity that launched it
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void fetchMaterials() {
        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                materialList.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                        LearningResource resource = postSnapshot.getValue(LearningResource.class);

                        if (resource != null) {
                            resource.setMaterialId(postSnapshot.getKey());
                            materialList.add(resource);
                        }
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(ViewMaterialsActivity.this, "No study materials found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewMaterialsActivity.this, "Failed to load materials: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}