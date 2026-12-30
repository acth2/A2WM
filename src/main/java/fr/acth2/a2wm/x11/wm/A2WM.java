package fr.acth2.a2wm.x11.wm;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import java.awt.*;

public class A2WM {
    private X11Connection x11Connection;
    private TaskScheduler scheduler;
    private Desktops desktops;
    private Keybinds keybinds;

    public A2WM(X11Connection x11Connection, TaskScheduler scheduler) {
        this.x11Connection = x11Connection;
        this.scheduler = scheduler;
        this.desktops = new Desktops(this.x11Connection);
        this.keybinds = new Keybinds(this.x11Connection);
    }

    public void run() {
        scheduler.scheduleHeavy(() -> this.loop());
    }

    private void loop() {
        X11.XEvent event = new X11.XEvent();
        this.registerKeybinds();
        this.x11Connection.getX11Utilities().setActiveWindow(null);

        while (!Thread.currentThread().isInterrupted()) {
            this.x11Connection.getX11().XNextEvent(this.x11Connection.getDisplay(), event);
            SmartLogger.log("loop event " + event.type, true);
            try {
                this.dispatch(event);
            } catch (Throwable error) {
                SmartLogger.err("event " + event.type + " failed: " + error);
                error.printStackTrace();
            }
        }
    }

    private void dispatch(X11.XEvent event) {
        switch (event.type) {
            case X11.MapRequest -> this.desktops.add(((X11.XMapRequestEvent) event.readField("xmaprequest")).window);
            case X11.MapNotify -> this.desktops.mapped(((X11.XMapEvent) event.readField("xmap")).window);
            case X11.DestroyNotify -> this.desktops.remove(((X11.XDestroyWindowEvent) event.readField("xdestroywindow")).window);
            case X11.KeyPress -> this.keybinds.handle((X11.XKeyEvent) event.readField("xkey"));

            case X11.UnmapNotify -> {
                X11.XUnmapEvent unmap = (X11.XUnmapEvent) event.readField("xunmap");
                this.desktops.unmapped(unmap.window, unmap.send_event != 0);
            }

            case X11.ConfigureRequest -> {
                X11.XConfigureRequestEvent request = (X11.XConfigureRequestEvent) event.readField("xconfigurerequest");
                if (!this.desktops.isManaged(request.window)) this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), request.window, request.x, request.y, request.width, request.height);
            }

            case X11.ButtonPress -> {
                X11Extension.INSTANCE.XAllowEvents(this.x11Connection.getDisplay(), 2, new NativeLong(0));
                this.desktops.focus(((X11.XButtonEvent) event.readField("xbutton")).window);
            }
        }
    }

    private void registerKeybinds() {
        this.keybinds.bind("Tab", X11.Mod1Mask, this.desktops::cycle);
        this.keybinds.bind("Left", X11.Mod1Mask, () -> this.desktops.switchDesktop(this.desktops.getCurrent() - 1));
        this.keybinds.bind("Right", X11.Mod1Mask, () -> this.desktops.switchDesktop(this.desktops.getCurrent() + 1));
        this.keybinds.bind("F4", X11.Mod1Mask, this.desktops::closeFocused);
    }

    public void populateRoot() {
        X11.Window infoWindow = this.x11Connection.getX11().XCreateSimpleWindow(this.x11Connection.getDisplay(), this.x11Connection.getRootWindow(), 0, 0, 1, 1, 0, 0, 0);
        X11.Atom wmCheck = this.x11Connection.getX11Utilities().atom("_NET_SUPPORTING_WM_CHECK");

        this.x11Connection.getX11Utilities().setLongProperty(infoWindow, wmCheck, X11.XA_WINDOW, infoWindow.longValue());
        this.x11Connection.getX11Utilities().setUtf8Property(infoWindow, this.x11Connection.getX11Utilities().atom(Flag.WM_NAME.getAtomName()), "a2wm");
        this.x11Connection.getX11Utilities().setLongProperty(this.x11Connection.getRootWindow(), wmCheck, X11.XA_WINDOW, infoWindow.longValue());

        this.x11Connection.getX11Utilities().setLongProperty(
                this.x11Connection.getRootWindow(),
                this.x11Connection.getX11Utilities().atom("_NET_SUPPORTED"),
                X11.XA_ATOM,
                wmCheck.longValue(),
                this.x11Connection.getX11Utilities().atom(Flag.WM_NAME.getAtomName()).longValue(),
                this.x11Connection.getX11Utilities().atom(Flag.ACTIVE_WINDOW.getAtomName()).longValue(),
                this.x11Connection.getX11Utilities().atom(Flag.DESKTOP_NUMBERS.getAtomName()).longValue(),
                this.x11Connection.getX11Utilities().atom(Flag.CURRENT_DESKTOP.getAtomName()).longValue());

        this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
    }
}
