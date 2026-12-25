package dev.lumen;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public enum Category {
        HUD("HUD", "Informações na tela"),
        WORLD("Mundo", "Céu, clima e partículas"),
        PLAYER("Cosméticos", "Visuais no seu personagem"),
        MODELS("Modelos 3D", "Objetos no seu personagem"),
        RENDER("Câmera", "Visão, mãos e tela");

        public final String title, subtitle;
        Category(String title, String subtitle) { this.title = title; this.subtitle = subtitle; }
    }

    public static class Setting {
        public final String name;
        public final double min, max, step;
        public double value;

        Setting(String name, double value, double min, double max, double step) {
            this.name = name;
            this.value = value;
            this.min = min;
            this.max = max;
            this.step = step;
        }
    }

    public final String id, name, description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    /** Posição na tela (0..1), usada só pelos módulos de HUD. */
    public double x, y;

    Module(String id, String name, String description, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    Module with(String setting, double value, double min, double max, double step) {
        settings.add(new Setting(setting, value, min, max, step));
        return this;
    }

    public double get(String setting) {
        for (Setting s : settings) if (s.name.equals(setting)) return s.value;
        return 0;
    }
}
