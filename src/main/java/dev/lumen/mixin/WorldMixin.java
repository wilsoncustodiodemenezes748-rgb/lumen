package dev.lumen.mixin;

import dev.lumen.Modules;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
    private boolean lumen$client() { return ((World) (Object) this).isClient; }

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void lumen$time(CallbackInfoReturnable<Long> cir) {
        if (lumen$client() && Modules.on("time")) cir.setReturnValue((long) Modules.value("time", "Hora"));
    }

    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void lumen$rain(float delta, CallbackInfoReturnable<Float> cir) {
        if (lumen$client() && Modules.on("weather")) cir.setReturnValue((float) Modules.value("weather", "Chuva"));
    }

    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
    private void lumen$thunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (lumen$client() && Modules.on("weather")) cir.setReturnValue((float) Modules.value("weather", "Trovão"));
    }
}
