package org.example;

import org.example.GraphicalComponents.LayerTree;
import org.example.GraphicalComponents.VisualizationCanvas;

import javax.swing.*;
import java.awt.*;

public class MainForm {
    // MainForm is a SINGLETON
    private static final MainForm INSTANCE = new MainForm();
    private final JFrame frame;
    private JPanel MainPanel;
    private JPanel SideMenu;
    private JPanel MapVisualization;
    private JSplitPane mainSplitPane;
    private JSplitPane secondSplitPane;
    private JPanel BottomMenu;
    private JTree LayersCollapsibleSection;
    private JTabbedPane BottomMenuTabs;
    private JPanel FlightDetailsTabPanel;
    private JPanel OtherDetailsTabPanel;
    private VisualizationCanvas visualizationCanvas;

    public MainForm() {
        this.visualizationCanvas = new VisualizationCanvas();
        LayerTree.connectToMap(LayersCollapsibleSection, this.visualizationCanvas.getMapLayer());

        MapVisualization.setLayout(new BorderLayout());
        MapVisualization.add(this.visualizationCanvas, BorderLayout.CENTER);

        this.frame = new JFrame("MainForm");
        this.frame.setContentPane(this.MainPanel);
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.pack();

        this.mainSplitPane.setResizeWeight(0.22);
        this.mainSplitPane.setDividerLocation(0.22);

        this.secondSplitPane.setResizeWeight(0.80);
        this.secondSplitPane.setDividerLocation(0.80);
    }

    public static MainForm getInstance() {
        return INSTANCE;
    }

    public void show() {
        this.frame.setVisible(true);
    }

    public VisualizationCanvas getMapCanvas() {
        return visualizationCanvas;
    }

    private void createUIComponents() {
        LayersCollapsibleSection = LayerTree.createTree();
    }
}
