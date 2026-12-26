package fr.acth2.a2wm.x11;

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
        X11.Atom wmSelection = x11.XInternAtom(display, "WM_S" + screen, false);
        X11.Window owner = selection.XGetSelectionOwner(display, wmSelection);
        return owner != null && owner.longValue() != 0;
    }
}