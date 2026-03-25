package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class SubjectCourseAdapter extends RecyclerView.Adapter<SubjectCourseAdapter.SubjectViewHolder> {

    private Context context;
    private List<SubjectCourse> subjectList;

    public SubjectCourseAdapter(Context context, List<SubjectCourse> subjectList) {
        this.context = context;
        this.subjectList = subjectList;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_subject_course, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        SubjectCourse course = subjectList.get(position);

        // ✅ Fetch courseId correctly
        String courseId = course.getCourseId();

        // Bind basic info
        holder.subjectTitle.setText(course.getTitle());
        holder.subjectInstructor.setText(course.getInstructor());
        holder.subjectPrice.setText("₹" + course.getPrice());
        holder.subjectRating.setRating(course.getRating());
        holder.subjectDescription.setText(course.getAboutCourse());

        // Load image using Glide
        Glide.with(context)
                .load(course.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.subjectImage);

        // On item click → go to CourseDetailActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CourseDetailActivity.class);

            // ✅ Pass CourseId
            intent.putExtra("courseId", courseId);

            // Pass other details
            intent.putExtra("title", course.getTitle());
            intent.putExtra("instructor", course.getInstructor());
            intent.putExtra("price", course.getPrice());
            intent.putExtra("rating", course.getRating());
            intent.putExtra("aboutCourse", course.getAboutCourse());
            intent.putExtra("imageUrl", course.getImageUrl());
            intent.putExtra("whatYouLearn", course.getWhatYouLearn());
            intent.putExtra("videoUrl", course.getVideoUrl());
            intent.putExtra("detailDescription", course.getDetailDescription());
            intent.putExtra("whatYouWillLearn", course.getWhatYouWillLearn());
            intent.putExtra("requirements", course.getRequirements());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return subjectList.size();
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {
        ImageView subjectImage;
        TextView subjectTitle, subjectInstructor, subjectPrice, subjectDescription;
        RatingBar subjectRating;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            subjectImage = itemView.findViewById(R.id.subjectImage);
            subjectTitle = itemView.findViewById(R.id.subjectTitle);
            subjectInstructor = itemView.findViewById(R.id.subjectInstructor);
            subjectPrice = itemView.findViewById(R.id.subjectPrice);
            subjectDescription = itemView.findViewById(R.id.subjectDescription);
            subjectRating = itemView.findViewById(R.id.subjectRating);
        }
    }
}
