package com.filetools.infra.persistence;

import com.filetools.domain.model.EntreeHistorique;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class InMemoryHistoryRepository implements HistoryRepository {

    private final Map<Long, EntreeHistorique> entries = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1);

    @Override
    public long save(EntreeHistorique entree) {
        long id = sequence.getAndIncrement();
        entree.setId(id);
        entries.put(id, entree);
        return id;
    }

    @Override
    public Optional<EntreeHistorique> findById(long id) {
        return Optional.ofNullable(entries.get(id));
    }

    @Override
    public List<EntreeHistorique> findLatest(int limite) {
        return entries.values().stream()
                .sorted(Comparator.comparingLong(EntreeHistorique::getId).reversed())
                .limit(limite)
                .collect(Collectors.toList());
    }

    @Override
    public List<EntreeHistorique> search(String typeOperation, String statut) {
        return entries.values().stream()
                .filter(e -> typeOperation == null || typeOperation.equals(e.getTypeOperation()))
                .filter(e -> statut == null || statut.equals(e.getStatut()))
                .sorted(Comparator.comparingLong(EntreeHistorique::getId).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public boolean deleteById(long id) {
        return entries.remove(id) != null;
    }

    @Override
    public int deleteAll() {
        int size = entries.size();
        entries.clear();
        return size;
    }
}
