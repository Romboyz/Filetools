package com.filetools.infra.persistence;

import com.filetools.domain.model.EntreeHistorique;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryHistoryRepositoryTest {

    @Test
    void save_attribueIdEtStocke() {
        InMemoryHistoryRepository repo = new InMemoryHistoryRepository();
        EntreeHistorique e = new EntreeHistorique(new Date(), "10:30", "CONVERSION", "SUCCESS", "docx->pdf");
        long id = repo.save(e);
        assertTrue(id > 0);
        assertEquals(id, e.getId());
    }

    @Test
    void findLatest_retourneDansLOrdreInverse() {
        InMemoryHistoryRepository repo = new InMemoryHistoryRepository();
        repo.save(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        repo.save(new EntreeHistorique(new Date(), "11:00", "PDF", "SUCCESS", "b"));
        List<EntreeHistorique> latest = repo.findLatest(10);
        assertEquals(2, latest.size());
        assertEquals("b", latest.get(0).getDetails());
    }

    @Test
    void search_filtreParTypeEtStatut() {
        InMemoryHistoryRepository repo = new InMemoryHistoryRepository();
        repo.save(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        repo.save(new EntreeHistorique(new Date(), "11:00", "PDF", "FAILED", "b"));
        repo.save(new EntreeHistorique(new Date(), "12:00", "CONVERSION", "FAILED", "c"));
        // 2 entrées CONVERSION (SUCCESS + FAILED)
        assertEquals(2, repo.search("CONVERSION", null).size());
        // 1 seule CONVERSION + FAILED
        assertEquals(1, repo.search("CONVERSION", "FAILED").size());
        // 2 entrées FAILED (PDF + CONVERSION)
        assertEquals(2, repo.search(null, "FAILED").size());
    }

    @Test
    void deleteById_et_deleteAll() {
        InMemoryHistoryRepository repo = new InMemoryHistoryRepository();
        long id1 = repo.save(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        repo.save(new EntreeHistorique(new Date(), "11:00", "PDF", "SUCCESS", "b"));
        assertTrue(repo.deleteById(id1));
        assertEquals(1, repo.findLatest(10).size());
        assertEquals(1, repo.deleteAll());
        assertTrue(repo.findLatest(10).isEmpty());
    }
}