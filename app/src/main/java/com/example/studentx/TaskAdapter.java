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

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<MentorTask> taskList;
    private OnTaskActionListener listener;

    public interface OnTaskActionListener {
        void onEdit(MentorTask task);
        void onDelete(MentorTask task);
    }

    public TaskAdapter(Context context, List<MentorTask> taskList, OnTaskActionListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        MentorTask task = taskList.get(position);

        holder.textMentorName.setText(task.getMentorName());
        holder.textMentorRole.setText(task.getMentorRole());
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

    // Helper to update a task immediately
    public void updateTask(MentorTask oldTask, MentorTask newTask) {
        int index = taskList.indexOf(oldTask);
        if (index != -1) {
            taskList.set(index, newTask);
            notifyItemChanged(index);
        }
    }

    // Helper to remove a task immediately
    public void removeTask(MentorTask task) {
        int index = taskList.indexOf(task);
        if (index != -1) {
            taskList.remove(index);
            notifyItemRemoved(index);
        }
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textMentorName, textMentorRole, textTitle, textDesc;
        Button btnEdit, btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textMentorName = itemView.findViewById(R.id.textViewMentorName);
            textMentorRole = itemView.findViewById(R.id.textViewMentorRole);
            textTitle = itemView.findViewById(R.id.textViewTaskTitle);
            textDesc = itemView.findViewById(R.id.textViewTaskDesc);
            btnEdit = itemView.findViewById(R.id.btnEditTask);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }
    }
}
