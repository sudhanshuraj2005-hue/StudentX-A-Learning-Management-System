package com.example.studentx;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ViewProjectActivity extends AppCompatActivity {

    private TextView tvProjectName, tvTechnologies, tvProjectStatus, tvDeadline, tvRemarks, tvDescription, tvViewProjectTitle;
    private String studentId, courseId;
    private DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_project);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar); // bind toolbar from layout
        setSupportActionBar(toolbar);                 // set as ActionBar
        if(getSupportActionBar() != null){
            getSupportActionBar().setTitle("Project Details"); // set title
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // show back arrow
        }


        // Bind Views
        tvViewProjectTitle = findViewById(R.id.tvViewProjectTitle);
        tvProjectName      = findViewById(R.id.tvProjectName);
        tvTechnologies     = findViewById(R.id.tvTechnologies);
        tvProjectStatus    = findViewById(R.id.tvProjectStatus);
        tvDeadline         = findViewById(R.id.tvDeadline);
        tvRemarks          = findViewById(R.id.tvRemarks);
        tvDescription      = findViewById(R.id.tvDescription);

        // Get Intent Data
        studentId = getIntent().getStringExtra("studentId");
        courseId  = getIntent().getStringExtra("courseId");

        if(studentId == null || courseId == null){
            Toast.makeText(this, "Invalid student or course data", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Firebase Reference
        ref = FirebaseDatabase.getInstance()
                .getReference("Projects")
                .child(studentId)
                .child(courseId);

        // Fetch project data
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    String projectName  = snapshot.child("projectName").getValue(String.class);
                    String technologies = snapshot.child("technologies").getValue(String.class);
                    String status       = snapshot.child("status").getValue(String.class);
                    String deadline     = snapshot.child("deadline").getValue(String.class);
                    String remarks      = snapshot.child("remarks").getValue(String.class);
                    String description  = snapshot.child("description").getValue(String.class);

                    tvProjectName.setText("Project Name: " + (projectName != null ? projectName : ""));
                    tvTechnologies.setText("Technologies Used: " + (technologies != null ? technologies : ""));
                    tvProjectStatus.setText("Project Status: " + (status != null ? status : ""));
                    tvDeadline.setText("Deadline: " + (deadline != null ? deadline : ""));
                    tvRemarks.setText("Remarks: " + (remarks != null ? remarks : ""));
                    tvDescription.setText("Description: " + (description != null ? description : ""));
                } else {
                    Toast.makeText(ViewProjectActivity.this, "No project data found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewProjectActivity.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
