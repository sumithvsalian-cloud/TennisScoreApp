package com.example.tennisscoreapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages the user login session and app preferences using SharedPreferences.
 */
public class SessionManager {
    private static final String PREF_NAME = "TennisScoreSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_NAME = "userName";
    private static final String KEY_USER_EMAIL = "userEmail";
    private static final String KEY_THEME = "appTheme"; // 0=System, 1=Light, 2=Dark

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(int userId, String name, String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public void logoutUser() {
        // Clear user data, but keep theme preference
        int currentTheme = getThemePref();
        editor.clear();
        editor.apply();
        setThemePref(currentTheme); // Restore theme pref
    }

    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return pref.getString(KEY_USER_NAME, "");
    }
    
    public String getUserEmail() {
        return pref.getString(KEY_USER_EMAIL, "");
    }

    // Theme Management
    public void setThemePref(int theme) {
        editor.putInt(KEY_THEME, theme);
        editor.apply();
    }

    public int getThemePref() {
        return pref.getInt(KEY_THEME, 0); // Default to System (0)
    }
}
