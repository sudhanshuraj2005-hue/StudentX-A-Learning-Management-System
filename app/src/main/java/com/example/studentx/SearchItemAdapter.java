package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.example.studentx.R;

import java.util.List;

public class SearchItemAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_EMPTY = 1;

    private Context context;
    private List<SearchItem> itemList;

    public SearchItemAdapter(Context context, List<SearchItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @Override
    public int getItemViewType(int position) {
        if (itemList == null || itemList.isEmpty()) {
            return VIEW_TYPE_EMPTY;
        } else {
            return VIEW_TYPE_ITEM;
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_ITEM) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_search, parent, false);
            return new ItemViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_no_result, parent, false);
            return new EmptyViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ItemViewHolder) {
            SearchItem item = itemList.get(position);
            ItemViewHolder itemHolder = (ItemViewHolder) holder;

            // Bind title and type safely
            itemHolder.title.setText(item.getTitle() != null ? item.getTitle() : "");
            itemHolder.type.setText(item.getType() != null ? item.getType() : "");

            // Load image with Glide
            if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(item.getImageUrl())
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .error(R.drawable.studentx)
                        .into(itemHolder.image);
            } else {
                itemHolder.image.setImageResource(R.drawable.ic_profile_placeholder);
            }

            // Card click → open detail page
            itemHolder.card.setOnClickListener(v -> {
                Intent intent = new Intent(context, CourseDetailActivity.class);

                // Pass course data safely
                intent.putExtra("courseId", item.getCourseId());
                intent.putExtra("title", item.getTitle());
                intent.putExtra("instructor", item.getInstructor());
                intent.putExtra("price", item.getPrice());
                intent.putExtra("rating", item.getRating());
                intent.putExtra("aboutCourse", item.getAboutCourse());
                intent.putExtra("whatYouWillLearn", item.getWhatYouWillLearn());
                intent.putExtra("detailDescription", item.getDetailDescription());
                intent.putExtra("requirements", item.getRequirements());
                intent.putExtra("imageUrl", item.getImageUrl());
                intent.putExtra("videoUrl", item.getVideoUrl());

                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        if (itemList == null || itemList.isEmpty()) {
            return 1; // show "no result" view
        } else {
            return itemList.size();
        }
    }

    // ✅ Normal item ViewHolder
    static class ItemViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView title, type;
        ImageView image;

        ItemViewHolder(View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardSearchItem);
            title = itemView.findViewById(R.id.searchItemTitle);
            type = itemView.findViewById(R.id.searchItemSubtitle);
            image = itemView.findViewById(R.id.searchItemImage);
        }
    }

    // ✅ "No result found" ViewHolder
    static class EmptyViewHolder extends RecyclerView.ViewHolder {
        TextView message;

        EmptyViewHolder(View itemView) {
            super(itemView);
            message = itemView.findViewById(R.id.tvNoResults);
        }
    }
}
