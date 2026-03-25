package com.example.studentx;

import android.os.Bundle;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class DeveloperProfileActivity extends AppCompatActivity {

    ImageView imageProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webviews);

        imageProfile = findViewById(R.id.imageProfile);

        // Set local drawable
        imageProfile.setImageResource(R.drawable.sudhanhsuprofileimg);
    }
}
