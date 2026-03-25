package com.example.studentx;

public class PerformanceModel {
    public String courseTitle;
    public String punctuality;
    public String assignment;
    public String attendance;
    public String behavior;
    public String overall;

    // Empty constructor required for Firebase
    public PerformanceModel() {}

    public PerformanceModel(String courseTitle, String punctuality, String assignment,
                            String attendance, String behavior, String overall) {
        this.courseTitle = courseTitle;
        this.punctuality = punctuality;
        this.assignment = assignment;
        this.attendance = attendance;
        this.behavior = behavior;
        this.overall = overall;
    }
}
