package fr.acth2.a2wm.softwares.topbar;

import com.sun.management.OperatingSystemMXBean;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.elements.A2Label;
import fr.acth2.a2util.window.A2Window;
import fr.acth2.a2util.window.Window;
import fr.acth2.a2util.window.WindowType;
import fr.acth2.a2wm.Constants;
import fr.acth2.a2wm.softwares.sync.TaskScheduler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    public TopBar(TaskScheduler taskScheduler, TopBarSettings topBarSettings) {
        this.taskScheduler = taskScheduler;
        this.topBarSettings = topBarSettings;

        this.setUndecorated(true);
        this.setResizable(false);

        this.setBounds((this.topBarSettings.getPadding() * 2), this.topBarSettings.getPadding(), Constants.SCREEN.width - (this.topBarSettings.getPadding() * 4), this.topBarSettings.getBarHeight());

        JPanel leftPanel = section();
        JPanel centerPanel = section();
        JPanel rightPanel = section();

        rightPanel.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);

        JPanel panel = new JPanel(null) {
            @Override
            public void doLayout() {
                leftPanel.setBounds(this.getInsets().left, this.getInsets().top, leftPanel.getPreferredSize().width, this.getHeight() - this.getInsets().top - this.getInsets().bottom);
                centerPanel.setBounds((getWidth() - centerPanel.getPreferredSize().width) / 2, this.getInsets().top, centerPanel.getPreferredSize().width, this.getHeight() - this.getInsets().top - this.getInsets().bottom);
                rightPanel.setBounds(getWidth() - this.getInsets().right - rightPanel.getPreferredSize().width, this.getInsets().top, rightPanel.getPreferredSize().width, this.getHeight() - this.getInsets().top - this.getInsets().bottom);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (topBarSettings.getBackground_color() != null) {
                    g.setColor(topBarSettings.getBackground_color());
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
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
                case "-" -> separator(i);
                default -> {}
            }
        }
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

        String value = "VOL --%";

        try {
            ProcessBuilder muteBuilder = new ProcessBuilder("pactl", "get-sink-mute", "@DEFAULT_SINK@");
            muteBuilder.environment().put("LC_ALL", "C");

            Process muteProcess = muteBuilder.start();
            String mute = new String(muteProcess.getInputStream().readAllBytes());

            if (mute.contains("yes")) {
                value = "VOL mute";
                changeLabelColor(volumeLabel, Color.DARK_GRAY);
            } else {
                ProcessBuilder volumeBuilder = new ProcessBuilder("pactl", "get-sink-volume", "@DEFAULT_SINK@");
                volumeBuilder.environment().put("LC_ALL", "C");

                Process volumeProcess = volumeBuilder.start();
                String volume = new String(volumeProcess.getInputStream().readAllBytes());

                Matcher matcher = Pattern.compile("(\\d+)%").matcher(volume);
                if (matcher.find()) {
                    int volumeNumber = Integer.parseInt(matcher.group(1));
                    value = "VOL " + volumeNumber + "%";

                    if (volumeNumber >= 100 && volumeNumber <= 150) {
                        changeLabelColor(volumeLabel, Color.ORANGE);
                    } else if (volumeNumber > 150) {
                        changeLabelColor(volumeLabel, Color.RED);
                    } else {
                        changeLabelColor(volumeLabel, defaultColor);
                    }
                }
            }
        } catch (IOException ignored) {}

        String result = value;
        SwingUtilities.invokeLater(() -> volumeLabel.setText(result));

        volumeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (volumeTask == null || !volumeTask.isAlive()) {
                    volumeTask = taskScheduler.scheduleHeavy(() -> {
                        while (!Thread.currentThread().isInterrupted()) {
                            String value = "VOL --%";

                            try {
                                ProcessBuilder muteBuilder = new ProcessBuilder("pactl", "get-sink-mute", "@DEFAULT_SINK@");
                                muteBuilder.environment().put("LC_ALL", "C");

                                Process muteProcess = muteBuilder.start();
                                String mute = new String(muteProcess.getInputStream().readAllBytes());

                                if (mute.contains("yes")) {
                                    value = "VOL mute";
                                    volumeLabel.setForeground(Color.DARK_GRAY);
                                } else {
                                    ProcessBuilder volumeBuilder = new ProcessBuilder("pactl", "get-sink-volume", "@DEFAULT_SINK@");
                                    volumeBuilder.environment().put("LC_ALL", "C");

                                    Process volumeProcess = volumeBuilder.start();
                                    String volume = new String(volumeProcess.getInputStream().readAllBytes());

                                    Matcher matcher = Pattern.compile("(\\d+)%").matcher(volume);
                                    if (matcher.find()) {
                                        int volumeNumber = Integer.parseInt(matcher.group(1));
                                        value = "VOL " + volumeNumber + "%";

                                        if (volumeNumber >= 75 && volumeNumber <= 150) {
                                            changeLabelColor(volumeLabel, Color.ORANGE);
                                        } else if (volumeNumber > 150) {
                                            changeLabelColor(volumeLabel, Color.RED);
                                        } else {
                                            changeLabelColor(volumeLabel, defaultColor);
                                        }
                                    }
                                }
                            } catch (IOException ignored) {}
                            if (Thread.currentThread().isInterrupted()) break;

                            String result = value;
                            SwingUtilities.invokeLater(() -> volumeLabel.setText(result));

                            try {
                                Thread.sleep(1000);
                            } catch (InterruptedException ex) {
                                Thread.currentThread().interrupt();
                            }
                        }
                    });
                }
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
        A2Label label = label("|", order);
        if (topBarSettings.getOutline_color() != null) label.setForeground(topBarSettings.getOutline_color());
    }

    private void changeLabelColor(A2Label target, Color color) {
        SwingUtilities.invokeLater(() -> {
            target.setForeground(color);
        });
    }

    private void changeLabelText(A2Label target, String text) {
        SwingUtilities.invokeLater(() -> {
            target.setText(text);
        });
    }
}