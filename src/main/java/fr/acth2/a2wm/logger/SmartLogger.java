package fr.acth2.a2wm.logger;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;

// This logger just check if the silent argument was used before printing compared to the regular a2utils logger.
public class SmartLogger {
    public static void log(String log, boolean debug) {
        if (A2Utils.getProgramArguments().hasArg("silent")) {
            return;
        }

        if (debug) {
            Logger.debugLog("Log: " + log);
        } else {
            Logger.log("Log: " + log);
        }
    }

    public static void log(String log) {
        if (A2Utils.getProgramArguments().hasArg("silent")) {
            return;
        }

        Logger.log("Log: " + log);
    }

    public static void warn(String log, boolean debug) {
        if (A2Utils.getProgramArguments().hasArg("silent")) {
            return;
        }

        Logger.log("Warning: " + log);
    }

    public static void err(String log, boolean debug) {
        if (A2Utils.getProgramArguments().hasArg("silent")) {
            return;
        }

        Logger.err("Error" + log);
    }
}
