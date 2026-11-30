
package com.core2web.view.patient;

import com.core2web.model.user.UserSession;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.firebase.cloud.FirestoreClient;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List; // ✅ Corrected Import
import java.util.Map;
import java.util.function.Consumer;

public class DietProfileTab {

    private DietSharedState state;
    private Consumer<String> switchTab;
    private Runnable onProfileSaved;   

    // ✅ Class level TextFields to update them later when Firebase data arrives
    private TextField nameField;
    private TextField ageField;
    private TextField heightField;
    private TextField weightField;

    // ✅ UPDATED CONSTRUCTOR
    public DietProfileTab(DietSharedState state, Consumer<String> switchTab, Runnable onProfileSaved) {
        this.state = state;
        this.switchTab = switchTab;
        this.onProfileSaved = onProfileSaved;
        
        fetchUserDataFromFirebase();
    }

    public VBox getContent() {
        VBox content = new VBox(20);
        content.setFillWidth(true);

        content.getChildren().addAll(
            createPersonalInfoCard(),
            createHealthConditionsCard(),
            createPreferencesRow(),
            createGoalCard()
        );

        return content;
    }

    private void fetchUserDataFromFirebase() {
        new Thread(() -> {
            try {
                // 1. Logged-in User Session pasun Email ghya
                String email = UserSession.getInstance() != null ? UserSession.getInstance().getEmail() : null;

                System.out.println("🔍 Fetching data for logged-in email: " + email);

                if (email == null || email.isEmpty()) {
                    System.out.println("❌ ERROR: User email session madhe nahiye!");
                    return;
                }

                Firestore db = FirestoreClient.getFirestore();

                ApiFuture<QuerySnapshot> future = db.collection("patient History")
                        .whereEqualTo("email", email)
                        .get();

                List<QueryDocumentSnapshot> documents = future.get().getDocuments();

                if (!documents.isEmpty()) {
                    DocumentSnapshot patientDoc = documents.get(0);

                    String fetchedName = patientDoc.getString("patientName");
                    String realPatientId = patientDoc.getString("patientId");

                    System.out.println("✅ Correct Patient Found! ID: " + realPatientId + " | Name: " + fetchedName);

                    Platform.runLater(() -> {
                        if (fetchedName != null && !fetchedName.isEmpty()) {
                            if (UserSession.getInstance() != null) {
                                UserSession.getInstance().setUserName(fetchedName);
                            }
                            state.setUserName(fetchedName);
                            if (nameField != null) {
                                nameField.setText(fetchedName);
                            }
                        }
                    });
                } else {
                    System.out.println("⚠️ No record found in patient History for email: " + email);
                    // Fallback to Session Name
                    String sessionName = UserSession.getInstance() != null ? UserSession.getInstance().getUserName() : "";
                    Platform.runLater(() -> {
                        if (nameField != null && sessionName != null && !sessionName.isEmpty()) {
                            nameField.setText(sessionName);
                        }
                    });
                }

                DocumentReference bodyRef = db.collection("body_parameters").document(email);
                DocumentSnapshot bodyDoc = bodyRef.get().get();

                if (bodyDoc.exists() && bodyDoc.contains("BMI")) {
                    Map<String, Object> bmiMap = (Map<String, Object>) bodyDoc.get("BMI");
                    
                    if (bmiMap != null) {
                        String fetchedAge = bmiMap.get("age") != null ? String.valueOf(bmiMap.get("age")) : "";
                        String fetchedHeight = bmiMap.get("height") != null ? String.valueOf(bmiMap.get("height")) : "";
                        String fetchedWeight = bmiMap.get("weight") != null ? String.valueOf(bmiMap.get("weight")) : "";

                        // Update UI on JavaFX Application Thread
                        Platform.runLater(() -> {
                            if (!fetchedAge.isEmpty()) {
                                state.setUserAge(fetchedAge);
                                if (ageField != null) ageField.setText(fetchedAge);
                            }
                            if (!fetchedHeight.isEmpty()) {
                                state.setUserHeight(fetchedHeight);
                                if (heightField != null) heightField.setText(fetchedHeight);
                            }
                            if (!fetchedWeight.isEmpty()) {
                                state.setUserWeight(fetchedWeight);
                                if (weightField != null) weightField.setText(fetchedWeight);
                            }
                        });
                        System.out.println("✅ Body parameters fetched successfully!");
                    }
                } else {
                    System.out.println("⚠️ No body_parameters found for email: " + email);
                }

            } catch (Exception e) {
                System.err.println("❌ Error fetching diet profile data from Firebase: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
    
    // ============ PERSONAL INFORMATION ============
    private VBox createPersonalInfoCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = createSectionTitle("Personal information");
        Label sub = createSectionSub("Used to calculate your calorie and nutrient targets.");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10, 0, 0, 0));

        // ✅ Initialize TextFields and attach listeners to update State
        nameField = createStyledTextField(state.getUserName());
        nameField.textProperty().addListener((obs, o, n) -> state.setUserName(n));
        
        ageField = createStyledTextField(state.getUserAge());
        ageField.textProperty().addListener((obs, o, n) -> state.setUserAge(n));
        
        heightField = createStyledTextField(state.getUserHeight());
        heightField.textProperty().addListener((obs, o, n) -> state.setUserHeight(n));
        
        weightField = createStyledTextField(state.getUserWeight());
        weightField.textProperty().addListener((obs, o, n) -> state.setUserWeight(n));

        // Add to grid
        grid.add(createInputBox("Name", nameField), 0, 0);
        grid.add(createInputBox("Age", ageField), 1, 0);
        grid.add(createInputBox("Height (cm)", heightField), 2, 0);
        grid.add(createInputBox("Weight (kg)", weightField), 0, 1);

        VBox activityBox = new VBox(6);
        Label actLabel = new Label("Activity level");
        actLabel.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        HBox actButtons = new HBox(8);
        actButtons.setAlignment(Pos.CENTER_LEFT);
        String[] levels = {"Sedentary", "Light", "Moderate", "Active"};
        for (String level : levels) {
            actButtons.getChildren().add(
                createSelectableChip(level, level.equals(state.getActivityLevel()), v -> {
                    state.setActivityLevel(v);
                    switchTab.accept("Diet Profile");
                })
            );
        }
        activityBox.getChildren().addAll(actLabel, actButtons);
        grid.add(activityBox, 1, 1, 2, 1);

        card.getChildren().addAll(title, sub, grid);
        return card;
    }

    // ============ HEALTH CONDITIONS ============
    private VBox createHealthConditionsCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = createSectionTitle("Health conditions");
        Label sub = createSectionSub("Your plan and food warnings adapt to these.");

        FlowPane flow = new FlowPane(8, 8);
        flow.setPadding(new Insets(5, 0, 0, 0));
        String[] conditions = {"PCOS", "PCOD", "Thyroid Disorder", "Anemia", "No Diagnosis Yet"};
        for (String cond : conditions) {
            flow.getChildren().add(
                createMultiSelectChip(cond, state.getSelectedConditions().contains(cond), () -> {
                    state.toggleCondition(cond);
                    switchTab.accept("Diet Profile");
                })
            );
        }

        card.getChildren().addAll(title, sub, flow);
        return card;
    }

    // ============ FOOD PREFERENCES & ALLERGIES ============
    private HBox createPreferencesRow() {
        HBox row = new HBox(20);
        row.setFillHeight(true);

        VBox foodPrefCard = createFoodPreferenceCard();
        HBox.setHgrow(foodPrefCard, Priority.ALWAYS);
        foodPrefCard.setMaxWidth(Double.MAX_VALUE);

        VBox allergyCard = createAllergyCard();
        HBox.setHgrow(allergyCard, Priority.ALWAYS);
        allergyCard.setMaxWidth(Double.MAX_VALUE);

        row.getChildren().addAll(foodPrefCard, allergyCard);
        return row;
    }

    private VBox createFoodPreferenceCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = createSectionTitle("Food preference");
        Label sub = createSectionSub("What kind of food should the AI plan?");

        FlowPane foodFlow = new FlowPane(8, 8);
        String[] prefs = {"Vegetarian", "Eggetarian", "Non-Vegetarian", "Vegan", "Jain (No Root Veg)"};
        for (String pref : prefs) {
            foodFlow.getChildren().add(
                createSelectableChip(pref, pref.equals(state.getFoodPreference()), v -> {
                    state.setFoodPreference(v);
                    switchTab.accept("Diet Profile");
                })
            );
        }

        Label cuisineLabel = createSubLabel("Cuisine you enjoy");
        FlowPane cuisineFlow = new FlowPane(8, 8);
        String[] cuisines = {"Maharashtrian", "North Indian", "South Indian", "Continental", "Mixed"};
        for (String c : cuisines) {
            cuisineFlow.getChildren().add(
                createMultiSelectChip(c, state.getSelectedCuisines().contains(c), () -> {
                    state.toggleCuisine(c);
                    switchTab.accept("Diet Profile");
                })
            );
        }

        Label mealsLabel = createSubLabel("Meals per day");
        HBox mealsBox = new HBox(8);
        String[] mealOpts = {"3 Meals", "4 Meals", "5 Meals"};
        for (String m : mealOpts) {
            mealsBox.getChildren().add(
                createSelectableChip(m, m.equals(state.getMealsPerDay()), v -> {
                    state.setMealsPerDay(v);
                    switchTab.accept("Diet Profile");
                })
            );
        }

        card.getChildren().addAll(title, sub, foodFlow, cuisineLabel, cuisineFlow, mealsLabel, mealsBox);
        return card;
    }

    private VBox createAllergyCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = createSectionTitle("Allergies & dislikes");
        Label sub = createSectionSub("These foods are removed from every suggestion.");

        FlowPane flow = new FlowPane(8, 8);
        String[] allergies = {
            "Milk / Dairy", "Gluten / Wheat", "Peanuts", "Tree Nuts", "Soy",
            "Eggs", "Fish", "Shellfish", "Sesame", "Sulfa Drugs"
        };
        for (String a : allergies) {
            flow.getChildren().add(
                createMultiSelectChip(a, state.getSelectedAllergies().contains(a), () -> {
                    state.toggleAllergy(a);
                    switchTab.accept("Diet Profile");
                })
            );
        }

        Label dislikeLabel = createSubLabel("Foods you dislike (comma separated)");
        TextField dislikeField = new TextField(state.getDislikedFoods());
        dislikeField.setPromptText("e.g. karela, tofu");
        dislikeField.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-radius: 8; -fx-background-radius: 8;" +
            " -fx-padding: 10; -fx-font-size: 13px;"
        );
        dislikeField.textProperty().addListener((o, ov, nv) -> state.setDislikedFoods(nv));

        card.getChildren().addAll(title, sub, flow, dislikeLabel, dislikeField);
        return card;
    }

    // ============ GOAL ============
    private VBox createGoalCard() {
        VBox card = HealthyDietPage.createCard();

        Label title = createSectionTitle("Your goal");
        Label sub = createSectionSub("The plan's calorie and nutrient balance follows this.");

        FlowPane goalFlow = new FlowPane(8, 8);
        String[] goals = {
            "Lose Weight", "Gain Weight", "Balance Hormones (PCOS/PCOD)",
            "Raise Hemoglobin / Iron", "Maintain And Feel Better"
        };
        for (String g : goals) {
            goalFlow.getChildren().add(
                createSelectableChip(g, g.equals(state.getUserGoal()), v -> {
                    state.setUserGoal(v);
                    switchTab.accept("Diet Profile");
                })
            );
        }

        HBox targetsBox = new HBox(30);
        targetsBox.setPadding(new Insets(15, 0, 15, 0));
        targetsBox.setAlignment(Pos.CENTER_LEFT);
        targetsBox.getChildren().addAll(
            HealthyDietPage.createTargetItem("CALORIES", "2080 kcal"),
            HealthyDietPage.createTargetItem("PROTEIN", "89 g"),
            HealthyDietPage.createTargetItem("FIBRE", "32 g"),
            HealthyDietPage.createTargetItem("IRON", "32 mg"),
            HealthyDietPage.createTargetItem("WATER", "2400 ml")
        );

        Button saveBtn = new Button("⟳  Save profile & generate plan");
        saveBtn.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
            "; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;" +
            " -fx-background-radius: 25; -fx-padding: 12 25; -fx-cursor: hand;"
        );

        saveBtn.setOnAction(e -> {
            if (onProfileSaved != null) {
                onProfileSaved.run();
            } else {
                switchTab.accept("AI Diet Plan");
            }
        });

        card.getChildren().addAll(title, sub, goalFlow, targetsBox, saveBtn);
        return card;
    }

    // ============ HELPER METHODS ============
    private Label createSectionTitle(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-font-family: 'Georgia'; -fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: "
            + HealthyDietPage.TEXT_DARK + ";"
        );
        return lbl;
    }

    private Label createSectionSub(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        return lbl;
    }

    private Label createSubLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " +
            HealthyDietPage.TEXT_DARK + "; -fx-padding: 10 0 0 0;"
        );
        return lbl;
    }

    // ✅ NEW Helper: Create styled TextField
    private TextField createStyledTextField(String initialValue) {
        TextField field = new TextField(initialValue == null ? "" : initialValue);
        field.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10; -fx-font-size: 13px;"
        );
        field.setPrefWidth(200);
        return field;
    }

    // ✅ NEW Helper: Wrap Label and TextField in VBox
    private VBox createInputBox(String labelText, TextField field) {
        VBox box = new VBox(6);
        Label lbl = new Label(labelText);
        lbl.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        box.getChildren().addAll(lbl, field);
        return box;
    }

    // ============ SINGLE-SELECT CHIP ============
    private Button createSelectableChip(String text, boolean selected, Consumer<String> onSelect) {
        Button chip = new Button(text);
        String bg = selected ? HealthyDietPage.DARK_BG : "white";
        String fg = selected ? "white" : HealthyDietPage.TEXT_DARK;
        String border = selected ? HealthyDietPage.DARK_BG : HealthyDietPage.BORDER_COLOR;

        chip.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + fg + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: " + border + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 20;" +
            "-fx-padding: 8 16;" +
            "-fx-cursor: hand;"
        );

        if (!selected) {
            String finalStyle = chip.getStyle();
            chip.setOnMouseEntered(e -> chip.setStyle(
                "-fx-background-color: " + HealthyDietPage.TAG_BG + ";" +
                "-fx-text-fill: " + HealthyDietPage.DARK_BG + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + HealthyDietPage.DARK_BG + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            ));
            chip.setOnMouseExited(e -> chip.setStyle(finalStyle));
        }

        chip.setOnAction(e -> onSelect.accept(text));
        return chip;
    }

    // ============ MULTI-SELECT CHIP ============
    private Button createMultiSelectChip(String text, boolean selected, Runnable onClick) {
        Button chip = new Button(text);
        String bg = selected ? HealthyDietPage.DARK_BG : "white";
        String fg = selected ? "white" : HealthyDietPage.TEXT_DARK;
        String border = selected ? HealthyDietPage.DARK_BG : HealthyDietPage.BORDER_COLOR;

        chip.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + fg + ";" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: " + border + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-border-radius: 20;" +
            "-fx-padding: 8 16;" +
            "-fx-cursor: hand;"
        );

        if (!selected) {
            String finalStyle = chip.getStyle();
            chip.setOnMouseEntered(e -> chip.setStyle(
                "-fx-background-color: " + HealthyDietPage.TAG_BG + ";" +
                "-fx-text-fill: " + HealthyDietPage.DARK_BG + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 20;" +
                "-fx-border-color: " + HealthyDietPage.DARK_BG + ";" +
                "-fx-border-width: 1.5;" +
                "-fx-border-radius: 20;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            ));
            chip.setOnMouseExited(e -> chip.setStyle(finalStyle));
        }
        chip.setOnAction(e -> onClick.run());
        return chip;
    }
}
