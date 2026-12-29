package org.example.GraphicalComponents;

// Node of the layers tree: a group or a map layer, each with its own checked state
public class LayerItem {
    private final String label;
    private final MapLayer.Layer layer; // null for groups, which have no plots of their own
    private boolean selected;

    // A group
    public LayerItem(String label) {
        this(label, null);
    }

    // A map layer
    public LayerItem(String label, MapLayer.Layer layer) {
        this.label = label;
        this.layer = layer;
    }

    public String getLabel() {
        return label;
    }

    public MapLayer.Layer getLayer() {
        return layer;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    @Override
    public String toString() {
        return label;
    }
}
