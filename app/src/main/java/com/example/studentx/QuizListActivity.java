package com.example.studentx;

import android.os.Bundle;
import android.widget.TextView;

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

public class QuizListActivity extends AppCompatActivity {

    private RecyclerView recyclerQuizzes;
    private QuizAdapter adapter;
    private List<Quiz> quizList;
    private TextView txtSelectedDomain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_list);

        txtSelectedDomain = findViewById(R.id.txtSelectedDomain);
        recyclerQuizzes = findViewById(R.id.recyclerQuizzes);
        recyclerQuizzes.setLayoutManager(new LinearLayoutManager(this));

        quizList = new ArrayList<>();
        adapter = new QuizAdapter(this, quizList);
        recyclerQuizzes.setAdapter(adapter);

        String domainName = getIntent().getStringExtra("domainName");
        txtSelectedDomain.setText("Domain: " + domainName);

        fetchQuizzes(domainName);
    }

    private void fetchQuizzes(String domainName) {
        FirebaseDatabase.getInstance().getReference("Quizzes").child(domainName)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        quizList.clear();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Quiz quiz = data.getValue(Quiz.class);
                            if (quiz != null) {
                                quiz.setId(data.getKey());
                                quiz.setDomain(domainName);
                                quizList.add(quiz);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }
}
