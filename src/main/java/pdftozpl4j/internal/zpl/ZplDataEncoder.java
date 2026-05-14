package pdftozpl4j.internal.zpl;

interface ZplDataEncoder {
    String encode(byte[] bytes, int bytesPerRow);
}
