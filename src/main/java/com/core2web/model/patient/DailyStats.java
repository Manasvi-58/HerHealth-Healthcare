

package com.core2web.model.patient;

public class DailyStats {
    private String date;
    private String dayName; // e.g. Monday, Tuesday
    private int totalTasks;
    private int completedTasks;
    private int percent;
    private long timestamp;

    public DailyStats() {}
    public DailyStats(String date, String dayName, int totalTasks, int completedTasks) {
        this.date = date;
        this.dayName = dayName;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.percent = totalTasks > 0 ? (completedTasks * 100 / totalTasks) : 0;
        this.timestamp = System.currentTimeMillis();
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getDayName() { return dayName; }
    public void setDayName(String dayName) { this.dayName = dayName; }
    public int getTotalTasks() { return totalTasks; }
    public void setTotalTasks(int totalTasks) { this.totalTasks = totalTasks; }
    public int getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(int completedTasks) { this.completedTasks = completedTasks; }
    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
