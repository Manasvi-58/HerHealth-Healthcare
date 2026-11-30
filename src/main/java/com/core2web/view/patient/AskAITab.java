
package com.core2web.view.patient;
import java.util.List;
import com.core2web.services.ai_services.GroqAIService;
import com.core2web.services.ai_services.GroqAIService.AIResponse;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class AskAITab {

    private DietSharedState state;
    private VBox conversationBox;
    private GroqAIService aiService;

    public AskAITab(DietSharedState state) {
        this.state = state;
        this.aiService = new GroqAIService();
    }

    public VBox getContent() {
        VBox content = new VBox(20);
        content.setFillWidth(true);

        VBox card = HealthyDietPage.createCard();

        Label title = new Label("Ask AI");
        title.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        Label sub = new Label("Ask anything about your food — answers use your own profile.");
        sub.setStyle("-fx-font-size: 13px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");

        // Input row
        HBox inputRow = new HBox(10);
        TextField input = new TextField();
        input.setPromptText("What should I eat right now?");
        input.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG +
            "; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
            "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 12; -fx-font-size: 13px;"
        );
        HBox.setHgrow(input, Priority.ALWAYS);

        Button askBtn = new Button("✦  Ask");
        askBtn.setStyle(
            "-fx-background-color: " + HealthyDietPage.ACCENT_PINK +
            "; -fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;" +
            " -fx-background-radius: 8; -fx-padding: 12 25; -fx-cursor: hand;"
        );
        inputRow.getChildren().addAll(input, askBtn);

        // Quick questions
        FlowPane quickQ = new FlowPane(8, 8);
        quickQ.setPadding(new Insets(5, 0, 5, 0));
        String[] questions = {
            "What should I eat right now?",
            "How do I raise my hemoglobin?",
            "Best breakfast for PCOS?",
            "Healthy evening snack ideas",
            "How much water should I drink?",
            "What should I avoid with thyroid?"
        };
        for (String q : questions) {
            Button qBtn = new Button(q);
            qBtn.setStyle(
                "-fx-background-color: white; -fx-text-fill: " + HealthyDietPage.TEXT_DARK +
                "; -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
                "; -fx-border-radius: 20; -fx-background-radius: 20;" +
                " -fx-padding: 6 14; -fx-font-size: 11px; -fx-cursor: hand;"
            );
            // Fill the input when a quick question is selected.
            //    AI call FAKT jar user Ask press karel tar hoiel
            qBtn.setOnAction(e -> {
                input.setText(q);
                input.requestFocus();
            });
            quickQ.getChildren().add(qBtn);
        }

        // Conversation area
        conversationBox = new VBox(15);

        // ✅ Empty placeholder — no AI call on load
        VBox placeholder = new VBox(10);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setPadding(new Insets(30));
        placeholder.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG + "; -fx-background-radius: 12;"
        );
        Label pIcon = new Label("💬");
        pIcon.setStyle("-fx-font-size: 32px;");
        Label pText = new Label("Type your question above or pick a quick question, then press Ask.");
        pText.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        pText.setWrapText(true);
        placeholder.getChildren().addAll(pIcon, pText);
        conversationBox.getChildren().add(placeholder);

        // Trigger the AI request only from the Ask button action.
        askBtn.setOnAction(e -> {
            String query = input.getText().trim();
            if (!query.isEmpty()) {
                fetchAndShow(query, askBtn);
                input.clear();
            }
        });
        input.setOnAction(e -> askBtn.fire());

        card.getChildren().addAll(title, sub, inputRow, quickQ, conversationBox);

        HBox disclaimer = HealthyDietPage.createDisclaimer();
        card.getChildren().add(disclaimer);

        content.getChildren().add(card);
        return content;
    }

    private void fetchAndShow(String question, Button askBtn) {
        showLoading(question);
        askBtn.setDisable(true);

        aiService.askAsync(question, state).thenAccept(resp -> {
            Platform.runLater(() -> {
                renderResponse(resp);
                askBtn.setDisable(false);
            });
        }).exceptionally(ex -> {
            Platform.runLater(() -> {
                AIResponse err = new AIResponse();
                err.error = "Error: " + ex.getMessage();
                renderResponse(err);
                askBtn.setDisable(false);
            });
            return null;
        });
    }

    private void showLoading(String question) {
        conversationBox.getChildren().clear();

        VBox loading = new VBox(12);
        loading.setPadding(new Insets(15));
        loading.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG + "; -fx-background-radius: 12;"
        );

        Label q = new Label("🤔  " + question);
        q.setStyle("-fx-font-size: 13px; -fx-font-style: italic; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";");
        q.setWrapText(true);

        HBox row = new HBox(10);
        row.setPadding(new Insets(5, 0, 0, 0));
        ProgressIndicator pi = new ProgressIndicator();
        pi.setPrefSize(20, 20);
        Label loadingLbl = new Label("AI is thinking based on your profile...");
        loadingLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
        row.getChildren().addAll(pi, loadingLbl);

        loading.getChildren().addAll(q, row);
        conversationBox.getChildren().add(loading);
    }

    private void renderResponse(AIResponse resp) {
        conversationBox.getChildren().clear();

        VBox response = new VBox(12);
        response.setPadding(new Insets(15));
        response.setStyle(
            "-fx-background-color: " + HealthyDietPage.TAG_BG + "; -fx-background-radius: 12;"
        );

        if (resp.error != null) {
            Label err = new Label("⚠  " + resp.error);
            err.setStyle("-fx-font-size: 13px; -fx-text-fill: #b00020;");
            err.setWrapText(true);
            response.getChildren().add(err);
            conversationBox.getChildren().add(response);
            return;
        }

        Label titleLbl = new Label("🍽  " + (resp.title != null ? resp.title : "AI Recommendation"));
        titleLbl.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
        );
        titleLbl.setWrapText(true);

        VBox bulletBox = new VBox(6);
        bulletBox.setPadding(new Insets(0, 0, 0, 20));
        for (String b : resp.bullets) {
            HBox row = new HBox(8);
            Label dot = new Label("•");
            dot.setStyle(
                "-fx-text-fill: " + HealthyDietPage.ACCENT_PINK + "; -fx-font-size: 14px; -fx-font-weight: bold;"
            );
            Label text = new Label(b);
            text.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";");
            text.setWrapText(true);
            HBox.setHgrow(text, Priority.ALWAYS);
            row.getChildren().addAll(dot, text);
            bulletBox.getChildren().add(row);
        }

        GridPane suggGrid = new GridPane();
        suggGrid.setHgap(10);
        suggGrid.setVgap(10);
        suggGrid.setPadding(new Insets(5, 0, 0, 0));
        ColumnConstraints cc = new ColumnConstraints();
        cc.setPercentWidth(50);
        suggGrid.getColumnConstraints().addAll(cc, cc);

        List<AIResponse.Suggestion> suggestions = resp.suggestions;
        for (int i = 0; i < suggestions.size(); i++) {
            AIResponse.Suggestion s = suggestions.get(i);
            VBox suggCard = new VBox(4);
            suggCard.setPadding(new Insets(10));
            suggCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 8;" +
                " -fx-border-color: " + HealthyDietPage.BORDER_COLOR +
                "; -fx-border-width: 1; -fx-border-radius: 8;"
            );
            Label nameLbl = new Label(s.emoji + "  " + s.name);
            nameLbl.setStyle(
                "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + HealthyDietPage.TEXT_DARK + ";"
            );
            nameLbl.setWrapText(true);
            Label infoLbl = new Label(s.info);
            infoLbl.setStyle(
                "-fx-font-size: 10px; -fx-text-fill: " + HealthyDietPage.SECTION_HEADER + ";"
            );
            suggCard.getChildren().addAll(nameLbl, infoLbl);
            suggGrid.add(suggCard, i % 2, i / 2);
        }

        response.getChildren().addAll(titleLbl, bulletBox, suggGrid);
        conversationBox.getChildren().add(response);
    }
}
