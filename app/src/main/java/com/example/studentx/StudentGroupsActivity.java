package com.example.studentx;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class StudentGroupsActivity extends AppCompatActivity {

    private RecyclerView groupsRecyclerView;
    private GroupAdapter groupAdapter;
    private List<GroupModel> groupList;

    private FirebaseAuth auth;
    private DatabaseReference groupsRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students_groups);

        auth = FirebaseAuth.getInstance();
        groupsRef = FirebaseDatabase.getInstance().getReference("groups");
        currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in to view your groups.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        groupsRecyclerView = findViewById(R.id.groupsRecyclerView);
        groupsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        groupList = new ArrayList<>();
        groupAdapter = new GroupAdapter(this, groupList);
        groupsRecyclerView.setAdapter(groupAdapter);

        loadJoinedGroups();
    }

    private void loadJoinedGroups() {
        final String currentUid = currentUser.getUid();

        // 1. Query the '/groups' node where the 'members' child contains the current user's UID.
        // The key for this type of query is checking for the existence of the child node.
        groupsRef.orderByChild("members/" + currentUid)
                .equalTo(true) // We stored 'true' as the value for the membership node
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        groupList.clear();

                        if (snapshot.exists()) {
                            for (DataSnapshot groupSnapshot : snapshot.getChildren()) {
                                String groupId = groupSnapshot.getKey();
                                String name = groupSnapshot.child("name").getValue(String.class);
                                String createdBy = groupSnapshot.child("createdBy").getValue(String.class);

                                if (name != null && createdBy != null) {
                                    GroupModel group = new GroupModel(groupId, name, createdBy);
                                    groupList.add(group);
                                }
                            }
                        } else {
                            Toast.makeText(StudentGroupsActivity.this, "You have not joined any groups yet.", Toast.LENGTH_LONG).show();
                        }

                        groupAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(StudentGroupsActivity.this, "Failed to load groups: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}