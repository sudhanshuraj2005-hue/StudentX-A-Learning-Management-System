package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MentorViewTasksActivity extends AppCompatActivity {

    private RecyclerView recyclerViewTasks;
    private ArrayList<TaskModel> taskList;
    private TaskListAdapter taskListAdapter;
    private DatabaseReference tasksRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_mentor_tasks);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.mentor_main_color));
        }

        recyclerViewTasks = findViewById(R.id.recyclerViewTasks);
        recyclerViewTasks.setLayoutManager(new LinearLayoutManager(this));

        taskList = new ArrayList<>();
        taskListAdapter = new TaskListAdapter(taskList);
        recyclerViewTasks.setAdapter(taskListAdapter);

        // Firebase reference to all mentor tasks
        tasksRef = FirebaseDatabase.getInstance().getReference("MentorTasks");

        loadAllTasks();
    }

    private void loadAllTasks() {
        tasksRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                taskList.clear();

                // Loop through all mentors → all tasks
                for (DataSnapshot mentorSnapshot : snapshot.getChildren()) {
                    for (DataSnapshot taskSnapshot : mentorSnapshot.getChildren()) {
                        TaskModel task = taskSnapshot.getValue(TaskModel.class);
                        if (task != null) {
                            taskList.add(task);
                        }
                    }
                }

                taskListAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Optionally handle error
            }
        });
    }
}
