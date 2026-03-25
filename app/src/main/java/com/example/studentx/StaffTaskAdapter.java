package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StaffTaskAdapter extends RecyclerView.Adapter<StaffTaskAdapter.TaskViewHolder> {

    private Context context;
    private List<StaffTask> taskList;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEdit(StaffTask task);
        void onDelete(StaffTask task);
    }

    public StaffTaskAdapter(Context context, List<StaffTask> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_staff_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        StaffTask task = taskList.get(position);

        holder.textStaffName.setText(task.getStaffName());
        holder.textStaffRole.setText(task.getStaffRole());
        holder.textTitle.setText(task.getTitle());
        holder.textDesc.setText(task.getDescription());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(task);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(task);
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public void updateTask(StaffTask oldTask, StaffTask newTask) {
        int index = taskList.indexOf(oldTask);
        if (index != -1) {
            taskList.set(index, newTask);
            notifyItemChanged(index);
        }
    }

    public void removeTask(StaffTask task) {
        int index = taskList.indexOf(task);
        if (index != -1) {
            taskList.remove(index);
            notifyItemRemoved(index);
        }
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textStaffName, textStaffRole, textTitle, textDesc;
        Button btnEdit, btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textStaffName = itemView.findViewById(R.id.textViewStaffName);
            textStaffRole = itemView.findViewById(R.id.textViewStaffRole);
            textTitle = itemView.findViewById(R.id.textViewTaskTitle);
            textDesc = itemView.findViewById(R.id.textViewTaskDesc);
            btnEdit = itemView.findViewById(R.id.btnEditTask);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
