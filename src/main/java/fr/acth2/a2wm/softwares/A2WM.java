package fr.acth2.a2wm.softwares;

import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.setup.Initializer;

public class A2WM {
    private final boolean loadUi;

    public A2WM(Initializer initializer) {
        this.loadUi = !initializer.getEnvironment().isHeadless();
    }

    public void launch() {
        SmartLogger.log("Launching a2wm");
    }
}
