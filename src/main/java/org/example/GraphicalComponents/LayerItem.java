package org.example.GraphicalComponents;

// Leaf of the layers tree: one checkable map layer
public class LayerItem {
    private final String label;
    private boolean selected;

    public LayerItem(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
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
