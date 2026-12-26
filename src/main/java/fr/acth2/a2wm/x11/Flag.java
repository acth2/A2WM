package fr.acth2.a2wm.x11;

public enum Flag {
    TEST("_A2WM_TEST_FLAG");

    private final String atomName;

    Flag(String atomName) {
        this.atomName = atomName;
    }

    public String getAtomName() {
        return atomName;
    }
}
