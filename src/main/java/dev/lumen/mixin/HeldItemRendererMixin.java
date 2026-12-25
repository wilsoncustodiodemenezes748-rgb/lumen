package dev.lumen.mixin;

import dev.lumen.Modules;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void lumen$before(AbstractClientPlayerEntity player, float delta, float pitch, Hand hand, float swing,
                              ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers,
                              int light, CallbackInfo ci) {
        matrices.push();
        if (!Modules.on("viewmodel")) return;
        double side = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.translate(side * Modules.value("viewmodel", "X"), Modules.value("viewmodel", "Y"),
                Modules.value("viewmodel", "Z"));
        float s = (float) Modules.value("viewmodel", "Escala");
        matrices.scale(s, s, s);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void lumen$after(AbstractClientPlayerEntity player, float delta, float pitch, Hand hand, float swing,
                             ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers,
                             int light, CallbackInfo ci) {
        matrices.pop();
    }
}
