package com.filetools.ui.view;

import com.filetools.ui.component.DataTable;
import com.filetools.ui.component.FormField;
import com.filetools.ui.component.PageHeader;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class VaultPage extends ScrollPane {

    public record VaultRow(String nom, String date, String action) {}

    public VaultPage() {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Coffre-fort",
                "Protégez vos fichiers et dossiers sensibles."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);

        // Carte 1 : Ajouter au coffre-fort
        VBox addCard = new VBox(12);
        addCard.getStyleClass().add("card");
        addCard.setPadding(new Insets(24));
        addCard.setPrefWidth(480);
        Label addTitle = new Label("Ajouter au coffre-fort");
        addTitle.getStyleClass().add("card-title");
        Label addDesc = new Label("Protégez un fichier avec un mot de passe.");
        addDesc.getStyleClass().add("card-description");
        TextField fileField = new TextField();
        fileField.setPromptText("Aucun fichier sélectionné");
        fileField.getStyleClass().add("form-input");
        fileField.setEditable(false);
        PasswordField pwd = new PasswordField();
        pwd.setPromptText("••••••••");
        FormField pwdField = new FormField("Mot de passe", pwd);
        Button protect = new Button("Protéger");
        protect.getStyleClass().addAll("btn", "btn-primary");
        addCard.getChildren().addAll(addTitle, addDesc, fileField, pwdField, protect);

        // Carte 2 : Fichiers protégés
        VBox listCard = new VBox(16);
        listCard.getStyleClass().add("card");
        listCard.setPadding(new Insets(24));
        listCard.setPrefWidth(480);
        Label listTitle = new Label("Fichiers protégés");
        listTitle.getStyleClass().add("card-title");
        DataTable<VaultRow> table = new DataTable<>();
        table.addColumn("Nom", VaultRow::nom);
        table.addColumn("Date", VaultRow::date);
        table.addColumn("Action", VaultRow::action);
        table.setData(java.util.List.of(
                new VaultRow("contrat.pdf", "12/03/2026", "Ouvrir"),
                new VaultRow("relevé.pdf", "05/03/2026", "Ouvrir")
        ));
        listCard.getChildren().addAll(listTitle, table);

        cards.getChildren().addAll(addCard, listCard);
        content.getChildren().add(cards);
        setContent(content);
    }
}