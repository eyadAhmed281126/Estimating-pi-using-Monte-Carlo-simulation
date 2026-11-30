package pi;

import java.util.List;

public class BenchmarkMain {

    public static void main(String[] args) {

        System.out.println("Available CPU Cores: " +
                SimulationConfig.availableCores);

        PiExperimentRunner runner =
                new PiExperimentRunner();

        List<ExperimentSummary> results =
                runner.runAllExperiments(
                        SimulationConfig.sampleSizes,
                        SimulationConfig.taskCounts,
                        SimulationConfig.threadCounts,
                        SimulationConfig.warmupRuns,
                        SimulationConfig.measuredRuns
                );

        runner.printResults(results);
    }
}
