package com.filetools.ui.component;

import javafx.scene.control.Label;

/**
 * Pastille de statut (success / warning / danger / info).
 * Reproduit .badge-* du design HTML.
 */
public class Badge extends Label {

    public enum Type { SUCCESS, WARNING, DANGER, INFO }

    public Badge(String text, Type type) {
        super(text);
        getStyleClass().add("badge");
        switch (type) {
            case SUCCESS -> getStyleClass().add("badge-success");
            case WARNING -> getStyleClass().add("badge-warning");
            case DANGER  -> getStyleClass().add("badge-danger");
            case INFO    -> getStyleClass().add("badge-info");
        }
    }

    public static Badge success(String text) { return new Badge(text, Type.SUCCESS); }
    public static Badge warning(String text) { return new Badge(text, Type.WARNING); }
    public static Badge danger(String text)  { return new Badge(text, Type.DANGER); }
    public static Badge info(String text)    { return new Badge(text, Type.INFO); }
}