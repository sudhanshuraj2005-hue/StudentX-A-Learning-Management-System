package com.example.studentx;

public class SearchItem {
    private String courseId;       // The ID of the course
    private String userId;         // The student who enrolled
    private String title;          // Optional: course title
    private String type;           // Optional: course type
    private String aboutCourse;    // Optional: brief info
    private String detailDescription;
    private String instructor;
    private String price;
    private float rating;
    private String requirements;
    private String whatYouWillLearn;
    private String imageUrl;
    private String videoUrl;

    public SearchItem() {
        // Required empty constructor for Firebase
    }

    // Constructor for enrolled course reference
    public SearchItem(String courseId, String userId) {
        this.courseId = courseId;
        this.userId = userId;
    }

    // Full constructor if you want to store all course details
    public SearchItem(String courseId, String userId, String title, String type,
                      String aboutCourse, String detailDescription, String instructor,
                      String price, float rating, String requirements,
                      String whatYouWillLearn, String imageUrl, String videoUrl) {
        this.courseId = courseId;
        this.userId = userId;
        this.title = title;
        this.type = type;
        this.aboutCourse = aboutCourse;
        this.detailDescription = detailDescription;
        this.instructor = instructor;
        this.price = price;
        this.rating = rating;
        this.requirements = requirements;
        this.whatYouWillLearn = whatYouWillLearn;
        this.imageUrl = imageUrl;
        this.videoUrl = videoUrl;
    }

    // 🔽 Getters & Setters 🔽
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAboutCourse() { return aboutCourse; }
    public void setAboutCourse(String aboutCourse) { this.aboutCourse = aboutCourse; }

    public String getDetailDescription() { return detailDescription; }
    public void setDetailDescription(String detailDescription) { this.detailDescription = detailDescription; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }

    public String getWhatYouWillLearn() { return whatYouWillLearn; }
    public void setWhatYouWillLearn(String whatYouWillLearn) { this.whatYouWillLearn = whatYouWillLearn; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
}
