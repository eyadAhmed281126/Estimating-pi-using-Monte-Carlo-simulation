package pi;

public class ExperimentSummary {

    // Experiment Configuration
    private final long numSamples;
    private final String estimatorName;
    private final int numTasks;
    private final int numThreads;

    // Performance Metrics
    private final double averageTimeMillis;
    private final double averageError;
    private final double averagePi;

    // Speedup
    private double speedup;


    // Constructor
    public ExperimentSummary(long numSamples,
                             String estimatorName,
                             int numTasks,
                             int numThreads,
                             double averageTimeMillis,
                             double averageError,
                             double averagePi) {

        this.numSamples = numSamples;
        this.estimatorName = estimatorName;
        this.numTasks = numTasks;
        this.numThreads = numThreads;

        this.averageTimeMillis = averageTimeMillis;
        this.averageError = averageError;
        this.averagePi = averagePi;

        this.speedup = 0.0;
    }

    // Getters

    public long getNumSamples() {
        return numSamples;
    }

    public String getEstimatorName() {
        return estimatorName;
    }

    public int getNumTasks() {
        return numTasks;
    }

    public int getNumThreads() {
        return numThreads;
    }

    public double getAverageTimeMillis() {
        return averageTimeMillis;
    }

    public double getAverageError() {
        return averageError;
    }

    public double getAveragePi() {
        return averagePi;
    }

    public double getSpeedup() {
        return speedup;
    }


// Setter

    public void setSpeedup(double speedup) {
        this.speedup = speedup;
    }
}