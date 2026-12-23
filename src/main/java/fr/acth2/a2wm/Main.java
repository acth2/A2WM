package fr.acth2.a2wm;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2wm.setup.Initializer;

public class Main {
    public static void main(String[] args) {
        A2Utils.setup("a2wm", args, Theme.DARK);
        Initializer initializer = new Initializer();

        while (true) {
            System.out.println("test thread 1");
        }
    }
}
