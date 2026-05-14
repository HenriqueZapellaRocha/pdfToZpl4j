package pdftozpl4j.image;

import java.util.Objects;

public final class BinaryImage {

    private final int width;
    private final int height;
    private final int bytesPerRow;
    private final byte[] packedData;

    public BinaryImage(int width, int height, int bytesPerRow, byte[] packedData) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        int minBytesPerRow = (width + 7) / 8;
        if (bytesPerRow < minBytesPerRow) {
            throw new IllegalArgumentException("bytesPerRow must be at least " + minBytesPerRow);
        }

        this.packedData = Objects.requireNonNull(packedData, "packedData cannot be null").clone();
        if (this.packedData.length != bytesPerRow * height) {
            throw new IllegalArgumentException("packedData length must be bytesPerRow * height");
        }

        this.width = width;
        this.height = height;
        this.bytesPerRow = bytesPerRow;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int bytesPerRow() {
        return bytesPerRow;
    }

    public int totalBytes() {
        return packedData.length;
    }

    public byte[] packedData() {
        return packedData.clone();
    }
}
