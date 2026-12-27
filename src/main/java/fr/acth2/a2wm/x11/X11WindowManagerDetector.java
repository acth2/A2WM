package fr.acth2.a2wm.x11;

import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.platform.unix.X11;

public class X11WindowManagerDetector {

    private final X11 x11;
    private final X11.Display display;
    private final X11Selection selection;

    public X11WindowManagerDetector(X11Connection connection) {
        this.x11 = connection.getX11();
        this.display = connection.getDisplay();
        this.selection = X11Selection.INSTANCE;
    }

    public boolean isAnotherWindowManagerRunning() {
        int screen = x11.XDefaultScreen(display);

        X11.Atom wmSelection = x11.XInternAtom(
                display,
                "WM_S" + screen,
                false
        );
        X11.Window wmSelectionOwner = selection.XGetSelectionOwner(display, wmSelection);

        if (wmSelectionOwner != null && wmSelectionOwner.longValue() != 0) {
            return true;
        }

        X11.Window root = x11.XRootWindow(display, screen);
        X11.Atom wmSupporting = x11.XInternAtom(display, "_NET_SUPPORTING_WM_CHECK", false);

        X11.AtomByReference actualType = new X11.AtomByReference();
        IntByReference actualFormat = new IntByReference();
        NativeLongByReference nItems = new NativeLongByReference();
        NativeLongByReference bytesAfter = new NativeLongByReference();
        PointerByReference property = new PointerByReference();

        int status = x11.XGetWindowProperty(
                display,
                root,
                wmSupporting,
                new NativeLong(0),
                new NativeLong(1),
                false,
                new X11.Atom(0),
                actualType,
                actualFormat,
                nItems,
                bytesAfter,
                property);

        if (status != 0 || property.getValue() == null) {
            return false;
        }

        try {
            if (actualFormat.getValue() != 32 || nItems.getValue().longValue() != 1) {
                return false;
            }

            return property.getValue().getNativeLong(0).longValue() != 0;

        } finally {
            x11.XFree(property.getValue());
        }
    }
}