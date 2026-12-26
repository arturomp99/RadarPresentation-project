package org.example;

import org.example.GraphicalComponents.MapCanvas;

import javax.swing.*;
import java.awt.*;

public class MainForm {
    // MainForm is a SINGLETON
    private static final MainForm INSTANCE = new MainForm();

    private JPanel MainPanel;
    private JPanel SideMenu;
    private JPanel MapVisualization;
    private JSplitPane mainSplitPane;

    private MapCanvas mapCanvas;

    private final JFrame frame;

    public MainForm() {
        this.mapCanvas = new MapCanvas();

        MapVisualization.setLayout(new BorderLayout());
        MapVisualization.add(this.mapCanvas, BorderLayout.CENTER);

        this.frame = new JFrame("MainForm");
        this.frame.setContentPane(this.MainPanel);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.pack();

        this.mainSplitPane.setResizeWeight(0.22);
        this.mainSplitPane.setDividerLocation(0.22);
    }

    public static MainForm getInstance() {
        return INSTANCE;
    }

    public void show() {
        this.frame.setVisible(true);
    }

    public MapCanvas getMapCanvas() {
        return mapCanvas;
    }
}
