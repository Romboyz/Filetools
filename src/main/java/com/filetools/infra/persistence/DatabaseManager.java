package com.filetools.infra.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestionnaire de connexion SQLite (technique, hors diagramme métier).
 */
public class DatabaseManager {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseManager.class);

    private final String url;

    public DatabaseManager(String url) {
        this.url = url;
    }

    public static DatabaseManager forFile(String dbPath) {
        return new DatabaseManager("jdbc:sqlite:" + dbPath);
    }

    public static DatabaseManager inMemory() {
        return new DatabaseManager("jdbc:sqlite::memory:");
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /** Exécute schema.sql pour créer les tables manquantes. */
    public void runSchema() {
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/db/schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("schema.sql introuvable dans les ressources");
            }
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                for (String statement : sql.split(";")) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
            LOG.info("Schéma exécuté avec succès");
        } catch (Exception e) {
            throw new IllegalStateException("Échec de l'initialisation du schéma", e);
        }
    }

    public void close() {
        // SQLite : rien à faire ici, DriverManager gère les connexions.
        LOG.info("DatabaseManager fermé (no-op pour SQLite)");
    }
}
