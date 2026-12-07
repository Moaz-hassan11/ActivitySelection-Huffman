package Part2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanUtils {

    // Collect frequencies of consecutive groups containing up to n bytes.
    // Base64 is used as a convenient representation of arbitrary byte groups.
    public static Map<String, Long> collectFrequencies(Path input, int n)
            throws IOException {
        if (n <= 0) {
            throw new IllegalArgumentException("The group size n must be positive.");
        }

        byte[] data = Files.readAllBytes(input);
        Map<String, Long> frequencies = new HashMap<>();

        for (int offset = 0; offset < data.length; offset += n) {
            int length = Math.min(n, data.length - offset);
            byte[] group = new byte[length];
            System.arraycopy(data, offset, group, 0, length);

            String symbol = Base64.getEncoder().encodeToString(group);
            frequencies.merge(symbol, 1L, Long::sum);
        }

        return frequencies;
    }

    public static HuffmanNode buildTree(Map<String, Long> frequencies) {
        PriorityQueue<HuffmanNode> queue = new PriorityQueue<>();

        for (Map.Entry<String, Long> entry : frequencies.entrySet()) {
            queue.add(new HuffmanNode(entry.getKey(), entry.getValue(), null, null));
        }

        if (queue.isEmpty()) {
            return null;
        }

        while (queue.size() > 1) {
            HuffmanNode first = queue.poll();
            HuffmanNode second = queue.poll();

            HuffmanNode parent = new HuffmanNode(
                    null,
                    first.frequency + second.frequency,
                    first,
                    second
            );

            queue.add(parent);
        }

        return queue.poll();
    }

    public static Map<String, String> generateCodes(HuffmanNode root) {
        Map<String, String> codes = new HashMap<>();
        if (root != null) {
            generateCodes(root, "", codes);
        }
        return codes;
    }

    private static void generateCodes(HuffmanNode node, String prefix,
                                      Map<String, String> codes) {
        if (node.isLeaf()) {
            // A one-symbol input still needs a non-empty code.
            codes.put(node.symbol, prefix.isEmpty() ? "0" : prefix);
            return;
        }

        generateCodes(node.left, prefix + "0", codes);
        generateCodes(node.right, prefix + "1", codes);
    }
}
