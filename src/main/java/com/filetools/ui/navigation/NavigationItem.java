package com.filetools.ui.navigation;

public enum NavigationItem {
    DASHBOARD("Tableau de bord", "GÉNÉRAL"),
    HISTORY("Historique", "GÉNÉRAL"),
    SETTINGS("Paramètres", "GÉNÉRAL"),

    CONVERSION("Conversion universelle", "TRAITEMENT"),
    PDF("Gestion des documents", "TRAITEMENT"),  // <--- Libellé changé
    IMAGE("Traitement d'images", "TRAITEMENT"),
    FOLDER("Gestion des dossiers", "TRAITEMENT"),
    VAULT("Coffre-fort", "TRAITEMENT"),
    AI("Assistant intelligent", "TRAITEMENT"),

    SHARE("Partage local", "RÉSEAU");

    private final String label;
    private final String section;

    NavigationItem(String label, String section) {
        this.label = label;
        this.section = section;
    }

    public String label() { return label; }
    public String section() { return section; }
}