package pdftozpl4j.threshold;

import pdftozpl4j.image.BinaryImage;
import java.awt.image.BufferedImage;

@FunctionalInterface
public interface ImageBinarizer {
    BinaryImage binarize(BufferedImage image);
}
