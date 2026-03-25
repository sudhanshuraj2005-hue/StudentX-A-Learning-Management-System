package com.example.studentx;

import java.io.Serializable;

public class Enrollment implements Serializable {  // ✅ Implement Serializable

    private String courseId;
    private String courseTitle;
    private String courseDomain;
    private String courseDuration;
    private String coursePrice;

    private String studentId;      // ✅ Firebase UID
    private String studentName;
    private String studentEmail;
    private String studentPhone;
    private String studentCollege;
    private String studentRoll;

    private String cardNumber;
    private String expiry;
    private String cvv;
    private String enrollmentDate;

    // Empty constructor (needed for Firebase)
    public Enrollment() {}

    // Full constructor
    public Enrollment(String courseId, String courseTitle, String courseDomain, String courseDuration,
                      String coursePrice, String studentId, String studentName, String studentEmail,
                      String studentPhone, String studentCollege, String studentRoll,
                      String cardNumber, String expiry, String cvv, String enrollmentDate) {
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

        this.cardNumber = cardNumber;
        this.expiry = expiry;
        this.cvv = cvv;
        this.enrollmentDate = enrollmentDate;
    }

    // Getters & setters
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

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getExpiry() { return expiry; }
    public void setExpiry(String expiry) { this.expiry = expiry; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public String getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(String enrollmentDate) { this.enrollmentDate = enrollmentDate; }
}
