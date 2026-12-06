package com.filetools.domain.model;

import com.filetools.domain.engine.ConversionEngine;
import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;

/**
 * Conversion. Fidèle au diagramme officiel :
 * formatSource, formatDestination, convertir() (hérite de Traitement).
 *
 * Le moteur de conversion est injecté au constructeur (pattern Strategy).
 */
public class Conversion extends Traitement {

    private String formatSource;
    private String formatDestination;
    private final ConversionEngine engine;
    private final ConversionRequest request;

    public Conversion(String formatSource, String formatDestination,
                      ConversionEngine engine, ConversionRequest request) {
        super();
        this.formatSource = formatSource;
        this.formatDestination = formatDestination;
        this.engine = engine;
        this.request = request;
    }

    /** Effectue la conversion via le moteur injecté. */
    public void convertir() throws ConversionException {
        this.statut = "EN_COURS";
        try {
            ConversionResult result = engine.convert(request, (p, m) -> { });
            this.statut = result.status().name();
        } catch (ConversionException e) {
            this.statut = "ECHEC";
            throw e;
        }
    }

    /** Implémentation de Traitement.executer() : délègue à convertir(). */
    @Override
    public void executer() {
        try {
            convertir();
        } catch (ConversionException e) {
            this.statut = "ECHEC";
            throw new RuntimeException(e);
        }
    }

    public String getFormatSource() { return formatSource; }
    public void setFormatSource(String formatSource) { this.formatSource = formatSource; }

    public String getFormatDestination() { return formatDestination; }
    public void setFormatDestination(String formatDestination) { this.formatDestination = formatDestination; }
}