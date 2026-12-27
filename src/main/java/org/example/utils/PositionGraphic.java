package org.example.utils;

import de.serosystems.lib1090.Position;

import javax.swing.*;

public class PositionGraphic {
    public static final Position DEFAULT_CENTER =
            new Position(-0.4727777777777778, 39.489444444444445, (double) 4.0F);
    private static final double DEFAULT_LONGITUDE_SPAN = 2.8;
    private static final double DEFAULT_LATITUDE_SPAN = 1.6;
    // Zoom limits, as multiples of the default spans (smaller is closer)
    private static final double MIN_SCALE = 0.1;
    private static final double MAX_SCALE = 6.0;
    // Area covered by the map files: the center cannot leave it
    private static final double MIN_LONGITUDE = -13.07;
    private static final double MAX_LONGITUDE = 12.13;
    private static final double MIN_LATITUDE = 33.89;
    private static final double MAX_LATITUDE = 45.09;

    private final JComponent canvas;

    // Visible area, in degrees. Not final so that the view can be zoomed and panned
    private Position center;
    private double longitudeSpan;
    private double latitudeSpan;

    public PositionGraphic(JPanel canvas) {
        this.canvas = canvas;
        this.center = DEFAULT_CENTER;
        this.longitudeSpan = DEFAULT_LONGITUDE_SPAN;
        this.latitudeSpan = DEFAULT_LATITUDE_SPAN;
    }

    public int[] getPixelPosition(Position p) {
        double minLongitude = center.getLongitude() - longitudeSpan / 2;
        double maxLatitude = center.getLatitude() + latitudeSpan / 2;

        return new int[]{
                (int) (canvas.getWidth() * (p.getLongitude() - minLongitude) / longitudeSpan),
                (int) (canvas.getHeight() * (maxLatitude - p.getLatitude()) / latitudeSpan)
        };
    }

    // Inverse of getPixelPosition
    public Position getGeoPosition(int x, int y) {
        double minLongitude = center.getLongitude() - longitudeSpan / 2;
        double maxLatitude = center.getLatitude() + latitudeSpan / 2;

        return new Position(
                minLongitude + longitudeSpan * x / canvas.getWidth(),
                maxLatitude - latitudeSpan * y / canvas.getHeight(),
                0.0);
    }

    // Scales the visible area keeping the point under the pixel (x, y) in place.
    // A factor below 1 zooms in, above 1 zooms out
    public void zoomAt(int x, int y, double factor) {
        if (canvas.getWidth() == 0 || canvas.getHeight() == 0) {
            return;
        }

        Position anchor = getGeoPosition(x, y);

        double newLongitudeSpan = Math.clamp(longitudeSpan * factor,
                DEFAULT_LONGITUDE_SPAN * MIN_SCALE, DEFAULT_LONGITUDE_SPAN * MAX_SCALE);
        // Both spans change by the same ratio
        latitudeSpan *= newLongitudeSpan / longitudeSpan;
        longitudeSpan = newLongitudeSpan;

        moveCenter(
                anchor.getLongitude() + longitudeSpan * (0.5 - (double) x / canvas.getWidth()),
                anchor.getLatitude() - latitudeSpan * (0.5 - (double) y / canvas.getHeight()));
    }

    // Moves the view so that the map follows a drag of the given pixels
    public void pan(int dxPixels, int dyPixels) {
        if (canvas.getWidth() == 0 || canvas.getHeight() == 0) {
            return;
        }
        moveCenter(
                center.getLongitude() - longitudeSpan * dxPixels / canvas.getWidth(),
                center.getLatitude() + latitudeSpan * dyPixels / canvas.getHeight());
    }

    public void reset() {
        center = DEFAULT_CENTER;
        longitudeSpan = DEFAULT_LONGITUDE_SPAN;
        latitudeSpan = DEFAULT_LATITUDE_SPAN;
    }

    private void moveCenter(double longitude, double latitude) {
        center = new Position(
                Math.clamp(longitude, MIN_LONGITUDE, MAX_LONGITUDE),
                Math.clamp(latitude, MIN_LATITUDE, MAX_LATITUDE),
                0.0);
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
