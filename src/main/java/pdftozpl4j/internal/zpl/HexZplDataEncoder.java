package pdftozpl4j.internal.zpl;

final class HexZplDataEncoder implements ZplDataEncoder {

    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    @Override
    public String encode(byte[] bytes, int bytesPerRow) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            int unsigned = value & 0xFF;
            out.append(HEX[unsigned >>> 4]);
            out.append(HEX[unsigned & 0x0F]);
        }
        return out.toString();
    }
}
