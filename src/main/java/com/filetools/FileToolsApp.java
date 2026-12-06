package com.filetools;

import com.filetools.app.AppContext;
import com.filetools.app.AppInitializer;
import com.filetools.util.LocaleManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class FileToolsApp extends Application {

    @Override
    public void init() {
        LocaleManager.initialize();
        AppInitializer.initialize();
        // Force l'initialisation des services au démarrage
        AppContext.get();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(FileToolsApp.class.getResource("/ui/MainView.fxml"));
        Parent content = loader.load();

        // Wrapper dans StackPane (pour les toasts)
        StackPane root = new StackPane(content);

        Object controller = loader.getController();
        if (controller instanceof com.filetools.ui.controller.MainController mc) {
            mc.setStage(primaryStage);
        }

        Scene scene = new Scene(root, 1280, 800);
        scene.setFill(Color.web("#f8fafc"));
        scene.getStylesheets().add(
                FileToolsApp.class.getResource("/ui/css/filetools.css").toExternalForm());

        primaryStage.initStyle(StageStyle.UNDECORATED);
        primaryStage.setTitle("FileTools — Gestionnaire universel de fichiers");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(700);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    @Override
    public void stop() {
        AppContext.get().shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}