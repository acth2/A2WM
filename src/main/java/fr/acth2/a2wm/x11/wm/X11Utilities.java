package fr.acth2.a2wm.x11.wm;

import com.sun.jna.Memory;
import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;

import java.awt.Color;
import java.nio.charset.StandardCharsets;

public class X11Utilities {
    private final X11Connection x11Connection;

    public X11Utilities(X11Connection x11Connection) {
        this.x11Connection = x11Connection;
    }

    public void setLongProperty(X11.Window window, X11.Atom property, X11.Atom type, long... values) {
        Memory data = new Memory((long) NativeLong.SIZE * values.length);
        for (int i = 0; i < values.length; i++) data.setNativeLong((long) NativeLong.SIZE * i, new NativeLong(values[i]));
        this.x11Connection.getX11().XChangeProperty(this.x11Connection.getDisplay(), window, property, type, 32, X11.PropModeReplace, data, values.length);
    }

    public void setUtf8Property(X11.Window window, X11.Atom property, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        Memory data = new Memory(Math.max(1, bytes.length));
        data.write(0, bytes, 0, bytes.length);
        this.x11Connection.getX11().XChangeProperty(this.x11Connection.getDisplay(), window, property, this.atom("UTF8_STRING"), 8, X11.PropModeReplace, data, bytes.length);
    }

    public X11.Atom atom(String name) {
        return this.x11Connection.getX11().XInternAtom(this.x11Connection.getDisplay(), name, false);
    }

    public void setActiveWindow(X11.Window window) {
        if (window == null) this.x11Connection.getX11().XDeleteProperty(this.x11Connection.getDisplay(), this.x11Connection.getRootWindow(), this.atom(Flag.ACTIVE_WINDOW.getAtomName()));
        else this.setLongProperty(this.x11Connection.getRootWindow(), this.atom(Flag.ACTIVE_WINDOW.getAtomName()), X11.XA_WINDOW, window.longValue());
        this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
    }

    public NativeLong x11color(Color color) {
        return new NativeLong(color.getRGB() & 0xFFFFFFFFL);
    }
}