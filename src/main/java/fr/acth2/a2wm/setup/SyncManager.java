package fr.acth2.a2wm.setup;

public class SyncManager {

    private volatile boolean hasStopped;

    public synchronized boolean hasStopped() {
        return hasStopped;
    }

    public synchronized void setStopped(boolean hasStopped) {
        this.hasStopped = hasStopped;

        if (hasStopped) {
            notifyAll();
        }
    }

    public synchronized void awaitShutdown() throws InterruptedException {
        while (!hasStopped) {
            wait();
        }
    }
}