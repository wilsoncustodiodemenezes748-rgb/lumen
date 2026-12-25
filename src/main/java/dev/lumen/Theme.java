package dev.lumen;

public final class Theme {
    public static final String[] NAMES = {
        "Branco", "Prata", "Roxo", "Violeta", "Lavanda", "Azul céu", "Ciano", "Azul real",
        "Menta", "Turquesa", "Esmeralda", "Limão", "Amarelo", "Âmbar", "Pêssego", "Laranja",
        "Coral", "Vermelho", "Carmesim", "Rosa", "Pink", "Aço", "Sakura", "Arco-íris"
    };
    private static final int[] COLORS = {
        0xF2F2F5, 0xC8CCD4, 0x9B30E8, 0x7C3AED, 0xC4B5FD, 0x7DC0F5, 0x08BDF5, 0x3B6BFF,
        0x8CE8C4, 0x08F0C0, 0x10B981, 0xA3E635, 0xFACC15, 0xF0AE08, 0xF5C488, 0xF56B38,
        0xF58484, 0xEF4444, 0xC40824, 0xF5A0C0, 0xF06EA0, 0x7C97B5, 0xFFB7D5, 0
    };
    public static int selected = 0;

    /** Cor atual em ARGB opaco. */
    public static int color() {
        if (selected == NAMES.length - 1) {
            float hue = (System.currentTimeMillis() % 6000L) / 6000f;
            return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.6f, 1f);
        }
        return 0xFF000000 | COLORS[selected];
    }

    public static int preview(int index) {
        return index == NAMES.length - 1 ? color() : 0xFF000000 | COLORS[index];
    }

    public static int alpha(int argb, double a) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (argb & 0xFFFFFF);
    }
}
