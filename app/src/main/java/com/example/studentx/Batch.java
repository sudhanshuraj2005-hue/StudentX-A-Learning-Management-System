package com.example.studentx;

public class Batch {
    private String batchId;
    private String batchName;
    private String courseId;
    private String mentor;

    public Batch() {} // Required for Firebase

    public Batch(String batchId, String batchName, String courseId, String mentor) {
        this.batchId = batchId;
        this.batchName = batchName;
        this.courseId = courseId;
        this.mentor = mentor;
    }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }

    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getMentor() { return mentor; }
    public void setMentor(String mentor) { this.mentor = mentor; }
}
