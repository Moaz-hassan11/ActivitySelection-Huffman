package Part2.src.huffman;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

public class FileUtils {

    private static final int MAX_GROUP_SIZE = 5;

    // Pack a byte group into one long.
    // The upper bits store the actual group length.
    public static long pack(byte[] data, int length) {

        if (length < 1 || length > MAX_GROUP_SIZE) {
            throw new IllegalArgumentException(
                    "Invalid group length."
            );
        }

        long value = 0;

        for (int i = 0; i < length; i++) {
            value = (value << 8) | (data[i] & 0xFFL);
        }

        return ((long) length << 40) | value;
    }

    // Get the original number of bytes in a symbol.
    public static int getLength(long symbol) {
        return (int) (symbol >>> 40);
    }

    // Unpack a symbol into its original bytes.
    public static byte[] unpack(long symbol) {

        int length = getLength(symbol);

        long value = symbol & 0xFFFFFFFFFFL;

        byte[] result = new byte[length];

        for (int i = length - 1; i >= 0; i--) {

            result[i] = (byte) (value & 0xFF);

            value >>>= 8;
        }

        return result;
    }

    // Read up to n bytes from a stream.
    // Returns the actual number of bytes read.
    public static int readGroup(
            InputStream input,
            byte[] buffer,
            int n) throws IOException {

        int total = 0;

        while (total < n) {

            int count = input.read(
                    buffer,
                    total,
                    n - total
            );

            if (count == -1) {
                break;
            }

            total += count;
        }

        return total;
    }

    // Generate compressed filename.
    public static Path compressedPath(
            Path input,
            String id,
            int n) {

        String filename =
                input.getFileName().toString();

        String outputName =
                id + "." + n + "." + filename + ".hc";

        return input.toAbsolutePath()
                .getParent()
                .resolve(outputName);
    }

    // Generate extracted filename.
    public static Path extractedPath(
            Path compressedFile) {

        String compressedFilename =
                compressedFile.getFileName().toString();

        String outputName = compressedFilename.endsWith(".hc")
                ? compressedFilename.substring(0, compressedFilename.length() - 3)
                : compressedFilename;

        return compressedFile.toAbsolutePath()
            .getParent()
            .resolve("extracted." + outputName);
    }
}