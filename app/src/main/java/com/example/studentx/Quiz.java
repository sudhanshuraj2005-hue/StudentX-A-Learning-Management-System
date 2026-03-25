package com.example.studentx;

public class Quiz {
    private String id;            // quiz1, quiz2 ...
    private String title;
    private String description;
    private String duration;
    private int totalQuestions;
    private String domain;

    public Quiz() { }

    public Quiz(String id, String title, String description, String duration, int totalQuestions, String domain) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.totalQuestions = totalQuestions;
        this.domain = domain;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }
}
