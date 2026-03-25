package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class NotificationHubActivity extends AppCompatActivity {

    private CardView cardCreateNotification, cardViewDelete,cardDeleteOnly;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications_options); // Make sure XML name matches

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.login_top_bar));
        }
        cardCreateNotification = findViewById(R.id.cardCreateNotification);
        cardViewDelete = findViewById(R.id.cardViewDelete);
        cardDeleteOnly = findViewById(R.id.cardDeleteOnly);

        // Set click listeners
        cardCreateNotification.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationHubActivity.this, NewNotificationActivity.class);
            startActivity(intent);
        });


        cardViewDelete.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationHubActivity.this, NotificationActivity.class);
            startActivity(intent);
        });

        cardDeleteOnly.setOnClickListener(v -> {
            Intent intent = new Intent(NotificationHubActivity.this, DeleteNotificationsActivity.class);
            startActivity(intent);
        });

    }
}
