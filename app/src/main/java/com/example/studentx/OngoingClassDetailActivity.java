package com.example.studentx;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.Calendar;

public class OngoingClassDetailActivity extends AppCompatActivity {

    private ImageView classBanner, instructorImage;
    private TextView classTitle, classSubject, classDateTime, classDuration,
            classDescription, instructorName, instructorBio;
    private Button btnJoinNow, btnReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upcoming_class_detail);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }
        classBanner = findViewById(R.id.classBanner);
        classTitle = findViewById(R.id.classTitle);
        classSubject = findViewById(R.id.classSubject);
        classDateTime = findViewById(R.id.classDateTime);
        classDuration = findViewById(R.id.classDuration);
        classDescription = findViewById(R.id.classDescription);
        instructorImage = findViewById(R.id.instructorImage);
        instructorName = findViewById(R.id.instructorName);
        instructorBio = findViewById(R.id.instructorBio);
        btnJoinNow = findViewById(R.id.btnJoinNow);
        btnReminder = findViewById(R.id.btnReminder);

        Intent intent = getIntent();
        if (intent != null) {
            // Get extras
            String title = intent.getStringExtra("title");
            String subject = intent.getStringExtra("subject");
            String description = intent.getStringExtra("description");
            String date = intent.getStringExtra("date");
            String startTime = intent.getStringExtra("startTime");
            String endTime = intent.getStringExtra("endTime");
            String duration = intent.getStringExtra("duration");
            String instructor = intent.getStringExtra("instructorName");
            String instructorBioText = intent.getStringExtra("instructorBio");
            String platform = intent.getStringExtra("platform");
            String link = intent.getStringExtra("link");
            String bannerUrl = intent.getStringExtra("bannerUrl");
            String instructorImageUrl = intent.getStringExtra("instructorImageUrl");

            // Set data
            classTitle.setText(title);
            classSubject.setText("📖 Subject: " + subject);
            classDateTime.setText("📅 " + date + " • " + startTime + " - " + endTime);
            classDuration.setText("⏱ Duration: " + duration);
            classDescription.setText(description);
            instructorName.setText(instructor);
            instructorBio.setText(instructorBioText);

            // Load images
            if (bannerUrl != null && !bannerUrl.isEmpty()) {
                Glide.with(this).load(bannerUrl).into(classBanner);
            } else {
                classBanner.setImageResource(R.drawable.ic_profile_placeholder);
            }

            if (instructorImageUrl != null && !instructorImageUrl.isEmpty()) {
                Glide.with(this).load(instructorImageUrl).into(instructorImage);
            } else {
                instructorImage.setImageResource(R.drawable.ic_profile);
            }

            // Join Now button
            btnJoinNow.setOnClickListener(v -> {
                if (link != null && !link.isEmpty()) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
                }else {
                    Toast.makeText(v.getContext(), "Link not available", Toast.LENGTH_SHORT).show();
                }
            });

            // Reminder button → just a placeholder (you can replace with alarm/notification logic)
            btnReminder.setOnClickListener(v -> {
                Calendar beginTime = Calendar.getInstance();
                // Example: set class date & time (replace with your classStartDate/classStartTime from Firebase)
                beginTime.set(2025, Calendar.SEPTEMBER, 15, 10, 0); // Year, Month (0-based), Day, Hour, Minute

                Calendar classEndTime = Calendar.getInstance(); // renamed variable
                classEndTime.set(2025, Calendar.SEPTEMBER, 15, 11, 0); // Assume 1 hour class

                Intent calendarIntent = new Intent(Intent.ACTION_INSERT)
                        .setData(CalendarContract.Events.CONTENT_URI)
                        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginTime.getTimeInMillis())
                        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, classEndTime.getTimeInMillis())
                        .putExtra(CalendarContract.Events.TITLE, "Upcoming Class")
                        .putExtra(CalendarContract.Events.DESCRIPTION, "Don't miss your class!")
                        .putExtra(CalendarContract.Events.EVENT_LOCATION, (link != null && !link.isEmpty()) ? link : "Online")
                        .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY);

                v.getContext().startActivity(calendarIntent);
            });

        }
    }
}
