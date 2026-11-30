

package com.core2web.model.patient;
import java.util.HashMap;
import java.util.Map;

public class RecordMarker {
    private String name;
    private String value;
    private String status;
    private String statusColor;
    private String statusBg;

    public RecordMarker() {}

    public RecordMarker(String name, String value, String status, String statusColor, String statusBg) {
        this.name = name;
        this.value = value;
        this.status = status;
        this.statusColor = statusColor;
        this.statusBg = statusBg;
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        map.put("name", name);
        map.put("value", value);
        map.put("status", status);
        map.put("statusColor", statusColor);
        map.put("statusBg", statusBg);
        return map;
    }

    public static RecordMarker fromMap(Map<String, Object> map) {
        return new RecordMarker(
            (String) map.get("name"),
            (String) map.get("value"),
            (String) map.get("status"),
            (String) map.get("statusColor"),
            (String) map.get("statusBg")
        );
    }

    public String getName() { return name; }
    public String getValue() { return value; }
    public String getStatus() { return status; }
    public String getStatusColor() { return statusColor; }
    public String getStatusBg() { return statusBg; }
}
