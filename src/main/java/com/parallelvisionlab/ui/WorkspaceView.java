
package com.parallelvisionlab.ui;

import com.parallelvisionlab.model.*;
import com.parallelvisionlab.service.*;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.lang.classfile.Label;
import java.util.function.Consumer;

final class WorkspaceView extends BorderPane implements AutoCloseable {

    private final ImageLoader loader = new ImageLoader();
    private final LabSession session;
    private final ImageView preview = new ImageView();
    private final Label details = new Label("No image selected");
    private final Label status = new Label("Ready. Open an image to get started.");
    private final Button open = new Button("Choose Image");
    private final Button clear = new Button("Clear");
    private final Label empty = new Label("Your image will appear here\nPNG, JPEG, BMP or GIF");
    private final Stage owner;
    private final Button process = new Button("Apply Filter");
    private final Button cancel = new Button("Cancel");
    private final ComboBox<FilterOperation> operation = new ComboBox<>();
    private final ComboBox<ExecutionBackend> backend = new ComboBox<>();
    private final ComboBox<String> threads = choice("Automatic", "1", "2", "4", "8", "16");
    private final ProcessingEngines engines = new ProcessingEngines();
    private Task<?> activeTask;
    private boolean closed;
    private final Spinner<Integer> radius = new Spinner<>(1, 7, 2);
    private final Spinner<Integer> threshold = new Spinner<>(1, 2048, 32);
    private final Spinner<Double> sigma = new Spinner<>(0.1, 10.0, 1.2, 0.1);
    private final ProgressIndicator activity = new ProgressIndicator();
    private final Button save = new Button("Save PNG");
    private final ImageView outputPreview = new ImageView();
    private final Label outputEmpty = UiCards.label("Processed image appears here", "muted");
    private PixelImage source;
    private PixelImage result;
    private String sourceName = "image";
    private FilterOperation resultOperation;
    private boolean busy;
    private boolean cancellable;

    public WorkspaceView(Stage owner) {
        this(owner, new LabSession());
    }

    WorkspaceView(Stage owner, LabSession session) {
        this.owner = owner;
        this.session = session;
        session.busy.addListener((observable, before, after) -> updateBusy(after));

        getStyleClass().add("workspace");
        clear.setDisable(true);
        open.getStyleClass().add("primary");
        preview.setPreserveRatio(true);
        preview.setSmooth(true);
        preview.setAccessibleText("Selected input image preview");
        empty.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        empty.getStyleClass().add("muted");
        ImagePreviewPane canvas = new ImagePreviewPane(preview, empty);
        details.setWrapText(true);
        status.getStyleClass().add("muted");
        status.setWrapText(true);
        HBox actions = new HBox(10, open, clear);
        VBox input = UiCards.panel("Input image", canvas, details, actions, status);
        operation.getItems().setAll(FilterOperation.values());
        operation.setValue(FilterOperation.GRAYSCALE);
        operation.setMaxWidth(Double.MAX_VALUE);
        operation.setId("filter-operation");
        radius.setId("gaussian-radius");
        threshold.setId("forkjoin-threshold");
        threshold.setMaxWidth(Double.MAX_VALUE);
        sigma.setId("gaussian-sigma");
        radius.setMaxWidth(Double.MAX_VALUE);
        sigma.setMaxWidth(Double.MAX_VALUE);
        backend.getItems().setAll(ProcessingEngines.availableBackends());
        backend.setValue(ExecutionBackend.SEQUENTIAL);
        backend.setMaxWidth(Double.MAX_VALUE);
        backend.setId("execution-backend");
        threads.setId("worker-threads");
        threads.setDisable(true);
        process.getStyleClass().add("primary");
        process.setDisable(true);
        process.setTooltip(new Tooltip("Apply the selected filter and backend to the original image."));
        activity.setPrefSize(22, 22);
        activity.setMaxSize(22, 22);
        activity.setAccessibleText("Image operation in progress");
        activity.setVisible(false);
        activity.setManaged(false);
        cancel.setDisable(true);
        cancel.setOnAction(event -> {
            if (activeTask != null) {
                cancel.setDisable(true);
                status.setText("Cancelling processing...");
                activeTask.cancel(true);
            }
        });

        VBox configuration = UiCards.panel(
                "Processing configuration",
                UiCards.columns(
                        field("Image operation", operation),
                        field("Execution backend", backend),
                        field("CPU workers", threads)
                ),
                UiCards.columns(
                        field("Fork/Join leaf rows", threshold),
                        field("Gaussian radius", radius),
                        field("Gaussian sigma", sigma)
                ),
                new HBox(12, process, cancel, activity),
                UiCards.label(
                        "All three Java CPU backends support every filter. CUDA backends appear when the native executable is built and require an NVIDIA driver.",
                        "sample-notice"
                )
        );

        configuration.setId("workspace-configuration");
        save.setDisable(true);
        outputPreview.setPreserveRatio(true);
        outputPreview.setAccessibleText("Processed filter output preview");
        ImagePreviewPane outputCanvas = new ImagePreviewPane(outputPreview, outputEmpty);
        VBox output = UiCards.panel("Processed output", outputCanvas, save);
        setCenter(new VBox(12, configuration, UiCards.columns(input, output)));

        open.setOnAction(event -> chooseImage());
        process.setOnAction(event -> processImage());
        save.setOnAction(event -> saveResult());

        operation.valueProperty().addListener((observable, before, after) -> configurationChanged());
        radius.valueProperty().addListener((observable, before, after) -> configurationChanged());
        sigma.valueProperty().addListener((observable, before, after) -> configurationChanged());
        backend.valueProperty().addListener((observable, before, after) -> configurationChanged());
        threads.valueProperty().addListener((observable, before, after) -> configurationChanged());
        threshold.valueProperty().addListener((observable, before, after) -> configurationChanged());

        updateParameterControls();

        clear.setOnAction(event -> {
            engines.releaseCudaResources();
            preview.setImage(null);
            source = null;
            session.input.set(null);
            resetOutput();
            empty.setVisible(true);
            details.setText("No image selected");
            status.setText("Ready. Open an image to get started.");
            clear.setDisable(true);
            process.setDisable(true);
        });
    }

    private static ComboBox<String> choice(String... values) {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().setAll(values);
        box.setValue(values[0]);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private static VBox field(String title, javafx.scene.Node control) {
        Label label = new Label(title);
        label.getStyleClass().add("field-label");
        return new VBox(6, label, control);
    }

    private File chooseImageFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose an image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image files", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif"
                )
        );
        return chooser.showOpenDialog(owner);
    }

    private void chooseImage() {
        File file = chooseImageFile();
        if (file == null) {
            return;
        }

        status.setText("Loading image...");

        Task<LoadedImage> task = new Task<>() {
            @Override
            protected LoadedImage call() throws Exception {
                PixelImage pixels = loader.load(file.toPath());
                Image image = loader.preview(file.toPath());
                return new LoadedImage(image, pixels);
            }
        };

        runTask(task, loaded -> {
            source = loaded.pixels();
            sourceName = file.getName();
            preview.setImage(loaded.preview());
            session.input.set(source);
            empty.setVisible(false);
            details.setText(source.width() + " × " + source.height() + " pixels");
            status.setText("Image loaded successfully.");
            clear.setDisable(false);
            process.setDisable(false);
            resetOutput();
        });
    }

    private void processImage() {
        if (source == null || busy) {
            return;
        }

        ProcessingRequest request = session.request.get();
        ExecutionBackend selectedBackend = backend.getValue();
        int workers = threads.getValue().equals("Automatic")
                ? Runtime.getRuntime().availableProcessors()
                : Integer.parseInt(threads.getValue());

        String description = selectedBackend + " processing";
        status.setText("Processing image using " + description + "...");

        PixelImage input = source;

        Task<ProcessedImage> task = new Task<>() {
            @Override
            protected ProcessedImage call() throws Exception {
                long start = System.nanoTime();
                ImageProcessor processor = engines.processor(selectedBackend, workers, threshold.getValue());
                PixelImage output = processor.process(input, request);
                ImageValidation.validate(output);
                PixelImage reference = new SequentialProcessor().process(input, request);
                ImageValidation.validate(reference);
                long elapsed = System.nanoTime() - start;
                Image image = loader.preview(output);
                return new ProcessedImage(output, image, elapsed);
            }
        };

        runTask(task, processed -> {
            result = processed.pixels();
            resultOperation = request.operation();
            outputPreview.setImage(processed.preview());
            outputEmpty.setVisible(false);
            save.setDisable(false);
            status.setText("Processing completed in " + processed.nanoseconds() / 1_000_000 + " ms.");
        }, true);
    }

    private void saveResult() {
        if (result == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save processed image");
        chooser.setInitialFileName(sourceName.replaceFirst("\\.[^.]+$", "") + "-processed.png");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PNG image", "*.png")
        );

        File file = chooser.showSaveDialog(owner);
        if (file == null) {
            return;
        }

        PixelImage output = result;
        status.setText("Saving PNG...");

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                new PngExporter().save(output, file.toPath());
                return null;
            }
        };

        runTask(task, ignored ->
                status.setText("Full-resolution PNG saved to " + file.getAbsolutePath()));
    }

    private void resetOutput() {
        engines.clearCudaResults();
        result = null;
        resultOperation = null;
        outputPreview.setImage(null);
        outputEmpty.setVisible(true);
        save.setDisable(true);
    }

    private void setBusy(boolean busy) {
        session.busy.set(busy);
        updateBusy(busy);
    }

    private void updateBusy(boolean busy) {
        this.busy = busy;
        cancel.setDisable(!busy || activeTask == null || !cancellable);
        activity.setVisible(busy);
        activity.setManaged(busy);
        operation.setDisable(busy);
        backend.setDisable(busy);
        updateParameterControls();
        open.setDisable(busy);
        clear.setDisable(busy || source == null);
        process.setDisable(busy || source == null);
        save.setDisable(busy || result == null);
    }

    private void updateParameterControls() {
        threads.setDisable(busy || backend.getValue() == ExecutionBackend.SEQUENTIAL || backend.getValue().gpu());
        threshold.setDisable(busy || backend.getValue() != ExecutionBackend.FORK_JOIN);

        boolean unavailable = busy || operation.getValue() != FilterOperation.GAUSSIAN;
        radius.setDisable(unavailable);
        sigma.setDisable(unavailable);
    }

    private void configurationChanged() {
        session.request.set(new ProcessingRequest(operation.getValue(), radius.getValue(), sigma.getValue()));
        resetOutput();
        updateParameterControls();

        if (source != null) {
            status.setText("Configuration changed. Apply Filter to generate a new result from the original.");
        }
    }

private <T> void runTask(Task<T> task, Consumer<T> success) {
    runTask(task, success, false);
}

private <T> void runTask(Task<T> task, Consumer<T> success, boolean cancellable) {
    if (closed) {
        return;
    }

    this.cancellable = cancellable;
    activeTask = task;
    setBusy(true);

    task.setOnSucceeded(event -> {
        activeTask = null;
        if (closed) {
            return;
        }
        try {
            success.accept(task.getValue());
        } finally {
            setBusy(false);
        }
    });

    task.setOnFailed(event -> {
        activeTask = null;
        if (closed) {
            return;
        }

        setBusy(false);
        status.setText("Operation failed. Your previous image and result are preserved.");

        Alert alert = new Alert(Alert.AlertType.ERROR, task.getException().getMessage());
        alert.initOwner(owner);
        alert.setTitle("Image operation failed");
        alert.setHeaderText("The operation could not be completed.");
        alert.showAndWait();
    });

    Thread worker = new Thread(() -> {
        try {
            task.run();
        } finally {
            if (task.isCancelled()) {
                javafx.application.Platform.runLater(() -> {
                    if (!closed && activeTask == task) {
                        activeTask = null;
                        setBusy(false);
                        status.setText("Processing cancelled. Previous input/result preserved.");
                    }
                });
            }
        }
    }, "visionlab-image-task");

    worker.setDaemon(true);
    worker.start();
}

@Override
public void close() {
    closed = true;

    if (activeTask != null) {
        activeTask.cancel(true);
    }

    engines.close();
}

private record LoadedImage(Image preview, PixelImage pixels) { }

private record ProcessedImage(PixelImage pixels, Image preview, long nanoseconds) { }

}



