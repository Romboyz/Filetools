package com.filetools.infra.persistence;

import com.filetools.domain.model.EntreeHistorique;

import java.util.List;
import java.util.Optional;

/**
 * Contrat de persistance de l'historique (technique, hors diagramme métier).
 */
public interface HistoryRepository {

    long save(EntreeHistorique entree);

    Optional<EntreeHistorique> findById(long id);

    List<EntreeHistorique> findLatest(int limite);

    List<EntreeHistorique> search(String typeOperation, String statut);

    boolean deleteById(long id);

    int deleteAll();
}
