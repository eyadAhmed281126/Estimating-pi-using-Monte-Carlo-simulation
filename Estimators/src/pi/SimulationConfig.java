package pi;

public class SimulationConfig {
    private SimulationConfig() {}

    public static final long[] sample_sizes = {
            1000000L,
            10000000L,
            100000000L,
            1000000000L
    };

    public static final int available_cores = Runtime.getRuntime().availableProcessors();
    public static final int[] Threads_count = {1,2,3,4};

    public static final int warmup_runs = 3;
    public static final int measured_runs = 5;

    public static final long DEFAULT_SAMPLES = 100_000_000L;

}
