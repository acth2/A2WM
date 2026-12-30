package fr.acth2.a2wm.x11.wm;

import com.sun.jna.Memory;
import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class X11Utilities {
    private X11Connection x11Connection;

    public X11Utilities(X11Connection x11Connection) {
        this.x11Connection = x11Connection;
    }

    public void setLongProperty(X11.Window window, X11.Atom property, X11.Atom type, long... values) {
        Memory data = new Memory((long) NativeLong.SIZE * values.length);
        for (int i = 0; i < values.length; i++) {
            data.setNativeLong((long) NativeLong.SIZE * i, new NativeLong(values[i]));
        }
        this.x11Connection.getX11().XChangeProperty(this.x11Connection.getDisplay(), window, property, type, 32, X11.PropModeReplace, data, values.length);
    }

    public void setUtf8Property(X11.Window window, X11.Atom property, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        Memory data = new Memory(Math.max(1, bytes.length));
        data.write(0, bytes, 0, bytes.length);

        this.x11Connection.getX11().XChangeProperty(
                this.x11Connection.getDisplay(),
                window,
                property,
                this.atom("UTF8_STRING"),
                8,
                X11.PropModeReplace,
                data,
                bytes.length);
    }

    public void setRootCardinal(String property, long value) {
        this.x11Connection.getX11Utilities().setLongProperty(this.x11Connection.getRootWindow(), this.x11Connection.getX11Utilities().atom(property), X11.XA_CARDINAL, value);
    }

    public X11.Atom atom(String name) {
        return this.x11Connection.getX11().XInternAtom(this.x11Connection.getDisplay(), name, false);
    }

    public void setActiveWindow(X11.Window window) {
        X11.Atom activeWindow = atom(Flag.ACTIVE_WINDOW.getAtomName());

        if (window == null) {
            this.x11Connection.getX11().XDeleteProperty(
                    this.x11Connection.getDisplay(),
                    this.x11Connection.getRootWindow(),
                    activeWindow
            );
        } else {
            this.setLongProperty(
                    this.x11Connection.getRootWindow(),
                    activeWindow,
                    X11.XA_WINDOW,
                    window.longValue()
            );
        }

        this.x11Connection.getX11().XFlush(this.x11Connection.getDisplay());
    }

    public X11.XWindowAttributes getGeometry(X11.Window window) {
        X11.XWindowAttributes geometry = new X11.XWindowAttributes();
        this.x11Connection.getX11().XGetWindowAttributes(this.x11Connection.getDisplay(), window, geometry);
        return geometry;
    }

    public long getPid(X11.Window window) {
        PointerByReference prop = new PointerByReference();
        NativeLongByReference items = new NativeLongByReference();
        int status = this.x11Connection.getX11().XGetWindowProperty(this.x11Connection.getDisplay(), window, atom("_NET_WM_PID"), new NativeLong(0), new NativeLong(1), false, X11.XA_CARDINAL, new X11.AtomByReference(), new IntByReference(), items, new NativeLongByReference(), prop);
        if (status != X11.Success || prop.getValue() == null) return 0;
        long pid = items.getValue().longValue() > 0 ? prop.getValue().getNativeLong(0).longValue() : 0;
        this.x11Connection.getX11().XFree(prop.getValue());
        return pid;
    }

    public List<X11.Window> getChildren(X11.Window window) {
        PointerByReference children = new PointerByReference();
        IntByReference count = new IntByReference();
        List<X11.Window> result = new ArrayList<>();
        this.x11Connection.getX11().XQueryTree(this.x11Connection.getDisplay(), window, new X11.WindowByReference(), new X11.WindowByReference(), children, count);
        if (children.getValue() == null) return result;
        for (int i = 0; i < count.getValue(); i++) result.add(new X11.Window(children.getValue().getNativeLong((long) i * NativeLong.SIZE).longValue()));
        this.x11Connection.getX11().XFree(children.getValue());
        return result;
    }

    public Point getPointer() {
        IntByReference x = new IntByReference();
        IntByReference y = new IntByReference();
        this.x11Connection.getX11().XQueryPointer(this.x11Connection.getDisplay(), this.x11Connection.getRootWindow(), new X11.WindowByReference(), new X11.WindowByReference(), x, y, new IntByReference(), new IntByReference(), new IntByReference());
        return new Point(x.getValue(), y.getValue());
    }

    public NativeLong x11color(Color color) {
        return new NativeLong(color.getRGB() & 0xFFFFFFFFL);
    }

    public void close(X11.Window window) {
        if (!this.supports(window, atom("WM_DELETE_WINDOW"))) {
            X11Extension.INSTANCE.XKillClient(this.x11Connection.getDisplay(), window);
            return;
        }
        X11.XEvent event = new X11.XEvent();
        event.setType(X11.XClientMessageEvent.class);
        event.type = X11.ClientMessage;
        event.xclient.type = X11.ClientMessage;
        event.xclient.display = this.x11Connection.getDisplay();
        event.xclient.window = window;
        event.xclient.message_type = atom("WM_PROTOCOLS");
        event.xclient.format = 32;
        event.xclient.data.setType(NativeLong[].class);
        event.xclient.data.l[0] = new NativeLong(atom("WM_DELETE_WINDOW").longValue());
        event.xclient.data.l[1] = new NativeLong(0);
        this.x11Connection.getX11().XSendEvent(this.x11Connection.getDisplay(), window, 0, new NativeLong(0), event);
    }

    private boolean supports(X11.Window window, X11.Atom protocol) {
        PointerByReference prop = new PointerByReference();
        NativeLongByReference items = new NativeLongByReference();
        int status = this.x11Connection.getX11().XGetWindowProperty(this.x11Connection.getDisplay(), window, atom("WM_PROTOCOLS"), new NativeLong(0), new NativeLong(32), false, X11.XA_ATOM, new X11.AtomByReference(), new IntByReference(), items, new NativeLongByReference(), prop);
        if (status != X11.Success || prop.getValue() == null) return false;
        boolean found = false;
        for (int i = 0; i < items.getValue().intValue(); i++) found |= prop.getValue().getNativeLong((long) i * NativeLong.SIZE).longValue() == protocol.longValue();
        this.x11Connection.getX11().XFree(prop.getValue());
        return found;
    }
}
