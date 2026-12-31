package fr.acth2.a2wm.x11;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;

public interface X11Extension extends Library {

    X11Extension INSTANCE = Native.load(
            "X11",
            X11Extension.class);

    int XInitThreads();

    X11.Window XGetSelectionOwner(
            X11.Display display,
            X11.Atom selection);

    int XSetInputFocus(X11.Display display, NativeLong focus, int revert_to, NativeLong time);
    int XGetInputFocus(X11.Display display, NativeLongByReference focus_return, IntByReference revert_to_return);
    int XSetWindowBorderWidth(X11.Display display, X11.Window window, int width);
    int XSetWindowBorder(X11.Display display, X11.Window window, NativeLong pixel);
    int XGrabButton(X11.Display display, int button, int modifiers, X11.Window grabWindow, int ownerEvents, int eventMask, int pointerMode, int keyboardMode, X11.Window confineTo, NativeLong cursor);
    int XAllowEvents(X11.Display display, int eventMode, NativeLong time);
    int XRaiseWindow(X11.Display display, X11.Window window);
    int XKillClient(X11.Display display, X11.Window window);
}