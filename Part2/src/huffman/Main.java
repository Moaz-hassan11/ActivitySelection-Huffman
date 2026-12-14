package Part2.src.huffman;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    private static final String STUDENT_ID = "23010858";

    public static void main(String[] args) {

        if (args.length < 2) {
            printUsage();
            return;
        }

        String mode = args[0].toLowerCase();

        Path input = Paths.get(args[1]).toAbsolutePath();

        try {

            if (!Files.isRegularFile(input)) {
                throw new IllegalArgumentException(
                        "Input file does not exist: " + input
                );
            }

            switch (mode) {

                case "c":

                    if (args.length != 3) {
                        printUsage();
                        return;
                    }

                    int n;

                    try {
                        n = Integer.parseInt(args[2]);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException(
                                "n must be an integer."
                        );
                    }

                    if (n < 1 || n > 5) {
                        throw new IllegalArgumentException(
                                "n must be between 1 and 5."
                        );
                    }

                    HuffmanCodec.compress(
                            input,
                            STUDENT_ID,
                            n
                    );

                    break;

                case "d":

                    if (args.length != 2) {
                        printUsage();
                        return;
                    }

                    HuffmanCodec.decompress(input);

                    break;

                default:

                    System.out.println(
                            "Invalid operation: " + mode
                    );

                    printUsage();
            }

        } catch (Exception e) {

            System.err.println(
                    "Error: " + e.getMessage()
            );
        }
    }

    private static void printUsage() {

        System.out.println("Huffman Compression:");

        System.out.println(
                "java -jar huffman_<ID>.jar c <input_file> <n>"
        );

        System.out.println();

        System.out.println("Huffman Decompression:");

        System.out.println(
                "java -jar huffman_<ID>.jar d <compressed_file>"
        );
    }
}