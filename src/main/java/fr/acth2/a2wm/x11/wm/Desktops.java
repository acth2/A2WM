package fr.acth2.a2wm.x11.wm;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import java.util.ArrayList;
import java.util.List;

public class Desktops {
    private final X11Connection x11Connection;
    private final List<List<X11.Window>> desktops = new ArrayList<>();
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

        if (index == this.current) {
            this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
            focusLast();
        }
    }

    public void remove(X11.Window window) {
        if (desktops.get(current).remove(window)) {
            focusLast();
        } else {
            desktops.forEach(windows -> windows.remove(window));
        }
    }

    public void switchDesktop(int index) {
        if (index == current || index < 0 || index >= desktops.size()) return;

        desktops.get(index).forEach(window -> this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window));
        desktops.get(current).forEach(window -> this.x11Connection.getX11().XUnmapWindow(this.x11Connection.getDisplay(), window));

        current = index;
        this.x11Connection.getX11Utilities().setRootCardinal("_NET_CURRENT_DESKTOP", current);
        focusLast();
    }

    private void focusLast() {
        List<X11.Window> windows = desktops.get(current);
        X11.Window window = windows.isEmpty() ? null : windows.get(windows.size() - 1);

        X11Extension.INSTANCE.XSetInputFocus(this.x11Connection.getDisplay(), window == null ? this.x11Connection.getRootWindow() : window, 1, new NativeLong(0));
        this.x11Connection.getX11Utilities().setActiveWindow(window);
    }

    public void cycle() {
        List<X11.Window> windows = desktops.get(current);
        if (windows.size() < 2) return;

        windows.add(0, windows.remove(windows.size() - 1));
        X11Extension.INSTANCE.XRaiseWindow(this.x11Connection.getDisplay(), windows.get(windows.size() - 1));
        focusLast();
    }

    public int getCurrent() {
        return current;
    }
}