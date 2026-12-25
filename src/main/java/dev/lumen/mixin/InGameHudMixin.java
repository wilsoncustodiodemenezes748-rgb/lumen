package dev.lumen.mixin;

import dev.lumen.Modules;
import dev.lumen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void lumen$crosshair(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        if (!Modules.on("crosshair") || !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
        int len = (int) Modules.value("crosshair", "Tamanho");
        int gap = (int) Modules.value("crosshair", "Espaço");
        int t = (int) Modules.value("crosshair", "Espessura");
        int a = -(t / 2), b = a + t, color = Theme.color();
        ctx.fill(x - gap - len, y + a, x - gap, y + b, color);
        ctx.fill(x + gap, y + a, x + gap + len, y + b, color);
        ctx.fill(x + a, y - gap - len, x + b, y - gap, color);
        ctx.fill(x + a, y + gap, x + b, y + gap + len, color);
        if (Modules.value("crosshair", "Ponto") > 0.5) ctx.fill(x + a, y + a, x + b, y + b, color);
        ci.cancel();
    }
}
