package com.example.tennisscoreapp;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.tennisscoreapp.utils.SessionManager;

/**
 * Custom Application class to apply the theme globally when the app starts.
 */
public class TennisApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        SessionManager session = new SessionManager(this);
        int theme = session.getThemePref();
        
        if (theme == 1) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); // Light
        } else if (theme == 2) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES); // Dark
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM); // System
        }
    }
}
