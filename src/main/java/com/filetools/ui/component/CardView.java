package com.filetools.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Carte de module réutilisable (dashboard).
 * Reproduit le composant .card du design HTML.
 */
public class CardView extends VBox {

    public CardView(String icon, String title, String description, String actionLabel,
                    Runnable onAction) {
        getStyleClass().add("card");
        setSpacing(12);
        setPrefWidth(280);
        setPadding(new Insets(24));
        setAlignment(Pos.TOP_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("card-icon");
        iconLabel.setMinSize(48, 48);
        iconLabel.setMaxSize(48, 48);
        iconLabel.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        titleLabel.setWrapText(true);

        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("card-description");
        descLabel.setWrapText(true);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button action = new Button(actionLabel);
        action.getStyleClass().addAll("btn", "btn-primary", "btn-sm");
        action.setOnAction(e -> { if (onAction != null) onAction.run(); });

        getChildren().addAll(iconLabel, titleLabel, descLabel, spacer, action);
    }
}