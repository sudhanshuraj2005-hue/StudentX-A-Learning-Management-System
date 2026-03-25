package com.example.studentx;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.StaffViewHolder> {

    private Context context;
    private List<Staff> staffList;
    private DatabaseReference staffRef;

    public StaffAdapter(Context context, List<Staff> staffList, DatabaseReference staffRef) {
        this.context = context;
        this.staffList = staffList;
        this.staffRef = staffRef;
    }

    @NonNull
    @Override
    public StaffViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_staff, parent, false);
        return new StaffViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffViewHolder holder, int position) {
        Staff staff = staffList.get(position);
        holder.tvName.setText(staff.getName());
        holder.tvRole.setText(staff.getRole());
        holder.tvEmail.setText(staff.getEmail());

        // EDIT button
        holder.btnEdit.setOnClickListener(v -> showEditDialog(staff, position));

        // DELETE button
        holder.btnDelete.setOnClickListener(v -> {
            staffRef.child(staff.getId()).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(context, "Staff deleted", Toast.LENGTH_SHORT).show();
                        staffList.remove(position);
                        notifyItemRemoved(position);
                    })
                    .addOnFailureListener(e -> Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });
    }

    private void showEditDialog(Staff staff, int position) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        EditText etName = new EditText(context);
        etName.setText(staff.getName());
        etName.setHint("Staff Name");
        layout.addView(etName);

        EditText etRole = new EditText(context);
        etRole.setText(staff.getRole());
        etRole.setHint("Staff Role");
        layout.addView(etRole);

        EditText etEmail = new EditText(context);
        etEmail.setText(staff.getEmail());
        etEmail.setHint("Staff Email");
        layout.addView(etEmail);

        EditText etPassword = new EditText(context);
        etPassword.setText(staff.getPassword());
        etPassword.setHint("Password");
        layout.addView(etPassword);

        new AlertDialog.Builder(context)
                .setTitle("Edit Staff")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {
                    staff.setName(etName.getText().toString().trim());
                    staff.setRole(etRole.getText().toString().trim());
                    staff.setEmail(etEmail.getText().toString().trim());
                    staff.setPassword(etPassword.getText().toString().trim());

                    // Update Firebase
                    staffRef.child(staff.getId()).setValue(staff)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(context, "Staff updated", Toast.LENGTH_SHORT).show();
                                staffList.set(position, staff);
                                notifyItemChanged(position);
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return staffList.size();
    }

    static class StaffViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRole, tvEmail;
        Button btnEdit, btnDelete;

        public StaffViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStaffName);
            tvRole = itemView.findViewById(R.id.tvStaffRole);
            tvEmail = itemView.findViewById(R.id.tvStaffEmail);
            btnEdit = itemView.findViewById(R.id.btnAdd);    // matches your layout
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
