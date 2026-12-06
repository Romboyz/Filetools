package com.filetools.ui.component;

import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

import java.util.List;
import java.util.function.Function;

/**
 * Tableau stylé réutilisable.
 * Wrapper TableView avec colonnes typées.
 */
public class DataTable<T> extends TableView<T> {

    public DataTable() {
        getStyleClass().add("data-table");
        setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setPrefHeight(300);
        setMinHeight(200);
    }

    /** Ajoute une colonne qui extrait sa valeur via une fonction. */
    public void addColumn(String header, Function<T, String> extractor) {
        TableColumn<T, String> column = new TableColumn<>(header);
        column.setCellValueFactory(cellData ->
                new SimpleStringProperty(extractor.apply(cellData.getValue())));
        getColumns().add(column);
    }

    /** Remplit le tableau avec les données. */
    public void setData(List<T> items) {
        setItems(FXCollections.observableArrayList(items));
    }
}