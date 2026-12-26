import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;

public class JsonTest {
    public static void main(String[] args) {
        A2Utils.setup("a2wm", args);
        A2Utils.getMemoryManager().setStr("topbar_content",
                "{"
                        + "\"background_color\":\"theme_based\","
                        + "\"outline_color\":\"theme_based\","
                        + "\"transparence\":\"25\","
                        + "\"left\":{\"0\":\"focused_window_title\"},"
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
        Logger.log(A2Utils.getMemoryManager().getStr("topbar_content"));
    }
}
