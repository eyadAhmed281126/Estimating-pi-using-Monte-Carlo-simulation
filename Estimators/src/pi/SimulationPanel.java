
package pi;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.util.Locale;

public class SimulationPanel extends JPanel {

    private double[] xPoints = new double[0];
    private double[] yPoints = new double[0];

    private int totalPoints = 0;
    private int insidePoints = 0;

    private final Random random = new Random();

    private static final int MAX_POINTS = 5000;

    public SimulationPanel() {

        setBackground(Color.WHITE);

        setPreferredSize(new Dimension(700, 500));
    }

    public void generatePoints(long samples) {

        totalPoints = (int) Math.min(samples, MAX_POINTS);

        xPoints = new double[totalPoints];
        yPoints = new double[totalPoints];

        insidePoints = 0;

        for (int i = 0; i < totalPoints; i++) {

            double x = random.nextDouble();
            double y = random.nextDouble();

            xPoints[i] = x;
            yPoints[i] = y;

            if (x * x + y * y <= 1) {

                insidePoints++;
            }
        }

        repaint();
    }

    public void clearPoints() {

        totalPoints = 0;
        insidePoints = 0;

        xPoints = new double[0];
        yPoints = new double[0];

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int size = Math.min(
                getWidth() - 240,
                getHeight() - 130
        );

        if (size <= 0) {
            g2.dispose();
            return;
        }

        int left = 45;
        int top = 70;

        // Title
        g2.setColor(Color.BLACK);

        g2.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        g2.drawString(
                "Monte Carlo Points Visualization",
                30, 35
        );

        // Square background
        g2.setColor(new Color(245, 247, 250));

        g2.fillRect(left, top, size, size);

        // Quarter circle background
        g2.setColor(new Color(220, 252, 231));

        g2.fillArc(
                left - size,
                top,
                size * 2,
                size * 2,
                0,
                90
        );

        // Square border
        g2.setColor(Color.BLACK);

        g2.setStroke(new BasicStroke(1.5f));

        g2.drawRect(left, top, size, size);

        // Quarter circle border
        g2.setColor(new Color(22, 163, 74));

        g2.setStroke(new BasicStroke(2));

        g2.drawArc(
                left - size,
                top,
                size * 2,
                size * 2,
                0,
                90
        );

        // Draw random points
        for (int i = 0; i < totalPoints; i++) {

            double x = xPoints[i];
            double y = yPoints[i];

            int drawX = left + (int) (x * size);

            int drawY = top + size - (int) (y * size);

            if (x * x + y * y <= 1) {

                g2.setColor(new Color(22, 163, 74));

            } else {

                g2.setColor(new Color(220, 38, 38));
            }

            g2.fillOval(drawX - 1, drawY - 1, 3, 3);
        }

        // Axis labels
        g2.setColor(Color.BLACK);

        g2.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        g2.drawString("0", left - 15, top + size + 15);

        g2.drawString("1", left + size, top + size + 15);

        g2.drawString("1", left - 15, top + 5);

        g2.drawString("X", left + size / 2,
                top + size + 35);

        g2.drawString("Y", left - 25,
                top + size / 2);

        // Legend
        int legendX = left + size + 25;

        g2.setColor(new Color(22, 163, 74));

        g2.fillOval(legendX, top + 10, 12, 12);

        g2.setColor(Color.BLACK);

        g2.drawString(
                "Inside Circle",
                legendX + 20, top + 21
        );

        g2.setColor(new Color(220, 38, 38));

        g2.fillOval(legendX, top + 40, 12, 12);

        g2.setColor(Color.BLACK);

        g2.drawString(
                "Outside Circle",
                legendX + 20, top + 51
        );

        // Visualization statistics
        g2.drawString(
                "Points: " + totalPoints,
                legendX, top + 100
        );

        g2.drawString(
                "Inside: " + insidePoints,
                legendX, top + 125
        );

        g2.drawString(
                "Outside: " + (totalPoints - insidePoints),
                legendX, top + 150
        );

        if (totalPoints > 0) {

            double estimatedPi =
                    4.0 * insidePoints / totalPoints;

            double error =
                    Math.abs(estimatedPi - Math.PI);

            g2.setFont(
                    new Font("Arial", Font.BOLD, 14)
            );

            g2.drawString(
                    String.format(
                            Locale.US,
                            "Visual Pi: %.6f",
                            estimatedPi
                    ),
                    legendX, top + 185
            );

            g2.drawString(
                    String.format(
                            Locale.US,
                            "Error: %.6f",
                            error
                    ),
                    legendX, top + 210
            );
        }

        g2.setColor(Color.DARK_GRAY);

        g2.setFont(
                new Font("Arial", Font.PLAIN, 11)
        );

        g2.drawString(
                "Independent visualization sample (max 5000 points)",
                left, top + size + 55
        );

        g2.dispose();
    }
}
