package fr.acth2.a2wm.x11.wm;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;
import fr.acth2.a2wm.x11.X11WindowAttributes;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Desktops {
    private final X11Connection x11Connection;
    private final X11WindowAttributes attributes;
    private final List<List<X11.Window>> desktops = new ArrayList<>();
    private final Map<X11.Window, Integer> ignoredUnmaps = new HashMap<>();
    private final Layout layout = new Layout();
    private X11.Window focused;
    private X11.Window dock;
    private int current = 0;

    public Desktops(X11Connection x11Connection) {
        this.x11Connection = x11Connection;
        this.attributes = new X11WindowAttributes(x11Connection);
        this.desktops.add(new ArrayList<>());
        this.publish();
    }

    public void add(X11.Window window) {
        if (this.isManaged(window)) {
            this.focus(window);
            return;
        }

        if (this.isDock(window)) {
            this.dock = window;
            this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
            this.refresh();
            return;
        }

        if (!this.sharesDesktop(window) && !this.desktops.get(this.current).isEmpty()) {
            this.desktops.add(new ArrayList<>());
            this.show(this.desktops.size() - 1);
        }

        this.insert(window);
        this.desktops.get(this.current).add(window);
        this.grabClicks(window);
        this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
        this.focused = window;
        this.prune();
        this.refresh();
    }

    public void mapped(X11.Window window) {
        if (this.dock == null && this.isDock(window)) {
            this.dock = window;
            this.refresh();
        }
    }

    public void remove(X11.Window window) {
        if (window.equals(this.dock)) {
            this.dock = null;
            this.refresh();
            return;
        }
        this.ignoredUnmaps.remove(window);
        if (this.desktops.stream().noneMatch(windows -> windows.remove(window))) return;
        this.layout.remove(window);
        if (this.desktops.get(this.current).isEmpty() && this.desktops.size() > 1) this.show(this.current > 0 ? this.current - 1 : 1);
        this.prune();
        this.refresh();
    }

    public void unmapped(X11.Window window, boolean synthetic) {
        if (!synthetic && this.ignoredUnmaps.containsKey(window)) {
            this.ignoredUnmaps.computeIfPresent(window, (key, count) -> count > 1 ? count - 1 : null);
            return;
        }
        this.remove(window);
    }

    public void focus(X11.Window window) {
        for (int i = 0; i < this.desktops.size(); i++) {
            if (!this.desktops.get(i).contains(window)) continue;
            if (i != this.current) this.show(i);
            this.focused = window;
            this.prune();
            this.refresh();
            return;
        }
    }

    public void cycle() {
        List<X11.Window> all = this.desktops.stream().flatMap(List::stream).toList();
        if (!all.isEmpty()) this.focus(all.get((all.indexOf(this.focused) + 1) % all.size()));
    }

    public void switchDesktop(int index) {
        if (index == this.current || index < 0 || index >= this.desktops.size()) return;
        this.show(index);
        this.prune();
        this.refresh();
    }

    public boolean isManaged(X11.Window window) {
        return this.desktops.stream().anyMatch(windows -> windows.contains(window));
    }

    public int getCurrent() {
        return this.current;
    }

    private void show(int index) {
        if (index == this.current) return;
        this.desktops.get(index).forEach(window -> this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window));
        this.desktops.get(this.current).forEach(this::hide);
        this.current = index;
    }

    private void hide(X11.Window window) {
        this.ignoredUnmaps.merge(window, 1, Integer::sum);
        this.x11Connection.getX11().XUnmapWindow(this.x11Connection.getDisplay(), window);
    }

    private void prune() {
        for (int i = this.desktops.size() - 1; i >= 0; i--) {
            if (i == this.current || !this.desktops.get(i).isEmpty()) continue;
            this.desktops.remove(i);
            if (i < this.current) this.current--;
        }
    }

    private void refresh() {
        List<X11.Window> windows = this.desktops.get(this.current);
        if (!windows.contains(this.focused)) this.focused = windows.isEmpty() ? null : windows.get(windows.size() - 1);
        this.tile();
        this.paintBorders();
        X11Extension.INSTANCE.XSetInputFocus(this.x11Connection.getDisplay(), this.focused == null ? this.x11Connection.getRootWindow() : this.focused, 1, new NativeLong(0));
        this.x11Connection.getX11Utilities().setActiveWindow(this.focused);
        this.publish();
    }

    private void insert(X11.Window window) {
        if (this.desktops.get(this.current).isEmpty()) {
            this.layout.insert(window, null, false, false);
            return;
        }
        Point cursor = this.x11Connection.getX11Utilities().getPointer();
        X11.Window target = this.desktops.get(this.current).stream().filter(other -> this.bounds(other).contains(cursor)).findFirst().orElse(this.focused);
        Rectangle hovered = this.bounds(target);
        boolean stacked = hovered.height > hovered.width;
        this.layout.insert(window, target, stacked, stacked ? cursor.y < hovered.getCenterY() : cursor.x < hovered.getCenterX());
    }

    private void tile() {
        if (this.desktops.get(this.current).isEmpty()) return;
        X11.XWindowAttributes screen = this.x11Connection.getX11Utilities().getGeometry(this.x11Connection.getRootWindow());
        X11.XWindowAttributes bar = this.dock == null ? null : this.x11Connection.getX11Utilities().getGeometry(this.dock);
        int top = bar != null && bar.y < screen.height / 2 ? bar.y + bar.height : 0;
        int bottom = bar != null && bar.y >= screen.height / 2 ? bar.y : screen.height;
        int border = A2Utils.getMemoryManager().getInt("a2wmborder_width", 2);
        int gap = A2Utils.getMemoryManager().getInt("a2wmborder_padding", 8);
        this.layout.arrange(this.desktops.get(this.current).get(0), new Rectangle(gap, top + gap, screen.width - 2 * gap, bottom - top - 2 * gap), gap, (window, area) -> {
            X11Extension.INSTANCE.XSetWindowBorderWidth(this.x11Connection.getDisplay(), window, border);
            this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), window, area.x, area.y, area.width - 2 * border, area.height - 2 * border);
        });
    }

    private Rectangle bounds(X11.Window window) {
        X11.XWindowAttributes geometry = this.x11Connection.getX11Utilities().getGeometry(window);
        return new Rectangle(geometry.x, geometry.y, geometry.width, geometry.height);
    }

    private void paintBorders() {
        NativeLong focusedColor = new NativeLong(Long.parseLong(A2Utils.getMemoryManager().getStr("a2wmborder_focused_color", this.x11Connection.getX11Utilities().x11color(Color.GRAY).toString())));
        NativeLong unfocusedColor = new NativeLong(Long.parseLong(A2Utils.getMemoryManager().getStr("a2wmborder_unfocused_color", this.x11Connection.getX11Utilities().x11color(Color.BLACK).toString())));
        this.desktops.get(this.current).forEach(window -> X11Extension.INSTANCE.XSetWindowBorder(this.x11Connection.getDisplay(), window, window.equals(this.focused) ? focusedColor : unfocusedColor));
    }

    private void publish() {
        this.x11Connection.getX11Utilities().setRootCardinal(Flag.DESKTOP_NUMBERS.getAtomName(), this.desktops.size());
        this.x11Connection.getX11Utilities().setRootCardinal(Flag.CURRENT_DESKTOP.getAtomName(), this.current);
    }

    private boolean isDock(X11.Window window) {
        return this.attributes.hasFlag(window.longValue(), Flag.DOCK) || this.x11Connection.getX11Utilities().getChildren(window).stream().anyMatch(child -> this.attributes.hasFlag(child.longValue(), Flag.DOCK));
    }

    private boolean sharesDesktop(X11.Window window) {
        return ProcessHandle.of(this.x11Connection.getX11Utilities().getPid(window)).flatMap(process -> process.info().command()).map(command -> command.substring(command.lastIndexOf('/') + 1)).filter(name -> name.equals(A2Utils.getMemoryManager().getStr("default_terminal", "konsole")) || name.equals(A2Utils.getMemoryManager().getStr("default_explorer", "dolphin"))).isPresent();
    }

    public void closeFocused() {
        if (this.focused != null) this.x11Connection.getX11Utilities().close(this.focused);
    }

    private void grabClicks(X11.Window window) {
        X11Extension.INSTANCE.XGrabButton(this.x11Connection.getDisplay(), 0, 1 << 15, window, 0, X11.ButtonPressMask, 0, X11.GrabModeAsync, null, new NativeLong(0));
    }
}