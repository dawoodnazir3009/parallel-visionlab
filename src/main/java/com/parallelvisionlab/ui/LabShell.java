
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

    // Page navigation and UI state.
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

        // Build the sidebar and application branding.
        VBox sidebar = new VBox(7);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(246);
        sidebar.setMinWidth(246);

        Label mark = UiCards.label("◈", "brand-mark");

        HBox brand = new HBox(
                9,
                mark,
                UiCards.label("Parallel VisionLab", "brand")
        );

        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 0, 18, 0));

        sidebar.getChildren().add(brand);

        String previousGroup = "";

        for (LabPage page : LabPage.values()) {

            if (!previousGroup.equals(page.group)) {
                Label group = UiCards.label(page.group, "nav-section");
                group.setMaxWidth(Double.MAX_VALUE);
                sidebar.getChildren().add(group);

                previousGroup = page.group;
            }

            Button link = new Button(page.title);
            link.getStyleClass().add("nav-button");
            link.setGraphic(NavigationIcon.create(page));
            link.setGraphicTextGap(10);
            link.setMaxWidth(Double.MAX_VALUE);
            link.setOnAction(event -> navigate(page));

            links.put(page, link);
            sidebar.getChildren().add(link);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                spacer,
                UiCards.label(
                        "3 CPU + optional CUDA backends\n"
                                + "v0.3 · JavaFX desktop\n"
                                + "Validated measured benchmarks",
                        "sidebar-footer"
                )
        );

        setLeft(sidebar);

        // Configure the main content area.
        content.setPadding(new Insets(18));

        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");

        setCenter(scroll);

        // Register all application pages for navigation.
        pages.put(LabPage.WORKSPACE, new WorkspaceView(owner, session));
        pages.put(LabPage.BENCHMARK, new MeasuredBenchmarkView(session));
        pages.put(LabPage.MONITOR, new MonitorView());
        pages.put(LabPage.HISTORY, new HistoryView(owner, session));
        pages.put(LabPage.SETTINGS, new SettingsView(session));
        pages.put(LabPage.OVERVIEW, new OverviewView(this::navigate, session));

        navigate(LabPage.OVERVIEW);
    }

    /**
     * Changes the currently displayed page.
     */
    private void navigate(LabPage page) {

        title.setText(page.title);
        subtitle.setText(page.subtitle);

        Label badge = UiCards.label("LAB READY", "status-pill");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Build the header displayed above the selected page.
        HBox header = new HBox(
                12,
                new VBox(6, title, subtitle),
                spacer,
                badge
        );

        header.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().setAll(header, pages.get(page));

        // Highlight the selected page in the sidebar.
        links.forEach((key, button) -> {
            button.getStyleClass().remove("active");

            if (key == page) {
                button.getStyleClass().add("active");
            }
        });

        // Return the content area to the top after navigation.
        scroll.setVvalue(0);
    }

    /**
     * Releases resources owned by the lab pages when the shell closes.
     */
    @Override
    public void close() {
        // Close each page that owns resources or background activity.
        ((WorkspaceView) pages.get(LabPage.WORKSPACE)).close();
        ((MeasuredBenchmarkView) pages.get(LabPage.BENCHMARK)).close();
        ((HistoryView) pages.get(LabPage.HISTORY)).close();
        ((MonitorView) pages.get(LabPage.MONITOR)).close();
    }
}



