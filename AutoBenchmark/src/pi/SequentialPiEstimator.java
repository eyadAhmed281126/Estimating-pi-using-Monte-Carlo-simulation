package pi;
import java.util.concurrent.ThreadLocalRandom;

public class SequentialPiEstimator implements PiEstimator{
    @Override
    public PiResult estimatePi(long numSamples){
        if(numSamples <= 0){
            throw new IllegalArgumentException("Invalid samples");
        }
        long startTime = System.nanoTime();
        long hits = 0;
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for(long i = 0; i<numSamples; i++){
            double x = random.nextDouble();
            double y = random.nextDouble();

            if(x*x + y*y <= 1){
                hits++;
            }
        }

        long elapsedNanos = System.nanoTime() - startTime;
        double piEstimate = 4.0 * hits / numSamples;

        PiResult result = new PiResult(numSamples, hits, piEstimate, 1, 1, elapsedNanos);
        validateResult(result);
        return result;
    }

    private void validateResult(PiResult result) {
        double pi = result.getPiEstimate();
        if (Double.isNaN(pi) || pi < 0.0 || pi > 4.0) {
            throw new IllegalStateException("Invalid Pi estimate calculated: " + pi);
        }
    }

    @Override
    public String getName(){
        return "Sequential";
    }
}
