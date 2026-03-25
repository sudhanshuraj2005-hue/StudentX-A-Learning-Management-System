package com.example.studentx;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StudentCourseAssignmentAdapter extends RecyclerView.Adapter<StudentCourseAssignmentAdapter.ViewHolder> {

    private Context context;
    private List<StudentCourseAssignment> assignmentList;

    public StudentCourseAssignmentAdapter(Context context, List<StudentCourseAssignment> assignmentList) {
        this.context = context;
        this.assignmentList = assignmentList != null ? assignmentList : new ArrayList<>();
    }

    // ✅ safer way to update list
    public void updateList(List<StudentCourseAssignment> newList) {
        if (newList != null) {
            this.assignmentList.clear();
            this.assignmentList.addAll(newList);
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.detail_assignment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentCourseAssignment assignment = assignmentList.get(position);

        holder.txtTitle.setText(assignment.getTitle() != null ? assignment.getTitle() : "Untitled Assignment");
        holder.txtDesc.setText(assignment.getDescription() != null ? assignment.getDescription() : "No description");

        holder.btnDownload.setOnClickListener(v -> {
            String fileUrl = assignment.getPdfUrl();
            if (fileUrl != null && !fileUrl.isEmpty()) {
                downloadFile(assignment.getTitle(), fileUrl);
            }
        });
    }

    private void downloadFile(String fileName, String url) {
        DownloadManager downloadManager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
        if (downloadManager == null) return;

        Uri uri = Uri.parse(url);
        String safeName = (fileName != null && !fileName.trim().isEmpty()) ? fileName : "assignment";

        // detect file extension from URL if available
        String extension = ".pdf";
        if (url.contains(".")) {
            extension = url.substring(url.lastIndexOf("."));
        }

        DownloadManager.Request request = new DownloadManager.Request(uri);
        request.setTitle(safeName);
        request.setDescription("Downloading assignment...");
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName + extension);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);

        downloadManager.enqueue(request);
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtDesc;
        Button btnDownload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtAssignmentTitle);
            txtDesc = itemView.findViewById(R.id.txtAssignmentDesc);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}
