package pdftozpl4j;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.config.strategies.DumbConfigConversionMode;
import pdftozpl4j.config.strategies.LowLeveConfigConversionMode;

public class Main {

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: java pdftozpl4j.Main <caminho-do-pdf> [pagina]");
            return;
        }

        try {
            Path pdfPath = Path.of(args[0]);
            if (!Files.exists(pdfPath) || !Files.isRegularFile(pdfPath)) {
                System.out.println("PDF não encontrado: " + pdfPath);
                return;
            }
            Integer pageNumber = parsePageArgument(args);

            DumbConfigConversionMode dumbMode = DumbConfigConversionMode.create()
                .dpi(203)
                .dataFormat(ZplDataFormat.B64);
            if (pageNumber != null) {
                dumbMode.page(pageNumber);
            }
            String dumbZpl = PdfToZpl.Config(dumbMode.from(pdfPath)).toZpl();

            LowLeveConfigConversionMode lowLevelMode = LowLeveConfigConversionMode.create()
                .dpi(203) // conforme a impressora
                .origin(0, 0)
                .page(1)
                .includePrintWidth(true)
                .includeLabelLength(true)
                .dithering(DitheringKind.NONE)
                .globalThreshold(180)
                .dataFormat(ZplDataFormat.HEX_COMPRESSED);
            if (pageNumber != null) {
                lowLevelMode.page(pageNumber);
            }
            String zpl = PdfToZpl.config(lowLevelMode.from(pdfPath)).toZpl();

            Files.writeString(outputPath(pdfPath, "-dumb.zpl"), dumbZpl, StandardCharsets.US_ASCII);
            Files.writeString(outputPath(pdfPath, "-lowlevel.zpl"), zpl, StandardCharsets.US_ASCII);
        } catch (Exception e) {
            System.err.println("Falha ao converter PDF para ZPL: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    private static Integer parsePageArgument(String[] args) {
        if (args.length < 2) {
            return null;
        }
        try {
            int pageNumber = Integer.parseInt(args[1]);
            if (pageNumber <= 0) {
                System.out.println("Página inválida: " + args[1] + ". Use valor > 0.");
                return null;
            }
            return pageNumber;
        } catch (NumberFormatException e) {
            System.out.println("Página inválida: " + args[1] + ". Use número inteiro > 0.");
            return null;
        }
    }

    private static Path outputPath(Path pdfPath, String suffix) {
        String name = pdfPath.getFileName().toString();
        int index = name.lastIndexOf('.');
        String base = index > 0 ? name.substring(0, index) : name;
        return pdfPath.resolveSibling(base + suffix);
    }
}
