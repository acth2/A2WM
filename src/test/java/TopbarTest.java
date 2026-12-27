import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2wm.setup.Initializer;
import fr.acth2.a2wm.softwares.topbar.TopBar;

import javax.swing.*;
import java.awt.*;

public class TopbarTest {
    public static void main(String[] args) throws Exception {
        A2Utils.setup("a2wm", args, Theme.DARK);

        A2Utils.getMemoryManager().setStr("topbar_content",
                "{"
                        + "\"background_color\":\"# # #\","
                        + "\"outline_color\":\"# # #\","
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
                        + "\"6\":\"-\","
                        + "\"7\":\"ram%max\","
                        + "\"8\":\"-\","
                        + "\"9\":\"volume\""
                        + "}"
                        + "}"
        );

        Initializer initializer = new Initializer();
        initializer.preInit();

        TopBar topBar = new TopBar(initializer.getScheduler(), initializer.getTopBarSettings());

        topBar.setVisible(true);
    }
}
