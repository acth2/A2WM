package fr.acth2.a2wm.x11;

import java.awt.Component;

public class JAWTBridge {
    public native long getWindowId(Component component);
}