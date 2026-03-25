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

public class ViewTasksActivity extends AppCompatActivity {

    private RecyclerView recyclerViewTasks;
    private TaskAdapter taskAdapter;
    private List<MentorTask> taskList;
    private DatabaseReference tasksRef;
    private MaterialToolbar topAppBarViewTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_tasks);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.top_appbar));
        }

        topAppBarViewTasks = findViewById(R.id.topAppBarViewTasks);
        topAppBarViewTasks.setBackgroundColor(ContextCompat.getColor(this, R.color.top_appbar));
        topAppBarViewTasks.setTitle("Available Tasks");
        topAppBarViewTasks.setTitleTextColor(ContextCompat.getColor(this, android.R.color.white));
        topAppBarViewTasks.setNavigationOnClickListener(v -> finish());

        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));

        taskList = new ArrayList<>();

        taskAdapter = new TaskAdapter(this, taskList, new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onEdit(MentorTask task) {
                showEditDialog(task);
            }

            @Override
            public void onDelete(MentorTask task) {
                confirmDeleteTask(task);
            }
        });

        recyclerViewTasks.setAdapter(taskAdapter);

        tasksRef = FirebaseDatabase.getInstance().getReference("MentorTasks");

        fetchAllTasks();
    }

    private void fetchAllTasks() {
        tasksRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();

                for (DataSnapshot mentorSnap : snapshot.getChildren()) {
                    for (DataSnapshot taskSnap : mentorSnap.getChildren()) {
                        MentorTask task = taskSnap.getValue(MentorTask.class);
                        if (task != null) {
                            taskList.add(task);
                        }
                    }
                }

                if (taskList.isEmpty()) {
                    Toast.makeText(ViewTasksActivity.this, "No tasks available", Toast.LENGTH_SHORT).show();
                }

                taskAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewTasksActivity.this, "Failed to load tasks: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeleteTask(MentorTask task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Yes", (dialog, which) -> deleteTask(task))
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteTask(MentorTask task) {
        tasksRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;

                for (DataSnapshot mentorSnap : snapshot.getChildren()) {
                    for (DataSnapshot taskSnap : mentorSnap.getChildren()) {
                        MentorTask t = taskSnap.getValue(MentorTask.class);

                        String tTitle = t != null && t.getTitle() != null ? t.getTitle().trim() : "";
                        String tMentor = t != null && t.getMentorName() != null ? t.getMentorName().trim() : "";
                        String taskTitle = task.getTitle() != null ? task.getTitle().trim() : "";
                        String taskMentor = task.getMentorName() != null ? task.getMentorName().trim() : "";

                        if (t != null && tTitle.equals(taskTitle) && tMentor.equals(taskMentor)) {
                            taskSnap.getRef().removeValue()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(ViewTasksActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                                        taskAdapter.removeTask(task); // update UI immediately
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(ViewTasksActivity.this, "Failed to delete task: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                            found = true;
                            break;
                        }
                    }
                    if (found) break;
                }

                if (!found) {
                    Toast.makeText(ViewTasksActivity.this, "Task not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewTasksActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditDialog(MentorTask task) {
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

    private void updateTaskInFirebase(MentorTask task, String newTitle, String newDesc) {
        tasksRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean found = false;

                for (DataSnapshot mentorSnap : snapshot.getChildren()) {
                    for (DataSnapshot taskSnap : mentorSnap.getChildren()) {
                        MentorTask t = taskSnap.getValue(MentorTask.class);

                        String tTitle = t != null && t.getTitle() != null ? t.getTitle().trim() : "";
                        String tMentor = t != null && t.getMentorName() != null ? t.getMentorName().trim() : "";
                        String taskTitle = task.getTitle() != null ? task.getTitle().trim() : "";
                        String taskMentor = task.getMentorName() != null ? task.getMentorName().trim() : "";

                        if (t != null && tTitle.equals(taskTitle) && tMentor.equals(taskMentor)) {
                            taskSnap.getRef().child("title").setValue(newTitle);
                            taskSnap.getRef().child("description").setValue(newDesc);

                            // Update Adapter immediately
                            MentorTask updatedTask = new MentorTask();
                            updatedTask.setMentorName(task.getMentorName());
                            updatedTask.setMentorRole(task.getMentorRole());
                            updatedTask.setTitle(newTitle);
                            updatedTask.setDescription(newDesc);

                            taskAdapter.updateTask(task, updatedTask);

                            Toast.makeText(ViewTasksActivity.this, "Task updated", Toast.LENGTH_SHORT).show();
                            found = true;
                            break;
                        }
                    }
                    if (found) break;
                }

                if (!found) {
                    Toast.makeText(ViewTasksActivity.this, "Task not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewTasksActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
