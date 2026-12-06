package com.filetools.ui.view;

import com.filetools.ui.component.DataTable;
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

public class SharePage extends ScrollPane {

    public record DeviceRow(String appareil, String statut) {}

    public SharePage() {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Partage local",
                "Envoyez et recevez des fichiers sur votre réseau local."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);

        // Carte 1 : Envoyer un fichier
        VBox sendCard = new VBox(12);
        sendCard.getStyleClass().add("card");
        sendCard.setPadding(new Insets(24));
        sendCard.setPrefWidth(480);
        Label sendTitle = new Label("Envoyer un fichier");
        sendTitle.getStyleClass().add("card-title");
        Label sendDesc = new Label("Sélectionnez un fichier et un appareil du réseau.");
        sendDesc.getStyleClass().add("card-description");
        TextField sendField = new TextField();
        sendField.setPromptText("Aucun fichier sélectionné");
        sendField.getStyleClass().add("form-input");
        sendField.setEditable(false);
        ComboBox<String> deviceSelect = new ComboBox<>();
        deviceSelect.getItems().addAll(
                "iPhone d'Amadou", "PC de Fatou", "Mac de Moussa");
        deviceSelect.setValue("iPhone d'Amadou");
        deviceSelect.setMaxWidth(Double.MAX_VALUE);
        deviceSelect.getStyleClass().add("form-select");
        FormField deviceField = new FormField("Appareil", deviceSelect);
        Button send = new Button("Envoyer");
        send.getStyleClass().addAll("btn", "btn-primary");
        sendCard.getChildren().addAll(sendTitle, sendDesc, sendField, deviceField, send);

        // Carte 2 : Appareils détectés
        VBox devicesCard = new VBox(16);
        devicesCard.getStyleClass().add("card");
        devicesCard.setPadding(new Insets(24));
        devicesCard.setPrefWidth(480);
        Label devicesTitle = new Label("Appareils détectés");
        devicesTitle.getStyleClass().add("card-title");
        DataTable<DeviceRow> table = new DataTable<>();
        table.addColumn("Appareil", DeviceRow::appareil);
        table.addColumn("Statut", DeviceRow::statut);
        table.setData(java.util.List.of(
                new DeviceRow("iPhone d'Amadou", "En ligne"),
                new DeviceRow("PC de Fatou", "En ligne"),
                new DeviceRow("Mac de Moussa", "Hors ligne")
        ));
        devicesCard.getChildren().addAll(devicesTitle, table);

        cards.getChildren().addAll(sendCard, devicesCard);
        content.getChildren().add(cards);
        setContent(content);
    }
}