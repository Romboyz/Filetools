package com.filetools.ui.view;

import com.filetools.ui.component.ActionCard;
import com.filetools.ui.component.PageHeader;
import com.filetools.ui.navigation.NavigationItem;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class DashboardPage extends ScrollPane {

    public DashboardPage(Consumer<NavigationItem> onNavigate) {
        setFitToWidth(true);
        getStyleClass().add("page-scroll");

        VBox content = new VBox(24);
        content.setPadding(new Insets(32));

        content.getChildren().add(new PageHeader(
                "Tableau de bord",
                "Bienvenue sur FileTools. Vue d'ensemble de vos fichiers et modules."));

        FlowPane cards = new FlowPane(24, 24);
        cards.setPrefWrapLength(1000);
        cards.getChildren().addAll(
                new ActionCard("🔄", "Conversion universelle",
                        "Convertissez documents, feuilles de calcul, présentations et images.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.CONVERSION)),
                new ActionCard("📄", "Gestion PDF",
                        "Fusionnez, divisez, compressez et protégez vos fichiers PDF.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.PDF)),
                new ActionCard("🖼️", "Traitement d'images",
                        "Redimensionnez, recadrez, compressez et améliorez vos images.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.IMAGE)),
                new ActionCard("🤖", "Assistant intelligent",
                        "Résumés, fiches de révision, cartes mentales et traduction.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.AI)),
                new ActionCard("📁", "Gestion des dossiers",
                        "Recherche, détection des doublons et analyse des fichiers.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.FOLDER)),
                new ActionCard("🔒", "Coffre-fort",
                        "Protégez vos fichiers et dossiers sensibles.",
                        "Ouvrir", () -> navigate(onNavigate, NavigationItem.VAULT))
        );

        content.getChildren().add(cards);
        setContent(content);
    }

    private void navigate(Consumer<NavigationItem> onNavigate, NavigationItem item) {
        if (onNavigate != null) onNavigate.accept(item);
    }
}