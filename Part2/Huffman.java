package Part2;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class Huffman {

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            return;
        }

        String mode = args[0].toLowerCase();
        Path input = Paths.get(args[1]);

        try {
            if (mode.equals("c")) {
                if (args.length != 3) {
                    printUsage();
                    return;
                }

                int n = Integer.parseInt(args[2]);
                Map<String, Long> frequencies =
                        HuffmanUtils.collectFrequencies(input, n);

                HuffmanNode tree = HuffmanUtils.buildTree(frequencies);
                Map<String, String> codes =
                        HuffmanUtils.generateCodes(tree);

                System.out.println("Input: " + input);
                System.out.println("Bytes per symbol: " + n);
                System.out.println("Distinct symbols: " + frequencies.size());
                System.out.println("Generated Huffman codewords: " + codes.size());
                System.out.println("Initial frequency collection and tree construction completed.");

                // TODO: Write the codebook/tree and encoded bits to the .hc file.
                // TODO: Print compression ratio and compression time.

            } else if (mode.equals("d")) {
                System.out.println("Decompression stage is not implemented yet.");
                // TODO: Read the stored tree/codebook and decode the compressed file.
                // TODO: Write extracted.<original-name> beside the input file.
                // TODO: Print decompression time.

            } else {
                printUsage();
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void printUsage() {
        System.out.println("Compression:   java Huffman c <input_file> <n>");
        System.out.println("Decompression: java Huffman d <compressed_file>");
    }
}
