package com.example.studentx;

public class StudentInfo {

    private String name, email, phone, course, year, studentId, institute, address;
    private String profileImageUrl; // store local image URI as string

    // Empty constructor for Firebase
    public StudentInfo() {}

    public StudentInfo(String name, String email, String phone, String course, String year,
                       String studentId, String institute, String address, String profileImageUrl) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.year = year;
        this.studentId = studentId;
        this.institute = institute;
        this.address = address;
        this.profileImageUrl = profileImageUrl;
    }

    // Getters & Setters
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getCourse() { return course; }
    public String getYear() { return year; }
    public String getStudentId() { return studentId; }
    public String getInstitute() { return institute; }
    public String getAddress() { return address; }
    public String getProfileImageUrl() { return profileImageUrl; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setCourse(String course) { this.course = course; }
    public void setYear(String year) { this.year = year; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setInstitute(String institute) { this.institute = institute; }
    public void setAddress(String address) { this.address = address; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
}
