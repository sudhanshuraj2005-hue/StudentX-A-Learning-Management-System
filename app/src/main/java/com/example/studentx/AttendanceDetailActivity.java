package com.example.studentx;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceDetailActivity extends AppCompatActivity {

    private static final String TAG = "AttendanceDetailActivity";

    // Intent Extras (public static final strings for safety)
    public static final String EXTRA_STUDENT_ROLL = "student_roll";
    public static final String EXTRA_COURSE_KEY = "course_key";
    public static final String EXTRA_COURSE_TITLE = "course_title";

    private TextView tvCourseTitleHeader, tvTotalAttendance, tvSessionCount;
    private RecyclerView recyclerViewAttendance;
    private AttendanceAdapter adapter;
    private final List<AttendanceRecord> attendanceList = new ArrayList<>();

    // Map the enrolled key (short ID used in /enrolled/) to the attendance key (long name used in /Attendance/)
    // This is crucial for consistency with the MarkAttendanceActivity's write path.
    private static final Map<String, String> COURSE_TITLE_MAP;
    static {
        Map<String, String> map = new HashMap<>();
        // Example Mapping (Adjust these to match your actual Course keys in Firebase!)
        map.put("webdev_short", "Web Development");
        map.put("android_short", "Android Development");
        map.put("course_a", "Course A Title");
        COURSE_TITLE_MAP = Collections.unmodifiableMap(map);
    }

    private String studentRoll;
    private String enrolledCourseKey; // The key used in the /enrolled/{UID}/ node
    private String descriptiveCourseTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_detail);

        tvCourseTitleHeader = findViewById(R.id.tvCourseTitleHeader);
        tvTotalAttendance = findViewById(R.id.tvTotalAttendance);
        tvSessionCount = findViewById(R.id.tvSessionCount);
        recyclerViewAttendance = findViewById(R.id.recyclerViewAttendance);

        // Setup RecyclerView
        recyclerViewAttendance.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter(this, attendanceList);
        recyclerViewAttendance.setAdapter(adapter);

        // 1. Get data from the Intent
        studentRoll = getIntent().getStringExtra(EXTRA_STUDENT_ROLL);
        enrolledCourseKey = getIntent().getStringExtra(EXTRA_COURSE_KEY);
        descriptiveCourseTitle = getIntent().getStringExtra(EXTRA_COURSE_TITLE);

        if (studentRoll == null || enrolledCourseKey == null || descriptiveCourseTitle == null) {
            Toast.makeText(this, "Missing attendance details.", Toast.LENGTH_LONG).show();
            Log.e(TAG, "Missing Intent data: Roll=" + studentRoll + ", Key=" + enrolledCourseKey + ", Title=" + descriptiveCourseTitle);
            finish();
            return;
        }

        tvCourseTitleHeader.setText(descriptiveCourseTitle + " Attendance");
        loadAttendanceData();
    }

    private void loadAttendanceData() {

        // 2. Determine the correct key for the /Attendance/ node (the subId)
        // If your MarkAttendanceActivity uses the descriptive title (like "Web Development")
        // as the subId, this mapping step is essential.
        String attendanceKey = COURSE_TITLE_MAP.containsKey(enrolledCourseKey)
                ? COURSE_TITLE_MAP.get(enrolledCourseKey) // Use the long descriptive name
                : enrolledCourseKey; // Fallback to the enrolled key if not mapped

        // 3. Construct the Firebase path for this specific student and course
        // Path: /Attendance/{{attendanceKey (Sub ID)}}/{{studentRoll}}/
        DatabaseReference attendanceRef = FirebaseDatabase.getInstance().getReference("Attendance")
                .child(attendanceKey)
                .child(studentRoll);

        Log.d(TAG, "Querying Attendance Path: Attendance/" + attendanceKey + "/" + studentRoll);


        attendanceRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalClasses = 0;
                int attendedClasses = 0;

                attendanceList.clear();

                // 4. Iterate through sessions (which are the dates)
                for (DataSnapshot sessionSnap : snapshot.getChildren()) {
                    // Key is the date (e.g., "2025-12-10")
                    String date = sessionSnap.getKey();

                    // Value is the status object: check for the "present" field
                    Boolean present = sessionSnap.child("present").getValue(Boolean.class);

                    if (date != null && present != null) {
                        totalClasses++;
                        if (present) {
                            attendedClasses++;
                        }
                        attendanceList.add(new AttendanceRecord(date, present));
                    }
                }

                // 5. Update UI
                adapter.notifyDataSetChanged();
                updateSummary(totalClasses, attendedClasses);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to load attendance details: " + error.getMessage());
                Toast.makeText(AttendanceDetailActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSummary(int totalClasses, int attendedClasses) {
        if (totalClasses == 0) {
            tvTotalAttendance.setText("No sessions recorded.");
            tvSessionCount.setText("Contact your instructor.");
        } else {
            // Calculate and display percentage
            int percentage = (attendedClasses * 100) / totalClasses;
            tvTotalAttendance.setText("Overall: " + percentage + "%");
            // Display count
            tvSessionCount.setText("Attended " + attendedClasses + " of " + totalClasses + " Sessions");
        }
    }
}