package com.example.studentx;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.FirebaseDatabase;

public class AddLiveClassActivity extends AppCompatActivity {

    private EditText etClassId, etTitle, etTime, etPlatform, etLink, etImageUrl;
    private Button btnSave;
    private CheckBox cbIsLive;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_live_class);

        etClassId = findViewById(R.id.etClassId);
        etTitle = findViewById(R.id.etClassTitle);
        etTime = findViewById(R.id.etClassTime);
        etPlatform = findViewById(R.id.etPlatform);
        etLink = findViewById(R.id.etLink);
        etImageUrl = findViewById(R.id.etImageUrl);
        cbIsLive = findViewById(R.id.cbIsLive);
        btnSave = findViewById(R.id.btnAddLiveClass);
        progressBar = findViewById(R.id.progressBar);

        btnSave.setOnClickListener(v -> saveLiveClass());
    }

    private void saveLiveClass() {
        String classId = etClassId.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String platform = etPlatform.getText().toString().trim();
        String link = etLink.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();
        boolean isLive = cbIsLive.isChecked();

        if (TextUtils.isEmpty(classId) || TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Please enter Class ID and Title", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress and disable button
        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        LiveClass liveClass = new LiveClass(classId, title, time, platform, link, imageUrl, isLive);

        FirebaseDatabase.getInstance().getReference("LiveClasses")
                .child(classId)
                .setValue(liveClass)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Live class scheduled successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
