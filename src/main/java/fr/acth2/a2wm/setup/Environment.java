package fr.acth2.a2wm.setup;

import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11WindowManagerDetector;

import java.awt.*;

public class Environment {
    private boolean isHeadless;
    private boolean isSilent;
    private boolean isDebug;
    private boolean isSkiprc;
    private X11Connection x11Connection;

    public Environment() {
        this.isHeadless = false;
        this.isSilent = false;
        this.isDebug = false;
        this.isSkiprc = false;
    }

    public boolean check() throws Exception {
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

        try {
            this.x11Connection = new X11Connection();
        } catch (Exception e) {
            Logger.err("Environment error: cannot connect to X11");
            return false;
        }

        X11WindowManagerDetector detector = new X11WindowManagerDetector(this.x11Connection);
        if (detector.isAnotherWindowManagerRunning()) {
            Logger.err("Environment error: another WM is running");
            this.x11Connection.close();
            this.x11Connection = null;
            return false;
        }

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
