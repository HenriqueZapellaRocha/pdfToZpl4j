package pdftozpl4j.exception;

public class PdfToZplException extends RuntimeException {

    public PdfToZplException(String message) {
        super(message);
    }

    public PdfToZplException(String message, Throwable cause) {
        super(message, cause);
    }
}
