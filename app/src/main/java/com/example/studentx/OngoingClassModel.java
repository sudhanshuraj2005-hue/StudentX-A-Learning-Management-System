package com.example.studentx;

public class OngoingClassModel {
    private String id;
    private String title;
    private String subject;
    private String date;               // e.g., "9th Sept 2025"
    private String startTime;          // e.g., "10:00 AM"
    private String endTime;            // e.g., "11:30 AM"
    private String duration;           // e.g., "1 hr 30 mins"
    private String description;        // Class description
    private String bannerUrl;          // Banner image

    // Instructor details
    private String instructorName;
    private String instructorBio;
    private String instructorImageUrl;

    // Extra details
    private String platform;
    private String link;               // Join URL
    private boolean isLive;            // Flag to show if ongoing
    private boolean reminderSet;       // Track if reminder is set

    // Empty constructor (Firebase needs this)
    public OngoingClassModel() {}

    public OngoingClassModel(String id, String title, String subject, String date,
                             String startTime, String endTime, String duration,
                             String description, String bannerUrl,
                             String instructorName, String instructorBio, String instructorImageUrl,
                             String platform, String link, boolean isLive, boolean reminderSet) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.description = description;
        this.bannerUrl = bannerUrl;
        this.instructorName = instructorName;
        this.instructorBio = instructorBio;
        this.instructorImageUrl = instructorImageUrl;
        this.platform = platform;
        this.link = link;
        this.isLive = isLive;
        this.reminderSet = reminderSet;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getDuration() { return duration; }
    public String getDescription() { return description; }
    public String getBannerUrl() { return bannerUrl; }
    public String getInstructorName() { return instructorName; }
    public String getInstructorBio() { return instructorBio; }
    public String getInstructorImageUrl() { return instructorImageUrl; }
    public String getPlatform() { return platform; }
    public String getLink() { return link; }
    public boolean isLive() { return isLive; }
    public boolean isReminderSet() { return reminderSet; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setSubject(String subject) { this.subject = subject; }
    public void setDate(String date) { this.date = date; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public void setDuration(String duration) { this.duration = duration; }
    public void setDescription(String description) { this.description = description; }
    public void setBannerUrl(String bannerUrl) { this.bannerUrl = bannerUrl; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
    public void setInstructorBio(String instructorBio) { this.instructorBio = instructorBio; }
    public void setInstructorImageUrl(String instructorImageUrl) { this.instructorImageUrl = instructorImageUrl; }
    public void setPlatform(String platform) { this.platform = platform; }
    public void setLink(String link) { this.link = link; }
    public void setLive(boolean live) { isLive = live; }
    public void setReminderSet(boolean reminderSet) { this.reminderSet = reminderSet; }
}
