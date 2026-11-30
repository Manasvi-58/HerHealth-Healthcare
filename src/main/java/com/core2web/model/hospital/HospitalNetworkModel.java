
    
package com.core2web.model.hospital;

import java.util.List;

public class HospitalNetworkModel {
    private String id; // Firebase Document ID
    private String name;
    private String city;
    private int totalBeds;
    private boolean emergencyAvailable;
    private String status;
    private List<String> specialties;
    private String phone;

    public HospitalNetworkModel() {
        // Empty constructor required by Firebase Firestore
    }

    public HospitalNetworkModel(String name, String city, int totalBeds, boolean emergencyAvailable, String status, List<String> specialties, String phone) {
        this.name = name;
        this.city = city;
        this.totalBeds = totalBeds;
        this.emergencyAvailable = emergencyAvailable;
        this.status = status;
        this.specialties = specialties;
        this.phone = phone;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public int getTotalBeds() { return totalBeds; }
    public void setTotalBeds(int totalBeds) { this.totalBeds = totalBeds; }

    public boolean isEmergencyAvailable() { return emergencyAvailable; }
    public void setEmergencyAvailable(boolean emergencyAvailable) { this.emergencyAvailable = emergencyAvailable; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getSpecialties() { return specialties; }
    public void setSpecialties(List<String> specialties) { this.specialties = specialties; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
