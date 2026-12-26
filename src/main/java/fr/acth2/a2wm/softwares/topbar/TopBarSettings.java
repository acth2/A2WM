package fr.acth2.a2wm.softwares.topbar;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.acth2.a2util.A2Utils;

import java.awt.*;

public class TopBarSettings {
    private JsonObject settings;

    private Color background_color;
    private Color outline_color;
    private int transparence;

    public TopBarSettings() {
        settings = JsonParser.parseString(A2Utils.getMemoryManager().getStr("topbar_content", "{\"background_color\": \"255 0 0\",\"outline_color\": \"0 0 0\",\"transparence\": \"0\",\"left\": {\"0\": \"text{/!\\ THE CONFIG IS MESSED UP /!\\}\"},\"center\": {},\"right\": {}}")).getAsJsonObject();

        this.background_color = this.parseColor(settings.get("background_color").getAsString());
        this.outline_color = this.parseColor(settings.get("outline_color").getAsString());
        this.transparence = settings.get("transparence").getAsInt();
    }

    private Color parseColor(String rgb) {
        String[] values = rgb.trim().split("\\s+");
        return new Color(
                Integer.parseInt(values[0]),
                Integer.parseInt(values[1]),
                Integer.parseInt(values[2])
        );
    }
}
