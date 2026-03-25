package com.example.studentx;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class NotificationActivity extends AppCompatActivity {

    private RecyclerView recyclerNotifications;
    private NotificationAdapter notificationAdapter;
    private ArrayList<Notification> notificationList;
    private Set<String> loadedNotificationIds = new HashSet<>();
    private boolean initialLoad = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        // Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.top_appbar));
        }

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbarNotification);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Notifications");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // RecyclerView setup
        recyclerNotifications = findViewById(R.id.recyclerNotifications);
        recyclerNotifications.setLayoutManager(new LinearLayoutManager(this));
        notificationList = new ArrayList<>();
        notificationAdapter = new NotificationAdapter(this, notificationList);
        recyclerNotifications.setAdapter(notificationAdapter);

        createNotificationChannel();
        fetchExistingNotifications();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String channelId = "studentx_notifications";
            CharSequence name = "StudentX Notifications";
            String description = "Channel for StudentX app notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(channelId, name, importance);
            channel.setDescription(description);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    private void fetchExistingNotifications() {
        FirebaseDatabase.getInstance().getReference("Notifications")
                .get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (DataSnapshot snapshot : task.getResult().getChildren()) {
                            Notification model = snapshot.getValue(Notification.class);
                            if (model != null && !loadedNotificationIds.contains(model.getId())) {
                                loadedNotificationIds.add(model.getId());
                                notificationList.add(model);
                            }
                        }
                        notificationAdapter.notifyDataSetChanged();
                        initialLoad = false;
                        attachListener();
                    }
                });
    }

    private void attachListener() {
        FirebaseDatabase.getInstance().getReference("Notifications")
                .addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                        Notification model = snapshot.getValue(Notification.class);
                        if (model != null && !loadedNotificationIds.contains(model.getId())) {
                            loadedNotificationIds.add(model.getId());
                            notificationList.add(model);
                            notificationAdapter.notifyItemInserted(notificationList.size() - 1);

                            // Only show system notification for new messages
                            if (!initialLoad) showSystemNotification(model);
                        }
                    }

                    @Override public void onChildChanged(DataSnapshot snapshot, String previousChildName) {}
                    @Override public void onChildRemoved(DataSnapshot snapshot) {}
                    @Override public void onChildMoved(DataSnapshot snapshot, String previousChildName) {}
                    @Override public void onCancelled(DatabaseError error) {}
                });
    }

    private void showSystemNotification(Notification model) {
        String channelId = "studentx_notifications";

        Intent intent = new Intent(this, NotificationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(model.getTitle())
                .setContentText(model.getMessage())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setDefaults(NotificationCompat.DEFAULT_ALL);

        NotificationManagerCompat.from(this).notify(model.getId().hashCode(), builder.build());
    }
}
