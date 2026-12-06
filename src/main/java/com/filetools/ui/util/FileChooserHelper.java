package com.filetools.ui.util;

import com.filetools.domain.model.FileFormat;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Configuration centralisée des FileChooser.
 */
public final class FileChooserHelper {

    private FileChooserHelper() {}

    public static File chooseSourceFile(Window owner) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Sélectionner un fichier à convertir");

        // Filtre par défaut : tous les fichiers supportés
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tous les fichiers supportés",
                        allSupportedPatterns()));

        // Filtres par catégorie
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images",
                        patterns(FileFormat.JPG, FileFormat.JPEG, FileFormat.PNG,
                                FileFormat.WEBP, FileFormat.BMP, FileFormat.TIFF)));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Documents",
                        patterns(FileFormat.PDF, FileFormat.DOC, FileFormat.DOCX,
                                FileFormat.TXT, FileFormat.RTF, FileFormat.ODT)));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tableurs",
                        patterns(FileFormat.XLS, FileFormat.XLSX,
                                FileFormat.CSV, FileFormat.ODS)));
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Présentations",
                        patterns(FileFormat.PPT, FileFormat.PPTX, FileFormat.ODP)));

        // Filet de sécurité : permet de sélectionner n'importe quel fichier
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));

        return chooser.showOpenDialog(owner);
    }

    private static String[] allSupportedPatterns() {
        Set<String> patterns = new LinkedHashSet<>();
        for (FileFormat f : FileFormat.values()) {
            for (String ext : f.extensions()) {
                patterns.add("*." + ext);
            }
        }
        return patterns.toArray(new String[0]);
    }

    private static String[] patterns(FileFormat... formats) {
        Set<String> patterns = new LinkedHashSet<>();
        for (FileFormat f : formats) {
            for (String ext : f.extensions()) {
                patterns.add("*." + ext);
            }
        }
        return patterns.toArray(new String[0]);
    }
}