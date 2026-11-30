
package com.core2web.model.hospital;

public class HospitalDB {
    private String uid;
    private String hospitalName;
    private String email;
    private String contactNo;
    private String emergencyNo;
    private String registrationNo;
    private String licenseNo;
    private String workingHr;
    private String address;
    private String about;
    private String hospitalId;
    private String role = "Hospital";

    public HospitalDB() {}

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContactNo() { return contactNo; }
    public void setContactNo(String contactNo) { this.contactNo = contactNo; }

    public String getEmergencyNo() { return emergencyNo; }
    public void setEmergencyNo(String emergencyNo) { this.emergencyNo = emergencyNo; }

    public String getRegistrationNo() { return registrationNo; }
    public void setRegistrationNo(String registrationNo) { this.registrationNo = registrationNo; }

    public String getLicenseNo() { return licenseNo; }
    public void setLicenseNo(String licenseNo) { this.licenseNo = licenseNo; }

    public String getWorkingHr() { return workingHr; }
    public void setWorkingHr(String workingHr) { this.workingHr = workingHr; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getHospitalId() {
    return hospitalId;
}

public void setHospitalId(String hospitalId) {
    this.hospitalId = hospitalId;
}

}
