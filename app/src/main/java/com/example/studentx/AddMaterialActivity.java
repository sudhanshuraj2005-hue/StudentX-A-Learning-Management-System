package com.example.studentx;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import android.view.View;
import android.text.TextUtils;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class AddMaterialActivity extends AppCompatActivity {

    EditText etTitle, etDescription, etSubject, etCourseId;
    Button btnUploadFile, btnSaveMaterial;
    TextView tvFileName;
    ProgressBar progressBar;

    DatabaseReference dbRef;
    private static final int PICK_PDF_REQUEST = 1001;
    private String pdfUrl = "";
    private String selectedFileName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_material);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.mentor_main_color));
        }

        // Initialize views
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etSubject = findViewById(R.id.etSubject);
        etCourseId = findViewById(R.id.etSubjectId);
        btnUploadFile = findViewById(R.id.btnUploadFile);
        btnSaveMaterial = findViewById(R.id.btnSaveMaterial);
        tvFileName = findViewById(R.id.tvFileName);
        progressBar = findViewById(R.id.progressBar); // Add progress bar in XML

        // Firebase reference
        dbRef = FirebaseDatabase.getInstance().getReference("study_material");

        btnUploadFile.setOnClickListener(v -> openDrivePicker());
        btnSaveMaterial.setOnClickListener(v -> saveMaterial());
    }

    private void openDrivePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        startActivityForResult(intent, PICK_PDF_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_PDF_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                pdfUrl = uri.toString();
                selectedFileName = getFileNameFromUri(uri);
                tvFileName.setText(selectedFileName);
                Toast.makeText(this, "Selected: " + selectedFileName, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = "Unknown.pdf";
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex);
            }
            cursor.close();
        }
        return fileName;
    }

    private void saveMaterial() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String courseId = etCourseId.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc) ||
                TextUtils.isEmpty(subject) || TextUtils.isEmpty(courseId) ||
                TextUtils.isEmpty(pdfUrl)) {
            Toast.makeText(this, "Please fill all fields and select a PDF", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress and disable save button
        progressBar.setVisibility(View.VISIBLE);
        btnSaveMaterial.setEnabled(false);

        String materialId = dbRef.push().getKey();
        String uploadDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        HashMap<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("description", desc);
        map.put("subject", subject);
        map.put("courseId", courseId);
        map.put("pdfUrl", pdfUrl);
        map.put("fileName", selectedFileName);
        map.put("uploadDate", uploadDate);

        dbRef.child(materialId).setValue(map)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    btnSaveMaterial.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Study material added successfully!", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(this, SuccessActivity.class);
                        intent.putExtra("fileName", selectedFileName);
                        intent.putExtra("courseTitle", subject);
                        intent.putExtra("description", desc);
                        startActivity(intent);

                        clearFields();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed: " + task.getException(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void clearFields() {
        etTitle.setText("");
        etDescription.setText("");
        etSubject.setText("");
        etCourseId.setText("");
        tvFileName.setText("(Max Size 15MB)");
        pdfUrl = "";
        selectedFileName = "";
    }
}
