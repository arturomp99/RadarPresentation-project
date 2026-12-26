package org.example.GraphicalComponents;

import org.example.utils.PositionGraphic;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MapLayer {

    private final List<MapPlot> mapPlots = new ArrayList<>();

    public MapLayer(VisualizationCanvas parentCanvas, PositionGraphic positionGraphic, boolean hasCoastlinePlot, boolean hasGeographyRegionsPlot) {
        if (hasCoastlinePlot) {
            this.mapPlots.add(
                    new MapPlot("/ne_10m_coastline.json", Color.GREEN, positionGraphic)
            );
            this.mapPlots.add(
                    new MapPlot("/ne_10m_minor_islands_coastline.json", Color.GREEN, positionGraphic)
            );
        }

        if (hasGeographyRegionsPlot) {
            this.mapPlots.add(
                    new MapPlot("/ne_10m_geography_regions_polys.json", Color.MAGENTA, positionGraphic)
            );
        }

        for (MapPlot mapPlot : this.mapPlots) {
            parentCanvas.add(mapPlot);
        }
    }

    public void setBounds(int x, int y, int width, int height) {
        for (MapPlot mapPlot : this.mapPlots) {
            mapPlot.setBounds(x, y, width, height);
        }
    }
}
