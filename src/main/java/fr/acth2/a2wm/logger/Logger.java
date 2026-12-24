package fr.acth2.a2wm.logger;

import fr.acth2.a2util.A2Utils;

public class Logger {
    public static void log(String log) {
        if (!A2Utils.getProgramArguments().hasArg("silent")) fr.acth2.a2util.logging.Logger.log("Log: " + log);
    }

    public static void warn(String log) {
        if (!A2Utils.getProgramArguments().hasArg("silent")) fr.acth2.a2util.logging.Logger.log("Warning: " + log);
    }

    public static void err(String log) {
        if (!A2Utils.getProgramArguments().hasArg("silent")) fr.acth2.a2util.logging.Logger.err("Error" + log);
    }
}
