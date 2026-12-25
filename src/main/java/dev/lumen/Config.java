package dev.lumen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Saved {
        boolean enabled;
        double x, y;
        Map<String, Double> settings = new HashMap<>();
    }

    private static class Data {
        int theme;
        Map<String, Saved> modules = new HashMap<>();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("lumen.json");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            Data data = GSON.fromJson(Files.readString(file()), Data.class);
            if (data == null) return;
            Theme.selected = Math.max(0, Math.min(Theme.NAMES.length - 1, data.theme));
            for (Module m : Modules.all()) {
                Saved s = data.modules.get(m.id);
                if (s == null) continue;
                m.enabled = s.enabled;
                m.x = s.x;
                m.y = s.y;
                for (Module.Setting set : m.settings) {
                    set.value = s.settings.getOrDefault(set.name, set.value);
                }
            }
        } catch (Exception e) {
            System.err.println("[Lumen] config inválida: " + e);
        }
    }

    public static void save() {
        Data data = new Data();
        data.theme = Theme.selected;
        for (Module m : Modules.all()) {
            Saved s = new Saved();
            s.enabled = m.enabled;
            s.x = m.x;
            s.y = m.y;
            for (Module.Setting set : m.settings) s.settings.put(set.name, set.value);
            data.modules.put(m.id, s);
        }
        try {
            Files.writeString(file(), GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[Lumen] não salvou: " + e);
        }
    }
}
