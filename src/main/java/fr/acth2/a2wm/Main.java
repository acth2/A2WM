package fr.acth2.a2wm;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2wm.setup.Initializer;

public class Main {
    public static void main(String[] args) throws Exception {
        computeHelp();

        A2Utils.setup("a2wm", args, Theme.DARK);
        Initializer initializer = new Initializer();

        initializer.preInit();
        initializer.init();
        initializer.postInit();
    }

    private static void computeHelp() {
        if (A2Utils.getProgramArguments().hasArg("help")) {
            if (!A2Utils.getProgramArguments().hasArg("silent")) {
                System.out.println("a2wm help menu: ");
                System.out.println(" -silent: The program wont print any log");
                System.out.println(" -debug: The program will launch in debug mode");
            } else {
                System.out.println("Why would you do that...");
            }
            System.exit(0);
        }
    }
}
