

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Main {

    private static final int[] FLIPS = {10, 100, 1_000, 10_000, 100_000};
    private static final double[] PROBABILITIES = {0.25, 0.5, 0.75};

    public static void main(String[] args) throws IOException {
        int m = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        long seed = args.length > 1 ? Long.parseLong(args[1]) : 42L;
        Path dir = Path.of(args.length > 2 ? args[2] : "output");
        Files.createDirectories(dir);

        Simulation.Result result = Simulation.run(FLIPS, PROBABILITIES, m, seed);

        try (BufferedWriter w = Files.newBufferedWriter(dir.resolve("trials.csv"), StandardCharsets.UTF_8)) {
            w.write("flips_n,trial,p_heads,heads\n");
            for (Simulation.Trial t : result.trials()) {
                w.write(String.format(Locale.ROOT, "%d,%d,%s,%d%n", t.flips(), t.trial(), t.p(), t.heads()));
            }
        }

        try (BufferedWriter w = Files.newBufferedWriter(dir.resolve("summary.csv"), StandardCharsets.UTF_8)) {
            w.write("flips_n,p_heads,trials_m,mean_heads,expected_np,percent_error,std_dev\n");
            for (Simulation.Summary s : result.summaries()) {
                w.write(String.format(Locale.ROOT, "%d,%s,%d,%.2f,%.2f,%.3f,%.2f%n",
                        s.flips(), s.p(), s.trials(), s.meanHeads(), s.expected(), s.percentError(), s.stdDev()));
            }
        }

        System.out.printf(Locale.ROOT, "m = %d trials per (n, p), seed = %d%n%n", m, seed);
        System.out.printf(Locale.ROOT, "%8s %6s %12s %12s %9s %9s%n", "n", "p", "mean heads", "expected np", "% error", "std dev");
        for (Simulation.Summary s : result.summaries()) {
            System.out.printf(Locale.ROOT, "%8d %6.2f %12.1f %12.1f %9.3f %9.2f%n",
                    s.flips(), s.p(), s.meanHeads(), s.expected(), s.percentError(), s.stdDev());
        }
        System.out.println("\nWrote " + dir.resolve("trials.csv") + " and " + dir.resolve("summary.csv"));
    }
}
