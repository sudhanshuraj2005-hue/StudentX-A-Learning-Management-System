package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class InternshipActivity extends AppCompatActivity {

    private CardView cardApply, cardRecruitment, cardCompanyProfile, cardFAQs, cardContactUs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_internship);

        // Change status bar color (optional)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.top_appbar));
        }

        // Bind views
        cardApply = findViewById(R.id.cardApply);
        cardRecruitment = findViewById(R.id.cardRecruitment);
        cardCompanyProfile = findViewById(R.id.cardCompanyProfile);
        cardFAQs = findViewById(R.id.cardFAQs);
        cardContactUs = findViewById(R.id.cardContactUs);

        // Set click listeners
        cardApply.setOnClickListener(v -> {
            Intent intent = new Intent(InternshipActivity.this, ApplyInternshipActivity.class);
            startActivity(intent);
        });

        cardRecruitment.setOnClickListener(v -> {
            Intent intent = new Intent(InternshipActivity.this, RecruitmentProcessActivity.class);
            startActivity(intent);
        });

        cardCompanyProfile.setOnClickListener(v -> {
            Intent intent = new Intent(InternshipActivity.this, CompanyProfileActivity.class);
            startActivity(intent);
        });

        cardFAQs.setOnClickListener(v -> {
            Intent intent = new Intent(InternshipActivity.this, WebViewActivity.class);
            intent.putExtra("url", "https://drive.google.com/file/d/1Kw8yWaMaX1ZO2zhqxvPninZ7cgHBGXci/view");
            startActivity(intent);
        });

        cardContactUs.setOnClickListener(v -> {
            Intent intent = new Intent(InternshipActivity.this, ContactUsActivity.class);
            startActivity(intent);
        });
    }
}
