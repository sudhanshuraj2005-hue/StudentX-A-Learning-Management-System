package com.example.studentx;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.CircularProgressIndicator;

public class ResultActivity extends AppCompatActivity {

    private CircularProgressIndicator circularScore;
    private TextView txtResult, txtMessage;
    private Button btnRetry, btnCertificate, btnShare;

    private int score, total;
    private String domain, quizId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        circularScore = findViewById(R.id.circularScore);
        txtResult = findViewById(R.id.txtResult);
        txtMessage = findViewById(R.id.txtMessage);
        btnRetry = findViewById(R.id.btnRetry);
        btnCertificate = findViewById(R.id.btnCertificate);
        btnShare = findViewById(R.id.btnShare);

        score = getIntent().getIntExtra("score", 0);
        total = getIntent().getIntExtra("total", 0);
        domain = getIntent().getStringExtra("domain");
        quizId = getIntent().getStringExtra("quizId");

        int percentage = total == 0 ? 0 : (score * 100 / total);
        txtResult.setText(percentage + "%");
        circularScore.setProgress(percentage);

        // Message based on score
        if (percentage >= 90) txtMessage.setText("Excellent! Keep it up!");
        else if (percentage >= 70) txtMessage.setText("Good job! You can do even better!");
        else if (percentage >= 50) txtMessage.setText("Fair attempt! Keep practicing!");
        else txtMessage.setText("Don't worry! Try again to improve!");

        // Retry quiz
        btnRetry.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, QuizActivity.class);
            intent.putExtra("domain", domain);
            intent.putExtra("quizId", quizId);
            startActivity(intent);
            finish();
        });

        // Get Certificate → Ask for Name first
        btnCertificate.setOnClickListener(v -> {
            showNameInputDialog();
        });

        // Share Result text
        btnShare.setOnClickListener(v -> {
            String shareText = "I scored " + score + "/" + total + " (" + percentage + "%) in " +
                    (domain != null ? domain : "the quiz") + "!";
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(shareIntent, "Share your result"));
        });
    }

    private void showNameInputDialog() {
        // Inflate custom layout
        final View dialogView = getLayoutInflater().inflate(R.layout.dialog_certificate_input, null);
        final EditText inputName = dialogView.findViewById(R.id.inputName);
        final EditText inputDomain = dialogView.findViewById(R.id.inputDomain);

        new AlertDialog.Builder(this)
                .setTitle("Generate Certificate")
                .setMessage("Enter your details below")
                .setView(dialogView)
                .setPositiveButton("Generate", (dialog, which) -> {
                    String studentName = inputName.getText().toString().trim();
                    String courseName = inputDomain.getText().toString().trim();

                    if (studentName.isEmpty() || courseName.isEmpty()) {
                        Toast.makeText(this, "Both fields are required!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    openCertificateActivity(studentName, courseName);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void openCertificateActivity(String studentName, String courseName) {
        String completionDate = new java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale.getDefault())
                .format(new java.util.Date());

        Intent intent = new Intent(ResultActivity.this, CertificateActivity.class);
        intent.putExtra("studentName", studentName);
        intent.putExtra("courseName", courseName);
        intent.putExtra("completionDate", completionDate);
        startActivity(intent);
    }

}
