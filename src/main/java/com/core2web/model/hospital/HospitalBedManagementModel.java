package com.core2web.model.hospital;

public class HospitalBedManagementModel {
    private String bedNo;
    private String type;
    private String floor;
    private String status;
    private String patient;
    private String admittedDate;

    public HospitalBedManagementModel() {
        // Empty constructor required for Firestore
    }

    public HospitalBedManagementModel(String bedNo, String type, String floor, String status, String patient, String admittedDate) {
        this.bedNo = bedNo;
        this.type = type;
        this.floor = floor;
        this.status = status;
        this.patient = patient;
        this.admittedDate = admittedDate;
    }

    public String getBedNo() { return bedNo; }
    public void setBedNo(String bedNo) { this.bedNo = bedNo; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPatient() { return patient; }
    public void setPatient(String patient) { this.patient = patient; }

    public String getAdmittedDate() { return admittedDate; }
    public void setAdmittedDate(String admittedDate) { this.admittedDate = admittedDate; }
}
