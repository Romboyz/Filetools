package com.filetools.ui.view;

import com.filetools.infra.engine.LibreOfficeLocator;
import com.filetools.ui.component.Badge;
import com.filetools.ui.component.FormField;
import com.filetools.ui.component.PageHeader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class SettingsPage extends ScrollPane {

    public SettingsPage() {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Paramètres",
                "Configurez FileTools selon vos préférences."));

        // Carte 1 : Dossier de destination
        VBox destCard = new VBox(12);
        destCard.getStyleClass().add("card");
        destCard.setPadding(new Insets(24));
        Label destTitle = new Label("Dossier de destination par défaut");
        destTitle.getStyleClass().add("card-title");
        TextField destField = new TextField(
                System.getProperty("user.home") + "\\Documents\\FileTools");
        destField.getStyleClass().add("form-input");
        FormField destForm = new FormField("Dossier", destField);
        destCard.getChildren().addAll(destTitle, destForm);

        // Carte 2 : Moteurs externes
        VBox enginesCard = new VBox(16);
        enginesCard.getStyleClass().add("card");
        enginesCard.setPadding(new Insets(24));
        Label enginesTitle = new Label("Moteurs externes");
        enginesTitle.getStyleClass().add("card-title");

        boolean loAvailable = new LibreOfficeLocator().isAvailable();
        HBox loRow = engineRow(
                "LibreOffice (conversions complexes)",
                loAvailable);

        boolean tessAvailable = checkTesseract();
        HBox tessRow = engineRow(
                "Tesseract (OCR)",
                tessAvailable);

        enginesCard.getChildren().addAll(enginesTitle, loRow, tessRow);

        // Carte 3 : Assistant IA
        VBox aiCard = new VBox(12);
        aiCard.getStyleClass().add("card");
        aiCard.setPadding(new Insets(24));
        Label aiTitle = new Label("Assistant IA (optionnel)");
        aiTitle.getStyleClass().add("card-title");
        Label aiDesc = new Label(
                "L'assistant IA est facultatif. FileTools reste entièrement fonctionnel hors ligne.");
        aiDesc.getStyleClass().add("card-description");
        aiDesc.setWrapText(true);
        CheckBox enableAi = new CheckBox("Activer l'assistant IA");
        TextField apiKey = new TextField();
        apiKey.setPromptText("Clé API (facultatif)");
        apiKey.getStyleClass().add("form-input");
        FormField apiField = new FormField("Clé API", apiKey);
        aiCard.getChildren().addAll(aiTitle, aiDesc, enableAi, apiField);

        // Carte 4 : Bouton enregistrer
        Button save = new Button("Enregistrer les paramètres");
        save.getStyleClass().addAll("btn", "btn-primary");

        content.getChildren().addAll(destCard, enginesCard, aiCard, save);
        setContent(content);
    }

    private HBox engineRow(String label, boolean available) {
        HBox row = new HBox(12);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label name = new Label(label);
        name.setStyle("-fx-font-size: 13px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Badge badge = available
                ? Badge.success("Détecté")
                : Badge.danger("Non détecté");
        row.getChildren().addAll(name, spacer, badge);
        return row;
    }

    private boolean checkTesseract() {
        try {
            Process p = new ProcessBuilder("tesseract", "--version")
                    .redirectErrorStream(true)
                    .start();
            boolean done = p.waitFor(3, java.util.concurrent.TimeUnit.SECONDS);
            return done && p.exitValue() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}