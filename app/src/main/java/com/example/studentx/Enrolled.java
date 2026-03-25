package com.example.studentx;

import java.io.Serializable;

public class Enrolled implements Serializable {

    private String courseId;
    private String courseTitle;
    private String courseDomain;
    private String courseDuration;
    private String coursePrice;

    private String studentId;      // Firebase UID
    private String studentName;
    private String studentEmail;
    private String studentPhone;   // Keep as String to avoid Long → String crash
    private String studentCollege;
    private String studentRoll;
    private String address;        // Optional, if present in Firebase

    private String cardNumber;
    private String expiry;
    private String cvv;
    private String enrollmentDate;
    private String batchId;        // Added to track batch

    // Empty constructor required for Firebase
    public Enrolled() {}

    // Full constructor
    public Enrolled(String courseId, String courseTitle, String courseDomain, String courseDuration,
                    String coursePrice, String studentId, String studentName, String studentEmail,
                    String studentPhone, String studentCollege, String studentRoll, String address,
                    String cardNumber, String expiry, String cvv, String enrollmentDate, String batchId) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseDomain = courseDomain;
        this.courseDuration = courseDuration;
        this.coursePrice = coursePrice;

        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.studentPhone = studentPhone;
        this.studentCollege = studentCollege;
        this.studentRoll = studentRoll;
        this.address = address;

        this.cardNumber = cardNumber;
        this.expiry = expiry;
        this.cvv = cvv;
        this.enrollmentDate = enrollmentDate;
        this.batchId = batchId;
    }

    // Getters & Setters

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    public String getCourseDomain() { return courseDomain; }
    public void setCourseDomain(String courseDomain) { this.courseDomain = courseDomain; }

    public String getCourseDuration() { return courseDuration; }
    public void setCourseDuration(String courseDuration) { this.courseDuration = courseDuration; }

    public String getCoursePrice() { return coursePrice; }
    public void setCoursePrice(String coursePrice) { this.coursePrice = coursePrice; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getStudentEmail() { return studentEmail; }
    public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }

    public String getStudentPhone() { return studentPhone; }
    public void setStudentPhone(String studentPhone) { this.studentPhone = studentPhone; }

    public String getStudentCollege() { return studentCollege; }
    public void setStudentCollege(String studentCollege) { this.studentCollege = studentCollege; }

    public String getStudentRoll() { return studentRoll; }
    public void setStudentRoll(String studentRoll) { this.studentRoll = studentRoll; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public String getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(String enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
}
