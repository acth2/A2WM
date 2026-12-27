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

    private final TopBar topBar;
    // ...

    public A2WM(Initializer initializer) {
        this.initializer = initializer;
        this.loadUi = !this.initializer.getEnvironment().isHeadless();

        this.topBar = new TopBar(initializer.getScheduler(), initializer.getTopBarSettings());
    }

    public void launch() {
        SmartLogger.log("Launching a2wm");

        if (loadUi) {
            this.topBar.setVisible(true);
            // ...

            this.populateIds();
            this.assignAttributes();
        }
    }

    public void populateIds() {
        this.initializer.getWindowIds().setTopbarId(this.initializer.getX11Connection().getWindowId(topBar));
    }

    public void assignAttributes() {
        this.initializer.getX11WindowAttributes().addFlag(this.initializer.getWindowIds().getTopbarId(), Flag.TOPBAR);
    }
}
