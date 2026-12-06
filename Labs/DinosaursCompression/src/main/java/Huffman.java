
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;


public final class Huffman {

    private Huffman() {}

    /** One row of the table: a symbol, how often it occurs, and its bit-string code. */
    public record TableEntry(int codePoint, long frequency, String code) {}

    /** The two outputs of compression. */
    public record Compressed(List<TableEntry> table, String bits) {}

    // ------------------------------------------------------------ compression

    private static final class Node implements Comparable<Node> {
        final int codePoint; // -1 for internal nodes
        final long frequency;
        final long order;    // creation order, makes tie-breaking (and so the codes) deterministic
        final Node left;
        final Node right;

        Node(int codePoint, long frequency, long order, Node left, Node right) {
            this.codePoint = codePoint;
            this.frequency = frequency;
            this.order = order;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() {
            return left == null;
        }

        @Override
        public int compareTo(Node o) {
            int c = Long.compare(frequency, o.frequency);
            return c != 0 ? c : Long.compare(order, o.order);
        }
    }

    private record Frame(Node node, String code) {}

    public static Compressed compress(String text) {
        Map<Integer, Long> frequencies = new TreeMap<>();
        text.codePoints().forEach(cp -> frequencies.merge(cp, 1L, Long::sum));
        if (frequencies.isEmpty()) {
            return new Compressed(List.of(), "");
        }

        PriorityQueue<Node> queue = new PriorityQueue<>();
        long order = 0;
        for (Map.Entry<Integer, Long> e : frequencies.entrySet()) {
            queue.add(new Node(e.getKey(), e.getValue(), order++, null, null));
        }
        while (queue.size() > 1) {
            Node a = queue.poll();
            Node b = queue.poll();
            queue.add(new Node(-1, a.frequency + b.frequency, order++, a, b));
        }
        Node root = queue.poll();

        Map<Integer, String> codes = new HashMap<>();
        if (root.isLeaf()) {
            codes.put(root.codePoint, "0"); // only one distinct symbol: give it a 1-bit code
        } else {
            ArrayDeque<Frame> stack = new ArrayDeque<>();
            stack.push(new Frame(root, ""));
            while (!stack.isEmpty()) {
                Frame f = stack.pop();
                if (f.node().isLeaf()) {
                    codes.put(f.node().codePoint, f.code());
                } else {
                    stack.push(new Frame(f.node().right, f.code() + "1"));
                    stack.push(new Frame(f.node().left, f.code() + "0"));
                }
            }
        }

        List<TableEntry> table = new ArrayList<>(frequencies.size());
        for (Map.Entry<Integer, Long> e : frequencies.entrySet()) {
            table.add(new TableEntry(e.getKey(), e.getValue(), codes.get(e.getKey())));
        }

        StringBuilder bits = new StringBuilder();
        text.codePoints().forEach(cp -> bits.append(codes.get(cp)));
        return new Compressed(table, bits.toString());
    }

    // ----------------------------------------------------------- decompression

    private static final class TrieNode {
        TrieNode zero;
        TrieNode one;
        int codePoint = -1; // >= 0 marks a leaf
    }

    public static String decompress(String bits, List<TableEntry> table) {
        TrieNode root = buildTrie(table);

        StringBuilder out = new StringBuilder();
        TrieNode node = root;
        for (int i = 0; i < bits.length(); i++) {
            char c = bits.charAt(i);
            if (c == '0') {
                node = node.zero;
            } else if (c == '1') {
                node = node.one;
            } else {
                throw new IllegalArgumentException("bit string contains '" + c + "' at index " + i);
            }
            if (node == null) {
                throw new IllegalArgumentException("bit string does not match the table (index " + i + ")");
            }
            if (node.codePoint >= 0) {
                out.appendCodePoint(node.codePoint);
                node = root;
            }
        }
        if (node != root) {
            throw new IllegalArgumentException("bit string ends in the middle of a code");
        }
        return out.toString();
    }

    private static TrieNode buildTrie(List<TableEntry> table) {
        TrieNode root = new TrieNode();
        for (TableEntry e : table) {
            String code = e.code();
            if (code.isEmpty()) {
                throw new IllegalArgumentException("empty code for code point " + e.codePoint());
            }
            TrieNode node = root;
            for (int i = 0; i < code.length(); i++) {
                if (node.codePoint >= 0) {
                    throw new IllegalArgumentException("codes are not prefix-free: " + code);
                }
                char c = code.charAt(i);
                if (c == '0') {
                    if (node.zero == null) {
                        node.zero = new TrieNode();
                    }
                    node = node.zero;
                } else if (c == '1') {
                    if (node.one == null) {
                        node.one = new TrieNode();
                    }
                    node = node.one;
                } else {
                    throw new IllegalArgumentException("code contains '" + c + "': " + code);
                }
            }
            if (node.codePoint >= 0 || node.zero != null || node.one != null) {
                throw new IllegalArgumentException("codes are not prefix-free: " + code);
            }
            node.codePoint = e.codePoint();
        }
        return root;
    }
}
