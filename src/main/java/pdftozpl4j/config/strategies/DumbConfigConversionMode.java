package pdftozpl4j.config.strategies;

import pdftozpl4j.config.ConfigConversion;
import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.config.LowLevelConfig;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.internal.pipeline.PdfToZplPipeline;
import pdftozpl4j.threshold.GlobalThresholdBinarizer;
import java.util.List;
import java.util.Objects;

public final class DumbConfigConversionMode extends BaseConfigConversionMode<DumbConfigConversionMode> implements ConfigConversion {

    private static final int DEFAULT_DPI = 203;
    private static final int DEFAULT_THRESHOLD = 128;

    private int dpi = DEFAULT_DPI;
    private int pageNumber = 0;
    private boolean graphicFieldOnly = false;
    private long printQuantity = 0;
    private int labelTop = 0;
    private int labelShift = 0;
    private DitheringKind ditheringKind = DitheringKind.NONE;
    private ZplDataFormat dataFormat = ZplDataFormat.HEX;

    public static DumbConfigConversionMode create() {
        return new DumbConfigConversionMode();
    }

    public DumbConfigConversionMode dpi(int dpi) {
        if (dpi <= 0) {
            throw new IllegalArgumentException("dpi must be > 0");
        }
        this.dpi = dpi;
        return this;
    }

    public DumbConfigConversionMode dataFormat(ZplDataFormat dataFormat) {
        this.dataFormat = Objects.requireNonNull(dataFormat, "dataFormat cannot be null");
        return this;
    }

    public DumbConfigConversionMode page(int pageNumber) {
        if (pageNumber <= 0) {
            throw new IllegalArgumentException("pageNumber must be > 0");
        }
        this.pageNumber = pageNumber;
        return this;
    }

    public DumbConfigConversionMode graphicFieldOnly(boolean graphicFieldOnly) {
        this.graphicFieldOnly = graphicFieldOnly;
        return this;
    }

    public DumbConfigConversionMode printQuantity(long printQuantity) {
        this.printQuantity = printQuantity;
        return this;
    }

    public DumbConfigConversionMode labelTop(int labelTop) {
        this.labelTop = labelTop;
        return this;
    }

    public DumbConfigConversionMode labelShift(int labelShift) {
        this.labelShift = labelShift;
        return this;
    }

    public DumbConfigConversionMode dithering(DitheringKind ditheringKind) {
        this.ditheringKind = Objects.requireNonNull(ditheringKind, "ditheringKind cannot be null");
        return this;
    }

    @Override
    public List<String> toZplByPage() {
        LowLevelConfig.Builder builder = LowLevelConfig.builder()
            .dpi(dpi)
            .graphicFieldOnly(graphicFieldOnly)
            .printQuantity(printQuantity)
            .labelTop(labelTop)
            .labelShift(labelShift)
            .dataFormat(dataFormat)
            .binarizer(new GlobalThresholdBinarizer(DEFAULT_THRESHOLD, ditheringKind));
        if (pageNumber > 0) {
            builder.page(pageNumber);
        }
        LowLevelConfig config = builder.build();
        return new PdfToZplPipeline().convert(requirePdfBytes(), config);
    }

    @Override
    protected DumbConfigConversionMode self() {
        return this;
    }
}
