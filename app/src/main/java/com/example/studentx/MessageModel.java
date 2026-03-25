package com.example.studentx;

// Used to structure and retrieve message data from Firebase
public class MessageModel {
    // Make variables public for easy Firebase access
    public String senderId;
    public String senderName;
    public String messageText;
    public long timestamp;

    // Required empty constructor for Firebase
    public MessageModel() {}

    public MessageModel(String senderId, String senderName, String messageText, long timestamp) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }
}