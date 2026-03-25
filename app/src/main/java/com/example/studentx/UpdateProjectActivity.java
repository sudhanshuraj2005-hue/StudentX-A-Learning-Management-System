package com.example.studentx;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class UpdateProjectActivity extends AppCompatActivity {

    private EditText etProjectName, etTechnologies, etProjectStatus, etDeadline, etRemarks, etDescription;
    private Button btnSave;
    private String studentId, name, roll, courseId, courseTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_project);

        // Bind Views
        etProjectName    = findViewById(R.id.etProjectName);
        etTechnologies   = findViewById(R.id.etTechnologies);
        etProjectStatus  = findViewById(R.id.etProjectStatus);
        etDeadline       = findViewById(R.id.etDeadline);
        etRemarks        = findViewById(R.id.etRemarks);
        etDescription    = findViewById(R.id.etDescription);
        btnSave          = findViewById(R.id.btnSaveProject);
        TextView tvTitle = findViewById(R.id.tvUpdateProjectTitle);

        // Get data from intent
        studentId   = getIntent().getStringExtra("studentId");
        name        = getIntent().getStringExtra("studentName");
        roll        = getIntent().getStringExtra("studentRoll");
        courseId    = getIntent().getStringExtra("courseId");
        courseTitle = getIntent().getStringExtra("courseTitle");

        // Validate
        if(studentId == null || courseId == null){
            Toast.makeText(this, "Invalid student or course data", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvTitle.setText("Update Project for " + name + " (Roll: " + roll + ")");

        btnSave.setOnClickListener(v -> saveProject());
    }

    private void saveProject() {
        String projectName   = etProjectName.getText().toString().trim();
        String technologies  = etTechnologies.getText().toString().trim();
        String status        = etProjectStatus.getText().toString().trim();
        String deadline      = etDeadline.getText().toString().trim();
        String remarks       = etRemarks.getText().toString().trim();
        String description   = etDescription.getText().toString().trim();

        if(projectName.isEmpty() || technologies.isEmpty() || status.isEmpty() ||
                deadline.isEmpty() || remarks.isEmpty() || description.isEmpty()){
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase reference: studentId -> courseId
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("Projects")
                .child(studentId)
                .child(courseId);

        HashMap<String, Object> data = new HashMap<>();
        data.put("studentName", name);
        data.put("roll", roll);
        data.put("courseTitle", courseTitle);
        data.put("projectName", projectName);
        data.put("technologies", technologies);
        data.put("status", status);
        data.put("deadline", deadline);
        data.put("remarks", remarks);
        data.put("description", description);

        ref.setValue(data)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Project Updated Successfully", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
