package fr.acth2.a2wm.software;

public class SyncManager {
    private volatile boolean hasStopped;

    public SyncManager() {
        this.hasStopped = false;
    }

    public boolean hasStopped() {
        return this.hasStopped;
    }

    public void setStopped(boolean hasStopped) {
        this.hasStopped = hasStopped;
    }
}
