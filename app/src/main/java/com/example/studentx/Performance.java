package com.example.studentx;

public class Performance {
    private String studentName;
    private String roll;
    private String courseTitle;
    private String punctuality;
    private String assignment;
    private String attendance;
    private String behavior;
    private String overall;

    // Default constructor required for Firebase
    public Performance() {}

    // Full constructor
    public Performance(String studentName, String roll, String courseTitle,
                       String punctuality, String assignment, String attendance,
                       String behavior, String overall) {
        this.studentName = studentName;
        this.roll = roll;
        this.courseTitle = courseTitle;
        this.punctuality = punctuality;
        this.assignment = assignment;
        this.attendance = attendance;
        this.behavior = behavior;
        this.overall = overall;
    }

    // Getters
    public String getStudentName() { return studentName; }
    public String getRoll() { return roll; }
    public String getCourseTitle() { return courseTitle; }
    public String getPunctuality() { return punctuality; }
    public String getAssignment() { return assignment; }
    public String getAttendance() { return attendance; }
    public String getBehavior() { return behavior; }
    public String getOverall() { return overall; }

    // Setters (optional, if you want to update fields individually)
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setRoll(String roll) { this.roll = roll; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public void setPunctuality(String punctuality) { this.punctuality = punctuality; }
    public void setAssignment(String assignment) { this.assignment = assignment; }
    public void setAttendance(String attendance) { this.attendance = attendance; }
    public void setBehavior(String behavior) { this.behavior = behavior; }
    public void setOverall(String overall) { this.overall = overall; }
}
