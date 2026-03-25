package com.example.studentx;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class QuizQuestionsActivity extends AppCompatActivity {

    private RecyclerView recyclerQuestions;
    private QuestionAdapter adapter;
    private List<Question> questionList;
    private TextView txtQuizTitle;
    private Button btnSubmitQuiz;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_questions);

        txtQuizTitle = findViewById(R.id.txtQuizTitle);
        recyclerQuestions = findViewById(R.id.recyclerQuestions);
        btnSubmitQuiz = findViewById(R.id.btnSubmitQuiz);

        recyclerQuestions.setLayoutManager(new LinearLayoutManager(this));
        questionList = new ArrayList<>();
        adapter = new QuestionAdapter(this, questionList);
        recyclerQuestions.setAdapter(adapter);

        String domainName = getIntent().getStringExtra("domainName");
        String quizId = getIntent().getStringExtra("quizId");

        txtQuizTitle.setText("Quiz: " + quizId);

        fetchQuestions(domainName, quizId);

        btnSubmitQuiz.setOnClickListener(v -> {
            Toast.makeText(this, "Quiz Submitted!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void fetchQuestions(String domainName, String quizId) {
        FirebaseDatabase.getInstance().getReference("Quizzes")
                .child(domainName).child(quizId).child("questions")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        questionList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Question q = data.getValue(Question.class);
                            questionList.add(q);
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }
}
