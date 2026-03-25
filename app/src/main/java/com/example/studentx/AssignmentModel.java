package com.example.studentx;

public class AssignmentModel {
    private String title;
    private String pdfUrl;
    private String dueDate;
    private String subject;   // optional, can keep for display
    private String courseId;  // new field to link assignment to course

    public AssignmentModel() {
        // Required for Firebase
    }

    public AssignmentModel(String title, String pdfUrl, String dueDate, String subject, String courseId) {
        this.title = title;
        this.pdfUrl = pdfUrl;
        this.dueDate = dueDate;
        this.subject = subject;
        this.courseId = courseId;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}
