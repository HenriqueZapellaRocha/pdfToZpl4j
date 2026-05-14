package pdftozpl4j.config;

import pdftozpl4j.threshold.GlobalThresholdBinarizer;
import pdftozpl4j.threshold.ImageBinarizer;
import java.util.Objects;

public final class LowLevelConfig {

    private static final int DEFAULT_DPI = 203;
    private static final int DEFAULT_THRESHOLD = 128;

    private final int dpi;
    private final int pageNumber;
    private final int originX;
    private final int originY;
    private final boolean includePrintWidth;
    private final boolean includeLabelLength;
    private final boolean graphicFieldOnly;
    private final long printQuantity;
    private final int labelTop;
    private final int labelShift;
    private final ZplDataFormat dataFormat;
    private final ImageBinarizer binarizer;

    private LowLevelConfig(Builder builder) {
        this.dpi = builder.dpi;
        this.pageNumber = builder.pageNumber;
        this.originX = builder.originX;
        this.originY = builder.originY;
        this.includePrintWidth = builder.includePrintWidth;
        this.includeLabelLength = builder.includeLabelLength;
        this.graphicFieldOnly = builder.graphicFieldOnly;
        this.printQuantity = builder.printQuantity;
        this.labelTop = builder.labelTop;
        this.labelShift = builder.labelShift;
        this.dataFormat = builder.dataFormat;
        this.binarizer = builder.binarizer;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder builder(LowLevelConfig base) {
        return new Builder(base);
    }

    public int dpi() {
        return dpi;
    }

    public int pageNumber() {
        return pageNumber;
    }

    public int originX() {
        return originX;
    }

    public int originY() {
        return originY;
    }

    public boolean includePrintWidth() {
        return includePrintWidth;
    }

    public boolean includeLabelLength() {
        return includeLabelLength;
    }

    public boolean graphicFieldOnly() {
        return graphicFieldOnly;
    }

    public long printQuantity() {
        return printQuantity;
    }

    public int labelTop() {
        return labelTop;
    }

    public int labelShift() {
        return labelShift;
    }

    public ZplDataFormat dataFormat() {
        return dataFormat;
    }

    public ImageBinarizer binarizer() {
        return binarizer;
    }

    public static final class Builder {
        private int dpi = DEFAULT_DPI;
        private int pageNumber = 0;
        private int originX = 0;
        private int originY = 0;
        private boolean includePrintWidth = true;
        private boolean includeLabelLength = true;
        private boolean graphicFieldOnly = false;
        private long printQuantity = 0;
        private int labelTop = 0;
        private int labelShift = 0;
        private ZplDataFormat dataFormat = ZplDataFormat.HEX;
        private ImageBinarizer binarizer = new GlobalThresholdBinarizer(DEFAULT_THRESHOLD);

        private Builder() {
        }

        private Builder(LowLevelConfig base) {
            Objects.requireNonNull(base, "base cannot be null");
            this.dpi = base.dpi;
            this.pageNumber = base.pageNumber;
            this.originX = base.originX;
            this.originY = base.originY;
            this.includePrintWidth = base.includePrintWidth;
            this.includeLabelLength = base.includeLabelLength;
            this.graphicFieldOnly = base.graphicFieldOnly;
            this.printQuantity = base.printQuantity;
            this.labelTop = base.labelTop;
            this.labelShift = base.labelShift;
            this.dataFormat = base.dataFormat;
            this.binarizer = base.binarizer;
        }

        public Builder dpi(int dpi) {
            if (dpi <= 0) {
                throw new IllegalArgumentException("dpi must be > 0");
            }
            this.dpi = dpi;
            return this;
        }

        public Builder page(int pageNumber) {
            if (pageNumber <= 0) {
                throw new IllegalArgumentException("pageNumber must be > 0");
            }
            this.pageNumber = pageNumber;
            return this;
        }

        public Builder origin(int x, int y) {
            this.originX = x;
            this.originY = y;
            return this;
        }

        public Builder includePrintWidth(boolean includePrintWidth) {
            this.includePrintWidth = includePrintWidth;
            return this;
        }

        public Builder includeLabelLength(boolean includeLabelLength) {
            this.includeLabelLength = includeLabelLength;
            return this;
        }

        public Builder graphicFieldOnly(boolean graphicFieldOnly) {
            this.graphicFieldOnly = graphicFieldOnly;
            return this;
        }

        public Builder printQuantity(long printQuantity) {
            this.printQuantity = printQuantity;
            return this;
        }

        public Builder labelTop(int labelTop) {
            this.labelTop = labelTop;
            return this;
        }

        public Builder labelShift(int labelShift) {
            this.labelShift = labelShift;
            return this;
        }

        public Builder dataFormat(ZplDataFormat dataFormat) {
            this.dataFormat = Objects.requireNonNull(dataFormat, "dataFormat cannot be null");
            return this;
        }

        public Builder binarizer(ImageBinarizer binarizer) {
            this.binarizer = Objects.requireNonNull(binarizer, "binarizer cannot be null");
            return this;
        }

        public LowLevelConfig build() {
            return new LowLevelConfig(this);
        }
    }
}
