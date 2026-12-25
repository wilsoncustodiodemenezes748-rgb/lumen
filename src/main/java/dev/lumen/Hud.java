package dev.lumen;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class Hud {
    private static final long START = System.currentTimeMillis();
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftDown, rightDown;

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        trackClicks(mc);
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();

        if (Modules.on("tint")) ctx.fill(0, 0, w, h, Theme.alpha(Theme.color(), Modules.value("tint", "Força")));
        if (Modules.on("bars")) {
            int bar = (int) (h * Modules.value("bars", "Altura"));
            ctx.fill(0, 0, w, bar, 0xFF000000);
            ctx.fill(0, h - bar, w, h, 0xFF000000);
        }
        for (Module m : Modules.all()) {
            if (m.category == Module.Category.HUD && m.enabled) {
                int[] size = size(mc, m);
                draw(ctx, mc, m, clamp((int) (m.x * w), w - size[0]), clamp((int) (m.y * h), h - size[1]));
            }
        }
    }

    private static int clamp(int v, int max) { return Math.max(0, Math.min(v, max)); }

    private static void trackClicks(MinecraftClient mc) {
        long window = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (mc.currentScreen == null) {
            if (l && !leftDown) LEFT.add(now);
            if (r && !rightDown) RIGHT.add(now);
        }
        leftDown = l;
        rightDown = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
    }

    /** Texto dos módulos simples; null para os que têm desenho próprio. */
    private static String text(MinecraftClient mc, String id) {
        var p = mc.player;
        return switch (id) {
            case "watermark" -> "Lumen | " + p.getName().getString();
            case "fps" -> mc.getCurrentFps() + " FPS";
            case "ping" -> {
                PlayerListEntry e = mc.getNetworkHandler() == null ? null
                        : mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
                yield (e == null ? 0 : e.getLatency()) + " ms";
            }
            case "coords" -> "XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            case "direction" -> "Olhando: " + switch (p.getHorizontalFacing()) {
                case NORTH -> "Norte (-Z)";
                case SOUTH -> "Sul (+Z)";
                case EAST -> "Leste (+X)";
                case WEST -> "Oeste (-X)";
                default -> "?";
            };
            case "biome" -> "Bioma: " + mc.world.getBiome(p.getBlockPos()).getKey()
                    .map(k -> Text.translatable(k.getValue().toTranslationKey("biome")).getString()).orElse("?");
            case "speed" -> String.format("%.1f blocos/s", Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20);
            case "light" -> "Luz: " + mc.world.getLightLevel(p.getBlockPos());
            case "day" -> "Dia " + (mc.world.getLunarTime() / 24000L);
            case "clock" -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            case "session" -> {
                long s = (System.currentTimeMillis() - START) / 1000;
                yield String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
            }
            case "memory" -> {
                Runtime r = Runtime.getRuntime();
                yield "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " MB";
            }
            case "server" -> mc.getCurrentServerEntry() == null ? "Um jogador" : mc.getCurrentServerEntry().address;
            case "cps" -> LEFT.size() + " | " + RIGHT.size() + " CPS";
            default -> null;
        };
    }

    private static List<String> lines(MinecraftClient mc, String id) {
        List<String> out = new ArrayList<>();
        if (id.equals("effects")) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int s = e.getDuration() / 20;
                out.add(Text.translatable(e.getTranslationKey()).getString() + " " + (e.getAmplifier() + 1)
                        + (e.isInfinite() ? "" : String.format("  %d:%02d", s / 60, s % 60)));
            }
            if (out.isEmpty()) out.add("Sem efeitos");
        } else {
            for (Module m : Modules.all()) {
                if (m.enabled && m.category != Module.Category.HUD) out.add(m.name);
            }
            if (out.isEmpty()) out.add("Nenhum módulo");
        }
        return out;
    }

    public static int[] size(MinecraftClient mc, Module m) {
        var font = mc.textRenderer;
        switch (m.id) {
            case "keys": return new int[] {64, 72};
            case "armor": return new int[] {84, 22};
            case "held": return new int[] {60, 22};
            case "effects":
            case "modlist": {
                int w = 0;
                List<String> list = lines(mc, m.id);
                for (String s : list) w = Math.max(w, font.getWidth(s));
                return new int[] {w + 8, list.size() * 10 + 6};
            }
            default: return new int[] {font.getWidth(text(mc, m.id)) + 10, 15};
        }
    }

    public static void draw(DrawContext ctx, MinecraftClient mc, Module m, int x, int y) {
        var font = mc.textRenderer;
        int[] size = size(mc, m);
        int color = Theme.color();
        if (!m.id.equals("keys")) {
            ctx.fill(x, y, x + size[0], y + size[1], 0x90101114);
            ctx.fill(x, y, x + 2, y + size[1], color);
        }
        switch (m.id) {
            case "keys" -> {
                var o = mc.options;
                key(ctx, "W", x + 22, y, 20, o.forwardKey.isPressed());
                key(ctx, "A", x, y + 18, 20, o.leftKey.isPressed());
                key(ctx, "S", x + 22, y + 18, 20, o.backKey.isPressed());
                key(ctx, "D", x + 44, y + 18, 20, o.rightKey.isPressed());
                key(ctx, "LMB", x, y + 36, 31, o.attackKey.isPressed());
                key(ctx, "RMB", x + 33, y + 36, 31, o.useKey.isPressed());
                key(ctx, "___", x, y + 54, 64, o.jumpKey.isPressed());
            }
            case "armor" -> {
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (int i = 0; i < slots.length; i++) item(ctx, mc, mc.player.getEquippedStack(slots[i]), x + 4 + i * 20, y + 3);
            }
            case "held" -> {
                ItemStack stack = mc.player.getMainHandStack();
                item(ctx, mc, stack, x + 4, y + 3);
                if (stack.isDamageable()) {
                    ctx.drawText(font, String.valueOf(stack.getMaxDamage() - stack.getDamage()), x + 24, y + 7, color, true);
                }
            }
            case "effects", "modlist" -> {
                int row = 0;
                for (String s : lines(mc, m.id)) ctx.drawText(font, s, x + 5, y + 4 + row++ * 10, color, true);
            }
            default -> ctx.drawText(font, text(mc, m.id), x + 6, y + 4, color, true);
        }
    }

    private static void item(DrawContext ctx, MinecraftClient mc, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        ctx.drawItem(stack, x, y);
        ctx.drawItemInSlot(mc.textRenderer, stack, x, y);
    }

    private static void key(DrawContext ctx, String label, int x, int y, int w, boolean down) {
        var font = MinecraftClient.getInstance().textRenderer;
        ctx.fill(x, y, x + w, y + 16, down ? Theme.color() : 0x90101114);
        ctx.drawText(font, label, x + (w - font.getWidth(label)) / 2, y + 4, down ? 0xFF101114 : 0xFFFFFFFF, false);
    }
}
