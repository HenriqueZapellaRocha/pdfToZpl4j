package pdftozpl4j.threshold;

import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.image.BinaryImage;
import java.awt.image.BufferedImage;
import java.util.Objects;

public final class GlobalThresholdBinarizer implements ImageBinarizer {

    private final int threshold;
    private final DitheringKind ditheringKind;

    public GlobalThresholdBinarizer(int threshold) {
        this(threshold, DitheringKind.NONE);
    }

    public GlobalThresholdBinarizer(int threshold, DitheringKind ditheringKind) {
        if (threshold < 0 || threshold > 255) {
            throw new IllegalArgumentException("threshold must be between 0 and 255");
        }
        this.threshold = threshold;
        this.ditheringKind = Objects.requireNonNull(ditheringKind, "ditheringKind cannot be null");
    }

    @Override
    public BinaryImage binarize(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int bytesPerRow = (width + 7) / 8;
        byte[] packed = new byte[bytesPerRow * height];
        double[][] grayscale = createGrayscaleBuffer(image, width, height);
        int[][] alpha = createAlphaBuffer(image, width, height);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                double oldPixel = grayscale[y][x];
                boolean black = alpha[y][x] >= 128 && oldPixel <= threshold;

                if (black) {
                    int index = (y * bytesPerRow) + (x / 8);
                    int bit = 7 - (x % 8);
                    packed[index] = (byte) (packed[index] | (1 << bit));
                }

                if (ditheringKind != DitheringKind.NONE && alpha[y][x] >= 128) {
                    double newPixel = black ? 0.0d : 255.0d;
                    double error = oldPixel - newPixel;
                    diffuseError(grayscale, alpha, width, height, x, y, error);
                }
            }
        }

        return new BinaryImage(width, height, bytesPerRow, packed);
    }

    public int threshold() {
        return threshold;
    }

    public DitheringKind ditheringKind() {
        return ditheringKind;
    }

    private double[][] createGrayscaleBuffer(BufferedImage image, int width, int height) {
        double[][] grayscale = new double[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = image.getRGB(x, y);
                int red = (argb >>> 16) & 0xFF;
                int green = (argb >>> 8) & 0xFF;
                int blue = argb & 0xFF;
                grayscale[y][x] = ((red * 299) + (green * 587) + (blue * 114)) / 1000.0d;
            }
        }
        return grayscale;
    }

    private int[][] createAlphaBuffer(BufferedImage image, int width, int height) {
        int[][] alpha = new int[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = image.getRGB(x, y);
                alpha[y][x] = (argb >>> 24) & 0xFF;
            }
        }
        return alpha;
    }

    private void diffuseError(double[][] grayscale, int[][] alpha, int width, int height, int x, int y, double error) {
        switch (ditheringKind) {
            case FLOYD_STEINBERG:
                applyError(grayscale, alpha, width, height, x + 1, y, error * (7.0d / 16.0d));
                applyError(grayscale, alpha, width, height, x - 1, y + 1, error * (3.0d / 16.0d));
                applyError(grayscale, alpha, width, height, x, y + 1, error * (5.0d / 16.0d));
                applyError(grayscale, alpha, width, height, x + 1, y + 1, error * (1.0d / 16.0d));
                break;
            case ATKINSON:
                applyError(grayscale, alpha, width, height, x + 1, y, error * (1.0d / 8.0d));
                applyError(grayscale, alpha, width, height, x + 2, y, error * (1.0d / 8.0d));
                applyError(grayscale, alpha, width, height, x - 1, y + 1, error * (1.0d / 8.0d));
                applyError(grayscale, alpha, width, height, x, y + 1, error * (1.0d / 8.0d));
                applyError(grayscale, alpha, width, height, x + 1, y + 1, error * (1.0d / 8.0d));
                applyError(grayscale, alpha, width, height, x, y + 2, error * (1.0d / 8.0d));
                break;
            case NONE:
            default:
                break;
        }
    }

    private void applyError(double[][] grayscale, int[][] alpha, int width, int height, int x, int y, double delta) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        if (alpha[y][x] < 128) {
            return;
        }
        double updated = grayscale[y][x] + delta;
        if (updated < 0.0d) {
            updated = 0.0d;
        } else if (updated > 255.0d) {
            updated = 255.0d;
        }
        grayscale[y][x] = updated;
    }
}
