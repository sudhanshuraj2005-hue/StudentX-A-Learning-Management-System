package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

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
import java.util.List;

public class DeleteAssignmentActivity extends AppCompatActivity {

    private RecyclerView rvDeleteAssignments;
    private List<AssignmentModel> assignmentList;
    private DeleteAssignmentsAdapter adapter;

    private DatabaseReference assignmentRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_assignment);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        rvDeleteAssignments = findViewById(R.id.rvDeleteAssignments);
        rvDeleteAssignments.setLayoutManager(new LinearLayoutManager(this));

        assignmentList = new ArrayList<>();
        adapter = new DeleteAssignmentsAdapter(this, assignmentList);
        rvDeleteAssignments.setAdapter(adapter);

        assignmentRef = FirebaseDatabase.getInstance().getReference("Assignments");
        loadAssignments();
    }

    private void loadAssignments() {
        assignmentRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                assignmentList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    AssignmentModel assignment = ds.getValue(AssignmentModel.class);
                    if (assignment != null) {
                        assignmentList.add(assignment);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DeleteAssignmentActivity.this, "Failed to load assignments", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
