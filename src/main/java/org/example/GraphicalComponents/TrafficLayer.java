package org.example.GraphicalComponents;

import org.example.utils.PositionGraphic;
import traffic.Traffic;

import javax.swing.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.concurrent.ConcurrentHashMap;

public class TrafficLayer extends JComponent implements traffic.TrafficListener {
    PositionGraphic positionGraphic;

    ConcurrentHashMap<String, TrafficPlot> trafficCollection = new ConcurrentHashMap<>();

    public TrafficLayer(PositionGraphic positionGraphic) {
        this.positionGraphic = positionGraphic;

        setOpaque(false);
        setLayout(null);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                // Screen positions depend on the layer size
                refreshPositions();
            }
        });
    }


    @Override
    public void putTraffic(Traffic traffic) {
        SwingUtilities.invokeLater(() -> addPlot(traffic));
    }

    @Override
    public void removeTraffic(Traffic traffic) {
        if (traffic == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            TrafficPlot plot = trafficCollection.remove(traffic.getICAO24());
            if (plot != null) {
                remove(plot);
                revalidate();
                repaint();
            }
        });
    }

    @Override
    public void updateTraffic(Traffic traffic) {
        SwingUtilities.invokeLater(() -> {
            TrafficPlot plot = trafficCollection.get(traffic.getICAO24());
            if (plot == null) {  // recovery if the put was missed
                addPlot(traffic);
                return;
            }
            if (traffic.isPositioned()) {
                plot.setPixelPosition(positionGraphic.getPixelPosition(traffic.getPosition()));
            }
            plot.repaint();
        });
    }

    @Override
    public void stop() {
        // Called when the antenna stops
    }

    // Reprojects every plot after the view changes. Must run on the EDT
    public void refreshPositions() {
        for (TrafficPlot plot : trafficCollection.values()) {
            Traffic traffic = plot.getTraffic();
            if (traffic.isPositioned()) {
                plot.setPixelPosition(positionGraphic.getPixelPosition(traffic.getPosition()));
            }
        }
        repaint();
    }

    private void addPlot(Traffic traffic) {
        if (!traffic.isPositioned()) {
            return; // updateTraffic adds it once it has a position
        }
        TrafficPlot plot =
                new TrafficPlot(positionGraphic.getPixelPosition(traffic.getPosition()), traffic);
        add(plot);
        plot.repaint();
        trafficCollection.put(traffic.getICAO24(), plot);
    }
}
