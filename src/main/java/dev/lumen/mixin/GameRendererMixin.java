package dev.lumen.mixin;

import dev.lumen.LumenClient;
import dev.lumen.Modules;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void lumen$zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        if (Modules.on("zoom") && LumenClient.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValueD() / Modules.value("zoom", "Força"));
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void lumen$noHurt(MatrixStack matrices, float delta, CallbackInfo ci) {
        if (Modules.on("nohurt")) ci.cancel();
    }
}
