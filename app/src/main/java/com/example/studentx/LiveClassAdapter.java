package com.example.studentx;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LiveClassAdapter extends RecyclerView.Adapter<LiveClassAdapter.LiveClassViewHolder> {

    private final Context context;
    private final List<LiveClass> liveClassList;

    public LiveClassAdapter(Context context, List<LiveClass> list) {
        this.context = context;
        this.liveClassList = list;
    }

    @NonNull
    @Override
    public LiveClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.card_live_class, parent, false);
        return new LiveClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LiveClassViewHolder holder, int position) {
        LiveClass live = liveClassList.get(position);

        holder.title.setText(live.title);
        holder.time.setText(live.time);
        holder.platform.setText(live.platform);

        Glide.with(context)
                .load(live.imageUrl)
                .placeholder(R.drawable.ic_profile_placeholder)
                .error(R.drawable.ic_profile_placeholder)
                .into(holder.image);

        boolean isLive = isLiveNow(live.time);

        if (!isLive) {
            holder.btnJoin.setEnabled(false);
            holder.btnJoin.setText("Ended");
            holder.btnJoin.setBackgroundTintList(ContextCompat.getColorStateList(context, android.R.color.darker_gray));
            holder.btnJoin.setTextColor(ContextCompat.getColor(context, android.R.color.white));
        } else {
            holder.btnJoin.setEnabled(true);
            holder.btnJoin.setText("Join Now");
            holder.btnJoin.setBackgroundTintList(ContextCompat.getColorStateList(context, R.color.primary_translucent));
            holder.btnJoin.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            holder.btnJoin.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(live.link));
                context.startActivity(intent);
            });
        }

        // 🔹 Card click handling
        holder.itemView.setOnClickListener(v -> {
            if (!isLive) {
                new AlertDialog.Builder(context)
                        .setTitle("No Live Class Available")
                        .setMessage("No live session is happening right now. Stay tuned for upcoming classes!")
                        .setPositiveButton("OK", null)
                        .show();
            } else {
                new AlertDialog.Builder(context)
                        .setTitle(live.title)
                        .setMessage("A live class is in progress. Would you like to join now?")
                        .setPositiveButton("Join Now", (dialog, which) -> {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(live.link));
                            context.startActivity(intent);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return liveClassList.size();
    }

    public static class LiveClassViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, time, platform;
        Button btnJoin;

        public LiveClassViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imgLiveClass);
            title = itemView.findViewById(R.id.txtLiveTitle);
            time = itemView.findViewById(R.id.txtLiveTime);
            platform = itemView.findViewById(R.id.txtLivePlatform);
            btnJoin = itemView.findViewById(R.id.btnJoinNow);
        }
    }

    private boolean isLiveNow(String classDateTime) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
            Date liveTime = sdf.parse(classDateTime);

            Calendar start = Calendar.getInstance();
            start.setTime(liveTime);
            start.add(Calendar.MINUTE, -10); // allow join 10 mins before

            Calendar end = Calendar.getInstance();
            end.setTime(liveTime);
            end.add(Calendar.MINUTE, 30); // class duration 30 mins

            Calendar now = Calendar.getInstance();

            return now.after(start) && now.before(end);
        } catch (ParseException e) {
            e.printStackTrace();
            return false;
        }
    }
}
