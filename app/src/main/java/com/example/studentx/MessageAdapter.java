package com.example.studentx;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> { // ⬅️ Changed base class to RecyclerView.ViewHolder

    // Constants to distinguish between view types
    public static final int MSG_TYPE_SENT = 0;
    public static final int MSG_TYPE_RECEIVED = 1;
    public static final int MSG_TYPE_DATE_HEADER = 2; // ⬅️ NEW CONSTANT

    private Context context;
    private List<ChatListItem> chatItemList; // ⬅️ Changed from MessageModel to ChatListItem
    private String currentUserId;

    public MessageAdapter(Context context, List<ChatListItem> chatItemList, String currentUserId) {
        this.context = context;
        this.chatItemList = chatItemList;
        this.currentUserId = currentUserId;
    }

    // 1. Updated getItemCount
    @Override
    public int getItemCount() {
        return chatItemList.size();
    }

    // 2. Updated getItemViewType (CRITICAL: Determines which view to inflate)
    @Override
    public int getItemViewType(int position) {
        ChatListItem item = chatItemList.get(position);

        if (item.getType() == ChatListItem.TYPE_DATE) {
            return MSG_TYPE_DATE_HEADER;
        } else {
            // It's a message
            MessageModel message = item.getMessage();
            if (message.senderId.equals(currentUserId)) {
                return MSG_TYPE_SENT;
            } else {
                return MSG_TYPE_RECEIVED;
            }
        }
    }

    // 3. Updated onCreateViewHolder to handle the new date header layout
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == MSG_TYPE_DATE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_date_header, parent, false);
            return new DateHeaderViewHolder(view);
        } else if (viewType == MSG_TYPE_SENT) {
            View view = LayoutInflater.from(context).inflate(R.layout.message_item_sent, parent, false);
            return new MessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.message_item_received, parent, false);
            return new MessageViewHolder(view);
        }
    }

    // 4. Updated onBindViewHolder to handle all view types
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatListItem item = chatItemList.get(position);

        if (holder.getItemViewType() == MSG_TYPE_DATE_HEADER) {
            // Handle Date Header
            DateHeaderViewHolder dateHolder = (DateHeaderViewHolder) holder;
            dateHolder.tvDateHeader.setText(item.getDateHeader());

        } else {
            // Handle Message (Sent or Received)
            MessageViewHolder messageHolder = (MessageViewHolder) holder;
            MessageModel message = item.getMessage();

            // Display sender name only for received messages
            if (messageHolder.getItemViewType() == MSG_TYPE_RECEIVED) {
                messageHolder.tvSenderName.setText(message.senderName);
            }

            messageHolder.tvMessageText.setText(message.messageText);

            // Format and display the dynamic time
            long timeMillis = message.timestamp;
            SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
            String formattedTime = sdf.format(new Date(timeMillis));
            messageHolder.tvTimestamp.setText(formattedTime);
        }
    }

    // ViewHolder class for Chat Messages
    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        public TextView tvSenderName;
        public TextView tvMessageText;
        public TextView tvTimestamp;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSenderName = itemView.findViewById(R.id.tvSenderName);
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }

    // ⬅️ NEW ViewHolder class for Date Header
    public static class DateHeaderViewHolder extends RecyclerView.ViewHolder {
        public TextView tvDateHeader;

        public DateHeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tvDateHeader);
        }
    }
}