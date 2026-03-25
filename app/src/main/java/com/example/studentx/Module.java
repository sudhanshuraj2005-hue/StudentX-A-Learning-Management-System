package com.example.studentx;

public class Module {
    private String id;
    private String title;
    private String videoUrl;
    private boolean completed;

    // Required empty constructor for Firebase
    public Module() {}

    // Full constructor
    public Module(String id, String title, String videoUrl, boolean completed) {
        this.id = id;
        this.title = title;
        this.videoUrl = videoUrl;
        this.completed = completed;
    }

    // Overloaded constructor (without videoUrl)
    public Module(String id, String title, boolean completed) {
        this.id = id;
        this.title = title;
        this.videoUrl = "";
        this.completed = completed;
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
