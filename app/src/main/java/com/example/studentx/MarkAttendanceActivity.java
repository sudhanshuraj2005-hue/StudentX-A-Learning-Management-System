package com.example.studentx;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MarkAttendanceActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentRoll, tvCourseTitle;
    private Button btnSelectDate, btnPresent, btnAbsent;

    // Reference to /Attendance/{{courseTitle}}/
    private DatabaseReference courseAttendanceRef;

    private String studentId, studentName, courseTitle;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentRoll = findViewById(R.id.tvStudentRoll);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnPresent = findViewById(R.id.btnPresent);
        btnAbsent = findViewById(R.id.btnAbsent);

        // Get data from Intent
        // studentId is expected to be the Roll Number
        studentId = getIntent().getStringExtra("studentRoll");
        studentName = getIntent().getStringExtra("studentName");
        courseTitle = getIntent().getStringExtra("courseTitle");

        if (studentId == null || studentName == null || courseTitle == null) {
            Toast.makeText(this, "Missing info!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set student info
        tvStudentName.setText(studentName);
        tvStudentRoll.setText("Roll No: " + studentId);
        tvCourseTitle.setText("Course: " + courseTitle);

        // Firebase reference structure: /Attendance/{{courseTitle}}/
        // {{courseTitle}} acts as the 'subId' node.
        courseAttendanceRef = FirebaseDatabase.getInstance().getReference("Attendance")
                .child(courseTitle);

        // Default date = today
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
        btnSelectDate.setText("Date: " + selectedDate);

        // Date picker
        btnSelectDate.setOnClickListener(v -> showDatePicker());

        // Button actions
        btnPresent.setOnClickListener(v -> markAttendance(true));
        btnAbsent.setOnClickListener(v -> markAttendance(false));
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    month += 1; // Month is 0-indexed
                    selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, dayOfMonth);
                    btnSelectDate.setText("Date: " + selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Set max date = today to prevent future selection
        datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());

        datePickerDialog.show();
    }

    private void markAttendance(boolean isPresent) {
        // The final structure is: /Attendance/{{courseTitle}}/{{studentId (Roll No)}}/{{selectedDate}}/present
        courseAttendanceRef
                .child(studentId) // Roll Number key
                .child(selectedDate)
                .child("present")
                .setValue(isPresent)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Attendance marked: " + (isPresent ? "Present" : "Absent"), Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}