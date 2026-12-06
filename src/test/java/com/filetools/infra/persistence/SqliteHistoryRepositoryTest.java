package com.filetools.infra.persistence;

import com.filetools.domain.model.EntreeHistorique;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SqliteHistoryRepositoryTest {

    @TempDir
    Path tempDir;

    private SqliteHistoryRepository repo;

    @BeforeEach
    void setUp() {
        // Fichier temporaire SQLite (pas :memory: qui perd la table entre connexions)
        String dbPath = tempDir.resolve("test-history.db").toString();
        DatabaseManager db = DatabaseManager.forFile(dbPath);
        db.runSchema();
        repo = new SqliteHistoryRepository(db);
    }

    @Test
    void save_et_findById() {
        EntreeHistorique e = new EntreeHistorique(new Date(), "10:30", "CONVERSION", "SUCCESS", "docx->pdf");
        long id = repo.save(e);
        assertTrue(id > 0);
        assertTrue(repo.findById(id).isPresent());
        assertEquals("CONVERSION", repo.findById(id).get().getTypeOperation());
    }

    @Test
    void findLatest_retourneDansLOrdreInverse() {
        repo.save(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        repo.save(new EntreeHistorique(new Date(), "11:00", "PDF", "SUCCESS", "b"));
        List<EntreeHistorique> latest = repo.findLatest(10);
        assertEquals(2, latest.size());
        assertEquals("b", latest.get(0).getDetails());
    }

    @Test
    void search_filtreParTypeEtStatut() {
        repo.save(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        repo.save(new EntreeHistorique(new Date(), "11:00", "PDF", "FAILED", "b"));
        repo.save(new EntreeHistorique(new Date(), "12:00", "CONVERSION", "FAILED", "c"));
        assertEquals(2, repo.search("CONVERSION", null).size());
        assertEquals(1, repo.search("CONVERSION", "FAILED").size());
        assertEquals(2, repo.search(null, "FAILED").size());
    }

    @Test
    void deleteById_et_deleteAll() {
        long id1 = repo.save(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        repo.save(new EntreeHistorique(new Date(), "11:00", "PDF", "SUCCESS", "b"));
        assertTrue(repo.deleteById(id1));
        assertEquals(1, repo.findLatest(10).size());
        assertEquals(1, repo.deleteAll());
        assertTrue(repo.findLatest(10).isEmpty());
    }
}