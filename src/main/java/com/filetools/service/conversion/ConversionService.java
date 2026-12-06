package com.filetools.service.conversion;

import com.filetools.domain.engine.ConversionEngine;
import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.engine.ConversionEngineRegistry;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.EntreeHistorique;
import com.filetools.domain.model.FileFormat;
import com.filetools.domain.model.Historique;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Façade d'orchestration des conversions.
 *
 * Responsabilités :
 *  - détecter le format source,
 *  - déléguer au moteur choisi par le registry,
 *  - exécuter en arrière-plan (non-bloquant pour l'UI),
 *  - enregistrer dans l'historique,
 *  - gérer l'annulation.
 */
public class ConversionService {

    private static final Logger LOG = LoggerFactory.getLogger(ConversionService.class);
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final ConversionEngineRegistry registry;
    private final Historique historique;
    private final ExecutorService executor;

    public ConversionService(ConversionEngineRegistry registry, Historique historique) {
        this.registry = registry;
        this.historique = historique;
        this.executor = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "filetools-conversion");
            t.setDaemon(true);
            return t;
        });
    }

    /**
     * Lance une conversion en arrière-plan.
     * Retourne un ConversionJob dont le CompletableFuture se termine
     * avec le résultat ou une exception.
     */
    public ConversionJob submit(ConversionRequest request, ProgressListener listener) {
        String jobId = UUID.randomUUID().toString();
        ProgressListener safeListener = listener != null ? listener : ProgressListener.NONE;
        CompletableFuture<ConversionResult> future =
                CompletableFuture.supplyAsync(() -> {
                    try {
                        return doConvert(request, safeListener);
                    } catch (ConversionException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);
        return new ConversionJob(jobId, request, future);
    }

    public ConversionResult convertSync(ConversionRequest request, ProgressListener listener)
            throws ConversionException {
        return doConvert(request, listener != null ? listener : ProgressListener.NONE);
    }

    public List<ConversionResult> convertBatch(List<ConversionRequest> requests,
                                               ProgressListener listener) {
        List<ConversionResult> results = new ArrayList<>();
        ProgressListener safeListener = listener != null ? listener : ProgressListener.NONE;
        for (int i = 0; i < requests.size(); i++) {
            ConversionRequest req = requests.get(i);
            try {
                results.add(doConvert(req, safeListener));
            } catch (ConversionException e) {
                LOG.error("Échec de conversion #{} : {}", i + 1, e.getMessage(), e);
                results.add(new ConversionResult(
                        null, ConversionResult.Status.FAILED,
                        List.of(e.getMessage()), 0));
            }
        }
        return results;
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // -------- interne --------
    private ConversionResult doConvert(ConversionRequest request, ProgressListener listener)
            throws ConversionException {
        FileFormat source = FileFormat.detectFromPath(request.source());
        FileFormat target = request.targetFormat();

        try {
            ConversionEngine engine = registry.requireEngine(source, target);
            ConversionResult result = engine.convert(request, listener);
            recordHistory(source, target, result, null);
            return result;
        } catch (ConversionException e) {
            recordHistory(source, target, null, e.getMessage());
            throw e;
        }
    }

    private void recordHistory(FileFormat source, FileFormat target,
                               ConversionResult result, String errorMessage) {
        String statut;
        String details;
        if (result != null && result.status() == ConversionResult.Status.SUCCESS) {
            statut = "SUCCESS";
            details = source + " -> " + target + " : " + result.outputPath();
        } else {
            statut = "FAILED";
            details = source + " -> " + target + " : "
                    + (errorMessage != null ? errorMessage : "inconnu");
        }
        EntreeHistorique entree = new EntreeHistorique(
                new Date(),
                LocalTime.now().format(HEURE),
                "CONVERSION",
                statut,
                details);
        try {
            historique.ajouterEntree(entree);
        } catch (RuntimeException e) {
            LOG.warn("Impossible d'enregistrer la conversion dans l'historique", e);
        }
    }
}