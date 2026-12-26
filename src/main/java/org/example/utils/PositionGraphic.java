package org.example.utils;

import de.serosystems.lib1090.Position;

import javax.swing.*;

public class PositionGraphic {
    private final JComponent canvas;

    public static final Position DEFAULT_CENTER =
            new Position(-0.4727777777777778, 39.489444444444445, (double)4.0F);
    private static final double DEFAULT_LONGITUDE_SPAN = 2.8;
    private static final double DEFAULT_LATITUDE_SPAN = 1.6;

    // Visible area, in degrees. Not final so that the view can be zoomed and panned
    private Position center = DEFAULT_CENTER;
    private double longitudeSpan = DEFAULT_LONGITUDE_SPAN;
    private double latitudeSpan = DEFAULT_LATITUDE_SPAN;

    public PositionGraphic(JPanel canvas) {
        this.canvas = canvas;
    }

    public int[] getPixelPosition(Position p) {
        double minLongitude = center.getLongitude() - longitudeSpan / 2;
        double maxLatitude = center.getLatitude() + latitudeSpan / 2;

        return new int[]{
                (int) (canvas.getWidth() * (p.getLongitude() - minLongitude) / longitudeSpan),
                (int) (canvas.getHeight() * (maxLatitude - p.getLatitude()) / latitudeSpan)
        };
    }

    public Position getCenter() {
        return center;
    }

    // For panning
    public void setCenter(Position center) {
        this.center = center;
    }

    public double getLongitudeSpan() {
        return longitudeSpan;
    }

    public double getLatitudeSpan() {
        return latitudeSpan;
    }

    // For zooming: smaller spans show a smaller area in more detail
    public void setSpan(double longitudeSpan, double latitudeSpan) {
        if (longitudeSpan <= 0 || latitudeSpan <= 0) {
            throw new IllegalArgumentException("Spans must be positive");
        }
        this.longitudeSpan = longitudeSpan;
        this.latitudeSpan = latitudeSpan;
    }
}
