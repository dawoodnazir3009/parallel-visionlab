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
}
