package com.filetools.ui.controller;

import com.filetools.ui.component.HeaderView;
import com.filetools.ui.component.PageHeader;
import com.filetools.ui.component.SidebarView;
import com.filetools.ui.navigation.NavigationItem;
import com.filetools.ui.view.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainController {

    @FXML
    private BorderPane root;

    private Stage stage;
    private SidebarView sidebar;
    private StackPane appRoot;

    public void setStage(Stage stage) {
        this.stage = stage;
        if (root != null) {
            root.setTop(new HeaderView(stage));
        }
    }

    @FXML
    public void initialize() {
        if (root.getScene() != null && root.getScene().getRoot() instanceof StackPane sp) {
            appRoot = sp;
        }

        root.setTop(new HeaderView(null));
        sidebar = new SidebarView(this::onNavigate);
        root.setLeft(sidebar);
        root.setCenter(new DashboardPage(this::onNavigate));
    }

    private void onNavigate(NavigationItem item) {
        switch (item) {
            case DASHBOARD  -> root.setCenter(new DashboardPage(this::onNavigate));
            case CONVERSION -> root.setCenter(new ConversionsPage(appRoot));
            case PDF        -> root.setCenter(new DocumentsPage(appRoot));
            case IMAGE      -> root.setCenter(new ImagesPage());
            case FOLDER     -> root.setCenter(new FoldersPage());
            case HISTORY    -> root.setCenter(new HistoryPage(appRoot)); // <--- CORRECTION ICI
            case VAULT      -> root.setCenter(new VaultPage());
            case AI         -> root.setCenter(new AiPage());
            case SHARE      -> root.setCenter(new SharePage());
            case SETTINGS   -> root.setCenter(new SettingsPage());
            default         -> root.setCenter(placeholder(item));
        }
        if (sidebar != null) {
            sidebar.setActive(item);
        }
    }

    private VBox placeholder(NavigationItem item) {
        VBox box = new VBox(12);
        box.setPadding(new Insets(32));
        box.getStyleClass().add("page-placeholder");
        box.getChildren().addAll(
                new PageHeader(item.label(),
                        "Ce module sera intÃ©grÃ© dans une prochaine Ã©tape."),
                new Label("(placeholder)")
        );
        return box;
    }
}