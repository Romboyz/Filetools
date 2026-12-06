package com.filetools.ui.component;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * En-tête de page : titre + sous-titre.
 * Reproduit .page-header du design HTML.
 */
public class PageHeader extends VBox {

    public PageHeader(String title, String subtitle) {
        setSpacing(8);
        setPadding(new Insets(0, 0, 24, 0));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");

        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("page-subtitle");
        subtitleLabel.setWrapText(true);

        getChildren().addAll(titleLabel, subtitleLabel);
    }
}