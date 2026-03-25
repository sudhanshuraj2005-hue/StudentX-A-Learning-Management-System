package com.example.studentx;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LessonsAdapter extends RecyclerView.Adapter<LessonsAdapter.LessonViewHolder> {

    private List<String> lessonsList;

    public LessonsAdapter(List<String> lessonsList) {
        this.lessonsList = lessonsList;
    }

    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        holder.tvLessonTitle.setText(lessonsList.get(position));
    }

    @Override
    public int getItemCount() {
        return lessonsList.size();
    }

    static class LessonViewHolder extends RecyclerView.ViewHolder {
        TextView tvLessonTitle;

        LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLessonTitle = itemView.findViewById(R.id.tvLessonTitle);
        }
    }
}
