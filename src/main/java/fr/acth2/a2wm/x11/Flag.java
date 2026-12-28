package fr.acth2.a2wm.x11;

public enum Flag {
    TOPBAR("_A2WM_TOPBAR"),
    NOTIFICATION("_A2WM_NOTIFICATION"),

    ACTIVE_WINDOW("_NET_ACTIVE_WINDOW"),
    WM_NAME("_NET_WM_NAME"),

    UTF8("UTF8");


    private final String atomName;

    Flag(String atomName) {
        this.atomName = atomName;
    }

    public String getAtomName() {
        return this.atomName;
    }
}
