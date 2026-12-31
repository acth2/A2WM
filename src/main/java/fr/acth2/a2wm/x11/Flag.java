package fr.acth2.a2wm.x11;

public enum Flag {
    //A2WM
    TOPBAR("_A2WM_TOPBAR"),
    NOTIFICATION("_A2WM_NOTIFICATION"),

    //X11
    ACTIVE_WINDOW("_NET_ACTIVE_WINDOW"),
    FULLSCREEN("_NET_WM_STATE_FULLSCREEN"),
    STATE("_NET_WM_STATE"),
    WM_NAME("_NET_WM_NAME"),
    DESKTOP_NUMBERS("_NET_NUMBER_OF_DESKTOPS"),
    CURRENT_DESKTOP("_NET_CURRENT_DESKTOP");

    private final String atomName;

    Flag(String atomName) {
        this.atomName = atomName;
    }

    public String getAtomName() {
        return this.atomName;
    }
}
