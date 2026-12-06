package com.filetools.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Initialisation de l'application : dossiers utilisateur, logs, config.
 */
public final class AppInitializer {

    private static final Logger LOG = LoggerFactory.getLogger(AppInitializer.class);

    private AppInitializer() {
    }

    public static void initialize() {
        try {
            Path userDir = Paths.get(System.getProperty("user.home"), ".filetools");
            Files.createDirectories(userDir);
            Files.createDirectories(userDir.resolve("logs"));
            Files.createDirectories(userDir.resolve("vault"));
            LOG.info("Dossier utilisateur initialisé : {}", userDir);
        } catch (IOException e) {
            LOG.error("Impossible d'initialiser le dossier utilisateur", e);
        }
    }
}