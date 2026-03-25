package com.example.studentx;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PerformanceAdapter extends RecyclerView.Adapter<PerformanceAdapter.ViewHolder> {

    private List<PerformanceModel> performanceList;

    public PerformanceAdapter(List<PerformanceModel> performanceList) {
        this.performanceList = performanceList;
    }

    @NonNull
    @Override
    public PerformanceAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_performance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PerformanceAdapter.ViewHolder holder, int position) {
        PerformanceModel model = performanceList.get(position);
        holder.tvCourseTitle.setText(model.courseTitle);
        holder.tvPunctuality.setText("Punctuality: " + model.punctuality);
        holder.tvAssignment.setText("Assignment: " + model.assignment);
        holder.tvAttendance.setText("Attendance: " + model.attendance);
        holder.tvBehavior.setText("Behavior: " + model.behavior);
        holder.tvOverall.setText("Overall: " + model.overall);
    }

    @Override
    public int getItemCount() {
        return performanceList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCourseTitle, tvPunctuality, tvAssignment, tvAttendance, tvBehavior, tvOverall;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCourseTitle = itemView.findViewById(R.id.tvCourseTitle);
            tvPunctuality  = itemView.findViewById(R.id.tvPunctuality);
            tvAssignment   = itemView.findViewById(R.id.tvAssignment);
            tvAttendance   = itemView.findViewById(R.id.tvAttendance);
            tvBehavior     = itemView.findViewById(R.id.tvBehavior);
            tvOverall      = itemView.findViewById(R.id.tvOverall);
        }
    }
}
