package com.core2web.model.admin;

public class AdminDB {
     private String fullName;
     private String email;
     private String phoneNo;
    
    public AdminDB(){

    }
    public AdminDB(String fullName, String email, String phoneNo){
        this.fullName = fullName;
        this.email=email;
        this.phoneNo = phoneNo;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getEmail() {
        return email;
    }
    public String getPhoneNo() {
        return phoneNo;
    }
    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    
    }
}

