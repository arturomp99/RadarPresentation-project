package org.example.GraphicalComponents;

import org.example.utils.MapNavigator;
import org.example.utils.PositionGraphic;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class VisualizationCanvas extends JPanel {
    private final TrafficLayer trafficLayer;
    private final MapLayer mapLayer;

    public VisualizationCanvas() {
        setBackground(Color.BLACK);
        setOpaque(true);
        setLayout(null); // Plot positions are derived from geographic coordinates.
        setPreferredSize(new Dimension(800, 600));

        PositionGraphic positionGraphic = new PositionGraphic(this);

        trafficLayer = new TrafficLayer(positionGraphic);
        add(trafficLayer);

        // Added after the traffic layer so that it is painted underneath
        this.mapLayer =
                new MapLayer(
                        this,
                        positionGraphic,
                        true,
                        true,
                        true,
                        true,
                        true
                );

        MapNavigator navigator = new MapNavigator(positionGraphic, () -> {
            trafficLayer.refreshPositions();
            repaint();
        });
        addMouseListener(navigator);
        addMouseMotionListener(navigator);
        addMouseWheelListener(navigator);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
//              The layers always cover the canvas
                trafficLayer.setBounds(0, 0, getWidth(), getHeight());
                mapLayer.setBounds(0, 0, getWidth(), getHeight());
            }
        });
    }

    public TrafficLayer getTrafficLayer() {
        return trafficLayer;
    }
}
