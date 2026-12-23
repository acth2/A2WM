package fr.acth2.a2wm.setup;

import fr.acth2.a2wm.software.A2WM;
import fr.acth2.a2wm.software.SyncManager;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

// orders of initializations count \/
public class Initializer {
    private A2WM a2wm;
    private ScheduledExecutorService scheduler;
    private SyncManager syncManager;

    public Initializer() {
        this.preInit();
        this.init();
        this.postInit();
    }

    // inits
    private void preInit() {
        this.scheduler  = Executors.newSingleThreadScheduledExecutor();
        this.syncManager = new SyncManager();
    }

    private void init() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            this.syncManager.setStopped(true);
        }));
    }

    private void postInit() {
        this.a2wm = new A2WM(this);
    }

    // getters
    public A2WM getA2wm() {
        return this.a2wm;
    }

    public ScheduledExecutorService getScheduler() {
        return this.scheduler;
    }

    public SyncManager getSyncManager() {
        return this.syncManager;
    }
}
