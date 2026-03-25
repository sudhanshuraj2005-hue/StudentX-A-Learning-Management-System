package com.example.studentx;

public class Notification {
    private String id;
    private String title;
    private String message;
    private String timestamp;
    private boolean read;
    private String type;
    private String referenceId;

    public Notification() {}

    public Notification(String id, String title, String message, String timestamp,
                        boolean read, String type, String referenceId) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.read = read;
        this.type = type;
        this.referenceId = referenceId;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getTimestamp() { return timestamp; }
    public boolean isRead() { return read; }
    public String getType() { return type; }
    public String getReferenceId() { return referenceId; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setMessage(String message) { this.message = message; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public void setRead(boolean read) { this.read = read; }
    public void setType(String type) { this.type = type; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
}
