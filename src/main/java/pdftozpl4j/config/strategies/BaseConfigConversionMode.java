package pdftozpl4j.config.strategies;

import pdftozpl4j.config.ConfigConversion;
import pdftozpl4j.exception.PdfToZplException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

abstract class BaseConfigConversionMode<T extends BaseConfigConversionMode<T>> implements ConfigConversion {

    private static final int BUFFER_SIZE = 8192;

    private byte[] pdfBytes;

    @Override
    public final T from(byte[] pdfBytes) {
        this.pdfBytes = copyPdfBytes(pdfBytes);
        return self();
    }

    @Override
    public final T from(Path pdfPath) {
        Objects.requireNonNull(pdfPath, "pdfPath cannot be null");
        try {
            this.pdfBytes = Files.readAllBytes(pdfPath);
            return self();
        } catch (IOException e) {
            throw new PdfToZplException("Failed to read PDF from path: " + pdfPath, e);
        }
    }

    @Override
    public final T from(InputStream inputStream) {
        Objects.requireNonNull(inputStream, "inputStream cannot be null");
        try {
            this.pdfBytes = readAllBytes(inputStream);
            return self();
        } catch (IOException e) {
            throw new PdfToZplException("Failed to read PDF from input stream", e);
        }
    }

    protected final byte[] requirePdfBytes() {
        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new PdfToZplException("PDF source is missing. Call from(byte[]|Path|InputStream) first.");
        }
        return pdfBytes.clone();
    }

    protected abstract T self();

    private byte[] copyPdfBytes(byte[] source) {
        Objects.requireNonNull(source, "pdfBytes cannot be null");
        return source.clone();
    }

    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }
}
