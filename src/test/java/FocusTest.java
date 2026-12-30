import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.NativeLongByReference;
import com.sun.jna.ptr.PointerByReference;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

public class FocusTest {

    @Deprecated
    public static void main(String[] args) throws Exception {
        A2Utils.setup("a2wm", args);
        X11Connection x11Connection = new X11Connection();

        NativeLongByReference focusedWindowId = new NativeLongByReference();
        IntByReference revertToReturn = new IntByReference();

        X11Extension.INSTANCE.XGetInputFocus(x11Connection.getDisplay(), focusedWindowId, revertToReturn);
        X11.Window focusedWindow = new X11.Window(focusedWindowId.getValue().longValue());
        PointerByReference focusedWindowName = new PointerByReference();

        x11Connection.getX11().XFetchName(x11Connection.getDisplay(), focusedWindow, focusedWindowName);

        X11.AtomByReference actual_type_return = new X11.AtomByReference();
        IntByReference actual_format_return = new IntByReference();
        NativeLongByReference nitems_return = new NativeLongByReference();
        NativeLongByReference bytes_after_return = new NativeLongByReference();
        PointerByReference prop_return = new PointerByReference();

        x11Connection.getX11().XGetWindowProperty(
                 x11Connection.getDisplay(),
                 focusedWindow,
                 x11Connection.getX11().XInternAtom(x11Connection.getDisplay(), Flag.WM_NAME.getAtomName(), false),
                 new NativeLong(0),
                 new NativeLong(1024),
                 false,
                 x11Connection.getX11().XInternAtom(x11Connection.getDisplay(), "UTF8_STRING", false),
                 actual_type_return,
                 actual_format_return,
                 nitems_return,
                 bytes_after_return,
                 prop_return
        );

        Logger.log("_net_wm_name: " + prop_return.getValue().getString(0, "UTF-8"));
        Logger.log("wm_name: " + focusedWindowName.getValue().getString(0, "UTF-8"));

        // when intellij is focused it says the name is FocusProxy.. but for other applications it works
        // that code is going straight into X11Connection for now even tho its not perfect i'll change it later...
        // todo: fix the weird FocusProxy fuck
    }
}
