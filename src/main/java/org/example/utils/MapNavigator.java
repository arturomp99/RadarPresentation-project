package org.example.utils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

// Mouse control of the map: wheel zooms, left drag pans, double click resets the view
public class MapNavigator extends MouseAdapter {
    private static final double ZOOM_STEP = 1.2;

    private final PositionGraphic positionGraphic;
    private final Runnable onViewChanged;
    private Point lastDragPoint;

    public MapNavigator(PositionGraphic positionGraphic, Runnable onViewChanged) {
        this.positionGraphic = positionGraphic;
        this.onViewChanged = onViewChanged;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        double factor = Math.pow(ZOOM_STEP, e.getPreciseWheelRotation());
        positionGraphic.zoomAt(e.getX(), e.getY(), factor);
        onViewChanged.run();
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
            lastDragPoint = e.getPoint();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastDragPoint == null || !SwingUtilities.isLeftMouseButton(e)) {
            return;
        }
        positionGraphic.pan(e.getX() - lastDragPoint.x, e.getY() - lastDragPoint.y);
        lastDragPoint = e.getPoint();
        onViewChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e)) {
            lastDragPoint = null;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
            positionGraphic.reset();
            onViewChanged.run();
        }
    }
}
