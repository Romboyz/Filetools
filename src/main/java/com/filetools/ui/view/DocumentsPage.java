package com.filetools.ui.view;

import com.filetools.app.AppContext;
import com.filetools.ui.component.ActionCard;
import com.filetools.ui.component.FormField;
import com.filetools.ui.component.PageHeader;
import com.filetools.ui.component.Toast;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DocumentsPage extends ScrollPane {

    private final StackPane appRoot;

    public DocumentsPage(StackPane appRoot) {
        this.appRoot = appRoot;
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Gestion des documents",
                "Fusionnez, divisez, compressez et protégez vos fichiers PDF."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);

        cards.getChildren().addAll(
                new ActionCard("➕", "Fusionner", "Combinez plusieurs fichiers en un seul.", "Lancer", this::mergePdfs),
                new ActionCard("✂", "Diviser", "Séparez un fichier en plusieurs parties.", "Lancer", this::showSplitOptions),
                new ActionCard("🗜", "Compresser", "Réduisez la taille de vos fichiers.", "Lancer", this::compressPdf),
                new ActionCard("🔒", "Protéger", "Ajoutez un mot de passe à vos fichiers.", "Lancer", this::protectPdf),
                new ActionCard("📄", "Extraire", "Extrayez du texte ou des pages.", "Lancer", this::showExtractOptions),
                new ActionCard("🔍", "OCR", "Rendez vos fichiers scannés recherchables.", "Lancer", this::showOcrOptions)
        );

        content.getChildren().add(cards);
        setContent(content);
    }

    // ==========================================
    // FUSIONNER
    // ==========================================
    private void mergePdfs() {
        List<File> files = chooseMultipleFiles("Sélectionner les PDF à fusionner", "*.pdf");
        if (files == null || files.size() < 2) {
            Toast.show(appRoot, "Veuillez sélectionner au moins 2 fichiers PDF.", Toast.Type.DANGER);
            return;
        }
        File dest = chooseSaveFile("Enregistrer le PDF fusionné", "document_fusionne.pdf", "*.pdf");
        if (dest == null) return;

        List<Path> sources = files.stream().map(File::toPath).toList();
        AppContext.get().documentService().mergePdfs(sources, dest.toPath())
            .whenComplete((result, error) -> Platform.runLater(() -> {
                if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                else Toast.show(appRoot, "Fusion réussie : " + result.getFileName(), Toast.Type.SUCCESS);
            }));
    }

    // ==========================================
    // DIVISER
    // ==========================================
    private void showSplitOptions() {
        File file = chooseSingleFile("Sélectionner le PDF à diviser", "*.pdf");
        if (file == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Diviser le PDF");
        dialog.setHeaderText("Mode de division pour : " + file.getName());
        ButtonType toutType = new ButtonType("Tout (1 page/fichier)", ButtonBar.ButtonData.OK_DONE);
        ButtonType specType = new ButtonType("Pages spécifiques", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(toutType, specType, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == toutType) {
                DirectoryChooser chooser = new DirectoryChooser();
                File destDir = chooser.showDialog(getScene().getWindow());
                if (destDir == null) return;
                AppContext.get().documentService().splitPdf(file.toPath(), destDir.toPath())
                    .whenComplete((results, error) -> Platform.runLater(() -> {
                        if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                        else Toast.show(appRoot, results.size() + " pages extraites.", Toast.Type.SUCCESS);
                    }));
            } else if (btn == specType) {
                showSplitSpecificPages(file);
            }
        });
    }

    private void showSplitSpecificPages(File file) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Pages spécifiques");
        dialog.setHeaderText("Entrez les pages (ex: 1,3,5 ou 2-4)");
        ButtonType validerType = new ButtonType("Diviser", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(validerType, ButtonType.CANCEL);
        TextField field = new TextField("1,3,5");
        VBox vbox = new VBox(10, new FormField("Pages", field));
        vbox.setMinWidth(350);
        vbox.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(vbox);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == validerType) {
                List<Integer> pages = parsePages(field.getText());
                if (pages.isEmpty()) {
                    Toast.show(appRoot, "Aucune page valide saisie.", Toast.Type.DANGER);
                    return;
                }
                DirectoryChooser chooser = new DirectoryChooser();
                File destDir = chooser.showDialog(getScene().getWindow());
                if (destDir == null) return;
                AppContext.get().documentService().splitSpecificPages(file.toPath(), pages, destDir.toPath())
                    .whenComplete((results, error) -> Platform.runLater(() -> {
                        if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                        else Toast.show(appRoot, results.size() + " fichiers créés.", Toast.Type.SUCCESS);
                    }));
            }
        });
    }

    // ==========================================
    // COMPRESSER / PROTÉGER
    // ==========================================
    private void compressPdf() {
        File file = chooseSingleFile("Sélectionner le PDF à compresser", "*.pdf");
        if (file == null) return;
        File dest = chooseSaveFile("Enregistrer le PDF compressé", "document_compresse.pdf", "*.pdf");
        if (dest == null) return;
        AppContext.get().documentService().compressPdf(file.toPath(), dest.toPath())
            .whenComplete((result, error) -> Platform.runLater(() -> {
                if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                else Toast.show(appRoot, "Compression réussie : " + result.getFileName(), Toast.Type.SUCCESS);
            }));
    }

    private void protectPdf() {
        File file = chooseSingleFile("Sélectionner le PDF à protéger", "*.pdf");
        if (file == null) return;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Protéger le PDF");
        dialog.setHeaderText("Entrez un mot de passe.");
        ButtonType validerType = new ButtonType("Protéger", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(validerType, ButtonType.CANCEL);
        PasswordField pwdField = new PasswordField();
        VBox vbox = new VBox(10, new FormField("Mot de passe", pwdField));
        vbox.setMinWidth(350);
        vbox.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(vbox);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == validerType) {
                File dest = chooseSaveFile("Enregistrer le PDF protégé", "document_protege.pdf", "*.pdf");
                if (dest == null) return;
                AppContext.get().documentService().protectPdf(file.toPath(), dest.toPath(), pwdField.getText())
                    .whenComplete((result, error) -> Platform.runLater(() -> {
                        if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                        else Toast.show(appRoot, "PDF protégé : " + result.getFileName(), Toast.Type.SUCCESS);
                    }));
            }
        });
    }

    // ==========================================
    // EXTRAIRE
    // ==========================================
    private void showExtractOptions() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Extraire");
        dialog.setHeaderText("Que souhaitez-vous extraire ?");
        ButtonType pagesType = new ButtonType("Extraire des pages", ButtonBar.ButtonData.OK_DONE);
        ButtonType texteType = new ButtonType("Extraire le texte", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(pagesType, texteType, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == pagesType) extractPages();
            else if (btn == texteType) extractText();
        });
    }

    private void extractPages() {
        File file = chooseSingleFile("Sélectionner le PDF", "*.pdf");
        if (file == null) return;

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Extraire des pages");
        dialog.setHeaderText("Entrez les pages (ex: 1,3,5 ou 2-4)");
        ButtonType validerType = new ButtonType("Extraire", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(validerType, ButtonType.CANCEL);
        TextField field = new TextField("1-3");
        VBox vbox = new VBox(10, new FormField("Pages", field));
        vbox.setMinWidth(350);
        vbox.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(vbox);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == validerType) {
                List<Integer> pages = parsePages(field.getText());
                if (pages.isEmpty()) {
                    Toast.show(appRoot, "Aucune page valide saisie.", Toast.Type.DANGER);
                    return;
                }
                File dest = chooseSaveFile("Enregistrer l'extrait", "extrait.pdf", "*.pdf");
                if (dest == null) return;
                AppContext.get().documentService().extractSpecificPages(file.toPath(), pages, dest.toPath())
                    .whenComplete((result, error) -> Platform.runLater(() -> {
                        if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                        else Toast.show(appRoot, "Extraction réussie : " + result.getFileName(), Toast.Type.SUCCESS);
                    }));
            }
        });
    }

    private void extractText() {
        File file = chooseSingleFile("Sélectionner le PDF", "*.pdf");
        if (file == null) return;
        File dest = chooseSaveFile("Enregistrer le texte", "extrait.txt", "*.txt");
        if (dest == null) return;
        var request = com.filetools.domain.engine.ConversionRequest.builder(
                file.toPath(), com.filetools.domain.model.FileFormat.TXT, dest.getParentFile().toPath()
        ).build();
        AppContext.get().conversionService().submit(request, (p, m) -> { })
            .future()
            .whenComplete((result, error) -> Platform.runLater(() -> {
                if (error != null) Toast.show(appRoot, "Erreur : " + error.getCause().getMessage(), Toast.Type.DANGER);
                else Toast.show(appRoot, "Texte extrait : " + result.outputPath().getFileName(), Toast.Type.SUCCESS);
            }));
    }

    // ==========================================
    // PARSING DES PAGES ("1,3,5" ou "2-4")
    // ==========================================
    private List<Integer> parsePages(String input) {
        List<Integer> pages = new ArrayList<>();
        if (input == null || input.isBlank()) return pages;
        try {
            String[] parts = input.split(",");
            for (String part : parts) {
                part = part.trim();
                if (part.contains("-")) {
                    String[] range = part.split("-");
                    int start = Integer.parseInt(range[0].trim());
                    int end = Integer.parseInt(range[1].trim());
                    for (int i = start; i <= end; i++) pages.add(i);
                } else {
                    pages.add(Integer.parseInt(part));
                }
            }
        } catch (NumberFormatException e) {
            return new ArrayList<>();
        }
        return pages;
    }

    // ==========================================
    // OCR
    // ==========================================
    private void showOcrOptions() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("OCR - Reconnaissance de texte");
        dialog.setHeaderText("Que souhaitez-vous faire ?");
        ButtonType pdfType = new ButtonType("PDF scanné -> TXT", ButtonBar.ButtonData.OK_DONE);
        ButtonType imgType = new ButtonType("Image -> TXT", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(pdfType, imgType, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == pdfType) performOcr("*.pdf");
            else if (btn == imgType) performOcr("*.png", "*.jpg", "*.jpeg", "*.bmp", "*.tiff");
        });
    }

    private void performOcr(String... extensions) {
        File file = chooseSingleFile("Sélectionner le fichier à analyser", extensions);
        if (file == null) return;
        File dest = chooseSaveFile("Enregistrer le texte extrait", "ocr_resultat.txt", "*.txt");
        if (dest == null) return;

        Toast.show(appRoot, "OCR en cours... Cela peut prendre du temps.", Toast.Type.INFO);

        // Déterminer si c'est un PDF ou une image
        String name = file.getName().toLowerCase();
        if (name.endsWith(".pdf")) {
            AppContext.get().ocrService().ocrPdfToText(file.toPath(), dest.toPath())
                .whenComplete((result, error) -> Platform.runLater(() -> {
                    if (error != null) Toast.show(appRoot, "Erreur OCR : " + error.getCause().getMessage(), Toast.Type.DANGER);
                    else Toast.show(appRoot, "OCR terminé : " + result.getFileName(), Toast.Type.SUCCESS);
                }));
        } else {
            AppContext.get().ocrService().ocrImageToText(file.toPath(), dest.toPath())
                .whenComplete((result, error) -> Platform.runLater(() -> {
                    if (error != null) Toast.show(appRoot, "Erreur OCR : " + error.getCause().getMessage(), Toast.Type.DANGER);
                    else Toast.show(appRoot, "OCR terminé : " + result.getFileName(), Toast.Type.SUCCESS);
                }));
        }
    }

    private void showComingSoon(String feature) {
        Toast.show(appRoot, feature + " sera disponible prochainement.", Toast.Type.INFO);
    }

    private File chooseSingleFile(String title, String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers", extensions));
        return chooser.showOpenDialog(getScene().getWindow());
    }

    private List<File> chooseMultipleFiles(String title, String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers", extensions));
        return chooser.showOpenMultipleDialog(getScene().getWindow());
    }

    private File chooseSaveFile(String title, String defaultName, String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.setInitialFileName(defaultName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers", extensions));
        return chooser.showSaveDialog(getScene().getWindow());
    }
}