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

    public MapPlot(String fileName, Color color, PositionGraphic positionGraphic) {
        this.fileName = fileName;
        this.color = color;
        this.positionGraphic = positionGraphic;
        this.lines = loadLines();
        setOpaque(false);
    }

    private List<Position> toLine(JsonArray coordinates) {
        List<Position> line = new ArrayList<>(coordinates.size());
        for (JsonElement element : coordinates) {
            JsonArray point = element.getAsJsonArray();
            line.add(new Position(point.get(0).getAsDouble(), point.get(1).getAsDouble(), 0.0));
        }
        return line;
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
                    // GeoJSON: each feature is a LineString or a MultiLineString of [longitude, latitude] pairs
                    case "LineString" -> lines.add(this.toLine(coordinates));
                    case "MultiLineString" -> coordinates.forEach(
                            part -> lines.add(this.toLine(part.getAsJsonArray())));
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
            g2.drawPolyline(x, y, line.size());
        }
        g2.dispose();
    }
}
