package pdftozpl4j.internal.zpl;

import java.util.Base64;
import java.util.zip.Deflater;

final class Z64ZplDataEncoder implements ZplDataEncoder {

    @Override
    public String encode(byte[] bytes, int bytesPerRow) {
        byte[] compressed = compress(bytes);
        String base64 = Base64.getEncoder().encodeToString(compressed);
        return ":Z64:" + base64 + ":" + Crc16Ccitt.computeHexUpper(base64);
    }

    private byte[] compress(byte[] bytes) {
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION);
        deflater.setInput(bytes);
        deflater.finish();

        byte[] buffer = new byte[Math.max(128, bytes.length)];
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(buffer.length);
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            out.write(buffer, 0, count);
        }
        deflater.end();
        return out.toByteArray();
    }
}
