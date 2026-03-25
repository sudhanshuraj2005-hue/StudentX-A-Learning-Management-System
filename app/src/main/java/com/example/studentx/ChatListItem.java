package com.example.studentx;

public class ChatListItem {
    private MessageModel message;
    private String dateHeader;
    private int type;

    public static final int TYPE_MESSAGE = 0;
    public static final int TYPE_DATE = 1;

    // Constructor for a Message
    public ChatListItem(MessageModel message) {
        this.message = message;
        this.type = TYPE_MESSAGE;
    }

    // Constructor for a Date Header
    public ChatListItem(String dateHeader) {
        this.dateHeader = dateHeader;
        this.type = TYPE_DATE;
    }

    public MessageModel getMessage() { return message; }
    public String getDateHeader() { return dateHeader; }
    public int getType() { return type; }
}