
package com.core2web.view.patient;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class HospitalPage {
    private Runnable backCallback;
    private VBox hospitalsListContainer;
    private Label statusLabel;

    private VBox overlayContainer;
    private Label overlaySubtitle;
    private Label overlayPhoneLabel;

    // Pune - Narhe (Center location)
    private final double USER_LAT = 18.4475;
    private final double USER_LNG = 73.8232;

    private final int SEARCH_RADIUS_METERS = 3000;

    private final String PRIMARY_PINK = "#b7135b";
    private final String CARD_BG = "#FFFFFF";
    private final String TEXT_DARK = "#170b23";
    private final String TEXT_MUTED = "#855065";
    private final String LIGHT_BG = "#f8dbe3";

    private final String[] OVERPASS_ENDPOINTS = {
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter",
            "https://overpass.osm.ch/api/interpreter"
    };

    public HospitalPage(Runnable backCallback) {
        this.backCallback = backCallback;
    }

    public VBox getView() {
        // StackPane is used to overlap the popup over the main screen
        StackPane rootStack = new StackPane();

        // ================= MAIN PAGE LAYOUT =================
        VBox mainPage = new VBox(20);
        mainPage.setPadding(new Insets(30, 40, 40, 40));
        mainPage.setStyle("-fx-background-color: " + LIGHT_BG + ";");
        mainPage.setFillWidth(true);

        // Header
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Button backBtn = new Button("←");
        backBtn.setStyle(
                "-fx-background-color: white; -fx-text-fill: #170b23; -fx-font-size: 20px; -fx-font-weight: bold;" +
                "-fx-background-radius: 50; -fx-border-color: #f3c2cd; -fx-border-width: 1.5; -fx-border-radius: 50;" +
                "-fx-min-width: 45; -fx-min-height: 45; -fx-cursor: hand;");
        backBtn.setOnAction(e -> backCallback.run());

        VBox titleBox = new VBox(5);
        Label title = new Label("Nearby Hospitals & Ambulance");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #170b23;");
        Label subTitle = new Label("Top 5 nearest hospitals within 3 km · Emergency details available");
        subTitle.setStyle("-fx-text-fill: #855065; -fx-font-size: 14px;");
        titleBox.getChildren().addAll(title, subTitle);

        headerBox.getChildren().addAll(backBtn, titleBox);
        mainPage.getChildren().add(headerBox);

        // Content
        HBox mainContent = new HBox(25);
        mainContent.setFillHeight(true);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        // LEFT PANEL
        VBox leftPanel = new VBox(15);
        leftPanel.setPrefWidth(480);
        leftPanel.setMinWidth(480);

        HBox statusRow = new HBox(12);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("📍 Locating nearby hospitals...");
        statusLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_PINK + ";");

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: white; -fx-text-fill: " + PRIMARY_PINK + "; -fx-border-color: " + PRIMARY_PINK + ";" +
                "-fx-border-radius: 15; -fx-background-radius: 15; -fx-cursor: hand; -fx-font-size: 12px; -fx-padding: 5 12;");
        refreshBtn.setOnAction(e -> fetchLiveHospitals());

        statusRow.getChildren().addAll(statusLabel, refreshBtn);

        hospitalsListContainer = new VBox(12);
        hospitalsListContainer.setPadding(new Insets(5, 5, 5, 0));
        VBox.setVgrow(hospitalsListContainer, Priority.ALWAYS);

        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(40, 40);
        hospitalsListContainer.setAlignment(Pos.CENTER);
        hospitalsListContainer.getChildren().add(loading);

        leftPanel.getChildren().addAll(statusRow, hospitalsListContainer);

        // RIGHT PANEL
        VBox rightWrapper = new VBox();
        rightWrapper.setAlignment(Pos.CENTER);
        HBox.setHgrow(rightWrapper, Priority.ALWAYS);

        VBox rightCard = new VBox(18);
        rightCard.setAlignment(Pos.CENTER);
        rightCard.setMaxWidth(380);
        rightCard.setMaxHeight(420);
        rightCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 18; -fx-border-color: #f3c2cd;" +
                "-fx-border-width: 1.5; -fx-border-radius: 18; -fx-padding: 35;" +
                "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.1), 15, 0.1, 0, 4);");

        Label mapIcon = new Label("🗺️");
        mapIcon.setStyle("-fx-font-size: 64px;");

        Label mapTitle = new Label("Open in Google Maps");
        mapTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #170b23;");

        Label mapDesc = new Label(
                "Find more hospitals near you.\n" +
                "Distance is calculated from your location.\n" +
                "Directions open real Google Maps navigation.");
        mapDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: #855065; -fx-text-alignment: center;");
        mapDesc.setWrapText(true);
        mapDesc.setAlignment(Pos.CENTER);

        Button openAllMapsBtn = new Button("🔍 Search Hospitals Near Me");
        openAllMapsBtn.setStyle(
                "-fx-background-color: " + PRIMARY_PINK + "; -fx-text-fill: white; -fx-font-size: 14px;" +
                "-fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 12 24; -fx-cursor: hand;");
        openAllMapsBtn.setOnAction(e -> openGoogleMaps("hospitals near Narhe Pune"));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label tip = new Label("Live data · Top 5 shown · No API key needed");
        tip.setStyle("-fx-font-size: 11px; -fx-text-fill: #855065;");

        rightCard.getChildren().addAll(mapIcon, mapTitle, mapDesc, openAllMapsBtn, spacer, tip);
        rightWrapper.getChildren().add(rightCard);

        mainContent.getChildren().addAll(leftPanel, rightWrapper);
        mainPage.getChildren().add(mainContent);

        // ================= OVERLAY POPUP LAYOUT =================
        createCustomOverlay();

        // Add main page and overlay to StackPane
        rootStack.getChildren().addAll(mainPage, overlayContainer);

        // Final Return wrapper
        VBox finalRoot = new VBox();
        VBox.setVgrow(rootStack, Priority.ALWAYS);
        finalRoot.getChildren().add(rootStack);

        fetchLiveHospitals();
        return finalRoot;
    }

    // ================= CUSTOM OVERLAY POPUP (Screenshot Design) =================
    private void createCustomOverlay() {
        overlayContainer = new VBox();
        overlayContainer.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4);"); // Dark semi-transparent background
        overlayContainer.setAlignment(Pos.CENTER);
        overlayContainer.setVisible(false); // Hidden by default
        overlayContainer.setOnMouseClicked(e -> e.consume()); // Prevent clicks passing through

        VBox dialogBox = new VBox(20);
        dialogBox.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 30;" +
                           "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0, 0, 5);");
        dialogBox.setMaxWidth(450);
        dialogBox.setMaxHeight(Region.USE_PREF_SIZE);

        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label icon = new Label("🔔");
        icon.setStyle("-fx-font-size: 20px; -fx-text-fill: " + PRIMARY_PINK + ";");
        
        Label title = new Label(" Ambulance Details");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_PINK + ";");
        
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        
        Label closeX = new Label("✕");
        closeX.setStyle("-fx-font-size: 18px; -fx-text-fill: #555; -fx-cursor: hand; -fx-font-weight: bold;");
        closeX.setOnMouseClicked(e -> overlayContainer.setVisible(false));
        
        header.getChildren().addAll(icon, title, headerSpacer, closeX);

        // Subtitle
        overlaySubtitle = new Label("Emergency details for selected hospital");
        overlaySubtitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #333;");

        // Info Card 1 (Red/Pink bg)
        HBox item1 = new HBox(15);
        item1.setAlignment(Pos.CENTER_LEFT);
        item1.setStyle("-fx-background-color: #fdf2f5; -fx-background-radius: 10; -fx-padding: 15;");
        Label icon1 = new Label("📞");
        overlayPhoneLabel = new Label("Emergency Number: ");
        overlayPhoneLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
        item1.getChildren().addAll(icon1, overlayPhoneLabel);

        // Info Card 2 (Yellow/Orange bg)
        HBox item2 = new HBox(15);
        item2.setAlignment(Pos.CENTER_LEFT);
        item2.setStyle("-fx-background-color: #fff9e6; -fx-background-radius: 10; -fx-padding: 15;");
        Label icon2 = new Label("🚑");
        Label text2 = new Label("Ambulance Status: Available on call");
        text2.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");
        item2.getChildren().addAll(icon2, text2);

        // Close Button (Bottom)
        HBox bottomBox = new HBox();
        bottomBox.setAlignment(Pos.CENTER_RIGHT);
        bottomBox.setPadding(new Insets(10, 0, 0, 0));
        
        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color: " + PRIMARY_PINK + "; -fx-text-fill: white; " +
                          "-fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 20; " +
                          "-fx-padding: 8 30; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> overlayContainer.setVisible(false));
        bottomBox.getChildren().add(closeBtn);

        dialogBox.getChildren().addAll(header, overlaySubtitle, item1, item2, bottomBox);
        overlayContainer.getChildren().add(dialogBox);
    }

    private void showAmbulanceOverlay(Hospital h) {
        overlaySubtitle.setText("Emergency details for " + h.name);
        overlayPhoneLabel.setText("Contact Number: " + h.phone);
        overlayContainer.setVisible(true); // Show overlay
    }

    // ================= LIVE FETCH ==================
    private void fetchLiveHospitals() {
        Platform.runLater(() -> {
            statusLabel.setText("⏳ Fetching live hospitals (3 km)...");
            hospitalsListContainer.getChildren().clear();
            hospitalsListContainer.setAlignment(Pos.CENTER);
            ProgressIndicator loading = new ProgressIndicator();
            loading.setMaxSize(40, 40);
            hospitalsListContainer.getChildren().add(loading);
        });

        Task<List<Hospital>> task = new Task<>() {
            @Override
            protected List<Hospital> call() throws Exception {
                return queryOverpassHospitals(USER_LAT, USER_LNG, SEARCH_RADIUS_METERS);
            }
        };

        task.setOnSucceeded(e -> {
            List<Hospital> liveList = task.getValue();
            if (liveList == null) liveList = new ArrayList<>();

            List<Hospital> merged = mergeWithFallback(liveList);

            List<Hospital> within3Km = merged.stream()
                    .filter(h -> h.distanceKm <= 3.0)
                    .sorted(Comparator.comparingDouble(h -> h.distanceKm))
                    .collect(Collectors.toList());

            hospitalsListContainer.setAlignment(Pos.TOP_LEFT);
            hospitalsListContainer.getChildren().clear();

            int finalCount = Math.min(within3Km.size(), 5);
            statusLabel.setText("📍 Top " + finalCount + " nearest hospitals (within 3km)");

            for (int i = 0; i < finalCount; i++) {
                hospitalsListContainer.getChildren().add(createHospitalCard(within3Km.get(i)));
            }
            if(finalCount == 0) statusLabel.setText("⚠️ No hospitals found within 3 km");
        });

        task.setOnFailed(e -> {
            statusLabel.setText("⚠️ Live API failed · showing backup list (3km)");
            hospitalsListContainer.setAlignment(Pos.TOP_LEFT);
            hospitalsListContainer.getChildren().clear();

            List<Hospital> fallback = getFallbackHospitals().stream()
                    .filter(h -> h.distanceKm <= 3.0)
                    .sorted(Comparator.comparingDouble(h -> h.distanceKm))
                    .collect(Collectors.toList());

            int finalCount = Math.min(fallback.size(), 5);
            for (int i = 0; i < finalCount; i++) {
                hospitalsListContainer.getChildren().add(createHospitalCard(fallback.get(i)));
            }
        });

        new Thread(task, "hospital-fetch").start();
    }

    private List<Hospital> queryOverpassHospitals(double lat, double lng, int radiusMeters) throws Exception {
        String query =
                "[out:json][timeout:60];(" +
                "nwr[\"amenity\"=\"hospital\"](around:" + radiusMeters + "," + lat + "," + lng + ");" +
                "nwr[\"amenity\"=\"clinic\"](around:" + radiusMeters + "," + lat + "," + lng + ");" +
                "nwr[\"healthcare\"=\"hospital\"](around:" + radiusMeters + "," + lat + "," + lng + ");" +
                "nwr[\"healthcare\"=\"clinic\"](around:" + radiusMeters + "," + lat + "," + lng + ");" +
                ");out center tags;";

        Exception lastError = null;
        for (String endpoint : OVERPASS_ENDPOINTS) {
            try {
                String json = postOverpass(endpoint, query);
                List<Hospital> list = parseOverpassJson(json, lat, lng);
                if (!list.isEmpty()) return list;
            } catch (Exception ex) { lastError = ex; }
        }
        if (lastError != null) throw lastError;
        return new ArrayList<>();
    }

    private String postOverpass(String endpoint, String query) throws Exception {
        byte[] body = ("data=" + URLEncoder.encode(query, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(60000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        conn.setRequestProperty("User-Agent", "HerHealth/1.0");
        conn.setRequestProperty("Accept", "application/json");

        try (OutputStream os = conn.getOutputStream()) { os.write(body); os.flush(); }
        if (conn.getResponseCode() != 200) throw new RuntimeException("HTTP " + conn.getResponseCode());

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }

    private List<Hospital> parseOverpassJson(String json, double userLat, double userLng) {
        List<Hospital> result = new ArrayList<>();
        if (json == null || json.isBlank()) return result;

        Pattern elementPat = Pattern.compile("\\{\\s*\"type\"\\s*:\\s*\"(node|way|relation)\"\\s*,(.*?)(?=\\{\\s*\"type\"\\s*:\\s*\"(node|way|relation)\"|\\]\\s*\\}\\s*$)", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
        Matcher elementMatcher = elementPat.matcher(json);

        while (elementMatcher.find()) {
            String el = elementMatcher.group(0);
            String name = extractTag(el, "name");
            if (name == null || name.isBlank()) name = extractTag(el, "name:en");
            if (name == null || name.isBlank()) name = extractTag(el, "operator");
            if (name == null || name.length() < 3) continue;

            Double hLat = null, hLng = null;
            Matcher nodeLL = Pattern.compile("\"lat\"\\s*:\\s*([0-9.\\-]+)\\s*,\\s*\"lon\"\\s*:\\s*([0-9.\\-]+)").matcher(el);
            if (nodeLL.find()) { hLat = parseD(nodeLL.group(1)); hLng = parseD(nodeLL.group(2)); }
            if (hLat == null || hLng == null) {
                Matcher centerLL = Pattern.compile("\"center\"\\s*:\\s*\\{\\s*\"lat\"\\s*:\\s*([0-9.\\-]+)\\s*,\\s*\"lon\"\\s*:\\s*([0-9.\\-]+)\\s*\\}").matcher(el);
                if (centerLL.find()) { hLat = parseD(centerLL.group(1)); hLng = parseD(centerLL.group(2)); }
            }

            if (hLat == null || hLng == null) continue;

            double dist = haversineKm(userLat, userLng, hLat, hLng);
            if (dist > 3.0) continue; 

            String phone = extractTag(el, "phone");
            if (phone == null || phone.isBlank()) phone = extractTag(el, "contact:phone");
            if (phone == null || phone.isBlank()) phone = extractTag(el, "emergency:phone");

            Hospital h = new Hospital();
            h.name = name.replace("\\n", " ").replace("\\\"", "\"").trim();
            h.address = buildAddress(el);
            h.lat = hLat; h.lng = hLng; h.distanceKm = dist; h.etaMinutes = estimateMinutes(dist);
            h.phone = (phone != null && !phone.isBlank()) ? phone : "108";
            result.add(h);
        }
        return deduplicate(result);
    }

    private Double parseD(String s) { try { return Double.parseDouble(s); } catch (Exception e) { return null; } }

    private List<Hospital> deduplicate(List<Hospital> input) {
        Map<String, Hospital> map = new LinkedHashMap<>();
        for (Hospital h : input) {
            String key = h.name.toLowerCase().trim() + "|" + (Math.round(h.lat * 1000.0) / 1000.0);
            if (!map.containsKey(key) || h.distanceKm < map.get(key).distanceKm) map.put(key, h);
        }
        return new ArrayList<>(map.values());
    }

    private String extractTag(String el, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(el);
        if (m.find()) return m.group(1).replace("\\n", " ").replace("\\\"", "\"").trim();
        return null;
    }

    private String buildAddress(String el) {
        String full = extractTag(el, "addr:full");
        if (full != null && !full.isBlank()) return full;
        String street = extractTag(el, "addr:street");
        String suburb = extractTag(el, "addr:suburb");
        String city = extractTag(el, "addr:city");

        StringBuilder a = new StringBuilder();
        if (street != null) a.append(street);
        if (suburb != null) { if (a.length() > 0) a.append(", "); a.append(suburb); }
        if (city != null) { if (a.length() > 0) a.append(", "); a.append(city); }
        
        return a.length() == 0 ? "Near Narhe, Pune" : a.toString();
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1); double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(R * c * 10.0) / 10.0;
    }

    private int estimateMinutes(double distanceKm) { return (int) Math.max(3, Math.round((distanceKm / 22.0) * 60)); }

    private List<Hospital> mergeWithFallback(List<Hospital> live) {
        List<Hospital> merged = new ArrayList<>(live != null ? live : new ArrayList<>());
        for (Hospital fb : getFallbackHospitals()) {
            if (merged.stream().noneMatch(m -> m.name.equalsIgnoreCase(fb.name) || (Math.abs(m.lat - fb.lat) < 0.001 && Math.abs(m.lng - fb.lng) < 0.001))) merged.add(fb);
        }
        return deduplicate(merged);
    }

    private List<Hospital> getFallbackHospitals() {
        List<Hospital> list = new ArrayList<>();
        list.add(h("SKN Medical College & General Hospital", "Narhe, Pune", 18.4555, 73.8255, "020 2410 6100"));
        list.add(h("Pulse Hospital", "Vadgaon Budruk, Pune", 18.4600, 73.8350, "020 2435 8899"));
        list.add(h("Sanjeevani Clinic", "Sinhgad Road, Pune", 18.4620, 73.8310, "108"));
        list.add(h("Navale Hospital", "Narhe, Pune", 18.4560, 73.8240, "020 2410 6000"));
        list.add(h("Bhakare Super Speciality Hospital", "Dhankawadi, Pune", 18.4580, 73.8500, "020 2437 2020"));

        for (Hospital x : list) {
            x.distanceKm = haversineKm(USER_LAT, USER_LNG, x.lat, x.lng);
            x.etaMinutes = estimateMinutes(x.distanceKm);
        }
        return list;
    }

    private Hospital h(String name, String address, double lat, double lng, String phone) {
        Hospital x = new Hospital(); x.name = name; x.address = address; x.lat = lat; x.lng = lng; x.phone = phone; return x;
    }

    private VBox createHospitalCard(Hospital h) {
        VBox card = new VBox(8);
        card.setStyle(
                "-fx-background-color: " + CARD_BG + "; -fx-background-radius: 12; -fx-border-color: #f3c2cd;" +
                "-fx-border-width: 1.5; -fx-border-radius: 12; -fx-padding: 12;" +
                "-fx-effect: dropshadow(gaussian, rgba(183,19,91,0.05), 8, 0, 0, 2);");

        Label nameLabel = new Label("🏥 " + h.name);
        nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        Label addressLabel = new Label(h.address);
        addressLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_MUTED + ";");

        Label distTimeLabel = new Label("📏 " + h.distanceKm + " km  |  ⏱ " + h.etaMinutes + " min");
        distTimeLabel.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #00796b;" +
                "-fx-background-color: #e0f2f1; -fx-padding: 4 8; -fx-background-radius: 8;");

        HBox btnBox = new HBox(8);
        btnBox.setPadding(new Insets(4, 0, 0, 0));

        Button viewBtn = new Button("Map");
        viewBtn.setStyle("-fx-background-color: transparent; -fx-border-color: " + PRIMARY_PINK + ";" +
                "-fx-text-fill: " + PRIMARY_PINK + "; -fx-border-radius: 12; -fx-background-radius: 12;" +
                "-fx-cursor: hand; -fx-font-size: 11px; -fx-padding: 5 12;");
        viewBtn.setOnAction(e -> openGoogleMaps(h.name + " Pune"));

        Button dirBtn = new Button("Directions ➔");
        dirBtn.setStyle("-fx-background-color: " + PRIMARY_PINK + "; -fx-text-fill: white; -fx-background-radius: 12;" +
                "-fx-cursor: hand; -fx-font-size: 11px; -fx-padding: 5 12; -fx-font-weight: bold;");
        dirBtn.setOnAction(e -> openGoogleMapsDirectionsLatLng(h.lat, h.lng));

        Button callBtn = new Button("📞 Call Ambulance");
        callBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-background-radius: 12;" +
                "-fx-cursor: hand; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 5 12;");
        
        // This will trigger the custom overlay popup instead of standard alert
        callBtn.setOnAction(e -> showAmbulanceOverlay(h));

        btnBox.getChildren().addAll(viewBtn, dirBtn, callBtn);
        card.getChildren().addAll(nameLabel, addressLabel, distTimeLabel, btnBox);
        return card;
    }

    private void openGoogleMaps(String query) {
        try { openInBrowser("https://www.google.com/maps/search/?api=1&query=" + URLEncoder.encode(query, StandardCharsets.UTF_8)); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void openGoogleMapsDirectionsLatLng(double lat, double lng) {
        openInBrowser("https://www.google.com/maps/dir/?api=1&destination=" + lat + "," + lng + "&travelmode=driving");
    }

    private void openInBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) Desktop.getDesktop().browse(new URI(url));
            else Runtime.getRuntime().exec(new String[]{"cmd", "/c", "start", url});
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static class Hospital {
        String name; String address; double lat; double lng; double distanceKm; int etaMinutes; String phone;
    }
}
