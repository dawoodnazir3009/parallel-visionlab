
package com.parallelvisionlab.ui;

import java.util.function.Consumer;

import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

final class OverviewView extends VBox {

    OverviewView(Consumer<LabPage> navigate, LabSession session) {

        super(14);

        Button workspace = new Button("Open Image Workspace →");
        workspace.getStyleClass().add("primary");
        workspace.setOnAction(event -> navigate.accept(LabPage.WORKSPACE));

        Button benchmark = new Button("View Benchmark Lab →");
        benchmark.setOnAction(event -> navigate.accept(LabPage.BENCHMARK));

        Button monitor = new Button("Open Live Monitor →");
        monitor.setOnAction(event -> navigate.accept(LabPage.MONITOR));

        VBox measured = new VBox(12);

        Runnable refresh = () -> {
            measured.getChildren().clear();

            if (session.history.isEmpty()) {
                measured.getChildren().add(
                        UiCards.empty(
                                "No measured experiments yet",
                                "Run a CPU comparison in Benchmark Lab."
                        )
                );
                return;
            }

            var run = session.history.getFirst();

            double largest = run.measurements().stream()
                    .mapToDouble(com.parallelvisionlab.benchmark.BenchmarkRun.Measurement::medianMs)
                    .max()
                    .orElse(1);

            for (var result : run.measurements()) {

                var bar = new javafx.scene.control.ProgressBar(
                        result.medianMs() / largest
                );
                bar.setMaxWidth(Double.MAX_VALUE);

                measured.getChildren().add(
                        new VBox(
                                6,
                                UiCards.label(
                                        result.backend() + " · " +
                                                String.format(java.util.Locale.ROOT, "%.3f ms", result.medianMs()),
                                        "chart-label"
                                ),
                                bar
                        )
                );

            }
        };

        session.history.addListener(
                (javafx.collections.ListChangeListener<com.parallelvisionlab.benchmark.BenchmarkRun>)
                        change -> refresh.run()
        );

        refresh.run();

    }

}






