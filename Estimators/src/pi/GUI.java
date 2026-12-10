package pi;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import javax.swing.filechooser.FileNameExtensionFilter;

public class GUI extends JFrame {

    
    private JTextField samplesField;
    private JComboBox<Integer> threadsBox;
    private JComboBox<Integer> tasksBox;
    private JTextField warmupField;
    private JTextField runsField;

    
    private JRadioButton sequentialButton;
    private JRadioButton parallelButton;
    private JRadioButton bothButton;

    
    private JButton runButton;
    private JButton benchmarkButton;
    private JButton resetButton;

    private JLabel status;
    private JTextArea resultsArea;
    private JProgressBar progressBar;
    private List<ExperimentSummary> lastResults =
        new ArrayList<>();
    
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JTabbedPane resultsTabs;
    private JLabel piValue;
    private JLabel errorValue;
    private JLabel timeValue;
    private JLabel speedupValue;
    private JLabel summaryInfo;
    private SimulationPanel simulationPanel;
    private ResultsVisualizer convergenceChart;
    private ResultsVisualizer timeChart;
    private ResultsVisualizer speedupChart;
    private ResultsVisualizer errorChart;
    private JButton exportButton;

    public GUI() {

        setTitle("Monte Carlo Pi Simulator");
        setSize(1200, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        
        JLabel title = new JLabel(
                "Monte Carlo Pi Simulator",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setBackground(new Color(20, 34, 57));
        title.setOpaque(true);

        title.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        add(title, BorderLayout.NORTH);

        
        JPanel settingsPanel = createSettingsPanel();

        JScrollPane settingsScroll = new JScrollPane(settingsPanel);
        settingsScroll.setPreferredSize(new Dimension(280, 0));

        add(settingsScroll, BorderLayout.WEST);

        
        JPanel resultsPanel = new JPanel(new BorderLayout());

        resultsPanel.setBackground(Color.WHITE);

        resultsPanel.setBorder(
                BorderFactory.createTitledBorder("Simulation Results")
        );

        resultsArea = new JTextArea();

        resultsArea.setEditable(false);

        resultsArea.setFont(
                new Font("Monospaced", Font.PLAIN, 16)
        );

        resultsArea.setMargin(
                new Insets(15, 15, 15, 15)
        );

        resultsArea.setText(
                "Configure and run a simulation"
        );

        JScrollPane resultsScroll =
                new JScrollPane(resultsArea);

        resultsTabs = new JTabbedPane();

        resultsTabs.addTab("Overview", resultsScroll);

        resultsTabs.addTab(
                "Results Table",
                createResultsTable()
        );
        simulationPanel = new SimulationPanel();
        resultsTabs.addTab(
                "Simulation",
                simulationPanel
        );


        convergenceChart = new ResultsVisualizer(
                new ArrayList<>(), "Convergence"
        );

        timeChart = new ResultsVisualizer(
                new ArrayList<>(), "Time"
        );

        speedupChart = new ResultsVisualizer(
                new ArrayList<>(), "Speedup"
        );

        errorChart = new ResultsVisualizer(
                new ArrayList<>(), "Error"
        );

        resultsTabs.addTab(
                "Pi Convergence",
                convergenceChart
        );

        resultsTabs.addTab(
                "Execution Time",
                timeChart
        );

        resultsTabs.addTab(
                "Speedup",
                speedupChart
        );

        resultsTabs.addTab(
                "Absolute Error",
                errorChart
        );


        resultsPanel.add(
        createSummaryPanel(),
        BorderLayout.NORTH
        );

        resultsPanel.add(resultsTabs, BorderLayout.CENTER);

            add(resultsPanel, BorderLayout.CENTER);

        
        status = new JLabel("Status: Ready to start");

        status.setBorder(
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        );

        progressBar = new JProgressBar();

        progressBar.setStringPainted(true);
        progressBar.setString("Ready");

        progressBar.setPreferredSize(
                new Dimension(250, 25)
        );

        JPanel bottomPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        bottomPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 10, 10)
        );

        bottomPanel.add(status, BorderLayout.CENTER);

        bottomPanel.add(progressBar, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        
        runButton.addActionListener(e -> readInputs());

        benchmarkButton.addActionListener(e -> runBenchmark());

        resetButton.addActionListener(e -> resetInputs());
        exportButton.addActionListener(e -> exportResults());

        sequentialButton.addActionListener(e -> updateMode());

        parallelButton.addActionListener(e -> updateMode());

        bothButton.addActionListener(e -> updateMode());
    }

    private JPanel createSettingsPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder("Configuration"),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
        );

        
        samplesField = new JTextField("5000000");
        addField(panel, "Number of Samples", samplesField);

        
        threadsBox = new JComboBox<>(
                new Integer[]{1, 2, 4, 8, 12, 16}
        );

        threadsBox.setSelectedItem(4);

        addField(panel, "Number of Threads", threadsBox);

        
        tasksBox = new JComboBox<>(
                new Integer[]{1, 2, 4, 8, 16, 32}
        );

        tasksBox.setSelectedItem(8);

        addField(panel, "Number of Tasks", tasksBox);

        warmupField = new JTextField(String.valueOf(SimulationConfig.warmupRuns));
        

        addField(panel, "Warm-up Runs", warmupField);

        
        runsField = new JTextField(String.valueOf(SimulationConfig.measuredRuns));

        addField(panel, "Measured Runs", runsField);

        
        JLabel modeLabel = new JLabel("Execution Mode");

        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(modeLabel);
        panel.add(Box.createVerticalStrut(5));

        sequentialButton = new JRadioButton("Sequential");
        parallelButton = new JRadioButton("Parallel");
        bothButton = new JRadioButton("Both", true);

        ButtonGroup modeGroup = new ButtonGroup();

        modeGroup.add(sequentialButton);
        modeGroup.add(parallelButton);
        modeGroup.add(bothButton);

        panel.add(sequentialButton);
        panel.add(parallelButton);
        panel.add(bothButton);

        panel.add(Box.createVerticalStrut(20));

        
        runButton = new JButton("Run Simulation");

        runButton.setBackground(new Color(37, 99, 235));
        runButton.setForeground(Color.WHITE);
        runButton.setFont(new Font("Arial", Font.BOLD, 14));
        runButton.setFocusPainted(false);

        addButton(panel, runButton);

        
        benchmarkButton = new JButton("Run Full Benchmark");

        addButton(panel, benchmarkButton);

        
        exportButton = new JButton("Export CSV");

        exportButton.setBackground(new Color(22, 163, 74));

        exportButton.setForeground(Color.WHITE);

        exportButton.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        exportButton.setFocusPainted(false);

        exportButton.setEnabled(false);

        addButton(panel, exportButton);

        resetButton = new JButton("Reset");

        addButton(panel, resetButton);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void addField(JPanel panel,
                          String name,
                          JComponent field) {

        JLabel label = new JLabel(name);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 32)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void addButton(JPanel panel, JButton button) {

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        panel.add(button);
        panel.add(Box.createVerticalStrut(10));
    }

    private void readInputs() {

        try {

            long samples = Long.parseLong(
                    samplesField.getText().trim()
            );

            int threads = (Integer) threadsBox.getSelectedItem();

            int tasks = (Integer) tasksBox.getSelectedItem();

            int warmup = Integer.parseInt(
                    warmupField.getText().trim()
            );

            int runs = Integer.parseInt(
                    runsField.getText().trim()
            );

            if (samples <= 0 || runs <= 0 || warmup < 0) {

                throw new IllegalArgumentException();
            }

            String mode;

            if (sequentialButton.isSelected()) {

                mode = "Sequential";

            } else if (parallelButton.isSelected()) {

                mode = "Parallel";

            } else {

                mode = "Both";
            }

            if (!mode.equals("Sequential") && tasks > samples) {

                JOptionPane.showMessageDialog(
                        this,
                        "Tasks cannot exceed the number of samples.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            runSimulation(samples, threads, tasks, warmup, runs, mode);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid positive values.\nWarm-up runs can be zero.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

            status.setText("Status: Invalid input");
        }
    }

    private void updateMode() {

        boolean parallelEnabled =
                !sequentialButton.isSelected();

        threadsBox.setEnabled(parallelEnabled);
        tasksBox.setEnabled(parallelEnabled);
    }

    private void resetInputs() {

        samplesField.setText("5000000");
        threadsBox.setSelectedItem(4);
        tasksBox.setSelectedItem(8);
        warmupField.setText(String.valueOf(SimulationConfig.warmupRuns));
        runsField.setText(String.valueOf(SimulationConfig.measuredRuns));
        bothButton.setSelected(true);

        updateMode();

        status.setText("Status: Ready to start");
        lastResults.clear();
        clearSummaryCards();
        simulationPanel.clearPoints();
        clearCharts();

        resultsArea.setText(
                "Configure and run a simulation"
        );

        progressBar.setValue(0);
        progressBar.setString("Ready");
        tableModel.setRowCount(0);
        resultsTabs.setSelectedIndex(0);
        exportButton.setEnabled(false);
    }


private void runSimulation(
        long samples,
        int threads,
        int tasks,
        int warmup,
        int runs,
        String mode) {

    setRunning(true);

    resultsArea.setText("Running " + mode + " simulation...\n");

    lastResults.clear();
    clearSummaryCards();
    simulationPanel.clearPoints();
    clearCharts();
    tableModel.setRowCount(0);

    SwingWorker<List<ExperimentSummary>, Void> worker =
            new SwingWorker<List<ExperimentSummary>, Void>() {

        @Override
        protected List<ExperimentSummary> doInBackground() {

            PiExperimentRunner runner =
                    new PiExperimentRunner();

            List<ExperimentSummary> results =
                    new ArrayList<>();

            ExperimentSummary sequential = null;
            ExperimentSummary parallel = null;

            // Sequential execution
            if (mode.equals("Sequential") ||
                    mode.equals("Both")) {

                sequential = runner.runExperiment(
                        new SequentialPiEstimator(),
                        samples,
                        warmup,
                        runs
                );

                results.add(sequential);
            }

            // Parallel execution
            if (mode.equals("Parallel") ||
                    mode.equals("Both")) {

                parallel = runner.runExperiment(
                        new ParallelPiEstimator(tasks, threads),
                        samples,
                        warmup,
                        runs
                );

                results.add(parallel);
            }

            // Calculate speedup when both modes are executed
            if (sequential != null && parallel != null
                    && parallel.getAverageTimeMillis() > 0
                    && sequential.getAverageTimeMillis() > 0) {

                double speedup =
                        sequential.getAverageTimeMillis() /
                        parallel.getAverageTimeMillis();

                parallel.setSpeedup(speedup);
            }

            return results;
        }

        @Override
        protected void done() {

            try {

                lastResults = get();

                displayResults(lastResults);

                status.setText("Status: Simulation completed");

                progressBar.setValue(100);
                progressBar.setString("Completed");

            } catch (Exception e) {

                status.setText("Status: Execution failed");

                progressBar.setValue(0);
                progressBar.setString("Failed");

                JOptionPane.showMessageDialog(
                        GUI.this,
                        e.getMessage(),
                        "Execution Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } finally {

                setRunning(false);
            }
        }
    };

    worker.execute();
}


private void displayResults(
        List<ExperimentSummary> results) {

    resultsArea.setText("");

    resultsArea.append(
            "MONTE CARLO SIMULATION RESULTS\n"
    );

    resultsArea.append(
            "========================================\n\n"
    );

    for (ExperimentSummary result : results) {

        resultsArea.append(
                "Estimator: " +
                result.getEstimatorName() + "\n"
        );

        resultsArea.append(
                "Samples: " +
                result.getNumSamples() + "\n"
        );

        resultsArea.append(
                "Tasks: " +
                result.getNumTasks() + "\n"
        );

        resultsArea.append(
                "Threads: " +
                result.getNumThreads() + "\n"
        );

        resultsArea.append(
                String.format(
                        Locale.US,
                        "Estimated Pi: %.10f%n",
                        result.getAveragePi()
                )
        );

        resultsArea.append(
                String.format(
                        Locale.US,
                        "Absolute Error: %.10f%n",
                        result.getAverageError()
                )
        );

        resultsArea.append(
                String.format(
                        Locale.US,
                        "Execution Time: %.4f ms%n",
                        result.getAverageTimeMillis()
                )
        );

        if (result.getSpeedup() > 0) {

            resultsArea.append(
                    String.format(
                            Locale.US,
                            "Speedup: %.2fx%n",
                            result.getSpeedup()
                    )
            );
        }

        resultsArea.append(
                "\n----------------------------------------\n\n"
        );
    }

    resultsArea.setCaretPosition(0);
    updateResultsTable(results);
    updateSummaryCards(results);
    updateCharts(results);
    if (!results.isEmpty()) {

    long largestSamples = 0;

    for (ExperimentSummary result : results) {

        largestSamples = Math.max(
                largestSamples,
                result.getNumSamples()
        );
    }

    simulationPanel.generatePoints(largestSamples);
}


    resultsTabs.setSelectedIndex(1);
}

private void setRunning(boolean running) {

    runButton.setEnabled(!running);
    benchmarkButton.setEnabled(!running);
    resetButton.setEnabled(!running);
    exportButton.setEnabled(
        !running && !lastResults.isEmpty()
        );

    samplesField.setEnabled(!running);
    warmupField.setEnabled(!running);
    runsField.setEnabled(!running);

    sequentialButton.setEnabled(!running);
    parallelButton.setEnabled(!running);
    bothButton.setEnabled(!running);

    threadsBox.setEnabled(
            !running && !sequentialButton.isSelected()
    );

    tasksBox.setEnabled(
            !running && !sequentialButton.isSelected()
    );

    progressBar.setIndeterminate(running);

    if (running) {

        progressBar.setValue(0);
        progressBar.setString("Running...");

        status.setText("Status: Running simulation");
    }
}


private void runBenchmark() {

    setRunning(true);

    lastResults.clear();
    clearSummaryCards();
    simulationPanel.clearPoints();
    clearCharts();
    tableModel.setRowCount(0);

    status.setText("Status: Running full benchmark");

    resultsArea.setText(
            "Running full benchmark...\n" +
            "Testing different samples, tasks and threads...\n"
    );

    SwingWorker<List<ExperimentSummary>, Void> worker =
            new SwingWorker<List<ExperimentSummary>, Void>() {

        @Override
        protected List<ExperimentSummary> doInBackground() {

            PiExperimentRunner runner =
                    new PiExperimentRunner();

            return runner.runAllExperiments(
                    SimulationConfig.sampleSizes,
                    SimulationConfig.taskCounts,
                    SimulationConfig.threadCounts,
                    SimulationConfig.warmupRuns,
                    SimulationConfig.measuredRuns
            );
        }

        @Override
        protected void done() {

            try {

                lastResults = get();

                displayResults(lastResults);

                status.setText(
                        "Status: Benchmark completed - " +
                        lastResults.size() + " results"
                );

                progressBar.setValue(100);
                progressBar.setString("Completed");

            } catch (Exception e) {

                status.setText("Status: Benchmark failed");

                progressBar.setValue(0);
                progressBar.setString("Failed");

                JOptionPane.showMessageDialog(
                        GUI.this,
                        e.getMessage(),
                        "Benchmark Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } finally {

                setRunning(false);
            }
        }
    };

    worker.execute();
}


private JScrollPane createResultsTable() {

    String[] columns = {
            "Samples",
            "Estimator",
            "Tasks",
            "Threads",
            "Avg Time (ms)",
            "Avg Error",
            "Avg Pi",
            "Speedup"
    };

    tableModel = new DefaultTableModel(columns, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {

            switch (column) {

                case 0:
                    return Long.class;

                case 2:
                case 3:
                    return Integer.class;

                case 4:
                case 5:
                case 6:
                case 7:
                    return Double.class;

                default:
                    return String.class;
            }
        }
    };

    resultsTable = new JTable(tableModel);

    resultsTable.setRowHeight(30);

    resultsTable.setFont(
            new Font("Arial", Font.PLAIN, 13)
    );

    resultsTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
    );

    resultsTable.getTableHeader().setReorderingAllowed(false);

    resultsTable.setAutoCreateRowSorter(true);

    resultsTable.setFillsViewportHeight(true);

    resultsTable.setSelectionBackground(
            new Color(219, 234, 254)
    );

    resultsTable.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
    );

    int[] widths = {
            100, 220, 60, 70,
            120, 150, 150, 100
    };

    for (int i = 0; i < widths.length; i++) {

        resultsTable.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
    }

    return new JScrollPane(resultsTable);
}


private void updateResultsTable(
        List<ExperimentSummary> results) {


    tableModel.setRowCount(0);

    for (ExperimentSummary result : results) {

        Object[] row = {

                result.getNumSamples(),

                result.getEstimatorName(),

                result.getNumTasks(),

                result.getNumThreads(),

                result.getAverageTimeMillis(),

                result.getAverageError(),

                result.getAveragePi(),

                result.getSpeedup() > 0
                        ? result.getSpeedup()
                        : null
        };

        tableModel.addRow(row);
    }
}


private JPanel createCard(
        String title,
        JLabel value,
        Color color) {

    JPanel card = new JPanel(
            new BorderLayout(5, 10)
    );

    card.setBackground(Color.WHITE);

    card.setBorder(
            BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(
                            3, 1, 1, 1, color
                    ),
                    BorderFactory.createEmptyBorder(
                            15, 12, 15, 12
                    )
            )
    );

    JLabel titleLabel = new JLabel(
            title,
            SwingConstants.CENTER
    );

    titleLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
    );

    titleLabel.setForeground(Color.DARK_GRAY);

    value.setFont(
            new Font("Arial", Font.BOLD, 22)
    );

    value.setForeground(color);

    value.setHorizontalAlignment(
            SwingConstants.CENTER
    );

    card.add(titleLabel, BorderLayout.NORTH);
    card.add(value, BorderLayout.CENTER);

    return card;
}

private JPanel createSummaryPanel() {

    JPanel summary = new JPanel(
            new BorderLayout(5, 8)
    );

    JPanel cardsPanel = new JPanel(
            new GridLayout(1, 4, 10, 10)
    );

    cardsPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    10, 10, 5, 10
            )
    );

    piValue = new JLabel("--");
    errorValue = new JLabel("--");
    timeValue = new JLabel("--");
    speedupValue = new JLabel("--");

    cardsPanel.add(
            createCard(
                    "Estimated Pi",
                    piValue,
                    new Color(37, 99, 235)
            )
    );

    cardsPanel.add(
            createCard(
                    "Avg Absolute Error",
                    errorValue,
                    new Color(234, 140, 20)
            )
    );

    cardsPanel.add(
            createCard(
                    "Execution Time",
                    timeValue,
                    new Color(22, 163, 74)
            )
    );

    cardsPanel.add(
            createCard(
                    "Speedup",
                    speedupValue,
                    new Color(147, 51, 234)
            )
    );

    summaryInfo = new JLabel(
            "No simulation results yet",
            SwingConstants.CENTER
    );

    summaryInfo.setFont(
            new Font("Arial", Font.PLAIN, 12)
    );

    summary.add(cardsPanel, BorderLayout.CENTER);
    summary.add(summaryInfo, BorderLayout.SOUTH);

    return summary;
}

private void updateSummaryCards(
        List<ExperimentSummary> results) {

    if (results.isEmpty()) {

        clearSummaryCards();
        return;
    }

    ExperimentSummary selected = null;

    long largestSamples = 0;

    // Find the largest sample size
    for (ExperimentSummary result : results) {

        largestSamples = Math.max(
                largestSamples,
                result.getNumSamples()
        );
    }

    // Select the fastest configuration
    // for the largest sample size
    for (ExperimentSummary result : results) {

        if (result.getNumSamples() != largestSamples) {
            continue;
        }

        if (selected == null ||
                result.getAverageTimeMillis() <
                selected.getAverageTimeMillis()) {

            selected = result;
        }
    }

    if (selected == null) {
        return;
    }

    piValue.setText(
            String.format(
                    Locale.US,
                    "%.6f",
                    selected.getAveragePi()
            )
    );

    errorValue.setText(
            String.format(
                    Locale.US,
                    "%.6f",
                    selected.getAverageError()
            )
    );

    timeValue.setText(
            String.format(
                    Locale.US,
                    "%.3f ms",
                    selected.getAverageTimeMillis()
            )
    );

    if (selected.getSpeedup() > 0) {

        speedupValue.setText(
                String.format(
                        Locale.US,
                        "%.2fx",
                        selected.getSpeedup()
                )
        );

    } else {

        speedupValue.setText("N/A");
    }

    summaryInfo.setText(
            "Showing: " +
            selected.getEstimatorName() +
            " | Samples: " +
            selected.getNumSamples() +
            " | Tasks: " +
            selected.getNumTasks() +
            " | Threads: " +
            selected.getNumThreads()
    );
}
private void clearSummaryCards() {

    piValue.setText("--");

    errorValue.setText("--");

    timeValue.setText("--");

    speedupValue.setText("--");

    summaryInfo.setText(
            "No simulation results yet"
    );
}



private void updateCharts(
        List<ExperimentSummary> results) {

    int tasks = (Integer) tasksBox.getSelectedItem();

    int threads = (Integer) threadsBox.getSelectedItem();

    ExperimentSummary selected = null;

    for (ExperimentSummary result : results) {

        if (result.getEstimatorName().equals("Sequential")) {
            continue;
        }

        if (selected == null
                || result.getNumSamples() >
                   selected.getNumSamples()
                || (result.getNumSamples() ==
                    selected.getNumSamples()
                    && result.getAverageTimeMillis() <
                       selected.getAverageTimeMillis())) {

            selected = result;
        }
    }

    if (selected != null) {

        tasks = selected.getNumTasks();

        threads = selected.getNumThreads();
    }

    convergenceChart.updateResults(
            results, tasks, threads
    );

    timeChart.updateResults(
            results, tasks, threads
    );

    speedupChart.updateResults(
            results, tasks, threads
    );

    errorChart.updateResults(
            results, tasks, threads
    );
}

    private void clearCharts() {

        updateCharts(new ArrayList<>());
    }


private void exportResults() {

    if (lastResults.isEmpty()) {

        JOptionPane.showMessageDialog(
                this,
                "Please run a simulation first.",
                "No Results",
                JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    JFileChooser fileChooser = new JFileChooser();

    fileChooser.setDialogTitle("Save Benchmark Results");

    fileChooser.setSelectedFile(
            new File("results.csv")
    );

    fileChooser.setFileFilter(
            new FileNameExtensionFilter(
                    "CSV Files (*.csv)", "csv"
            )
    );

    fileChooser.setAcceptAllFileFilterUsed(false);

    int option = fileChooser.showSaveDialog(this);

    if (option != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File file = fileChooser.getSelectedFile();

    String filePath = file.getAbsolutePath();

    // Add CSV extension if missing
    if (!filePath.toLowerCase(Locale.ROOT).endsWith(".csv")) {

        filePath += ".csv";
    }

    file = new File(filePath);

    // Confirm before replacing an existing file
    if (file.exists()) {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "The file already exists.\nDo you want to replace it?",
                "Confirm Overwrite",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
    }

    try {

        CSVExporter.export(lastResults, filePath);

        status.setText("Status: CSV exported successfully");

        JOptionPane.showMessageDialog(
                this,
                "Results exported successfully!\n\n" +
                "Total rows: " + lastResults.size() + "\n\n" +
                "File: " + filePath,
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (IOException e) {

        status.setText("Status: CSV export failed");

        JOptionPane.showMessageDialog(
                this,
                "Failed to export results:\n" + e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            GUI gui = new GUI();
            gui.setVisible(true);

        });
    }
}
