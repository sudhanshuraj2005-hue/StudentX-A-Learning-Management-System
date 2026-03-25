package com.example.studentx;

public class StudyMaterial {
    private String title;
    private String subject;
    private String uploadDate; // example: "Jul 21"
    private String pdfUrl;

    public StudyMaterial() {} // Required for Firebase

    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public String getUploadDate() { return uploadDate; }
    public String getPdfUrl() { return pdfUrl; }
}
