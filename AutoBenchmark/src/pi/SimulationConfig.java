
package pi;

public class SimulationConfig {

    private SimulationConfig() {}

    public static final long[] sampleSizes = {
            100_000L,
            1_000_000L,
            5_000_000L
    };

    public static final int availableCores =
            Runtime.getRuntime().availableProcessors();

    public static final int[] threadCounts = {1, 2, 4};
    public static final int[] taskCounts = {2, 4, 8};

    public static final int warmupRuns = 1;
    public static final int measuredRuns = 3;

    public static final long DEFAULT_SAMPLES = 100_000_000L;
}
