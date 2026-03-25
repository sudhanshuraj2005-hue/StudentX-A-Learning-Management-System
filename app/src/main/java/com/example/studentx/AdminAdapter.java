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



public class AdminAdapter extends RecyclerView.Adapter<AdminAdapter.AdminViewHolder> {

    // Callback interface for edit/delete actions
    public interface OnAdminActionListener {
        void onEdit(Admin admin);
        void onDelete(Admin admin);
    }

    private Context context;
    private List<Admin> adminList;
    private OnAdminActionListener listener;

    public AdminAdapter(Context context, List<Admin> adminList, OnAdminActionListener listener) {
        this.context = context;
        this.adminList = adminList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin, parent, false);
        return new AdminViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        Admin admin = adminList.get(position);

        // Bind admin data
        holder.textName.setText(admin.getName());
        holder.textEmail.setText(admin.getEmail());
        holder.textRole.setText(admin.getRole());

        // Set click listeners
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(admin));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(admin));
    }

    @Override
    public int getItemCount() {
        return adminList.size();
    }

    // ViewHolder class
    static class AdminViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textEmail, textRole;
        Button btnEdit, btnDelete;

        public AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textAdminName);
            textEmail = itemView.findViewById(R.id.textAdminEmail);
            textRole = itemView.findViewById(R.id.textAdminRole);
            btnEdit = itemView.findViewById(R.id.btnEditAdmin);
            btnDelete = itemView.findViewById(R.id.btnDeleteAdmin);
        }
    }
}
