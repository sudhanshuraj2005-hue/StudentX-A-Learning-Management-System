package com.example.studentx;

import java.io.Serializable;

public class Announcement implements Serializable {
    private String id;      // optional for Firebase key
    private String title;
    private String description;
    private String image;   // main image for the announcement
    private String date;
    private String attachment;
    // Default constructor required for Firebase
    public Announcement() {}

    // Constructor with all fields
    public Announcement(String id, String title, String description, String image, String date, String attachment) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.image = image;
        this.date = date;
        this.attachment = attachment;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getAttachment() { return attachment; }
    public void setAttachment(String attachment) { this.attachment = attachment; }
}
