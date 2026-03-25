package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class DeleteAssignmentsAdapter extends RecyclerView.Adapter<DeleteAssignmentsAdapter.DeleteViewHolder> {

    private Context context;
    private List<AssignmentModel> assignmentList;

    public DeleteAssignmentsAdapter(Context context, List<AssignmentModel> assignmentList) {
        this.context = context;
        this.assignmentList = assignmentList;
    }

    @NonNull
    @Override
    public DeleteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_assignment_delete, parent, false);
        return new DeleteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeleteViewHolder holder, int position) {
        AssignmentModel assignment = assignmentList.get(position);
        holder.tvTitle.setText(assignment.getTitle());
        holder.tvSubject.setText("Subject: " + assignment.getSubject());
        holder.tvDueDate.setText("Due: " + assignment.getDueDate());

        holder.btnDelete.setOnClickListener(v -> {
            // Delete assignment from Firebase
            FirebaseDatabase.getInstance().getReference("Assignments")
                    .orderByChild("title").equalTo(assignment.getTitle())
                    .get().addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null) {
                            for (var ds : task.getResult().getChildren()) {
                                ds.getRef().removeValue();
                            }
                            Toast.makeText(context, "Assignment deleted", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    static class DeleteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvDueDate;
        Button btnDelete;

        public DeleteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAssignmentTitle);
            tvSubject = itemView.findViewById(R.id.tvAssignmentSubject);
            tvDueDate = itemView.findViewById(R.id.tvAssignmentDueDate);
            btnDelete = itemView.findViewById(R.id.btnDeleteAssignmentItem);
        }
    }
}
