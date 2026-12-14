package Part2.src.huffman;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanTree {

    public static class Code {
        public final BigInteger bits;
        public final int length;

        public Code(BigInteger bits, int length) {
            this.bits = bits;
            this.length = length;
        }
    }

    // Build Huffman tree using a minimum priority queue
    public static HuffmanNode build(
            Map<Long, Long> frequencies) {

        if (frequencies.isEmpty()) {
            return null;
        }

        PriorityQueue<HuffmanNode> pq =
                new PriorityQueue<>(frequencies.size());

        for (Map.Entry<Long, Long> entry
                : frequencies.entrySet()) {

            pq.add(new HuffmanNode(
                    entry.getKey(),
                    entry.getValue()
            ));
        }

        while (pq.size() > 1) {

            HuffmanNode first = pq.poll();
            HuffmanNode second = pq.poll();

            HuffmanNode parent =
                    new HuffmanNode(first, second);

            pq.add(parent);
        }

        return pq.poll();
    }

    // Generate Huffman codewords
    public static Map<Long, Code> generateCodes(
            HuffmanNode root) {

        Map<Long, Code> codes = new HashMap<>();

        if (root != null) {
            generateCodes(
                    root,
                    BigInteger.ZERO,
                    0,
                    codes
            );
        }

        return codes;
    }

    private static void generateCodes(
            HuffmanNode node,
            BigInteger bits,
            int length,
            Map<Long, Code> codes) {

        if (node.isLeaf()) {

            // Handle the special case of one unique symbol
            if (length == 0) {
                codes.put(
                        node.symbol,
                        new Code(BigInteger.ZERO, 1)
                );
            } else {
                codes.put(
                        node.symbol,
                        new Code(bits, length)
                );
            }

            return;
        }

        // Left edge = 0
        generateCodes(
                node.left,
                bits.shiftLeft(1),
                length + 1,
                codes
        );

        // Right edge = 1
        generateCodes(
                node.right,
                bits.shiftLeft(1).or(BigInteger.ONE),
                length + 1,
                codes
        );
    }
}