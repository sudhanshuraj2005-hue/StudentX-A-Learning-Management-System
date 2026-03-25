package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;

public class RecommendedAdapter extends RecyclerView.Adapter<RecommendedAdapter.CourseViewHolder> {

    Context context;
    ArrayList<RecommendedModel> list;

    public RecommendedAdapter(Context context, ArrayList<RecommendedModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recommended_card, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        RecommendedModel course = list.get(position);

        // ✅ Set data
        holder.courseTitle.setText(course.getCourseTitle());
        holder.courseDesc.setText(course.getDetails());

        Glide.with(context)
                .load(course.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.courseImage);

        // ✅ Handle card click
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecommendedCourseDetailActivity.class);
            intent.putExtra("courseId", course.getCourseId());
            intent.putExtra("title", course.getCourseTitle());
            intent.putExtra("details", course.getDetails());
            intent.putExtra("imageUrl", course.getImageUrl());
            intent.putExtra("recdescription", course.getRecdescription());
            intent.putExtra("instructor", course.getInstructor());
            intent.putExtra("price", course.getPrice());
            intent.putExtra("rating", course.getRating());
            intent.putExtra("learners", course.getLearners());
            context.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView courseTitle, courseDesc;
        ImageView courseImage;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            courseTitle = itemView.findViewById(R.id.txtCourseTitle);
            courseDesc = itemView.findViewById(R.id.txtCourseDetails);
            courseImage = itemView.findViewById(R.id.imgCourse);
        }
    }
}