package com.example.studentx;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class DeleteStudentAdapter extends RecyclerView.Adapter<DeleteStudentAdapter.ViewHolder> {

    private Context context;
    private ArrayList<Enrolled> enrolledList;
    private ArrayList<Enrolled> originalList; // Full copy for filtering

    public DeleteStudentAdapter(Context context, ArrayList<Enrolled> enrolledList) {
        this.context = context;
        this.enrolledList = enrolledList;
        this.originalList = new ArrayList<>(enrolledList);
    }

    public void setOriginalList(ArrayList<Enrolled> list) {
        this.originalList = list;
    }

    // Filter method
    public void filter(String text) {
        enrolledList.clear();
        if (text.isEmpty()) {
            enrolledList.addAll(originalList);
        } else {
            text = text.toLowerCase();
            for (Enrolled e : originalList) {
                if (e.getStudentName().toLowerCase().contains(text) ||
                        e.getStudentEmail().toLowerCase().contains(text) ||
                        e.getCourseTitle().toLowerCase().contains(text)) {
                    enrolledList.add(e);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_enrolled_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Enrolled student = enrolledList.get(position);

        holder.txtStudentName.setText(student.getStudentName());
        holder.txtStudentEmail.setText(student.getStudentEmail());
        holder.txtCourseTitle.setText("Course: " + student.getCourseTitle());
        holder.txtBatchId.setText("Batch ID: " + student.getBatchId());

        holder.btnDeleteStudent.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Student")
                    .setMessage("Are you sure you want to delete " + student.getStudentName() + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("enrolled")
                                .child(student.getStudentId())
                                .child(student.getCourseId());
                        ref.removeValue().addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Student deleted", Toast.LENGTH_SHORT).show();
                            enrolledList.remove(position);
                            notifyItemRemoved(position);
                        }).addOnFailureListener(e -> {
                            Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                        });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return enrolledList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtStudentName, txtStudentEmail, txtCourseTitle, txtBatchId;
        Button btnDeleteStudent;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtStudentName = itemView.findViewById(R.id.txtStudentName);
            txtStudentEmail = itemView.findViewById(R.id.txtStudentEmail);
            txtCourseTitle = itemView.findViewById(R.id.txtCourseTitle);
            txtBatchId = itemView.findViewById(R.id.txtBatchId);
            btnDeleteStudent = itemView.findViewById(R.id.btnDeleteStudent);
        }
    }
}
