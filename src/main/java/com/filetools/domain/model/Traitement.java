package com.filetools.domain.model;

import java.util.Date;

/**
 * Classe abstraite Traitement. Fidèle au diagramme officiel :
 * id, dateDebut, statut, executer(), annuler().
 *
 * Chaque sous-classe (Conversion, GestionPDF, GestionImage)
 * fournit sa propre implémentation de executer().
 */
public abstract class Traitement {

    protected int id;
    protected Date dateDebut;
    protected String statut;

    protected Traitement() {
        this.dateDebut = new Date();
        this.statut = "EN_ATTENTE";
    }

    /** Exécute le traitement. Implémentée par chaque sous-classe. */
    public abstract void executer();

    /** Annule le traitement en cours. */
    public void annuler() {
        this.statut = "ANNULE";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Date getDateDebut() { return dateDebut; }
    public void setDateDebut(Date dateDebut) { this.dateDebut = dateDebut; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}