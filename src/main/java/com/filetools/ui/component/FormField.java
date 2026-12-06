package com.filetools.ui.component;

import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;

/**
 * Champ de formulaire : label + input.
 * Reproduit .form-group / .form-label / .form-input du design HTML.
 */
public class FormField extends VBox {

    public FormField(String label, TextField input) {
        setSpacing(6);
        Label l = new Label(label);
        l.getStyleClass().add("form-label");
        input.getStyleClass().add("form-input");
        input.setMaxWidth(Double.MAX_VALUE);
        getChildren().addAll(l, input);
    }

    public FormField(String label, PasswordField input) {
        setSpacing(6);
        Label l = new Label(label);
        l.getStyleClass().add("form-label");
        input.getStyleClass().add("form-input");
        input.setMaxWidth(Double.MAX_VALUE);
        getChildren().addAll(l, input);
    }

    public FormField(String label, ComboBox<String> select) {
        setSpacing(6);
        Label l = new Label(label);
        l.getStyleClass().add("form-label");
        select.getStyleClass().add("form-select");
        select.setMaxWidth(Double.MAX_VALUE);
        getChildren().addAll(l, select);
    }
}