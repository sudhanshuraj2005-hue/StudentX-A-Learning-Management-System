package com.example.studentx;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

public class FullScreenImageActivity extends AppCompatActivity {

    public static final String EXTRA_IMAGE_URI = "image_uri";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_image);

        SubsamplingScaleImageView imageView = findViewById(R.id.fullscreenImageView);

        String imageUri = getIntent().getStringExtra(EXTRA_IMAGE_URI);
        if (imageUri != null) {
            // Load image with SubsamplingScaleImageView for zoom/pan
            imageView.setImage(ImageSource.uri(Uri.parse(imageUri)));
        } else {
            Toast.makeText(this, "No image to display", Toast.LENGTH_SHORT).show();
        }
    }
}
