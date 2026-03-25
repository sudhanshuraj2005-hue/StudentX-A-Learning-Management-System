package com.example.studentx;

public class InternshipApplication {
    public String name, email, address, domain, college;

    public InternshipApplication() {
        // Required for Firebase
    }

    public InternshipApplication(String name, String email, String address, String domain, String college) {
        this.name = name;
        this.email = email;
        this.address = address;
        this.domain = domain;
        this.college = college;
    }
}
