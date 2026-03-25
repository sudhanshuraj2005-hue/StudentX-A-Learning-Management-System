package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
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

public class ViewStaffTasksActivity extends AppCompatActivity {

    private RecyclerView recyclerViewStaffTasks;
    private StaffTaskAdapter staffTaskAdapter;
    private List<StaffTask> staffTaskList;
    private DatabaseReference staffTasksRef;
    private MaterialToolbar topAppBarViewStaffTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_staff_tasks);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.top_appbar));
        }

        topAppBarViewStaffTasks = findViewById(R.id.topAppBarViewStaffTasks);
        topAppBarViewStaffTasks.setBackgroundColor(ContextCompat.getColor(this, R.color.top_appbar));
        topAppBarViewStaffTasks.setTitle("Staff Tasks");
        topAppBarViewStaffTasks.setTitleTextColor(ContextCompat.getColor(this, android.R.color.white));
        topAppBarViewStaffTasks.setNavigationOnClickListener(v -> finish());

        recyclerViewStaffTasks = findViewById(R.id.recyclerViewStaffTasks);
        recyclerViewStaffTasks.setLayoutManager(new LinearLayoutManager(this));

        staffTaskList = new ArrayList<>();
        staffTaskAdapter = new StaffTaskAdapter(this, staffTaskList, new StaffTaskAdapter.OnTaskActionListener() {
            @Override
            public void onEdit(StaffTask task) {
                showEditDialog(task);
            }

            @Override
            public void onDelete(StaffTask task) {
                confirmDeleteTask(task);
            }
        });
        recyclerViewStaffTasks.setAdapter(staffTaskAdapter);

        staffTasksRef = FirebaseDatabase.getInstance().getReference("StaffTasks");

        fetchAllStaffTasks();
    }

    private void fetchAllStaffTasks() {
        staffTasksRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                staffTaskList.clear();

                for (DataSnapshot staffSnap : snapshot.getChildren()) {
                    for (DataSnapshot taskSnap : staffSnap.getChildren()) {
                        StaffTask task = taskSnap.getValue(StaffTask.class);
                        if (task != null) {
                            staffTaskList.add(task);
                        }
                    }
                }

                if (staffTaskList.isEmpty()) {
                    Toast.makeText(ViewStaffTasksActivity.this, "No tasks available", Toast.LENGTH_SHORT).show();
                }

                staffTaskAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewStaffTasksActivity.this, "Failed to load tasks: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeleteTask(StaffTask task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Yes", (dialog, which) -> deleteTask(task))
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteTask(StaffTask task) {
        staffTasksRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;

                for (DataSnapshot staffSnap : snapshot.getChildren()) {
                    for (DataSnapshot taskSnap : staffSnap.getChildren()) {
                        StaffTask t = taskSnap.getValue(StaffTask.class);

                        String tTitle = t != null && t.getTitle() != null ? t.getTitle().trim() : "";
                        String tStaff = t != null && t.getStaffName() != null ? t.getStaffName().trim() : "";
                        String taskTitle = task.getTitle() != null ? task.getTitle().trim() : "";
                        String taskStaff = task.getStaffName() != null ? task.getStaffName().trim() : "";

                        if (t != null && tTitle.equals(taskTitle) && tStaff.equals(taskStaff)) {
                            taskSnap.getRef().removeValue()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(ViewStaffTasksActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                                        staffTaskAdapter.removeTask(task);
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(ViewStaffTasksActivity.this, "Failed to delete task: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                            found = true;
                            break;
                        }
                    }
                    if (found) break;
                }

                if (!found) {
                    Toast.makeText(ViewStaffTasksActivity.this, "Task not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewStaffTasksActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditDialog(StaffTask task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Task");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 20, 30, 10);

        EditText editTitle = new EditText(this);
        editTitle.setHint("Title");
        editTitle.setText(task.getTitle());
        layout.addView(editTitle);

        EditText editDesc = new EditText(this);
        editDesc.setHint("Description");
        editDesc.setText(task.getDescription());
        layout.addView(editDesc);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newTitle = editTitle.getText().toString().trim();
            String newDesc = editDesc.getText().toString().trim();
            if (!newTitle.isEmpty() && !newDesc.isEmpty()) {
                updateTaskInFirebase(task, newTitle, newDesc);
            } else {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateTaskInFirebase(StaffTask task, String newTitle, String newDesc) {
        staffTasksRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;

                for (DataSnapshot staffSnap : snapshot.getChildren()) {
                    for (DataSnapshot taskSnap : staffSnap.getChildren()) {
                        StaffTask t = taskSnap.getValue(StaffTask.class);

                        String tTitle = t != null && t.getTitle() != null ? t.getTitle().trim() : "";
                        String tStaff = t != null && t.getStaffName() != null ? t.getStaffName().trim() : "";
                        String taskTitle = task.getTitle() != null ? task.getTitle().trim() : "";
                        String taskStaff = task.getStaffName() != null ? task.getStaffName().trim() : "";

                        if (t != null && tTitle.equals(taskTitle) && tStaff.equals(taskStaff)) {
                            taskSnap.getRef().child("title").setValue(newTitle);
                            taskSnap.getRef().child("description").setValue(newDesc);

                            StaffTask updatedTask = new StaffTask();
                            updatedTask.setStaffName(task.getStaffName());
                            updatedTask.setStaffRole(task.getStaffRole());
                            updatedTask.setTitle(newTitle);
                            updatedTask.setDescription(newDesc);

                            staffTaskAdapter.updateTask(task, updatedTask);

                            Toast.makeText(ViewStaffTasksActivity.this, "Task updated", Toast.LENGTH_SHORT).show();
                            found = true;
                            break;
                        }
                    }
                    if (found) break;
                }

                if (!found) {
                    Toast.makeText(ViewStaffTasksActivity.this, "Task not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewStaffTasksActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
