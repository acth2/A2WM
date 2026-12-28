
package fr.acth2.a2wm.x11;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;
import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.x11.wm.X11Utilities;

import java.awt.Component;

public class X11Connection implements AutoCloseable {

    private final X11 x11;
    private final X11.Display display;
    private final JAWTBridge jawtBridge;
    private final X11.Window root;
    private final X11.XErrorHandler errorHandler;
    private final X11Utilities x11Utilities;

    public X11Connection() {
        this.x11 = X11.INSTANCE;

        if (X11Extension.INSTANCE.XInitThreads() == 0) {
            System.out.println("Warning: XInitThreads() failed");
        }

        this.display = this.x11.XOpenDisplay(null);
        if (display == null) {
            throw new IllegalStateException("Unable to connect to X11. Check DISPLAY.");
        }

        this.root = this.x11.XDefaultRootWindow(display);

        this.jawtBridge = new JAWTBridge();

        this.errorHandler = (d, e) -> {
            System.out.println("Error: X error: " + e.error_code);
            return 0;
        };

        this.x11Utilities = new X11Utilities(this);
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

    // todo: replace it with a new system that get _net_active_window. need to make the wm logic first...
    public String getFocusedWindowName() {
        NativeLongByReference focusedWindowId = new NativeLongByReference();
        IntByReference revertToReturn = new IntByReference();

        X11Extension.INSTANCE.XGetInputFocus(this.getDisplay(), focusedWindowId, revertToReturn);
        X11.Window focusedWindow = new X11.Window(focusedWindowId.getValue().longValue());

        PointerByReference prop_return = new PointerByReference();
        this.getX11().XGetWindowProperty(
                this.getDisplay(),
                focusedWindow,
                this.getX11Utilities().atom(Flag.WM_NAME.getAtomName()),
                new NativeLong(0),
                new NativeLong(1024),
                false,
                this.getX11Utilities().atom(Flag.UTF8.getAtomName()),
                new X11.AtomByReference(),
                new IntByReference(),
                new NativeLongByReference(),
                new NativeLongByReference(),
                prop_return
        );

        return prop_return.getValue().getString(0, "UTF-8");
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

    public X11.Window getRootWindow() {
        return root;
    }

    public void setErrorHandler() {
        this.x11.XSetErrorHandler(errorHandler);
    }

    public X11Utilities getX11Utilities() {
        return x11Utilities;
    }
}
