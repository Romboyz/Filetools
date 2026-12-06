package com.filetools.ui.view;

import com.filetools.ui.component.FormField;
import com.filetools.ui.component.PageHeader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class ImagesPage extends ScrollPane {

    public ImagesPage() {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Traitement d'images",
                "Redimensionnez, recadrez, compressez et améliorez vos images."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);

        // Carte 1 : Sélectionner une image
        VBox selectCard = new VBox(12);
        selectCard.getStyleClass().add("card");
        selectCard.setPadding(new Insets(24));
        selectCard.setPrefWidth(480);
        Label selectTitle = new Label("Sélectionner une image");
        selectTitle.getStyleClass().add("card-title");
        Label selectDesc = new Label("Formats supportés : JPG, PNG, WEBP, BMP, TIFF.");
        selectDesc.getStyleClass().add("card-description");
        TextField imageField = new TextField();
        imageField.setPromptText("Aucune image sélectionnée");
        imageField.getStyleClass().add("form-input");
        imageField.setEditable(false);
        Button browse = new Button("Parcourir…");
        browse.getStyleClass().addAll("btn", "btn-secondary", "btn-sm");
        selectCard.getChildren().addAll(selectTitle, selectDesc, imageField, browse);

        // Carte 2 : Options de traitement
        VBox optionsCard = new VBox(12);
        optionsCard.getStyleClass().add("card");
        optionsCard.setPadding(new Insets(24));
        optionsCard.setPrefWidth(480);
        Label optionsTitle = new Label("Options de traitement");
        optionsTitle.getStyleClass().add("card-title");
        ComboBox<String> operation = new ComboBox<>();
        operation.getItems().addAll("Redimensionner", "Recadrer", "Compresser", "Améliorer");
        operation.setValue("Redimensionner");
        operation.setMaxWidth(Double.MAX_VALUE);
        operation.getStyleClass().add("form-select");
        FormField opField = new FormField("Opération", operation);

        Label qualityLabel = new Label("Qualité");
        qualityLabel.getStyleClass().add("form-label");
        Slider quality = new Slider(1, 100, 80);
        quality.setShowTickLabels(true);
        quality.setShowTickMarks(true);
        quality.setMajorTickUnit(25);

        Button apply = new Button("Appliquer");
        apply.getStyleClass().addAll("btn", "btn-primary");
        optionsCard.getChildren().addAll(optionsTitle, opField, qualityLabel, quality, apply);

        cards.getChildren().addAll(selectCard, optionsCard);
        content.getChildren().add(cards);

        // 3 cartes descriptives
        FlowPane descriptions = new FlowPane(24, 24);
        descriptions.setPrefWrapLength(1000);
        descriptions.getChildren().addAll(
                descCard("Redimensionnement", "Changez la largeur et la hauteur d'une image."),
                descCard("Recadrage", "Découpez la partie souhaitée de l'image."),
                descCard("Amélioration", "Ajustez luminosité, contraste et saturation.")
        );
        content.getChildren().add(descriptions);

        setContent(content);
    }

    private VBox descCard(String title, String description) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(24));
        card.setPrefWidth(300);
        Label t = new Label(title);
        t.getStyleClass().add("card-title");
        Label d = new Label(description);
        d.getStyleClass().add("card-description");
        d.setWrapText(true);
        card.getChildren().addAll(t, d);
        return card;
    }
}