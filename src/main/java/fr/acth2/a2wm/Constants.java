package fr.acth2.a2wm;

import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class Constants {
    private Constants() {}

    public static final Path CONFIG_DIR = Paths.get(System.getProperty("user.home") + "/.config/a2wm");
    public static final Dimension SCREEN = Toolkit.getDefaultToolkit().getScreenSize();
}
