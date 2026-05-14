package pdftozpl4j.internal.zpl;

import java.nio.charset.StandardCharsets;

final class Crc16Ccitt {

    private static final int POLYNOMIAL = 0x1021;

    private Crc16Ccitt() {
    }

    static String computeHexUpper(String input) {
        int crc = 0x0000;
        byte[] bytes = input.getBytes(StandardCharsets.US_ASCII);

        for (byte value : bytes) {
            crc ^= (value & 0xFF) << 8;
            for (int bit = 0; bit < 8; bit++) {
                if ((crc & 0x8000) != 0) {
                    crc = (crc << 1) ^ POLYNOMIAL;
                } else {
                    crc <<= 1;
                }
                crc &= 0xFFFF;
            }
        }

        return String.format("%04X", crc & 0xFFFF);
    }
}
