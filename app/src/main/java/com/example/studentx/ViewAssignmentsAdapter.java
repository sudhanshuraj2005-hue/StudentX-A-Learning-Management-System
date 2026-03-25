package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ViewAssignmentsAdapter extends RecyclerView.Adapter<ViewAssignmentsAdapter.AssignmentViewHolder> {

    private Context context;
    private List<AssignmentModel> assignmentList;

    public ViewAssignmentsAdapter(Context context, List<AssignmentModel> assignmentList) {
        this.context = context;
        this.assignmentList = assignmentList;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_assignment_view, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        AssignmentModel assignment = assignmentList.get(position);
        holder.tvTitle.setText(assignment.getTitle());
        holder.tvSubject.setText("Subject: " + assignment.getSubject());
        holder.tvDueDate.setText("Due: " + assignment.getDueDate());
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    static class AssignmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvDueDate;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAssignmentTitle);
            tvSubject = itemView.findViewById(R.id.tvAssignmentSubject);
            tvDueDate = itemView.findViewById(R.id.tvAssignmentDueDate);
        }
    }
}
