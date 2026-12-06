package com.filetools.ui.component;

import com.filetools.ui.navigation.NavigationItem;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class SidebarView extends VBox {

    private final ToggleGroup group = new ToggleGroup();
    private final Map<NavigationItem, ToggleButton> buttons = new EnumMap<>(NavigationItem.class);
    private final Consumer<NavigationItem> onNavigate;

    public SidebarView(Consumer<NavigationItem> onNavigate) {
        this.onNavigate = onNavigate;
        getStyleClass().add("sidebar-nav");
        setPadding(new Insets(24, 12, 24, 12));
        setSpacing(24);
        setPrefWidth(260);

        buildSection("GÉNÉRAL",
                NavigationItem.DASHBOARD, NavigationItem.HISTORY, NavigationItem.SETTINGS);
        buildSection("TRAITEMENT",
                NavigationItem.CONVERSION, NavigationItem.PDF, NavigationItem.IMAGE,
                NavigationItem.FOLDER, NavigationItem.VAULT, NavigationItem.AI);
        buildSection("RÉSEAU", NavigationItem.SHARE);

        setActive(NavigationItem.DASHBOARD);
    }

    private void buildSection(String title, NavigationItem... items) {
        Label sectionLabel = new Label(title);
        sectionLabel.getStyleClass().add("sidebar-section-label");

        VBox menu = new VBox(2);
        menu.getStyleClass().add("sidebar-menu");

        for (NavigationItem item : items) {
            ToggleButton btn = new ToggleButton(item.label());
            btn.getStyleClass().add("sidebar-link");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setToggleGroup(group);
            btn.setOnAction(e -> {
                if (btn.isSelected() && onNavigate != null) {
                    onNavigate.accept(item);
                }
            });
            buttons.put(item, btn);
            menu.getChildren().add(btn);
        }

        VBox section = new VBox(4, sectionLabel, menu);
        section.getStyleClass().add("sidebar-section");
        getChildren().add(section);
    }

    /** Sélectionne visuellement un item (utilisé quand on navigue depuis une carte). */
    public void setActive(NavigationItem item) {
        ToggleButton btn = buttons.get(item);
        if (btn != null) {
            btn.setSelected(true);
        }
    }
}