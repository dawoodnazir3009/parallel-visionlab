package com.parallelvisionlab.ui;

import com.parallelvisionlab.service.NvidiaTelemetry;
import com.parallelvisionlab.service.RuntimeSnapshot;

import java.util.Locale;
import java.util.concurrent.*;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.chart.*;
import javafx.scene.layout.VBox;

/** Live host measurements, independent of the benchmark's engine timing. */
final class BenchmarkUsageView extends VBox implements AutoCloseable {

    private final Label cpu = value("benchmark-live-cpu");
    private final Label heap = value("benchmark-live-heap");
    private final Label ram = value("benchmark-live-ram");
    private final Label gpu = value("benchmark-live-gpu");
    private final Label vram = value("benchmark-live-vram");

    private final XYChart.Series<Number, Number> cpuHistory = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> heapHistory = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> ramHistory = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> gpuHistory = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> vramHistory = new XYChart.Series<>();

    private final long started = System.nanoTime();

    private final ScheduledExecutorService sampler = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().daemon(true).name("visionlab-benchmark-telemetry").factory()
    );

    private ScheduledFuture<?> poll;

    private boolean closed;

    BenchmarkUsageView() {
        super(12);

        setId("benchmark-live-usage");

        sceneProperty().addListener((observable, before, after) -> {
            if (after == null) {
                stop();
            } else {
                start();
            }
        });
    }

    private LineChart<Number, Number> chart(
            XYChart.Series<Number, Number> history,
            String name
    ) {
        NumberAxis time = new NumberAxis();
        time.setForceZeroInRange(false);

        NumberAxis percent = new NumberAxis(0, 100, 25);

        for (NumberAxis axis : new NumberAxis[]{time, percent}) {
            axis.setTickLabelsVisible(false);
            axis.setTickMarkVisible(false);
            axis.setMinorTickVisible(false);
            axis.setOpacity(0);
        }

        LineChart<Number, Number> chart = new LineChart<>(time, percent);

        chart.setId("benchmark-history-" + name);
        chart.getData().add(history);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(false);
        chart.setHorizontalGridLinesVisible(false);
        chart.setVerticalGridLinesVisible(false);
        chart.setHorizontalZeroLineVisible(false);
        chart.setVerticalZeroLineVisible(false);
        chart.setMinSize(0, 60);
        chart.setPrefHeight(70);
        chart.setMaxHeight(70);
        chart.setAccessibleText(name + " live history, percent, latest 60 samples");

        return chart;
    }

    private void append(XYChart.Series<Number, Number> history, double percent) {
        // Unavailable readings are never plotted as zero.
        if (!Double.isFinite(percent)) {
            return;
        }

        double seconds = (System.nanoTime() - started) / 1_000_000_000.0;

        history.getData().add(new XYChart.Data<>(seconds, percent));

        if (history.getData().size() > 60) {
            history.getData().removeFirst();
        }
    }

    private static Label value(String id) {
        Label label = UiCards.label("Sampling…", "live-value");
        label.setId(id);
        return label;
    }

    private static String number(double value, String unit) {
        return Double.isFinite(value)
                ? String.format(Locale.ROOT, "%.0f%s", value, unit)
                : "Unavailable";
    }

    @Override
    public void close() {
    }
}