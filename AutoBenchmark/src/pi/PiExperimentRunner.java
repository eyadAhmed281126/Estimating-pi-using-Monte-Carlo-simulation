
package pi;

import java.util.ArrayList;
import java.util.List;

public class PiExperimentRunner {

    // Strategy Selection
    private enum StrategyType {
        SEQUENTIAL,
        PARALLEL
    }

    // Create the required estimator based on the selected strategy
    private PiEstimator createEstimator(
            StrategyType strategyType,
            int numTasks,
            int numThreads) {

        switch (strategyType) {

            case SEQUENTIAL:
                return new SequentialPiEstimator();

            case PARALLEL:
                return new ParallelPiEstimator(
                        numTasks,
                        numThreads
                );

            default:
                throw new IllegalArgumentException(
                        "Unknown strategy type"
                );
        }
    }

    // Validate experiment parameters
    private void validateRunParameters(
            PiEstimator estimator,
            long numSamples,
            int warmupRuns,
            int measuredRuns) {

        if (estimator == null) {
            throw new IllegalArgumentException(
                    "Estimator cannot be null"
            );
        }

        if (numSamples <= 0) {
            throw new IllegalArgumentException(
                    "Number of samples must be greater than zero"
            );
        }

        if (warmupRuns < 0) {
            throw new IllegalArgumentException(
                    "Warmup runs cannot be negative"
            );
        }

        if (measuredRuns <= 0) {
            throw new IllegalArgumentException(
                    "Measured runs must be greater than zero"
            );
        }
    }

    // Run warm-up iterations
    private void runWarmup(
            PiEstimator estimator,
            long numSamples,
            int warmupRuns) {

        for (int i = 0; i < warmupRuns; i++) {
            estimator.estimatePi(numSamples);
        }
    }

    // Run measured experiments
    private List<PiResult> runMeasuredRuns(
            PiEstimator estimator,
            long numSamples,
            int measuredRuns) {

        List<PiResult> results = new ArrayList<>();

        for (int i = 0; i < measuredRuns; i++) {
            PiResult result = estimator.estimatePi(numSamples);
            results.add(result);
        }

        return results;
    }

    // Calculate average execution time in milliseconds
    private double calculateAverageTimeMillis(
            List<PiResult> results) {

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Results list cannot be empty"
            );
        }

        double totalNanos = 0;

        for (PiResult result : results) {
            totalNanos += result.getElapsedNanos();
        }

        double averageNanos = totalNanos / results.size();

        return averageNanos / 1_000_000.0;
    }

    // Calculate average absolute error
    private double calculateAverageError(
            List<PiResult> results) {

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Results list cannot be empty"
            );
        }

        double totalError = 0;

        for (PiResult result : results) {
            totalError += result.getAbsoluteError();
        }

        return totalError / results.size();
    }

    // Calculate average Pi estimation
    private double calculateAveragePi(
            List<PiResult> results) {

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Results list cannot be empty"
            );
        }

        double totalPi = 0;

        for (PiResult result : results) {
            totalPi += result.getPiEstimate();
        }

        return totalPi / results.size();
    }

    // Create an experiment summary
    private ExperimentSummary createSummary(
            PiEstimator estimator,
            long numSamples,
            List<PiResult> results) {

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Results list cannot be empty"
            );
        }

        PiResult firstResult = results.get(0);

        return new ExperimentSummary(
                numSamples,
                estimator.getName(),
                firstResult.getNumTasks(),
                firstResult.getNumThreads(),
                calculateAverageTimeMillis(results),
                calculateAverageError(results),
                calculateAveragePi(results)
        );
    }

    // Calculate speedup of parallel execution
    private void calculateSpeedup(
            ExperimentSummary sequentialSummary,
            ExperimentSummary parallelSummary) {

        double sequentialTime =
                sequentialSummary.getAverageTimeMillis();

        double parallelTime =
                parallelSummary.getAverageTimeMillis();

        if (sequentialTime <= 0 || parallelTime <= 0) {
            throw new IllegalArgumentException(
                    "Execution times must be greater than zero"
            );
        }

        double speedup = sequentialTime / parallelTime;

        parallelSummary.setSpeedup(speedup);
    }

    // Run one complete experiment
    public ExperimentSummary runExperiment(
            PiEstimator estimator,
            long numSamples,
            int warmupRuns,
            int measuredRuns) {

        validateRunParameters(
                estimator,
                numSamples,
                warmupRuns,
                measuredRuns
        );

        runWarmup(estimator, numSamples, warmupRuns);

        List<PiResult> results =
                runMeasuredRuns(estimator, numSamples, measuredRuns);

        return createSummary(estimator, numSamples, results);
    }

    // Validate all benchmark configurations
    private void validateConfigurations(
            long[] sampleSizes,
            int[] taskCounts,
            int[] threadCounts,
            int warmupRuns,
            int measuredRuns) {

        if (sampleSizes == null || sampleSizes.length == 0) {
            throw new IllegalArgumentException(
                    "Sample sizes cannot be null or empty"
            );
        }

        if (taskCounts == null || taskCounts.length == 0) {
            throw new IllegalArgumentException(
                    "Task counts cannot be null or empty"
            );
        }

        if (threadCounts == null || threadCounts.length == 0) {
            throw new IllegalArgumentException(
                    "Thread counts cannot be null or empty"
            );
        }

        for (long samples : sampleSizes) {
            if (samples <= 0) {
                throw new IllegalArgumentException(
                        "All sample sizes must be greater than zero"
                );
            }
        }

        for (int tasks : taskCounts) {
            if (tasks <= 0) {
                throw new IllegalArgumentException(
                        "All task counts must be greater than zero"
                );
            }
        }

        for (int threads : threadCounts) {
            if (threads <= 0) {
                throw new IllegalArgumentException(
                        "All thread counts must be greater than zero"
                );
            }
        }

        if (warmupRuns < 0) {
            throw new IllegalArgumentException(
                    "Warmup runs cannot be negative"
            );
        }

        if (measuredRuns <= 0) {
            throw new IllegalArgumentException(
                    "Measured runs must be greater than zero"
            );
        }
    }

    // Run all benchmark experiments
    public List<ExperimentSummary> runAllExperiments(
            long[] sampleSizes,
            int[] taskCounts,
            int[] threadCounts,
            int warmupRuns,
            int measuredRuns) {

        validateConfigurations(
                sampleSizes,
                taskCounts,
                threadCounts,
                warmupRuns,
                measuredRuns
        );

        List<ExperimentSummary> summaries = new ArrayList<>();

        for (long numSamples : sampleSizes) {

            // 1. Run Sequential Baseline
            PiEstimator sequentialEstimator =
                    createEstimator(
                            StrategyType.SEQUENTIAL,
                            1,
                            1
                    );

            ExperimentSummary sequentialSummary =
                    runExperiment(
                            sequentialEstimator,
                            numSamples,
                            warmupRuns,
                            measuredRuns
                    );

            summaries.add(sequentialSummary);

            // 2. Run Parallel Configurations
            for (int numTasks : taskCounts) {

                for (int numThreads : threadCounts) {

                    PiEstimator parallelEstimator =
                            createEstimator(
                                    StrategyType.PARALLEL,
                                    numTasks,
                                    numThreads
                            );

                    ExperimentSummary parallelSummary =
                            runExperiment(
                                    parallelEstimator,
                                    numSamples,
                                    warmupRuns,
                                    measuredRuns
                            );

                    // 3. Calculate Speedup
                    calculateSpeedup(
                            sequentialSummary,
                            parallelSummary
                    );

                    summaries.add(parallelSummary);
                }
            }
        }

        return summaries;
    }

    // Print benchmark results
    public void printResults(
            List<ExperimentSummary> summaries) {

        if (summaries == null || summaries.isEmpty()) {
            throw new IllegalArgumentException(
                    "Summaries cannot be null or empty"
            );
        }

        System.out.println(
                "\n========== BENCHMARK RESULTS =========="
        );

        System.out.printf(
                "%-15s %-15s %-10s %-10s %-18s %-15s %-15s %-10s%n",
                "Samples",
                "Estimator",
                "Tasks",
                "Threads",
                "Avg Time (ms)",
                "Avg Error",
                "Avg Pi",
                "Speedup"
        );

        System.out.println(
                "---------------------------------------------------------------------------------------------------------"
        );

        for (ExperimentSummary summary : summaries) {

            // Display "-" for Sequential because speedup is not applicable
            String speedupDisplay =
                    summary.getEstimatorName().equals("Sequential")
                            ? "-"
                            : String.format("%.2f", summary.getSpeedup());

            System.out.printf(
                    "%-15d %-15s %-10d %-10d %-18.3f %-15.8f %-15.10f %-10s%n",
                    summary.getNumSamples(),
                    summary.getEstimatorName(),
                    summary.getNumTasks(),
                    summary.getNumThreads(),
                    summary.getAverageTimeMillis(),
                    summary.getAverageError(),
                    summary.getAveragePi(),
                    speedupDisplay
            );
        }

        System.out.println(
                "========================================"
        );
    }
}
