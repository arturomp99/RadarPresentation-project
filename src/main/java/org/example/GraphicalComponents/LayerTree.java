package org.example.GraphicalComponents;

import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

// Builds the layers tree: one group of map layers, each layer a checkable leaf.
// Runs on the EDT (Swing components and mouse events)
public final class LayerTree {

    private LayerTree() {
    }

    // Called by MainForm.createUIComponents() for the tree bound in MainForm.form
    public static JTree createTree() {
        JTree tree = new JTree(buildModel());
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true); // Without this, the top-level groups have no expand handles
        tree.setCellRenderer(new LayerTreeRenderer());
        tree.addMouseListener(new ToggleListener(tree));
        return tree;
    }

    private static DefaultTreeModel buildModel() {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(new LayerItem("Layers"));
        DefaultMutableTreeNode mapGroup = new DefaultMutableTreeNode(new LayerItem("Map layers"));
        for (String label : List.of("Coastline", "Geography regions", "Rivers and lakes",
                "States and provinces", "Urban areas")) {
            mapGroup.add(new DefaultMutableTreeNode(new LayerItem(label)));
        }
        root.add(mapGroup);
        return new DefaultTreeModel(root);
    }

    // Every row, group or layer, keeps its own checked state. A group's state is not derived from its children
    public static boolean isSelected(DefaultMutableTreeNode node) {
        return ((LayerItem) node.getUserObject()).isSelected();
    }

    // Clicking a row changes that row and everything below it. Its parent and siblings are not touched
    static void toggle(DefaultTreeModel model, DefaultMutableTreeNode node) {
        setSelected(model, node, !isSelected(node));
    }

    private static void setSelected(DefaultTreeModel model, DefaultMutableTreeNode node, boolean selected) {
        ((LayerItem) node.getUserObject()).setSelected(selected);
        if (node.isLeaf()) {
            // TODO: show or hide the map plots of this layer (MapLayer) so they match the selected state
        }
        model.nodeChanged(node);
        for (int i = 0; i < node.getChildCount(); i++) {
            setSelected(model, (DefaultMutableTreeNode) node.getChildAt(i), selected);
        }
    }

    private static final class ToggleListener extends MouseAdapter {
        private final JTree tree;

        ToggleListener(JTree tree) {
            this.tree = tree;
        }

        @Override
        public void mouseClicked(MouseEvent e) {
            if (!SwingUtilities.isLeftMouseButton(e)) {
                return;
            }
            TreePath path = tree.getPathForLocation(e.getX(), e.getY());
            if (path == null) {
                return;
            }
            Rectangle bounds = tree.getPathBounds(path);
            if (bounds == null || e.getX() < bounds.x) {
                return; // Click on the expand handle, not on the checkbox
            }
            DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
            toggle((DefaultTreeModel) tree.getModel(), node);
        }
    }
}
