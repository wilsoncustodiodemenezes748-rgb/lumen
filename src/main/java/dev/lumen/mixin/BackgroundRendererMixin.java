package dev.lumen.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.lumen.Modules;
import dev.lumen.Theme;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void lumen$fog(Camera camera, BackgroundRenderer.FogType type, float viewDistance,
                                  boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (!Modules.on("mist") || type != BackgroundRenderer.FogType.FOG_TERRAIN) return;
        float end = (float) Modules.value("mist", "Distância");
        int c = Theme.color();
        RenderSystem.setShaderFogStart(end * 0.15f);
        RenderSystem.setShaderFogEnd(end);
        RenderSystem.setShaderFogColor((c >> 16 & 255) / 510f, (c >> 8 & 255) / 510f, (c & 255) / 510f);
    }
}
