package com.core2web.model.patient;

public class FamilyMember {
    private String id;
    private String name;
    private String relation;
    private String phone;
    private String email;
    private String status;
    private String icon;

    public FamilyMember() {}

    public FamilyMember(String id, String name, String relation, String phone, String email, String status, String icon) {
        this.id = id; this.name = name; this.relation = relation; 
        this.phone = phone; this.email = email; this.status = status; this.icon = icon;
    }

    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getRelation() { return relation; } public void setRelation(String relation) { this.relation = relation; }
    public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getIcon() { return icon; } public void setIcon(String icon) { this.icon = icon; }
}
