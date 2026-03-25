package com.example.studentx;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;

public class StudentXApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Force Light Mode globally for all activities
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
    }
}
