package fr.acth2.a2wm.setup;

import fr.acth2.a2util.logging.Logger;

public class Environment {
    private boolean isHeadless;
    private boolean isSilent;
    private boolean isDebug;
    private boolean isSkiprc;

    public Environment() {
        this.isHeadless = false;
        this.isSilent = false;
        this.isDebug = false;
        this.isSkiprc = false;
    }

    public boolean check() throws Exception {
        String display = System.getenv("DISPLAY");
        String wayland = System.getenv("WAYLAND_DISPLAY");

        // check the windowing systems
        if ((display == null || display.isEmpty()) || (wayland != null && !wayland.isEmpty())) {
            Logger.err("Environment error: DISPLAY is not set or a Wayland session is detected");
            return false;
        }

        // wmctrl existence check
        if (new ProcessBuilder("sh", "-c", "command -v wmctrl").start().waitFor() != 0) {
            Logger.err("Environment error: wmctrl is not installed");
            return false;
        }

        // feh existence check
        if (new ProcessBuilder("sh", "-c", "command -v feh").start().waitFor() != 0) {
            Logger.err("Environment error: feh is not installed");
            return false;
        }

        // check if another wm isn't already running
        if (new ProcessBuilder("wmctrl", "-m").redirectErrorStream(true).start().waitFor() == 0) {
            Logger.err("Environment error: another WM is running");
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
}
