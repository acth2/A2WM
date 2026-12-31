package fr.acth2.a2wm.x11.wm;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;
import fr.acth2.a2wm.x11.wm.tiling.TilingManager;

public class A2WM {
    private final X11Connection x11Connection;
    private final TaskScheduler scheduler;
    private final TilingManager tilingManager;

    public A2WM(X11Connection x11Connection, TaskScheduler scheduler) {
        this.x11Connection = x11Connection;
        this.scheduler = scheduler;
        this.tilingManager = new TilingManager(this.x11Connection, this.scheduler);
    }

    public void run() {
        this.scheduler.scheduleHeavy(this::loop);
    }

    private void loop() {
        X11.XEvent event = new X11.XEvent();
        X11.Window active = null;

        this.x11Connection.getX11Utilities().setActiveWindow(null);

        while (!Thread.currentThread().isInterrupted()) {
            boolean flush = false;
            this.x11Connection.getX11().XNextEvent(this.x11Connection.getDisplay(), event);

            switch (event.type) {
                case X11.MapRequest -> {
                    X11.XMapRequestEvent map = (X11.XMapRequestEvent) event.readField("xmaprequest");

                    // todo: fill isResizable
                    this.tilingManager.addWindow(map.window, false);

                    active = map.window;
                    flush = true;
                }

                /*
                case X11.ConfigureRequest -> {
                    X11.XConfigureRequestEvent request = (X11.XConfigureRequestEvent) event.readField("xconfigurerequest");
                    this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), request.window, request.x, request.y, request.width, request.height);
                    flush = true;
                }
                */

                case X11.DestroyNotify -> {
                    X11.XDestroyWindowEvent destroyed = (X11.XDestroyWindowEvent) event.readField("xdestroywindow");
                    if (destroyed.window.equals(active)) {
                        active = null;
                        this.x11Connection.getX11Utilities().setActiveWindow(null);
                        flush = true;
                    }
                }
            }

            if (flush) this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
        }
    }

    public void populateRoot() {
        X11Utilities utilities = this.x11Connection.getX11Utilities();
        X11.Window root = this.x11Connection.getRootWindow();
        X11.Window infoWindow = this.x11Connection.getX11().XCreateSimpleWindow(this.x11Connection.getDisplay(), root, 0, 0, 1, 1, 0, 0, 0);
        X11.Atom wmCheck = utilities.atom("_NET_SUPPORTING_WM_CHECK");

        utilities.setLongProperty(infoWindow, wmCheck, X11.XA_WINDOW, infoWindow.longValue());
        utilities.setUtf8Property(infoWindow, utilities.atom(Flag.WM_NAME.getAtomName()), "a2wm");
        utilities.setLongProperty(root, wmCheck, X11.XA_WINDOW, infoWindow.longValue());
        utilities.setLongProperty(root, utilities.atom("_NET_SUPPORTED"), X11.XA_ATOM, wmCheck.longValue(), utilities.atom(Flag.STATE.getAtomName()).longValue(),
                utilities.atom(Flag.ACTIVE_WINDOW.getAtomName()).longValue());

        this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
    }
}