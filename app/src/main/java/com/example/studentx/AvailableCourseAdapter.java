package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class AvailableCourseAdapter extends RecyclerView.Adapter<AvailableCourseAdapter.CourseViewHolder> {
    private Context context;
    private List<Course> courseList;
    private String userId; // ✅ Added

    // ✅ Updated constructor
    public AvailableCourseAdapter(Context context, List<Course> courseList, String userId) {
        this.context = context;
        this.courseList = courseList;
        this.userId = userId;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_course_card, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = courseList.get(position);

        // Title
        holder.title.setText(course.getTitle() != null && !course.getTitle().isEmpty()
                ? course.getTitle() : "Untitled Course");

        // Instructor
        holder.instructor.setText(course.getInstructor() != null && !course.getInstructor().isEmpty()
                ? course.getInstructor() : "Unknown Instructor");

        // Rating
        holder.rating.setText(String.valueOf(course.getRating()));

        // Price
        holder.price.setText(course.getPrice() != null && !course.getPrice().isEmpty()
                ? course.getPrice() : "Free");

        // Load image
        Glide.with(context)
                .load(course.getImageUrl())
                .placeholder(R.drawable.ic_profile_placeholder) // fallback
                .into(holder.imageView);

        // ✅ Example use of userId (for tracking or DB actions)
        holder.itemView.setOnClickListener(v -> {
            // Example: open course details with userId
            // Toast.makeText(context, "User: " + userId + " clicked " + course.getTitle(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView title, instructor, rating, price;
        ImageView imageView;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.courseTitle);
            instructor = itemView.findViewById(R.id.courseInstructor);
            rating = itemView.findViewById(R.id.courseRating);
            price = itemView.findViewById(R.id.coursePrice);
            imageView = itemView.findViewById(R.id.courseImage);
        }
    }
}
