package com.example.studentx;

import android.net.Uri;
import android.os.Bundle;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

public class LessonDetailActivity extends AppCompatActivity {

    private TextView tvLessonTitle, tvLessonContent;
    private VideoView videoView;

    private String lessonTitle, lessonUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson_detail);

        tvLessonTitle = findViewById(R.id.tvLessonTitle);
        tvLessonContent = findViewById(R.id.tvLessonContent);
        videoView = findViewById(R.id.videoView);

        // Get data from intent
        lessonTitle = getIntent().getStringExtra("lessonTitle");
        lessonUrl = getIntent().getStringExtra("lessonUrl");

        tvLessonTitle.setText(lessonTitle);

        // Optional: set description if available
        tvLessonContent.setText("Watch the video to complete this lesson."); // placeholder

        // Play video
        if (lessonUrl != null && !lessonUrl.isEmpty()) {
            Uri videoUri = Uri.parse(lessonUrl);
            videoView.setVideoURI(videoUri);

            MediaController mediaController = new MediaController(this);
            mediaController.setAnchorView(videoView);
            videoView.setMediaController(mediaController);

            videoView.requestFocus();
            videoView.start();
        }
    }
}
