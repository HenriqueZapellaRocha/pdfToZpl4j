package pdftozpl4j;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.config.strategies.DumbConfigConversionMode;
import pdftozpl4j.config.strategies.LowLeveConfigConversionMode;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfToZplFacadeTest {

    @Test
    void shouldConvertUsingDumbMode() throws IOException {
        byte[] pdfBytes = simplePdf();

        String zpl = PdfToZpl.Config(DumbConfigConversionMode.create()
            .dpi(300)
            .dataFormat(ZplDataFormat.HEX)
            .from(pdfBytes))
            .toZpl();

        assertTrue(zpl.contains("^XA"));
        assertTrue(zpl.contains("^GFA,"));
        assertTrue(zpl.contains("^XZ"));
    }

    @Test
    void shouldConvertUsingLowLevelMode() throws IOException {
        byte[] pdfBytes = simplePdf();

        String zpl = PdfToZpl.config(LowLeveConfigConversionMode.create()
            .dpi(203)
            .origin(0, 0)
            .dataFormat(ZplDataFormat.HEX)
            .dithering(DitheringKind.FLOYD_STEINBERG)
            .globalThreshold(128)
            .from(pdfBytes))
            .toZpl();

        assertTrue(zpl.contains("^XA"));
        assertTrue(zpl.contains("^GFA,"));
        assertTrue(zpl.contains("^XZ"));
    }

    @Test
    void shouldApplyExtendedLowLevelCommands() throws IOException {
        byte[] pdfBytes = simplePdf();

        String zpl = PdfToZpl.config(LowLeveConfigConversionMode.create()
            .dpi(203)
            .origin(0, 0)
            .dataFormat(ZplDataFormat.HEX_COMPRESSED)
            .globalThreshold(128)
            .printQuantity(100_000_000L)
            .labelTop(12)
            .labelShift(-10)
            .from(pdfBytes))
            .toZpl();

        assertTrue(zpl.contains("^LT12"));
        assertTrue(zpl.contains("^LS-10"));
        assertTrue(zpl.contains("^PQ99999999"));
        assertFalse(zpl.contains("^PQ100000000"));
    }

    @Test
    void shouldConvertOnlyRequestedPage() throws IOException {
        byte[] pdfBytes = twoPagePdf();

        List<String> allPages = PdfToZpl.config(LowLeveConfigConversionMode.create()
            .dpi(203)
            .from(pdfBytes))
            .toZplByPage();

        List<String> secondPageOnly = PdfToZpl.config(LowLeveConfigConversionMode.create()
            .dpi(203)
            .page(2)
            .from(pdfBytes))
            .toZplByPage();

        assertEquals(2, allPages.size());
        assertEquals(1, secondPageOnly.size());
        assertEquals(allPages.get(1), secondPageOnly.get(0));
    }

    private byte[] simplePdf() throws IOException {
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

    private byte[] twoPagePdf() throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page1 = new PDPage(new PDRectangle(120, 120));
            PDPage page2 = new PDPage(new PDRectangle(120, 120));
            document.addPage(page1);
            document.addPage(page2);

            try (PDPageContentStream content = new PDPageContentStream(document, page1)) {
                content.setNonStrokingColor(Color.BLACK);
                content.addRect(10, 10, 100, 100);
                content.fill();
            }

            try (PDPageContentStream content = new PDPageContentStream(document, page2)) {
                content.setNonStrokingColor(Color.BLACK);
                content.addRect(10, 10, 30, 30);
                content.fill();
            }

            document.save(out);
            return out.toByteArray();
        }
    }
}
