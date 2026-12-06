package com.filetools.domain.model;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Formats de fichiers supportés par FileTools.
 */
public enum FileFormat {
    PDF, DOC, DOCX, TXT, RTF, ODT,
    XLS, XLSX, CSV, ODS,
    PPT, PPTX, ODP,
    JPG, JPEG, PNG, WEBP, BMP, TIFF,
    UNKNOWN;

    /** Détecte le format à partir de l'extension du fichier. */
    public static FileFormat detectFromPath(Path path) {
        if (path == null || path.getFileName() == null) return UNKNOWN;
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) return UNKNOWN;
        String ext = name.substring(dot + 1).toUpperCase(Locale.ROOT);
        try {
            return FileFormat.valueOf(ext);
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }

    public Optional<String> extension() {
        return this == UNKNOWN
                ? Optional.empty()
                : Optional.of(name().toLowerCase(Locale.ROOT));
    }

    /** Toutes les extensions associées (utile pour FileChooser). */
    public List<String> extensions() {
        return switch (this) {
            case JPG, JPEG -> List.of("jpg", "jpeg");
            case TIFF -> List.of("tiff", "tif");
            case UNKNOWN -> List.of();
            default -> List.of(name().toLowerCase(Locale.ROOT));
        };
    }
}