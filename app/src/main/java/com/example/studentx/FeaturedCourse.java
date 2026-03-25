package com.example.studentx;

public class FeaturedCourse {
    private String title;
    private String imageUrl;

    public FeaturedCourse() {
        // Required for Firebase
    }

    public FeaturedCourse(String title, String imageUrl) {
        this.title = title;
        this.imageUrl = imageUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
