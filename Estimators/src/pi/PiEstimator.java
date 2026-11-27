package pi;

public interface PiEstimator {
    //Estimate Pi using the selected strategy
    PiResult estimatePi(long numSamples);

    //Return the strategy name
    String getName();
}
