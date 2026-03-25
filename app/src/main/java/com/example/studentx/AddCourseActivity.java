package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddCourseActivity extends AppCompatActivity {

    private EditText etCourseId, etTitle, etDetailDescription, etImageUrl, etInstructor,
            etPrice, etRating, etAboutCourse, etWhatYouLearn, etVideoUrl,
            etWhatYouWillLearn, etRequirements;
    private Button btnAddCourseSubmit;
    private ProgressBar progressBar;

    private DatabaseReference subjectRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Firebase reference
        subjectRef = FirebaseDatabase.getInstance().getReference("Subject");

        // Initialize views
        etCourseId = findViewById(R.id.etCourseId);
        etTitle = findViewById(R.id.etTitle);
        etDetailDescription = findViewById(R.id.etDetailDescription);
        etImageUrl = findViewById(R.id.etImageUrl);
        etInstructor = findViewById(R.id.etInstructor);
        etPrice = findViewById(R.id.etPrice);
        etRating = findViewById(R.id.etRating);
        etAboutCourse = findViewById(R.id.etAboutCourse);
        etWhatYouLearn = findViewById(R.id.etWhatYouLearn);
        etVideoUrl = findViewById(R.id.etVideoUrl);
        etWhatYouWillLearn = findViewById(R.id.etWhatYouWillLearn);
        etRequirements = findViewById(R.id.etRequirements);
        btnAddCourseSubmit = findViewById(R.id.btnAddCourseSubmit);
        progressBar = findViewById(R.id.progressBar);

        // Pre-fill instructor name from mentor
        String mentorName = getIntent().getStringExtra("mentorName");
        if (mentorName != null) {
            etInstructor.setText(mentorName);
            etInstructor.setEnabled(false); // make read-only
        }

        btnAddCourseSubmit.setOnClickListener(v -> addCourse());
    }

    private void addCourse() {
        String id = etCourseId.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String detailDescription = etDetailDescription.getText().toString().trim();
        String imageUrl = etImageUrl.getText().toString().trim();
        String instructor = etInstructor.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String ratingStr = etRating.getText().toString().trim();
        String aboutCourse = etAboutCourse.getText().toString().trim();
        String whatYouLearn = etWhatYouLearn.getText().toString().trim();
        String videoUrl = etVideoUrl.getText().toString().trim();
        String whatYouWillLearn = etWhatYouWillLearn.getText().toString().trim();
        String requirements = etRequirements.getText().toString().trim();

        // Validate required fields
        if (TextUtils.isEmpty(id)) {
            etCourseId.setError("Course ID required");
            return;
        }
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title required");
            return;
        }

        float rating = 0f;
        if (!TextUtils.isEmpty(ratingStr)) {
            try {
                rating = Float.parseFloat(ratingStr);
            } catch (NumberFormatException e) {
                etRating.setError("Invalid rating");
                return;
            }
        }

        // Show progress
        progressBar.setVisibility(View.VISIBLE);
        btnAddCourseSubmit.setEnabled(false);

        // Make final copies for lambda
        final String fId = id;
        final String fTitle = title;
        final String fDetailDescription = detailDescription;
        final String fImageUrl = imageUrl;
        final String fInstructor = instructor;
        final String fPrice = price;
        final float fRating = rating;
        final String fAboutCourse = aboutCourse;
        final String fWhatYouLearn = whatYouLearn;
        final String fVideoUrl = videoUrl;
        final String fWhatYouWillLearn = whatYouWillLearn;
        final String fRequirements = requirements;

        // Check if Course ID already exists
        subjectRef.child(fId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult().exists()) {
                    progressBar.setVisibility(View.GONE);
                    btnAddCourseSubmit.setEnabled(true);
                    etCourseId.setError("Course ID already exists");
                    Toast.makeText(AddCourseActivity.this, "Please use a unique Course ID", Toast.LENGTH_SHORT).show();
                } else {
                    // Save course
                    SubjectModel subject = new SubjectModel(fId, fTitle, fDetailDescription, fImageUrl,
                            fInstructor, fPrice, fRating, fAboutCourse, fWhatYouLearn, fVideoUrl,
                            fWhatYouWillLearn, fRequirements);

                    subjectRef.child(fId).setValue(subject).addOnCompleteListener(task2 -> {
                        progressBar.setVisibility(View.GONE);
                        btnAddCourseSubmit.setEnabled(true);

                        if (task2.isSuccessful()) {
                            Toast.makeText(AddCourseActivity.this, "Course added successfully", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AddCourseActivity.this, "Failed to add course", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } else {
                progressBar.setVisibility(View.GONE);
                btnAddCourseSubmit.setEnabled(true);
                Toast.makeText(AddCourseActivity.this, "Database error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
