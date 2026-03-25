package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EnrolledCourseDetailActivity extends AppCompatActivity {

    private TextView tvCourseId, tvCourseTitle, tvCourseDuration, tvCourseDomain,
            tvStudentName, tvEnrollmentDate, tvSyllabusContent;

    private String courseId, courseTitle, courseDuration, courseDomain,
            studentName, enrollmentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enrolled_course_detail);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvCourseId = findViewById(R.id.tvCourseId);
        tvCourseTitle = findViewById(R.id.tvCourseTitle);
        tvCourseDuration = findViewById(R.id.tvCourseDuration);
        tvCourseDomain = findViewById(R.id.tvCourseDomain);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvEnrollmentDate = findViewById(R.id.tvEnrollmentDate);
        tvSyllabusContent = findViewById(R.id.tvSyllabusContent);

        courseId = getIntent().getStringExtra("courseId");
        courseTitle = getIntent().getStringExtra("courseTitle");
        courseDuration = getIntent().getStringExtra("courseDuration");
        courseDomain = getIntent().getStringExtra("courseDomain");
        studentName = getIntent().getStringExtra("studentName");
        enrollmentDate = getIntent().getStringExtra("enrollmentDate");

        tvCourseId.setText("Course ID: " + (courseId != null ? courseId : "—"));
        tvCourseTitle.setText(courseTitle != null ? courseTitle : "Untitled Course");
        tvCourseDuration.setText("Duration: " + (courseDuration != null ? courseDuration : "—"));
        tvCourseDomain.setText("Domain: " + (courseDomain != null ? courseDomain : "—"));
        tvStudentName.setText("Student: " + (studentName != null ? studentName : "—"));
        tvEnrollmentDate.setText("Enrolled on: " + (enrollmentDate != null ? enrollmentDate : "—"));

        // Load syllabus
        if (courseId != null) {
            DatabaseReference subjectRef = FirebaseDatabase.getInstance()
                    .getReference("Subject")
                    .child(courseId)
                    .child("detailDescription");

            subjectRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    String syllabus = snapshot.getValue(String.class);

                    if (syllabus != null && !syllabus.isEmpty()) {
                        setHtmlContent(syllabus);
                    } else {
                        // fallback → Courses
                        DatabaseReference coursesRef = FirebaseDatabase.getInstance()
                                .getReference("Courses")
                                .child(courseId)
                                .child("recdescription");

                        coursesRef.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                String recDesc = snapshot.getValue(String.class);
                                if (recDesc != null && !recDesc.isEmpty()) {
                                    setHtmlContent(recDesc);
                                } else {
                                    tvSyllabusContent.setText("No syllabus available.");
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                tvSyllabusContent.setText("Failed to load syllabus.");
                            }
                        });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    tvSyllabusContent.setText("Failed to load syllabus.");
                }
            });
        } else {
            tvSyllabusContent.setText("No course selected.");
        }
    }

    // 🔥 Handles rendering HTML safely
    private void setHtmlContent(String htmlText) {

        // Optional: Convert plain text newlines to <br> if needed
        htmlText = htmlText.replace("\n", "<br>");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            tvSyllabusContent.setText(Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY));
        } else {
            tvSyllabusContent.setText(Html.fromHtml(htmlText));
        }

        tvSyllabusContent.setMovementMethod(LinkMovementMethod.getInstance());
    }
}
