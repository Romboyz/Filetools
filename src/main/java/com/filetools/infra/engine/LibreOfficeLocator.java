package com.filetools.infra.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

/**
 * Détecte l'installation de LibreOffice sur la machine.
 * Cherche dans les emplacements standards Windows/Linux/macOS.
 */
public class LibreOfficeLocator {

    private static final Logger LOG = LoggerFactory.getLogger(LibreOfficeLocator.class);

    private static final String[] WINDOWS_CANDIDATES = {
            "C:\\Program Files\\LibreOffice\\program\\soffice.com",
            "C:\\Program Files (x86)\\LibreOffice\\program\\soffice.com"
    };

    private static final String[] UNIX_CANDIDATES = {
            "/usr/bin/soffice",
            "/usr/local/bin/soffice",
            "/Applications/LibreOffice.app/Contents/MacOS/soffice"
    };

    /** Retourne le chemin de soffice s'il est trouvé. */
    public Optional<Path> find() {
        String os = System.getProperty("os.name").toLowerCase();
        String[] candidates = os.contains("win") ? WINDOWS_CANDIDATES : UNIX_CANDIDATES;
        for (String c : candidates) {
            Path p = Paths.get(c);
            if (Files.isRegularFile(p)) {
                LOG.info("LibreOffice détecté : {}", p);
                return Optional.of(p);
            }
        }
        LOG.warn("LibreOffice non trouvé. Les conversions complexes seront indisponibles.");
        return Optional.empty();
    }

    public boolean isAvailable() {
        return find().isPresent();
    }
}