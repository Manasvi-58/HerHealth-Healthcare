package com.core2web.model.patient;

public class AnemiaModel {
    private String email;
    private String hemoglobin;
    private String ferritin;
    private String ironSupplement;
    private String hbStatus;
    private String ferritinStatus;
    private String severity;
    private String lastUpdated;

    public AnemiaModel() {
    }

    public AnemiaModel(String email, String hemoglobin, String ferritin, String ironSupplement,
                       String hbStatus, String ferritinStatus, String severity, String lastUpdated) {
        this.email = email;
        this.hemoglobin = hemoglobin;
        this.ferritin = ferritin;
        this.ironSupplement = ironSupplement;
        this.hbStatus = hbStatus;
        this.ferritinStatus = ferritinStatus;
        this.severity = severity;
        this.lastUpdated = lastUpdated;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHemoglobin() { return hemoglobin; }
    public void setHemoglobin(String hemoglobin) { this.hemoglobin = hemoglobin; }

    public String getFerritin() { return ferritin; }
    public void setFerritin(String ferritin) { this.ferritin = ferritin; }

    public String getIronSupplement() { return ironSupplement; }
    public void setIronSupplement(String ironSupplement) { this.ironSupplement = ironSupplement; }

    public String getHbStatus() { return hbStatus; }
    public void setHbStatus(String hbStatus) { this.hbStatus = hbStatus; }

    public String getFerritinStatus() { return ferritinStatus; }
    public void setFerritinStatus(String ferritinStatus) { this.ferritinStatus = ferritinStatus; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}
