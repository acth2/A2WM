package fr.acth2.a2wm.setup;

import fr.acth2.a2util.logging.Logger;

public class Environment {

    public Environment() {
    }

    public boolean check() throws Exception {
        String display = System.getenv("DISPLAY");
        String wayland = System.getenv("WAYLAND_DISPLAY");

        if (!(display != null && !display.isEmpty() && (wayland == null || wayland.isEmpty()))) {
            Logger.err("Environment error: DISPLAY is not set or a Wayland session is detected");
            return false;
        }

        if (new ProcessBuilder("sh", "-c", "command -v wmctrl").start().waitFor() != 0) {
            Logger.err("Environment error: wmctrl is not installed");
            return false;
        }

        if (new ProcessBuilder("wmctrl", "-m").redirectErrorStream(true).start().waitFor() == 0) {
            Logger.err("Environment error: another WM is running");
            return false;
        }

        return true;
    }
}
