package dev.lumen.gui;

import dev.lumen.Config;
import dev.lumen.Hud;
import dev.lumen.Module;
import dev.lumen.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Arraste os elementos do HUD; Esc salva e sai. */
public class HudEditorScreen extends Screen {
    private Module dragging;
    private double offsetX, offsetY;

    public HudEditorScreen() {
        super(Text.literal("Editor do HUD"));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Arraste os itens ligados. Esc para salvar.", width / 2, height / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (client.player == null) return false;
        for (Module m : Modules.all()) {
            if (m.category != Module.Category.HUD || !m.enabled) continue;
            int[] size = Hud.size(client, m);
            int x = Math.max(0, Math.min((int) (m.x * width), width - size[0]));
            int y = Math.max(0, Math.min((int) (m.y * height), height - size[1]));
            if (mx >= x && mx < x + size[0] && my >= y && my < y + size[1]) {
                dragging = m;
                offsetX = mx - x;
                offsetY = my - y;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            dragging.x = Math.max(0, Math.min(1, (mx - offsetX) / width));
            dragging.y = Math.max(0, Math.min(1, (my - offsetY) / height));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }
}
