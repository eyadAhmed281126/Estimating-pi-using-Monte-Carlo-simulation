# Estimating π Using Monte Carlo Simulation

**CS471 — Parallel Processing | Fall 2026**  
**Project 3 — Monte Carlo π (Executors & Futures)**

## Overview

This Java project estimates π using Monte Carlo sampling and compares sequential and parallel execution. It combines an object-oriented estimator design, concurrent task execution, automated benchmarking, interactive visualization, and unit testing.

The objective is to investigate how sample size, task count, and thread count affect estimation accuracy and execution time.

## Monte Carlo Method

Random points `(x, y)` are sampled uniformly from the unit square. A point is counted as a hit if `x*x + y*y <= 1`.

```text
π estimate = 4 × totalHits / totalPoints
Absolute error = |π estimate - Math.PI|
```

As the sample size increases, the estimate converges statistically to π. The estimator's standard error decreases proportionally to `1/sqrt(N)`; individual estimates are not guaranteed to improve monotonically.

## Implementation

- **Sequential:** One thread generates and evaluates all samples.
- **Parallel:** Samples are distributed among `Callable<Long>` tasks, executed using a fixed `ExecutorService` thread pool. Each task uses `ThreadLocalRandom` and a local hit counter. The caller collects the results using `Future.get()` and aggregates the hits.
- **Strategy pattern:** `PiEstimator` defines a common contract for both implementations. `PiExperimentRunner` accepts an estimator through this interface, allowing the same benchmarking logic to be reused.
- **Balanced workload:** Integer division distributes the samples, and the remainder is assigned one point at a time to the first tasks.

## Features

- Sequential, parallel, and combined simulation modes.
- Configurable samples, tasks, threads, warm-up runs, and measured runs.
- Automated benchmarking across multiple configurations.
- Interactive Java Swing GUI and Monte Carlo points visualization.
- Four charts: π convergence, execution time, speedup, and average absolute error.
- Results table, CSV export, input validation, and error handling.
- JUnit 5 tests following the Arrange–Act–Assert approach.

## Requirements

- Java JDK 25 is the version configured in the repository's IntelliJ project settings. Ensure both `java` and `javac` are available on your PATH.
- A graphical desktop environment for the Swing application.
- JUnit Platform Console Standalone (the bundled `1.14.5` JAR), for JUnit 5 tests only.
- Visual Studio Code with Extension Pack for Java is recommended; terminal execution does not require an IDE.

Java Swing, Java2D, and the concurrency APIs are provided by the JDK. No external dataset or Maven/Gradle installation is required.

## Setup and Execution (Windows PowerShell)

Extract the submitted ZIP or clone the repository, then open the project root (the folder containing `Estimators` and this README).

```powershell
java -version
javac -version
```

### 1. Compile the application

```powershell
$sources = (Get-ChildItem Estimators/src/pi -Filter *.java -File).FullName
javac -encoding UTF-8 -d out $sources
```

### 2. Launch the GUI

```powershell
java -cp out pi.GUI
```

Choose Sequential, Parallel, or Both, configure the parameters, and click **Run Simulation**. For all predefined configurations, click **Run Full Benchmark** (which reads `SimulationConfig.java`, rather than the single-run input fields). Use the visualization tabs to inspect the results and **Export CSV** to save them.

The point visualization uses an independent illustrative random sample of up to 5,000 points; it is not the exact sample used by the benchmark.

### 3. Run the console application

```powershell
java -cp out pi.Main
```

The console application demonstrates workload distribution, estimator execution, input validation, and interactive sequential/parallel comparisons.

### 4. Run the standalone benchmark

```powershell
java -cp out pi.BenchmarkMain
```

This runs all configurations, prints a summary, exports `results.csv` in the working directory, and opens the results visualizer. Back up the submitted CSV before running this command if you wish to preserve its recorded results.

## Automated Testing

The tests are located in `Estimators/src/pi/test/`.

| Test class | Coverage | Tests |
|---|---|---:|
| `SequentialTest` | Estimation formula, hit bounds, approximate accuracy, time conversion, invalid sample counts | 3 |
| `ParallelTest` | Result metadata, hit bounds, estimation formula, workload distribution, invalid configurations | 3 |
| `BenchmarkTest` | Benchmark results, speedup, deterministic averaging, warm-up exclusion | 2 |

### Set up JUnit

The submission includes the existing JUnit standalone library at:

```text
lib/junit-platform-console-standalone-1.14.5.jar
```

Check that the JAR is present before compiling the tests:

```powershell
Test-Path "lib/junit-platform-console-standalone-1.14.5.jar"
```

The command should return `True`. No additional JUnit JARs or build tools are needed when the bundled library is available. If using VS Code, open the project root and use the included `.vscode/settings.json` with Extension Pack for Java.

### Compile and run the tests

Compile the application first as shown above, then execute:

```powershell
$jar = "lib/junit-platform-console-standalone-1.14.5.jar"
$tests = (Get-ChildItem Estimators/src/pi/test -Filter *.java -File).FullName
javac -encoding UTF-8 -cp "out;$jar" -d out $tests
java -jar $jar execute --class-path out --scan-class-path --fail-if-no-tests
```

The suite contains eight test methods. Verify that all eight pass. In VS Code, the tests can also be run using the Testing panel with Extension Pack for Java and the included `.vscode/settings.json` configuration.

## Benchmark Methodology

The full benchmark uses the parameters in `SimulationConfig.java`:

| Parameter | Values |
|---|---|
| Sample sizes | 100,000; 1,000,000; 5,000,000 |
| Parallel task counts | 2, 4, 8 |
| Worker thread counts | 1, 2, 4 |
| Configurations | 30 (3 sequential baselines and 27 parallel configurations) |
| Warm-up / measured runs | Configured in `SimulationConfig.java` |

Warm-up runs are excluded from the reported averages. Each configuration is measured repeatedly, and speedup is calculated relative to the sequential baseline for the same sample size.

```text
Average time = sum of measured execution times / measured runs
Average absolute error = sum of individual absolute errors / measured runs
Speedup = average sequential time / average parallel time
```

Timing uses `System.nanoTime()`. Parallel timing includes workload splitting, thread pool creation, task execution, result collection, and pool shutdown. The sequential baseline is executed before the parallel configurations for each sample size.

For small workloads, concurrency overhead may outweigh the benefit of parallel execution. Larger workloads can better amortize this overhead, but adding tasks or threads does not necessarily improve performance. Execution times vary with JVM warm-up, scheduling, hardware, and system load. Random sampling also causes estimates to vary between runs.

## Architecture

| Class | Responsibility |
|---|---|
| `PiEstimator` | Shared strategy interface |
| `SequentialPiEstimator` | Sequential sampling |
| `ParallelPiEstimator` | Parallel execution and hit aggregation |
| `MonteCarloTask` | Callable sampling task |
| `PiResult` | Individual execution result |
| `SimulationConfig` | Default experiment parameters |
| `PiExperimentRunner` | Experiment execution, averaging, and speedup |
| `ExperimentSummary` | Aggregated experiment results |
| `GUI` | Interactive Swing application |
| `SimulationPanel` | Random point visualization |
| `ResultsVisualizer` | Accuracy and performance charts |
| `CSVExporter` | Results export |
| `Main` | Console demonstration |
| `BenchmarkMain` | Standalone benchmark entry point |

## Project Structure

```text
Estimators/
  src/pi/           Java application and benchmark classes
    test/           JUnit test classes
lib/                JUnit standalone JAR
.vscode/            VS Code configuration
docs/               Final report and supporting documentation
results.csv         Exported benchmark results
README.md           Setup and execution instructions
```

## Documentation and Results

- [Final Report](docs/Monte%20Carlo%20Final%20Report.pdf)
- [Testing Documentation](docs/Arrange%20Testing.pdf)
- [GUI Documentation](docs/GUI_Documentation.md)
- [Results Visualization](docs/Results_Visualization.md)
- [Benchmark Results](results.csv)

The report discusses the mathematical foundation, architecture, testing methodology, experimental results, and limitations. The exported CSV records a benchmark run; rerunning the program may produce different values. For the final submission, preserve the CSV corresponding to the experiment discussed in the report. Save new experiments separately if you want to retain those results.
