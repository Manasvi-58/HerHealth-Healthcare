
package com.core2web.model.patient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MedicalRecord {
    private String recordId;
    private String userEmail;
    private String reportName;
    private String date;
    private String provider;
    private String statusText;
    private String statusColor;
    private String statusBg;
    private String summary;
    private String fileUrl;
    private String fileName;
    private long uploadTimestamp;
    private List<RecordMarker> markers = new ArrayList<>();

    public MedicalRecord() {}

    public MedicalRecord(String userEmail, String reportName, String date, String provider, String statusText, String summary) {
        this.userEmail = userEmail;
        this.reportName = reportName;
        this.date = date;
        this.provider = provider;
        this.statusText = statusText;
        this.summary = summary;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("recordId", recordId);
        map.put("userEmail", userEmail);
        map.put("reportName", reportName);
        map.put("date", date);
        map.put("provider", provider);
        map.put("statusText", statusText);
        map.put("statusColor", statusColor);
        map.put("statusBg", statusBg);
        map.put("summary", summary);
        map.put("fileUrl", fileUrl);
        map.put("fileName", fileName);
        map.put("uploadTimestamp", uploadTimestamp);

        List<Map<String, String>> markersList = new ArrayList<>();
        for (RecordMarker m : markers) {
            markersList.add(m.toMap());
        }
        map.put("markers", markersList);
        return map;
    }

    @SuppressWarnings("unchecked")
    public static MedicalRecord fromMap(Map<String, Object> map) {
        MedicalRecord r = new MedicalRecord();
        r.recordId = (String) map.get("recordId");
        r.userEmail = (String) map.get("userEmail");
        r.reportName = (String) map.get("reportName");
        r.date = (String) map.get("date");
        r.provider = (String) map.get("provider");
        r.statusText = (String) map.get("statusText");
        r.statusColor = (String) map.get("statusColor");
        r.statusBg = (String) map.get("statusBg");
        r.summary = (String) map.get("summary");
        r.fileUrl = (String) map.get("fileUrl");
        r.fileName = (String) map.get("fileName");
        if (map.get("uploadTimestamp") != null) {
            r.uploadTimestamp = ((Number) map.get("uploadTimestamp")).longValue();
        }

        List<Map<String, Object>> markersList = (List<Map<String, Object>>) map.get("markers");
        if (markersList != null) {
            for (Map<String, Object> m : markersList) {
                r.markers.add(RecordMarker.fromMap(m));
            }
        }
        return r;
    }

    // Getters and Setters
    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public String getUserEmail() { return userEmail; }
    public String getReportName() { return reportName; }
    public String getDate() { return date; }
    public String getProvider() { return provider; }
    public String getStatusText() { return statusText; }
    public String getStatusColor() { return statusColor; }
    public void setStatusColor(String c) { this.statusColor = c; }
    public String getStatusBg() { return statusBg; }
    public void setStatusBg(String bg) { this.statusBg = bg; }
    public String getSummary() { return summary; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String url) { this.fileUrl = url; }
    public String getFileName() { return fileName; }
    public void setFileName(String name) { this.fileName = name; }
    public long getUploadTimestamp() { return uploadTimestamp; }
    public void setUploadTimestamp(long ts) { this.uploadTimestamp = ts; }
    public List<RecordMarker> getMarkers() { return markers; }
    public void setMarkers(List<RecordMarker> markers) { this.markers = markers; }
}
