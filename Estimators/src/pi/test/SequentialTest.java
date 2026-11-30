package pi.test;
import pi.PiResult;
import pi.SequentialPiEstimator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SequentialTest {

    @Test
    void testElapsedMillis() {
        PiResult result = new PiResult(1000,786,3.144,4,2,250000000L);// arrange
        double expected = 250.0;
        double actual = result.getElapsedMillis();// act
        assertEquals(expected,actual,0.000001);// assert
    }

    @Test
    void testSequential() {
        SequentialPiEstimator estimator = new SequentialPiEstimator();// arrange
        long points = 1000000;
        PiResult result = estimator.estimatePi(points);// act

        assertEquals(points,result.getTotalPoints());// assert
        assertEquals(1,result.getNumTasks());
        assertEquals(1,result.getNumThreads());
        assertTrue(result.getTotalHits() >= 0);
        assertTrue(result.getTotalHits() <= points);
        assertEquals(4.0 * result.getTotalHits()/points,result.getPiEstimate(),0.000001);
        assertEquals(Math.PI,result.getPiEstimate(),0.02);
        assertTrue(result.getElapsedMillis() >= 0);
    }

    @Test
    void testInvalidPoints() {
        SequentialPiEstimator estimator = new SequentialPiEstimator();// arrange
        assertThrows(IllegalArgumentException.class,() -> estimator.estimatePi(0));// act & assert
        assertThrows(IllegalArgumentException.class,() -> estimator.estimatePi(-100));
    }
}