package com.dms.app.utils;

/**
 * Constants class containing all API endpoints and configuration values
 */
public class Constants {
    
    // Base URL for API - Change this to your PHP backend URL
    // Use http://10.0.2.2 for Android emulator connecting to localhost
    // Use your computer's IP address for real devices on same network
    public static final String BASE_URL = "http://10.34.54.204/Web/api/";
    
    // Supabase Configuration
    // Get these from your Supabase project settings
    public static final String SUPABASE_URL = "https://coqnlmlstaegkxhbcjzo.supabase.co";
    public static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNvcW5sbWxzdGFlZ2t4aGJjanpvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY2NzU4MzYsImV4cCI6MjA5MjI1MTgzNn0.yWw3WDEU1yPJNdzKBr23baGXOmdzA24JpYBBfLyEBKk";

    // Demo credentials that always work inside the app
    public static final String DEMO_EMAIL = "demo@demo.com";
    public static final String DEMO_PASSWORD = "Demo12345";
    public static final String DEMO_NAME = "Demo User";
    public static final String DEMO_PHONE = "9999999999";

    // Admin credentials
    public static final String ADMIN_EMAIL = "admin@dms.com";
    public static final String ADMIN_PASSWORD = "Admin@123";
    public static final String ADMIN_NAME = "System Administrator";
    public static final String ADMIN_PHONE = "9876543210";
    
    // Supabase Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_DISASTERS = "disasters";
    public static final String TABLE_HELPLINES = "helplines";
    public static final String TABLE_HELP_REQUESTS = "help_requests";
    public static final String TABLE_NOTIFICATIONS = "notifications";
    
    // API Endpoints
    public static final String API_LOGIN = "login_api.php";
    public static final String API_REGISTER = "register_api.php";
    public static final String API_SEND_HELP = "send_help.php";
    public static final String API_REPORT_DISASTER = "report_disaster.php";
    public static final String API_GET_DISASTERS = "get_disasters.php";
    public static final String API_GET_HELPLINES = "get_helplines.php";
    public static final String API_GET_ALERTS = "get_alerts.php";
    public static final String API_GET_PROFILE = "get_profile.php";
    public static final String API_UPDATE_PROFILE = "update_profile.php";
    
    // Shared Preferences
    public static final String PREF_NAME = "DMS_Preferences";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_PHONE = "user_phone";
    public static final String KEY_USER_TOKEN = "user_token";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    
    // Request Codes
    public static final int LOCATION_REQUEST_CODE = 1001;
    public static final int PHONE_CALL_REQUEST_CODE = 1002;
    
    // Disaster Types
    public static final String DISASTER_FLOOD = "Flood";
    public static final String DISASTER_FIRE = "Fire";
    public static final String DISASTER_EARTHQUAKE = "Earthquake";
    public static final String DISASTER_STORM = "Storm";
    public static final String DISASTER_OTHER = "Other";
    
    // Helpline Types
    public static final String HELPLINE_HOSPITAL = "Hospital";
    public static final String HELPLINE_POLICE = "Police";
    public static final String HELPLINE_RESCUE = "Rescue";
    public static final String HELPLINE_FIRE = "Fire Station";
    
    // Marker Colors
    public static final int MARKER_COLOR_FLOOD = 0xFFFF0000; // Red
    public static final int MARKER_COLOR_FIRE = 0xFFFF6600;  // Orange
    public static final int MARKER_COLOR_EARTHQUAKE = 0xFF9900FF; // Purple
    public static final int MARKER_COLOR_STORM = 0xFF0000FF; // Blue
    public static final int MARKER_COLOR_HELPLINE = 0xFF00AA00; // Green
}
