package org.example.GraphicalComponents;

import traffic.Traffic;

import javax.swing.*;
import java.awt.*;

public class TrafficPlot extends JComponent {
    private final int SIZE = 8;
    private final Color color = Color.WHITE;

    private Traffic traffic;

    public TrafficPlot(int[] pixelPosition, Traffic traffic) {
        setPixelPosition(pixelPosition);
        this.traffic = traffic;
    }

    // Centers the square on the given pixel
    public void setPixelPosition(int[] pixelPosition) {
        setBounds(pixelPosition[0] - SIZE / 2, pixelPosition[1] - SIZE / 2, SIZE, SIZE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(color);
        g.fillRect(0, 0, SIZE, SIZE);
    }

    public Traffic getTraffic() {
        return traffic;
    }
}
