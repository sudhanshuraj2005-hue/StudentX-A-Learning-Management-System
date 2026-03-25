package com.example.studentx;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewAdminsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewAdmins;
    private AdminAdapter adminAdapter;
    private List<Admin> adminList;
    private DatabaseReference adminsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_admins);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.role_top_bar));
        }
        recyclerViewAdmins = findViewById(R.id.recyclerViewAdmins);
        recyclerViewAdmins.setLayoutManager(new LinearLayoutManager(this));

        adminList = new ArrayList<>();
        adminAdapter = new AdminAdapter(this, adminList, new AdminAdapter.OnAdminActionListener() {
            @Override
            public void onEdit(Admin admin) {
                showEditAdminDialog(admin);
            }

            @Override
            public void onDelete(Admin admin) {
                deleteAdmin(admin);
            }
        });
        recyclerViewAdmins.setAdapter(adminAdapter);

        // Firebase reference
        adminsRef = FirebaseDatabase.getInstance().getReference("Admins");

        fetchAdmins();
    }

    private void fetchAdmins() {
        adminsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                adminList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Admin admin = snap.getValue(Admin.class);
                    if (admin != null) {
                        adminList.add(admin);
                    }
                }

                if (adminList.isEmpty()) {
                    Toast.makeText(ViewAdminsActivity.this, "No admins found", Toast.LENGTH_SHORT).show();
                }

                adminAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewAdminsActivity.this, "Failed to load admins: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Delete admin using email
    private void deleteAdmin(Admin admin) {
        adminsRef.orderByChild("email").equalTo(admin.getEmail())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            snap.getRef().removeValue();
                        }
                        Toast.makeText(ViewAdminsActivity.this, "Admin deleted", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(ViewAdminsActivity.this, "Delete failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Show dialog to edit admin
    private void showEditAdminDialog(Admin admin) {
        // Inflate dialog layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_admin, null);
        final EditText etName = dialogView.findViewById(R.id.etAdminName);
        final EditText etEmail = dialogView.findViewById(R.id.etAdminEmail);
        final EditText etRole = dialogView.findViewById(R.id.etAdminRole);

        // Pre-fill current data
        etName.setText(admin.getName());
        etEmail.setText(admin.getEmail());
        etRole.setText(admin.getRole());

        // Build dialog
        new AlertDialog.Builder(this)
                .setTitle("Edit Admin")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newEmail = etEmail.getText().toString().trim();
                    String newRole = etRole.getText().toString().trim();

                    if (newName.isEmpty() || newEmail.isEmpty() || newRole.isEmpty()) {
                        Toast.makeText(ViewAdminsActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update Firebase using email as key
                    adminsRef.orderByChild("email").equalTo(admin.getEmail())
                            .addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {
                                    for (DataSnapshot snap : snapshot.getChildren()) {
                                        snap.getRef().child("name").setValue(newName);
                                        snap.getRef().child("email").setValue(newEmail);
                                        snap.getRef().child("role").setValue(newRole);
                                    }
                                    Toast.makeText(ViewAdminsActivity.this, "Admin updated", Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {
                                    Toast.makeText(ViewAdminsActivity.this, "Update failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });

                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }
}
