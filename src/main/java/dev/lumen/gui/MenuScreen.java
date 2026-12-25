package dev.lumen.gui;

import dev.lumen.Config;
import dev.lumen.LumenClient;
import dev.lumen.Module;
import dev.lumen.Modules;
import dev.lumen.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 372, H = 220, TOP = 44;
    private static final String[] TABS = {"HUD", "Mundo", "Cosméticos", "Modelos 3D", "Câmera", "Temas"};

    private static int tab = 0;
    private int left, top;
    private double scroll, maxScroll;
    private String search = "";
    private Module editing;
    private Module.Setting dragging;

    public MenuScreen() {
        super(Text.literal("Lumen"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2 + 10;
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    private static void panel(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        ctx.fill(x, y + 2, x + 2, y + h - 2, color);
        ctx.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        String q = search.toLowerCase();
        for (Module m : Modules.all()) {
            // Com busca, procura em todas as categorias.
            boolean match = q.isEmpty() ? m.category.ordinal() == tab
                    : (m.name + " " + m.description).toLowerCase().contains(q);
            if (match) out.add(m);
        }
        return out;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        for (int i = 0; i < TABS.length; i++) {
            int x = left + i * 62;
            panel(ctx, x + 1, top - 22, 60, 18, i == tab ? Theme.color() : 0xF01D1E22);
            ctx.drawText(textRenderer, TABS[i], x + 31 - textRenderer.getWidth(TABS[i]) / 2, top - 17,
                    i == tab ? 0xFF121316 : 0xFFE8E8EC, false);
        }
        panel(ctx, left, top, W, H, 0xF017181C);

        String title = editing != null ? editing.name : search.isEmpty() ? TABS[tab] : "Busca";
        String sub = editing != null ? editing.description
                : tab == TABS.length - 1 ? "Escolha uma cor" : "Clique direito: opções";
        ctx.drawText(textRenderer, title, left + 12, top + 10, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, sub, left + 12, top + 23, 0xFF85868E, false);
        panel(ctx, left + W - 122, top + 10, 110, 18, 0xFF26272D);
        ctx.drawText(textRenderer, search.isEmpty() ? "Buscar..." : search + "_", left + W - 115, top + 15,
                search.isEmpty() ? 0xFF75767E : 0xFFFFFFFF, false);

        ctx.enableScissor(left, top + TOP, left + W, top + H - 26);
        if (editing != null) renderSettings(ctx);
        else if (tab == TABS.length - 1 && search.isEmpty()) renderThemes(ctx, mouseX, mouseY);
        else renderModules(ctx, mouseX, mouseY);
        ctx.disableScissor();

        panel(ctx, left + 12, top + H - 22, 100, 16, 0xFF26272D);
        ctx.drawText(textRenderer, editing != null ? "< Voltar" : "Editar posições", left + 20, top + H - 18, 0xFFE8E8EC, false);
    }

    private void renderModules(DrawContext ctx, int mouseX, int mouseY) {
        List<Module> list = visible();
        maxScroll = Math.max(0, (list.size() + 1) / 2 * 34 - (H - TOP - 26));
        scroll = Math.min(scroll, maxScroll);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = left + 10 + (i % 2) * 178, y = top + TOP + (i / 2) * 34 - (int) scroll;
            boolean hover = inside(mouseX, mouseY, x, y, 185, 30);
            panel(ctx, x, y, 185, 30, hover ? 0xFF2E2F36 : m.enabled ? 0xFF26272D : 0xFF1E1F24);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(m.name, 139), x + 7, y + 6, 0xFFFFFFFF, false);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(m.description, 139), x + 7, y + 18, 0xFF85868E, false);
            panel(ctx, x + 150, y + 10, 18, 10, m.enabled ? Theme.color() : 0xFF3A3B42);
            panel(ctx, x + (m.enabled ? 159 : 151), y + 11, 8, 8, m.enabled ? 0xFF17181C : 0xFFF0F0F0);
        }
    }

    private void renderSettings(DrawContext ctx) {
        maxScroll = 0;
        for (int i = 0; i < editing.settings.size(); i++) {
            Module.Setting s = editing.settings.get(i);
            int y = top + TOP + 4 + i * 30;
            String value = s.step >= 1 ? String.valueOf((int) s.value) : String.format("%.2f", s.value);
            ctx.drawText(textRenderer, s.name, left + 16, y, 0xFFFFFFFF, false);
            ctx.drawText(textRenderer, value, left + W - 16 - textRenderer.getWidth(value), y, Theme.color(), false);
            int filled = (int) ((s.value - s.min) / (s.max - s.min) * (W - 32));
            ctx.fill(left + 16, y + 15, left + W - 16, y + 18, 0xFF3A3B42);
            ctx.fill(left + 16, y + 15, left + 16 + filled, y + 18, Theme.color());
            panel(ctx, left + 13 + filled, y + 13, 7, 7, 0xFFFFFFFF);
        }
    }

    private void renderThemes(DrawContext ctx, int mouseX, int mouseY) {
        maxScroll = Math.max(0, (Theme.NAMES.length + 3) / 4 * 34 - (H - TOP - 26));
        scroll = Math.min(scroll, maxScroll);
        for (int i = 0; i < Theme.NAMES.length; i++) {
            int x = left + 10 + (i % 4) * 89, y = top + TOP + (i / 4) * 34 - (int) scroll;
            if (i == Theme.selected) panel(ctx, x - 1, y - 1, 87, 32, 0xFFFFFFFF);
            panel(ctx, x, y, 85, 30, inside(mouseX, mouseY, x, y, 85, 30) ? 0xFF2E2F36 : 0xFF1E1F24);
            panel(ctx, x + 6, y + 5, 73, 6, Theme.preview(i));
            ctx.drawText(textRenderer, Theme.NAMES[i], x + 6, y + 17, 0xFFE8E8EC, false);
        }
    }

    private void slide(double mouseX) {
        double t = Math.max(0, Math.min(1, (mouseX - left - 16) / (W - 32)));
        double raw = dragging.min + t * (dragging.max - dragging.min);
        double snapped = dragging.min + Math.round((raw - dragging.min) / dragging.step) * dragging.step;
        dragging.value = Math.min(dragging.max, snapped);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < TABS.length; i++) {
            if (inside(mx, my, left + i * 62, top - 22, 62, 18)) {
                tab = i;
                editing = null;
                search = "";
                scroll = 0;
                return true;
            }
        }
        if (inside(mx, my, left + 12, top + H - 22, 100, 16)) {
            if (editing != null) editing = null;
            else client.setScreen(new HudEditorScreen());
            return true;
        }
        if (!inside(mx, my, left, top + TOP, W, H - TOP - 26)) return false;

        if (editing != null) {
            int i = (int) ((my - top - TOP) / 30);
            if (i >= 0 && i < editing.settings.size()) {
                dragging = editing.settings.get(i);
                slide(mx);
            }
        } else if (tab == TABS.length - 1 && search.isEmpty()) {
            for (int i = 0; i < Theme.NAMES.length; i++) {
                int x = left + 10 + (i % 4) * 89, y = top + TOP + (i / 4) * 34 - (int) scroll;
                if (inside(mx, my, x, y, 85, 30)) Theme.selected = i;
            }
        } else {
            List<Module> list = visible();
            for (int i = 0; i < list.size(); i++) {
                Module m = list.get(i);
                int x = left + 10 + (i % 2) * 178, y = top + TOP + (i / 2) * 34 - (int) scroll;
                if (!inside(mx, my, x, y, 185, 30)) continue;
                if (button == 1 && !m.settings.isEmpty()) editing = m;
                else if (button == 0) m.enabled = !m.enabled;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) slide(mx);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - vertical * 17));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (search.length() < 16) {
            search += chr;
            editing = null;
            scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        if (LumenClient.menuKey.matchesKey(key, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void removed() {
        Config.save();
    }
}
