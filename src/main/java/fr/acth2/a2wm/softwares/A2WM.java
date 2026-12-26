package fr.acth2.a2wm.softwares;

import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.setup.Initializer;
import fr.acth2.a2wm.softwares.database.WindowIds;
import fr.acth2.a2wm.softwares.topbar.TopBar;
import fr.acth2.a2wm.x11.Flag;
import fr.acth2.a2wm.x11.X11Connection;

public class A2WM {
    private final boolean loadUi;
    private final Initializer initializer;
    private final WindowIds windowsIds;
    private final X11Connection x11Connection;

    private final TopBar topBar;
    // ...

    public A2WM(Initializer initializer) {
        this.initializer = initializer;
        this.loadUi = !initializer.getEnvironment().isHeadless();
        this.windowsIds = initializer.getWindowIds();
        this.x11Connection = initializer.getX11Connection();

        this.topBar = new TopBar();

        this.populateIds();
    }

    public void launch() {
        SmartLogger.log("Launching a2wm");

        if (loadUi) {
            this.topBar.setVisible(true);
            // ...

            this.assignAttributes();
        }
    }

    public void populateIds() {
        this.windowsIds.setTopbarId(this.x11Connection.getWindowId(topBar));
    }

    public void assignAttributes() {
        this.initializer.getX11WindowAttributes().addFlag(this.windowsIds.getTopbarId(), Flag.TOPBAR);
    }
}
