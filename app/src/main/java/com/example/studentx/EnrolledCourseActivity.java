package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class EnrolledCourseActivity extends AppCompatActivity {

    private TextView tvStatus, tvCourseTitle, tvCourseDuration, tvCourseDomain, tvStudentName, tvSupportInfo, tvMotivation;
    private Button btnBackDashboard;

    private String courseTitle, courseId, courseDuration, courseDomain, studentName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enrolled_course);

        // ✅ Status bar color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // ✅ Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        TextView toolbarTitle = findViewById(R.id.toolbarTitle);
        toolbar.setNavigationIcon(R.drawable.ic_back_arrow_white);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        toolbarTitle.setText("Enrollment Details");
        toolbarTitle.setTextColor(getResources().getColor(android.R.color.white));

        // ✅ Initialize views
        tvStatus = findViewById(R.id.tvStatus);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        tvCourseDuration = findViewById(R.id.tvCourseDuration);
        tvCourseDomain = findViewById(R.id.tvCourseDomain);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvMotivation = findViewById(R.id.tvMotivation);
        tvSupportInfo = findViewById(R.id.tvSupportInfo);

        btnBackDashboard = findViewById(R.id.btnBackDashboard);

        // ✅ Get data from previous activity
        Intent intent = getIntent();
        courseTitle = intent.getStringExtra("courseTitle");
        courseId = intent.getStringExtra("courseId");
        courseDuration = intent.getStringExtra("courseDuration");
        courseDomain = intent.getStringExtra("courseDomain");
        studentName = intent.getStringExtra("studentName");

        // ✅ Status message
        tvStatus.setText("🎉 Enrollment Successful!");

        // ✅ Set dynamic data
        tvCourseTitle.setText(courseTitle != null ? courseTitle : "No Title");
        tvCourseDuration.setText("⏳ Duration: " + (courseDuration != null ? courseDuration : "N/A"));
        tvCourseDomain.setText("📚 Domain: " + (courseDomain != null ? courseDomain : "N/A"));
        tvStudentName.setText("👤 Enrolled by: " + (studentName != null ? studentName : "Unknown"));

        // ✅ Static motivation & support
        tvMotivation.setText("🚀 Your learning journey starts now!");
        tvSupportInfo.setText(
                "📞 +91 7652983770\n" +
                        "✉ anshinfotech1@gmail.com\n" +
                        "🏫 StudentX Learning Hub"
        );

        // ✅ Back to dashboard
        btnBackDashboard.setOnClickListener(v -> {
            Intent dashIntent = new Intent(EnrolledCourseActivity.this, MainActivity.class);
            dashIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(dashIntent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // ✅ Always go back to Dashboard instead of Payment
        Intent intent = new Intent(EnrolledCourseActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
