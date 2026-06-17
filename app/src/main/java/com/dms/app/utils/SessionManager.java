package com.dms.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.dms.app.models.User;

/**
 * Session Manager for handling user sessions with SharedPreferences
 */
public class SessionManager {
    
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private Context context;
    
    public SessionManager(Context context) {
        this.context = context;
        sharedPreferences = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }
    
    /**
     * Save user login session
     */
    public void saveLoginSession(User user) {
        saveLoginSession(user, "user");
    }

    /**
     * Save user login session with role
     */
    public void saveLoginSession(User user, String role) {
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.putString(Constants.KEY_USER_ID, user.getId());
        editor.putString(Constants.KEY_USER_NAME, user.getName());
        editor.putString(Constants.KEY_USER_EMAIL, user.getEmail());
        editor.putString(Constants.KEY_USER_PHONE, user.getPhone());
        editor.putString(Constants.KEY_USER_ROLE, role);
        if (user.getToken() != null) {
            editor.putString(Constants.KEY_USER_TOKEN, user.getToken());
        }
        editor.apply();
    }

    public String getUserToken() {
        return sharedPreferences.getString(Constants.KEY_USER_TOKEN, null);
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }
    
    /**
     * Get user ID
     */
    public String getUserId() {
        return sharedPreferences.getString(Constants.KEY_USER_ID, null);
    }
    
    /**
     * Get user name
     */
    public String getUserName() {
        return sharedPreferences.getString(Constants.KEY_USER_NAME, "User");
    }
    
    /**
     * Get user email
     */
    public String getUserEmail() {
        return sharedPreferences.getString(Constants.KEY_USER_EMAIL, "");
    }
    
    /**
     * Get user phone
     */
    public String getUserPhone() {
        return sharedPreferences.getString(Constants.KEY_USER_PHONE, "");
    }

    /**
     * Get user role
     */
    public String getUserRole() {
        return sharedPreferences.getString(Constants.KEY_USER_ROLE, "user");
    }

    /**
     * Check if user is admin
     */
    public boolean isAdmin() {
        return "admin".equals(getUserRole());
    }
    
    /**
     * Clear session (logout)
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
