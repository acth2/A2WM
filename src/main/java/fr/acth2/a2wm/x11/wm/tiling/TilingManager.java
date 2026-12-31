package fr.acth2.a2wm.x11.wm.tiling;

import com.sun.jna.NativeLong;
import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.Constants;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

public class TilingManager {
    private final int padding;
    private final int topbar_padding;
    private X11Connection x11Connection;

    private boolean topBarDetected = false;

    public TilingManager(X11Connection x11Connection, TaskScheduler taskScheduler) {
        this.padding = A2Utils.getMemoryManager().getInt("a2wm_padding", 8);
        this.topbar_padding = A2Utils.getMemoryManager().getInt("topbar_height") +
                              (A2Utils.getMemoryManager().getInt("topbar_padding") * 2) +
                              this.padding;

        this.x11Connection = x11Connection;

    }

    public void addWindow(X11.Window window, boolean isResizable){
        if (!topBarDetected) {
            if (this.x11Connection.getX11WindowAttributes().hasFlag(window, Flag.TOPBAR)) {
                this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);

                this.topBarDetected = true;
                return;
            }
        }

        if (!isResizable) {
            // todo: make centered
        }

        int x = this.padding;
        int y = this.topbar_padding;
        int width = Constants.SCREEN.width - (this.padding * 2);
        int height = Constants.SCREEN.height - (this.topbar_padding * 2); // todo: fix height cutting the window short before hitting (screen border - padding)

        this.x11Connection.getX11().XMapWindow(this.x11Connection.getDisplay(), window);
        X11Extension.INSTANCE.XSetInputFocus(this.x11Connection.getDisplay(), window, 1, new NativeLong(0));

        this.x11Connection.getX11().XMoveResizeWindow(this.x11Connection.getDisplay(), window, x, y, width, height);
        this.x11Connection.getX11Utilities().setActiveWindow(window);
    }
}
