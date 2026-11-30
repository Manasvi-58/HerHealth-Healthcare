package com.core2web.view.hospital;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.application.Platform;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.core2web.dao.hospitaldao.HospitalProfileDao;
import com.core2web.dao.hospitaldao.HospitalProfileDao.HospitalProfileData;
import com.core2web.model.user.UserSession;
import com.core2web.controller.ImageUploadController;
import com.core2web.view.ScreenSize;
import com.core2web.view.hospital.DashboardView;
import com.core2web.view.hospital.TopBarOverlays; 

public class HospitalProfileView {

    private Runnable backToDashboardCallback;
    private BorderPane mainRoot;
    private VBox sidebarContainer;

    private HospitalProfileDao profileDao = new HospitalProfileDao();
    private String currentHospitalEmail;
    private Label topBarHospitalNameLabel; 
    
    // Image Upload Controller
    private ImageUploadController imageUploader = new ImageUploadController();

    private String profileImageUrl = "";
    private Map<String, String> facilityPhotosMap = new HashMap<>();

    private String hospitalName = "Loading...";
    private String address = "Loading...";
    private String regNumber = "Loading...";
    private String licenseNumber = "Loading...";
    private String contactNumber = "Loading...";
    private String emergencyNumber = "Loading...";
    private String email = "Loading...";
    private String workingHours = "Loading...";
    private String description = "Loading...";

    private List<String> departments = new ArrayList<>(Arrays.asList(
            "Gynecology", "Endocrinology", "Hematology", "General Medicine", "Nutrition & Diet", "Emergency"));

    private List<String> specializations = new ArrayList<>(Arrays.asList(
            "PCOS", "PCOD", "Thyroid Disorders", "Anemia", "Maternity"));

    private List<String> photoLabels = new ArrayList<>(Arrays.asList(
            "Reception", "Women's Ward", "ICU", "Laboratory", "OT", "Ambulance Bay"));

    private VBox mainContentBox;

    public Scene getHospitalProfileScene(Runnable callBackAction) {
        this.backToDashboardCallback = callBackAction;
        currentHospitalEmail = UserSession.getLoggedInEmail();

        startFetchingData();

        mainRoot = new BorderPane();
        mainRoot.setStyle("-fx-background-color: #f8dbe3;");

        sidebarContainer = HospitalSidebar.build(
            HospitalSidebar.ActivePage.HOSPITAL_PROFILE,
            backToDashboardCallback,
            this::showLogoutConfirmOverlay
        );
        mainRoot.setLeft(sidebarContainer);

        VBox rightContainer = new VBox();
        rightContainer.setStyle("-fx-background-color: #f8dbe3;");

        HBox topBar = createTopBar();
        ScrollPane scrollContent = createMainContent();
        VBox.setVgrow(scrollContent, Priority.ALWAYS);

        rightContainer.getChildren().addAll(topBar, scrollContent);
        mainRoot.setCenter(rightContainer);

        return new Scene(mainRoot, ScreenSize.getWidth(), ScreenSize.getHeight());
    }

    private void startFetchingData() {
        if (currentHospitalEmail == null || currentHospitalEmail.isEmpty()) {
            return;
        }

        profileDao.listenHospitalProfile(currentHospitalEmail, data -> {
            hospitalName = data.hospitalName;
            address = data.address;
            regNumber = data.regNumber;
            licenseNumber = data.licenseNumber;
            contactNumber = data.contactNumber;
            emergencyNumber = data.emergencyNumber;
            email = data.email;
            workingHours = data.workingHours;
            description = data.description;
            profileImageUrl = data.profileImageUrl;
            facilityPhotosMap = data.facilityPhotos;

            Platform.runLater(() -> {
                if (topBarHospitalNameLabel != null) {
                    topBarHospitalNameLabel.setText(hospitalName);
                }
                if (mainContentBox != null) {
                    renderMainContent();
                }
            });
        });
    }

    private HBox createTopBar() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 32, 18, 32));
        header.setStyle("-fx-background-color: #ffffff;-fx-border-color: transparent transparent #EDE0E3 transparent;-fx-border-width: 0 0 1 0;");

        Button menuBtn = new Button("☰");
        menuBtn.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        menuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b7135b; -fx-cursor: hand; -fx-padding: 0 8 0 0;");
        menuBtn.setOnAction(e -> {
            if (mainRoot.getLeft() != null) mainRoot.setLeft(null);
            else mainRoot.setLeft(sidebarContainer);
        });

        VBox welcomeBox = new VBox(2);
        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setStyle("-fx-text-fill: #855065; -fx-font-size: 13px;");
        
        topBarHospitalNameLabel = new Label(hospitalName);
        topBarHospitalNameLabel.setStyle("-fx-text-fill: #170b23; -fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: 'Georgia', serif;");
        welcomeBox.getChildren().addAll(welcomeLabel, topBarHospitalNameLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        StackPane bellContainer = new StackPane();
        bellContainer.setStyle("-fx-cursor: hand;");
        Label bellIcon = new Label("🔔");
        bellIcon.setStyle("-fx-font-size: 18px;");
        bellContainer.getChildren().add(bellIcon);
        bellContainer.setOnMouseClicked(e -> {
            new TopBarOverlays(mainRoot).showNotificationsOverlay();
        });

        StackPane profileCircle = new StackPane();
        profileCircle.setStyle("-fx-cursor: hand;");
        Circle profileBg = new Circle(20);
        profileBg.setFill(Color.web("#4A1C24"));
        Label initials = new Label("AH");
        initials.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        profileCircle.getChildren().addAll(profileBg, initials);
        profileCircle.setOnMouseClicked(e -> {
            HospitalProfileView profilePage = new HospitalProfileView();
            DashboardView.mainStage.setScene(profilePage.getHospitalProfileScene(backToDashboardCallback));
        });

        header.getChildren().addAll(menuBtn, welcomeBox, spacer, bellContainer, profileCircle);
        return header;
    }

    private ScrollPane createMainContent() {
        mainContentBox = new VBox(20);
        mainContentBox.setPadding(new Insets(25, 30, 35, 30));
        mainContentBox.setStyle("-fx-background-color: transparent;");

        renderMainContent();

        ScrollPane scrollPane = new ScrollPane(mainContentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent;-fx-background-color: transparent;-fx-border-color: transparent;");
        scrollPane.getStylesheets().add("data:text/css," + ".scroll-bar { -fx-opacity: 0; -fx-pref-width: 0; -fx-pref-height: 0; }");

        return scrollPane;
    }

    private void renderMainContent() {
        mainContentBox.getChildren().clear();
        mainContentBox.getChildren().addAll(
                createHeaderSection(),
                createHospitalInfoCard(),
                createDepartmentsCard(),
                createSpecializationsCard(),
                createHospitalPhotosCard());
    }

    private VBox createHeaderSection() {
        VBox header = new VBox(4);
        Label title = new Label("Hospital Profile");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setStyle("-fx-text-fill: #170b23;");
        Label subtitle = new Label("Manage your hospital's information and services");
        subtitle.setFont(Font.font("Arial", 14.5));
        subtitle.setStyle("-fx-text-fill: #835e6f;");
        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createHospitalInfoCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25));
        card.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 18;-fx-border-color: #f3c2cd;-fx-border-radius: 18;-fx-border-width: 1;-fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);");

        HBox topRow = new HBox(18);
        topRow.setAlignment(Pos.CENTER_LEFT);

        // Main Profile Photo Container
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefSize(80, 80);
        imageContainer.setMinSize(80, 80);
        imageContainer.setMaxSize(80, 80);
        imageContainer.setStyle("-fx-cursor: hand;");

        if (profileImageUrl != null && !profileImageUrl.trim().isEmpty()) {
            ImageView imgView = new ImageView(new Image(profileImageUrl, true));
            imgView.setFitWidth(80);
            imgView.setFitHeight(80);
            imgView.setPreserveRatio(false);

            Circle clip = new Circle(40, 40, 40);
            imgView.setClip(clip);
            imageContainer.getChildren().add(imgView);
        } else {
            Label hospitalIcon = new Label("🏥");
            hospitalIcon.setAlignment(Pos.CENTER);
            hospitalIcon.setPrefSize(80, 80);
            hospitalIcon.setFont(Font.font("Arial", 36));
            hospitalIcon.setStyle("-fx-background-color: #fce4ec; -fx-background-radius: 50%;");
            imageContainer.getChildren().add(hospitalIcon);
        }

        imageContainer.setOnMouseClicked(e -> handleImageUpload("PROFILE", ""));

        VBox nameBox = new VBox(5);
        Label nameLabel = new Label(hospitalName);
        nameLabel.setFont(Font.font("Georgia", FontWeight.BOLD, 24));
        nameLabel.setStyle("-fx-text-fill: #170b23;");

        Label addressLabel = new Label("📍 " + address);
        addressLabel.setFont(Font.font("Arial", 13.5));
        addressLabel.setStyle("-fx-text-fill: #855065;");

        HBox badgeRow = new HBox(8);
        Label activeBadge = new Label("✓ Active");
        activeBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11.5));
        activeBadge.setPadding(new Insets(4, 12, 4, 12));
        activeBadge.setStyle("-fx-background-color: #d0f0eb; -fx-text-fill: #00796b; -fx-background-radius: 15;");

        Label accreditedBadge = new Label("★ NABH Accredited");
        accreditedBadge.setFont(Font.font("Arial", FontWeight.BOLD, 11.5));
        accreditedBadge.setPadding(new Insets(4, 12, 4, 12));
        accreditedBadge.setStyle("-fx-background-color: #fce4ec; -fx-text-fill: #b7135b; -fx-background-radius: 15;");
        badgeRow.getChildren().addAll(activeBadge, accreditedBadge);

        nameBox.getChildren().addAll(nameLabel, addressLabel, badgeRow);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editBtn = new Button("✎  Edit Profile");
        editBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13.5));
        editBtn.setStyle("-fx-background-color: #b7135b;-fx-text-fill: #ffffff;-fx-padding: 10 22 10 22;-fx-background-radius: 25;-fx-cursor: hand;");
        editBtn.setOnAction(e -> openEditProfileDialog());

        topRow.getChildren().addAll(imageContainer, nameBox, spacer, editBtn);

        Separator sep = new Separator();

        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(30);
        infoGrid.setVgap(15);
        infoGrid.setPadding(new Insets(10, 0, 0, 0));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        infoGrid.getColumnConstraints().addAll(col1, col2);

        infoGrid.add(createInfoItem("REGISTRATION NUMBER", regNumber), 0, 0);
        infoGrid.add(createInfoItem("LICENSE NUMBER", licenseNumber), 1, 0);
        infoGrid.add(createInfoItem("CONTACT NUMBER", contactNumber), 0, 1);
        infoGrid.add(createInfoItem("EMERGENCY CONTACT", emergencyNumber), 1, 1);
        infoGrid.add(createInfoItem("EMAIL", email), 0, 2);
        infoGrid.add(createInfoItem("WORKING HOURS", workingHours), 1, 2);

        VBox descBox = new VBox(5);
        Label descTitle = new Label("ABOUT");
        descTitle.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        descTitle.setStyle("-fx-text-fill: #855065;");

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Arial", 13.5));
        descLabel.setStyle("-fx-text-fill: #170b23;");
        descLabel.setWrapText(true);

        descBox.getChildren().addAll(descTitle, descLabel);

        card.getChildren().addAll(topRow, sep, infoGrid, descBox);
        return card;
    }

    private VBox createInfoItem(String label, String value) {
        VBox box = new VBox(3);
        Label lbl = new Label(label);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        lbl.setStyle("-fx-text-fill: #855065;");

        Label val = new Label(value);
        val.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        val.setStyle("-fx-text-fill: #170b23;");
        val.setWrapText(true);

        box.getChildren().addAll(lbl, val);
        return box;
    }

    private VBox createDepartmentsCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
        card.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 18;-fx-border-color: #f3c2cd;-fx-border-radius: 18;-fx-border-width: 1;-fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);");

        Label title = new Label("Departments");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");

        FlowPane pillsPane = new FlowPane(10, 10);
        for (String dept : departments) {
            Label pill = new Label(dept);
            pill.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
            pill.setPadding(new Insets(8, 18, 8, 18));
            pill.setStyle("-fx-background-color: #fce4ec;-fx-text-fill: #b7135b;-fx-background-radius: 20;-fx-border-color: #f3c2cd;-fx-border-radius: 20;-fx-border-width: 1;");
            pillsPane.getChildren().add(pill);
        }
        card.getChildren().addAll(title, pillsPane);
        return card;
    }

    private VBox createSpecializationsCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(22));
        card.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 18;-fx-border-color: #f3c2cd;-fx-border-radius: 18;-fx-border-width: 1;-fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);");

        Label title = new Label("Specializations");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");

        FlowPane pillsPane = new FlowPane(10, 10);
        for (String spec : specializations) {
            Label pill = new Label(spec);
            pill.setFont(Font.font("Arial", FontWeight.NORMAL, 13.5));
            pill.setPadding(new Insets(8, 18, 8, 18));
            pill.setStyle("-fx-background-color: #fdf1f5;-fx-text-fill: #d669a0;-fx-background-radius: 20;-fx-border-color: #f8d7e3;-fx-border-radius: 20;-fx-border-width: 1;");
            pillsPane.getChildren().add(pill);
        }
        card.getChildren().addAll(title, pillsPane);
        return card;
    }

    private VBox createHospitalPhotosCard() {
        VBox card = new VBox(12);
        card.setPadding(new Insets(22));
        card.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 18;-fx-border-color: #f3c2cd;-fx-border-radius: 18;-fx-border-width: 1;-fx-effect: dropshadow(three-pass-box, rgba(183,19,91,0.05), 10, 0, 0, 3);");

        Label title = new Label("Hospital Photos");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #170b23;");
        
        Label subtitle = new Label("Click on any box to upload a photo");
        subtitle.setFont(Font.font("Arial", 12));
        subtitle.setStyle("-fx-text-fill: #855065;");

        GridPane photoGrid = new GridPane();
        photoGrid.setHgap(20);
        photoGrid.setVgap(20);

        // ✅ 2-Column Layout for LARGE photos (50% each)
        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(50);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(50);
        photoGrid.getColumnConstraints().addAll(c1, c2);

        for (int i = 0; i < photoLabels.size(); i++) {
            StackPane photoCard = createPhotoPlaceholder(photoLabels.get(i));
            photoGrid.add(photoCard, i % 2, i / 2);
        }

        card.getChildren().addAll(title, subtitle, photoGrid);
        return card;
    }

    // ✅ LARGE PHOTO CARD WITH HIGH RESOLUTION FILL & ROUNDED CORNERS
    private StackPane createPhotoPlaceholder(String labelText) {
        StackPane photoBox = new StackPane();
        photoBox.setPrefHeight(260); // 👈 Increased height from 180 to 260 for LARGE photos
        photoBox.setMinHeight(260);
        photoBox.setMaxWidth(Double.MAX_VALUE);
        photoBox.setStyle("-fx-background-color: #fce4ec; -fx-background-radius: 20; -fx-cursor: hand;");

        String imgUrl = facilityPhotosMap.get(labelText);

        if (imgUrl != null && !imgUrl.trim().isEmpty()) {
            Image image = new Image(imgUrl, true);
            ImageView imgView = new ImageView(image);

            // Bind image width & height dynamically to the container (Full Fill)
            imgView.fitWidthProperty().bind(photoBox.widthProperty());
            imgView.fitHeightProperty().bind(photoBox.heightProperty());
            imgView.setPreserveRatio(false); 
            imgView.setSmooth(true);

            // Smooth Rounded clip matching container
            Rectangle clip = new Rectangle();
            clip.widthProperty().bind(photoBox.widthProperty());
            clip.heightProperty().bind(photoBox.heightProperty());
            clip.setArcWidth(40);
            clip.setArcHeight(40);
            imgView.setClip(clip);

            photoBox.getChildren().add(imgView);
        }

        // Label Badge at bottom-left
        Label lbl = new Label(labelText);
        lbl.setFont(Font.font("Georgia", FontWeight.BOLD, 14));
        lbl.setStyle("-fx-text-fill: #170b23; -fx-background-color: rgba(255, 255, 255, 0.9); -fx-padding: 6 16 6 16; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 5, 0, 0, 2);");
        StackPane.setAlignment(lbl, Pos.BOTTOM_LEFT);
        StackPane.setMargin(lbl, new Insets(15));

        photoBox.getChildren().add(lbl);

        // Upload Trigger on Click
        photoBox.setOnMouseClicked(e -> handleImageUpload("GALLERY", labelText));

        return photoBox;
    }

    private void handleImageUpload(String type, String photoLabel) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(mainRoot.getScene().getWindow());

        if (selectedFile != null) {
            System.out.println("Uploading image: " + selectedFile.getAbsolutePath());

            new Thread(() -> {
                String uploadedUrl = imageUploader.imageUpload(selectedFile);
                
                if (uploadedUrl != null) {
                    System.out.println("Upload Success URL: " + uploadedUrl);

                    if (type.equals("PROFILE")) {
                        profileDao.updateProfileImage(currentHospitalEmail, uploadedUrl, () -> {
                            Platform.runLater(() -> {
                                showSuccessOverlay(); 
                            });
                        });
                    } else if (type.equals("GALLERY")) {
                        profileDao.updateFacilityPhoto(currentHospitalEmail, photoLabel, uploadedUrl, () -> {
                            Platform.runLater(() -> {
                                showSuccessOverlay(); 
                            });
                        });
                    }
                } else {
                    Platform.runLater(() -> {
                        new Alert(Alert.AlertType.ERROR, "Upload failed! Check Cloudinary configuration.").show();
                    });
                }
            }).start();
        }
    }

    private void openEditProfileDialog() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(500);
        formBox.setMaxHeight(650);
        formBox.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 20;-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Edit Hospital Profile");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent;-fx-text-fill: #855065;-fx-cursor: hand;-fx-padding: 0 8 0 8;");
        closeBtn.setOnAction(e -> removeOverlay(overlay));

        headerRow.getChildren().addAll(title, spacer, closeBtn);

        TextField nameInput = createStyledField(hospitalName);
        TextField addressInput = createStyledField(address);
        TextField regInput = createStyledField(regNumber);
        TextField licInput = createStyledField(licenseNumber);
        TextField contactInput = createStyledField(contactNumber);
        TextField emergencyInput = createStyledField(emergencyNumber);
        TextField emailInput = createStyledField(email);
        TextField hoursInput = createStyledField(workingHours);

        TextArea descInput = new TextArea(description);
        descInput.setPrefRowCount(2);
        descInput.setWrapText(true);
        descInput.setStyle("-fx-background-color: #fafafa;-fx-background-radius: 10;-fx-border-color: #f3c2cd;-fx-border-radius: 10;-fx-border-width: 1;-fx-font-size: 13.5px;");

        HBox buttonsRow = new HBox(12);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);
        buttonsRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff;-fx-text-fill: #613045;-fx-border-color: #f3c2cd;-fx-border-radius: 20;-fx-background-radius: 20;-fx-padding: 10 25 10 25;-fx-cursor: hand;");
        cancelBtn.setOnAction(e -> removeOverlay(overlay));

        Button saveBtn = new Button("Save Profile");
        saveBtn.setStyle("-fx-background-color: #b7135b;-fx-text-fill: white;-fx-background-radius: 20;-fx-padding: 10 25 10 25;-fx-cursor: hand;");
        
        saveBtn.setOnAction(e -> {
            HospitalProfileData updatedData = new HospitalProfileData();
            updatedData.hospitalName = nameInput.getText().trim();
            updatedData.address = addressInput.getText().trim();
            updatedData.regNumber = regInput.getText().trim();
            updatedData.licenseNumber = licInput.getText().trim();
            updatedData.contactNumber = contactInput.getText().trim();
            updatedData.emergencyNumber = emergencyInput.getText().trim();
            updatedData.email = emailInput.getText().trim();
            updatedData.workingHours = hoursInput.getText().trim();
            updatedData.description = descInput.getText().trim();
            
            updatedData.profileImageUrl = profileImageUrl; 
            updatedData.facilityPhotos = facilityPhotosMap;

            profileDao.updateProfile(currentHospitalEmail, updatedData, () -> {
                Platform.runLater(() -> {
                    removeOverlay(overlay);
                    showSuccessOverlay(); 
                });
            });
        });

        buttonsRow.getChildren().addAll(cancelBtn, saveBtn);

        formBox.getChildren().addAll(headerRow,
                createFieldLabel("Hospital Name:"), nameInput,
                createFieldLabel("Address:"), addressInput,
                createFieldLabel("Registration Number:"), regInput,
                createFieldLabel("License Number:"), licInput,
                createFieldLabel("Contact Number:"), contactInput,
                createFieldLabel("Emergency Number:"), emergencyInput,
                createFieldLabel("Email:"), emailInput,
                createFieldLabel("Working Hours:"), hoursInput,
                createFieldLabel("About:"), descInput,
                buttonsRow);

        ScrollPane scrollPane = new ScrollPane(formBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxWidth(520);
        scrollPane.setMaxHeight(650);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent;-fx-background-color: transparent;-fx-border-color: transparent;");

        StackPane.setAlignment(scrollPane, Pos.CENTER);
        overlay.getChildren().add(scrollPane);

        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private void removeOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }

    private Label createFieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Arial", FontWeight.BOLD, 12.5));
        lbl.setStyle("-fx-text-fill: #613045;");
        return lbl;
    }

    private TextField createStyledField(String value) {
        TextField field = new TextField(value);
        field.setStyle("-fx-background-color: #fafafa;-fx-background-radius: 10;-fx-border-color: #f3c2cd;-fx-border-radius: 10;-fx-border-width: 1;-fx-padding: 10 15 10 15;-fx-font-size: 13.5px;");
        return field;
    }

    private void showSuccessOverlay() {
        StackPane successOverlay = new StackPane();
        successOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox msgBox = new VBox(15);
        msgBox.setPadding(new Insets(30));
        msgBox.setMaxWidth(350);
        msgBox.setMaxHeight(200);
        msgBox.setAlignment(Pos.CENTER);
        msgBox.setStyle("""
                    -fx-background-color: #ffffff;
                    -fx-background-radius: 20;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);
                """);

        Label iconLbl = new Label("✓");
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLbl.setStyle("-fx-background-color: #d0f0eb; -fx-text-fill: #00796b; -fx-background-radius: 50%;");

        Label heading = new Label("Updated Successfully!");
        heading.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        heading.setStyle("-fx-text-fill: #170b23;");

        Label desc = new Label("Hospital details/photos have been updated successfully.");
        desc.setFont(Font.font("Arial", 13));
        desc.setStyle("-fx-text-fill: #613045;");
        desc.setWrapText(true);
        desc.setAlignment(Pos.CENTER);

        Button okBtn = new Button("OK");
        okBtn.setStyle("""
                    -fx-background-color: #b7135b;
                    -fx-text-fill: white;
                    -fx-background-radius: 20;
                    -fx-padding: 8 30 8 30;
                    -fx-cursor: hand;
                """);
        okBtn.setOnAction(e -> removeOverlay(successOverlay));

        msgBox.getChildren().addAll(iconLbl, heading, desc, okBtn);
        StackPane.setAlignment(msgBox, Pos.CENTER);
        successOverlay.getChildren().add(msgBox);

        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(successOverlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, successOverlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private void showLogoutConfirmOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(30));
        formBox.setMaxWidth(420);
        formBox.setMaxHeight(320);
        formBox.setStyle("-fx-background-color: #ffffff;-fx-background-radius: 20;-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Logout");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #b7135b;");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button closeBtn = new Button("✕");
        closeBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #855065; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> removeLogoutOverlay(overlay));

        headerRow.getChildren().addAll(title, headerSpacer, closeBtn);

        HBox iconRow = new HBox(12);
        iconRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLbl = new Label("↪");
        iconLbl.setAlignment(Pos.CENTER);
        iconLbl.setPrefSize(50, 50);
        iconLbl.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        iconLbl.setStyle("-fx-background-color: #fdecee; -fx-text-fill: #d32f2f; -fx-background-radius: 50%;");

        Label headingLbl = new Label("Are you sure you want to log out?");
        headingLbl.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        headingLbl.setStyle("-fx-text-fill: #170b23;");
        headingLbl.setWrapText(true);

        iconRow.getChildren().addAll(iconLbl, headingLbl);

        VBox contentCard = new VBox();
        contentCard.setPadding(new Insets(18));
        contentCard.setStyle("-fx-background-color: #fdf5f7;-fx-background-radius: 15;-fx-border-color: #f3c2cd;-fx-border-radius: 15;-fx-border-width: 1;");

        Label contentLbl = new Label("You will be redirected to the login page. Any unsaved changes will be lost.");
        contentLbl.setFont(Font.font("Arial", 13.5));
        contentLbl.setStyle("-fx-text-fill: #170b23;");
        contentLbl.setWrapText(true);

        contentCard.getChildren().add(contentLbl);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_RIGHT);
        btnRow.setPadding(new Insets(10, 0, 0, 0));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #ffffff;-fx-text-fill: #613045;-fx-border-color: #f3c2cd;-fx-border-radius: 20;-fx-background-radius: 20;-fx-padding: 10 25 10 25;-fx-cursor: hand;-fx-font-weight: bold;-fx-font-size: 13px;");
        cancelBtn.setOnAction(e -> removeLogoutOverlay(overlay));

        Button confirmBtn = new Button("↪  Logout");
        confirmBtn.setStyle("-fx-background-color: #d32f2f;-fx-text-fill: white;-fx-background-radius: 20;-fx-padding: 10 25 10 25;-fx-cursor: hand;-fx-font-weight: bold;-fx-font-size: 13px;");
        confirmBtn.setOnAction(e -> {
            removeLogoutOverlay(overlay);
            UserSession.clearSession();
            com.core2web.view.SplachScreen.openLoginPage(); 
        });

        btnRow.getChildren().addAll(cancelBtn, confirmBtn);

        formBox.getChildren().addAll(headerRow, iconRow, contentCard, btnRow);

        StackPane.setAlignment(formBox, Pos.CENTER);
        overlay.getChildren().add(formBox);
        
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().add(overlay);
        } else {
            StackPane wrappedCenter = new StackPane(currentCenter, overlay);
            mainRoot.setCenter(wrappedCenter);
        }
    }

    private void removeLogoutOverlay(StackPane overlay) {
        Node currentCenter = mainRoot.getCenter();
        if (currentCenter instanceof StackPane) {
            ((StackPane) currentCenter).getChildren().remove(overlay);
        }
    }
}
