package com.parallelvisionlab.model;

public enum FilterOperation {
    GRAYSCALE,
    GAUSSIAN,
    SOBEL,
    SHARPEN;

    private final String label;

    FilterOperation() {
        this.label = switch (name()) {
            case "GRAYSCALE" -> "Grayscale";
            case "GAUSSIAN" -> "Gaussian Blur";
            case "SOBEL" -> "Sobel Edge Detection";
            case "SHARPEN" -> "Sharpen Convolution";
            default -> name();
        };
    }

    public String displayLabel() {
        return label;
    }
}