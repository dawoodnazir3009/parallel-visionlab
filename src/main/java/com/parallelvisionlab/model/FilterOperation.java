package com.parallelvisionlab.model;

import java.util.Locale;

public enum FilterOperation {
    GRAYSCALE("Grayscale"),
    GAUSSIAN("Gaussian Blur"),
    SOBEL("Sobel Edge Detection"),
    SHARPEN("Sharpen Convolution");

    private final String label;

    FilterOperation(String label) {
        this.label = label;
    }

    public String displayLabel() {
        return label;
    }

    public String fileSuffix() {
        return name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return label;
    }
}