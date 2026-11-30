package com.core2web.model.patient;

public class HospitalStaffDoctor {
    private String name;
    private String hospitalEmail;
    private String department;
    private String phone;
    private String shift;
    private String status;      // Emergency / Available / etc.
    private String ward;
    private int years;

    public HospitalStaffDoctor() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getHospitalEmail() { return hospitalEmail; }
    public void setHospitalEmail(String hospitalEmail) { this.hospitalEmail = hospitalEmail; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public int getYears() { return years; }
    public void setYears(int years) { this.years = years; }
}
