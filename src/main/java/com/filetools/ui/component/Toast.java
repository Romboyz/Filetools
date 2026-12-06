package com.filetools.ui.component;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Notification éphémère affichée en bas à droite de la fenêtre.
 * Succès : bordure verte. Échec : bordure rouge. Disparaît après 4 s.
 */
public class Toast {

    public enum Type { SUCCESS, DANGER, INFO }

    /** Affiche un toast dans le StackPane racine (généralement le root de la scène). */
    public static void show(StackPane root, String message, Type type) {
        if (root == null) return;

        Label icon = new Label(switch (type) {
            case SUCCESS -> "✓";
            case DANGER  -> "✗";
            case INFO    -> "ℹ";
        });
        icon.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label text = new Label(message);
        text.setWrapText(true);
        text.setMaxWidth(320);

        HBox toast = new HBox(12, icon, text);
        toast.setAlignment(Pos.CENTER_LEFT);
        toast.setPadding(new Insets(12, 16, 12, 16));
        toast.setMaxWidth(360);
        toast.setMaxHeight(80);

        String color = switch (type) {
            case SUCCESS -> "#10b981";
            case DANGER  -> "#ef4444";
            case INFO    -> "#3b82f6";
        };

        toast.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 8px;" +
                "-fx-border-color: #e2e8f0 #e2e8f0 #e2e8f0 " + color + ";" +
                "-fx-border-width: 1 1 1 4;" +
                "-fx-border-radius: 8px;" +
                "-fx-effect: dropshadow(gaussian, rgba(15,23,42,0.12), 10, 0, 0, 4);");

        StackPane.setAlignment(toast, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(toast, new Insets(0, 24, 24, 0));

        root.getChildren().add(toast);

        // Animation : fade in → pause 4 s → fade out → remove
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), toast);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pause = new PauseTransition(Duration.seconds(4));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), toast);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);

        SequentialTransition seq = new SequentialTransition(fadeIn, pause, fadeOut);
        seq.setOnFinished(e -> root.getChildren().remove(toast));
        seq.play();
    }
}