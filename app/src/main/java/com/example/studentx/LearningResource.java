package com.example.studentx;

public class LearningResource {

    private String materialId;
    private String title;
    private String description;
    private String subject;
    private String courseId;
    private String pdfUrl;
    private String uploadDate;

    public LearningResource() {
    }

    public LearningResource(String title, String description, String subject, String courseId, String pdfUrl, String uploadDate) {
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.courseId = courseId;
        this.pdfUrl = pdfUrl;
        this.uploadDate = uploadDate;
    }

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(String uploadDate) {
        this.uploadDate = uploadDate;
    }
}