package com.filetools.domain.model;

import com.filetools.infra.persistence.HistoryRepository;

import java.util.List;

public class Historique {

    private final HistoryRepository repository;

    public Historique(HistoryRepository repository) {
        this.repository = repository;
    }

    public void ajouterEntree(EntreeHistorique entree) {
        repository.save(entree);
    }

    public List<EntreeHistorique> consulter(int limite) {
        return repository.findLatest(limite);
    }

    public List<EntreeHistorique> rechercher(String typeOperation, String statut) {
        return repository.search(typeOperation, statut);
    }

    public int effacer() {
        return repository.deleteAll();
    }

    public boolean effacer(long id) {
        return repository.deleteById(id);
    }
}