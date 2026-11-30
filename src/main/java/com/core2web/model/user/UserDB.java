package com.core2web.model.user;
public class UserDB {
    private String FullName;
    private String Email;
    private String PhoneNo;
    private String userID;
    private String role;

    public UserDB() {
    }

    public UserDB(String fullName, String email, String phoneNo, String userID, String role) {
        this.FullName = fullName;
        this.Email = email;
        this.PhoneNo = phoneNo;
        this.userID = userID;
        this.role = role;
    }

    public String getFullName() {
        return FullName;
    }

    public void setFullName(String fullName) {
        FullName = fullName;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }

    public String getPhoneNo() {
        return PhoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        PhoneNo = phoneNo;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
