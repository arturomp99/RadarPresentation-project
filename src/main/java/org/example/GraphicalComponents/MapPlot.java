package org.example.GraphicalComponents;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.serosystems.lib1090.Position;
import org.example.utils.PositionGraphic;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MapPlot extends JComponent {
    private final String fileName; // All files are downloaded from Natural Earth and reformatted around Valencia (-clip bbox=-13.07,33.89,12.13,45.09) as GeoJSON with mapshaper
    private final PositionGraphic positionGraphic;
    private final List<List<Position>> lines;
    private Color color;
    private static final int POINT_RADIUS = 3; // Radius of the dot drawn for point features

    public MapPlot(String fileName, Color color, PositionGraphic positionGraphic) {
        this.fileName = fileName;
        this.color = color;
        this.positionGraphic = positionGraphic;
        this.lines = loadLines();
        setOpaque(false);
    }

    // GeoJSON positions are [longitude, latitude]
    private Position toPosition(JsonArray point) {
        return new Position(point.get(0).getAsDouble(), point.get(1).getAsDouble(), 0.0);
    }

    private List<Position> toLine(JsonArray coordinates) {
        List<Position> line = new ArrayList<>(coordinates.size());
        for (JsonElement element : coordinates) {
            line.add(this.toPosition(element.getAsJsonArray()));
        }
        return line;
    }

    // Each ring is closed (its last point repeats the first), so drawing it as a polyline outlines the polygon
    private void addRings(List<List<Position>> lines, JsonArray rings) {
        for (JsonElement ring : rings) {
            lines.add(this.toLine(ring.getAsJsonArray()));
        }
    }

    private List<List<Position>> loadLines() {
        try (InputStream in = MapPlot.class.getResourceAsStream(this.fileName)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found: " + this.fileName);
            }
            Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            List<List<Position>> lines = new ArrayList<>();
            for (JsonElement feature : root.getAsJsonArray("features")) {
                JsonObject geometry = feature.getAsJsonObject().getAsJsonObject("geometry");
                JsonArray coordinates = geometry.getAsJsonArray("coordinates");
                switch (geometry.get("type").getAsString()) {
                    // GeoJSON: positions are [longitude, latitude] pairs
                    case "LineString" -> lines.add(this.toLine(coordinates));
                    case "MultiLineString" -> coordinates.forEach(
                            part -> lines.add(this.toLine(part.getAsJsonArray())));
                    // A polygon is a list of rings (outer boundary first, then holes)
                    case "Polygon" -> this.addRings(lines, coordinates);
                    // A multipolygon is a list of polygons
                    case "MultiPolygon" -> coordinates.forEach(
                            polygon -> this.addRings(lines, polygon.getAsJsonArray()));
                    // A point is a single position, kept as a one-element line
                    case "Point" -> lines.add(List.of(this.toPosition(coordinates)));
                }
            }
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(this.color);

        for (List<Position> line : this.lines) {
            int[] x = new int[line.size()];
            int[] y = new int[line.size()];
            for (int i = 0; i < line.size(); i++) {
                int[] pixel = positionGraphic.getPixelPosition(line.get(i));
                x[i] = pixel[0];
                y[i] = pixel[1];
            }
            if (line.size() == 1) {
                // Point feature: draw a dot instead of a polyline
                g2.fillOval(x[0] - POINT_RADIUS, y[0] - POINT_RADIUS, 2 * POINT_RADIUS, 2 * POINT_RADIUS);
            } else {
                g2.drawPolyline(x, y, line.size());
            }
        }
        g2.dispose();
    }
}
