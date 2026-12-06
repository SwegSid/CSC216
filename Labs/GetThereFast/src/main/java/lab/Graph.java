package lab;

import java.util.Arrays;

public final class Graph {

    private final int nodeCount;
    private final int[] head;   // head[u] = index of u's first outgoing edge, or -1
    private int[] next;         // next[e] = next edge out of the same node, or -1
    private int[] target;       // target[e] = node the edge points to
    private int[] weight;       // weight[e] = non-negative edge weight
    private int edgeCount;

    public Graph(int nodeCount) {
        if (nodeCount < 0) {
            throw new IllegalArgumentException("nodeCount must be non-negative");
        }
        this.nodeCount = nodeCount;
        this.head = new int[nodeCount];
        Arrays.fill(head, -1);
        this.next = new int[16];
        this.target = new int[16];
        this.weight = new int[16];
    }

    public int nodeCount() {
        return nodeCount;
    }

    public int edgeCount() {
        return edgeCount;
    }

    /** Adds a directed edge from to to. Dijkstra requires weight >= 0. */
    public void addEdge(int from, int to, int weight) {
        checkNode(from);
        checkNode(to);
        if (weight < 0) {
            throw new IllegalArgumentException("negative weight: " + weight);
        }
        if (edgeCount == next.length) {
            int cap = edgeCount << 1;
            next = Arrays.copyOf(next, cap);
            target = Arrays.copyOf(target, cap);
            this.weight = Arrays.copyOf(this.weight, cap);
        }
        next[edgeCount] = head[from];
        target[edgeCount] = to;
        this.weight[edgeCount] = weight;
        head[from] = edgeCount++;
    }

    public void addUndirectedEdge(int a, int b, int weight) {
        addEdge(a, b, weight);
        addEdge(b, a, weight);
    }

    void checkNode(int u) {
        if (u < 0 || u >= nodeCount) {
            throw new IllegalArgumentException("node " + u + " is not in [0, " + nodeCount + ")");
        }
    }

    // Edge iteration used by Dijkstra:  for (e = firstEdge(u); e != -1; e = nextEdge(e))
    int firstEdge(int u) {
        return head[u];
    }

    int nextEdge(int e) {
        return next[e];
    }

    int edgeTarget(int e) {
        return target[e];
    }

    int edgeWeight(int e) {
        return weight[e];
    }
}
