package lab;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;


@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class benchmark {

    @Param({"1000", "10000", "100000", "1000000"})
    public int vertices;

    @Param({"2", "8"})
    public int edgesPerVertex;

    private Graph graph;
    private int unreachable;
    private int[] starts;
    private int[] ends;
    private int next;

    @Setup
    public void setUp() {
        Random rng = new Random(42);
        graph = new Graph(vertices + 1);   // node `vertices` is isolated
        unreachable = vertices;
        long edges = (long) vertices * edgesPerVertex;
        for (long i = 0; i < edges; i++) {
            graph.addEdge(rng.nextInt(vertices), rng.nextInt(vertices), 1 + rng.nextInt(100));

        }
        starts = new int[64];
        ends = new int[64];
        for (int i = 0; i < 64; i++) {
            graph.addEdge(i, (i + 1) % vertices, 100);
            starts[i] = rng.nextInt(vertices);
            ends[i] = rng.nextInt(vertices);
        }
    }

    @Benchmark
    public long fullExploration() {
        return Dijkstra.shortestPath(graph, 0, unreachable);
    }

    @Benchmark
    public long randomQuery() {
        int i = next++ & 63;
        return Dijkstra.shortestPath(graph, starts[i], ends[i]);
    }
}
