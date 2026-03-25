package com.example.studentx;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView txtQuestion, txtQuestionCounter;
    private RadioGroup radioGroupOptions;
    private RadioButton option1, option2, option3, option4;
    private Button btnNext, btnSubmit;

    private List<Question> questionList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;

    private String domain, quizId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        txtQuestion = findViewById(R.id.txtQuestion);
        txtQuestionCounter = findViewById(R.id.txtQuestionCounter);
        radioGroupOptions = findViewById(R.id.radioGroupOptions);
        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);

        // ✅ Get values from Intent
        domain = getIntent().getStringExtra("domain");
        quizId = getIntent().getStringExtra("quizId");

        if (domain == null || quizId == null) {
            Toast.makeText(this, "Invalid Quiz Data!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchQuestions();

        btnNext.setOnClickListener(v -> {
            int selectedId = radioGroupOptions.getCheckedRadioButtonId();

            if (selectedId == -1) {

                Toast.makeText(QuizActivity.this, "Please select an answer!", Toast.LENGTH_SHORT).show();
                return;
            }


            checkAnswer();
            currentQuestionIndex++;
            if (currentQuestionIndex < questionList.size()) {
                loadQuestion();
            } else {
                btnNext.setVisibility(View.GONE);
                btnSubmit.setVisibility(View.VISIBLE);
            }
        });


        btnSubmit.setOnClickListener(v -> {
            checkAnswer();
            // ✅ Go to result screen instead of crashing
            Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("total", questionList.size());
            startActivity(intent);
            finish();
        });
    }

    private void fetchQuestions() {
        FirebaseDatabase.getInstance().getReference("Quizzes")
                .child(domain).child(quizId).child("questions")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        questionList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Question q = data.getValue(Question.class);
                            if (q != null) {
                                questionList.add(q);
                            }
                        }
                        if (!questionList.isEmpty()) {
                            loadQuestion();
                        } else {
                            Toast.makeText(QuizActivity.this, "No questions found!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(QuizActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadQuestion() {
        if (currentQuestionIndex < 0 || currentQuestionIndex >= questionList.size()) {
            return;
        }

        Question q = questionList.get(currentQuestionIndex);
        txtQuestion.setText(q.getQuestion());
        option1.setText(q.getOptionA());
        option2.setText(q.getOptionB());
        option3.setText(q.getOptionC());
        option4.setText(q.getOptionD());

        txtQuestionCounter.setText("Question " + (currentQuestionIndex + 1) + "/" + questionList.size());
        radioGroupOptions.clearCheck();
    }

    private void checkAnswer() {
        // 🔒 Prevent crash if index is invalid
        if (currentQuestionIndex < 0 || currentQuestionIndex >= questionList.size()) {
            return;
        }

        int selectedId = radioGroupOptions.getCheckedRadioButtonId();
        if (selectedId == -1) return; // no option selected

        String selectedAnswer = "";
        if (selectedId == R.id.option1) selectedAnswer = option1.getText().toString();
        else if (selectedId == R.id.option2) selectedAnswer = option2.getText().toString();
        else if (selectedId == R.id.option3) selectedAnswer = option3.getText().toString();
        else if (selectedId == R.id.option4) selectedAnswer = option4.getText().toString();

        if (selectedAnswer.equals(questionList.get(currentQuestionIndex).getAnswer())) {
            score++;
        }
    }
}
