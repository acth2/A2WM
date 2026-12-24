package fr.acth2.a2wm.setup;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.logger.Logger;
import fr.acth2.a2wm.software.A2WM;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

// orders of initializations count \/
public class Initializer {
    private A2WM a2wm;
    private ScheduledExecutorService scheduler;
    private SyncManager syncManager;
    private Environment environment;

    public Initializer() throws Exception {
        this.environment = new Environment();
        if (!environment.check()) A2Utils.stopProgram(1);
    }

    public void preInit() {
        this.scheduler  = Executors.newSingleThreadScheduledExecutor();
        this.syncManager = new SyncManager();
    }

    public void init() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            this.syncManager.setStopped(true);
        }));

        this.a2wm = new A2WM(this);
    }

    public void postInit() {
        Logger.log("everything is ready a2wm is launching");
    }

    public A2WM getA2wm() {
        return this.a2wm;
    }

    public ScheduledExecutorService getScheduler() {
        return this.scheduler;
    }

    public SyncManager getSyncManager() {
        return this.syncManager;
    }

    public Environment getEnvironment() {
        return environment;
    }
}
