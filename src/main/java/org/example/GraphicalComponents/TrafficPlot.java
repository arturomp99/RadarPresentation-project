package org.example.GraphicalComponents;

import traffic.Traffic;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A self-painting Swing child representing one aircraft. */
public class TrafficPlot extends JComponent {
    private static final int MARKER_SIZE = 10;
    private static final int LABEL_GAP = 4;
    private static final int HORIZONTAL_PADDING = 2;
    static final int MARKER_CENTER_X = HORIZONTAL_PADDING + MARKER_SIZE / 2;

    private Traffic traffic;
    private String label;
    private final Color color = Color.GREEN;

    public TrafficPlot(Traffic traffic) {
        this.traffic = traffic;
        setOpaque(false);
        setToolTipText(traffic.getICAO24());
        setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int markerX = HORIZONTAL_PADDING;
            int markerY = (getHeight() - MARKER_SIZE) / 2;
            g.setColor(color);
            g.fillOval(markerX, markerY, MARKER_SIZE, MARKER_SIZE);

            if (label != null && !label.isBlank()) {
                FontMetrics metrics = g.getFontMetrics();
                int textX = markerX + MARKER_SIZE + LABEL_GAP;
                int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g.drawString(label, textX, baseline);
            }
        } finally {
            g.dispose();
        }
    }
}
