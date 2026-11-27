package pi;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;

public class MonteCarloTask implements Callable<Long> {

    private final long points;

    public MonteCarloTask(long points) {
        this.points = points;
    }

    @Override
    public Long call() {
        long localHits = 0;

        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (long i = 0; i < points; i++) {
            double x = random.nextDouble();
            double y = random.nextDouble();

            if (x * x + y * y <= 1.0) {
                localHits++;
            }
        }
        return localHits;
    }
}
