package pdftozpl4j.internal.zpl;

import pdftozpl4j.config.LowLevelConfig;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.image.BinaryImage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZplGraphicFormatterTest {

    @Test
    void shouldGenerateGfaWithHexData() {
        BinaryImage image = new BinaryImage(8, 1, 1, new byte[] {(byte) 0xA5});
        LowLevelConfig config = LowLevelConfig.builder()
            .dataFormat(ZplDataFormat.HEX)
            .includePrintWidth(false)
            .includeLabelLength(false)
            .build();

        String zpl = new ZplGraphicFormatter().format(image, config);

        assertTrue(zpl.contains("^GFA,1,1,1,A5"));
    }

    @Test
    void shouldGenerateGfaWithCompressedHexData() {
        BinaryImage image = new BinaryImage(8, 2, 1, new byte[] {(byte) 0xFF, (byte) 0xFF});
        LowLevelConfig config = LowLevelConfig.builder()
            .dataFormat(ZplDataFormat.HEX_COMPRESSED)
            .includePrintWidth(false)
            .includeLabelLength(false)
            .build();

        String zpl = new ZplGraphicFormatter().format(image, config);

        assertTrue(zpl.contains("^GFA,2,2,1,!:"));
    }

    @Test
    void shouldReturnOnlyGraphicFieldWhenConfigured() {
        BinaryImage image = new BinaryImage(8, 1, 1, new byte[] {(byte) 0xA5});
        LowLevelConfig config = LowLevelConfig.builder()
            .dataFormat(ZplDataFormat.HEX)
            .graphicFieldOnly(true)
            .build();

        String zpl = new ZplGraphicFormatter().format(image, config);

        assertEquals("^GFA,1,1,1,A5", zpl);
    }

    @Test
    void shouldIncludePrintQuantityAndShiftCommandsWhenConfigured() {
        BinaryImage image = new BinaryImage(8, 1, 1, new byte[] {(byte) 0xA5});
        LowLevelConfig config = LowLevelConfig.builder()
            .dataFormat(ZplDataFormat.HEX)
            .includePrintWidth(false)
            .includeLabelLength(false)
            .labelTop(10)
            .labelShift(-20)
            .printQuantity(5)
            .build();

        String zpl = new ZplGraphicFormatter().format(image, config);

        assertTrue(zpl.contains("^LT10"));
        assertTrue(zpl.contains("^LS-20"));
        assertTrue(zpl.contains("^PQ5"));
        assertTrue(zpl.contains("^LS0"));
    }

    @Test
    void shouldIgnoreOutOfRangeShiftCommands() {
        BinaryImage image = new BinaryImage(8, 1, 1, new byte[] {(byte) 0xA5});
        LowLevelConfig config = LowLevelConfig.builder()
            .dataFormat(ZplDataFormat.HEX)
            .includePrintWidth(false)
            .includeLabelLength(false)
            .labelTop(121)
            .labelShift(10000)
            .build();

        String zpl = new ZplGraphicFormatter().format(image, config);

        assertFalse(zpl.contains("^LT121"));
        assertFalse(zpl.contains("^LS10000"));
    }
}
