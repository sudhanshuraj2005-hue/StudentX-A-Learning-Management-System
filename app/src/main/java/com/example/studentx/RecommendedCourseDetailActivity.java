package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;

public class RecommendedCourseDetailActivity extends AppCompatActivity {

    ImageView detailImage;
    TextView detailTitle, detailInstructor, detailRating, detailDesc, detailPrice;
    Button btnEnroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommended_course_detail);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Views
        detailImage = findViewById(R.id.detailCourseImage);
        detailTitle = findViewById(R.id.detailCourseTitle);
        detailInstructor = findViewById(R.id.detailInstructor);
        detailRating = findViewById(R.id.detailRating);
        detailDesc = findViewById(R.id.detailCourseDetails);
        detailPrice = findViewById(R.id.detailCoursePrice);
        btnEnroll = findViewById(R.id.btnEnroll);

        // ✅ Get data passed from adapter
        String title = getIntent().getStringExtra("title");
        String instructor = getIntent().getStringExtra("instructor");
        String rating = getIntent().getStringExtra("rating");
        String learners = getIntent().getStringExtra("learners"); // optional
        String description = getIntent().getStringExtra("recdescription");
        String price = getIntent().getStringExtra("price");
        String imageUrl = getIntent().getStringExtra("imageUrl");

        // Bind to UI
        detailTitle.setText(title != null ? title : "N/A");
        detailInstructor.setText(instructor != null ? "Instructor: " + instructor : "Instructor: N/A");
        detailRating.setText(rating != null ? "⭐ " + rating + (learners != null ? " (" + learners + " learners)" : "") : "⭐ N/A");
        detailDesc.setText(description != null ? description : "No description available");
        detailPrice.setText(price != null ? "₹" + price : "Free");

        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_background)
                .into(detailImage);

        btnEnroll.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentDetailsActivity.class);


            intent.putExtra("courseId", getIntent().getStringExtra("courseId"));

            // existing data
            intent.putExtra("title", detailTitle.getText().toString());
            intent.putExtra("price", price != null ? price : "0");
            intent.putExtra("instructor", instructor);
            intent.putExtra("rating", rating);
            intent.putExtra("recdescription", description);
            intent.putExtra("imageUrl", imageUrl);

            startActivity(intent);
        });


    }
}
