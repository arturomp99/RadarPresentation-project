package org.example.GraphicalComponents;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeCellRenderer;
import java.awt.*;

// Draws every row of the layers tree as a checkbox showing that row's own checked state
public class LayerTreeRenderer implements TreeCellRenderer {
    private final JCheckBox checkBox = new JCheckBox();

    public LayerTreeRenderer() {
        checkBox.setOpaque(true);
    }

    @Override
    public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected,
                                                  boolean expanded, boolean leaf, int row, boolean hasFocus) {
        DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
        checkBox.setText(String.valueOf(node.getUserObject()));
        checkBox.setSelected(LayerTree.isSelected(node));
        checkBox.setBackground(selected
                ? UIManager.getColor("Tree.selectionBackground")
                : tree.getBackground());
        checkBox.setForeground(selected
                ? UIManager.getColor("Tree.selectionForeground")
                : tree.getForeground());
        return checkBox;
    }
}
