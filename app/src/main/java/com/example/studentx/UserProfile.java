package com.example.studentx;



public class UserProfile {
    public String name, email, phone, course, profileImage;

    public UserProfile() {} // Required for Firebase

    public UserProfile(String name, String email, String phone, String course, String profileImage) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.course = course;
        this.profileImage = profileImage;
    }
}

