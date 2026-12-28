package fr.acth2.a2wm.softwares.topbar;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.MalformedJsonException;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2wm.setup.Initializer;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TopBarSettings {
    private JsonObject settings;

    private Color background_color;
    private Color outline_color;
    private int transparence;
    private int padding;
    private int barHeight;

    private final List<String> left;
    private final List<String> center;
    private final List<String> right;

    private Initializer initializer;

    public TopBarSettings(Initializer initializer) {
        this.initializer = initializer;

        try {
            this.settings = JsonParser.parseString(A2Utils.getMemoryManager().getStr("topbar_content")).getAsJsonObject();
        } catch (Exception exception) {
            this.settings = JsonParser.parseString("{\"background_color\": \"255 0 0\",\"outline_color\": \"0 0 0\",\"transparence\": \"255\",\"left\": {},\"center\": {\"0\": \"text{/!\\\\ THE CONFIG IS MESSED UP /!\\\\$b}\"},\"right\": {}}").getAsJsonObject();
        }

        this.background_color = this.parseColor(this.settings.get("background_color").getAsString());
        this.outline_color = this.parseColor(this.settings.get("outline_color").getAsString());
        this.transparence = this.settings.get("transparence").getAsInt();

        this.left = this.parseList("left");
        this.center = this.parseList("center");
        this.right = this.parseList("right");

        this.padding = A2Utils.getMemoryManager().getInt("topbar_padding", 4);
        this.barHeight = A2Utils.getMemoryManager().getInt("topbar_height", 24);
    }

    private List<String> parseList(String name) {
        List<String> list = new ArrayList<>(Collections.nCopies(10, ""));
        JsonObject section = settings.getAsJsonObject(name);
        if (section == null) return list;

        for (int i = 0; i < 10; i++) {
            String key = String.valueOf(i);
            if (!section.has(key)) break;
            list.set(i, section.get(key).getAsString());
        }
        return list;
    }

    private Color parseColor(String rgb) {
        if (rgb.contentEquals("# # #")) return null;

        String[] values = rgb.trim().split("\\s+");
        return new Color(
                Integer.parseInt(values[0]),
                Integer.parseInt(values[1]),
                Integer.parseInt(values[2]));
    }

    public Color getBackground_color() {
        return this.background_color;
    }

    public Color getOutline_color() {
        return this.outline_color;
    }

    public int getTransparence() {
        return this.transparence;
    }

    public List<String> getLeft() {
        return this.left;
    }

    public List<String> getCenter() {
        return this.center;
    }

    public List<String> getRight() {
        return this.right;
    }

    public int getBarHeight() {
        return this.barHeight;
    }

    public int getPadding() {
        return this.padding;
    }

    public JsonObject getSettings() {
        return this.settings;
    }

    public Initializer getInitializer() {
        return this.initializer;
    }
}