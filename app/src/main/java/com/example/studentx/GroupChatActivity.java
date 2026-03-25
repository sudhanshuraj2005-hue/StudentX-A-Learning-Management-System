package com.example.studentx;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GroupChatActivity extends AppCompatActivity {

    private RecyclerView chatRecyclerView;
    private EditText etMessageInput;
    private MaterialButton btnSend;

    private String groupId;
    private String currentUserName = "Student";
    private String currentUserId;

    private DatabaseReference chatRef;
    private FirebaseAuth auth;

    // Updated lists for handling date headers
    private MessageAdapter messageAdapter;
    private List<MessageModel> rawMessageList = new ArrayList<>();
    private List<ChatListItem> chatItemList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        groupId = getIntent().getStringExtra("groupId");

        if (groupId == null) {
            Toast.makeText(this, "Error: Group ID not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setTitle("Group Chat");

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        currentUserId = user.getUid();

        chatRef = FirebaseDatabase.getInstance().getReference("chats").child(groupId);

        // UI Initialization
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        etMessageInput = findViewById(R.id.etMessageInput);
        btnSend = findViewById(R.id.btnSend);

        btnSend.setEnabled(false);
        fetchCurrentUserName(currentUserId);

        // RecyclerView Setup: Use the new chatItemList
        messageAdapter = new MessageAdapter(this, chatItemList, currentUserId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        chatRecyclerView.setLayoutManager(layoutManager);
        chatRecyclerView.setAdapter(messageAdapter);

        // Load existing messages and set up real-time listener
        loadChatHistoryAndSetupListener();

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void fetchCurrentUserName(String uid) {
        DatabaseReference userNameRef = FirebaseDatabase.getInstance().getReference("Students")
                .child(uid)
                .child("name");

        userNameRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.getValue(String.class);
                    if (name != null && !name.isEmpty()) {
                        currentUserName = name;
                    }
                }
                btnSend.setEnabled(true);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                btnSend.setEnabled(true);
                Toast.makeText(GroupChatActivity.this, "Failed to get user name, using default.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendMessage() {
        String text = etMessageInput.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this, "Message cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        MessageModel message = new MessageModel(
                currentUserId,
                currentUserName,
                text,
                System.currentTimeMillis()
        );

        chatRef.push().setValue(message)
                .addOnSuccessListener(aVoid -> etMessageInput.setText(""))
                .addOnFailureListener(e -> Toast.makeText(GroupChatActivity.this, "Failed to send.", Toast.LENGTH_SHORT).show());
    }

    private void loadChatHistoryAndSetupListener() {
        rawMessageList.clear();
        chatItemList.clear();

        // 1. Fetch all existing messages once
        chatRef.orderByChild("timestamp").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot messageSnapshot : snapshot.getChildren()) {
                    MessageModel message = messageSnapshot.getValue(MessageModel.class);
                    if (message != null) {
                        rawMessageList.add(message);
                    }
                }

                // Process and display history
                updateChatListWithHeaders();

                // Start real-time listener for new messages
                listenForNewMessages();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(GroupChatActivity.this, "Failed to load chat history: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Date Processing Logic ---
    private void updateChatListWithHeaders() {
        chatItemList.clear();

        SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        SimpleDateFormat headerFormat = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());

        String lastDate = "";

        for (MessageModel message : rawMessageList) {
            long timestamp = message.timestamp;
            String currentDate = dayFormat.format(new Date(timestamp));

            if (!currentDate.equals(lastDate)) {
                String headerText;

                // Compare message date to today and yesterday
                Calendar todayCal = Calendar.getInstance();
                Calendar messageCal = Calendar.getInstance();
                messageCal.setTimeInMillis(timestamp);

                // Is it Today?
                if (todayCal.get(Calendar.YEAR) == messageCal.get(Calendar.YEAR) &&
                        todayCal.get(Calendar.DAY_OF_YEAR) == messageCal.get(Calendar.DAY_OF_YEAR))
                {
                    headerText = "Today";
                } else {
                    // Check for Yesterday
                    todayCal.add(Calendar.DAY_OF_YEAR, -1);

                    if (todayCal.get(Calendar.YEAR) == messageCal.get(Calendar.YEAR) &&
                            todayCal.get(Calendar.DAY_OF_YEAR) == messageCal.get(Calendar.DAY_OF_YEAR))
                    {
                        headerText = "Yesterday";
                    } else {
                        // Show full date
                        headerText = headerFormat.format(new Date(timestamp));
                    }
                }

                // Add the date header item
                chatItemList.add(new ChatListItem(headerText));
                lastDate = currentDate;
            }

            // Add the message item
            chatItemList.add(new ChatListItem(message));
        }

        messageAdapter.notifyDataSetChanged();
        chatRecyclerView.scrollToPosition(chatItemList.size() - 1);
    }

    // --- Real-time listener for new messages ---
    private void listenForNewMessages() {
        chatRef.orderByChild("timestamp")
                // Start listening from the next millisecond after the last loaded message
                .startAt(rawMessageList.isEmpty() ? 0 : rawMessageList.get(rawMessageList.size() - 1).timestamp + 1)
                .addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(@NonNull DataSnapshot snapshot, String previousChildName) {
                        MessageModel message = snapshot.getValue(MessageModel.class);
                        if (message != null) {
                            rawMessageList.add(message);
                            updateChatListWithHeaders();
                        }
                    }
                    @Override public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {}
                    @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
                    @Override public void onChildMoved(@NonNull DataSnapshot snapshot, String previousChildName) {}

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}