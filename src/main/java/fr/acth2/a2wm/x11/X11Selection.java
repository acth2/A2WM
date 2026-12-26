package fr.acth2.a2wm.x11;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.platform.unix.X11;

public interface X11Selection extends Library {

    X11Selection INSTANCE = Native.load(
            "X11",
            X11Selection.class
    );

    X11.Window XGetSelectionOwner(
            X11.Display display,
            X11.Atom selection
    );
}