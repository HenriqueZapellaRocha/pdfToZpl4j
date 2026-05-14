package pdftozpl4j;

import pdftozpl4j.config.ConfigConversion;
import java.util.Objects;
import java.util.function.Supplier;

public final class PdfToZpl {

    private PdfToZpl() {
    }

    public static ConfigConversion config(ConfigConversion conversion) {
        return Objects.requireNonNull(conversion, "conversion cannot be null");
    }

    public static ConfigConversion Config(ConfigConversion conversion) {
        return config(conversion);
    }
}
