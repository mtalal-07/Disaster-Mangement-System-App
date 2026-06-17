package com.dms.app.utils;

/**
 * Utility class for input validation - Standard Java version to avoid environment issues
 */
public class Validator {
    
    /**
     * Validate email format using standard regex
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return false;
        String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailPattern);
    }
    
    /**
     * Validate password (minimum 6 characters)
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }
    
    /**
     * Validate phone number (minimum 10 digits)
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return phone.replaceAll("\\D", "").length() >= 10;
    }
    
    /**
     * Validate name (not empty, minimum 2 characters)
     */
    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }
    
    /**
     * Validate required field (not empty)
     */
    public static boolean isRequiredFieldFilled(String field) {
        return field != null && !field.trim().isEmpty();
    }
}
