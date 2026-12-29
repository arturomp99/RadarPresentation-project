package org.example.GraphicalComponents;

import org.example.utils.PositionGraphic;

import java.awt.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MapLayer {

    // The map layers that can be shown or hidden. Each one is made of one or more MapPlots
    public enum Layer {
        COASTLINE,
        GEOGRAPHY_REGIONS,
        RIVERS_LAKES,
        STATES_PROVINCES,
        URBAN_AREAS
    }

    private final VisualizationCanvas parentCanvas;
    private final Map<Layer, List<MapPlot>> mapPlots = new EnumMap<>(Layer.class);

    // Every layer is created and visible; the layers tree hides the ones that are unchecked
    public MapLayer(VisualizationCanvas parentCanvas, PositionGraphic positionGraphic) {
        this.parentCanvas = parentCanvas;

        addPlot(Layer.COASTLINE, "/ne_10m_coastline.json", Color.GREEN, positionGraphic);
        addPlot(Layer.COASTLINE, "/ne_10m_minor_islands_coastline.json", Color.GREEN, positionGraphic);
        addPlot(Layer.GEOGRAPHY_REGIONS, "/ne_10m_geography_regions_polys.json", new Color(165, 42, 42), positionGraphic);
        addPlot(Layer.RIVERS_LAKES, "/ne_10m_rivers_lake_centerlines.json", Color.CYAN, positionGraphic);
        addPlot(Layer.STATES_PROVINCES, "/ne_10m_admin_1_states_provinces.json", Color.MAGENTA, positionGraphic);
        addPlot(Layer.URBAN_AREAS, "/ne_10m_populated_places.json", Color.WHITE, positionGraphic);
        addPlot(Layer.URBAN_AREAS, "/ne_10m_urban_areas.json", Color.WHITE, positionGraphic);
    }

    private void addPlot(Layer layer, String fileName, Color color, PositionGraphic positionGraphic) {
        MapPlot mapPlot = new MapPlot(fileName, color, positionGraphic);
        this.mapPlots.computeIfAbsent(layer, key -> new ArrayList<>()).add(mapPlot);
        this.parentCanvas.add(mapPlot);
    }

    public void setBounds(int x, int y, int width, int height) {
        for (List<MapPlot> plots : this.mapPlots.values()) {
            for (MapPlot mapPlot : plots) {
                mapPlot.setBounds(x, y, width, height);
            }
        }
    }

    // Shows or hides every plot of one layer
    public void setLayerVisible(Layer layer, boolean visible) {
        for (MapPlot mapPlot : this.mapPlots.getOrDefault(layer, List.of())) {
            mapPlot.setVisible(visible);
        }
        this.parentCanvas.repaint();
    }
}
