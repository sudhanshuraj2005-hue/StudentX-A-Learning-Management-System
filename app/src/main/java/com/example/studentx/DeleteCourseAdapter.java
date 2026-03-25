package com.example.studentx;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class DeleteCourseAdapter extends RecyclerView.Adapter<DeleteCourseAdapter.CourseViewHolder> {

    private Context context;
    private List<SubjectModel> courseList;
    private OnCourseActionListener listener;

    public DeleteCourseAdapter(Context context, List<SubjectModel> courseList, OnCourseActionListener listener) {
        this.context = context;
        this.courseList = courseList;
        this.listener = listener;
    }

    public interface OnCourseActionListener {
        void onDelete(SubjectModel course);
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_courses_card, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        SubjectModel course = courseList.get(position);
        holder.textTitle.setText(course.getTitle());
        holder.textInstructor.setText("Instructor: " + course.getInstructor());

        holder.btnDelete.setOnClickListener(v -> {
            // Show warning confirmation dialog
            new AlertDialog.Builder(context)
                    .setTitle("Delete Course")
                    .setMessage("Are you sure you want to delete \"" + course.getTitle() + "\"?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        // Delete from Firebase
                        DatabaseReference coursesRef = FirebaseDatabase.getInstance().getReference("Courses");
                        coursesRef.child(course.getId()).removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                // Remove from local list safely
                                int currentPosition = courseList.indexOf(course);
                                if (currentPosition != -1) {
                                    courseList.remove(currentPosition);
                                    notifyItemRemoved(currentPosition);
                                    notifyItemRangeChanged(currentPosition, courseList.size());
                                    Toast.makeText(context, "Deleted: " + course.getTitle(), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(context, "Failed to delete: " + course.getTitle(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textInstructor;
        Button btnDelete;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textCourseTitle);
            textInstructor = itemView.findViewById(R.id.textCourseInstructor);
            btnDelete = itemView.findViewById(R.id.btnDeleteCourse);
        }
    }
}
