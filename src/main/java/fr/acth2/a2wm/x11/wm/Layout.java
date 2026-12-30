package fr.acth2.a2wm.x11.wm;

import com.sun.jna.platform.unix.X11;

import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class Layout {
    private final Map<X11.Window, Tile> leaves = new HashMap<>();

    private static class Tile {
        private Tile parent;
        private Tile first;
        private Tile second;
        private X11.Window window;
        private boolean stacked;

        private Tile(Tile parent, X11.Window window) {
            this.parent = parent;
            this.window = window;
        }
    }

    public void insert(X11.Window window, X11.Window target, boolean stacked, boolean before) {
        Tile node = this.leaves.get(target);
        if (node == null) {
            this.leaves.put(window, new Tile(null, window));
            return;
        }
        Tile old = new Tile(node, target);
        Tile fresh = new Tile(node, window);
        node.window = null;
        node.stacked = stacked;
        node.first = before ? fresh : old;
        node.second = before ? old : fresh;
        this.leaves.put(target, old);
        this.leaves.put(window, fresh);
    }

    public void remove(X11.Window window) {
        Tile leaf = this.leaves.remove(window);
        if (leaf == null || leaf.parent == null) return;
        Tile node = leaf.parent;
        Tile sibling = node.first == leaf ? node.second : node.first;
        node.window = sibling.window;
        node.first = sibling.first;
        node.second = sibling.second;
        node.stacked = sibling.stacked;
        if (node.window != null) {
            this.leaves.put(node.window, node);
            return;
        }
        node.first.parent = node;
        node.second.parent = node;
    }

    public void arrange(X11.Window any, Rectangle area, int gap, BiConsumer<X11.Window, Rectangle> place) {
        Tile node = this.leaves.get(any);
        while (node.parent != null) node = node.parent;
        this.arrange(node, area, gap, place);
    }

    private void arrange(Tile node, Rectangle area, int gap, BiConsumer<X11.Window, Rectangle> place) {
        if (node.window != null) {
            place.accept(node.window, area);
            return;
        }
        int width = node.stacked ? area.width : (area.width - gap) / 2;
        int height = node.stacked ? (area.height - gap) / 2 : area.height;
        this.arrange(node.first, new Rectangle(area.x, area.y, width, height), gap, place);
        this.arrange(node.second, new Rectangle(node.stacked ? area.x : area.x + width + gap, node.stacked ? area.y + height + gap : area.y, node.stacked ? width : area.width - width - gap, node.stacked ? area.height - height - gap : height), gap, place);
    }
}