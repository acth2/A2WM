package fr.acth2.a2wm.softwares;

import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.setup.Initializer;
import fr.acth2.a2wm.softwares.topbar.TopBar;
import fr.acth2.a2wm.x11.Flag;

import javax.swing.*;
import java.awt.*;

public class A2DE {
    private final boolean loadUi;
    private final Initializer initializer;

    private TopBar topBar;

    public A2DE(Initializer initializer) {
        this.initializer = initializer;
        this.loadUi = !this.initializer.getEnvironment().isHeadless();
    }

    public void launch() {
        SmartLogger.log("launching ui components");

        if (loadUi) {
            SwingUtilities.invokeLater(() -> {
                this.topBar = new TopBar(initializer.getScheduler(), initializer.getTopBarSettings());

                this.topBar.addNotify();
                Toolkit.getDefaultToolkit().sync();

                this.populateIds();
                this.assignAttributes();

                this.topBar.setVisible(true);
            });
        }
    }

    public void populateIds() {
        this.initializer.getWindowIds().setTopbarId(this.initializer.getX11Connection().getWindowId(topBar));
    }

    public void assignAttributes() {
        this.initializer.getX11Connection().getX11WindowAttributes().addFlag(this.initializer.getWindowIds().getTopbarId(), Flag.TOPBAR);
    }
}
