package com.filetools.ui.view;

import com.filetools.app.AppContext;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.model.EntreeHistorique;
import com.filetools.domain.model.FileFormat;
import com.filetools.ui.component.DataTable;
import com.filetools.ui.component.FormField;
import com.filetools.ui.component.PageHeader;
import com.filetools.ui.component.Toast;
import com.filetools.ui.util.FileChooserHelper;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ConversionsPage extends ScrollPane {

    public record ConversionRow(String fichier, String source, String cible, String statut) {}

    private File selectedFile;
    private final TextField fileField = new TextField();
    private final ComboBox<String> fmtSelect = new ComboBox<>();
    private final TextField destField = new TextField();
    private final ProgressBar progress = new ProgressBar();
    private final DataTable<ConversionRow> table = new DataTable<>();
    private final Button convertButton;
    private final Label warningLabel = new Label();

    public ConversionsPage(StackPane appRoot) {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Conversion universelle",
                "Convertissez vos documents, feuilles de calcul, présentations et images."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);

        // Carte 1 : fichier source
        VBox dropCard = new VBox(12);
        dropCard.getStyleClass().add("card");
        dropCard.setPadding(new Insets(24));
        dropCard.setPrefWidth(480);
        Label dropTitle = new Label("Fichier source");
        dropTitle.getStyleClass().add("card-title");
        Label dropDesc = new Label("Sélectionnez un fichier à convertir.");
        dropDesc.getStyleClass().add("card-description");
        fileField.setPromptText("Aucun fichier sélectionné");
        fileField.getStyleClass().add("form-input");
        fileField.setEditable(false);
        Button browse = new Button("Parcourir...");
        browse.getStyleClass().addAll("btn", "btn-secondary", "btn-sm");
        browse.setOnAction(e -> chooseFile());
        dropCard.getChildren().addAll(dropTitle, dropDesc, fileField, browse);

        // Carte 2 : format + destination + action
        VBox formatCard = new VBox(12);
        formatCard.getStyleClass().add("card");
        formatCard.setPadding(new Insets(24));
        formatCard.setPrefWidth(480);
        Label fmtTitle = new Label("Format de sortie");
        fmtTitle.getStyleClass().add("card-title");

        fmtSelect.setMaxWidth(Double.MAX_VALUE);
        fmtSelect.getStyleClass().add("form-select");
        fmtSelect.setDisable(true);
        fmtSelect.valueProperty().addListener((obs, oldV, newV) -> {
            updateConvertState();
            updateWarning();
        });
        FormField fmtField = new FormField("Format cible", fmtSelect);

        destField.setText(defaultDestination().toString());
        destField.getStyleClass().add("form-input");
        FormField destForm = new FormField("Dossier de destination", destField);

        Button chooseDest = new Button("Choisir un dossier...");
        chooseDest.getStyleClass().addAll("btn", "btn-secondary", "btn-sm");
        chooseDest.setOnAction(e -> chooseDestination());

        convertButton = new Button("Convertir");
        convertButton.getStyleClass().addAll("btn", "btn-primary");
        convertButton.setDisable(true);
        convertButton.setOnAction(e -> doConvert());

        progress.setVisible(false);
        progress.setMaxWidth(Double.MAX_VALUE);

        warningLabel.setWrapText(true);
        warningLabel.setStyle(
                "-fx-text-fill: #92400e;" +
                "-fx-background-color: #fef3c7;" +
                "-fx-padding: 10px 12px;" +
                "-fx-background-radius: 6px;" +
                "-fx-border-color: #f59e0b;" +
                "-fx-border-radius: 6px;" +
                "-fx-border-width: 1px;" +
                "-fx-font-size: 12px;");
        warningLabel.setVisible(false);
        warningLabel.setManaged(false);

        formatCard.getChildren().addAll(fmtTitle, fmtField, destForm,
                chooseDest, warningLabel, convertButton, progress);

        cards.getChildren().addAll(dropCard, formatCard);
        content.getChildren().add(cards);

        // Table des conversions récentes avec bouton "Vider"
        VBox tableCard = new VBox(16);
        tableCard.getStyleClass().add("card");
        tableCard.setPadding(new Insets(24));

        Label tableTitle = new Label("Conversions récentes");
        tableTitle.getStyleClass().add("card-title");

        Button clearButton = new Button("Vider la liste");
        clearButton.getStyleClass().addAll("btn", "btn-ghost", "btn-sm");
        clearButton.setOnAction(e -> clearHistory());

        HBox tableHeader = new HBox(12, tableTitle, new javafx.scene.layout.Region(), clearButton);
        HBox.setHgrow(tableHeader.getChildren().get(1), javafx.scene.layout.Priority.ALWAYS);
        tableHeader.setAlignment(Pos.CENTER_LEFT);

        table.addColumn("Fichier", ConversionRow::fichier);
        table.addColumn("De", ConversionRow::source);
        table.addColumn("Vers", ConversionRow::cible);
        table.addColumn("Statut", ConversionRow::statut);

        tableCard.getChildren().addAll(tableHeader, table);
        content.getChildren().add(tableCard);
        setContent(content);

        refreshTable();
    }

    private void clearHistory() {
        try {
            int deleted = AppContext.get().historique().effacer();
            refreshTable();
            Toast.show(findRoot(),
                    deleted + " entrée(s) supprimée(s) de l'historique",
                    Toast.Type.INFO);
        } catch (Exception e) {
            Toast.show(findRoot(), "Erreur : " + e.getMessage(), Toast.Type.DANGER);
        }
    }

    private void updateConvertState() {
        boolean ready = selectedFile != null
                && fmtSelect.getValue() != null
                && destField.getText() != null
                && !destField.getText().isBlank();
        convertButton.setDisable(!ready);
    }

    private void updateWarning() {
        if (selectedFile == null || fmtSelect.getValue() == null) {
            warningLabel.setVisible(false);
            warningLabel.setManaged(false);
            return;
        }
        FileFormat source = FileFormat.detectFromPath(selectedFile.toPath());
        FileFormat target = FileFormat.valueOf(fmtSelect.getValue());

        String warning = null;
        if (source == FileFormat.PDF && (target == FileFormat.DOCX || target == FileFormat.DOC)) {
            warning = "ATTENTION : La conversion PDF vers Word s\u0027effectue via une extraction de texte. "
                    + "La mise en page, les images, les tableaux et le formatage d\u0027origine seront PERDUS. "
                    + "Vous obtiendrez un document contenant uniquement le texte brut, pret a etre retravaille.";
        }

        if (warning != null) {
            warningLabel.setText(warning);
            warningLabel.setVisible(true);
            warningLabel.setManaged(true);
        } else {
            warningLabel.setVisible(false);
            warningLabel.setManaged(false);
        }
    }

    private Path defaultDestination() {
        return Paths.get(System.getProperty("user.home"), "Documents", "FileTools");
    }

    private void chooseFile() {
        Window owner = getScene() != null ? getScene().getWindow() : null;
        File f = FileChooserHelper.chooseSourceFile(owner);
        if (f == null) return;
        selectedFile = f;
        fileField.setText(f.getAbsolutePath());

        FileFormat source = FileFormat.detectFromPath(f.toPath());
        if (source == FileFormat.UNKNOWN) {
            Toast.show(findRoot(), "Format de fichier non reconnu : " + f.getName(), Toast.Type.DANGER);
            selectedFile = null;
            fmtSelect.getItems().clear();
            updateConvertState();
            updateWarning();
            return;
        }

        fmtSelect.getItems().clear();
        for (FileFormat target : FileFormat.values()) {
            if (target == FileFormat.UNKNOWN || target == source) continue;
            if (AppContext.get().registry().supports(source, target)) {
                fmtSelect.getItems().add(target.name());
            }
        }
        if (!fmtSelect.getItems().isEmpty()) {
            fmtSelect.setValue(fmtSelect.getItems().get(0));
            fmtSelect.setDisable(false);
        } else {
            Toast.show(findRoot(), "Aucun format cible compatible pour " + source, Toast.Type.DANGER);
            fmtSelect.setDisable(true);
        }
        updateConvertState();
        updateWarning();
    }

    private void chooseDestination() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Dossier de destination");
        File current = new File(destField.getText());
        if (current.isDirectory()) chooser.setInitialDirectory(current);
        Window owner = getScene() != null ? getScene().getWindow() : null;
        File f = chooser.showDialog(owner);
        if (f != null) {
            destField.setText(f.getAbsolutePath());
            updateConvertState();
        }
    }

    private void doConvert() {
        if (selectedFile == null || fmtSelect.getValue() == null) return;
        Path dest = Paths.get(destField.getText());
        FileFormat target = FileFormat.valueOf(fmtSelect.getValue());

        ConversionRequest request = ConversionRequest.builder(
                selectedFile.toPath(), target, dest).build();

        progress.setVisible(true);
        progress.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        convertButton.setDisable(true);

        AppContext.get().conversionService()
                .submit(request, (p, m) -> { })
                .future()
                .whenComplete((result, error) -> Platform.runLater(() -> {
                    progress.setVisible(false);
                    updateConvertState();
                    if (error != null) {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;
                        Toast.show(findRoot(), "Échec : " + cause.getMessage(), Toast.Type.DANGER);
                    } else if (result != null) {
                        if (result.status() == ConversionResult.Status.SUCCESS) {
                            Toast.show(findRoot(), "Conversion réussie : " + result.outputPath().getFileName(), Toast.Type.SUCCESS);
                        } else if (result.status() == ConversionResult.Status.PARTIAL) {
                            Toast.show(findRoot(), "Conversion terminée (texte extrait) : " + result.outputPath().getFileName(), Toast.Type.INFO);
                        }
                    }
                    refreshTable();
                }));
    }

    private void refreshTable() {
        List<EntreeHistorique> entries = AppContext.get().historique().consulter(10);
        List<ConversionRow> rows = new ArrayList<>();
        for (EntreeHistorique e : entries) {
            if (!"CONVERSION".equals(e.getTypeOperation())) continue;
            rows.add(new ConversionRow(
                    extractFileName(e.getDetails()),
                    extractSource(e.getDetails()),
                    extractTarget(e.getDetails()),
                    e.getStatut()));
        }
        table.setData(rows);
    }

    private String extractFileName(String details) {
        if (details == null) return "—";
        int idx = details.indexOf(':');
        if (idx < 0) return details;
        String path = details.substring(idx + 1).trim();
        int slash = Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/'));
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private String extractSource(String details) {
        if (details == null) return "—";
        int arrow = details.indexOf("->");
        if (arrow < 0) return "—";
        return details.substring(0, arrow).trim();
    }

    private String extractTarget(String details) {
        if (details == null) return "—";
        int arrow = details.indexOf("->");
        int colon = details.indexOf(':');
        if (arrow < 0 || colon < 0 || colon < arrow) return "—";
        return details.substring(arrow + 2, colon).trim();
    }

    private StackPane findRoot() {
        if (getScene() != null && getScene().getRoot() instanceof StackPane sp) {
            return sp;
        }
        return null;
    }
}