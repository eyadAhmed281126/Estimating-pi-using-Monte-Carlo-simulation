
package pi;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class CSVExporter {

    public static void export(
            List<ExperimentSummary> results,
            String fileName) throws IOException {

        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(fileName))) {

            writer.println(
                "Samples,Estimator,Tasks,Threads," +
                "Avg Time (ms),Avg Error,Avg Pi,Speedup"
            );

            for (ExperimentSummary result : results) {

                writer.printf(
                    Locale.US,
                    "%d,\"%s\",%d,%d,%.6f,%.10f,%.10f,%s%n",
                    result.getNumSamples(),
                    result.getEstimatorName(),
                    result.getNumTasks(),
                    result.getNumThreads(),
                    result.getAverageTimeMillis(),
                    result.getAverageError(),
                    result.getAveragePi(),
                    result.getEstimatorName().equals("Sequential")
                        ? ""
                        : String.format(
                            Locale.US, "%.4f",
                            result.getSpeedup())
                );
            }

            if (writer.checkError()) {
                throw new IOException("CSV writing failed");
            }

            System.out.println("CSV exported to: " + fileName);
        }
    }
}
