package fr.acth2.a2wm.x11;

import com.sun.jna.Pointer;
import com.sun.jna.Memory;
import com.sun.jna.NativeLong;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.platform.unix.X11;

public class X11WindowAttributes {

    private final X11 x11;
    private final X11.Display display;

    public X11WindowAttributes(X11Connection connection) {
        this.x11 = connection.getX11();
        this.display = connection.getDisplay();
    }

    public void addFlag(long windowId, Flag flag) {
        X11.Window window = new X11.Window(windowId);
        X11.Atom property = this.x11.XInternAtom(display, flag.getAtomName(), false);

        Memory data = new Memory(1);
        data.setByte(0, (byte) 0);

        this.x11.XChangeProperty(
                this.display,
                window,
                property,
                X11.XA_STRING,
                8,
                X11.PropModeReplace,
                data,
                0);

        this.x11.XFlush(display);
    }

    public boolean hasFlag(long windowId, Flag flag) {
        X11.Window window = new X11.Window(windowId);
        X11.Atom property = this.x11.XInternAtom(display, flag.getAtomName(), false);

        X11.AtomByReference actualType = new X11.AtomByReference();
        IntByReference actualFormat = new IntByReference();
        NativeLongByReference itemCount = new NativeLongByReference();
        NativeLongByReference bytesAfter = new NativeLongByReference();
        PointerByReference data = new PointerByReference();

        int status = this.x11.XGetWindowProperty(
                display,
                window,
                property,
                new NativeLong(0),
                new NativeLong(1),
                false,
                new X11.Atom(0),
                actualType,
                actualFormat,
                itemCount,
                bytesAfter,
                data
        );

        Pointer pointer = data.getValue();

        try {
            return status == 0 && actualType.getValue() != null && actualType.getValue().longValue() != 0;
        } finally {
            if (pointer != null) {
                this.x11.XFree(pointer);
            }
        }
    }

    public void removeFlag(long windowId, Flag flag) {
        this.x11.XDeleteProperty(
                this.display,
                new X11.Window(windowId),
                this.x11.XInternAtom(this.display, flag.getAtomName(), false)
        );

        this.x11.XFlush(this.display);
    }
}