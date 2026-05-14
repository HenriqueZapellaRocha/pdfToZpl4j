package pdftozpl4j.api;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.junit.jupiter.api.Test;
import pdftozpl4j.PdfToZpl;
import pdftozpl4j.config.strategies.DumbConfigConversionMode;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfToZplIntegrationTest {

    @Test
    void shouldConvertSimplePdfToZpl() throws IOException {
        byte[] pdfBytes = createSimplePdf();

        String zpl = PdfToZpl.config(DumbConfigConversionMode.create().from(pdfBytes)).toZpl();

        assertTrue(zpl.contains("^XA"));
        assertTrue(zpl.contains("^GFA,"));
        assertTrue(zpl.contains("^XZ"));
        assertFalse(zpl.trim().isEmpty());
    }

    private byte[] createSimplePdf() throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(new PDRectangle(120, 120));
            document.addPage(page);

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setNonStrokingColor(Color.BLACK);
                content.addRect(10, 10, 100, 100);
                content.fill();
            }

            document.save(out);
            return out.toByteArray();
        }
    }
}
