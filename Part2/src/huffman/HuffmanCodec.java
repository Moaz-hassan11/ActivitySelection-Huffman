package Part2.src.huffman;

import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class HuffmanCodec {

    private static final int MAGIC = 0x48554631; // HUF1
    private static final int VERSION = 1;

    private static final int BUFFER_SIZE = 64 * 1024;

    // =====================================================
    // COMPRESSION
    // =====================================================

    public static void compress(
            Path input,
            String studentId,
            int n) throws IOException {

        if (n < 1 || n > 5) {
            throw new IllegalArgumentException(
                    "n must be between 1 and 5."
            );
        }

        if (!Files.isRegularFile(input)) {
            throw new IOException("Input file does not exist.");
        }

        long startTime = System.nanoTime();

        long originalSize = Files.size(input);

        String originalFilename =
                input.getFileName().toString();

        // First pass: frequency counting
        Map<Long, Long> frequencies =
                collectFrequencies(input, n);

        // Build Huffman tree
        HuffmanNode root =
                HuffmanTree.build(frequencies);

        // Generate codes
        Map<Long, HuffmanTree.Code> codes =
                HuffmanTree.generateCodes(root);

        // Generate output path
        Path output =
                FileUtils.compressedPath(
                        input,
                        studentId,
                        n
                );

        // Second pass: write compressed file
        try (
            DataOutputStream out =
                new DataOutputStream(
                    new BufferedOutputStream(
                        Files.newOutputStream(output),
                        BUFFER_SIZE
                    )
                )
        ) {

            // Write header
            out.writeInt(MAGIC);
            out.writeInt(VERSION);
            out.writeInt(n);
            out.writeLong(originalSize);
            out.writeUTF(originalFilename);
            out.writeInt(frequencies.size());

            // Serialize Huffman tree
            if (root != null) {
                writeTree(root, out);
            }

            // Write encoded data
            if (root != null) {
                encodeFile(input, n, codes, out);
            }
        }

        long endTime = System.nanoTime();

        long compressedSize = Files.size(output);

        double ratio = originalSize == 0
                ? 0.0
                : (double) compressedSize / originalSize;

        double compressionTime =
                (endTime - startTime) / 1_000_000_000.0;

        System.out.println("Compression completed.");
        System.out.println("Original size: " +
                originalSize + " bytes");

        System.out.println("Compressed size: " +
                compressedSize + " bytes");

        System.out.printf(
                "Compression ratio: %.4f (%.2f%%)%n",
                ratio,
                ratio * 100
        );

        System.out.printf(
                "Compression time: %.3f seconds%n",
                compressionTime
        );

        System.out.println("Output file: " + output);
    }

    // =====================================================
    // FREQUENCY COUNTING
    // =====================================================

    private static Map<Long, Long> collectFrequencies(
            Path input,
            int n) throws IOException {

        Map<Long, Long> frequencies =
                new HashMap<>();

        byte[] buffer = new byte[n];

        try (
            InputStream in =
                new BufferedInputStream(
                    Files.newInputStream(input),
                    BUFFER_SIZE
                )
        ) {

            int length;

            while ((length = FileUtils.readGroup(
                    in, buffer, n)) > 0) {

                long symbol =
                        FileUtils.pack(buffer, length);

                frequencies.merge(
                        symbol,
                        1L,
                        Long::sum
                );
            }
        }

        return frequencies;
    }

    // =====================================================
    // TREE SERIALIZATION
    // =====================================================

    private static void writeTree(
            HuffmanNode node,
            DataOutputStream out) throws IOException {

        if (node.isLeaf()) {

            out.writeByte(1);

            out.writeLong(node.symbol);

            return;
        }

        out.writeByte(0);

        writeTree(node.left, out);

        writeTree(node.right, out);
    }

    private static HuffmanNode readTree(
            DataInputStream in,
            int maxNodes,
            int depth) throws IOException {

        if (depth > maxNodes) {
            throw new IOException("Invalid Huffman tree.");
        }

        int marker = in.readUnsignedByte();

        if (marker == 1) {

            long symbol = in.readLong();

            int length =
                    FileUtils.getLength(symbol);

            if (length < 1 || length > 5) {
                throw new IOException("Invalid symbol.");
            }

            return new HuffmanNode(symbol, 0);
        }

        if (marker != 0) {
            throw new IOException("Invalid tree marker.");
        }

        HuffmanNode left =
                readTree(in, maxNodes, depth + 1);

        HuffmanNode right =
                readTree(in, maxNodes, depth + 1);

        return new HuffmanNode(left, right);
    }

    // =====================================================
    // BIT WRITING
    // =====================================================

    private static class BitWriter {

        private final OutputStream out;

        private int currentByte = 0;

        private int bitCount = 0;

        BitWriter(OutputStream out) {
            this.out = out;
        }

        void writeBit(int bit) throws IOException {

            currentByte =
                    (currentByte << 1) | (bit & 1);

            bitCount++;

            if (bitCount == 8) {

                out.write(currentByte);

                currentByte = 0;

                bitCount = 0;
            }
        }

        void writeCode(
                BigInteger code,
                int length) throws IOException {

            for (int i = length - 1; i >= 0; i--) {

                writeBit(
                        code.testBit(i) ? 1 : 0
                );
            }
        }

        void finish() throws IOException {

            if (bitCount > 0) {

                currentByte <<= (8 - bitCount);

                out.write(currentByte);

                currentByte = 0;

                bitCount = 0;
            }
        }
    }

    // =====================================================
    // BIT READING
    // =====================================================

    private static class BitReader {

        private final InputStream in;

        private int currentByte;

        private int remainingBits = 0;

        BitReader(InputStream in) {
            this.in = in;
        }

        int readBit() throws IOException {

            if (remainingBits == 0) {

                currentByte = in.read();

                if (currentByte == -1) {
                    return -1;
                }

                remainingBits = 8;
            }

            int bit =
                    (currentByte >> (remainingBits - 1)) & 1;

            remainingBits--;

            return bit;
        }
    }

    // =====================================================
    // ENCODING
    // =====================================================

    private static void encodeFile(
            Path input,
            int n,
            Map<Long, HuffmanTree.Code> codes,
            OutputStream out) throws IOException {

        byte[] buffer = new byte[n];

        BitWriter writer = new BitWriter(out);

        try (
            InputStream in =
                new BufferedInputStream(
                    Files.newInputStream(input),
                    BUFFER_SIZE
                )
        ) {

            int length;

            while ((length = FileUtils.readGroup(
                    in, buffer, n)) > 0) {

                long symbol =
                        FileUtils.pack(buffer, length);

                HuffmanTree.Code code =
                        codes.get(symbol);

                if (code == null) {
                    throw new IOException(
                            "Missing Huffman code."
                    );
                }

                writer.writeCode(
                        code.bits,
                        code.length
                );
            }
        }

        writer.finish();
    }

    // =====================================================
    // DECOMPRESSION
    // =====================================================

    public static void decompress(
            Path compressedFile) throws IOException {

        long startTime = System.nanoTime();

        String originalFilename;

        Path output;

        try (
            DataInputStream in =
                new DataInputStream(
                    new BufferedInputStream(
                        Files.newInputStream(compressedFile),
                        BUFFER_SIZE
                    )
                )
        ) {

            // Read header
            int magic = in.readInt();

            if (magic != MAGIC) {
                throw new IOException(
                        "Not a valid Huffman file."
                );
            }

            int version = in.readInt();

            if (version != VERSION) {
                throw new IOException(
                        "Unsupported file version."
                );
            }

            int n = in.readInt();

            if (n < 1 || n > 5) {
                throw new IOException(
                        "Invalid group size."
                );
            }

            long originalSize = in.readLong();

            if (originalSize < 0) {
                throw new IOException(
                        "Invalid original file size."
                );
            }

            originalFilename = in.readUTF();

            // Reject path traversal in stored filename.
            if (originalFilename.isEmpty()
                    || originalFilename.contains("/")
                    || originalFilename.contains("\\")
                    || originalFilename.equals(".")
                    || originalFilename.equals("..")) {

                throw new IOException(
                        "Invalid original filename."
                );
            }

            int distinctSymbols = in.readInt();

            if (distinctSymbols < 0
                    || distinctSymbols > originalSize) {

                throw new IOException(
                        "Invalid symbol count."
                );
            }

            long expectedSymbols =
                    originalSize / n
                    + (originalSize % n == 0 ? 0 : 1);

            if (distinctSymbols > expectedSymbols) {
                throw new IOException(
                        "Inconsistent symbol count."
                );
            }

            output = FileUtils.extractedPath(
                    compressedFile,
                    originalFilename
            );

            if (distinctSymbols == 0) {

                if (originalSize != 0) {
                    throw new IOException(
                            "Invalid empty Huffman tree."
                    );
                }

                try (OutputStream out =
                        new BufferedOutputStream(
                                Files.newOutputStream(output))) {
                    // Create an empty extracted file.
                }

            } else {

                if (originalSize == 0) {
                    throw new IOException(
                            "Invalid non-empty Huffman tree."
                    );
                }

                long maxNodes =
                        2L * distinctSymbols - 1;

                HuffmanNode root =
                        readTree(
                                in,
                                (int) maxNodes,
                                0
                        );

                try (
                    OutputStream out =
                        new BufferedOutputStream(
                            Files.newOutputStream(output),
                            BUFFER_SIZE
                        )
                ) {

                    decodeFile(
                            in,
                            out,
                            root,
                            originalSize,
                            n
                    );
                }
            }
        }

        long endTime = System.nanoTime();

        double time =
                (endTime - startTime) / 1_000_000_000.0;

        System.out.println("Decompression completed.");

        System.out.println("Extracted file: " + output);

        System.out.printf(
                "Decompression time: %.3f seconds%n",
                time
        );
    }

    private static void decodeFile(
            InputStream compressedInput,
            OutputStream output,
            HuffmanNode root,
            long originalSize,
            int n) throws IOException {

        long remainingBytes = originalSize;

        long symbolCount =
                originalSize / n
                + (originalSize % n == 0 ? 0 : 1);

        BitReader reader =
                new BitReader(compressedInput);

        for (long i = 0; i < symbolCount; i++) {

            HuffmanNode current = root;

            // Special case: only one distinct symbol
            if (!root.isLeaf()) {

                while (!current.isLeaf()) {

                    int bit = reader.readBit();

                    if (bit == -1) {
                        throw new EOFException(
                                "Compressed data ended unexpectedly."
                        );
                    }

                    current = (bit == 0)
                            ? current.left
                            : current.right;

                    if (current == null) {
                        throw new IOException(
                                "Invalid Huffman path."
                        );
                    }
                }
            }

            byte[] group =
                    FileUtils.unpack(current.symbol);

            int expectedLength =
                    (int) Math.min(n, remainingBytes);

            if (group.length != expectedLength) {
                throw new IOException(
                        "Invalid decoded symbol length."
                );
            }

            output.write(group);

            remainingBytes -= group.length;
        }

        if (remainingBytes != 0) {
            throw new IOException(
                    "Decoded size does not match original size."
            );
        }
    }
}