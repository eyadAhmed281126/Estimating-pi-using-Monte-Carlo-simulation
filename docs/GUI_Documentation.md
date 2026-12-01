# Monte Carlo Pi Simulator – GUI Documentation

## Overview

The graphical user interface provides an interactive environment for running and analyzing sequential and parallel Monte Carlo Pi estimation using Java Swing.

## Features

- Configurable number of samples, tasks, and threads.
- Configurable warm-up and measured runs.
- Sequential, Parallel, and Both execution modes.
- Automated full benchmark execution.
- Background execution using SwingWorker.
- Progress and execution status indicators.
- Summary cards displaying estimated Pi, average absolute error, execution time, and speedup.
- Sortable results table.
- Monte Carlo points visualization.
- Pi convergence chart.
- Execution time comparison chart.
- Speedup chart.
- Absolute error chart.
- CSV export with customizable file name and location.
- Input validation and error handling.
- Reset functionality.

## GUI Components

| Component | Responsibility |
|---|---|
| GUI.java | Main graphical interface and execution controls |
| SimulationPanel.java | Monte Carlo points visualization |
| ResultsVisualizer.java | Performance and accuracy charts |
| CSVExporter.java | Exporting experiment results |
| PiExperimentRunner.java | Running experiments and calculating averages |
| ExperimentSummary.java | Storing experiment results |

## How to Run

Compile the Java source files:

`javac -d out Estimators/src/pi/*.java`

Launch the graphical interface:

`java -cp out pi.GUI`

## Usage

1. Configure the simulation parameters.
2. Select Sequential, Parallel, or Both.
3. Click Run Simulation to execute the selected configuration.
4. Alternatively, click Run Full Benchmark to execute all predefined configurations.
5. Navigate through the results and visualization tabs.
6. Click Export CSV to save the results.
7. Click Reset to clear the results and restore default settings.

## Technical Design

The GUI uses Java Swing and Graphics2D without external libraries.

SwingWorker executes computational tasks outside the Event Dispatch Thread to maintain interface responsiveness.

The GUI reuses the existing sequential and parallel estimators without modifying their core algorithms.

## Limitations

- The simulation visualization uses an independent random sample of up to 5,000 points for demonstration purposes.
- Visualization points are generated separately from benchmark measurements.
- The progress indicator represents execution status rather than exact computational progress.
- Full Benchmark uses predefined configurations from SimulationConfig.java.
- Speedup requires a sequential baseline.
- Execution times and estimation errors may vary between runs.
- Convergence across sample sizes requires multiple sample sizes.

## Dependencies

Java JDK with standard Java Swing support.

No external libraries are required.