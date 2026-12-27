package fr.acth2.a2wm.x11;

public enum Flag {
    TOPBAR("_A2WM_TOPBAR");

    private final String atomName;

    Flag(String atomName) {
        this.atomName = atomName;
    }

    public String getAtomName() {
        return this.atomName;
    }
}
