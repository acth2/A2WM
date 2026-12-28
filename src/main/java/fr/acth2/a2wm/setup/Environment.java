package fr.acth2.a2wm.setup;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2wm.x11.X11Connection;

import java.util.concurrent.atomic.AtomicBoolean;

public class Environment {
    private boolean isHeadless;
    private boolean isSilent;
    private boolean isDebug;
    private boolean isSkiprc;
    private X11Connection x11Connection;

    public Environment(X11Connection x11Connection) {
        this.x11Connection = x11Connection;
        this.isHeadless = false;
        this.isSilent = false;
        this.isDebug = false;
        this.isSkiprc = false;
    }

    public boolean setup() throws Exception {
        String displayEnv = System.getenv("DISPLAY");
        String waylandEnv = System.getenv("WAYLAND_DISPLAY");

        if (displayEnv == null || displayEnv.isBlank() || (waylandEnv != null && !waylandEnv.isBlank())) {
            Logger.err("Environment error: DISPLAY is not set or a Wayland session is detected");
            return false;
        }

        // Check feh
        try {
            if (new ProcessBuilder("sh", "-c", "command -v feh").start().waitFor() != 0) {
                Logger.err("Environment error: feh is not installed");
                return false;
            }
        } catch (Exception e) {
            Logger.err("Environment error: unable to check feh");
            return false;
        }

        AtomicBoolean denied = new AtomicBoolean(false);
        X11.XErrorHandler startupHandler = (d, e) -> {
            denied.set(true);
            return 0;
        };

        this.x11Connection.getX11().XSetErrorHandler(startupHandler);
        this.x11Connection.getX11().XSelectInput(this.x11Connection.getDisplay(), this.x11Connection.getRootWindow(),
                                                 new NativeLong(X11.SubstructureRedirectMask | X11.SubstructureNotifyMask));
        this.x11Connection.getX11().XSync(this.x11Connection.getDisplay(), false);

        if (denied.get()) {
            Logger.err("Environment error: another wm is running");
            return false;
        }

        this.x11Connection.setErrorHandler();
        return true;
    }

    public void setHeadless() {
        this.isHeadless = true;
    }

    public void setSilent() {
        this.isSilent = true;
    }

    public void setDebug() {
        this.isDebug = true;
    }

    public void setSkiprc() {
        this.isSkiprc = true;
    }

    public boolean isHeadless() {
        return this.isHeadless;
    }

    public boolean isSilent() {
        return this.isSilent;
    }

    public boolean isDebug() {
        return this.isDebug;
    }

    public boolean isSkiprc() {
        return this.isSkiprc;
    }


    public X11Connection getX11Connection() {
        return this.x11Connection;
    }
}
