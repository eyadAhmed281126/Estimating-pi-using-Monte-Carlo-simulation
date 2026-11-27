package pi;

public class PiResult {

    private final long totalPoints;
    private final long totalHits;
    private final double piEstimate;
    private final int numTasks;
    private final int numThreads;
    private final long elapsedNanos;

    public PiResult(long totalPoints, long totalHits, double piEstimate,
                    int numTasks, int numThreads, long elapsedNanos) {
        this.totalPoints = totalPoints;
        this.totalHits = totalHits;
        this.piEstimate = piEstimate;
        this.numTasks = numTasks;
        this.numThreads = numThreads;
        this.elapsedNanos = elapsedNanos;
    }

    public long getTotalPoints()  { return totalPoints; }
    public long getTotalHits()    { return totalHits; }
    public double getPiEstimate() { return piEstimate; }
    public int getNumTasks()      { return numTasks; }
    public int getNumThreads()    { return numThreads; }
    public long getElapsedNanos() { return elapsedNanos; }
    public double getElapsedMillis() { return elapsedNanos / 1_000_000.0; }

    public double getAbsoluteError() {
        return Math.abs(piEstimate - Math.PI);
    }

    @Override
    public String toString() {
        return String.format(
            "N=%d | tasks=%d | threads=%d | hits=%d | pi=%.6f | error=%.6f | Execution time=%.3f ms",
            totalPoints, numTasks, numThreads, totalHits,
            piEstimate, getAbsoluteError(), getElapsedMillis());
    }
}
