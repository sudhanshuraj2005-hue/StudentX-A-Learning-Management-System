package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class OngoingClassAdapter extends RecyclerView.Adapter<OngoingClassAdapter.ClassViewHolder> {

    private final Context context;
    private final List<OngoingClassModel> ongoingClassList;

    public OngoingClassAdapter(Context context, List<OngoingClassModel> ongoingClassList) {
        this.context = context;
        this.ongoingClassList = ongoingClassList;
    }

    @NonNull
    @Override
    public ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ongoing_class, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClassViewHolder holder, int position) {
        OngoingClassModel ongoing = ongoingClassList.get(position);

        // Title
        if (ongoing.getTitle() != null && !ongoing.getTitle().isEmpty()) {
            holder.tvTitle.setText(ongoing.getTitle());
            holder.tvTitle.setVisibility(View.VISIBLE);
        } else {
            holder.tvTitle.setVisibility(View.GONE);
        }

        // Subtext (Subject + Instructor Name)
        String subtext = "";
        if (ongoing.getSubject() != null && !ongoing.getSubject().isEmpty()) {
            subtext += ongoing.getSubject();
        }
        if (ongoing.getInstructorName() != null && !ongoing.getInstructorName().isEmpty()) {
            if (!subtext.isEmpty()) subtext += " • ";
            subtext += ongoing.getInstructorName();
        }
        if (!subtext.isEmpty()) {
            holder.tvSubtext.setText(subtext);
            holder.tvSubtext.setVisibility(View.VISIBLE);
        } else {
            holder.tvSubtext.setVisibility(View.GONE);
        }

        // Time (Date + Start - End)
        String time = "";
        if (ongoing.getDate() != null && !ongoing.getDate().isEmpty()) {
            time += ongoing.getDate();
        }
        if (ongoing.getStartTime() != null && !ongoing.getStartTime().isEmpty()) {
            if (!time.isEmpty()) time += " • ";
            time += ongoing.getStartTime();
        }
        if (ongoing.getEndTime() != null && !ongoing.getEndTime().isEmpty()) {
            if (!time.isEmpty()) time += " - ";
            time += ongoing.getEndTime();
        }
        if (!time.isEmpty()) {
            holder.tvTime.setText(time);
            holder.tvTime.setVisibility(View.VISIBLE);
        } else {
            holder.tvTime.setVisibility(View.GONE);
        }

        // Image (Banner or Instructor)
        if (ongoing.getBannerUrl() != null && !ongoing.getBannerUrl().isEmpty()) {
            Glide.with(context).load(ongoing.getBannerUrl()).into(holder.imgClassIcon);
        } else if (ongoing.getInstructorImageUrl() != null && !ongoing.getInstructorImageUrl().isEmpty()) {
            Glide.with(context).load(ongoing.getInstructorImageUrl()).into(holder.imgClassIcon);
        } else {
            holder.imgClassIcon.setImageResource(R.drawable.ic_profile_placeholder);
        }

        // On card click → pass all details to detail activity
        holder.cardView.setOnClickListener(v -> {
            Intent intent = new Intent(context, OngoingClassDetailActivity.class);
            intent.putExtra("id", ongoing.getId());
            intent.putExtra("title", ongoing.getTitle());
            intent.putExtra("subject", ongoing.getSubject());
            intent.putExtra("date", ongoing.getDate());
            intent.putExtra("startTime", ongoing.getStartTime());
            intent.putExtra("endTime", ongoing.getEndTime());
            intent.putExtra("duration", ongoing.getDuration());
            intent.putExtra("description", ongoing.getDescription());
            intent.putExtra("bannerUrl", ongoing.getBannerUrl());
            intent.putExtra("instructorName", ongoing.getInstructorName());
            intent.putExtra("instructorBio", ongoing.getInstructorBio());
            intent.putExtra("instructorImageUrl", ongoing.getInstructorImageUrl());
            intent.putExtra("platform", ongoing.getPlatform());
            intent.putExtra("link", ongoing.getLink());
            intent.putExtra("isLive", ongoing.isLive());
            intent.putExtra("reminderSet", ongoing.isReminderSet());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return ongoingClassList.size();
    }

    public static class ClassViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        ImageView imgClassIcon;
        TextView tvTitle, tvSubtext, tvTime;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardOngoingClass);
            imgClassIcon = itemView.findViewById(R.id.imgClassIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtext = itemView.findViewById(R.id.tvSubtext);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
