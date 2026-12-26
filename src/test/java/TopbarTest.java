import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.softwares.topbar.TopbarComponent;

public class TopbarTest {
    public static void main(String[] args) {
        A2Utils.setup("a2wm", args);
        TopbarComponent topBar = new TopbarComponent();

        topBar.setVisible(true);

    }
}
