package fr.acth2.a2wm.x11.wm;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Desktops {
    private final X11Connection x11Connection;
    private final List<List<X11.Window>> desktops = new ArrayList<>();
    private final Map<X11.Window, Integer> ignoredUnmaps = new HashMap<>();

    private int current = 0;

    public Desktops(X11Connection x11Connection, int count) {
        this.x11Connection = x11Connection;

        for (int i = 0; i < count; i++) {
            this.desktops.add(new ArrayList<>());
        }

        this.x11Connection.getX11Utilities().setRootCardinal("_NET_NUMBER_OF_DESKTOPS", count);
        this.x11Connection.getX11Utilities().setRootCardinal("_NET_CURRENT_DESKTOP", current);
    }

    public void add(X11.Window window, int index) {
        this.desktops.forEach(windows -> windows.remove(window));
        this.desktops.get(index).add(window);
        this.grabClicks(window);

        if (index == this.current) {
            this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
            focusLast();
        }
    }

    public void remove(X11.Window window) {
        ignoredUnmaps.remove(window);

        if (this.desktops.get(this.current).remove(window)) {
            focusLast();
        } else {
            this.desktops.forEach(windows -> windows.remove(window));
        }
    }

    public void switchDesktop(int index) {
        if (index == this.current || index < 0 || index >= this.desktops.size()) return;

        this.desktops.get(index).forEach(window -> this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window));
        this.desktops.get(this.current).forEach(this::hide);

        this.current = index;
        this.x11Connection.getX11Utilities().setRootCardinal("_NET_CURRENT_DESKTOP", this.current);
        this.focusLast();
    }

    private void focusLast() {
        List<X11.Window> windows = desktops.get(current);
        X11.Window focused = windows.isEmpty() ? null : windows.get(windows.size() - 1);

        long a2wmborder_focused_color = Long.parseLong(A2Utils.getMemoryManager().getStr("a2wmborder_focused_color", this.x11Connection.getX11Utilities().x11color(Color.GRAY).toString()));
        long a2wmborder_unfocused_color = Long.parseLong(A2Utils.getMemoryManager().getStr("a2wmborder_unfocused_color", this.x11Connection.getX11Utilities().x11color(Color.BLACK).toString()));

        for (X11.Window window : windows) {
            X11Extension.INSTANCE.XSetWindowBorderWidth(this.x11Connection.getDisplay(), window, A2Utils.getMemoryManager().getInt("a2wmborder_width"));
            X11Extension.INSTANCE.XSetWindowBorder(this.x11Connection.getDisplay(), window, new NativeLong(window.equals(focused) ? a2wmborder_focused_color : a2wmborder_unfocused_color));
        }

        X11Extension.INSTANCE.XSetInputFocus(this.x11Connection.getDisplay(), focused == null ? this.x11Connection.getRootWindow() : focused, 1, new NativeLong(0));
        this.x11Connection.getX11Utilities().setActiveWindow(focused);
    }

    private void hide(X11.Window window) {
        ignoredUnmaps.merge(window, 1, Integer::sum);
        this.x11Connection.getX11().XUnmapWindow(this.x11Connection.getDisplay(), window);
    }

    public void unmapped(X11.Window window, boolean synthetic) {
        if (!synthetic && ignoredUnmaps.containsKey(window)) {
            ignoredUnmaps.computeIfPresent(window, (key, count) -> count > 1 ? count - 1 : null);
            return;
        }
        remove(window);
    }

    private void grabClicks(X11.Window window) {
        X11Extension.INSTANCE.XGrabButton(this.x11Connection.getDisplay(), 0, 1 << 15, window, 0, X11.ButtonPressMask, 0, X11.GrabModeAsync, null, new NativeLong(0));
    }

    public void focus(X11.Window window) {
        List<X11.Window> windows = desktops.get(current);
        if (!windows.remove(window)) return;

        windows.add(window);
        X11Extension.INSTANCE.XRaiseWindow(this.x11Connection.getDisplay(), window);
        this.focusLast();
    }

    public void cycle() {
        List<X11.Window> windows = desktops.get(current);
        if (windows.size() < 2) return;

        windows.add(0, windows.remove(windows.size() - 1));
        X11Extension.INSTANCE.XRaiseWindow(this.x11Connection.getDisplay(), windows.get(windows.size() - 1));
        this.focusLast();
    }

    public int getCurrent() {
        return current;
    }
}