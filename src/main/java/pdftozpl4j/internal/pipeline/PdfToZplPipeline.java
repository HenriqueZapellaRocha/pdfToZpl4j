package pdftozpl4j.internal.pipeline;

import pdftozpl4j.config.LowLevelConfig;
import pdftozpl4j.image.BinaryImage;
import pdftozpl4j.internal.pdf.PdfPageRenderer;
import pdftozpl4j.internal.zpl.ZplGraphicFormatter;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class PdfToZplPipeline {

    private final PdfPageRenderer pageRenderer;
    private final ZplGraphicFormatter zplFormatter;

    public PdfToZplPipeline() {
        this(new PdfPageRenderer(), new ZplGraphicFormatter());
    }

    PdfToZplPipeline(PdfPageRenderer pageRenderer, ZplGraphicFormatter zplFormatter) {
        this.pageRenderer = Objects.requireNonNull(pageRenderer, "pageRenderer cannot be null");
        this.zplFormatter = Objects.requireNonNull(zplFormatter, "zplFormatter cannot be null");
    }

    public List<String> convert(byte[] pdfBytes, LowLevelConfig config) {
        byte[] validatedPdf = validatePdfBytes(pdfBytes);
        LowLevelConfig validatedConfig = validateConfig(config);
        List<BufferedImage> renderedPages = renderPages(validatedPdf, validatedConfig);
        return convertPages(renderedPages, validatedConfig);
    }

    private byte[] validatePdfBytes(byte[] pdfBytes) {
        return Objects.requireNonNull(pdfBytes, "pdfBytes cannot be null");
    }

    private LowLevelConfig validateConfig(LowLevelConfig config) {
        return Objects.requireNonNull(config, "config cannot be null");
    }

    private List<BufferedImage> renderPages(byte[] pdfBytes, LowLevelConfig config) {
        return pageRenderer.render(pdfBytes, config.dpi(), config.pageNumber());
    }

    private List<String> convertPages(List<BufferedImage> pages, LowLevelConfig config) {
        List<String> zplPages = new ArrayList<>(pages.size());
        for (BufferedImage page : pages) {
            zplPages.add(convertPage(page, config));
        }
        return zplPages;
    }

    private String convertPage(BufferedImage page, LowLevelConfig config) {
        BinaryImage binaryImage = config.binarizer().binarize(page);
        return zplFormatter.format(binaryImage, config);
    }
}
