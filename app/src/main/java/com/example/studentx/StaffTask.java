package com.example.studentx;

public class StaffTask {

    private String id;
    private String title;
    private String description;
    private String staffName;
    private String staffRole;

    // Default constructor required for Firebase
    public StaffTask() {
    }

    public StaffTask(String id, String title, String description, String staffName, String staffRole) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.staffName = staffName;
        this.staffRole = staffRole;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStaffName() {
        return staffName;
    }

    public void setStaffName(String staffName) {
        this.staffName = staffName;
    }

    public String getStaffRole() {
        return staffRole;
    }

    public void setStaffRole(String staffRole) {
        this.staffRole = staffRole;
    }
}
