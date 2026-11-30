

package com.core2web.model.user;

public class UserSession {

    private static UserSession instance;

    private static String email;
    private static String role;
    private String fullName;
    private String userId;

    public UserSession() {}

    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    // Login
    public static void setLoggedInUser(String email, String role) {
        UserSession s = getInstance();
        s.email = email;
        s.role = role;
    }

    public static void setLoggedInUser(String email, String role,
                                       String fullName, String userId) {
        UserSession s = getInstance();
        s.email = email;
        s.role = role;
        s.fullName = fullName;
        s.userId = userId;
    }

    // Logout
    public static void clearSession() {
        instance = new UserSession();
    }

    // -------- Static Getters --------
    public static String getLoggedInEmail() {
        return getInstance().email;
    }

    public static String getLoggedInRole() {
        return getInstance().role;
    }

    public static String getLoggedInName() {
        return getInstance().fullName;
    }

    public static String getLoggedInUserId() {
        return getInstance().userId;
    }

    // -------- Instance Getters --------
    public static String getEmail() {
        return email;
    }

    public static String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    // Added getUserName() method
    public String getUserName() {
        return fullName;
    }

    public String getUserId() {
        return userId;
    }

    // -------- Setters --------
    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Added setUserName() method
    public void setUserName(String userName) {
        this.fullName = userName;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public boolean isLoggedIn() {
        return email != null && !email.isEmpty();
    }
}
