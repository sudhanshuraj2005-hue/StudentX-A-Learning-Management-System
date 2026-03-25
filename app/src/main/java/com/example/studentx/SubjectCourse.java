package com.example.studentx;

public class SubjectCourse {

    // Unique ID for each course (Firebase key)
    private String courseId;

    // Basic course info
    private String aboutCourse;
    private String imageUrl;
    private String instructor;
    private String price;
    private float rating; // ✅ float type for rating
    private String title;

    // Extra details
    private String whatYouLearn;
    private String videoUrl;
    private String detailDescription;
    private String whatYouWillLearn;
    private String requirements;

    // Empty constructor for Firebase
    public SubjectCourse() {}

    // Full constructor
    public SubjectCourse(String courseId, String aboutCourse, String imageUrl, String instructor,
                         String price, float rating, String title,
                         String whatYouLearn, String videoUrl, String detailDescription,
                         String whatYouWillLearn, String requirements) {
        this.courseId = courseId;
        this.aboutCourse = aboutCourse;
        this.imageUrl = imageUrl;
        this.instructor = instructor;
        this.price = price;
        this.rating = rating;
        this.title = title;
        this.whatYouLearn = whatYouLearn;
        this.videoUrl = videoUrl;
        this.detailDescription = detailDescription;
        this.whatYouWillLearn = whatYouWillLearn;
        this.requirements = requirements;
    }

    // ✅ Getter & Setter for courseId
    public String getCourseId() {
        return courseId;
    }
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    // Other Getters
    public String getAboutCourse() { return aboutCourse; }
    public String getImageUrl() { return imageUrl; }
    public String getInstructor() { return instructor; }
    public String getPrice() { return price; }
    public float getRating() { return rating; }
    public String getTitle() { return title; }
    public String getWhatYouLearn() { return whatYouLearn; }
    public String getVideoUrl() { return videoUrl; }
    public String getDetailDescription() { return detailDescription; }
    public String getWhatYouWillLearn() { return whatYouWillLearn; }
    public String getRequirements() { return requirements; }
}
