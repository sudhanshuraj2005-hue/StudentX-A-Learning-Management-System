package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AssignStaffTaskActivity extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private Spinner spinnerStaff;
    private EditText editTextTitle, editTextDesc;
    private Button btnAssignTask;

    private DatabaseReference staffRef, staffTasksRef;
    private List<String> staffDisplayList; // Name + Role for spinner
    private List<String> staffKeys;        // Firebase IDs

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_staff_task);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.top_appbar));
        }

        // Toolbar setup
        topAppBar = findViewById(R.id.topAppBarAssignStaffTask);
        topAppBar.setBackgroundColor(ContextCompat.getColor(this, R.color.top_appbar));
        topAppBar.setTitle("Assign Task");
        topAppBar.setTitleTextColor(ContextCompat.getColor(this, android.R.color.white));
        topAppBar.setNavigationOnClickListener(v -> finish());

        // Views
        spinnerStaff = findViewById(R.id.spinnerStaff);
        editTextTitle = findViewById(R.id.editTextTaskTitle);
        editTextDesc = findViewById(R.id.editTextTaskDesc);
        btnAssignTask = findViewById(R.id.btnAssignTask);

        // Firebase references
        staffRef = FirebaseDatabase.getInstance().getReference("StaffProfiles");
        staffTasksRef = FirebaseDatabase.getInstance().getReference("StaffTasks");

        staffDisplayList = new ArrayList<>();
        staffKeys = new ArrayList<>();

        loadStaff();

        btnAssignTask.setOnClickListener(v -> assignTask());
    }

    private void loadStaff() {
        staffRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                staffDisplayList.clear();
                staffKeys.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Staff staff = data.getValue(Staff.class);
                    if (staff != null) {
                        // Show name + role in spinner
                        String display = staff.getName() + " - " + staff.getRole();
                        staffDisplayList.add(display);
                        staffKeys.add(data.getKey());
                    }
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(AssignStaffTaskActivity.this,
                        android.R.layout.simple_spinner_item, staffDisplayList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerStaff.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AssignStaffTaskActivity.this, "Failed to load staff: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void assignTask() {
        int selectedIndex = spinnerStaff.getSelectedItemPosition();
        if (selectedIndex == -1 || staffKeys.isEmpty()) {
            Toast.makeText(this, "Please select a staff", Toast.LENGTH_SHORT).show();
            return;
        }

        String staffId = staffKeys.get(selectedIndex);
        String title = editTextTitle.getText().toString().trim();
        String desc = editTextDesc.getText().toString().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch staff details before saving task
        staffRef.child(staffId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Staff staff = snapshot.getValue(Staff.class);
                if (staff == null) {
                    Toast.makeText(AssignStaffTaskActivity.this, "Staff details not found", Toast.LENGTH_SHORT).show();
                    return;
                }

                String taskId = staffTasksRef.push().getKey();
                StaffTask task = new StaffTask(
                        taskId,
                        title,
                        desc,
                        staff.getName(),
                        staff.getRole()
                );

                staffTasksRef.child(staffId).child(taskId).setValue(task).addOnCompleteListener(task1 -> {
                    if (task1.isSuccessful()) {
                        Toast.makeText(AssignStaffTaskActivity.this, "Task assigned successfully!", Toast.LENGTH_SHORT).show();
                        editTextTitle.setText("");
                        editTextDesc.setText("");
                    } else {
                        Toast.makeText(AssignStaffTaskActivity.this, "Failed to assign task!", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AssignStaffTaskActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
