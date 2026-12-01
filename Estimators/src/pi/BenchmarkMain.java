
package pi;

import java.util.List;
import java.io.IOException;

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

        //CSV Export
        try {
            CSVExporter.export(results, "results.csv");
        } catch (IOException e) {
            System.err.println("CSV export failed: " + e.getMessage());
        }
        ResultsVisualizer.showResults(results);
    }
}
