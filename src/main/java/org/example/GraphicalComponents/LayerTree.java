package org.example.GraphicalComponents;

import javax.swing.*;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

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
        DefaultMutableTreeNode mapGroup = checkedNode(new LayerItem("Map layers"));
        mapGroup.add(checkedNode(new LayerItem("Coastline", MapLayer.Layer.COASTLINE)));
        mapGroup.add(uncheckedNode(new LayerItem("Geography regions", MapLayer.Layer.GEOGRAPHY_REGIONS)));
        mapGroup.add(uncheckedNode(new LayerItem("Rivers and lakes", MapLayer.Layer.RIVERS_LAKES)));
        mapGroup.add(uncheckedNode(new LayerItem("States and provinces", MapLayer.Layer.STATES_PROVINCES)));
        mapGroup.add(uncheckedNode(new LayerItem("Urban areas", MapLayer.Layer.URBAN_AREAS)));
        root.add(mapGroup);
        return new DefaultTreeModel(root);
    }

    private static DefaultMutableTreeNode checkedNode(LayerItem item) {
        item.setSelected(true);
        return new DefaultMutableTreeNode(item);
    }

    private static DefaultMutableTreeNode uncheckedNode(LayerItem item) {
        item.setSelected(false);
        return new DefaultMutableTreeNode(item);
    }

    // Every row, group or layer, keeps its own checked state. A group's state is not derived from its children
    public static boolean isSelected(DefaultMutableTreeNode node) {
        return ((LayerItem) node.getUserObject()).isSelected();
    }

    // Shows or hides the map layers as their rows are checked or unchecked.
    // Call once, after the tree and the map layer exist
    public static void connectToMap(JTree tree, MapLayer mapLayer) {
        DefaultTreeModel model = (DefaultTreeModel) tree.getModel();
        // Apply the starting state, then follow every change
        applyAll((DefaultMutableTreeNode) model.getRoot(), mapLayer);
        model.addTreeModelListener(new TreeModelListener() {
            @Override
            public void treeNodesChanged(TreeModelEvent e) {
                // nodeChanged reports the changed node; the root is reported without children
                if (e.getChildren() == null) {
                    return;
                }
                for (Object changed : e.getChildren()) {
                    applyNode((DefaultMutableTreeNode) changed, mapLayer);
                }
            }

            @Override
            public void treeNodesInserted(TreeModelEvent e) {
            }

            @Override
            public void treeNodesRemoved(TreeModelEvent e) {
            }

            @Override
            public void treeStructureChanged(TreeModelEvent e) {
            }
        });
    }

    private static void applyAll(DefaultMutableTreeNode node, MapLayer mapLayer) {
        applyNode(node, mapLayer);
        for (int i = 0; i < node.getChildCount(); i++) {
            applyAll((DefaultMutableTreeNode) node.getChildAt(i), mapLayer);
        }
    }

    // Only rows that stand for a map layer have plots to show or hide. Groups are skipped
    private static void applyNode(DefaultMutableTreeNode node, MapLayer mapLayer) {
        if (node.getUserObject() instanceof LayerItem item && item.getLayer() != null) {
            mapLayer.setLayerVisible(item.getLayer(), item.isSelected());
        }
    }

    // Clicking a row changes that row and everything below it. Its parent and siblings are not touched
    static void toggle(DefaultTreeModel model, DefaultMutableTreeNode node) {
        setSelected(model, node, !isSelected(node));
    }

    private static void setSelected(DefaultTreeModel model, DefaultMutableTreeNode node, boolean selected) {
        ((LayerItem) node.getUserObject()).setSelected(selected);
        model.nodeChanged(node); // Fires treeNodesChanged, which connectToMap listens to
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
