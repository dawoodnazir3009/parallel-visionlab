package com.parallelvisionlab;

import com.parallelvisionlab.engine.*;
import com.parallelvisionlab.model.*;
import com.parallelvisionlab.service.*;

import java.nio.file.*;
import java.time.Duration;

public final class VisionLabLauncher {

    private VisionLabLauncher() {
    }

    public static void main(String[] args) throws Exception {
        CpuLimits.applyProcessLimit();

        if (args.length > 0 && args[0].equals("--self-test")) {
            selfTest(true);
            return;
        }

        if (args.length > 0 && args[0].equals("--self-test-cpu")) {
            selfTest(false);
            return;
        }

        if (args.length > 1 && args[0].equals("--benchmark-demo")) {
            benchmarkDemo(Path.of(args[1]));
            return;
        }

        javafx.application.Application.launch(
                VisionLabApplication.class,
                args
        );
    }

    private static void selfTest(boolean includeGpu) throws Exception {
        int width = 19;
        int height = 23;
        int[] pixels = new int[width * height];

        java.util.Random random = new java.util.Random(19);

        for (int i = 0; i < pixels.length; i++) {
            int red = random.nextInt(256);
            int green = random.nextInt(256);
            int blue = random.nextInt(256);

            pixels[i] = (255 << 24)
                    | (red << 16)
                    | (green << 8)
                    | blue;
        }

        PixelImage image = new PixelImage(width, height, pixels);
        SequentialProcessor reference = new SequentialProcessor();

        for (ExecutionBackend backend : ExecutionBackend.values()) {
            if (backend == ExecutionBackend.GPU) {
                continue;
            }

            ProcessingEngines.create(backend);
        }

        for (FilterOperation operation : FilterOperation.values()) {
            reference.process(image, operation, 1, 1.2);
        }

        if (includeGpu && CudaProcessor.available()) {
            CudaProcessor cuda = new CudaProcessor();

            cuda.process(
                    image,
                    FilterOperation.GAUSSIAN,
                    2,
                    1.2,
                    true,
                    Duration.ofSeconds(60)
            );

            cuda.process(
                    image,
                    FilterOperation.GAUSSIAN,
                    2,
                    1.2,
                    false,
                    Duration.ofSeconds(60)
            );
        }

        Path temporaryFile = Files.createTempFile(
                "visionlab-self-test",
                ".png"
        );

        try {
            PngExporter.export(image, temporaryFile);

            java.awt.image.BufferedImage exported =
                    javax.imageio.ImageIO.read(temporaryFile.toFile());

            if (exported == null
                    || exported.getWidth() != width
                    || exported.getHeight() != height) {
                throw new IllegalStateException(
                        "PNG export verification failed."
                );
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }

        System.out.println("Self-test completed successfully.");
    }

    private static void benchmarkDemo(Path output) throws Exception {
        int width = 512;
        int height = 512;
        int[] pixels = new int[width * height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = (x * 255) / width;
                int green = (y * 255) / height;
                int blue = ((x + y) * 255) / (width + height);

                pixels[y * width + x] = (255 << 24)
                        | (red << 16)
                        | (green << 8)
                        | blue;
            }
        }

        PixelImage image = new PixelImage(width, height, pixels);

        BenchmarkRunner runner =
                new BenchmarkRunner(CudaProcessor.available());

        BenchmarkRun run = runner.run(
                "synthetic-gradient-512x512",
                image,
                FilterOperation.GAUSSIAN,
                2,
                1.2,
                new BenchmarkConfig(
                        3,
                        5,
                        ProcessingEngines.automaticWorkers(),
                        32
                )
        );

        Files.writeString(
                output,
                BenchmarkCsv.encode(java.util.List.of(run))
        );

        System.out.println("Benchmark CSV saved to: " + output);

        for (var measurement : run.measurements()) {
            System.out.printf(
                    java.util.Locale.ROOT,
                    "%s: %.3f ms median, speedup %.3fx, kernel %.3f ms%n",
                    measurement.backend(),
                    measurement.medianMs(),
                    measurement.speedup(),
                    measurement.kernelMs()
            );
        }
    }
}





