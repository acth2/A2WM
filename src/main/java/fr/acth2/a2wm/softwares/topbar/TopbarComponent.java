package fr.acth2.a2wm.softwares.topbar;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.window.A2Window;
import fr.acth2.a2util.window.Window;
import fr.acth2.a2util.window.WindowType;
import fr.acth2.a2wm.Constants;

import javax.swing.*;
import java.awt.*;

@Window(name = "topbar", width = 0, height = 0, type = WindowType.SUB)
public class TopbarComponent extends A2Window {

    public TopbarComponent() {
        this.setUndecorated(true);
        this.setResizable(false);

        int padding = A2Utils.getMemoryManager().getInt("topbar_padding", 10);
        int barHeight = A2Utils.getMemoryManager().getInt("topbar_height", 35);

        this.setBounds(padding, padding, Constants.SCREEN.width - (padding * 2), barHeight);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(255, 0, 0));
        this.setContentPane(panel);

        this.setVisible(true);
    }
}
