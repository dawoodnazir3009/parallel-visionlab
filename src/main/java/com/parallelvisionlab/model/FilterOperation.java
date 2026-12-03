package com.parallelvisionlab.model;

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

    @Override
    public String toString() {
        return label;
    }
}