package dev.lumen.mixin;

import dev.lumen.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void lumen$lowFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.push();
        if (Modules.on("lowfire")) matrices.translate(0, -Modules.value("lowfire", "Altura"), 0);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void lumen$lowFireEnd(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.pop();
    }
}
