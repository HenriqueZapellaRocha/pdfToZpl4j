package pdftozpl4j.internal.pdf;

import pdftozpl4j.exception.PdfToZplException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

public final class PdfPageRenderer {

    public List<BufferedImage> render(byte[] pdfBytes, int dpi) {
        return render(pdfBytes, dpi, 0);
    }

    public List<BufferedImage> render(byte[] pdfBytes, int dpi, int pageNumber) {
        try (PDDocument document = PDDocument.load(pdfBytes)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();
            if (pageNumber > 0) {
                if (pageNumber > pageCount) {
                    throw new PdfToZplException("Requested page " + pageNumber + ", but PDF has " + pageCount + " page(s)");
                }
                int pageIndex = pageNumber - 1;
                return List.of(renderer.renderImageWithDPI(pageIndex, dpi, ImageType.RGB));
            }

            List<BufferedImage> pages = new ArrayList<>(pageCount);
            for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
                pages.add(renderer.renderImageWithDPI(pageIndex, dpi, ImageType.RGB));
            }
            return pages;
        } catch (IOException e) {
            throw new PdfToZplException("Failed to render PDF pages", e);
        }
    }
}
