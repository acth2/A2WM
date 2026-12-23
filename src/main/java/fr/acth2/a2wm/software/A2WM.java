package fr.acth2.a2wm.software;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2wm.setup.Initializer;

public class A2WM {
    public A2WM(Initializer initializer) {
        if (A2Utils.getProgramArguments().hasArg("headless")) Logger.log("Detected argument headless");

        initializer.getScheduler().execute(new Runnable() {
            @Override
            public void run() {
                while (!initializer.getSyncManager().hasStopped()) {
                    System.out.println("test thread 2");
                }
            }
        });
    }
}
