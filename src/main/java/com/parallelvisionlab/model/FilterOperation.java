package com.parallelvisionlab.model;

import java.util.Locale;

public enum FilterOperation {
    GRAYSCALE("Grayscale", "grayscale"),
    GAUSSIAN("Gaussian Blur", "gaussian"),
    SOBEL("Sobel Edge Detection", "sobel"),
    SHARPEN("Sharpen Convolution", "sharpen");

    private final String label;
    private final String fileSuffix;

    FilterOperation(String label) {
        this.label = label;
        this.fileSuffix = name().toLowerCase(Locale.ROOT);
    }

    FilterOperation(String label, String fileSuffix) {
        this.label = label;
        this.fileSuffix = fileSuffix;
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