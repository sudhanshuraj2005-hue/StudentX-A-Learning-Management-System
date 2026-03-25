package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class NewNotificationActivity extends AppCompatActivity {

    private EditText editTitle, editMessage, editReferenceId;
    private Spinner spinnerType;
    private Button btnSave;

    // Firebase
    private DatabaseReference notificationsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_notification);

        // Initialize views
        editTitle = findViewById(R.id.editTitle);
        editMessage = findViewById(R.id.editMessage);
        editReferenceId = findViewById(R.id.editReferenceId);
        spinnerType = findViewById(R.id.spinnerType);
        btnSave = findViewById(R.id.btnSaveNotification);

        // Firebase reference
        notificationsRef = FirebaseDatabase.getInstance().getReference("Notifications");

        // Spinner setup
        String[] types = {"assignment", "live_class", "announcement"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        // Save button click
        btnSave.setOnClickListener(v -> {
            String title = editTitle.getText().toString().trim();
            String message = editMessage.getText().toString().trim();
            String referenceId = editReferenceId.getText().toString().trim();
            String type = spinnerType.getSelectedItem().toString();

            if (title.isEmpty() || message.isEmpty()) {
                Toast.makeText(this, "Please fill in title and message", Toast.LENGTH_SHORT).show();
                return;
            }

            // Generate ID and timestamp
            String id = UUID.randomUUID().toString();
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

            // Create Notification object
            Notification notification = new Notification(id, title, message, timestamp, false, type, referenceId);

            // Save to Firebase
            notificationsRef.child(id).setValue(notification)
                    .addOnSuccessListener(aVoid -> {

                        // Success Toast
                        Toast.makeText(NewNotificationActivity.this, "Notification saved successfully!", Toast.LENGTH_LONG).show();

                        // 🔥 Navigate to Success Screen
                        Intent intent = new Intent(NewNotificationActivity.this, NotificationSuccess.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);

                        finish(); // Prevent going back to form
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(NewNotificationActivity.this, "Failed to save notification: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });
    }
}
