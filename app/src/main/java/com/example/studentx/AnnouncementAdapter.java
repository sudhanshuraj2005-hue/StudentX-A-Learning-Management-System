package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class AnnouncementAdapter extends RecyclerView.Adapter<AnnouncementAdapter.ViewHolder> {

    private Context context;
    private List<Announcement> announcementList;

    public AnnouncementAdapter(Context context, List<Announcement> announcementList) {
        this.context = context;
        this.announcementList = announcementList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.card_announcement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Announcement announcement = announcementList.get(position);

        // Load image
        Glide.with(context)
                .load(announcement.getImage())
                .placeholder(R.drawable.ic_profile_placeholder) // optional placeholder
                .into(holder.imgAnnouncement);

        // Set text
        holder.txtTitle.setText(announcement.getTitle());
        holder.txtDescription.setText(announcement.getDescription());

        // Handle card click
        holder.announcementCardContainer.setOnClickListener(v -> {
            Intent intent = new Intent(context, AnnouncementDetailActivity.class);
            intent.putExtra("id", announcement.getId());                // optional
            intent.putExtra("title", announcement.getTitle());
            intent.putExtra("description", announcement.getDescription());
            intent.putExtra("image", announcement.getImage());
            intent.putExtra("date", announcement.getDate());
            intent.putExtra("attachment", announcement.getAttachment()); // single attachment
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return announcementList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout announcementCardContainer;
        ImageView imgAnnouncement;
        TextView txtTitle, txtDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            announcementCardContainer = itemView.findViewById(R.id.announcementCardContainer);
            imgAnnouncement = itemView.findViewById(R.id.imgAnnouncement);
            txtTitle = itemView.findViewById(R.id.txtAnnouncementTitle);
            txtDescription = itemView.findViewById(R.id.txtAnnouncementDescription);
        }
    }
}
