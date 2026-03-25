package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MentorAdapter extends RecyclerView.Adapter<MentorAdapter.MentorViewHolder> {

    private Context context;
    private List<Mentor> mentorList;
    private List<String> mentorKeys;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Mentor mentor);
    }

    public MentorAdapter(Context context, List<Mentor> mentorList, List<String> mentorKeys, OnItemClickListener listener) {
        this.context = context;
        this.mentorList = mentorList;
        this.mentorKeys = mentorKeys;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MentorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mentor, parent, false);
        return new MentorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MentorViewHolder holder, int position) {
        Mentor mentor = mentorList.get(holder.getAdapterPosition());
        String key = mentorKeys.get(holder.getAdapterPosition());

        holder.tvName.setText("Name: " + mentor.getName());
        holder.tvEmail.setText("Email: " + mentor.getEmail());
        holder.tvRole.setText("Role: " + mentor.getRole());
        holder.tvPassword.setText("Password: " + mentor.getPassword());

        // EDIT
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddMentorActivity.class);
            intent.putExtra("mentorKey", key);     // IMPORTANT
            intent.putExtra("mentorName", mentor.getName());
            intent.putExtra("mentorEmail", mentor.getEmail());
            intent.putExtra("mentorRole", mentor.getRole());
            intent.putExtra("mentorPassword", mentor.getPassword());
            context.startActivity(intent);
        });

        // DELETE
        holder.btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(context)
                    .setTitle("Delete")
                    .setMessage("Delete mentor: " + mentor.getName() + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        DatabaseReference ref = FirebaseDatabase.getInstance()
                                .getReference("MentorProfiles");

                        ref.child(key).removeValue().addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {

                                int pos = holder.getAdapterPosition();
                                mentorList.remove(pos);
                                mentorKeys.remove(pos);
                                notifyItemRemoved(pos);

                                Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                            }
                        });

                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return mentorList.size();
    }

    static class MentorViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRole, tvPassword;
        Button btnEdit, btnDelete;

        public MentorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMentorName);
            tvEmail = itemView.findViewById(R.id.tvMentorEmail);
            tvRole = itemView.findViewById(R.id.tvMentorRole);
            tvPassword = itemView.findViewById(R.id.tvMentorPassword);
            btnEdit = itemView.findViewById(R.id.btnEditMentor);
            btnDelete = itemView.findViewById(R.id.btnDeleteMentor);
        }
    }
}
