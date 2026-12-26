import javax.swing.*;

public class NativeTest {

    static {
        System.loadLibrary("a2wm_jawt");
    }

    public native long getWindowId(java.awt.Component component);

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            NativeTest test = new NativeTest();

            JFrame frame = new JFrame("A2WM JAWT Test");

            frame.setSize(500, 300);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);

            long id = test.getWindowId(frame);

            System.out.println("Window ID: 0x" + Long.toHexString(id));
        });
    }
}