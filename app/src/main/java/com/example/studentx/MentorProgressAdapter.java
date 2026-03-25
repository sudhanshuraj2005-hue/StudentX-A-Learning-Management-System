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

public class MentorProgressAdapter extends RecyclerView.Adapter<MentorProgressAdapter.ProgressViewHolder> {

    private List<Enrollment> enrollmentList;
    private Context context;

    public MentorProgressAdapter(Context context, List<Enrollment> enrollmentList) {
        this.context = context;
        this.enrollmentList = enrollmentList;
    }

    @NonNull
    @Override
    public ProgressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_enrollment, parent, false);
        return new ProgressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProgressViewHolder holder, int position) {
        Enrollment enrollment = enrollmentList.get(position);


        holder.tvStudentName.setText(enrollment.getStudentName());
        holder.tvStudentRoll.setText("Roll No: " + enrollment.getStudentRoll());
        holder.tvStudentCollege.setText("College: " + enrollment.getStudentCollege());
        holder.tvCourseTitle.setText("Course: " + enrollment.getCourseTitle());
        holder.tvCourseDomain.setText("Domain: " + enrollment.getCourseDomain());
        holder.tvCourseDuration.setText("Duration: " + enrollment.getCourseDuration());
        holder.tvEnrollmentDate.setText("Enrolled on: " + enrollment.getEnrollmentDate());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, StudentOptionsActivity.class);
            intent.putExtra("studentId", enrollment.getStudentId());
            intent.putExtra("studentName", enrollment.getStudentName());
            intent.putExtra("studentRoll", enrollment.getStudentRoll());
            intent.putExtra("studentCollege", enrollment.getStudentCollege());
            intent.putExtra("courseId", enrollment.getCourseId()); // <--- add this
            intent.putExtra("courseTitle", enrollment.getCourseTitle());
            intent.putExtra("courseDomain", enrollment.getCourseDomain());
            intent.putExtra("courseDuration", enrollment.getCourseDuration());
            intent.putExtra("enrollmentDate", enrollment.getEnrollmentDate());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return enrollmentList != null ? enrollmentList.size() : 0;
    }

    public static class ProgressViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvStudentRoll, tvStudentCollege,
                tvCourseTitle, tvCourseDomain, tvCourseDuration, tvEnrollmentDate;

        public ProgressViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentRoll = itemView.findViewById(R.id.tvStudentRoll);
            tvStudentCollege = itemView.findViewById(R.id.tvStudentCollege);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCourseDomain = itemView.findViewById(R.id.tvCourseDomain);
            tvCourseDuration = itemView.findViewById(R.id.tvCourseDuration);
            tvEnrollmentDate = itemView.findViewById(R.id.tvEnrollmentDate);
        }
    }
}
