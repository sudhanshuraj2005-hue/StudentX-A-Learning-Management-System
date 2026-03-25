package com.example.studentx;

public class ContactMessage {
    public String name, email, college, subject, message;

    public ContactMessage() {
        // required empty constructor for Firebase
    }

    public ContactMessage(String name, String email, String college, String subject, String message) {
        this.name = name;
        this.email = email;
        this.college = college;
        this.subject = subject;
        this.message = message;
    }
}
