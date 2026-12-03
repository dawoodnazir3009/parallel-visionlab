package com.parallelvisionlab.model;

public enum FilterOperation {
    GRAYSCALE,
    GAUSSIAN,
    SOBEL,
    SHARPEN;

    public String displayLabel() {
        return switch (this) {
            case GRAYSCALE -> "Grayscale";
            case GAUSSIAN -> "Gaussian Blur";
            case SOBEL -> "Sobel Edge Detection";
            case SHARPEN -> "Sharpen Convolution";
        };
    }
}