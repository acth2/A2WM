package fr.acth2.a2wm.setup;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.memory.MemoryManager;
import fr.acth2.a2wm.Constants;
import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.softwares.A2DE;
import fr.acth2.a2wm.softwares.database.WindowIds;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;
import fr.acth2.a2wm.softwares.topbar.TopBarSettings;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11WindowAttributes;
import fr.acth2.a2wm.x11.wm.A2WM;

import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class Initializer {
    private A2DE a2de;
    private A2WM a2wm;

    private TaskScheduler scheduler;
    private SyncManager syncManager;
    private Environment environment;
    private MemoryManager memoryManager;
    private X11Connection x11Connection;
    private X11WindowAttributes x11WindowAttributes;
    private WindowIds windowIds;

    private TopBarSettings topBarSettings;

    public Initializer(X11Connection x11Connection) throws Exception {
        this.x11Connection = x11Connection;
        this.environment = new Environment(x11Connection);
        if (!environment.setup()) A2Utils.stopProgram(1);

        if (A2Utils.getProgramArguments().hasArg("debug")) environment.setDebug();
        if (A2Utils.getProgramArguments().hasArg("silent")) environment.setSilent();
        if (A2Utils.getProgramArguments().hasArg("headless")) environment.setHeadless();
        if (A2Utils.getProgramArguments().hasArg("skiprc")) environment.setSkiprc();
    }

    private void wmInit() {
        this.a2wm = new A2WM(this.x11Connection, this.scheduler);

        this.a2wm.populateRoot();
        this.a2wm.run();
    }

    public void preInit() throws Exception {
        this.memoryManager = A2Utils.getMemoryManager();
        this.x11WindowAttributes = new X11WindowAttributes(x11Connection);
        this.windowIds = new WindowIds();
        this.syncManager = new SyncManager();
        this.scheduler  = new TaskScheduler(this.memoryManager.getInt("scheduler_threads", 2), this.getSyncManager());

        if (!this.memoryManager.getBool("ran_once")) {
            SmartLogger.log("running the first boot procedure");

            this.memoryManager.setBool("topbar_enabled", true);
            this.memoryManager.setInt("topbar_padding", 4);
            this.memoryManager.setInt("topbar_height", 24);
            this.memoryManager.setInt("topbar_outline", 2);
            this.memoryManager.setStr("topbar_content",
                    "{"
                            + "\"background_color\":\"# # #\","
                            + "\"outline_color\":\"# # #\","
                            + "\"transparence\":\"25\","
                            + "\"left\":{\"0\":\"focused_window_title\"},"
                            + "\"center\": {},"
                            + "\"right\":{"
                            + "\"0\":\"date\","
                            + "\"1\":\"time\","
                            + "\"2\":\"-\","
                            + "\"3\":\"tray\","
                            + "\"4\":\"-\","
                            + "\"5\":\"cpu%max\","
                            + "\"6\":\"-\","
                            + "\"7\":\"ram%max\","
                            + "\"8\":\"-\","
                            + "\"9\":\"volume\""
                            + "}"
                            + "}"
            );

            this.memoryManager.setBool("a2wm_animation", true);

            this.memoryManager.setInt("a2wmborder_width", 2);
            this.memoryManager.setStr("a2wmborder_focused_color", this.x11Connection.getX11Utilities().x11color(Color.GRAY).toString());
            this.memoryManager.setStr("a2wmborder_unfocused_color", this.x11Connection.getX11Utilities().x11color(Color.BLACK).toString());
            this.memoryManager.setInt("a2wmborder_padding", 8);

            this.memoryManager.setStr("theme", "preset_dark"); // manage themes
            this.memoryManager.setInt("scheduler_threads", 2);
            this.memoryManager.setBool("ran_once", true);
        }

        this.wmInit();

        SmartLogger.log("checking the rc directory and file");
        File configDirectory = new File(System.getProperty("user.home") + "/.config/a2wm");
        configDirectory.mkdirs();

        File a2wmrc = new File(configDirectory.getAbsolutePath() + "a2wmrc");
        a2wmrc.createNewFile();
    }

    public void init() throws Exception {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            this.syncManager.setStopped(true);
        }));

        this.topBarSettings = new TopBarSettings(this);

        this.a2de = new A2DE(this);
    }

    public void postInit() throws Exception {
        this.a2de.launch();
        SmartLogger.log("everything is ready, running commands in a2wmrc file");

        if (!this.environment.isSkiprc()) {
            List<Process> processes = new ArrayList<>();

            for (String line : Files.readAllLines(Constants.CONFIG_DIR.resolve("a2wmrc"))) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                Process process = new ProcessBuilder("sh", "-c", line).inheritIO().start();
                processes.add(process);
            }

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                processes.forEach(Process::destroy);
            }));
        } else SmartLogger.log("skiprc argument is used so a2wmrc's commands are not going to be called");
    }

    public A2DE getA2de() {
        return this.a2de;
    }

    public A2WM getA2wm() {
        return this.a2wm;
    }

    public TaskScheduler getScheduler() {
        return this.scheduler;
    }

    public SyncManager getSyncManager() {
        return this.syncManager;
    }

    public Environment getEnvironment() {
        return this.environment;
    }

    public X11Connection getX11Connection() {
        return this.x11Connection;
    }

    public X11WindowAttributes getX11WindowAttributes() {
        return this.x11WindowAttributes;
    }

    public WindowIds getWindowIds() {
        return this.windowIds;
    }

    public TopBarSettings getTopBarSettings() {
        return topBarSettings;
    }
}