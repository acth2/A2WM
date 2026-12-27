
package fr.acth2.a2wm.x11;

import com.sun.jna.platform.unix.X11;
import fr.acth2.a2wm.logger.SmartLogger;

import java.awt.Component;

public class X11Connection implements AutoCloseable {

    private final X11 x11;
    private final X11.Display display;
    private final JAWTBridge jawtBridge;

    public X11Connection() {
        this.x11 = X11.INSTANCE;

        display = this.x11.XOpenDisplay(null);

        if (display == null) {
            throw new IllegalStateException("Unable to connect to X11. Check DISPLAY.");
        }

        this.jawtBridge = new JAWTBridge();
        SmartLogger.log("connected to x11", true);
    }
    public long getWindowId(Component component) {
        if (component == null) {
            throw new IllegalArgumentException("Component cannot be null.");
        }

        if (!component.isDisplayable()) {
            throw new IllegalStateException("Component has no native peer. Make it displayable first.");
        }

        long windowId = this.jawtBridge.getWindowId(component);
        if (windowId == 0) {
            throw new IllegalStateException("Unable to retrieve the X11 window ID.");
        }

        return windowId;
    }

    @Override
    public void close() {
        if (this.display != null) {
            this.x11.XCloseDisplay(this.display);
            SmartLogger.log("disconnected from x11", true);
        }
    }

    public X11 getX11() {
        return this.x11;
    }

    public X11.Display getDisplay() {
        return this.display;
    }

    public boolean isConnected() {
        return this.display != null;
    }

    public JAWTBridge getJawtBridge() {
        return this.jawtBridge;
    }
}
