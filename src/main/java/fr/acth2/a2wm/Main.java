package fr.acth2.a2wm;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2wm.setup.Initializer;
import fr.acth2.a2wm.x11.X11Connection;

public class Main {
    private static X11Connection x11Connection;

    public static void main(String[] args) throws Exception {
        try {
            x11Connection = new X11Connection();
        } catch (Exception e) {
            System.err.println("Environment error: cannot connect to X11");
            System.exit(1);
        }

        A2Utils.setup("a2wm", args, Theme.DARK);
        computeHelp();

        Logger.debugLog("loading a2wm_jawt lib");
        System.loadLibrary("a2wm_jawt");

        Initializer initializer = new Initializer(x11Connection);

        initializer.preInit();
        initializer.init();
        initializer.postInit();
    }

    private static void computeHelp() {
        if (A2Utils.getProgramArguments().hasArg("help")) {
            if (!A2Utils.getProgramArguments().hasArg("silent")) {
                System.out.println("a2wm help menu: ");
                System.out.println(" -silent: A2WM wont print any log.");
                System.out.println(" -debug: A2WM will launch in debug mode.");
                System.out.println(" -headless: A2WM will not launch any ui components.");
                System.out.println(" -skiprc: A2WM will not execute the commands in the rc file");
            } else {
                System.out.println("Why would you do that...");
            }

            A2Utils.stopProgram(0);
        }
    }
}
