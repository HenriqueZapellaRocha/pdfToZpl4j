package pdftozpl4j.threshold;

import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.image.BinaryImage;
import java.awt.Color;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalThresholdBinarizerTest {

    @Test
    void shouldPackBlackPixelsUsingMostSignificantBitFirst() {
        BufferedImage image = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, Color.BLACK.getRGB());
        image.setRGB(1, 0, Color.WHITE.getRGB());

        GlobalThresholdBinarizer binarizer = new GlobalThresholdBinarizer(128);
        BinaryImage binary = binarizer.binarize(image);

        assertEquals(2, binary.width());
        assertEquals(1, binary.height());
        assertEquals(1, binary.bytesPerRow());
        assertArrayEquals(new byte[] {(byte) 0x80}, binary.packedData());
    }

    @Test
    void shouldApplyFloydSteinbergDithering() {
        BufferedImage image = grayscaleRow(120, 120, 120);

        GlobalThresholdBinarizer binarizer = new GlobalThresholdBinarizer(128, DitheringKind.FLOYD_STEINBERG);
        BinaryImage binary = binarizer.binarize(image);

        assertArrayEquals(new byte[] {(byte) 0xA0}, binary.packedData());
    }

    @Test
    void shouldApplyAtkinsonDithering() {
        BufferedImage image = grayscaleRow(120, 120, 120);

        GlobalThresholdBinarizer binarizer = new GlobalThresholdBinarizer(128, DitheringKind.ATKINSON);
        BinaryImage binary = binarizer.binarize(image);

        assertArrayEquals(new byte[] {(byte) 0xA0}, binary.packedData());
    }

    private BufferedImage grayscaleRow(int... values) {
        BufferedImage image = new BufferedImage(values.length, 1, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < values.length; x++) {
            int value = values[x];
            image.setRGB(x, 0, new Color(value, value, value).getRGB());
        }
        return image;
    }
}
