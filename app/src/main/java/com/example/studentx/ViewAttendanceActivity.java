package com.example.studentx;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ViewAttendanceActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentRoll, tvCourseTitle;
    private ListView listView;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> attendanceList;

    private String studentId, studentName, studentRoll, courseId, courseTitle;
    private DatabaseReference attendanceRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_attendance);

        // Bind views
        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentRoll = findViewById(R.id.tvStudentRoll);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        listView = findViewById(R.id.listViewAttendance);

        attendanceList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, attendanceList);
        listView.setAdapter(adapter);

        // Get data from Intent
        studentId = getIntent().getStringExtra("studentId");
        studentName = getIntent().getStringExtra("studentName");
        studentRoll = getIntent().getStringExtra("studentRoll");
        courseId = getIntent().getStringExtra("courseId");
        courseTitle = getIntent().getStringExtra("courseTitle");

        if (studentRoll == null || courseTitle == null) {
            Toast.makeText(this, "Missing student or course info!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Display student info
        tvStudentName.setText(studentName);
        tvStudentRoll.setText("Roll No: " + studentRoll);
        tvCourseTitle.setText("Course: " + courseTitle);

        // Firebase reference
        attendanceRef = FirebaseDatabase.getInstance()
                .getReference("Attendance")
                .child(courseTitle)   // Course node
                .child(studentRoll);  // Student node

        fetchAttendance();
    }

    private void fetchAttendance() {
        attendanceRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attendanceList.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot dateSnapshot : snapshot.getChildren()) {
                        String date = dateSnapshot.getKey();
                        Boolean present = dateSnapshot.child("present").getValue(Boolean.class);
                        String statusText = (present != null && present) ? "Present" : "Absent";
                        attendanceList.add(date + " → " + statusText);
                    }
                } else {
                    Toast.makeText(ViewAttendanceActivity.this, "No attendance records found", Toast.LENGTH_SHORT).show();
                }

                // Use ArrayAdapter with color change
                adapter = new ArrayAdapter<String>(ViewAttendanceActivity.this, android.R.layout.simple_list_item_1, attendanceList) {
                    @NonNull
                    @Override
                    public android.view.View getView(int position, android.view.View convertView, @NonNull android.view.ViewGroup parent) {
                        android.widget.TextView tv = (android.widget.TextView) super.getView(position, convertView, parent);
                        String item = getItem(position);
                        if (item != null && item.contains("Absent")) {
                            tv.setTextColor(Color.parseColor("#F44336")); // Red for Absent
                        } else {
                            tv.setTextColor(Color.parseColor("#4CAF50")); // Green for Present
                        }

                        return tv;
                    }
                };

                listView.setAdapter(adapter);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewAttendanceActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
