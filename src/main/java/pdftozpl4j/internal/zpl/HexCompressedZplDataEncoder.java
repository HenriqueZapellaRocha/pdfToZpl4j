package pdftozpl4j.internal.zpl;

final class HexCompressedZplDataEncoder implements ZplDataEncoder {

    private static final char[] HEX = "0123456789ABCDEF".toCharArray();

    @Override
    public String encode(byte[] bytes, int bytesPerRow) {
        if (bytes.length == 0 || bytesPerRow <= 0) {
            return "";
        }

        int rows = bytes.length / bytesPerRow;
        StringBuilder output = new StringBuilder(bytes.length);
        String previousRow = null;

        for (int row = 0; row < rows; row++) {
            String hexRow = toHexRow(bytes, row * bytesPerRow, bytesPerRow);
            String compressedRow = compressRow(hexRow);
            if (compressedRow.equals(previousRow)) {
                output.append(':');
            } else {
                output.append(compressedRow);
            }
            previousRow = compressedRow;
        }

        return output.toString();
    }

    private String toHexRow(byte[] bytes, int offset, int length) {
        StringBuilder row = new StringBuilder(length * 2);
        int end = offset + length;
        for (int index = offset; index < end; index++) {
            int value = bytes[index] & 0xFF;
            row.append(HEX[value >>> 4]);
            row.append(HEX[value & 0x0F]);
        }
        return row.toString();
    }

    private String compressRow(String row) {
        if (row.isEmpty()) {
            return "";
        }

        int maxLineLength = row.length();
        StringBuilder output = new StringBuilder(row.length());
        char current = row.charAt(0);
        int count = 1;

        for (int i = 1; i < row.length(); i++) {
            char ch = row.charAt(i);
            if (ch == current) {
                count++;
            } else {
                appendRun(output, current, count, maxLineLength);
                current = ch;
                count = 1;
            }
        }

        appendRun(output, current, count, maxLineLength);
        return output.toString();
    }

    private void appendRun(StringBuilder output, char value, int count, int maxLineLength) {
        if (count >= maxLineLength && value == '0') {
            output.append(',');
            return;
        }
        if (count >= maxLineLength && value == 'F') {
            output.append('!');
            return;
        }

        appendCountToken(output, count);
        output.append(value);
    }

    private void appendCountToken(StringBuilder output, int count) {
        while (count > 400) {
            output.append('z');
            count -= 400;
        }

        if (count > 20) {
            int multipleOfTwenty = (count / 20) * 20;
            output.append(tokenForCount(multipleOfTwenty));
            count -= multipleOfTwenty;
        }

        if (count > 0) {
            output.append(tokenForCount(count));
        }
    }

    private char tokenForCount(int count) {
        switch (count) {
            case 1:
                return 'G';
            case 2:
                return 'H';
            case 3:
                return 'I';
            case 4:
                return 'J';
            case 5:
                return 'K';
            case 6:
                return 'L';
            case 7:
                return 'M';
            case 8:
                return 'N';
            case 9:
                return 'O';
            case 10:
                return 'P';
            case 11:
                return 'Q';
            case 12:
                return 'R';
            case 13:
                return 'S';
            case 14:
                return 'T';
            case 15:
                return 'U';
            case 16:
                return 'V';
            case 17:
                return 'W';
            case 18:
                return 'X';
            case 19:
                return 'Y';
            case 20:
                return 'g';
            case 40:
                return 'h';
            case 60:
                return 'i';
            case 80:
                return 'j';
            case 100:
                return 'k';
            case 120:
                return 'l';
            case 140:
                return 'm';
            case 160:
                return 'n';
            case 180:
                return 'o';
            case 200:
                return 'p';
            case 220:
                return 'q';
            case 240:
                return 'r';
            case 260:
                return 's';
            case 280:
                return 't';
            case 300:
                return 'u';
            case 320:
                return 'v';
            case 340:
                return 'w';
            case 360:
                return 'x';
            case 380:
                return 'y';
            case 400:
                return 'z';
            default:
                throw new IllegalArgumentException("Unsupported repeat count: " + count);
        }
    }
}
