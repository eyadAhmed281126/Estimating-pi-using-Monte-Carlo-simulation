package pi;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class ParallelPiEstimator implements PiEstimator {

    private final int numTasks;
    private final int numThreads;

    public ParallelPiEstimator() {
        this(SimulationConfig.available_cores, SimulationConfig.available_cores);
    }

    public ParallelPiEstimator(int numTasks, int numThreads) {
        if (numTasks <= 0)   throw new IllegalArgumentException("numTasks must be > 0");
        if (numThreads <= 0) throw new IllegalArgumentException("numThreads must be > 0");
        this.numTasks = numTasks;
        this.numThreads = numThreads;
    }

    @Override
    public PiResult estimatePi(long numSamples) {
        return estimate(numSamples, numTasks, numThreads);
    }

    @Override
    public String getName() {
        return "Parallel (" + numTasks + " tasks, " + numThreads + " threads)";
    }

    private PiResult estimate(long totalPoints, int numTasks, int numThreads) {
        validate(totalPoints, numTasks, numThreads);

        long start = System.nanoTime();

        long[] pointsPerTask = splitWorkload(totalPoints, numTasks);
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        try {
            List<Future<Long>> futures = new ArrayList<>();

            for (long points : pointsPerTask) {
                futures.add(executor.submit(new MonteCarloTask(points)));
            }

            long totalHits = 0;

            for (Future<Long> future : futures) {
                totalHits += future.get();
            }

            double pi = 4.0 * totalHits / totalPoints;

            executor.shutdown();
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

            long elapsed = System.nanoTime() - start;

            return new PiResult(
                    totalPoints, totalHits, pi,
                    numTasks, numThreads, elapsed
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Estimation was interrupted", e);

        } catch (ExecutionException e) {
            throw new RuntimeException("A Monte Carlo task failed", e.getCause());

        } finally {
            executor.shutdown();
        }
    }

    public static long[] splitWorkload(long totalPoints, int numTasks) {
        if (totalPoints <= 0 || numTasks <= 0) {
            throw new IllegalArgumentException(
                    "totalPoints and numTasks must be > 0"
            );
        }
        long[] result = new long[numTasks];
        long base = totalPoints / numTasks;
        long remainder = totalPoints % numTasks;
        for (int i = 0; i < numTasks; i++) {
            result[i] = base + (i < remainder ? 1 : 0);
        }
        return result;
    }

    private void validate(long totalPoints, int numTasks, int numThreads) {
        if (totalPoints <= 0) throw new IllegalArgumentException("totalPoints must be > 0");
        if (numTasks <= 0)    throw new IllegalArgumentException("numTasks must be > 0");
        if (numThreads <= 0)  throw new IllegalArgumentException("numThreads must be > 0");
        if (numTasks > totalPoints) throw new IllegalArgumentException("numTasks cannot exceed totalPoints");
    }
}