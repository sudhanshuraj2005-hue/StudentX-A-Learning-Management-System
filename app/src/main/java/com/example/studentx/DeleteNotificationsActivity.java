package com.example.studentx;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DeleteNotificationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DeleteNotificationAdapter adapter;
    private List<Notification> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_notifications);

        recyclerView = findViewById(R.id.recyclerDeleteNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        notificationList = new ArrayList<>();
        adapter = new DeleteNotificationAdapter(this, notificationList);
        recyclerView.setAdapter(adapter);

        // Fetch notifications from Firebase
        FirebaseDatabase.getInstance()
                .getReference("Notifications")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        notificationList.clear(); // Clear old list
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Notification notification = ds.getValue(Notification.class);
                            if (notification != null) notificationList.add(notification);
                        }
                        adapter.notifyDataSetChanged(); // Refresh RecyclerView safely
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(DeleteNotificationsActivity.this,
                                "Failed to load notifications: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
