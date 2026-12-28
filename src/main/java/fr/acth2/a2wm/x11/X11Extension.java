package fr.acth2.a2wm.x11;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.platform.unix.X11;

public interface X11Extension extends Library {

    X11Extension INSTANCE = Native.load(
            "X11",
            X11Extension.class);

    int XInitThreads();

    X11.Window XGetSelectionOwner(
            X11.Display display,
            X11.Atom selection);
}