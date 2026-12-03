package com.parallelvisionlab.model;

import java.util.Locale;

public enum FilterOperation {
    GRAYSCALE("Grayscale"),
    GAUSSIAN("Gaussian Blur"),
    SOBEL("Sobel Edge Detection"),
    SHARPEN("Sharpen Convolution");

    private final String label;
    private final String fileSuffix;

    FilterOperation(String label) {
        this.label = label;
        this.fileSuffix = name().toLowerCase(Locale.ROOT);
    }

    public String displayLabel() {
        return label;
    }

    public String fileSuffix() {
        return fileSuffix;
    }

    @Override
    public String toString() {
        return label;
    }
}