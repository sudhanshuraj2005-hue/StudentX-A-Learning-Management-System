package com.example.studentx;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class SettingsActivity extends AppCompatActivity {

    CardView privacyPolicyLayout, termsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.role_top_bar));
        }

        // Correctly cast to CardView
        privacyPolicyLayout = findViewById(R.id.privacyPolicyLayout);
        termsLayout = findViewById(R.id.termsLayout);

        TextView techHelp = findViewById(R.id.tech_help);
        techHelp.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, DeveloperProfileActivity.class);
            startActivity(intent);
        });

        // Open Privacy Policy
        privacyPolicyLayout.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, PrivacyPolicyActivity.class);
            startActivity(intent);
        });

        // Open Terms & Conditions
        termsLayout.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, TermsAndConditionsActivity.class);
            startActivity(intent);
        });
    }
}
