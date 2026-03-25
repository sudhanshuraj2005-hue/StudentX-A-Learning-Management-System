package com.example.studentx;

public class Group {
    private String name;
    private String description;
    private String joinCode;
    private long createdAt;

    // Required empty public constructor for Firebase
    public Group() {
    }

    // Constructor to create a new Group object
    public Group(String name, String description, String joinCode) {
        this.name = name;
        this.description = description;
        this.joinCode = joinCode;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters (and setters are optional, but useful if you plan to update fields)
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    // Optional Setters for completeness
    public void setName(String name) {
        this.name = name;
    }
    // ... other setters
}
