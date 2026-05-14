package pdftozpl4j.internal.zpl;

import java.util.Base64;

final class Base64ZplDataEncoder implements ZplDataEncoder {

    @Override
    public String encode(byte[] bytes, int bytesPerRow) {
        String base64 = Base64.getEncoder().encodeToString(bytes);
        return ":B64:" + base64 + ":" + Crc16Ccitt.computeHexUpper(base64);
    }
}
