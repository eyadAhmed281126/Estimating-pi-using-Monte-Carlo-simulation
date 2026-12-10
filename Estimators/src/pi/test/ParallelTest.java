package pi.test;
import pi.PiResult;
import pi.ParallelPiEstimator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParallelTest {

    @Test
    void testParallel() {
        ParallelPiEstimator estimator = new ParallelPiEstimator(4,2);// arrange
        long points = 1003;
        PiResult result = estimator.estimatePi(points);// act

        assertEquals(points,result.getTotalPoints());// assert
        assertEquals(4,result.getNumTasks());
        assertEquals(2,result.getNumThreads());
        assertTrue(result.getTotalHits() >= 0);
        assertTrue(result.getTotalHits() <= points);
        assertEquals(4.0 * result.getTotalHits()/points,result.getPiEstimate(),0.000001);
        assertTrue(result.getElapsedMillis() >= 0);
    }

    @Test
    void testWorkload() {
        long[] expected = {251,251,251,250};// arrange
        long[] actual = ParallelPiEstimator.splitWorkload(1003,4);// act
        assertArrayEquals(expected,actual);// assert
        assertArrayEquals(new long[]{250,250,250,250},ParallelPiEstimator.splitWorkload(1000,4));
        assertArrayEquals(new long[]{1,1,1,1},ParallelPiEstimator.splitWorkload(4,4));
        assertArrayEquals(new long[]{1},ParallelPiEstimator.splitWorkload(1,1));
        long sum = 0;
        for(long points : actual) {
            assertTrue(points > 0);
            sum += points;
        }
        assertEquals(1003,sum);
    }

    @Test
    void testInvalidConfig() {
        ParallelPiEstimator estimator = new ParallelPiEstimator(4,2);// arrange

        assertThrows(IllegalArgumentException.class,() -> estimator.estimatePi(0));// act & assert
        assertThrows(IllegalArgumentException.class,() -> estimator.estimatePi(3));
        assertThrows(IllegalArgumentException.class,() -> new ParallelPiEstimator(0,2));
        assertThrows(IllegalArgumentException.class,() -> new ParallelPiEstimator(4,0));
    }
}