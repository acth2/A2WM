package fr.acth2.a2wm.softwares.topbar;

import com.sun.management.OperatingSystemMXBean;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.elements.A2Label;
import fr.acth2.a2util.window.A2Window;
import fr.acth2.a2util.window.Window;
import fr.acth2.a2util.window.WindowType;
import fr.acth2.a2wm.Constants;
import fr.acth2.a2wm.logger.SmartLogger;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Window(name = "topbar", width = 0, height = 0, type = WindowType.SUB)
public class TopBar extends A2Window {
    private TaskScheduler taskScheduler;
    //private Color foreground;

    private Thread volumeTask;
    private A2Label volumeLabel;

    private JPanel target;
    private TopBarSettings topBarSettings;

    private final List<A2Label> separators = new ArrayList<>();

    public TopBar(TaskScheduler taskScheduler, TopBarSettings topBarSettings) {
        this.taskScheduler = taskScheduler;
        this.topBarSettings = topBarSettings;

        this.setUndecorated(true);
        this.setResizable(false);

        int thickness = topBarSettings.getOutline_color() == null ? 0 : A2Utils.getMemoryManager().getInt("topbar_outline", 3);
        this.setBounds(topBarSettings.getPadding() * 2 - thickness, topBarSettings.getPadding() - thickness, Constants.SCREEN.width - topBarSettings.getPadding() * 4 + thickness * 2, topBarSettings.getBarHeight() + thickness * 2);

        JPanel leftPanel = section();
        JPanel centerPanel = section();
        JPanel rightPanel = section();

        rightPanel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel panel = new JPanel(null) {
            @Override
            public void doLayout() {
                Insets insets = getInsets();
                int height = getHeight() - insets.top - insets.bottom;

                leftPanel.setBounds(insets.left, insets.top, leftPanel.getPreferredSize().width, height);
                centerPanel.setBounds((getWidth() - centerPanel.getPreferredSize().width) / 2, insets.top, centerPanel.getPreferredSize().width, height);
                rightPanel.setBounds(getWidth() - insets.right - rightPanel.getPreferredSize().width, insets.top, rightPanel.getPreferredSize().width, height);

                leftPanel.doLayout();
                centerPanel.doLayout();
                rightPanel.doLayout();

                Area shape = new Area(new Rectangle(getWidth(), getHeight()));
                JPanel[] sections = {leftPanel, centerPanel, rightPanel};
                List<List<String>> entries = List.of(topBarSettings.getLeft(), topBarSettings.getCenter(), topBarSettings.getRight());

                for (int i = 0; i < sections.length; i++) {
                    GridBagLayout layout = (GridBagLayout) sections[i].getLayout();

                    for (Component component : sections[i].getComponents()) {
                        if (!entries.get(i).get(layout.getConstraints(component).gridx).trim().equals("-")) continue;

                        Point point = SwingUtilities.convertPoint(sections[i], component.getLocation(), this);
                        shape.subtract(new Area(new Rectangle(point.x - 6 + thickness, 0, component.getWidth() + 12 - thickness * 2, getHeight())));
                    }
                }

                TopBar.this.setShape(shape);
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (topBarSettings.getBackground_color() != null) {
                    g.setColor(topBarSettings.getBackground_color());
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }

            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                if (topBarSettings.getOutline_color() == null || TopBar.this.getShape() == null) return;

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(topBarSettings.getOutline_color());
                g2.setStroke(new BasicStroke(thickness * 2));
                g2.draw(TopBar.this.getShape());
                g2.dispose();
            }
        };
        panel.setOpaque(false);

        /*
        Color background = panel.getBackground();
        double luminance = 0.299 * background.getRed() + 0.587 * background.getGreen() + 0.114 * background.getBlue();
        this.foreground = luminance > 140 ? Color.BLACK : Color.WHITE;
        */

        panel.add(leftPanel);
        panel.add(centerPanel);
        panel.add(rightPanel);

        fill(leftPanel, topBarSettings.getLeft());
        fill(centerPanel, topBarSettings.getCenter());
        fill(rightPanel, topBarSettings.getRight());

        if (topBarSettings.getOutline_color() != null) panel.setBorder(BorderFactory.createLineBorder(topBarSettings.getOutline_color(), A2Utils.getMemoryManager().getInt("topbar_outline", 1)));

        this.setContentPane(panel);

        /*
        todo: fix in a2utils transparency issues need to do that in topbar to allow transparence...
        this.setBackground(new Color(0, 0, 0, 0));

        this.getRootPane().setOpaque(false);
        this.getRootPane().setBackground(new Color(0, 0, 0, 0));

        ((JComponent) this.getContentPane()).setOpaque(false);
        */
    }

    private JPanel section() {
        JPanel section = new JPanel(new GridBagLayout());
        section.setOpaque(false);
        return section;
    }

    private void fill(JPanel section, List<String> entries) {
        this.target = section;

        for (int i = 0; i < entries.size(); i++) {
            String entry = entries.get(i).trim();

            if (entry.startsWith("text{") && entry.endsWith("}")) {
                text(entry.substring(5, entry.length() - 1), i);
                continue;
            }

            switch (entry) {
                case "cpu", "cpu%max" -> cpu(i);
                case "ram", "ram%max" -> ram(i);
                case "volume" -> volume(i);
                case "tray" -> tray(i);
                case "date", "data" -> date(i);
                case "time" -> time(i);
                case "focused_window_title" -> focused_window_name(i);
                case "-" -> {
                    int count = target.getComponentCount();
                    if (count == 0 || !((A2Label) target.getComponent(count - 1)).getText().equals("|")) separator(i);
                }
                default -> {
                    if (entry.isEmpty()) return;
                    SmartLogger.warn(entry + " on the topbar configuration is non-existant");
                }
            }
        }
    }

    private void focused_window_name(int order){
        A2Label label = label(this.topBarSettings.getInitializer().getX11Connection().getFocusedWindowName(), order);

        taskScheduler.schedule(() -> {
            SwingUtilities.invokeLater(() -> {
                label.setText(this.topBarSettings.getInitializer().getX11Connection().getFocusedWindowName());
            });
        }, 500, TimeUnit.MILLISECONDS);
    }

    private A2Label label(String text, int order) {
        A2Label label = new A2Label(text);
        label.setTextSize(14);

        if (label.getText().endsWith("$b")) {
            label.setBoldFont();
            label.setText(label.getText().substring(0, label.getText().length() - 2));
        }

        if (label.getText().endsWith("$i")) {
            label.setItalicFont();
            label.setText(label.getText().substring(0, label.getText().length() - 2));
        }

        //label.setForeground(foreground);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = order;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 6, 0, 6);
        target.add(label, constraints);

        return label;
    }

    private A2Label separator(String text, int order) {
        A2Label label = new A2Label(text);
        label.setTextSize(14);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = order;
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 6, 0, 6);

        target.add(label, constraints);

        return label;
    }

    // text{TEXT}
    private void text(String text, int order) {
        label(text, order);
    }

    // cpu%max
    private void cpu(int order) {
        A2Label label = label("CPU --%", order);
        Color defaultColor = label.getForeground();
        OperatingSystemMXBean bean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        taskScheduler.schedule(() -> {
            double load = bean.getCpuLoad();
            if (load < 0) return;
            int cpu_load = (int) Math.round(load * 100);

            if (cpu_load>= 0) SwingUtilities.invokeLater(() -> label.setText("CPU " + cpu_load + "%"));

            if (cpu_load >= 75 && cpu_load <= 95) {
                changeLabelColor(label, Color.ORANGE);
            } else if (cpu_load > 95) {
                changeLabelColor(label, Color.RED);
            } else {
                changeLabelColor(label, defaultColor);
            }

        }, 1, TimeUnit.SECONDS);
    }

    // ram%max
    private void ram(int order) {
        A2Label label = label("RAM --%", order);
        Color defaultColor = label.getForeground();

        taskScheduler.schedule(() -> {
            try {
                long total = 0;
                long available = 0;

                try (var reader = Files.newBufferedReader(Path.of("/proc/meminfo"))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] parts = line.split("\\s+");

                        if (parts[0].equals("MemTotal:")) {
                            total = Long.parseLong(parts[1]);
                        } else if (parts[0].equals("MemAvailable:")) {
                            available = Long.parseLong(parts[1]);
                        }

                        if (total > 0 && available > 0) break;
                    }
                }

                if (total > 0) {
                    long ram_load = Math.round((total - available) * 100.0 / total);
                    SwingUtilities.invokeLater(() -> label.setText("RAM " + ram_load + "%"));

                    if (ram_load >= 75 && ram_load <= 95) {
                        changeLabelColor(label, Color.ORANGE);
                    } else if (ram_load > 95) {
                        changeLabelColor(label, Color.RED);
                    } else {
                        changeLabelColor(label, defaultColor);
                    }
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> label.setText("RAM --%"));
            }
        }, 3, TimeUnit.SECONDS);
    }

    // volume
    private void volume(int order) {
        volumeLabel = label("VOL --%", order);
        Color defaultColor = volumeLabel.getForeground();

        updateVolume(defaultColor);

        volumeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (volumeTask != null && volumeTask.isAlive()) return;

                volumeTask = taskScheduler.scheduleHeavy(() -> {
                    while (!Thread.currentThread().isInterrupted()) {
                        updateVolume(defaultColor);

                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                });
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (volumeTask != null) {
                    volumeTask.interrupt();
                    volumeTask = null;
                }
            }
        });
    }

    private static final Pattern PERCENT = Pattern.compile("(\\d+)%");
    private void updateVolume(Color defaultColor) {
        String value = "VOL --%";

        try {
            if (pactl("get-sink-mute").contains("yes")) {
                value = "VOL mute";
                changeLabelColor(volumeLabel, Color.DARK_GRAY);
            } else {
                Matcher matcher = PERCENT.matcher(pactl("get-sink-volume"));
                if (matcher.find()) {
                    int volume = Integer.parseInt(matcher.group(1));
                    value = "VOL " + volume + "%";
                    changeLabelColor(volumeLabel, volume > 150 ? Color.RED : volume >= 100 ? Color.ORANGE : defaultColor);
                }
            }
        } catch (IOException ignored) {}

        if (Thread.currentThread().isInterrupted()) return;

        String result = value;
        SwingUtilities.invokeLater(() -> volumeLabel.setText(result));
    }

    private String pactl(String command) throws IOException {
        ProcessBuilder builder = new ProcessBuilder("pactl", command, "@DEFAULT_SINK@");
        builder.environment().put("LC_ALL", "C");
        return new String(builder.start().getInputStream().readAllBytes());
    }

    // tray
    private void tray(int order) {

    }

    // data
    private void date(int order) {
        A2Label label = label("", order);
        taskScheduler.schedule(() -> SwingUtilities.invokeLater(() -> label.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM")))), 60, TimeUnit.SECONDS);
    }

    // time
    private void time(int order) {
        A2Label label = label("", order);
        taskScheduler.schedule(() -> SwingUtilities.invokeLater(() -> label.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")))), 1, TimeUnit.SECONDS);
    }

    // -
    private void separator(int order) {
        SwingUtilities.invokeLater(() -> {
            separators.add(separator("|", order));
        });
    }

    private void changeLabelColor(A2Label target, Color color) {
        SwingUtilities.invokeLater(() -> {
            target.setForeground(color);
        });
    }
}