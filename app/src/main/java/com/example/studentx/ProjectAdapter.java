package com.example.studentx;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ViewHolder> {

    private List<ProjectModel> projectList;

    public ProjectAdapter(List<ProjectModel> projectList) {
        this.projectList = projectList;
    }

    @NonNull
    @Override
    public ProjectAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_project, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProjectAdapter.ViewHolder holder, int position) {
        ProjectModel model = projectList.get(position);
        holder.tvCourseTitle.setText(model.courseTitle);
        holder.tvProjectName.setText("Project: " + model.projectName);
        holder.tvTechnologies.setText("Technologies: " + model.technologies);
        holder.tvStatus.setText("Status: " + model.status);
        holder.tvDeadline.setText("Deadline: " + model.deadline);
        holder.tvRemarks.setText("Remarks: " + model.remarks);
        holder.tvDescription.setText("Description: " + model.description);
    }

    @Override
    public int getItemCount() {
        return projectList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseTitle, tvProjectName, tvTechnologies, tvStatus, tvDeadline, tvRemarks, tvDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvProjectName = itemView.findViewById(R.id.tvProjectName);
            tvTechnologies = itemView.findViewById(R.id.tvTechnologies);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            tvRemarks = itemView.findViewById(R.id.tvRemarks);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}
