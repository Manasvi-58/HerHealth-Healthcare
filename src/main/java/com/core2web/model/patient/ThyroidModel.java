package com.core2web.model.patient;

public class ThyroidModel {
    private String email;
    private String tsh;
    private String freeT3;
    private String freeT4;
    private String tshStatus;
    private String t3Status;
    private String t4Status;
    private String lastUpdated;

    public ThyroidModel() {
    }

    public ThyroidModel(String email, String tsh, String freeT3, String freeT4,
                        String tshStatus, String t3Status, String t4Status, String lastUpdated) {
        this.email = email;
        this.tsh = tsh;
        this.freeT3 = freeT3;
        this.freeT4 = freeT4;
        this.tshStatus = tshStatus;
        this.t3Status = t3Status;
        this.t4Status = t4Status;
        this.lastUpdated = lastUpdated;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTsh() { return tsh; }
    public void setTsh(String tsh) { this.tsh = tsh; }

    public String getFreeT3() { return freeT3; }
    public void setFreeT3(String freeT3) { this.freeT3 = freeT3; }

    public String getFreeT4() { return freeT4; }
    public void setFreeT4(String freeT4) { this.freeT4 = freeT4; }

    public String getTshStatus() { return tshStatus; }
    public void setTshStatus(String tshStatus) { this.tshStatus = tshStatus; }

    public String getT3Status() { return t3Status; }
    public void setT3Status(String t3Status) { this.t3Status = t3Status; }

    public String getT4Status() { return t4Status; }
    public void setT4Status(String t4Status) { this.t4Status = t4Status; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}
