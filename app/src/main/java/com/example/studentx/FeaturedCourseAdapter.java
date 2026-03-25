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
import com.example.studentx.R;
import com.example.studentx.FeaturedCourse;

import java.util.List;

public class FeaturedCourseAdapter extends RecyclerView.Adapter<FeaturedCourseAdapter.ViewHolder> {

    private List<FeaturedCourse> featuredCourses;
    private Context context;

    public FeaturedCourseAdapter(Context context, List<FeaturedCourse> featuredCourses) {
        this.context = context;
        this.featuredCourses = featuredCourses;
    }

    @NonNull
    @Override
    public FeaturedCourseAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_featured_course, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeaturedCourseAdapter.ViewHolder holder, int position) {
        FeaturedCourse course = featuredCourses.get(position);
        holder.title.setText(course.getTitle());

        Glide.with(context)
                .load(course.getImageUrl())
                .placeholder(R.drawable.ic_profile_placeholder)
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return featuredCourses.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView title;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.featuredImage);
            title = itemView.findViewById(R.id.featuredTitle);
        }
    }
}
