package com.parallelvisionlab.ui;

import com.parallelvisionlab.benchmark.*;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Locale;
import java.util.function.Function;

/** Real measurements over the image and filter selected in Image Workspace. */
final class MeasuredBenchmarkView extends VBox implements AutoCloseable {

    MeasuredBenchmarkView() {
        super(14);
    }

    @Override
    public void close() {
    }
}
