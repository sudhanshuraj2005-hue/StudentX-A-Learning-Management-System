package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.QuizViewHolder> {

    private Context context;
    private List<Quiz> quizList;

    public QuizAdapter(Context context, List<Quiz> quizList) {
        this.context = context;
        this.quizList = quizList;
    }

    @NonNull
    @Override
    public QuizViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_quiz, parent, false);
        return new QuizViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull QuizViewHolder holder, int position) {
        Quiz quiz = quizList.get(position);

        holder.txtQuizTitle.setText(quiz.getTitle());
        holder.txtQuizDesc.setText(quiz.getDescription());
        holder.txtQuizDuration.setText("⏱ " + quiz.getDuration());
        holder.txtQuizQuestions.setText(quiz.getTotalQuestions() + " Questions");

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, QuizActivity.class);
            intent.putExtra("domain", quiz.getDomain());
            intent.putExtra("quizId", quiz.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return quizList.size();
    }

    public static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView txtQuizTitle, txtQuizDesc, txtQuizDuration, txtQuizQuestions;

        public QuizViewHolder(@NonNull View itemView) {
            super(itemView);
            txtQuizTitle = itemView.findViewById(R.id.txtQuizTitle);
            txtQuizDesc = itemView.findViewById(R.id.txtQuizDesc);
            txtQuizDuration = itemView.findViewById(R.id.txtQuizDuration);
            txtQuizQuestions = itemView.findViewById(R.id.txtQuizQuestions);
        }
    }
}
