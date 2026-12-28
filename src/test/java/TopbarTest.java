import com.sun.jna.platform.unix.X11;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2wm.setup.Initializer;
import fr.acth2.a2wm.softwares.topbar.TopBar;
import fr.acth2.a2wm.x11.X11Connection;
import fr.acth2.a2wm.x11.X11Extension;

import javax.swing.*;
import java.awt.*;

public class TopbarTest {
    private static X11Connection x11Connection;

    public static void main(String[] args) throws Exception {
        try {
            x11Connection = new X11Connection();
        } catch (Exception e) {
            Logger.err("Environment error: cannot connect to X11");
            System.exit(1);
        }

        A2Utils.setup("a2wm", args, Theme.DARK);

        A2Utils.getMemoryManager().setInt("topbar_outline", 2);
        A2Utils.getMemoryManager().setStr("topbar_content",
                "{"
                        + "\"background_color\":\"# # #\","
                        + "\"outline_color\":\"0 0 0\","
                        + "\"transparence\":\"85\","
                        + "\"left\":{\"0\":\"focused_window_title\"},"
                        + "\"center\": {},"
                        + "\"right\":{"
                        + "\"0\":\"date\","
                        + "\"1\":\"time\","
                        + "\"2\":\"-\","
                        + "\"3\":\"tray\","
                        + "\"4\":\"-\","
                        + "\"5\":\"cpu%max\","
                        + "\"6\":\"ram%max\","
                        + "\"7\":\"volume\","
                        + "\"8\": \"-\""
                        + "}"
                        + "}"
        );

        Initializer initializer = new Initializer(x11Connection);
        initializer.preInit();
        initializer.init();

        TopBar topBar = new TopBar(initializer.getScheduler(), initializer.getTopBarSettings());
        topBar.setVisible(true);
    }
}
