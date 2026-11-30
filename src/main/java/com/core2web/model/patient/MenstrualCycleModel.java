package com.core2web.model.patient;
public class MenstrualCycleModel {
    private String email;
    private String averageCycle;
    private String variation;
    private String lastPeriodStart;
    private String nextPeriodPredicted;
    private String lastUpdated;

    public MenstrualCycleModel() {
    }

    public MenstrualCycleModel(String email, String averageCycle, String variation,
                                String lastPeriodStart, String nextPeriodPredicted, String lastUpdated) {
        this.email = email;
        this.averageCycle = averageCycle;
        this.variation = variation;
        this.lastPeriodStart = lastPeriodStart;
        this.nextPeriodPredicted = nextPeriodPredicted;
        this.lastUpdated = lastUpdated;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAverageCycle() { return averageCycle; }
    public void setAverageCycle(String averageCycle) { this.averageCycle = averageCycle; }

    public String getVariation() { return variation; }
    public void setVariation(String variation) { this.variation = variation; }

    public String getLastPeriodStart() { return lastPeriodStart; }
    public void setLastPeriodStart(String lastPeriodStart) { this.lastPeriodStart = lastPeriodStart; }

    public String getNextPeriodPredicted() { return nextPeriodPredicted; }
    public void setNextPeriodPredicted(String nextPeriodPredicted) { this.nextPeriodPredicted = nextPeriodPredicted; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}
