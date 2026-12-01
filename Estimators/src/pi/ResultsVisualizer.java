package pi;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class ResultsVisualizer extends JPanel {

    private final List<ExperimentSummary> results;
    private final String chartType;

    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color ORANGE = new Color(234, 140, 20);

    public ResultsVisualizer(List<ExperimentSummary> results,
                             String chartType) {

        this.results = results;
        this.chartType = chartType;

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(950, 550));
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        switch (chartType) {

            case "Convergence":
                drawComparison(g2, "Pi Convergence",
                        "Estimated Pi", false);
                break;

            case "Time":
                drawComparison(g2, "Execution Time Comparison",
                        "Time (ms)", true);
                break;

            case "Speedup":
                drawSpeedup(g2);
                break;

            case "Error":
                drawComparison(g2, "Average Absolute Error",
                        "Absolute Error", false);
                break;
        }

        g2.dispose();
    }

    
    private List<ExperimentSummary> selectResults(boolean sequential) {

        List<ExperimentSummary> selected = new ArrayList<>();

        for (ExperimentSummary r : results) {

            boolean isSequential =
                    r.getEstimatorName().equals("Sequential");

            if (sequential && isSequential) {

                selected.add(r);

            } else if (!sequential && !isSequential
                    && r.getNumTasks() == 8
                    && r.getNumThreads() == 4) {

                selected.add(r);
            }
        }

        selected.sort(
                Comparator.comparingLong(
                        ExperimentSummary::getNumSamples));

        return selected;
    }

    
    private double getValue(ExperimentSummary r) {

        switch (chartType) {

            case "Time":
                return r.getAverageTimeMillis();

            case "Error":
                return r.getAverageError();

            case "Speedup":
                return r.getSpeedup();

            default:
                return r.getAveragePi();
        }
    }

    private void drawComparison(Graphics2D g2,
                                String title,
                                String yLabel,
                                boolean bars) {

        List<ExperimentSummary> sequential = selectResults(true);
        List<ExperimentSummary> parallel = selectResults(false);

        if (sequential.isEmpty() || parallel.isEmpty()) {

            g2.drawString("No results available", 100, 100);
            return;
        }

        List<Long> samples = new ArrayList<>();

        for (ExperimentSummary r : sequential) {

            if (!samples.contains(r.getNumSamples())) {
                samples.add(r.getNumSamples());
            }
        }

        for (ExperimentSummary r : parallel) {

            if (!samples.contains(r.getNumSamples())) {
                samples.add(r.getNumSamples());
            }
        }

        samples.sort(Long::compare);

        double min = chartType.equals("Convergence")
                ? Math.PI : 0;

        double max = min;

        for (ExperimentSummary r : sequential) {

            min = Math.min(min, getValue(r));
            max = Math.max(max, getValue(r));
        }

        for (ExperimentSummary r : parallel) {

            min = Math.min(min, getValue(r));
            max = Math.max(max, getValue(r));
        }

        double padding = Math.max((max - min) * 0.12, 0.000001);

        if (chartType.equals("Convergence")) {
            min -= padding;
        }

        max += padding;

        drawAxes(g2, title, yLabel, min, max,
                "Number of Samples");

        int left = 110;
        int right = getWidth() - 60;
        int bottom = getHeight() - 90;

        for (int i = 0; i < samples.size(); i++) {

            int x = getX(i, samples.size(), left, right);

            g2.setColor(Color.BLACK);

            g2.drawString(
                    String.format(Locale.US, "%,d", samples.get(i)),
                    x - 30, bottom + 25);
        }

        if (chartType.equals("Convergence")) {

            drawReference(g2, Math.PI, min, max, RED);
        }

        drawSeries(g2, sequential, samples,
                BLUE, min, max, bars, -1);

        drawSeries(g2, parallel, samples,
                GREEN, min, max, bars, 1);

        drawLegend(g2, "Sequential", BLUE, 110);
        drawLegend(g2, "Parallel (8 Tasks, 4 Threads)", GREEN, 260);

        if (chartType.equals("Convergence")) {

            drawLegend(g2, "Actual Pi", RED, 530);
        }
    }

    private void drawSeries(Graphics2D g2,
                            List<ExperimentSummary> data,
                            List<Long> samples,
                            Color color,
                            double min,
                            double max,
                            boolean bars,
                            int barPosition) {

        int left = 110;
        int right = getWidth() - 60;
        int bottom = getHeight() - 90;

        int previousX = -1;
        int previousY = -1;

        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f));

        for (ExperimentSummary r : data) {

            int index = samples.indexOf(r.getNumSamples());

            int x = getX(index, samples.size(), left, right);
            int y = getY(getValue(r), min, max);

            if (bars) {

                int barWidth = 30;

                int barX = barPosition == -1
                        ? x - barWidth - 3 : x + 3;

                g2.fillRect(barX, y,
                        barWidth, bottom - y);

            } else {

                if (previousX != -1) {

                    g2.drawLine(previousX, previousY, x, y);
                }

                g2.fillOval(x - 5, y - 5, 10, 10);
            }

            previousX = x;
            previousY = y;
        }
    }

    private void drawSpeedup(Graphics2D g2) {

        long largestSample = 0;

        for (ExperimentSummary r : results) {

            largestSample = Math.max(
                    largestSample, r.getNumSamples());
        }

        int[] tasks = {2, 4, 8};
        int[] threads = {1, 2, 4};

        Color[] colors = {BLUE, GREEN, ORANGE};

        double max = 1;

        for (ExperimentSummary r : results) {

            if (r.getNumSamples() == largestSample
                    && !r.getEstimatorName().equals("Sequential")) {

                max = Math.max(max, r.getSpeedup());
            }
        }

        max *= 1.15;

        drawAxes(g2,
                "Speedup vs Threads (" + largestSample + " Samples)",
                "Speedup (x)", 0, max,
                "Number of Threads");

        drawReference(g2, 1, 0, max, RED);

        int left = 110;
        int right = getWidth() - 60;
        int bottom = getHeight() - 90;

        for (int i = 0; i < threads.length; i++) {

            int x = getX(i, threads.length, left, right);

            g2.setColor(Color.BLACK);
            g2.drawString(String.valueOf(threads[i]),
                    x - 5, bottom + 25);
        }

        for (int t = 0; t < tasks.length; t++) {

            int previousX = -1;
            int previousY = -1;

            g2.setColor(colors[t]);
            g2.setStroke(new BasicStroke(2.5f));

            for (int i = 0; i < threads.length; i++) {

                ExperimentSummary selected = null;

                for (ExperimentSummary r : results) {

                    if (!r.getEstimatorName().equals("Sequential")
                            && r.getNumSamples() == largestSample
                            && r.getNumTasks() == tasks[t]
                            && r.getNumThreads() == threads[i]) {

                        selected = r;
                        break;
                    }
                }

                if (selected == null) {
                    previousX = -1;
                    continue;
                }

                int x = getX(i, threads.length, left, right);

                int y = getY(selected.getSpeedup(), 0, max);

                if (previousX != -1) {

                    g2.drawLine(previousX, previousY, x, y);
                }

                g2.fillOval(x - 5, y - 5, 10, 10);

                g2.drawString(
                        String.format(Locale.US,
                                "%.2fx", selected.getSpeedup()),
                        x + 8, y - 8 - (t * 16));

                previousX = x;
                previousY = y;
            }

            drawLegend(g2, tasks[t] + " Tasks",
                    colors[t], 110 + t * 130);
        }

        drawLegend(g2, "Baseline (1x)", RED, 500);
    }

    
    private void drawAxes(Graphics2D g2,
                          String title,
                          String yLabel,
                          double min,
                          double max,
                          String xLabel) {

        int left = 110;
        int right = getWidth() - 60;
        int top = 100;
        int bottom = getHeight() - 90;

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 23));
        g2.drawString(title, left, 35);

        g2.setFont(new Font("Arial", Font.PLAIN, 12));

        for (int i = 0; i <= 5; i++) {

            int y = bottom - i * (bottom - top) / 5;

            double value = min + i * (max - min) / 5;

            g2.setColor(new Color(225, 225, 225));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(left, y, right, y);

            g2.setColor(Color.BLACK);

            String label;

            if (chartType.equals("Convergence")) {

                label = String.format(Locale.US, "%.6f", value);

            } else if (chartType.equals("Error")) {

                label = String.format(Locale.US, "%.6f", value);

            } else {

                label = String.format(Locale.US, "%.2f", value);
            }

            g2.drawString(label, 25, y + 5);
        }

        g2.setColor(Color.BLACK);
        g2.drawLine(left, top, left, bottom);
        g2.drawLine(left, bottom, right, bottom);

        g2.drawString(yLabel, 20, top - 15);

        g2.drawString(xLabel,
                (left + right) / 2 - 55, bottom + 55);
    }

    private int getX(int index, int count,
                     int left, int right) {

        if (count == 1) {
            return (left + right) / 2;
        }

        return left + 55
                + index * (right - left - 110) / (count - 1);
    }

    private int getY(double value, double min, double max) {

        int top = 100;
        int bottom = getHeight() - 90;

        return bottom - (int) (
                (value - min) / (max - min) * (bottom - top));
    }

    private void drawReference(Graphics2D g2,
                               double value,
                               double min,
                               double max,
                               Color color) {

        int y = getY(value, min, max);

        g2.setColor(color);

        g2.setStroke(new BasicStroke(
                2, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 10,
                new float[]{6, 6}, 0));

        g2.drawLine(110, y, getWidth() - 60, y);

        g2.setStroke(new BasicStroke(2));
    }

    private void drawLegend(Graphics2D g2,
                            String text,
                            Color color,
                            int x) {

        g2.setColor(color);
        g2.fillRect(x, 57, 16, 10);

        g2.setColor(Color.BLACK);
        g2.drawString(text, x + 22, 67);
    }

    
    public static void showResults(List<ExperimentSummary> results) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame =
                    new JFrame("Monte Carlo Results Dashboard");

            frame.setDefaultCloseOperation(
                    JFrame.DISPOSE_ON_CLOSE);

            JTabbedPane tabs = new JTabbedPane();

            tabs.addTab("Pi Convergence",
                    new ResultsVisualizer(results, "Convergence"));

            tabs.addTab("Execution Time",
                    new ResultsVisualizer(results, "Time"));

            tabs.addTab("Speedup",
                    new ResultsVisualizer(results, "Speedup"));

            tabs.addTab("Absolute Error",
                    new ResultsVisualizer(results, "Error"));

            frame.add(tabs);
            frame.pack();
            frame.setMinimumSize(new Dimension(850, 480));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
