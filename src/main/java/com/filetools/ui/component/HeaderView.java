package com.filetools.ui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * Barre supérieure : logo | recherche | notifications | profil | boutons fenêtre.
 * Supporte le drag de la fenêtre (mode undecorated).
 */
public class HeaderView extends HBox {

    private double dragOffsetX;
    private double dragOffsetY;

    public HeaderView(Stage stage) {
        getStyleClass().add("app-header-inner");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(24);
        setPadding(new Insets(0, 0, 0, 24));

        // --- Drag de la fenêtre ---
        setOnMousePressed(e -> {
            if (stage != null) {
                dragOffsetX = e.getScreenX() - stage.getX();
                dragOffsetY = e.getScreenY() - stage.getY();
            }
        });
        setOnMouseDragged(e -> {
            if (stage != null && !stage.isMaximized()) {
                stage.setX(e.getScreenX() - dragOffsetX);
                stage.setY(e.getScreenY() - dragOffsetY);
            }
        });

        Label logo = new Label("📁 FileTools");
        logo.getStyleClass().add("header-logo");

        TextField search = new TextField();
        search.setPromptText("Rechercher un fichier, un module…");
        search.getStyleClass().add("header-search");
        search.setMaxWidth(480);
        HBox.setHgrow(search, Priority.ALWAYS);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label notif = new Label("🔔");
        notif.getStyleClass().add("header-icon-btn");

        Label avatar = new Label("R");
        avatar.getStyleClass().add("header-avatar");

        Label user = new Label("Rommel");
        user.getStyleClass().add("header-profile-name");

        HBox profile = new HBox(8, avatar, user);
        profile.setAlignment(Pos.CENTER_LEFT);
        profile.getStyleClass().add("header-profile");

        // --- Boutons fenêtre ---
        Button minimize = createWindowButton("—", "window-btn-minimize");
        Button maximize = createWindowButton("□", "window-btn-maximize");
        Button close = createWindowButton("✕", "window-btn-close");

        if (stage != null) {
            minimize.setOnAction(e -> stage.setIconified(true));
            maximize.setOnAction(e -> stage.setMaximized(!stage.isMaximized()));
            close.setOnAction(e -> stage.close());
            // Double-clic sur le header = toggle maximize
            setOnMouseClicked(e -> {
                if (e.getClickCount() == 2) {
                    stage.setMaximized(!stage.isMaximized());
                }
            });
        }

        HBox windowControls = new HBox(minimize, maximize, close);
        windowControls.setAlignment(Pos.CENTER_RIGHT);
        windowControls.getStyleClass().add("window-controls");

        getChildren().addAll(logo, search, spacer, notif, profile, windowControls);
    }

    private Button createWindowButton(String label, String styleClass) {
        Button b = new Button(label);
        b.getStyleClass().addAll("window-btn", styleClass);
        return b;
    }
}