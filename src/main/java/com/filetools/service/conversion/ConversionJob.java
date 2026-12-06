package com.filetools.service.conversion;

import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;

import java.util.concurrent.CompletableFuture;

/**
 * Représente une conversion en cours ou terminée.
 * Expose un CompletableFuture pour permettre la composition côté appelant
 * (whenComplete, thenApply, etc.) sans bloquer.
 */
public final class ConversionJob {

    private final String id;
    private final ConversionRequest request;
    private final CompletableFuture<ConversionResult> future;

    public ConversionJob(String id, ConversionRequest request,
                         CompletableFuture<ConversionResult> future) {
        this.id = id;
        this.request = request;
        this.future = future;
    }

    public String id() { return id; }
    public ConversionRequest request() { return request; }
    public CompletableFuture<ConversionResult> future() { return future; }

    public boolean isDone() { return future.isDone(); }
    public boolean isCancelled() { return future.isCancelled(); }

    /** Annule la conversion. Retourne true si l'annulation a été demandée. */
    public boolean cancel() { return future.cancel(true); }
}