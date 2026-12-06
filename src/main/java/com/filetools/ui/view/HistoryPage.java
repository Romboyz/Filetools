package com.filetools.ui.view;

import com.filetools.app.AppContext;
import com.filetools.domain.model.EntreeHistorique;
import com.filetools.ui.component.DataTable;
import com.filetools.ui.component.PageHeader;
import com.filetools.ui.component.Toast;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HistoryPage extends ScrollPane {

    // On utilise un record pour la table
    public record HistoryRow(String id, String date, String type, String details, String statut) {}

    private final DataTable<HistoryRow> table = new DataTable<>();
    private final ComboBox<String> filterCombo = new ComboBox<>();
    private List<EntreeHistorique> allEntries = new ArrayList<>();

    public HistoryPage(StackPane appRoot) {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Historique",
                "Consultez l'ensemble des opérations effectuées dans FileTools."));

        VBox card = new VBox(16);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(24));

        // --- Barre d'outils (Titre + Filtre + Bouton Vider) ---
        HBox toolbar = new HBox(16);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Opérations récentes");
        title.getStyleClass().add("card-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filterCombo.getItems().addAll("Toutes", "CONVERSION", "PDF_OPERATION", "IMAGE_OPERATION");
        filterCombo.setValue("Toutes");
        filterCombo.getStyleClass().add("form-select");
        filterCombo.setPrefWidth(180);
        filterCombo.setOnAction(e -> applyFilter());

        Button clearButton = new Button("Vider l'historique");
        clearButton.getStyleClass().addAll("btn", "btn-danger", "btn-sm");
        clearButton.setOnAction(e -> clearHistory());

        toolbar.getChildren().addAll(title, spacer, filterCombo, clearButton);

        // --- Configuration de la table ---
        table.addColumn("Date", HistoryRow::date);
        table.addColumn("Type", HistoryRow::type);
        table.addColumn("Détails", HistoryRow::details);
        table.addColumn("Statut", HistoryRow::statut);
        table.setColumnResizePolicy(javafx.scene.control.TableView.CONSTRAINED_RESIZE_POLICY);
        // Ajustement manuel des largeurs de colonnes
        table.getColumns().get(0).setPrefWidth(150); // Date
        table.getColumns().get(1).setPrefWidth(120); // Type
        table.getColumns().get(2).setPrefWidth(500); // Détails
        table.getColumns().get(3).setPrefWidth(100); // Statut

        card.getChildren().addAll(toolbar, table);
        content.getChildren().add(card);
        setContent(content);

        // Chargement initial
        loadData();
    }

    /** Charge toutes les entrées depuis la base de données. */
    private void loadData() {
        // On récupère un grand nombre pour avoir tout l'historique
        allEntries = AppContext.get().historique().consulter(1000);
        applyFilter();
    }

    /** Applique le filtre sélectionné sur les données déjà chargées. */
    private void applyFilter() {
        String selectedFilter = filterCombo.getValue();
        List<HistoryRow> filteredRows = allEntries.stream()
                .filter(entry -> {
                    if ("Toutes".equals(selectedFilter)) return true;
                    return selectedFilter.equals(entry.getTypeOperation());
                })
                .map(entry -> new HistoryRow(
                        String.valueOf(entry.getId()), // On garde l'ID (caché dans la table)
                        entry.getDate() != null ? new java.text.SimpleDateFormat("dd/MM/yyyy").format(entry.getDate()) + " " + entry.getHeure() : "—",
                        entry.getTypeOperation(),
                        entry.getDetails(),
                        entry.getStatut()
                ))
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(filteredRows));
    }

    /** Vide l'historique de la base de données et rafraîchit la vue. */
    private void clearHistory() {
        try {
            int deleted = AppContext.get().historique().effacer();
            loadData(); // Recharge (vide) la table
            Toast.show(findRoot(), deleted + " entrée(s) supprimée(s) de l'historique", Toast.Type.INFO);
        } catch (Exception e) {
            Toast.show(findRoot(), "Erreur lors de la suppression : " + e.getMessage(), Toast.Type.DANGER);
        }
    }

    private StackPane findRoot() {
        if (getScene() != null && getScene().getRoot() instanceof StackPane sp) {
            return sp;
        }
        return null;
    }
}