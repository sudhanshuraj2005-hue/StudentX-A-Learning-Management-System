package com.example.studentx;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.MediaController;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class CourseDetailActivity extends AppCompatActivity {

    ImageView detailCourseImage;
    TextView detailCourseTitle, detailCourseId, detailInstructor, detailPrice, aboutCourse,
            whatYouLearn, detailDescription, whatYouWillLearn, requirements;
    RatingBar detailRatingBar;
    Button previewVideoButton, enrollButton;
    VideoView previewVideoView;

    String videoUrl;
    String courseId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Initialize views
        detailCourseImage = findViewById(R.id.detailCourseImage);
        detailCourseTitle = findViewById(R.id.detailCourseTitle);
        detailCourseId = findViewById(R.id.detailCourseId); // NEW
        detailInstructor = findViewById(R.id.detailInstructor);
        detailPrice = findViewById(R.id.detailPrice);
        detailRatingBar = findViewById(R.id.detailRatingBar);
        aboutCourse = findViewById(R.id.aboutCourse);
        whatYouLearn = findViewById(R.id.whatYouLearn);
        detailDescription = findViewById(R.id.detailDescription);
        whatYouWillLearn = findViewById(R.id.whatYouWillLearn);
        requirements = findViewById(R.id.requirements);
        previewVideoButton = findViewById(R.id.previewVideoButton);
        previewVideoView = findViewById(R.id.previewVideoView);
        enrollButton = findViewById(R.id.detailEnrollButton);

        // Get courseId from intent
        courseId = getIntent().getStringExtra("courseId");

        // Get other data from intent
        String title = getIntent().getStringExtra("title");
        String instructor = getIntent().getStringExtra("instructor");
        String price = getIntent().getStringExtra("price");
        float rating = getIntent().getFloatExtra("rating", 0f);
        String about = getIntent().getStringExtra("aboutCourse");
        String whatLearn = getIntent().getStringExtra("whatYouLearn");
        videoUrl = getIntent().getStringExtra("videoUrl");
        String description = getIntent().getStringExtra("detailDescription");
        String whatWillLearn = getIntent().getStringExtra("whatYouWillLearn");
        String req = getIntent().getStringExtra("requirements");
        String imageUrl = getIntent().getStringExtra("imageUrl");

        // If no data passed → load from Firebase
        if (title == null && courseId != null) {
            loadDataFromFirebase();
        } else {
            setDataToViews(title, instructor, price, rating, about, whatLearn, description, whatWillLearn, req, imageUrl, videoUrl, courseId);
        }

        // Play video on button click
        previewVideoButton.setOnClickListener(v -> {
            if (videoUrl != null && !videoUrl.isEmpty()) {
                Uri uri = Uri.parse(videoUrl);
                previewVideoView.setVideoURI(uri);

                MediaController mediaController = new MediaController(this);
                mediaController.setAnchorView(previewVideoView);
                previewVideoView.setMediaController(mediaController);

                previewVideoView.start();
            }
        });

        // Enroll Now button → go to StudentDetailsActivity
        enrollButton.setOnClickListener(v -> {
            Intent intent = new Intent(CourseDetailActivity.this, StudentDetailsActivity.class);
            intent.putExtra("courseId", courseId);
            intent.putExtra("title", title);
            startActivity(intent);
        });
    }

    private void setDataToViews(String title, String instructor, String price, float rating,
                                String about, String whatLearn, String description,
                                String whatWillLearn, String req, String imageUrl, String videoUrl,
                                String courseId) {

        detailCourseTitle.setText(title);
        detailCourseId.setText("Course ID: " + courseId); // DISPLAY COURSE ID
        detailInstructor.setText("By " + instructor);
        detailPrice.setText("₹" + price);
        detailRatingBar.setRating(rating);
        aboutCourse.setText(about);
        whatYouLearn.setText(whatLearn);

        if (description != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                detailDescription.setText(android.text.Html.fromHtml(description, android.text.Html.FROM_HTML_MODE_LEGACY));
            } else {
                detailDescription.setText(android.text.Html.fromHtml(description));
            }
        } else {
            detailDescription.setText("");
        }

        if (whatWillLearn != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                this.whatYouWillLearn.setText(android.text.Html.fromHtml(whatWillLearn, android.text.Html.FROM_HTML_MODE_LEGACY));
            } else {
                this.whatYouWillLearn.setText(android.text.Html.fromHtml(whatWillLearn));
            }
        } else {
            this.whatYouWillLearn.setText("");
        }

        // Requirements HTML
        if (req != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                this.requirements.setText(android.text.Html.fromHtml(req, android.text.Html.FROM_HTML_MODE_LEGACY));
            } else {
                this.requirements.setText(android.text.Html.fromHtml(req));
            }
        } else {
            this.requirements.setText("");
        }

        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(detailCourseImage);

        this.videoUrl = videoUrl;
    }

    private void loadDataFromFirebase() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Subjects").child(courseId);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String title = snapshot.child("title").getValue(String.class);
                    String instructor = snapshot.child("instructor").getValue(String.class);
                    String price = snapshot.child("price").getValue(String.class);
                    Float rating = snapshot.child("rating").getValue(Float.class);
                    String about = snapshot.child("aboutCourse").getValue(String.class);
                    String whatLearn = snapshot.child("whatYouLearn").getValue(String.class);
                    String description = snapshot.child("detailDescription").getValue(String.class);
                    String whatWillLearn = snapshot.child("whatYouWillLearn").getValue(String.class);
                    String req = snapshot.child("requirements").getValue(String.class);
                    String imageUrl = snapshot.child("imageUrl").getValue(String.class);
                    String videoUrl = snapshot.child("videoUrl").getValue(String.class);

                    setDataToViews(title, instructor, price, rating != null ? rating : 0f,
                            about, whatLearn, description, whatWillLearn, req,
                            imageUrl, videoUrl, courseId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
}
