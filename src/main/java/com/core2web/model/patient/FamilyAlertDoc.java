package com.core2web.model.patient;
import java.util.ArrayList;
import java.util.List;

public class FamilyAlertDoc {
    private String userEmail;
    private List<FamilyMember> members;
    private List<AlertHistory> alertHistory;

    public FamilyAlertDoc() {
        this.members = new ArrayList<>();
        this.alertHistory = new ArrayList<>();
    }

    public String getUserEmail() { return userEmail; } public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public List<FamilyMember> getMembers() { return members; } public void setMembers(List<FamilyMember> members) { this.members = members; }
    public List<AlertHistory> getAlertHistory() { return alertHistory; } public void setAlertHistory(List<AlertHistory> alertHistory) { this.alertHistory = alertHistory; }
}
