package fr.acth2.a2wm.x11.wm.tiling;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.Constants;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import java.awt.*;

public class TilingManager {
    private final int padding;
    private final int topbar_padding;
    private X11Connection x11Connection;

    private int border_width;
    private final String focusedborder_color;
    private final String unfocusedborder_color;
    private boolean hasBorders = true;

    private boolean topBarDetected = false;

    private X11.Window lastFocusedWindow;

    public TilingManager(X11Connection x11Connection, TaskScheduler taskScheduler) {
        this.padding = A2Utils.getMemoryManager().getInt("a2wm_padding", 8);
        this.topbar_padding = A2Utils.getMemoryManager().getInt("topbar_height") +
                              (A2Utils.getMemoryManager().getInt("topbar_padding") * 2) +
                              this.padding;

        this.x11Connection = x11Connection;

        this.border_width = A2Utils.getMemoryManager().getInt("a2wmborder_width", 2);
        this.focusedborder_color = A2Utils.getMemoryManager().getStr("a2wmborder_focused_color", this.x11Connection.getX11Utilities().x11color(Color.GRAY).toString());
        this.unfocusedborder_color = A2Utils.getMemoryManager().getStr("a2wmborder_unfocused_color", this.x11Connection.getX11Utilities().x11color(Color.BLACK).toString());

        if (border_width == -1) hasBorders = false;
    }

    public void addWindow(X11.Window window, boolean isResizable){
        if (!topBarDetected) {
            if (this.x11Connection.getX11WindowAttributes().hasFlag(window, Flag.TOPBAR)) {
                this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);

                this.topBarDetected = true;
                return;
            }
        }

        if (!isResizable) {
            // todo: make centered
            this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), window, 0, 0, 1, 1);
            this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
        }

        if (isResizable) {
            int x = this.padding;
            int y = this.topbar_padding;
            int width = Constants.SCREEN.width - (this.padding * 2);
            int height = (Constants.SCREEN.height - this.topbar_padding) - this.padding;

            this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
            this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), window, x, y, width, height);
        }

        X11Extension.INSTANCE.XSetInputFocus(this.x11Connection.getDisplay(), window, 1, new NativeLong(0));
        this.setActiveWindow(window, this.hasBorders);
    }

    public void setActiveWindow(X11.Window window) {
        this.setActiveWindow(window, false);
    }

    public void setActiveWindow(X11.Window window, boolean hasBorders) {
        if (hasBorders && this.lastFocusedWindow != null) {
            X11Extension.INSTANCE.XSetWindowBorder(this.x11Connection.getDisplay(), this.lastFocusedWindow, new NativeLong(Long.parseLong(unfocusedborder_color)));
        }

        if (window == null) this.x11Connection.getX11().XDeleteProperty(this.x11Connection.getDisplay(), this.x11Connection.getRootWindow(), this.x11Connection.getX11Utilities().atom(Flag.ACTIVE_WINDOW.getAtomName()));
        else this.x11Connection.getX11Utilities().setLongProperty(this.x11Connection.getRootWindow(), this.x11Connection.getX11Utilities().atom(Flag.ACTIVE_WINDOW.getAtomName()), X11.XA_WINDOW, window.longValue());

        if (hasBorders) {
            X11Extension.INSTANCE.XSetWindowBorder(this.x11Connection.getDisplay(), window, new NativeLong(Long.parseLong(focusedborder_color)));
            X11Extension.INSTANCE.XSetWindowBorderWidth(this.x11Connection.getDisplay(), window, this.border_width);
        }

        this.lastFocusedWindow = window;
    }
}
