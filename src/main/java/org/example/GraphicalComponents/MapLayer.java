package org.example.GraphicalComponents;

import org.example.utils.PositionGraphic;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MapLayer {

    private final List<MapPlot> mapPlots = new ArrayList<>();

    public MapLayer(
            VisualizationCanvas parentCanvas,
            PositionGraphic positionGraphic,
            boolean hasCoastlinePlot,
            boolean hasGeographyRegionsPlot,
            boolean hasRiversLakesPlot,
            boolean hasStatesProvincesPlot,
            boolean hasUrbanAreasPlot
    ) {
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
                    new MapPlot("/ne_10m_geography_regions_polys.json", new Color(165, 42, 42), positionGraphic)
            );
        }

        if (hasRiversLakesPlot) {
            this.mapPlots.add(
                    new MapPlot("/ne_10m_rivers_lake_centerlines.json", Color.CYAN, positionGraphic)
            );
        }

        if (hasStatesProvincesPlot) {
            this.mapPlots.add(
                    new MapPlot("/ne_10m_admin_1_states_provinces.json", Color.MAGENTA, positionGraphic)
            );
        }

        if (hasUrbanAreasPlot) {
            this.mapPlots.add(
                    new MapPlot("/ne_10m_populated_places.json", Color.WHITE, positionGraphic)
            );
            this.mapPlots.add(
                    new MapPlot("/ne_10m_urban_areas.json", Color.WHITE, positionGraphic)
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
