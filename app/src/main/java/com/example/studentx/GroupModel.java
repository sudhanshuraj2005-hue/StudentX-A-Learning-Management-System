package com.example.studentx;

// Used to hold the data for display in the RecyclerView
public class GroupModel {
    private String groupId;
    private String name;
    private String createdBy; // The mentor's name

    // Required empty constructor for Firebase
    public GroupModel() {}

    public GroupModel(String groupId, String name, String createdBy) {
        this.groupId = groupId;
        this.name = name;
        this.createdBy = createdBy;
    }

    // Getters
    public String getGroupId() { return groupId; }
    public String getName() { return name; }
    public String getCreatedBy() { return createdBy; }

    // Setters (if needed)
    public void setGroupId(String groupId) { this.groupId = groupId; }
    public void setName(String name) { this.name = name; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}