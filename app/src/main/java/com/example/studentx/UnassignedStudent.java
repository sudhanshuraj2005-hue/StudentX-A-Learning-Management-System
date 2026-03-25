package com.example.studentx;

import java.io.Serializable;

public class UnassignedStudent implements Serializable {

    private String studentId;       // ✅ Add this
    private String studentName;
    private String studentEmail;
    private String studentRoll;
    private String studentCollege;

    private String courseId;
    private String courseTitle;
    private String courseDuration;

    public UnassignedStudent() {}

    public UnassignedStudent(String studentId, String studentName, String studentEmail, String studentRoll,
                             String studentCollege, String courseId, String courseTitle, String courseDuration) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.studentRoll = studentRoll;
        this.studentCollege = studentCollege;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseDuration = courseDuration;
    }

    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getStudentEmail() { return studentEmail; }
    public String getStudentRoll() { return studentRoll; }
    public String getStudentCollege() { return studentCollege; }
    public String getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getCourseDuration() { return courseDuration; }
}
