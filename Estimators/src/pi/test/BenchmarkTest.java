package pi.test;
import pi.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BenchmarkTest {

    @Test
    void testBenchmark() {
        PiExperimentRunner runner = new PiExperimentRunner();// arrange
        long[] samples = {10000};
        int[] tasks = {2,4};
        int[] threads = {1,2};
        List<ExperimentSummary> results = runner.runAllExperiments(samples,tasks,threads,1,3);// act

        assertEquals(5,results.size());// assert
        double sequentialTime = results.get(0).getAverageTimeMillis();

        for(ExperimentSummary result : results) {
            assertTrue(result.getAverageTimeMillis() > 0);
            assertTrue(result.getAveragePi() >= 0);
            assertTrue(result.getAveragePi() <= 4);
            assertTrue(result.getAverageError() >= 0);
            if(!result.getEstimatorName().equals("Sequential")) {
                double expected = sequentialTime/result.getAverageTimeMillis();
                assertEquals(expected,result.getSpeedup(),0.000001);
            }
        }
    }

    @Test
    void testAvg() {
        PiExperimentRunner runner = new PiExperimentRunner();// arrange

        PiEstimator estimator = new PiEstimator() {
            int i = 0;
            long[] hits = {900,775,800,780};
            long[] times = {100000000L,10000000L,20000000L,30000000L};

            public PiResult estimatePi(long points) {
                long h = hits[i];
                return new PiResult(points,h,4.0*h/points,1,1,times[i++]);
            }

            public String getName() {
                return "Sequential";
            }
        };

        ExperimentSummary result = runner.runExperiment(estimator,1000,1,3);// act

        assertEquals(20.0,result.getAverageTimeMillis(),0.000001);// assert
        assertEquals(3.14,result.getAveragePi(),0.000001);
        assertEquals(0.04053088,result.getAverageError(),0.000001);
    }
}