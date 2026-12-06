package com.filetools.ui.component;

import com.filetools.ui.navigation.NavigationItem;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/**
 * Tableau de bord : grille de cartes des modules.
 * Reproduit index.html + dashboard.css du design HTML.
 */
public class DashboardView extends VBox {

    public DashboardView(Consumer<NavigationItem> onNavigate) {
        setSpacing(24);
        setPadding(new Insets(32));

        Label title = new Label("Tableau de bord");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Bienvenue sur FileTools. Vue d'ensemble de vos fichiers et modules.");
        subtitle.getStyleClass().add("page-subtitle");

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);
        cards.getChildren().addAll(
                new CardView("🔄", "Conversion universelle",
                        "Convertissez documents, feuilles de calcul, présentations et images.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.CONVERSION)),
                new CardView("📄", "Gestion PDF",
                        "Fusionnez, divisez, compressez et protégez vos fichiers PDF.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.PDF)),
                new CardView("🖼️", "Traitement d'images",
                        "Redimensionnez, recadrez, compressez et améliorez vos images.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.IMAGE)),
                new CardView("🤖", "Assistant intelligent",
                        "Résumés, fiches de révision, cartes mentales et traduction.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.AI)),
                new CardView("📁", "Gestion des dossiers",
                        "Recherche, détection des doublons et analyse des fichiers.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.FOLDER)),
                new CardView("🔒", "Coffre-fort",
                        "Protégez vos fichiers et dossiers sensibles.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.VAULT))
        );

        getChildren().addAll(title, subtitle, cards);
    }

    private void navigate(Consumer<NavigationItem> onNavigate, NavigationItem item) {
        if (onNavigate != null) onNavigate.accept(item);
    }
}