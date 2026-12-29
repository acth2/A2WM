package fr.acth2.a2wm.x11.wm;

import com.sun.jna.platform.unix.X11;
import fr.acth2.a2wm.x11.X11Connection;

import java.util.HashMap;
import java.util.Map;

public class Keybinds {
    private static final int[] LOCKS = {0, X11.LockMask, X11.Mod2Mask, X11.LockMask | X11.Mod2Mask};
    private static final int MODIFIERS = X11.ShiftMask | X11.ControlMask | X11.Mod1Mask | X11.Mod4Mask;

    private final X11Connection connection;
    private final Map<Bind, Runnable> binds = new HashMap<>();

    private record Bind(int keycode, int modifiers) {}

    public Keybinds(X11Connection connection) {
        this.connection = connection;
    }

    public void bind(String key, int modifiers, Runnable action) {
        X11 x11 = connection.getX11();
        int keycode = x11.XKeysymToKeycode(connection.getDisplay(), x11.XStringToKeysym(key)) & 0xFF;
        binds.put(new Bind(keycode, modifiers), action);

        for (int lock : LOCKS) {
            x11.XGrabKey(connection.getDisplay(), keycode, modifiers | lock, connection.getRootWindow(), 0, X11.GrabModeAsync, X11.GrabModeAsync);
        }
    }

    public boolean handle(X11.XKeyEvent event) {
        Runnable action = binds.get(new Bind(event.keycode, event.state & MODIFIERS));
        if (action == null) return false;

        action.run();
        return true;
    }
}