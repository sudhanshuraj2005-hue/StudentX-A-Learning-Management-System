package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class UnassignedStudentAdapter extends RecyclerView.Adapter<UnassignedStudentAdapter.ViewHolder> {

    private Context context;
    private ArrayList<UnassignedStudent> students;
    private OnAssignBatchClickListener listener;

    public UnassignedStudentAdapter(Context context, ArrayList<UnassignedStudent> students) {
        this.context = context;
        this.students = students;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_unassigned_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UnassignedStudent student = students.get(position);

        holder.tvStudentName.setText(student.getStudentName());
        holder.tvStudentRoll.setText("Roll No: " + student.getStudentRoll());
        holder.tvStudentEmail.setText("Email: " + student.getStudentEmail());
        holder.tvStudentCollege.setText("College: " + student.getStudentCollege());

        holder.tvCourseId.setText("Course ID: " + student.getCourseId());
        holder.tvCourseTitle.setText("Course: " + student.getCourseTitle());
        holder.tvCourseDuration.setText("Duration: " + student.getCourseDuration());

        // Assign Batch button click
        holder.btnAssignBatch.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAssignBatchClicked(student, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvStudentRoll, tvStudentEmail, tvStudentCollege;
        TextView tvCourseId, tvCourseTitle, tvCourseDuration;
        Button btnAssignBatch;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvStudentRoll = itemView.findViewById(R.id.tvStudentRoll);
            tvStudentEmail = itemView.findViewById(R.id.tvStudentEmail);
            tvStudentCollege = itemView.findViewById(R.id.tvStudentCollege);
            tvCourseId = itemView.findViewById(R.id.tvCourseId);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvCourseDuration = itemView.findViewById(R.id.tvCourseDuration);
            btnAssignBatch = itemView.findViewById(R.id.btnAssignBatch);
        }
    }

    // Callback interface for Assign Batch action
    public interface OnAssignBatchClickListener {
        void onAssignBatchClicked(UnassignedStudent student, int position);
    }

    // Setter to assign the listener
    public void setOnAssignBatchClickListener(OnAssignBatchClickListener listener) {
        this.listener = listener;
    }
}
