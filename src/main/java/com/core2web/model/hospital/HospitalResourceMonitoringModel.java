
    
package com.core2web.model.hospital;

public class HospitalResourceMonitoringModel {
    private String name;
    private String icon;
    private int total;
    private int inUse;
    private int available;
    private int maintenance;

    public HospitalResourceMonitoringModel() {
        // Empty constructor required for Firestore
    }

    public HospitalResourceMonitoringModel(String name, String icon, int total, int inUse, int available, int maintenance) {
        this.name = name;
        this.icon = icon;
        this.total = total;
        this.inUse = inUse;
        this.available = available;
        this.maintenance = maintenance;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public int getInUse() { return inUse; }
    public void setInUse(int inUse) { this.inUse = inUse; }

    public int getAvailable() { return available; }
    public void setAvailable(int available) { this.available = available; }

    public int getMaintenance() { return maintenance; }
    public void setMaintenance(int maintenance) { this.maintenance = maintenance; }
}
