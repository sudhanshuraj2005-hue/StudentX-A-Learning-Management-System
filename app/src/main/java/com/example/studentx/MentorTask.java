package com.example.studentx;

public class MentorTask {
    private String title;
    private String description;
    private String mentorName;
    private String mentorRole;

    // Required empty constructor for Firebase
    public MentorTask() {}

    public MentorTask(String title, String description, String mentorName, String mentorRole) {
        this.title = title;
        this.description = description;
        this.mentorName = mentorName;
        this.mentorRole = mentorRole;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getMentorName() { return mentorName; }
    public String getMentorRole() { return mentorRole; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }
    public void setMentorRole(String mentorRole) { this.mentorRole = mentorRole; }
}
