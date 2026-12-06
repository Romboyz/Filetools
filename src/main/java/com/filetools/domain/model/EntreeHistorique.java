package com.filetools.domain.model;

import java.util.Date;
import java.util.Objects;

/**
 * Entrée d'historique. Fidèle au diagramme officiel :
 * date, heure, typeOperation, statut, details.
 */
public class EntreeHistorique {

    private long id;              // identifiant technique ajouté pour la persistance
    private Date date;
    private String heure;
    private String typeOperation;
    private String statut;
    private String details;

    public EntreeHistorique() {
    }

    public EntreeHistorique(Date date, String heure, String typeOperation,
                            String statut, String details) {
        this.date = date;
        this.heure = heure;
        this.typeOperation = typeOperation;
        this.statut = statut;
        this.details = details;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getHeure() { return heure; }
    public void setHeure(String heure) { this.heure = heure; }

    public String getTypeOperation() { return typeOperation; }
    public void setTypeOperation(String typeOperation) { this.typeOperation = typeOperation; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EntreeHistorique)) return false;
        EntreeHistorique that = (EntreeHistorique) o;
        return Objects.equals(date, that.date)
                && Objects.equals(heure, that.heure)
                && Objects.equals(typeOperation, that.typeOperation)
                && Objects.equals(statut, that.statut)
                && Objects.equals(details, that.details);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, heure, typeOperation, statut, details);
    }

    @Override
    public String toString() {
        return "EntreeHistorique{"
                + "date=" + date
                + ", heure='" + heure + '\''
                + ", typeOperation='" + typeOperation + '\''
                + ", statut='" + statut + '\''
                + ", details='" + details + '\''
                + '}';
    }
}
