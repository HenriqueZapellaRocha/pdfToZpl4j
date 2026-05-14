package pdftozpl4j.config;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;

public interface ConfigConversion {

    ConfigConversion from(byte[] pdfBytes);

    ConfigConversion from(Path pdfPath);

    ConfigConversion from(InputStream inputStream);

    List<String> toZplByPage();

    default String toZpl() {
        return String.join(System.lineSeparator(), toZplByPage());
    }
}
