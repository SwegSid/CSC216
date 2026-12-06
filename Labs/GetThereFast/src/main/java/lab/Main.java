package lab;


public class Main {

    public static void main(String[] args) {
        Graph g = new Graph(5);
        edge(g, 1, 2, 1);
        edge(g, 1, 5, 1);
        edge(g, 2, 3, 1);
        edge(g, 3, 4, 1);
        edge(g, 4, 5, 1);

        System.out.printf("%-6s %-6s %s%n", "Start", "End", "Shortest path");
        int[][] queries = {{1, 2}, {1, 5}, {2, 5}, {5, 1}, {2, 1}};
        for (int[] q : queries) {
            System.out.printf("%-6d %-6d %d%n", q[0], q[1], Dijkstra.shortestPath(g, q[0] - 1, q[1] - 1));
        }
    }

    private static void edge(Graph g, int from, int to, int weight) {
        g.addEdge(from - 1, to - 1, weight);
    }
}
