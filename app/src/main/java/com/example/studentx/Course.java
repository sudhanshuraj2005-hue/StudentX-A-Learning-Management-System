package com.example.studentx;

public class Course {
    private String title;
    private String instructor;
    private String price;
    private String imageUrl;
    private double rating;
    private String category;
    private String duration;
    private String level;
    private String language;
    private String id;

    public Course() {
        // Required for Firebase deserialization
    }

    public Course(String title, String instructor, String price, String imageUrl,
                  double rating, String category, String duration,
                  String level, String language) {
        this.title = title;
        this.instructor = instructor;
        this.price = price;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.category = category;
        this.duration = duration;
        this.level = level;
        this.language = language;
    }

    // Getters and Setters

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
