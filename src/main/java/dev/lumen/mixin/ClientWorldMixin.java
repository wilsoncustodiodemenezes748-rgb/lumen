package dev.lumen.mixin;

import dev.lumen.Modules;
import dev.lumen.Theme;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    private static Vec3d lumen$theme() {
        int c = Theme.color();
        return new Vec3d((c >> 16 & 255) / 255.0, (c >> 8 & 255) / 255.0, (c & 255) / 255.0);
    }

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void lumen$sky(Vec3d pos, float delta, CallbackInfoReturnable<Vec3d> cir) {
        if (Modules.on("sky")) {
            cir.setReturnValue(cir.getReturnValue().lerp(lumen$theme(), Modules.value("sky", "Força")));
        }
    }

    @Inject(method = "getCloudsColor", at = @At("HEAD"), cancellable = true)
    private void lumen$clouds(float delta, CallbackInfoReturnable<Vec3d> cir) {
        if (Modules.on("clouds")) cir.setReturnValue(lumen$theme());
    }
}
