package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

    Context context;
    List<AssignmentModel> assignmentList;

    public AssignmentAdapter(Context context, List<AssignmentModel> assignmentList) {
        this.context = context;
        this.assignmentList = assignmentList;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.assignment_card, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        AssignmentModel model = assignmentList.get(position);
        holder.title.setText(model.getTitle());
        holder.dueDate.setText("Due: " + model.getDueDate());
        holder.subject.setText(model.getSubject());

        // Open PDF on clicking either label or icon
        View.OnClickListener openPdfListener = v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(model.getPdfUrl()));
            context.startActivity(intent);
        };

        holder.viewPdf.setOnClickListener(openPdfListener);
        holder.icon.setOnClickListener(openPdfListener);
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    public static class AssignmentViewHolder extends RecyclerView.ViewHolder {
        TextView title, dueDate, subject;
        TextView viewPdf;
        ImageView icon;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textAssignmentTitle);
            dueDate = itemView.findViewById(R.id.textAssignmentDesc);
            subject = itemView.findViewById(R.id.textSubject);
            viewPdf = itemView.findViewById(R.id.textFileLabel);
            icon = itemView.findViewById(R.id.btnViewAssignment);
        }
    }
}
