package com.filetools.ui.view;

import com.filetools.ui.component.FormField;
import com.filetools.ui.component.PageHeader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class AiPage extends ScrollPane {

    public AiPage() {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Assistant intelligent",
                "Résumés, fiches de révision, cartes mentales et traduction."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);

        // Carte 1 : Document source
        VBox sourceCard = new VBox(12);
        sourceCard.getStyleClass().add("card");
        sourceCard.setPadding(new Insets(24));
        sourceCard.setPrefWidth(480);
        Label sourceTitle = new Label("Document source");
        sourceTitle.getStyleClass().add("card-title");
        Label sourceDesc = new Label("Déposez un PDF, DOCX ou TXT à analyser.");
        sourceDesc.getStyleClass().add("card-description");
        TextField docField = new TextField();
        docField.setPromptText("Aucun document sélectionné");
        docField.getStyleClass().add("form-input");
        docField.setEditable(false);
        Button browse = new Button("Parcourir…");
        browse.getStyleClass().addAll("btn", "btn-secondary", "btn-sm");
        sourceCard.getChildren().addAll(sourceTitle, sourceDesc, docField, browse);

        // Carte 2 : Action demandée
        VBox actionCard = new VBox(12);
        actionCard.getStyleClass().add("card");
        actionCard.setPadding(new Insets(24));
        actionCard.setPrefWidth(480);
        Label actionTitle = new Label("Action demandée");
        actionTitle.getStyleClass().add("card-title");
        ComboBox<String> action = new ComboBox<>();
        action.getItems().addAll(
                "Résumé", "Fiche de révision", "Carte mentale",
                "Traduction", "Poser une question");
        action.setValue("Résumé");
        action.setMaxWidth(Double.MAX_VALUE);
        action.getStyleClass().add("form-select");
        FormField actionField = new FormField("Action", action);
        Button launch = new Button("Lancer l'analyse");
        launch.getStyleClass().addAll("btn", "btn-primary");
        actionCard.getChildren().addAll(actionTitle, actionField, launch);

        cards.getChildren().addAll(sourceCard, actionCard);
        content.getChildren().add(cards);

        // 4 cartes descriptives
        FlowPane descriptions = new FlowPane(24, 24);
        descriptions.setPrefWrapLength(1200);
        descriptions.getChildren().addAll(
                descCard("Résumé", "Synthèse automatique du document."),
                descCard("Fiche de révision", "Points clés extraits."),
                descCard("Carte mentale", "Structure visuelle des idées."),
                descCard("Traduction", "Dans plus de 50 langues.")
        );
        content.getChildren().add(descriptions);
        setContent(content);
    }

    private VBox descCard(String title, String description) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(24));
        card.setPrefWidth(240);
        Label t = new Label(title);
        t.getStyleClass().add("card-title");
        Label d = new Label(description);
        d.getStyleClass().add("card-description");
        d.setWrapText(true);
        card.getChildren().addAll(t, d);
        return card;
    }
}