package com.example.studentx;

public class SubjectModel {
    private String id; // Firebase unique ID (node key)
    private String title;
    private String detailDescription;
    private String imageUrl;
    private String instructor;
    private String price;
    private float rating;
    private String aboutCourse;
    private String whatYouLearn;
    private String videoUrl;
    private String whatYouWillLearn;
    private String requirements;

    // ✅ Empty constructor required for Firebase
    public SubjectModel() {}

    // ✅ Constructor WITHOUT ID (when pushing new data, Firebase generates ID)
    public SubjectModel(String title, String detailDescription, String imageUrl,
                        String instructor, String price, float rating,
                        String aboutCourse, String whatYouLearn, String videoUrl,
                        String whatYouWillLearn, String requirements) {
        this.title = title;
        this.detailDescription = detailDescription;
        this.imageUrl = imageUrl;
        this.instructor = instructor;
        this.price = price;
        this.rating = rating;
        this.aboutCourse = aboutCourse;
        this.whatYouLearn = whatYouLearn;
        this.videoUrl = videoUrl;
        this.whatYouWillLearn = whatYouWillLearn;
        this.requirements = requirements;
    }

    // ✅ Constructor WITH ID (when you want to save the ID too)
    public SubjectModel(String id, String title, String detailDescription, String imageUrl,
                        String instructor, String price, float rating,
                        String aboutCourse, String whatYouLearn, String videoUrl,
                        String whatYouWillLearn, String requirements) {
        this.id = id;
        this.title = title;
        this.detailDescription = detailDescription;
        this.imageUrl = imageUrl;
        this.instructor = instructor;
        this.price = price;
        this.rating = rating;
        this.aboutCourse = aboutCourse;
        this.whatYouLearn = whatYouLearn;
        this.videoUrl = videoUrl;
        this.whatYouWillLearn = whatYouWillLearn;
        this.requirements = requirements;
    }

    // ✅ Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDetailDescription() { return detailDescription; }
    public String getImageUrl() { return imageUrl; }
    public String getInstructor() { return instructor; }
    public String getPrice() { return price; }
    public float getRating() { return rating; }
    public String getAboutCourse() { return aboutCourse; }
    public String getWhatYouLearn() { return whatYouLearn; }
    public String getVideoUrl() { return videoUrl; }
    public String getWhatYouWillLearn() { return whatYouWillLearn; }
    public String getRequirements() { return requirements; }

    // ✅ Setters
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDetailDescription(String detailDescription) { this.detailDescription = detailDescription; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setInstructor(String instructor) { this.instructor = instructor; }
    public void setPrice(String price) { this.price = price; }
    public void setRating(float rating) { this.rating = rating; }
    public void setAboutCourse(String aboutCourse) { this.aboutCourse = aboutCourse; }
    public void setWhatYouLearn(String whatYouLearn) { this.whatYouLearn = whatYouLearn; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public void setWhatYouWillLearn(String whatYouWillLearn) { this.whatYouWillLearn = whatYouWillLearn; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
}
