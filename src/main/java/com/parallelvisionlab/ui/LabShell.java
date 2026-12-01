
package com.parallelvisionlab.ui;

import java.util.EnumMap;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Persistent page instances retain loaded images and local selections
 * during navigation.
 */
public final class LabShell extends BorderPane implements AutoCloseable {

    private final EnumMap<LabPage, Node> pages = new EnumMap<>(LabPage.class);
    private final EnumMap<LabPage, Button> links = new EnumMap<>(LabPage.class);

    private final Label title = UiCards.label("", "page-title");
    private final Label subtitle = UiCards.label("", "muted");

    private final VBox content = new VBox(14);
    private final ScrollPane scroll = new ScrollPane(content);

    private final LabSession session;

    /**
     * Creates a lab shell with a new session.
     */
    public LabShell(Stage owner) {
        this(owner, new LabSession());
    }

    /**
     * Creates a lab shell using the supplied session.
     */
    LabShell(Stage owner, LabSession session) {
        this.session = session;

        // Create the sidebar.
        VBox sidebar = new VBox(7);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(246);
        sidebar.setMinWidth(246);

        // Create the application branding.
        Label mark = UiCards.label("◈", "brand-mark");

        HBox brand = new HBox(
                9,
                mark,
                UiCards.label("Parallel VisionLab", "brand")
        );

        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 0, 18, 0));

        sidebar.getChildren().add(brand);
    }
}

