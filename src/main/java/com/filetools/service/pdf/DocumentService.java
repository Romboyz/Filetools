package com.filetools.service.pdf;

import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.model.EntreeHistorique;
import com.filetools.domain.model.Historique;
import com.filetools.domain.pdf.DocumentOperationsEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class DocumentService {

    private static final Logger LOG = LoggerFactory.getLogger(DocumentService.class);
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final DocumentOperationsEngine engine;
    private final Historique historique;
    private final ExecutorService executor;

    public DocumentService(DocumentOperationsEngine engine, Historique historique) {
        this.engine = engine;
        this.historique = historique;
        this.executor = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "filetools-doc");
            t.setDaemon(true);
            return t;
        });
    }

    public CompletableFuture<Path> mergePdfs(List<Path> sources, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path result = engine.mergePdfs(sources, destination);
                recordHistory("Fusion PDF", result, "SUCCESS");
                return result;
            } catch (ConversionException e) {
                recordHistory("Fusion PDF échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<List<Path>> splitPdf(Path source, Path destinationDir) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Path> results = engine.splitPdf(source, destinationDir);
                recordHistory("Division PDF (" + results.size() + ")", destinationDir, "SUCCESS");
                return results;
            } catch (ConversionException e) {
                recordHistory("Division PDF échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<Path> extractPages(Path source, int start, int end, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path result = engine.extractPages(source, start, end, destination);
                recordHistory("Extraction pages " + start + "-" + end, result, "SUCCESS");
                return result;
            } catch (ConversionException e) {
                recordHistory("Extraction échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<Path> extractSpecificPages(Path source, List<Integer> pages, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path result = engine.extractSpecificPages(source, pages, destination);
                recordHistory("Extraction pages " + pages, result, "SUCCESS");
                return result;
            } catch (ConversionException e) {
                recordHistory("Extraction pages spécifiques échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<List<Path>> splitSpecificPages(Path source, List<Integer> pages, Path destinationDir) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<Path> results = engine.splitSpecificPages(source, pages, destinationDir);
                recordHistory("Division pages " + pages, destinationDir, "SUCCESS");
                return results;
            } catch (ConversionException e) {
                recordHistory("Division pages spécifiques échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<Path> compressPdf(Path source, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path result = engine.compressPdf(source, destination);
                recordHistory("Compression PDF", result, "SUCCESS");
                return result;
            } catch (ConversionException e) {
                recordHistory("Compression PDF échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<Path> protectPdf(Path source, Path destination, String password) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path result = engine.protectPdf(source, destination, password);
                recordHistory("Protection PDF", result, "SUCCESS");
                return result;
            } catch (ConversionException e) {
                recordHistory("Protection PDF échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<Path> concatTexts(List<Path> sources, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path result = engine.concatTexts(sources, destination);
                recordHistory("Concaténation Texte", result, "SUCCESS");
                return result;
            } catch (ConversionException e) {
                recordHistory("Concaténation Texte échouée", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public int getPageCount(Path source) throws ConversionException {
        return engine.getPageCount(source);
    }

    private void recordHistory(String description, Path result, String statut) {
        String details = result != null ? result.toString() : description;
        EntreeHistorique entree = new EntreeHistorique(
                new Date(),
                LocalTime.now().format(HEURE),
                "DOCUMENT_OPERATION",
                statut,
                description + " : " + details);
        try {
            historique.ajouterEntree(entree);
        } catch (RuntimeException e) {
            LOG.warn("Impossible d'enregistrer dans l'historique", e);
        }
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) executor.shutdownNow();
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}