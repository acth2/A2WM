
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
    private final X11WindowAttributes x11WindowAttributes;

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
        this.x11WindowAttributes = new X11WindowAttributes(this);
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

    public String getFocusedWindowName() {
        X11.Atom netActiveWindow = x11.XInternAtom(
                display, Flag.ACTIVE_WINDOW.getAtomName(), false
        );

        X11.AtomByReference actualType = new X11.AtomByReference();
        IntByReference actualFormat = new IntByReference();
        NativeLongByReference nItems = new NativeLongByReference();
        NativeLongByReference bytesAfter = new NativeLongByReference();
        PointerByReference property = new PointerByReference();

        int status = x11.XGetWindowProperty(
                display,
                root,
                netActiveWindow,
                new NativeLong(0),
                new NativeLong(1),
                false,
                X11.XA_WINDOW,
                actualType,
                actualFormat,
                nItems,
                bytesAfter,
                property
        );

        if (status != 0 || property.getValue() == null || nItems.getValue().longValue() == 0) {
            return "";
        }

        try {
            X11.Window focusedWindow = new X11.Window(property.getValue().getNativeLong(0).longValue());

            X11.Atom netWmName = x11.XInternAtom(display, Flag.WM_NAME.getAtomName(), false);
            X11.Atom utf8String = x11.XInternAtom(display, "UTF8_STRING", false);

            PointerByReference nameProperty = new PointerByReference();
            X11.AtomByReference nameType = new X11.AtomByReference();
            IntByReference nameFormat = new IntByReference();
            NativeLongByReference nameItems = new NativeLongByReference();
            NativeLongByReference nameBytesAfter = new NativeLongByReference();

            status = x11.XGetWindowProperty(
                    display,
                    focusedWindow,
                    netWmName,
                    new NativeLong(0),
                    new NativeLong(1024),
                    false,
                    utf8String,
                    nameType,
                    nameFormat,
                    nameItems,
                    nameBytesAfter,
                    nameProperty
            );

            if (status != 0 || nameProperty.getValue() == null) {
                return "";
            }

            try {
                return nameProperty.getValue().getString(
                        0,
                        "UTF-8"
                );
            } finally {
                x11.XFree(nameProperty.getValue());
            }

        } finally {
            x11.XFree(property.getValue());
        }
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
        return this.x11Utilities;
    }

    public X11WindowAttributes getX11WindowAttributes() {
        return this.x11WindowAttributes;
    }
}
