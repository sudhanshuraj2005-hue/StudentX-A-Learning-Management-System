package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.MaterialViewHolder> {

    private final Context context;
    private final List<LearningResource> materialList;

    public MaterialAdapter(Context context, List<LearningResource> materialList) {
        this.context = context;
        this.materialList = materialList;
    }

    @NonNull
    @Override
    public MaterialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_study_material_available, parent, false);
        return new MaterialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MaterialViewHolder holder, int position) {
        LearningResource resource = materialList.get(position);

        // 1. Bind Material Details
        holder.tvTitle.setText(resource.getTitle());
        holder.tvSubject.setText(String.format("Subject: %s (%s)", resource.getSubject(), resource.getCourseId()));

        // **FIXED: Safely handle date string to prevent StringIndexOutOfBoundsException**
        String fullDate = resource.getUploadDate();
        String displayDate;

        if (fullDate != null && fullDate.length() >= 10) {
            // Safely extract the YYYY-MM-DD part (first 10 characters)
            displayDate = fullDate.substring(0, 10);
        } else if (fullDate != null) {
            // If it exists but is too short (like your length 7 data), display it fully
            displayDate = fullDate;
        } else {
            // Handle case where uploadDate is null
            displayDate = "Unknown Date";
        }

        holder.tvDate.setText(String.format("Uploaded: %s", displayDate));

        // 2. Set File Type Tag
        // Assuming all uploads are PDFs based on your AddMaterialActivity logic
        holder.tvFileType.setText("PDF");

        // 3. Handle Click for Viewing/Downloading (VIEW button)
        holder.btnViewDownload.setOnClickListener(v -> {
            String url = resource.getPdfUrl();
            if (url != null && !url.isEmpty()) {
                // Open the PDF URL in an external app
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(url));
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "Could not open file.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(context, "File URL is missing.", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Handle card click (e.g., to view full details)
        holder.itemView.setOnClickListener(v -> {
            Toast.makeText(context, "Viewing details for: " + resource.getTitle(), Toast.LENGTH_SHORT).show();
            // Implement Intent to view full details activity here
        });
    }

    @Override
    public int getItemCount() {
        return materialList.size();
    }

    // ViewHolder class to hold the item layout views
    public static class MaterialViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvFileType, tvDate;
        MaterialButton btnViewDownload;

        public MaterialViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_material_title);
            tvSubject = itemView.findViewById(R.id.tv_material_subject);
            tvFileType = itemView.findViewById(R.id.tv_file_type);
            tvDate = itemView.findViewById(R.id.tv_date_uploaded);
            btnViewDownload = itemView.findViewById(R.id.btn_view_download);
        }
    }
}