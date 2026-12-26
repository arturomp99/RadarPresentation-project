package org.example.utils;

import de.serosystems.lib1090.Position;

import javax.swing.*;
import java.awt.geom.Rectangle2D;

public class PositionGraphic {
private final int canvasWidth;
    private final int canvasHeight;

    // Área geográfica visible en el canvas (x = longitud oeste, y = latitud sur).
    // Vista provisional alrededor del TMA de Valencia: sustituir por los límites reales del AIP.
    private final Rectangle2D.Double area = new Rectangle2D.Double(-1.9, 38.6, 2.8, 1.6);

    public PositionGraphic(JPanel canvas) {
        this.canvasWidth = canvas.getWidth();
        this.canvasHeight = canvas.getHeight();
    }

    public int[] getPixelPosition(Position p) {
        return new int[]{
                (int) (canvasWidth * (p.getLongitude() - area.getMinX()) / area.getWidth()),
                (int) (canvasHeight * (area.getMaxY() - p.getLatitude()) / area.getHeight())
        };
    }
}
