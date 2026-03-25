package com.example.studentx;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CertificateActivity extends AppCompatActivity {

    private TextView txtStudentName, txtCourseName, txtCompletionDate;
    private TextView txtCertificateTitle, txtInstituteName;
    private ImageView imgISO, imgMSME, imgSkillIndia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_certificate);


        txtCertificateTitle = findViewById(R.id.txtCertificateTitle);
        txtInstituteName = findViewById(R.id.txtInstituteName);
        txtStudentName = findViewById(R.id.txtStudentName);
        txtCourseName = findViewById(R.id.txtCourseName);

        txtCompletionDate = findViewById(R.id.txtCompletionDate);

        imgISO = findViewById(R.id.imgISO);
        imgMSME = findViewById(R.id.imgMSME);
        imgSkillIndia = findViewById(R.id.imgSkillIndia);

        // Get data from Intent
        String studentName = getIntent().getStringExtra("studentName");
        String courseName = getIntent().getStringExtra("courseName");

        // Auto-generate today's date
        String todayDate = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                .format(new Date());

        // Set student name
        if (studentName != null) txtStudentName.setText(studentName);

        // Set course sentence
        if (courseName != null) {
            txtCourseName.setText("has successfully completed the Quizzes in\n" + courseName);
        }

        // Set completion date automatically
        txtCompletionDate.setText("on " + todayDate);


    }
}
