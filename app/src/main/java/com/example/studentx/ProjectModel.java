package com.example.studentx;

public class ProjectModel {
    public String courseTitle;
    public String projectName;
    public String technologies;
    public String status;
    public String deadline;
    public String remarks;
    public String description;

    public ProjectModel() {}

    public ProjectModel(String courseTitle, String projectName, String technologies,
                        String status, String deadline, String remarks, String description) {
        this.courseTitle = courseTitle;
        this.projectName = projectName;
        this.technologies = technologies;
        this.status = status;
        this.deadline = deadline;
        this.remarks = remarks;
        this.description = description;
    }
}
