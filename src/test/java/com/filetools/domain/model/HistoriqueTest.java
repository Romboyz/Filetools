package com.filetools.domain.model;

import com.filetools.infra.persistence.InMemoryHistoryRepository;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HistoriqueTest {

    @Test
    void ajouterEntree_et_consulter() {
        Historique h = new Historique(new InMemoryHistoryRepository());
        h.ajouterEntree(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        h.ajouterEntree(new EntreeHistorique(new Date(), "11:00", "PDF", "SUCCESS", "b"));
        List<EntreeHistorique> recentes = h.consulter(10);
        assertEquals(2, recentes.size());
        assertEquals("b", recentes.get(0).getDetails());
    }

    @Test
    void rechercher_filtreParType() {
        Historique h = new Historique(new InMemoryHistoryRepository());
        h.ajouterEntree(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        h.ajouterEntree(new EntreeHistorique(new Date(), "11:00", "PDF", "SUCCESS", "b"));
        assertEquals(1, h.rechercher("CONVERSION", null).size());
    }

    @Test
    void effacer_videTout() {
        Historique h = new Historique(new InMemoryHistoryRepository());
        h.ajouterEntree(new EntreeHistorique(new Date(), "10:00", "CONVERSION", "SUCCESS", "a"));
        assertEquals(1, h.effacer());
        assertTrue(h.consulter(10).isEmpty());
    }
}