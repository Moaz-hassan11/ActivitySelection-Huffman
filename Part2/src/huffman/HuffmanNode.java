package Part2.src.huffman;

public class HuffmanNode implements Comparable<HuffmanNode> {

    final long symbol;
    final long frequency;

    final HuffmanNode left;
    final HuffmanNode right;

    // Leaf node
    public HuffmanNode(long symbol, long frequency) {
        this.symbol = symbol;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    // Internal node
    public HuffmanNode(
            HuffmanNode left,
            HuffmanNode right) {

        this.symbol = 0;
        this.frequency = left.frequency + right.frequency;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    @Override
    public int compareTo(HuffmanNode other) {
        return Long.compare(this.frequency, other.frequency);
    }
}