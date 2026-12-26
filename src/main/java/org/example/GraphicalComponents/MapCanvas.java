package org.example.GraphicalComponents;

import traffic.Traffic;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

/** Hosts and geographically positions the individual aircraft plot components. */
public class MapCanvas extends JPanel {
    // Provisional geographic bounds around Valencia; replace with the map's actual extent.
    private static final double MIN_LONGITUDE = -1.9;
    private static final double MAX_LONGITUDE = 0.9;
    private static final double MIN_LATITUDE = 38.6;
    private static final double MAX_LATITUDE = 40.2;

    private final TrafficCollection trafficCollection = new TrafficCollection();

    public MapCanvas() {
        setBackground(Color.BLACK);
        setOpaque(true);
        setLayout(null); // Plot positions are derived from geographic coordinates.
        setPreferredSize(new Dimension(800, 600));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                repositionPlots();
            }
        });
    }

    /** Adds a new plot or updates the existing plot for this aircraft. Call on the EDT. */
    public void putTraffic(Traffic t) {
        TrafficGraphic tg = (TrafficGraphic) t.getTrafficExt();
        TrafficPlot trafficPlot = trafficCollection.get(id);
        if (trafficPlot == null) {
            trafficPlot = new TrafficPlot(id, label, latitude, longitude);
            trafficCollection.put(id, trafficPlot);
            add(trafficPlot);
        } else {
            trafficPlot.update(label, latitude, longitude);
        }

        positionPlot(trafficPlot);
        revalidate();
        repaint();
    }

    /** Removes both the plot from the collection and its Swing parent. Call on the EDT. */
    public void removeTraffic(String id) {
        TrafficPlot removedPlot = trafficCollection.remove(id);
        if (removedPlot != null) {
            remove(removedPlot);
            revalidate();
            repaint();
        }
    }

    private void repositionPlots() {
        for (TrafficPlot plot : trafficCollection.snapshot()) {
            positionPlot(plot);
        }
    }

    private void positionPlot(TrafficPlot plot) {
        double longitude = plot.getLongitude();
        double latitude = plot.getLatitude();
        boolean insideMap = longitude >= MIN_LONGITUDE && longitude <= MAX_LONGITUDE
                && latitude >= MIN_LATITUDE && latitude <= MAX_LATITUDE;

        if (!insideMap || getWidth() <= 0 || getHeight() <= 0) {
            plot.setVisible(false);
            return;
        }

        int centerX = (int) Math.round((longitude - MIN_LONGITUDE)
                / (MAX_LONGITUDE - MIN_LONGITUDE) * (getWidth() - 1));
        int centerY = (int) Math.round((MAX_LATITUDE - latitude)
                / (MAX_LATITUDE - MIN_LATITUDE) * (getHeight() - 1));
        Dimension size = plot.getPreferredSize();

        // The marker is at the left edge of the component; center it on the projected point.
        plot.setBounds(centerX - TrafficPlot.MARKER_CENTER_X, centerY - size.height / 2,
                size.width, size.height);
        plot.setVisible(true);
    }
}
