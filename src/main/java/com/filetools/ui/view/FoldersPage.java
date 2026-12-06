package com.filetools.ui.view;

import com.filetools.ui.component.ActionCard;
import com.filetools.ui.component.DataTable;
import com.filetools.ui.component.PageHeader;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class FoldersPage extends ScrollPane {

    public record StatRow(String type, String nombre, String taille) {}

    public FoldersPage() {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Gestion des dossiers",
                "Recherche, détection des doublons et analyse de vos fichiers."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);
        cards.getChildren().addAll(
                new ActionCard("🔍", "Recherche avancée",
                        "Trouvez rapidement un fichier par nom ou contenu.",
                        "Rechercher", () -> {}),
                new ActionCard("📑", "Détection des doublons",
                        "Repérez les fichiers dupliqués.",
                        "Analyser", () -> {}),
                new ActionCard("📊", "Analyse des fichiers",
                        "Statistiques sur vos fichiers.",
                        "Analyser", () -> {})
        );
        content.getChildren().add(cards);

        VBox tableCard = new VBox(16);
        tableCard.getStyleClass().add("card");
        tableCard.setPadding(new Insets(24));
        Label tableTitle = new Label("Statistiques");
        tableTitle.getStyleClass().add("card-title");

        DataTable<StatRow> table = new DataTable<>();
        table.addColumn("Type", StatRow::type);
        table.addColumn("Nombre", StatRow::nombre);
        table.addColumn("Taille totale", StatRow::taille);
        table.setData(java.util.List.of(
                new StatRow("Documents", "245", "1.2 Go"),
                new StatRow("Images", "512", "3.4 Go"),
                new StatRow("PDF", "89", "450 Mo")
        ));
        tableCard.getChildren().addAll(tableTitle, table);
        content.getChildren().add(tableCard);

        setContent(content);
    }
}