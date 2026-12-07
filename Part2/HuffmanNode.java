package Part2;

public class HuffmanNode implements Comparable<HuffmanNode> {
    final String symbol;
    final long frequency;
    final HuffmanNode left;
    final HuffmanNode right;

    public HuffmanNode(String symbol, long frequency,
                       HuffmanNode left, HuffmanNode right) {
        this.symbol = symbol;
        this.frequency = frequency;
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
