package com.filetools.domain.engine;

import com.filetools.domain.model.FileFormat;

/**
 * Contrat commun à tous les moteurs de conversion.
 * Chaque implémentation (PDFBox, POI, LibreOffice, ImageIO, OCR)
 * respecte cette interface.
 */
public interface ConversionEngine {

    /**
     * Indique si ce moteur peut convertir source -> target.
     */
    boolean supports(FileFormat source, FileFormat target);

    /**
     * Capacités et limitations connues du moteur.
     */
    EngineCapabilities capabilities();

    /**
     * Effectue la conversion. Doit être appelée hors du thread UI.
     */
    ConversionResult convert(ConversionRequest request, ProgressListener listener)
            throws ConversionException;
}