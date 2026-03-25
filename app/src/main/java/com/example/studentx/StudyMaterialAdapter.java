package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudyMaterialAdapter extends RecyclerView.Adapter<StudyMaterialAdapter.MaterialViewHolder> {

    private Context context;
    private List<StudyMaterial> materialList;

    public StudyMaterialAdapter(Context context, List<StudyMaterial> materialList) {
        this.context = context;
        this.materialList = materialList;
    }

    @NonNull
    @Override
    public MaterialViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_study_material, parent, false);
        return new MaterialViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MaterialViewHolder holder, int position) {
        StudyMaterial material = materialList.get(position);
        holder.txtTitle.setText(material.getTitle());
        holder.txtSubject.setText(material.getSubject());

        // ✅ Set the upload date dynamically
        holder.txtUploadInfo.setText("Uploaded: " + material.getUploadDate());

        holder.btnOpenPdf.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(material.getPdfUrl()));
            context.startActivity(intent);
        });
    }


    @Override
    public int getItemCount() {
        return materialList.size();
    }

    public static class MaterialViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtSubject, txtUploadInfo;
        Button btnOpenPdf;

        public MaterialViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.textMaterialTitle);
            txtSubject = itemView.findViewById(R.id.textSubject);
            txtUploadInfo = itemView.findViewById(R.id.textMaterialInfo); // 👈 Add this
            btnOpenPdf = itemView.findViewById(R.id.btnOpenPdf);
        }
    }

}
