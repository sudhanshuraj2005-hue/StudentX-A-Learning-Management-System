package com.example.studentx;

public class TaskModel {
    private String title;
    private String description;
    private String mentorName;
    private String mentorRole;

    public TaskModel() {
        // Empty constructor for Firebase
    }

    public TaskModel(String title, String description, String mentorName, String mentorRole) {
        this.title = title;
        this.description = description;
        this.mentorName = mentorName;
        this.mentorRole = mentorRole;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getMentorName() {
        return mentorName;
    }

    public String getMentorRole() {
        return mentorRole;
    }
}
