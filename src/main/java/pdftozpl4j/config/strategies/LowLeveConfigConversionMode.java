package pdftozpl4j.config.strategies;

import pdftozpl4j.config.ConfigConversion;
import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.config.LowLevelConfig;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.internal.pipeline.PdfToZplPipeline;
import pdftozpl4j.threshold.GlobalThresholdBinarizer;
import java.util.List;
import java.util.Objects;

public final class LowLeveConfigConversionMode extends BaseConfigConversionMode<LowLeveConfigConversionMode> implements ConfigConversion {

    private int dpi = 203;
    private int pageNumber = 0;
    private int originX = 0;
    private int originY = 0;
    private boolean includePrintWidth = true;
    private boolean includeLabelLength = true;
    private boolean graphicFieldOnly = false;
    private long printQuantity = 0;
    private int labelTop = 0;
    private int labelShift = 0;
    private DitheringKind ditheringKind = DitheringKind.NONE;
    private ZplDataFormat dataFormat = ZplDataFormat.HEX;
    private int globalThreshold = 128;

    public static LowLeveConfigConversionMode create() {
        return new LowLeveConfigConversionMode();
    }

    public LowLeveConfigConversionMode dpi(int dpi) {
        if (dpi <= 0) {
            throw new IllegalArgumentException("dpi must be > 0");
        }
        this.dpi = dpi;
        return this;
    }

    public LowLeveConfigConversionMode origin(int x, int y) {
        this.originX = x;
        this.originY = y;
        return this;
    }

    public LowLeveConfigConversionMode page(int pageNumber) {
        if (pageNumber <= 0) {
            throw new IllegalArgumentException("pageNumber must be > 0");
        }
        this.pageNumber = pageNumber;
        return this;
    }

    public LowLeveConfigConversionMode includePrintWidth(boolean includePrintWidth) {
        this.includePrintWidth = includePrintWidth;
        return this;
    }

    public LowLeveConfigConversionMode includeLabelLength(boolean includeLabelLength) {
        this.includeLabelLength = includeLabelLength;
        return this;
    }

    public LowLeveConfigConversionMode graphicFieldOnly(boolean graphicFieldOnly) {
        this.graphicFieldOnly = graphicFieldOnly;
        return this;
    }

    public LowLeveConfigConversionMode printQuantity(long printQuantity) {
        this.printQuantity = printQuantity;
        return this;
    }

    public LowLeveConfigConversionMode labelTop(int labelTop) {
        this.labelTop = labelTop;
        return this;
    }

    public LowLeveConfigConversionMode labelShift(int labelShift) {
        this.labelShift = labelShift;
        return this;
    }

    public LowLeveConfigConversionMode dithering(DitheringKind ditheringKind) {
        this.ditheringKind = Objects.requireNonNull(ditheringKind, "ditheringKind cannot be null");
        return this;
    }

    public LowLeveConfigConversionMode dataFormat(ZplDataFormat dataFormat) {
        this.dataFormat = Objects.requireNonNull(dataFormat, "dataFormat cannot be null");
        return this;
    }

    public LowLeveConfigConversionMode globalThreshold(int threshold) {
        if (threshold < 0 || threshold > 255) {
            throw new IllegalArgumentException("threshold must be between 0 and 255");
        }
        this.globalThreshold = threshold;
        return this;
    }

    @Override
    public List<String> toZplByPage() {
        LowLevelConfig.Builder builder = LowLevelConfig.builder()
            .dpi(dpi)
            .origin(originX, originY)
            .includePrintWidth(includePrintWidth)
            .includeLabelLength(includeLabelLength)
            .graphicFieldOnly(graphicFieldOnly)
            .printQuantity(printQuantity)
            .labelTop(labelTop)
            .labelShift(labelShift)
            .dataFormat(dataFormat)
            .binarizer(new GlobalThresholdBinarizer(globalThreshold, ditheringKind));
        if (pageNumber > 0) {
            builder.page(pageNumber);
        }
        LowLevelConfig config = builder.build();
        return new PdfToZplPipeline().convert(requirePdfBytes(), config);
    }

    @Override
    protected LowLeveConfigConversionMode self() {
        return this;
    }
}
