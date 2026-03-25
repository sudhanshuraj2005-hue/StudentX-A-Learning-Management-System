package com.example.studentx;



public class LiveClass {
    public String key; // Firebase node key
    public String title;
    public String time;
    public String platform;
    public String link;
    public String imageUrl;
    public boolean isLive;

    public LiveClass() {} // Required for Firebase

    public LiveClass(String key, String title, String time, String platform, String link, String imageUrl, boolean isLive) {
        this.key = key;
        this.title = title;
        this.time = time;
        this.platform = platform;
        this.link = link;
        this.imageUrl = imageUrl;
        this.isLive = isLive;
    }
}


