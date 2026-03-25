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

public class EnrollmentAdapter extends RecyclerView.Adapter<EnrollmentAdapter.EnrollmentVH> {

    private Context context;
    private List<Enrollment> enrollments;

    public EnrollmentAdapter(Context context, List<Enrollment> enrollments) {
        this.context = context;
        this.enrollments = enrollments;
    }

    @NonNull
    @Override
    public EnrollmentVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_enrolled_course, parent, false);
        return new EnrollmentVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EnrollmentVH holder, int position) {
        Enrollment e = enrollments.get(position);

        holder.title.setText(e.getCourseTitle());
        holder.duration.setText("Duration: " + e.getCourseDuration());
        holder.studentName.setText("Student: " + e.getStudentName());
        holder.date.setText("Enrolled on: " + e.getEnrollmentDate());

        // 🔹 Navigate to EnrolledCourseDetailActivity with data
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EnrolledCourseDetailActivity.class);
            intent.putExtra("courseId", e.getCourseId());
            intent.putExtra("courseTitle", e.getCourseTitle());
            intent.putExtra("courseDuration", e.getCourseDuration());
            intent.putExtra("courseDomain", e.getCourseDomain());
            intent.putExtra("studentName", e.getStudentName());
            intent.putExtra("enrollmentDate", e.getEnrollmentDate());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return enrollments.size();
    }

    static class EnrollmentVH extends RecyclerView.ViewHolder {
        TextView title, duration, studentName, date;

        public EnrollmentVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvCourseTitle);
            duration = itemView.findViewById(R.id.tvDuration);
            studentName = itemView.findViewById(R.id.tvStudent);
            date = itemView.findViewById(R.id.tvDate);
        }
    }
}
