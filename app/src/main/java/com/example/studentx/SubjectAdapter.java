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

import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    private final Context context;
    private final List<SubjectModel> subjectList;

    public SubjectAdapter(Context context, List<SubjectModel> subjectList) {
        this.context = context;
        this.subjectList = subjectList;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_subject_card, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        SubjectModel subject = subjectList.get(position);

        // ✅ Set data
        holder.subjectTitle.setText(subject.getTitle());

        Glide.with(context)
                .load(subject.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.subjectImage);

        // ✅ Item click → open CourseDetailActivity with full data
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CourseDetailActivity.class);

            // ⚡ FIXED: Send courseId instead of id
            intent.putExtra("courseId", subject.getId());

            // Sending all subject/course fields
            intent.putExtra("title", subject.getTitle());
            intent.putExtra("instructor", subject.getInstructor());
            intent.putExtra("price", subject.getPrice());
            intent.putExtra("rating", subject.getRating());
            intent.putExtra("aboutCourse", subject.getAboutCourse());
            intent.putExtra("whatYouLearn", subject.getWhatYouLearn());
            intent.putExtra("videoUrl", subject.getVideoUrl());
            intent.putExtra("detailDescription", subject.getDetailDescription());
            intent.putExtra("requirements", subject.getRequirements());
            intent.putExtra("imageUrl", subject.getImageUrl());

            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return subjectList.size();
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {
        TextView subjectTitle;
        ImageView subjectImage;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            subjectTitle = itemView.findViewById(R.id.subjectTitle);
            subjectImage = itemView.findViewById(R.id.subjectImage);
        }
    }
}
