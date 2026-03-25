package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class MentorLiveClassAdapter extends RecyclerView.Adapter<MentorLiveClassAdapter.LiveClassViewHolder> {

    private Context context;
    private List<LiveClass> liveClassList;

    public MentorLiveClassAdapter(Context context, List<LiveClass> liveClassList) {
        this.context = context;
        this.liveClassList = liveClassList;
    }

    @NonNull
    @Override
    public LiveClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_live_class, parent, false);
        return new LiveClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LiveClassViewHolder holder, int position) {
        LiveClass liveClass = liveClassList.get(position);

        holder.tvTitle.setText(liveClass.title);
        holder.tvTime.setText(liveClass.time);
        holder.tvPlatform.setText(liveClass.platform);

        holder.btnStartClass.setOnClickListener(v -> {
            if (liveClass.link != null && !liveClass.link.isEmpty()) {
                // Open the class link in a browser or appropriate app
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(liveClass.link));
                context.startActivity(intent);
            } else {
                // Fallback: just show a Toast
                Toast.makeText(context, "Start/Join class: " + liveClass.title, Toast.LENGTH_SHORT).show();
            }
        });


        holder.btnDeleteClass.setOnClickListener(v -> {
            if (liveClass.key != null) {
                FirebaseDatabase.getInstance().getReference("LiveClasses")
                        .child(liveClass.key)
                        .removeValue()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Class deleted", Toast.LENGTH_SHORT).show();

                            int currentPosition = holder.getAdapterPosition();
                            if (currentPosition != RecyclerView.NO_POSITION) {
                                liveClassList.remove(currentPosition);
                                notifyItemRemoved(currentPosition);
                                // Do NOT call notifyItemRangeChanged to prevent other items moving
                            }
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

    }

    @Override
    public int getItemCount() {
        return liveClassList.size();
    }

    static class LiveClassViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvPlatform;
        Button btnStartClass, btnDeleteClass;

        public LiveClassViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvClassTitle);
            tvTime = itemView.findViewById(R.id.tvClassTime);
            tvPlatform = itemView.findViewById(R.id.tvClassPlatform);
            btnStartClass = itemView.findViewById(R.id.btnStartClass);
            btnDeleteClass = itemView.findViewById(R.id.btnDeleteClass);
        }
    }
}
