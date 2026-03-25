package com.example.studentx;

public class RecommendedModel {

    // Firebase push key (not stored in DB, only used locally)
    private String courseId;

    // Course fields stored in Firebase
    private String courseTitle;
    private String details;
    private String imageUrl;
    private String recdescription;
    private String instructor;
    private String price;
    private String rating;
    private String learners;

    // Empty constructor required for Firebase
    public RecommendedModel() {}

    // Full constructor (optional, useful for manual object creation)
    public RecommendedModel(String courseId, String courseTitle, String details,
                            String imageUrl, String recdescription,
                            String instructor, String price,
                            String rating, String learners) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.details = details;
        this.imageUrl = imageUrl;
        this.recdescription = recdescription;
        this.instructor = instructor;
        this.price = price;
        this.rating = rating;
        this.learners = learners;
    }

    // --- Getters ---
    public String getCourseId() { return courseId; }
    public String getCourseTitle() { return courseTitle; }
    public String getDetails() { return details; }
    public String getImageUrl() { return imageUrl; }
    public String getRecdescription() { return recdescription; }
    public String getInstructor() { return instructor; }
    public String getPrice() { return price; }
    public String getRating() { return rating; }
    public String getLearners() { return learners; }

    // --- Setters ---
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public void setDetails(String details) { this.details = details; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setRecdescription(String recdescription) { this.recdescription = recdescription; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public void setPrice(String price) { this.price = price; }
    public void setRating(String rating) { this.rating = rating; }
    public void setLearners(String learners) { this.learners = learners; }
}
