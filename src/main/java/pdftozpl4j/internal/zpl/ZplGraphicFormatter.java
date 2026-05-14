package pdftozpl4j.internal.zpl;

import pdftozpl4j.config.LowLevelConfig;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.image.BinaryImage;
import java.util.Objects;

public final class ZplGraphicFormatter {

    private static final long MAX_PRINT_QUANTITY = 99_999_999L;
    private static final int MIN_LABEL_TOP = -120;
    private static final int MAX_LABEL_TOP = 120;
    private static final int MIN_LABEL_SHIFT = -9_999;
    private static final int MAX_LABEL_SHIFT = 9_999;

    public String format(BinaryImage image, LowLevelConfig config) {
        Objects.requireNonNull(image, "image cannot be null");
        Objects.requireNonNull(config, "config cannot be null");

        byte[] data = image.packedData();
        ZplDataEncoder encoder = resolveEncoder(config.dataFormat());
        String encoded = encoder.encode(data, image.bytesPerRow());
        String graphicField = "^GFA,"
            + image.totalBytes()
            + ","
            + image.totalBytes()
            + ","
            + image.bytesPerRow()
            + ","
            + encoded;

        if (config.graphicFieldOnly()) {
            return graphicField;
        }

        StringBuilder zpl = new StringBuilder(data.length * 2 + 64);
        zpl.append("^XA").append('\n');
        if (isLabelTopInRange(config.labelTop())) {
            zpl.append("^LT").append(config.labelTop()).append('\n');
        }
        if (isLabelShiftInRange(config.labelShift())) {
            zpl.append("^LS").append(config.labelShift()).append('\n');
        }
        if (config.includePrintWidth()) {
            zpl.append("^PW").append(image.width()).append('\n');
        }
        if (config.includeLabelLength()) {
            zpl.append("^LL").append(image.height()).append('\n');
        }
        zpl.append("^FO")
            .append(config.originX())
            .append(',')
            .append(config.originY())
            .append('\n');
        zpl.append(graphicField).append('\n');
        zpl.append("^FS").append('\n');
        if (config.printQuantity() > 0) {
            zpl.append("^PQ").append(Math.min(config.printQuantity(), MAX_PRINT_QUANTITY)).append('\n');
        }
        if (isLabelShiftInRange(config.labelShift())) {
            zpl.append("^LS0").append('\n');
        }
        zpl.append("^XZ");
        return zpl.toString();
    }

    private ZplDataEncoder resolveEncoder(ZplDataFormat format) {
        switch (format) {
            case HEX_COMPRESSED:
                return new HexCompressedZplDataEncoder();
            case B64:
                return new Base64ZplDataEncoder();
            case Z64:
                return new Z64ZplDataEncoder();
            case HEX:
            default:
                return new HexZplDataEncoder();
        }
    }

    private boolean isLabelTopInRange(int labelTop) {
        return labelTop >= MIN_LABEL_TOP && labelTop <= MAX_LABEL_TOP && labelTop != 0;
    }

    private boolean isLabelShiftInRange(int labelShift) {
        return labelShift >= MIN_LABEL_SHIFT && labelShift <= MAX_LABEL_SHIFT && labelShift != 0;
    }
}
