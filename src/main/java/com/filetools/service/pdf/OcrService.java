package com.filetools.service.pdf;

import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.model.EntreeHistorique;
import com.filetools.domain.model.Historique;
import com.filetools.infra.engine.OcrEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class OcrService {

    private static final Logger LOG = LoggerFactory.getLogger(OcrService.class);
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final OcrEngine engine;
    private final Historique historique;
    private final ExecutorService executor;

    public OcrService(OcrEngine engine, Historique historique) {
        this.engine = engine;
        this.historique = historique;
        this.executor = Executors.newFixedThreadPool(1, r -> { // 1 thread pour l'OCR (lourd)
            Thread t = new Thread(r, "filetools-ocr");
            t.setDaemon(true);
            return t;
        });
    }

    public CompletableFuture<Path> ocrPdfToText(Path source, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String text = engine.ocrPdf(source);
                Files.writeString(destination, text, StandardCharsets.UTF_8);
                recordHistory("OCR PDF -> TXT", destination, "SUCCESS");
                return destination;
            } catch (Exception e) {
                recordHistory("OCR PDF échoué", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    public CompletableFuture<Path> ocrImageToText(Path source, Path destination) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String text = engine.ocrImage(source);
                Files.writeString(destination, text, StandardCharsets.UTF_8);
                recordHistory("OCR Image -> TXT", destination, "SUCCESS");
                return destination;
            } catch (Exception e) {
                recordHistory("OCR Image échoué", null, "FAILED");
                throw new RuntimeException(e);
            }
        }, executor);
    }

    private void recordHistory(String description, Path result, String statut) {
        String details = result != null ? result.toString() : description;
        EntreeHistorique entree = new EntreeHistorique(
                new Date(),
                LocalTime.now().format(HEURE),
                "OCR_OPERATION",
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