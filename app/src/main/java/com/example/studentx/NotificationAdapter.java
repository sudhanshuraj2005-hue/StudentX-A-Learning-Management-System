package com.example.studentx;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private Context context;
    private List<Notification> notificationList;

    public NotificationAdapter(Context context, List<Notification> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notificationList.get(position);

        holder.title.setText(notification.getTitle());
        holder.message.setText(notification.getMessage());
        holder.timestamp.setText(notification.getTimestamp());

        // Appearance based on read/unread
        if (notification.isRead()) {
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(context, R.color.read_background));
            holder.title.setAlpha(0.6f);
            holder.message.setAlpha(0.6f);
            holder.timestamp.setAlpha(0.6f);
            holder.icon.setAlpha(0.4f);
            holder.title.setTypeface(null, Typeface.NORMAL);
            holder.message.setTypeface(null, Typeface.NORMAL);
            holder.unreadDot.setVisibility(View.GONE);
            holder.sideStrip.setVisibility(View.GONE);
            holder.cardView.setCardElevation(4f);
        } else {
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(context, R.color.unread_background));
            holder.title.setAlpha(1f);
            holder.message.setAlpha(1f);
            holder.timestamp.setAlpha(1f);
            holder.icon.setAlpha(1f);
            holder.title.setTypeface(null, Typeface.BOLD);
            holder.message.setTypeface(null, Typeface.BOLD);
            holder.unreadDot.setVisibility(View.VISIBLE);
            holder.sideStrip.setVisibility(View.VISIBLE);
            holder.cardView.setCardElevation(8f);
        }

        // Click listener for dialog
        holder.itemView.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_notification, null);
            TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
            TextView dialogMessage = dialogView.findViewById(R.id.dialogMessage);
            TextView dialogTime = dialogView.findViewById(R.id.dialogTime);
            TextView btnMarkRead = dialogView.findViewById(R.id.btnMarkRead);
            TextView btnMarkUnread = dialogView.findViewById(R.id.btnMarkUnread);

            dialogTitle.setText(notification.getTitle());
            dialogMessage.setText(notification.getMessage());
            dialogTime.setText(notification.getTimestamp());

            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setView(dialogView)
                    .setCancelable(true)
                    .create();

            btnMarkRead.setOnClickListener(view -> {
                notification.setRead(true);
                FirebaseDatabase.getInstance()
                        .getReference("Notifications")
                        .child(notification.getId())
                        .child("read")
                        .setValue(true);
                Toast.makeText(context, "Marked as read", Toast.LENGTH_SHORT).show();
                notifyItemChanged(position);
                dialog.dismiss();
            });

            btnMarkUnread.setOnClickListener(view -> {
                notification.setRead(false);
                FirebaseDatabase.getInstance()
                        .getReference("Notifications")
                        .child(notification.getId())
                        .child("read")
                        .setValue(false);
                Toast.makeText(context, "Marked as unread", Toast.LENGTH_SHORT).show();
                notifyItemChanged(position);
                dialog.dismiss();
            });

            dialog.show();
        });

        // Long press listener for menu
        holder.itemView.setOnLongClickListener(v -> {
            showOptionsMenu(v, position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notificationList.size();
    }

    // Popup Menu for long press
    private void showOptionsMenu(View anchorView, int position) {
        Notification notification = notificationList.get(position);

        PopupMenu popup = new PopupMenu(context, anchorView);
        popup.getMenu().add("Copy");
        popup.getMenu().add("Share");


        popup.setOnMenuItemClickListener(item -> {
            String action = item.getTitle().toString();
            switch (action) {
                case "Copy":
                    copyToClipboard(notification.getMessage());
                    return true;
                case "Share":
                    shareMessage(notification.getMessage());
                    return true;

            }
            return false;
        });

        popup.show();
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Notification", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void shareMessage(String text) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, text);
        context.startActivity(Intent.createChooser(shareIntent, "Share via"));
    }



    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView title, message, timestamp;
        ImageView icon;
        View unreadDot, sideStrip;
        CardView cardView;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.notificationCard);
            title = itemView.findViewById(R.id.notificationTitle);
            message = itemView.findViewById(R.id.notificationMessage);
            timestamp = itemView.findViewById(R.id.notificationTime);
            icon = itemView.findViewById(R.id.notificationIcon);
            unreadDot = itemView.findViewById(R.id.unreadDot);
            sideStrip = itemView.findViewById(R.id.sideStrip);
        }
    }
}
