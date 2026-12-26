import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.softwares.topbar.TopBar;

public class TopbarTest {
    public static void main(String[] args) {
        A2Utils.setup("a2wm", args);
        TopBar topBar = new TopBar();

        topBar.setVisible(true);

    }
}
