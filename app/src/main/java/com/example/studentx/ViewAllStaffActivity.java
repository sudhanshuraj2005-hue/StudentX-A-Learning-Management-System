package com.example.studentx;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewAllStaffActivity extends AppCompatActivity {

    private MaterialToolbar topAppBarStaff;
    private RecyclerView recyclerViewStaff;
    private StaffAdapter staffAdapter;
    private List<Staff> staffList;
    private DatabaseReference staffRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_all_staff);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar
        topAppBarStaff = findViewById(R.id.topAppBarStaff);
        topAppBarStaff.setTitle("Available Staff");
        topAppBarStaff.setBackgroundColor(getResources().getColor(R.color.top_appbar));
        topAppBarStaff.setTitleTextColor(Color.WHITE);
        topAppBarStaff.setNavigationOnClickListener(v -> finish());

        // RecyclerView
        recyclerViewStaff = findViewById(R.id.recyclerViewStaff);
        recyclerViewStaff.setLayoutManager(new LinearLayoutManager(this));

        // Firebase reference
        staffRef = FirebaseDatabase.getInstance().getReference("StaffProfiles");

        // Initialize list and adapter
        staffList = new ArrayList<>();
        staffAdapter = new StaffAdapter(this, staffList, staffRef);
        recyclerViewStaff.setAdapter(staffAdapter);

        // Fetch staff from Firebase
        fetchStaffFromFirebase();
    }

    private void fetchStaffFromFirebase() {
        staffRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                staffList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Staff staff = data.getValue(Staff.class);
                    if (staff != null) {
                        staff.setId(data.getKey()); // Save the Firebase key as ID
                        staffList.add(staff);
                    }
                }

                if (staffList.isEmpty()) {
                    Toast.makeText(ViewAllStaffActivity.this, "No staff available", Toast.LENGTH_SHORT).show();
                }

                staffAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewAllStaffActivity.this,
                        "Failed to load staff: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
