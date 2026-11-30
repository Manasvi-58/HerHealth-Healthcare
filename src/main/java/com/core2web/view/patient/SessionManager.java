package com.core2web.view.patient;
public class SessionManager {
    
    private static String userEmail = "";

    public static void setUserEmail(String email) {
        userEmail = email;
    }

    public static String getUserEmail() {
        return userEmail;
    }
}
