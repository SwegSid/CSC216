

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public final class Simulation {

    private Simulation() {}

    /** One trial: n flips of a coin with P(heads) = p, and how many came up heads. */
    public record Trial(int flips, int trial, double p, int heads) {}

    /** Aggregate of the m trials for one (n, p) pair. */
    public record Summary(int flips, double p, int trials, double meanHeads, double expected,
                          double percentError, double stdDev) {}

    public record Result(List<Trial> trials, List<Summary> summaries) {}

    /** Flips a biased coin n times and returns the number of heads. */
    public static int countHeads(int n, double p, Random rng) {
        int heads = 0;
        for (int i = 0; i < n; i++) {
            if (rng.nextDouble() < p) {
                heads++;
            }
        }
        return heads;
    }

    public static Result run(int[] flipCounts, double[] probabilities, int m, long seed) {
        if (m < 1) {
            throw new IllegalArgumentException("m must be at least 1");
        }
        Random rng = new Random(seed);
        List<Trial> trials = new ArrayList<>();
        List<Summary> summaries = new ArrayList<>();

        for (double p : probabilities) {
            for (int n : flipCounts) {
                long sum = 0;
                int[] heads = new int[m];
                for (int t = 1; t <= m; t++) {
                    heads[t - 1] = countHeads(n, p, rng);
                    sum += heads[t - 1];
                    trials.add(new Trial(n, t, p, heads[t - 1]));
                }
                double mean = (double) sum / m;
                double expected = n * p;
                double sq = 0;
                for (int h : heads) {
                    sq += (h - mean) * (h - mean);
                }
                double sd = m > 1 ? Math.sqrt(sq / (m - 1)) : 0.0;
                double pctError = expected == 0 ? 0.0 : 100.0 * (mean - expected) / expected;
                summaries.add(new Summary(n, p, m, mean, expected, pctError, sd));
            }
        }
        return new Result(trials, summaries);
    }
}
