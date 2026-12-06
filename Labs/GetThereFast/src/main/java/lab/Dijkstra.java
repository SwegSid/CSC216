package lab;

import java.util.Arrays;

public final class Dijkstra {

    private Dijkstra() {}


    public static long shortestPath(Graph graph, int start, int end) {
        graph.checkNode(start);
        graph.checkNode(end);
        if (start == end) {
            return 0;
        }

        long[] dist = new long[graph.nodeCount()];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[start] = 0;

        MinHeap heap = new MinHeap(graph.nodeCount(), dist);
        heap.insertOrDecrease(start);

        while (!heap.isEmpty()) {
            int u = heap.extractMin();       // dist[u] is now final
            if (u == end) {
                return dist[u];
            }
            for (int e = graph.firstEdge(u); e != -1; e = graph.nextEdge(e)) {
                int v = graph.edgeTarget(e);
                long candidate = dist[u] + graph.edgeWeight(e);
                if (candidate < dist[v]) {
                    dist[v] = candidate;
                    heap.insertOrDecrease(v);
                }
            }
        }
        return -1;
    }

    /** Binary min-heap of node ids ordered by key[node], with a position index for decrease-key. */
    private static final class MinHeap {
        private static final int ABSENT = -1;
        private static final int DONE = -2;

        private final int[] heap;
        private final int[] pos;
        private final long[] key;
        private int size;

        MinHeap(int capacity, long[] key) {
            this.heap = new int[capacity];
            this.pos = new int[capacity];
            Arrays.fill(pos, ABSENT);
            this.key = key;
        }

        boolean isEmpty() {
            return size == 0;
        }

        /** Call after lowering key[node]: inserts the node or moves it up. */
        void insertOrDecrease(int node) {
            if (pos[node] == ABSENT) {
                heap[size] = node;
                pos[node] = size;
                siftUp(size++);
            } else {
                siftUp(pos[node]);
            }
        }

        int extractMin() {
            int top = heap[0];
            pos[top] = DONE;
            size--;
            if (size > 0) {
                heap[0] = heap[size];
                pos[heap[0]] = 0;
                siftDown(0);
            }
            return top;
        }

        private void siftUp(int i) {
            int node = heap[i];
            long k = key[node];
            while (i > 0) {
                int parent = (i - 1) >> 1;
                int p = heap[parent];
                if (key[p] <= k) {
                    break;
                }
                heap[i] = p;
                pos[p] = i;
                i = parent;
            }
            heap[i] = node;
            pos[node] = i;
        }

        private void siftDown(int i) {
            int node = heap[i];
            long k = key[node];
            while (true) {
                int child = 2 * i + 1;
                if (child >= size) {
                    break;
                }
                if (child + 1 < size && key[heap[child + 1]] < key[heap[child]]) {
                    child++;
                }
                if (key[heap[child]] >= k) {
                    break;
                }
                heap[i] = heap[child];
                pos[heap[i]] = i;
                i = child;
            }
            heap[i] = node;
            pos[node] = i;
        }
    }
}
