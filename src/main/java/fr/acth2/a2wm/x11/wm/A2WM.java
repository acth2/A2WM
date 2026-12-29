package fr.acth2.a2wm.x11.wm;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import java.awt.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class A2WM {
    private X11Connection x11Connection;
    private TaskScheduler scheduler;

    public A2WM(X11Connection x11Connection, TaskScheduler scheduler) {
        this.x11Connection = x11Connection;
        this.scheduler = scheduler;
    }

    public void run() {
        scheduler.scheduleHeavy(() -> this.loop());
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
                    this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), map.window);
                    X11Extension.INSTANCE.XSetInputFocus(this.x11Connection.getDisplay(), map.window, 1, new NativeLong(0));
                    active = map.window;
                    this.x11Connection.getX11Utilities().setActiveWindow(active);

                    flush = true;
                }
                case X11.ConfigureRequest -> {
                    X11.XConfigureRequestEvent request = (X11.XConfigureRequestEvent) event.readField("xconfigurerequest");
                    this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), request.window, request.x, request.y, request.width, request.height);

                    flush = true;
                }
                case X11.DestroyNotify -> {
                    X11.XDestroyWindowEvent destroyed = (X11.XDestroyWindowEvent) event.readField("xdestroywindow");
                    if (destroyed.window.equals(active)) {
                        active = null;
                        this.x11Connection.getX11Utilities().setActiveWindow(null);
                    }
                }
            }

            if (flush) this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
        }
    }

    public void populateRoot() {
        X11.Window infoWindow = this.x11Connection.getX11().XCreateSimpleWindow(this.x11Connection.getDisplay(), this.x11Connection.getRootWindow(), 0, 0, 1, 1, 0, 0, 0);
        X11.Atom wmCheck = this.x11Connection.getX11Utilities().atom("_NET_SUPPORTING_WM_CHECK");

        this.x11Connection.getX11Utilities().setLongProperty(infoWindow, wmCheck, X11.XA_WINDOW, infoWindow.longValue());
        this.x11Connection.getX11Utilities().setUtf8Property(infoWindow, this.x11Connection.getX11Utilities().atom("_NET_WM_NAME"), "a2wm");
        this.x11Connection.getX11Utilities().setLongProperty(this.x11Connection.getRootWindow(), wmCheck, X11.XA_WINDOW, infoWindow.longValue());

        this.x11Connection.getX11Utilities().setLongProperty(
                this.x11Connection.getRootWindow(),
                this.x11Connection.getX11Utilities().atom("_NET_SUPPORTED"),
                X11.XA_ATOM,
                wmCheck.longValue(),
                this.x11Connection.getX11Utilities().atom("_NET_WM_NAME").longValue(),
                this.x11Connection.getX11Utilities().atom("_NET_ACTIVE_WINDOW").longValue());

        this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
    }
}
