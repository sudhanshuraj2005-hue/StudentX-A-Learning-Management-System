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

public class EnrolledAdapter extends RecyclerView.Adapter<EnrolledAdapter.StudentViewHolder> {

    private List<Enrolled> studentList;
    private Context context;

    public EnrolledAdapter(Context context, List<Enrolled> studentList) {
        this.context = context;
        this.studentList = studentList;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Enrolled student = studentList.get(position);

        // Bind data
        holder.txtName.setText(student.getStudentName() != null ? student.getStudentName() : "N/A");
        holder.txtEmail.setText(student.getStudentEmail() != null ? student.getStudentEmail() : "N/A");
        holder.txtPhone.setText(student.getStudentPhone() != null ? student.getStudentPhone() : "N/A");
        holder.txtCollegeRoll.setText("College: " +
                (student.getStudentCollege() != null ? student.getStudentCollege() : "N/A") +
                " | Roll: " +
                (student.getStudentRoll() != null ? student.getStudentRoll() : "N/A"));
        holder.txtCourse.setText(student.getCourseTitle() != null ? student.getCourseTitle() : "N/A");

        // On item click -> open StudentOptionsActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, StudentOptionsActivity.class);
            intent.putExtra("studentId", student.getStudentId()); // <-- Pass UID
            intent.putExtra("studentName", student.getStudentName());
            intent.putExtra("studentRoll", student.getStudentRoll());
            intent.putExtra("studentCollege", student.getStudentCollege());
            intent.putExtra("studentEmail", student.getStudentEmail());
            intent.putExtra("studentPhone", student.getStudentPhone());
            intent.putExtra("courseId", student.getCourseId());
            intent.putExtra("courseTitle", student.getCourseTitle());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return studentList != null ? studentList.size() : 0;
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtEmail, txtPhone, txtCollegeRoll, txtCourse;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtStudentName);
            txtEmail = itemView.findViewById(R.id.txtStudentEmail);
            txtPhone = itemView.findViewById(R.id.txtStudentPhone);
            txtCollegeRoll = itemView.findViewById(R.id.txtStudentCollegeRoll);
            txtCourse = itemView.findViewById(R.id.txtStudentCourse);
        }
    }
}
